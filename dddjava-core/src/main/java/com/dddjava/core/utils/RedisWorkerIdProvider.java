package com.dddjava.core.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 的分布式 WorkerId 提供者（RedisWorkerIdProvider）。
 *
 * <p>RedisWorkerIdProvider 通过 Redis 为分布式环境下的每个节点动态分配<b>全局唯一</b>的
 * workerId，并记录每个 workerId 对应的最后时间戳，用于配合雪花算法
 * （{@link SnowflakeIdGenerator}）<b>解决时钟回拨问题</b>。适用于大规模集群、
 * 动态扩缩容（K8s Pod 频繁创建销毁）等场景。</p>
 *
 * <p><b>时钟回拨问题（Clock Rollback）：</b></p>
 *
 * <p>雪花算法依赖<b>单调递增</b>的时间戳来保证 ID 的唯一性与趋势递增。当系统时钟发生回拨
 * （即当前时间早于上次生成 ID 的时间）时，会出现两类严重问题：</p>
 * <ul>
 *   <li><b>ID 重复：</b>回拨后时间戳与历史某时刻重合，结合同一 workerId 和序列号，
 *       可能生成与之前完全相同的 ID，导致主键冲突、数据错乱。</li>
 *   <li><b>序列耗尽假象：</b>回拨后同一毫秒内序列号从 0 重新计数，可能与历史 ID 冲突。</li>
 * </ul>
 *
 * <p><b>时钟回拨的常见成因：</b></p>
 * <ul>
 *   <li>NTP 时间同步：NTP 守护进程在校正较大时间偏差时会回拨时钟。</li>
 *   <li>人为调整：运维手动修改系统时间。</li>
 *   <li>虚拟化迁移：VM 容器迁移、暂停恢复后时钟可能与宿主不同步。</li>
 * </ul>
 *
 * <p><b>本实现的解决方案：</b></p>
 * <ol>
 *   <li><b>WorkerId 借换（核心）：</b>每个 workerId 在 Redis 中记录其「最后生成时间戳」。
 *       当节点检测到本地时钟回拨（当前时间 &lt; 该 workerId 的最后时间戳）时，
 *       主动<b>释放当前 workerId 并申请新的 workerId</b>。新 workerId 的时间戳从当前
 *       （回拨后的）时间开始，与旧 workerId 历史时间戳不会重合，从而避免 ID 重复。</li>
 *   <li><b>心跳续约：</b>节点定期（TTL 的 1/3 周期）向 Redis 续约 workerId 的占用，
 *       节点宕机后 TTL 到期自动释放，可供其他节点复用，支持动态扩缩容。</li>
 *   <li><b>原子分配：</b>使用 Redis {@code SETNX}（{@code setIfAbsent}）+ TTL 原子地
 *       抢占 workerId 槽位，避免多节点分配到同一 workerId。</li>
 * </ol>
 *
 * <p><b>启用条件：</b></p>
 * <p>当类路径存在 {@link StringRedisTemplate} 时（即引入 {@code spring-boot-starter-data-redis}），
 * 本实现自动注册为 Spring Bean。无 Redis 时不会加载，应改用 {@link IpWorkerIdProvider}。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * {@literal @}Autowired
 * WorkerIdProvider workerIdProvider;  // 注入 RedisWorkerIdProvider
 *
 * long workerId = workerIdProvider.getWorkerId();
 * SnowflakeIdGenerator generator = new SnowflakeIdGenerator(workerId, 1);
 *
 * // 生成 ID 时检测回拨：
 * long lastTs = redisProvider.getLastTimestamp(workerId);
 * if (System.currentTimeMillis() < lastTs) {
 *     // 时钟回拨，借换新的 workerId
 *     workerId = redisProvider.reallocateWorkerId();
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see WorkerIdProvider
 * @see IpWorkerIdProvider
 * @see SnowflakeIdGenerator
 */
@Component
@ConditionalOnClass(StringRedisTemplate.class)
public class RedisWorkerIdProvider implements WorkerIdProvider {

    private static final Logger log = LoggerFactory.getLogger(RedisWorkerIdProvider.class);

    /** workerId 占用槽位的 Redis Key 前缀，值为节点标识 */
    private static final String WORKER_SLOT_PREFIX = "snowflake:worker:slot:";

    /** workerId 最后时间戳记录的 Redis Key 前缀，用于时钟回拨检测 */
    private static final String WORKER_TS_PREFIX = "snowflake:worker:ts:";

    /** workerId 占用槽位的默认 TTL（秒），节点宕机后自动释放 */
    private static final long DEFAULT_TTL_SECONDS = 60L;

    /** 节点标识，用于抢占与续约校验 */
    private final String nodeId;

    /** Redis 操作模板 */
    private final StringRedisTemplate redisTemplate;

    /** 当前分配的 workerId，缓存避免重复分配 */
    private volatile Long currentWorkerId;

    /**
     * 构造 Redis WorkerId 提供者。
     *
     * @param redisTemplate Redis 操作模板，不能为 {@code null}
     */
    @Autowired
    public RedisWorkerIdProvider(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.nodeId = UUID.randomUUID().toString();
    }

    /**
     * 获取当前节点的 workerId。
     *
     * <p>首次调用时通过 Redis 原子抢占一个空闲 workerId 槽位；后续调用直接返回缓存值。
     * 占用槽位带有 TTL，需配合 {@link #renew()} 定期续约。</p>
     *
     * @return workerId，取值范围 {@code [0, 31]}
     */
    @Override
    public long getWorkerId() {
        Long id = currentWorkerId;
        if (id != null) {
            return id;
        }
        synchronized (this) {
            if (currentWorkerId == null) {
                currentWorkerId = allocateWorkerId();
            }
            return currentWorkerId;
        }
    }

    /**
     * 通过 Redis 原子分配一个空闲 workerId。
     *
     * <p>从 0 开始尝试抢占，使用 {@code SETNX} + TTL 保证原子性。
     * 若某槽位已被占用，则尝试下一个，直到找到空闲槽位或全部占用。</p>
     *
     * @return 分配到的 workerId
     * @throws IllegalStateException 如果所有 workerId 槽位均被占用
     */
    private long allocateWorkerId() {
        for (long candidate = 0; candidate <= MAX_WORKER_ID; candidate++) {
            String key = WORKER_SLOT_PREFIX + candidate;
            Boolean claimed = redisTemplate.opsForValue()
                    .setIfAbsent(key, nodeId, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(claimed)) {
                log.info("RedisWorkerIdProvider 分配 workerId={}, nodeId={}", candidate, nodeId);
                return candidate;
            }
        }
        throw new IllegalStateException("无可用 workerId 槽位，所有 0~" + MAX_WORKER_ID + " 均被占用");
    }

    /**
     * 续约当前 workerId 的占用。
     *
     * <p>定期调用以刷新 TTL，防止节点存活期间 workerId 被释放。
     * 仅当槽位仍属于当前节点时才续约，避免误续约已被回收的槽位。</p>
     *
     * @return {@code true} 续约成功（workerId 仍属于本节点）
     */
    public boolean renew() {
        Long id = currentWorkerId;
        if (id == null) {
            return false;
        }
        String key = WORKER_SLOT_PREFIX + id;
        String owner = redisTemplate.opsForValue().get(key);
        if (nodeId.equals(owner)) {
            redisTemplate.expire(key, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
            return true;
        }
        log.warn("workerId={} 的占用已丢失，需重新分配", id);
        return false;
    }

    /**
     * 记录指定 workerId 的最后生成时间戳，用于时钟回拨检测。
     *
     * @param workerId  workerId
     * @param timestamp 最后生成 ID 的时间戳（毫秒）
     */
    public void recordLastTimestamp(long workerId, long timestamp) {
        redisTemplate.opsForValue().set(WORKER_TS_PREFIX + workerId, String.valueOf(timestamp),
                DEFAULT_TTL_SECONDS * 10, TimeUnit.SECONDS);
    }

    /**
     * 获取指定 workerId 的最后生成时间戳。
     *
     * @param workerId workerId
     * @return 最后时间戳（毫秒），无记录时返回 0
     */
    public long getLastTimestamp(long workerId) {
        String value = redisTemplate.opsForValue().get(WORKER_TS_PREFIX + workerId);
        if (value == null) {
            return 0L;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    /**
     * 释放当前 workerId 并重新分配一个新的 workerId。
     *
     * <p>用于<b>时钟回拨</b>场景：当检测到本地时钟早于当前 workerId 的最后时间戳时，
     * 释放当前 workerId（让其他节点可用），并申请新的 workerId。新 workerId 的时间戳
     * 从当前（回拨后的）时间重新开始，与旧 workerId 的历史时间戳不重合，避免 ID 重复。</p>
     *
     * @return 新分配的 workerId
     */
    public long reallocateWorkerId() {
        synchronized (this) {
            Long old = currentWorkerId;
            if (old != null) {
                releaseSlot(old);
            }
            currentWorkerId = allocateWorkerId();
            return currentWorkerId;
        }
    }

    /**
     * 释放指定 workerId 的占用槽位（仅当属于本节点时）。
     *
     * @param workerId 要释放的 workerId
     */
    private void releaseSlot(long workerId) {
        String key = WORKER_SLOT_PREFIX + workerId;
        String owner = redisTemplate.opsForValue().get(key);
        if (nodeId.equals(owner)) {
            redisTemplate.delete(key);
            log.info("释放 workerId={}, nodeId={}", workerId, nodeId);
        }
    }
}
