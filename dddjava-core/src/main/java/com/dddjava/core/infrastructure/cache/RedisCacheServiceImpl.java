package com.dddjava.core.infrastructure.cache;

import com.dddjava.core.cache.CacheService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存服务实现。
 *
 * <p>基于 Spring Data Redis 的 {@link StringRedisTemplate} 实现 {@link CacheService} 接口，
 * 提供分布式缓存能力。使用 Jackson 进行 JSON 序列化/反序列化。</p>
 *
 * <p><b>启用条件：</b></p>
 * <p>当类路径中存在 {@code StringRedisTemplate} 类时，此实现自动生效。
 * 这通常意味着项目中已引入 {@code spring-boot-starter-data-redis} 依赖。</p>
 *
 * <p><b>序列化策略：</b></p>
 * <ul>
 *   <li><b>存储格式：</b>对象序列化为 JSON 字符串存储在 Redis 中。</li>
 *   <li><b>序列化工具：</b>使用 Jackson {@link ObjectMapper} 进行序列化。</li>
 *   <li><b>可读性：</b>JSON 格式便于人工查看和调试。</li>
 * </ul>
 *
 * <p><b>使用场景：</b></p>
 * <ul>
 *   <li>分布式环境下的缓存共享。</li>
 *   <li>高并发场景下的热点数据缓存。</li>
 *   <li>跨服务的数据共享。</li>
 *   <li>会话（Session）数据的集中存储。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see CacheService
 * @see StringRedisTemplate
 * @see CaffeineCacheServiceImpl
 */
@Component
@ConditionalOnClass(StringRedisTemplate.class)
public class RedisCacheServiceImpl implements CacheService {

    private static final Logger log = LoggerFactory.getLogger(RedisCacheServiceImpl.class);

    /** Redis 操作模板，由 Spring Boot 自动配置 */
    private final StringRedisTemplate redisTemplate;

    /** Jackson 序列化工具，由 Spring Boot 自动配置 */
    private final ObjectMapper objectMapper;

    /**
     * 构造 Redis 缓存服务实现。
     *
     * @param redisTemplate Spring Data Redis 的字符串模板，不能为 {@code null}
     * @param objectMapper  Jackson 对象映射器，不能为 {@code null}
     */
    @Autowired
    public RedisCacheServiceImpl(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 从 Redis 获取缓存值。
     *
     * <p>根据键从 Redis 中获取 JSON 字符串，并反序列化为目标类型对象。
     * 如果键不存在或已过期，返回 {@code null}。</p>
     *
     * @param key   缓存键，不能为 {@code null}
     * @param clazz 目标类型，不能为 {@code null}
     * @param <T>   目标类型
     * @return 缓存对象，不存在时返回 {@code null}
     */
    @Override
    public <T> T get(String key, Class<T> clazz) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json == null) {
                log.debug("Redis 缓存未命中: {}", key);
                return null;
            }
            log.debug("Redis 缓存命中: {}", key);
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Redis 缓存反序列化失败: key={}, error={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 设置 Redis 缓存值（带过期时间）。
     *
     * <p>将对象序列化为 JSON 字符串存入 Redis，并设置过期时间。
     * 过期时间到达后，Redis 会自动删除该键。</p>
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
            redisTemplate.opsForValue().set(key, json, timeout, timeUnit);
            log.debug("Redis 缓存设置成功: key={}, timeout={} {}", key, timeout, timeUnit);
        } catch (JsonProcessingException e) {
            log.error("Redis 缓存序列化失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("缓存序列化失败", e);
        }
    }

    /**
     * 删除 Redis 缓存。
     *
     * <p>删除指定键的缓存项。如果键不存在，操作无副作用。</p>
     *
     * @param key 缓存键，不能为 {@code null}
     * @return {@code true} 如果删除成功，{@code false} 如果键不存在
     */
    @Override
    public boolean delete(String key) {
        Boolean result = redisTemplate.delete(key);
        boolean deleted = Boolean.TRUE.equals(result);
        log.debug("Redis 缓存删除: key={}, result={}", key, deleted);
        return deleted;
    }

    /**
     * 判断 Redis 缓存键是否存在。
     *
     * <p>检查指定键的缓存项是否存在且未过期。</p>
     *
     * @param key 缓存键，不能为 {@code null}
     * @return {@code true} 如果键存在且未过期，否则 {@code false}
     */
    @Override
    public boolean exists(String key) {
        Boolean result = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(result);
    }

    /**
     * 设置 Redis 缓存过期时间。
     *
     * <p>为已存在的缓存项设置新的过期时间。如果键不存在，操作无效果。</p>
     *
     * @param key      缓存键，不能为 {@code null}
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位，不能为 {@code null}
     * @return {@code true} 如果设置成功，{@code false} 如果键不存在
     */
    @Override
    public boolean expire(String key, long timeout, TimeUnit timeUnit) {
        Boolean result = redisTemplate.expire(key, timeout, timeUnit);
        return Boolean.TRUE.equals(result);
    }

    /**
     * Redis 原子递增。
     *
     * <p>对指定键的数值进行原子递增操作。如果键不存在，先初始化为 0 再递增。
     * 适用于计数器、限流等场景。Redis 的 INCR 命令天然支持原子性。</p>
     *
     * @param key   缓存键，不能为 {@code null}
     * @param delta 递增值，必须为正数
     * @return 递增后的值
     */
    @Override
    public long increment(String key, long delta) {
        Long result = redisTemplate.opsForValue().increment(key, delta);
        log.debug("Redis 原子递增: key={}, delta={}, result={}", key, delta, result);
        return result != null ? result : 0L;
    }
}