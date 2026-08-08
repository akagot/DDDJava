package com.dddjava.core.infrastructure.cache;

import com.dddjava.core.cache.CacheService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 多级缓存服务（MultiLevelCacheService）实现。
 *
 * <p>MultiLevelCacheService 实现 {@link CacheService} 接口，采用 <b>L1 本地缓存 + L2 分布式缓存</b>
 * 的两级架构，在保证高性能的同时兼顾多节点数据一致性，并具备<b>自动降级</b>能力，
 * 当某一级缓存不可用时自动回退到另一级，保证服务可用性。</p>
 *
 * <p><b>两级缓存架构：</b></p>
 * <table border="1">
 * <caption>多级缓存层级说明</caption>
 * <tr><th>层级</th><th>实现</th><th>访问速度</th><th>作用域</th><th>典型 TTL</th></tr>
 * <tr><td>L1（一级）</td><td>Caffeine（进程内本地缓存）</td><td>纳秒级</td><td>单节点</td><td>较短（1~5 分钟）</td></tr>
 * <tr><td>L2（二级）</td><td>Redis（分布式缓存）</td><td>毫秒级</td><td>全集群共享</td><td>较长（10~60 分钟）</td></tr>
 * </table>
 *
 * <p><b>读写流程：</b></p>
 * <ul>
 *   <li><b>读取（get）：</b>L1 命中则直接返回；L1 未命中则查 L2，命中后回填 L1 再返回；两级均未命中返回 {@code null}。</li>
 *   <li><b>写入（set）：</b>同时写入 L1 与 L2，L1 的 TTL 不超过 L2，避免本地缓存持有过期数据过久。</li>
 *   <li><b>删除（delete）：</b>同时删除 L1 与 L2，保证一致性。</li>
 * </ul>
 *
 * <p><b>缓存一致性问题：</b></p>
 *
 * <p>多级缓存的最大挑战是<b>数据一致性</b>。由于 L1 是各节点独立的本地缓存，当某节点更新数据
 * 后，其他节点的 L1 仍可能持有旧值，导致读到脏数据。常见的一致性保障策略：</p>
 *
 * <ul>
 *   <li><b>短 TTL 兜底：</b>L1 设置较短 TTL（如 1~5 分钟），让本地缓存快速过期，最终一致。
 *       本实现采用此策略，简单可靠，适合容忍短暂不一致的场景。</li>
 *   <li><b>主动失效（推荐）：</b>数据变更时通过 Redis Pub/Sub 或 MQ 广播失效消息，各节点收到后
 *       清除本地 L1 对应 Key，实现准实时一致性。生产环境对一致性要求高时应在此基础上扩展。</li>
 *   <li><b>Canal 监听 binlog：</b>监听数据库变更，精准失效各级缓存，适合不侵入业务的场景。</li>
 * </ul>
 *
 * <p><b>自动降级策略：</b></p>
 * <ul>
 *   <li>L2（Redis）不可用时：捕获异常并降级为仅使用 L1，记录 WARN 日志，服务不中断。</li>
 *   <li>L1（Caffeine）异常时：降级为仅使用 L2。</li>
 *   <li>序列化失败时：记录错误日志，按缓存未命中处理，不影响业务流程。</li>
 * </ul>
 *
 * <p><b>启用条件：</b></p>
 * <p>当类路径同时存在 {@link StringRedisTemplate}（Redis）与 {@link Cache}（Caffeine）时自动生效。
 * 若仅有一方，应直接使用对应的单级实现。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * {@literal @}Service
 * public class UserService {
 *     private final CacheService cacheService;
 *
 *     public UserDTO getUser(Long userId) {
 *         String key = "user:" + userId;
 *         UserDTO cached = cacheService.get(key, UserDTO.class);
 *         if (cached != null) {
 *             return cached;
 *         }
 *         UserDTO user = userRepository.findById(userId).toDTO();
 *         cacheService.set(key, user, 30, TimeUnit.MINUTES);
 *         return user;
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see CacheService
 * @see com.dddjava.core.infrastructure.cache.CaffeineCacheServiceImpl
 * @see com.dddjava.core.infrastructure.cache.RedisCacheServiceImpl
 */
@Component
@ConditionalOnClass({StringRedisTemplate.class, Cache.class})
public class MultiLevelCacheService implements CacheService {

    private static final Logger log = LoggerFactory.getLogger(MultiLevelCacheService.class);

    /** L1 本地缓存最大条目数 */
    private static final int L1_MAX_SIZE = 10000;

    /** L1 缓存 TTL 上限（毫秒），避免本地缓存持有数据过久导致不一致 */
    private static final long L1_TTL_CAP_MILLIS = 5 * 60 * 1000L;

    /** Jackson 序列化工具 */
    private final ObjectMapper objectMapper;

    /** L1 本地缓存：Caffeine，存储 JSON 字符串与过期时间戳的包装 */
    private final Cache<String, CacheEntry> l1Cache;

    /** L2 分布式缓存：Redis */
    private final StringRedisTemplate redisTemplate;

    /**
     * 构造多级缓存服务。
     *
     * @param objectMapper  Jackson 对象映射器
     * @param redisTemplate Redis 操作模板
     */
    @Autowired
    public MultiLevelCacheService(ObjectMapper objectMapper, StringRedisTemplate redisTemplate) {
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
        this.l1Cache = Caffeine.newBuilder()
                .maximumSize(L1_MAX_SIZE)
                .recordStats()
                .build();
        log.info("多级缓存（Caffeine L1 + Redis L2）初始化完成，L1 最大条目数: {}", L1_MAX_SIZE);
    }

    /**
     * 从多级缓存获取值：L1 → L2 → null。
     *
     * @param key   缓存键
     * @param clazz 目标类型
     * @param <T>   目标类型
     * @return 缓存对象，未命中返回 {@code null}
     */
    @Override
    public <T> T get(String key, Class<T> clazz) {
        // 1. L1 命中检查
        T l1Value = getFromL1(key, clazz);
        if (l1Value != null) {
            log.debug("多级缓存 L1 命中: {}", key);
            return l1Value;
        }
        // 2. L2 命中检查，命中则回填 L1
        T l2Value = getFromL2(key, clazz);
        if (l2Value != null) {
            log.debug("多级缓存 L2 命中并回填 L1: {}", key);
            putL1(key, l2Value, L1_TTL_CAP_MILLIS);
            return l2Value;
        }
        log.debug("多级缓存未命中: {}", key);
        return null;
    }

    /**
     * 同时写入 L1 与 L2。
     *
     * @param key      缓存键
     * @param value    缓存值
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位
     */
    @Override
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        long ttlMillis = timeUnit.toMillis(timeout);
        // L1 的 TTL 取较小值，避免本地缓存持有过久
        long l1Ttl = Math.min(ttlMillis, L1_TTL_CAP_MILLIS);
        putL1(key, value, l1Ttl);
        putL2(key, value, timeout, timeUnit);
    }

    /**
     * 同时删除 L1 与 L2。
     *
     * @param key 缓存键
     * @return {@code true} 如果任一级别删除成功
     */
    @Override
    public boolean delete(String key) {
        l1Cache.invalidate(key);
        boolean l2Deleted = false;
        try {
            l2Deleted = Boolean.TRUE.equals(redisTemplate.delete(key));
        } catch (Exception e) {
            log.warn("L2(Redis) 删除失败，已降级仅清除 L1: key={}, err={}", key, e.getMessage());
        }
        return l2Deleted;
    }

    /**
     * 判断 Key 是否存在于任一级别缓存。
     *
     * @param key 缓存键
     * @return {@code true} 如果 L1 或 L2 中存在且未过期
     */
    @Override
    public boolean exists(String key) {
        if (existsL1(key)) {
            return true;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.warn("L2(Redis) exists 检查失败: key={}, err={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 刷新 L2 与 L1 的过期时间。
     *
     * @param key      缓存键
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位
     * @return {@code true} 如果 L2 刷新成功
     */
    @Override
    public boolean expire(String key, long timeout, TimeUnit timeUnit) {
        // L1 简单失效，由下次读取回填，避免复杂的本地续期
        l1Cache.invalidate(key);
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, timeUnit));
        } catch (Exception e) {
            log.warn("L2(Redis) expire 失败: key={}, err={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 原子递增：直接操作 L2(Redis)，并失效 L1。
     *
     * @param key   缓存键
     * @param delta 递增值
     * @return 递增后的值
     */
    @Override
    public long increment(String key, long delta) {
        l1Cache.invalidate(key);
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            return result != null ? result : 0L;
        } catch (Exception e) {
            log.warn("L2(Redis) increment 失败: key={}, err={}", key, e.getMessage());
            return 0L;
        }
    }

    // ==================== L1（Caffeine）内部方法 ====================

    /**
     * 从 L1 读取并校验过期。
     */
    private <T> T getFromL1(String key, Class<T> clazz) {
        CacheEntry entry = l1Cache.getIfPresent(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            l1Cache.invalidate(key);
            return null;
        }
        try {
            return objectMapper.readValue(entry.getValue(), clazz);
        } catch (JsonProcessingException e) {
            log.warn("L1 反序列化失败: key={}, err={}", key, e.getMessage());
            l1Cache.invalidate(key);
            return null;
        }
    }

    /**
     * 判断 L1 中 Key 是否存在且未过期。
     */
    private boolean existsL1(String key) {
        CacheEntry entry = l1Cache.getIfPresent(key);
        if (entry == null) {
            return false;
        }
        if (entry.isExpired()) {
            l1Cache.invalidate(key);
            return false;
        }
        return true;
    }

    /**
     * 写入 L1。
     *
     * @param key       缓存键
     * @param value     缓存值
     * @param ttlMillis 过期毫秒数
     */
    private void putL1(String key, Object value, long ttlMillis) {
        try {
            String json = objectMapper.writeValueAsString(value);
            long expireAt = System.currentTimeMillis() + ttlMillis;
            l1Cache.put(key, new CacheEntry(json, expireAt));
        } catch (JsonProcessingException e) {
            log.warn("L1 序列化失败: key={}, err={}", key, e.getMessage());
        } catch (Exception e) {
            log.warn("L1 写入失败: key={}, err={}", key, e.getMessage());
        }
    }

    // ==================== L2（Redis）内部方法 ====================

    /**
     * 从 L2 读取。
     */
    private <T> T getFromL2(String key, Class<T> clazz) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json == null) {
                return null;
            }
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.warn("L2 反序列化失败: key={}, err={}", key, e.getMessage());
            return null;
        } catch (Exception e) {
            log.warn("L2(Redis) 读取失败，降级跳过: key={}, err={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 写入 L2。
     */
    private void putL2(String key, Object value, long timeout, TimeUnit timeUnit) {
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, json, timeout, timeUnit);
        } catch (JsonProcessingException e) {
            log.warn("L2 序列化失败: key={}, err={}", key, e.getMessage());
        } catch (Exception e) {
            log.warn("L2(Redis) 写入失败，降级仅使用 L1: key={}, err={}", key, e.getMessage());
        }
    }

    /**
     * L1 缓存条目包装类，承载 JSON 值与独立过期时间戳。
     *
     * <p>Caffeine 的全局过期策略无法为每个条目设置独立 TTL，因此通过包装类显式记录过期时间。</p>
     */
    private static class CacheEntry {
        /** 存储的 JSON 值 */
        private final String value;
        /** 过期时间戳（毫秒） */
        private final long expireAt;

        CacheEntry(String value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }

        String getValue() {
            return value;
        }

        boolean isExpired() {
            return System.currentTimeMillis() >= expireAt;
        }
    }
}
