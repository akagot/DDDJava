package com.dddjava.core.infrastructure.lock;

import com.dddjava.core.lock.DistributedLock;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redisson 分布式锁实现。
 *
 * <p>基于 Redisson 的 {@link RLock} 实现 {@link DistributedLock} 接口，
 * 提供真正的分布式锁能力，支持 Redis 集群、哨兵、单机等多种部署模式。</p>
 *
 * <p><b>启用条件：</b></p>
 * <p>当类路径中存在 {@code RedissonClient} 类时，此实现自动生效。
 * 这通常意味着项目中已引入 {@code redisson-spring-boot-starter} 依赖。</p>
 *
 * <p><b>Redisson 锁特性：</b></p>
 * <ul>
 *   <li><b>可重入：</b>同一线程可重复获取同一把锁。</li>
 *   <li><b>自动续期：</b>Watch Dog 机制自动延长锁的持有时间，防止业务执行超时锁被释放。</li>
 *   <li><b>公平锁：</b>支持公平锁模式，按请求顺序获取锁。</li>
 *   <li><b>红锁：</b>支持 RedLock 算法，在多个 Redis 节点间实现分布式锁。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * private final DistributedLock distributedLock;
 *
 * // 使用 executeWithLock 自动管理锁
 * String result = distributedLock.executeWithLock("order:123", 10, TimeUnit.SECONDS, () -> {
 *     return processOrder(orderId);
 * });
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DistributedLock
 * @see RLock
 * @see RedissonClient
 * @see LocalDistributedLock
 */
@Component
@ConditionalOnClass(RedissonClient.class)
public class RedissonDistributedLock implements DistributedLock {

    private static final Logger log = LoggerFactory.getLogger(RedissonDistributedLock.class);

    /** Redisson 客户端，由 Spring Boot 自动配置 */
    private final RedissonClient redissonClient;

    /**
     * 构造 Redisson 分布式锁实现。
     *
     * @param redissonClient Redisson 客户端，不能为 {@code null}
     */
    @Autowired
    public RedissonDistributedLock(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
        log.info("Redisson 分布式锁初始化完成");
    }

    /**
     * 尝试获取 Redisson 分布式锁。
     *
     * <p>在指定等待时间内尝试获取锁。Redisson 的 Watch Dog 机制
     * 会在 {@code leaseTime} 为 -1 时自动续期（默认 30 秒检查一次）。</p>
     *
     * @param lockKey   锁的键，不能为 {@code null}
     * @param waitTime  最大等待时间
     * @param leaseTime 锁的持有时间，-1 表示启用 Watch Dog 自动续期
     * @param timeUnit  时间单位，不能为 {@code null}
     * @return {@code true} 如果获取锁成功，{@code false} 如果超时
     */
    @Override
    public boolean tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit) {
        try {
            // 构建锁的键名，添加统一前缀便于管理
            String fullLockKey = "lock:" + lockKey;
            RLock lock = redissonClient.getLock(fullLockKey);
            boolean acquired = lock.tryLock(waitTime, leaseTime, timeUnit);
            if (acquired) {
                log.debug("Redisson 获取锁成功: {}", fullLockKey);
            } else {
                log.debug("Redisson 获取锁失败（超时）: {}", fullLockKey);
            }
            return acquired;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Redisson 获取锁被中断: {}", lockKey);
            return false;
        } catch (Exception e) {
            log.error("Redisson 获取锁异常: lockKey={}, error={}", lockKey, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 释放 Redisson 分布式锁。
     *
     * <p>释放当前线程持有的锁。只有锁的持有者才能释放锁，
     * 如果当前线程不是锁的持有者，Redisson 会抛出异常。</p>
     *
     * @param lockKey 锁的键，不能为 {@code null}
     */
    @Override
    public void unlock(String lockKey) {
        try {
            String fullLockKey = "lock:" + lockKey;
            RLock lock = redissonClient.getLock(fullLockKey);
            // 检查当前线程是否持有锁，避免释放其他线程的锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("Redisson 释放锁成功: {}", fullLockKey);
            } else {
                log.debug("Redisson 未持有锁，无需释放: {}", fullLockKey);
            }
        } catch (Exception e) {
            log.error("Redisson 释放锁异常: lockKey={}, error={}", lockKey, e.getMessage(), e);
        }
    }

    /**
     * 在锁保护下执行业务逻辑。
     *
     * <p>自动获取锁、执行业务逻辑、释放锁。如果获取锁失败，
     * 抛出 {@link IllegalStateException}。</p>
     *
     * @param lockKey   锁的键，不能为 {@code null}
     * @param waitTime  最大等待时间
     * @param timeUnit  时间单位，不能为 {@code null}
     * @param supplier  要在锁保护下执行的业务逻辑，不能为 {@code null}
     * @param <T>       返回值类型
     * @return 业务逻辑的返回值
     * @throws IllegalStateException 如果获取锁失败
     */
    @Override
    public <T> T executeWithLock(String lockKey, long waitTime, TimeUnit timeUnit, Supplier<T> supplier) {
        if (!tryLock(lockKey, waitTime, timeUnit.toSeconds(30), TimeUnit.SECONDS)) {
            throw new IllegalStateException("获取分布式锁失败: " + lockKey);
        }
        try {
            log.debug("在锁保护下执行业务逻辑: {}", lockKey);
            return supplier.get();
        } finally {
            unlock(lockKey);
        }
    }
}