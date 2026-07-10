package com.dddjava.core.infrastructure.lock;

import com.dddjava.core.lock.DistributedLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * 本地分布式锁实现（降级方案）。
 *
 * <p>当项目中未引入 Redisson 依赖时，此实现作为降级方案自动生效。
 * 基于 {@link ReentrantLock} 和 {@link ConcurrentHashMap} 实现，
 * 仅适用于单机部署或本地开发/测试环境。</p>
 *
 * <p><b>启用条件：</b></p>
 * <p>当 Spring 容器中不存在 {@link RedissonDistributedLock} Bean 时，
 * 此实现自动生效。即类路径中无 {@code RedissonClient}。</p>
 *
 * <p><b>局限性：</b></p>
 * <ul>
 *   <li><b>单机有效：</b>仅在单个 JVM 内有效，不支持跨 JVM 的分布式锁。</li>
 *   <li><b>无自动续期：</b>不支持 Watch Dog 自动续期，锁持有时间到期后不会自动延长。</li>
 *   <li><b>无持久化：</b>应用重启后所有锁信息丢失。</li>
 *   <li><b>仅开发测试：</b>生产环境应使用 Redisson 或其他分布式锁方案。</li>
 * </ul>
 *
 * <p><b>使用场景：</b></p>
 * <ul>
 *   <li>本地开发环境（无 Redis 可用）。</li>
 *   <li>单元测试中需要模拟分布式锁的场景。</li>
 *   <li>单机部署且对锁的可靠性要求不高的场景。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DistributedLock
 * @see ReentrantLock
 * @see RedissonDistributedLock
 */
@Component
@ConditionalOnMissingBean(RedissonDistributedLock.class)
public class LocalDistributedLock implements DistributedLock {

    private static final Logger log = LoggerFactory.getLogger(LocalDistributedLock.class);

    /**
     * 锁实例映射表。
     *
     * <p>Key: 锁的键名
     * Value: 对应的 ReentrantLock 实例
     * 使用 ConcurrentHashMap 保证线程安全。</p>
     */
    private final ConcurrentHashMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

    /**
     * 构造本地分布式锁实现。
     */
    public LocalDistributedLock() {
        log.info("本地分布式锁初始化完成（仅适用于单机环境）");
    }

    /**
     * 尝试获取本地锁。
     *
     * <p>从锁映射表中获取或创建对应的 {@link ReentrantLock}，
     * 在指定等待时间内尝试获取锁。获取成功后返回 {@code true}，
     * 超时返回 {@code false}。</p>
     *
     * @param lockKey   锁的键，不能为 {@code null}
     * @param waitTime  最大等待时间
     * @param leaseTime 锁的持有时间（本地锁忽略此参数）
     * @param timeUnit  时间单位，不能为 {@code null}
     * @return {@code true} 如果获取锁成功，{@code false} 如果超时
     */
    @Override
    public boolean tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit) {
        try {
            // 获取或创建锁实例
            ReentrantLock lock = lockMap.computeIfAbsent(lockKey, k -> new ReentrantLock(true));
            boolean acquired = lock.tryLock(waitTime, timeUnit);
            if (acquired) {
                log.debug("本地锁获取成功: {}", lockKey);
            } else {
                log.debug("本地锁获取失败（超时）: {}", lockKey);
            }
            return acquired;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("本地锁获取被中断: {}", lockKey);
            return false;
        }
    }

    /**
     * 释放本地锁。
     *
     * <p>释放当前线程持有的锁。只有锁的持有者才能释放锁，
     * 如果当前线程不是锁的持有者，调用此方法无效果。</p>
     *
     * @param lockKey 锁的键，不能为 {@code null}
     */
    @Override
    public void unlock(String lockKey) {
        ReentrantLock lock = lockMap.get(lockKey);
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
            log.debug("本地锁释放成功: {}", lockKey);
            // 清理无等待线程的锁实例，防止内存泄漏
            if (!lock.hasQueuedThreads()) {
                lockMap.remove(lockKey, lock);
            }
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
        if (!tryLock(lockKey, waitTime, -1, timeUnit)) {
            throw new IllegalStateException("获取本地锁失败: " + lockKey);
        }
        try {
            log.debug("在本地锁保护下执行业务逻辑: {}", lockKey);
            return supplier.get();
        } finally {
            unlock(lockKey);
        }
    }
}