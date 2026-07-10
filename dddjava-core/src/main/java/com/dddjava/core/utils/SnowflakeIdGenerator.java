package com.dddjava.core.utils;

/**
 * 雪花算法（Snowflake）ID 生成器。
 *
 * <p>基于 Twitter Snowflake 算法实现的分布式唯一 ID 生成器。
 * 雪花算法生成的 ID 是一个 64 位的长整型数字，结构如下：</p>
 *
 * <pre>
 *  0 - 0000000000 0000000000 0000000000 0000000000 0 - 00000 - 00000 - 000000000000
 *  |                        |                        |     |       |          |
 * 符号位（1位）         时间戳（41位）              机器码  机房码    序列号（12位）
 *                         （5位）  （5位）
 * </pre>
 *
 * <p><b>ID 组成：</b></p>
 * <ul>
 *   <li><b>符号位（1 bit）：</b>始终为 0，确保生成的 ID 为正数。</li>
 *   <li><b>时间戳（41 bit）：</b>从自定义起始时间（epoch）以来的毫秒数，可用约 69 年。</li>
 *   <li><b>工作机器ID（10 bit）：</b>5位数据中心ID + 5位机器ID，支持最多 1024 个节点。</li>
 *   <li><b>序列号（12 bit）：</b>同一毫秒内的自增序列号，支持每毫秒 4096 个 ID。</li>
 * </ul>
 *
 * <p><b>优点：</b></p>
 * <ul>
 *   <li><b>趋势递增：</b>ID 整体按时间递增，有利于数据库索引性能。</li>
 *   <li><b>分布式唯一：</b>在分布式环境下，不同节点生成的 ID 不会冲突。</li>
 *   <li><b>高性能：</b>纯内存计算，每毫秒可生成 4096 个 ID。</li>
 *   <li><b>无外部依赖：</b>不依赖数据库、Redis 等外部服务。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 默认配置（workerId=1, datacenterId=1）
 * SnowflakeIdGenerator generator = new SnowflakeIdGenerator();
 * long id = generator.nextId();
 *
 * // 自定义配置
 * SnowflakeIdGenerator generator = new SnowflakeIdGenerator(2, 3);
 * long id = generator.nextId();
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
public class SnowflakeIdGenerator {

    // ==================== 常量定义 ====================

    /** 起始时间戳（2025-01-01 00:00:00），用于计算相对时间 */
    private static final long START_TIMESTAMP = 1735689600000L;

    /** 机器ID占用的位数 */
    private static final long WORKER_ID_BITS = 5L;
    /** 数据中心ID占用的位数 */
    private static final long DATACENTER_ID_BITS = 5L;
    /** 序列号占用的位数 */
    private static final long SEQUENCE_BITS = 12L;

    /** 机器ID最大值：31 */
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    /** 数据中心ID最大值：31 */
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
    /** 序列号最大值：4095 */
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);

    /** 机器ID左移位数：12 */
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    /** 数据中心ID左移位数：17 */
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    /** 时间戳左移位数：22 */
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;

    // ==================== 成员变量 ====================

    /** 工作机器ID（0~31） */
    private final long workerId;
    /** 数据中心ID（0~31） */
    private final long datacenterId;
    /** 序列号（0~4095） */
    private long sequence = 0L;
    /** 上次生成ID的时间戳 */
    private long lastTimestamp = -1L;

    // ==================== 构造函数 ====================

    /**
     * 默认构造函数。
     *
     * <p>使用默认的 workerId=1 和 datacenterId=1。
     * 适用于单机部署或开发环境。</p>
     */
    public SnowflakeIdGenerator() {
        this(1, 1);
    }

    /**
     * 自定义构造函数。
     *
     * <p>指定工作机器ID和数据中心ID。在分布式部署时，
     * 每个节点应使用不同的 workerId 和 datacenterId 组合。</p>
     *
     * @param workerId     工作机器ID（0~31）
     * @param datacenterId 数据中心ID（0~31）
     * @throws IllegalArgumentException 如果 workerId 或 datacenterId 超出范围
     */
    public SnowflakeIdGenerator(long workerId, long datacenterId) {
        if (workerId > MAX_WORKER_ID || workerId < 0) {
            throw new IllegalArgumentException(
                    String.format("workerId 超出范围：必须在 0 ~ %d 之间", MAX_WORKER_ID));
        }
        if (datacenterId > MAX_DATACENTER_ID || datacenterId < 0) {
            throw new IllegalArgumentException(
                    String.format("datacenterId 超出范围：必须在 0 ~ %d 之间", MAX_DATACENTER_ID));
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    // ==================== 核心方法 ====================

    /**
     * 生成下一个分布式唯一 ID。
     *
     * <p>该方法线程安全，可在多线程环境下并发调用。</p>
     *
     * @return 雪花算法生成的唯一 ID
     * @throws RuntimeException 如果系统时钟回拨
     */
    public synchronized long nextId() {
        long currentTimestamp = currentTimeMillis();

        // 时钟回拨检测：如果当前时间小于上次生成ID的时间，说明系统时钟被回拨了
        if (currentTimestamp < lastTimestamp) {
            throw new RuntimeException(
                    String.format("系统时钟回拨，拒绝生成ID。回拨时间差：%d 毫秒", lastTimestamp - currentTimestamp));
        }

        if (currentTimestamp == lastTimestamp) {
            // 同一毫秒内，序列号递增
            sequence = (sequence + 1) & MAX_SEQUENCE;
            // 如果序列号溢出（达到最大值），则等待到下一毫秒
            if (sequence == 0) {
                currentTimestamp = waitNextMillis(lastTimestamp);
            }
        } else {
            // 不同毫秒，序列号重置
            sequence = 0L;
        }

        lastTimestamp = currentTimestamp;

        // 组装 ID：时间戳 | 数据中心ID | 机器ID | 序列号
        return ((currentTimestamp - START_TIMESTAMP) << TIMESTAMP_SHIFT)
                | (datacenterId << DATACENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    /**
     * 等待直到下一毫秒。
     *
     * <p>当同一毫秒内序列号耗尽时，自旋等待直到进入下一毫秒。</p>
     *
     * @param lastTimestamp 上次生成ID的时间戳
     * @return 下一毫秒的时间戳
     */
    private long waitNextMillis(long lastTimestamp) {
        long currentTimestamp = currentTimeMillis();
        while (currentTimestamp <= lastTimestamp) {
            currentTimestamp = currentTimeMillis();
        }
        return currentTimestamp;
    }

    /**
     * 获取当前毫秒时间戳。
     *
     * @return 当前时间戳（毫秒）
     */
    private long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}