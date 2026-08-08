package com.dddjava.core.cache;

import java.util.concurrent.TimeUnit;

/**
 * 缓存服务（CacheService）接口 —— DDDJava 框架缓存抽象的顶层接口。
 *
 * <p>CacheService 为应用层提供统一的缓存操作 API，屏蔽底层缓存实现差异
 * （Caffeine 本地缓存、Redis 分布式缓存、多级缓存等）。通过接口抽象，
 * 上层业务代码无需感知底层缓存技术，便于切换与组合缓存策略。</p>
 *
 * <p><b>核心能力：</b></p>
 * <ul>
 *   <li><b>类型安全读写：</b>{@link #get(String, Class)} 支持按目标类型反序列化，避免调用方手动转型。</li>
 *   <li><b>TTL 过期：</b>{@link #set(String, Object, long, TimeUnit)} 写入时设置过期时间。</li>
 *   <li><b>原子计数：</b>{@link #increment(String, long)} 提供原子递增，适用于计数器、限流。</li>
 *   <li><b>过期续期：</b>{@link #expire(String, long, TimeUnit)} 刷新已有缓存的过期时间。</li>
 * </ul>
 *
 * <p><b>已知实现：</b></p>
 * <ul>
 *   <li>{@link com.dddjava.core.infrastructure.cache.CaffeineCacheServiceImpl}：Caffeine 本地缓存实现。</li>
 *   <li>{@link com.dddjava.core.infrastructure.cache.RedisCacheServiceImpl}：Redis 分布式缓存实现。</li>
 *   <li>{@link com.dddjava.core.infrastructure.cache.MultiLevelCacheService}：Caffeine + Redis 多级缓存实现。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
public interface CacheService {

    /**
     * 从缓存中获取指定 Key 的值，并按目标类型反序列化。
     *
     * @param key   缓存键，不能为 {@code null}
     * @param clazz 目标类型，不能为 {@code null}
     * @param <T>   目标类型
     * @return 缓存对象，Key 不存在或已过期时返回 {@code null}
     */
    <T> T get(String key, Class<T> clazz);

    /**
     * 将数据写入缓存并设置过期时间。
     *
     * @param key      缓存键，不能为 {@code null}
     * @param value    缓存值，不能为 {@code null}
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位，不能为 {@code null}
     */
    void set(String key, Object value, long timeout, TimeUnit timeUnit);

    /**
     * 删除指定 Key 的缓存数据。
     *
     * @param key 缓存键，不能为 {@code null}
     * @return {@code true} 如果删除成功（Key 存在），{@code false} 如果 Key 不存在
     */
    boolean delete(String key);

    /**
     * 判断指定 Key 是否存在于缓存中且未过期。
     *
     * @param key 缓存键，不能为 {@code null}
     * @return {@code true} 如果 Key 存在且未过期，否则 {@code false}
     */
    boolean exists(String key);

    /**
     * 为已存在的缓存项设置新的过期时间。
     *
     * @param key      缓存键，不能为 {@code null}
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位，不能为 {@code null}
     * @return {@code true} 如果设置成功，{@code false} 如果 Key 不存在
     */
    boolean expire(String key, long timeout, TimeUnit timeUnit);

    /**
     * 对指定 Key 的数值进行原子递增。
     *
     * <p>适用于计数器、限流等场景。如果 Key 不存在，先初始化为 0 再递增。</p>
     *
     * @param key   缓存键，不能为 {@code null}
     * @param delta 递增值
     * @return 递增后的值
     */
    long increment(String key, long delta);
}
