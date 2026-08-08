package com.dddjava.core.utils;

/**
 * WorkerId 提供者（WorkerIdProvider）接口。
 *
 * <p>WorkerIdProvider 抽象了雪花算法（{@link SnowflakeIdGenerator}）中「工作机器ID」的获取策略。
 * 在分布式部署中，每个节点必须拥有<b>全局唯一</b>的 workerId，否则不同节点可能生成重复 ID。
 * 将获取策略抽象为接口，可针对单机、IP、Redis、Zookeeper 等不同场景灵活切换实现。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li>为当前应用节点分配一个在 {@code [0, 31]} 范围内的 workerId。</li>
 *   <li>保证在分布式环境下 workerId 的唯一性与稳定性（节点重启后应尽量复用同一 workerId）。</li>
 * </ul>
 *
 * <p><b>常见实现策略：</b></p>
 * <ul>
 *   <li>{@link IpWorkerIdProvider}：基于本机 IP 派生 workerId，无外部依赖，适合节点数较少且 IP 稳定的场景。</li>
 *   <li>{@link RedisWorkerIdProvider}：基于 Redis 分配 workerId，支持动态扩缩容，并解决时钟回拨问题。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * WorkerIdProvider provider = new IpWorkerIdProvider();
 * long workerId = provider.getWorkerId();
 * SnowflakeIdGenerator generator = new SnowflakeIdGenerator(workerId, 1);
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see SnowflakeIdGenerator
 * @see IpWorkerIdProvider
 * @see RedisWorkerIdProvider
 */
public interface WorkerIdProvider {

    /**
     * 雪花算法 workerId 的最大取值。
     *
     * <p>雪花算法中机器ID占 5 bit，因此 workerId 取值范围为 {@code [0, 31]}。</p>
     */
    long MAX_WORKER_ID = 31L;

    /**
     * 获取当前节点的 workerId。
     *
     * <p>实现应保证返回值在 {@code [0, 31]} 范围内，且在分布式环境下尽量唯一。
     * 同一节点多次调用应返回稳定一致的值（推荐缓存）。</p>
     *
     * @return workerId，取值范围 {@code [0, 31]}
     */
    long getWorkerId();
}
