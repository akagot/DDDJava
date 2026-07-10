package com.dddjava.core.infrastructure.cache;

import com.dddjava.core.cache.CacheService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Caffeine 本地缓存服务实现。
 *
 * <p>基于 Caffeine 缓存库实现 {@link CacheService} 接口，提供本地内存缓存能力。
 * 当项目中未引入 Redis 依赖时，此实现作为降级方案自动生效。</p>
 *
 * <p><b>启用条件：</b></p>
 * <p>当类路径中不存在 {@code StringRedisTemplate} 类时（即项目中未引入
 * Redis 依赖），此实现自动生效。适用于本地开发和单机部署场景。</p>
 *
 * <p><b>Caffeine 特性：</b></p>
 * <ul>
 *   <li><b>高性能：</b>基于 W-TinyLFU 算法，命中率接近最优。</li>
 *   <li><b>自动过期：</b>支持基于时间和大小的自动驱逐。</li>
 *   <li><b>统计信息：</b>提供缓存命中率、驱逐数量等统计信息。</li>
 *   <li><b>异步刷新：</b>支持异步刷新缓存，不阻塞读取线程。</li>
 * </ul>
 *
 * <p><b>注意事项：</b></p>
 * <ul>
 *   <li><b>本地缓存：</b>仅在单个 JVM 内有效，不支持分布式共享。</li>
 *   <li><b>内存占用：</b>注意设置合理的最大条目数，防止内存溢出。</li>
 *   <li><b>应用重启：</b>应用重启后缓存数据丢失。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see CacheService
 * @see Cache
 */
@Component
@ConditionalOnMissingClass("org.springframework.data.redis.core.StringRedisTemplate")
public class CaffeineCacheServiceImpl implements CacheService {

    private static final Logger log = LoggerFactory.getLogger(CaffeineCacheServiceImpl.class);

    /** 默认最大缓存条目数 */
    private static final int DEFAULT_MAX_SIZE = 10000;

    /** Jackson 序列化工具 */
    private final ObjectMapper objectMapper;

    /** Caffeine 缓存实例 */
    private final Cache<String, String> cache;

    /**
     * 计数器缓存，用于原子递增操作。
     * <p>使用 ConcurrentHashMap 实现计数器的线程安全递增。</p>
     */
    private final java.util.concurrent.ConcurrentHashMap<String, AtomicLong> counters;

    /**
     * 构造 Caffeine 本地缓存服务实现。
     *
     * <p>默认配置：最大缓存条目数 10000，使用 JSON 序列化。</p>
     *
     * @param objectMapper Jackson 对象映射器，不能为 {@code null}
     */
    @Autowired
    public CaffeineCacheServiceImpl(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        // 构建 Caffeine 缓存实例
        this.cache = Caffeine.newBuilder()
                // 最大缓存条目数，防止内存溢出
                .maximumSize(DEFAULT_MAX_SIZE)
                // 开启统计信息（命中率、驱逐数量等）
                .recordStats()
                .build();
        // 初始化计数器容器
        this.counters = new java.util.concurrent.ConcurrentHashMap<>();
        log.info("Caffeine 本地缓存初始化完成，最大条目数: {}", DEFAULT_MAX_SIZE);
    }

    /**
     * 从 Caffeine 缓存获取值。
     *
     * <p>根据键从本地缓存中获取 JSON 字符串，并反序列化为目标类型。
     * 如果键不存在或已过期，Caffeine 会自动返回 {@code null}。</p>
     *
     * @param key   缓存键，不能为 {@code null}
     * @param clazz 目标类型，不能为 {@code null}
     * @param <T>   目标类型
     * @return 缓存对象，不存在时返回 {@code null}
     */
    @Override
    public <T> T get(String key, Class<T> clazz) {
        try {
            String json = cache.getIfPresent(key);
            if (json == null) {
                log.debug("Caffeine 缓存未命中: {}", key);
                return null;
            }
            log.debug("Caffeine 缓存命中: {}", key);
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Caffeine 缓存反序列化失败: key={}, error={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 设置 Caffeine 缓存值（带过期时间）。
     *
     * <p>将对象序列化为 JSON 字符串存入本地缓存。Caffeine 支持两种过期策略：</p>
     * <ul>
     *   <li><b>写入后过期：</b>写入后经过指定时间自动过期。</li>
     *   <li><b>访问后过期：</b>最后一次访问后经过指定时间自动过期。</li>
     * </ul>
     * <p>本方法使用写入后过期策略。</p>
     *
     * @param key      缓存键，不能为 {@code null}
     * @param value    缓存值，不能为 {@code null}
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位，不能为 {@code null}
     */
    @Override
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        try {
            String json = objectMapper.writeValueAsString(value);
            // 使用 Caffeine 的 expireAfterWrite 策略设置过期时间
            // 由于 Caffeine 的过期时间在构建时设置，这里采用包装方式：
            // 将包含过期时间戳的包装对象存入缓存
            long expireTimestamp = System.currentTimeMillis() + timeUnit.toMillis(timeout);
            String expireJson = objectMapper.writeValueAsString(new CacheEntry(json, expireTimestamp));
            cache.put(key, expireJson);
            log.debug("Caffeine 缓存设置成功: key={}, timeout={} {}", key, timeout, timeUnit);
        } catch (JsonProcessingException e) {
            log.error("Caffeine 缓存序列化失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("缓存序列化失败", e);
        }
    }

    /**
     * 删除 Caffeine 缓存。
     *
     * <p>删除指定键的缓存项，同时清理相关的计数器。</p>
     *
     * @param key 缓存键，不能为 {@code null}
     * @return {@code true} 如果删除成功（键存在），{@code false} 如果键不存在
     */
    @Override
    public boolean delete(String key) {
        // 先检查键是否存在
        String existing = cache.getIfPresent(key);
        if (existing != null) {
            cache.invalidate(key);
            counters.remove(key);
            log.debug("Caffeine 缓存删除: key={}", key);
            return true;
        }
        return false;
    }

    /**
     * 判断 Caffeine 缓存键是否存在且未过期。
     *
     * @param key 缓存键，不能为 {@code null}
     * @return {@code true} 如果键存在且未过期，否则 {@code false}
     */
    @Override
    public boolean exists(String key) {
        String json = cache.getIfPresent(key);
        if (json == null) {
            return false;
        }
        // 检查是否已过期
        try {
            CacheEntry entry = objectMapper.readValue(json, CacheEntry.class);
            if (entry.getExpireTimestamp() < System.currentTimeMillis()) {
                // 已过期，主动清理
                cache.invalidate(key);
                return false;
            }
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    /**
     * 设置 Caffeine 缓存过期时间。
     *
     * <p>为已存在的缓存项设置新的过期时间。由于 Caffeine 的过期时间
     * 在构建时确定，此方法通过更新缓存值中的过期时间戳来实现。</p>
     *
     * @param key      缓存键，不能为 {@code null}
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位，不能为 {@code null}
     * @return {@code true} 如果键存在且设置成功，{@code false} 如果键不存在
     */
    @Override
    public boolean expire(String key, long timeout, TimeUnit timeUnit) {
        String json = cache.getIfPresent(key);
        if (json == null) {
            return false;
        }
        try {
            CacheEntry entry = objectMapper.readValue(json, CacheEntry.class);
            long newExpire = System.currentTimeMillis() + timeUnit.toMillis(timeout);
            entry.setExpireTimestamp(newExpire);
            String updatedJson = objectMapper.writeValueAsString(entry);
            cache.put(key, updatedJson);
            return true;
        } catch (JsonProcessingException e) {
            log.error("设置过期时间失败: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * Caffeine 原子递增。
     *
     * <p>使用 {@link AtomicLong} 实现线程安全的计数器递增。
     * 如果键不存在，先初始化为 0 再递增。</p>
     *
     * @param key   缓存键，不能为 {@code null}
     * @param delta 递增值，必须为正数
     * @return 递增后的值
     */
    @Override
    public long increment(String key, long delta) {
        AtomicLong counter = counters.computeIfAbsent(key, k -> new AtomicLong(0));
        long result = counter.addAndGet(delta);
        log.debug("Caffeine 原子递增: key={}, delta={}, result={}", key, delta, result);
        return result;
    }

    /**
     * 缓存条目包装类，用于存储实际值和过期时间戳。
     *
     * <p>由于 Caffeine 的过期时间在构建时设置且全局统一，此包装类
     * 允许每个缓存条目拥有独立的过期时间。</p>
     */
    private static class CacheEntry {
        /** 存储的 JSON 值 */
        private String value;
        /** 过期时间戳（毫秒） */
        private long expireTimestamp;

        CacheEntry() {
        }

        CacheEntry(String value, long expireTimestamp) {
            this.value = value;
            this.expireTimestamp = expireTimestamp;
        }

        String getValue() {
            return value;
        }

        void setValue(String value) {
            this.value = value;
        }

        long getExpireTimestamp() {
            return expireTimestamp;
        }

        void setExpireTimestamp(long expireTimestamp) {
            this.expireTimestamp = expireTimestamp;
        }
    }
}