package com.dddjava.core.lock;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 分布式锁（DistributedLock）接口 —— DDDJava 框架分布式锁抽象的顶层接口。
 *
 * <p>DistributedLock 为应用层提供统一的分布式锁操作 API，屏蔽底层锁实现差异
 * （Redisson 分布式锁、本地 ReentrantLock 降级实现等）。通过接口抽象，
 * 上层业务代码无需感知底层锁技术，便于在单机与集群环境间无缝切换。</p>
 *
 * <p><b>核心能力：</b></p>
 * <ul>
 *   <li><b>尝试获取锁：</b>{@link #tryLock(String, long, long, TimeUnit)} 在指定等待时间内尝试获取锁，
 *       支持设置锁的持有时间（leaseTime）。</li>
 *   <li><b>释放锁：</b>{@link #unlock(String)} 释放当前线程持有的锁，保证锁资源及时回收。</li>
 *   <li><b>模板执行：</b>{@link #executeWithLock(String, long, TimeUnit, Supplier)} 封装"获取-执行-释放"流程，
 *       自动管理锁生命周期，避免遗漏释放。</li>
 * </ul>
 *
 * <p><b>已知实现：</b></p>
 * <ul>
 *   <li>{@link com.dddjava.core.infrastructure.lock.RedissonDistributedLock}：基于 Redisson 的分布式锁实现，
 *       支持 Watch Dog 自动续期，适用于生产环境。</li>
 *   <li>{@link com.dddjava.core.infrastructure.lock.LocalDistributedLock}：基于 {@link java.util.concurrent.locks.ReentrantLock}
 *       的本地锁降级实现，仅适用于单机开发/测试环境。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Service
 * public class OrderService {
 *     private final DistributedLock distributedLock;
 *
 *     public OrderService(DistributedLock distributedLock) {
 *         this.distributedLock = distributedLock;
 *     }
 *
 *     public void processOrder(String orderId) {
 *         // 方式一：使用 executeWithLock 自动管理锁（推荐）
 *         distributedLock.executeWithLock("order:" + orderId, 10, TimeUnit.SECONDS, () -> {
 *             // 在锁保护下执行业务逻辑
 *             doProcessOrder(orderId);
 *             return null;
 *         });
 *
 *         // 方式二：手动获取与释放锁
 *         boolean locked = distributedLock.tryLock("order:" + orderId, 10, 30, TimeUnit.SECONDS);
 *         if (locked) {
 *             try {
 *                 doProcessOrder(orderId);
 *             } finally {
 *                 distributedLock.unlock("order:" + orderId);
 *             }
 *         }
 *     }
 * }
 * }</pre>
 *
 * <p><b>实现选型建议：</b></p>
 * <ul>
 *   <li><b>生产环境：</b>使用 Redisson 分布式锁，保证跨 JVM 互斥与高可用。</li>
 *   <li><b>开发/测试：</b>使用本地锁降级实现，无需依赖 Redis，降低环境要求。</li>
 *   <li><b>自动切换：</b>框架通过 {@code @ConditionalOnClass} / {@code @ConditionalOnMissingBean}
 *       自动选择实现，类路径存在 Redisson 时优先使用分布式实现。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see com.dddjava.core.infrastructure.lock.RedissonDistributedLock
 * @see com.dddjava.core.infrastructure.lock.LocalDistributedLock
 */
public interface DistributedLock {

    /**
     * 尝试获取分布式锁。
     *
     * <p>在指定的等待时间内尝试获取锁。如果获取成功，返回 {@code true}；
     * 如果在等待时间内未获取到锁（被其他线程/进程持有），返回 {@code false}。</p>
     *
     * <p><b>leaseTime 说明：</b></p>
     * <ul>
     *   <li>当 {@code leaseTime > 0} 时，锁将在指定时间后自动释放，防止持锁进程崩溃导致死锁。</li>
     *   <li>当 {@code leaseTime = -1} 时，启用 Watch Dog 自动续期机制（如 Redisson 实现），
     *       锁将一直持有直到显式调用 {@link #unlock(String)}。</li>
     * </ul>
     *
     * @param lockKey   锁的键名，不能为 {@code null}。相同 lockKey 的请求会竞争同一把锁。
     * @param waitTime  获取锁的最大等待时间，超时后返回 {@code false}。
     * @param leaseTime 锁的持有时间，{@code -1} 表示启用自动续期（Watch Dog）。
     * @param timeUnit  时间单位，不能为 {@code null}。
     * @return {@code true} 如果成功获取锁；{@code false} 如果等待超时未获取到锁。
     * @throws InterruptedException 如果获取锁过程中线程被中断（实现方应恢复中断标志并返回 {@code false}）。
     */
    boolean tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit);

    /**
     * 释放分布式锁。
     *
     * <p>释放当前线程持有的指定锁。只有锁的持有者才能释放锁，
     * 如果当前线程不是锁的持有者，调用此方法不会产生副作用。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>务必在 {@code finally} 块中调用此方法，确保异常情况下锁也能被释放。</li>
     *   <li>建议使用 {@link #executeWithLock(String, long, TimeUnit, Supplier)} 模板方法，
     *       它会自动管理锁的获取与释放，避免遗漏。</li>
     * </ul>
     *
     * @param lockKey 锁的键名，不能为 {@code null}。必须与 {@link #tryLock} 时使用的 lockKey 一致。
     */
    void unlock(String lockKey);

    /**
     * 在锁保护下执行业务逻辑（模板方法）。
     *
     * <p>封装了"获取锁 → 执行业务 → 释放锁"的完整流程，确保锁在任何情况下都能被正确释放
     * （包括业务逻辑抛出异常时）。推荐使用此方法替代手动调用 {@link #tryLock} / {@link #unlock}。</p>
     *
     * <p><b>执行流程：</b></p>
     * <ol>
     *   <li>调用 {@link #tryLock} 尝试获取锁（leaseTime 由实现决定，通常为合理默认值或自动续期）。</li>
     *   <li>如果获取锁失败，抛出 {@link IllegalStateException}。</li>
     *   <li>获取锁成功后，执行 {@code supplier} 中的业务逻辑。</li>
     *   <li>无论业务逻辑成功或抛出异常，在 {@code finally} 块中调用 {@link #unlock} 释放锁。</li>
     * </ol>
     *
     * @param lockKey  锁的键名，不能为 {@code null}。
     * @param waitTime 获取锁的最大等待时间。
     * @param timeUnit 时间单位，不能为 {@code null}。
     * @param supplier 要在锁保护下执行的业务逻辑，不能为 {@code null}。
     * @param <T>      返回值类型。
     * @return 业务逻辑的返回值，可能为 {@code null}（取决于 supplier 实现）。
     * @throws IllegalStateException 如果在等待时间内未获取到锁。
     * @throws RuntimeException      如果业务逻辑抛出异常，将原样向上抛出。
     */
    <T> T executeWithLock(String lockKey, long waitTime, TimeUnit timeUnit, Supplier<T> supplier);
}
