package com.dddjava.core.utils;

import org.slf4j.MDC;

import java.util.UUID;

/**
 * 链路追踪 ID 工具类（TraceIdUtils）。
 *
 * <p>TraceIdUtils 基于 SLF4J 的 {@link MDC}（Mapped Diagnostic Context，映射诊断上下文）
 * 提供全链路追踪 ID 的生成、存取与清理能力。它将 traceId 绑定到当前线程，使同一次请求
 * 在所有日志中都能携带相同的 traceId，从而实现「全链路追踪」。</p>
 *
 * <p><b>全链路追踪（Distributed Tracing）：</b></p>
 *
 * <p>在微服务架构中，一次用户请求往往需要经过多个服务、多个方法的协同处理。当出现问题时，
 * 仅凭单条日志很难还原请求的完整路径。全链路追踪通过为每次请求分配一个全局唯一的 traceId，
 * 并在跨服务、跨线程传递过程中保持该 ID，使所有相关日志都能通过 traceId 关联起来，
 * 实现「一点出问题，全链可追溯」。</p>
 *
 * <p><b>MDC 工作原理：</b></p>
 * <ul>
 *   <li><b>线程级上下文：</b>{@link MDC} 基于 {@link ThreadLocal}，每个线程拥有独立的诊断上下文。</li>
 *   <li><b>日志自动输出：</b>在日志模板中使用 {@code %X{traceId}} 占位符，日志框架会自动从
 *       MDC 中取出 traceId 并填充，无需在每条日志中手动拼接。</li>
 *   <li><b>请求生命周期：</b>在请求入口设置 traceId，请求结束时清理，保证线程池复用时不串扰。</li>
 * </ul>
 *
 * <p><b>DDDJava 中的追踪体系：</b></p>
 * <ul>
 *   <li>Web 层：{@code TraceIdFilter} 在 HTTP 请求入口从 {@code X-Trace-Id} 头获取或生成 traceId，
 *       写入 MDC，并在响应头回传。</li>
 *   <li>本工具类：提供 traceId 的通用操作，供非 Web 场景（MQ 消费、定时任务、异步线程）使用。</li>
 *   <li>日志模板：使用 {@code [%X{traceId}]} 输出链路 ID。</li>
 * </ul>
 *
 * <p><b>跨线程与跨服务传递：</b></p>
 * <ul>
 *   <li><b>跨服务：</b>下游服务从请求头 {@code X-Trace-Id} 复用上游 traceId，保证全链一致。</li>
 *   <li><b>跨线程（异步）：</b>线程切换时 MDC 不会自动传递，需在提交异步任务时显式捕获并传递
 *       traceId，例如使用 {@code TaskDecorator} 或在本工具辅助下手动设置。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 1. 生成并设置 traceId（适用于 MQ 消费、定时任务等非 Web 入口）
 * TraceIdUtils.setTraceId(TraceIdUtils.generateTraceId());
 * try {
 *     // 业务逻辑，日志自动携带 traceId
 *     log.info("开始处理订单");
 * } finally {
 *     TraceIdUtils.clear();   // 必须清理
 * }
 *
 * // 2. 获取当前 traceId（用于写入 MQ 消息头、传递给下游）
 * String traceId = TraceIdUtils.currentTraceId();
 * message.setHeader("X-Trace-Id", traceId);
 *
 * // 3. 异步任务中传递 traceId
 * String parentTraceId = TraceIdUtils.currentTraceId();
 * executor.submit(() -> {
 *     TraceIdUtils.setTraceId(parentTraceId);
 *     try {
 *         // 异步逻辑
 *     } finally {
 *         TraceIdUtils.clear();
 *     }
 * });
 * }</pre>
 *
 * <p><b>日志模板配置（logback）：</b></p>
 * <pre>{@code
 * <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{traceId}] %-5level %logger{36} - %msg%n</pattern>
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see MDC
 * @see com.dddjava.core.infrastructure.aop.LogAspect
 */
public final class TraceIdUtils {

    /**
     * MDC 中 traceId 的键名。
     *
     * <p>与 {@code TraceIdFilter}、{@code LogAspect} 使用的键名保持一致，
     * 确保全链路 traceId 在统一的 MDC 槽位中流转。</p>
     */
    public static final String TRACE_ID_KEY = "traceId";

    /**
     * HTTP 请求头中 traceId 的标准名称。
     */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    private TraceIdUtils() {
        // 工具类，禁止实例化
    }

    /**
     * 生成一个新的 traceId。
     *
     * <p>基于 {@link UUID} 生成，去除连字符，得到 32 位十六进制字符串。
     * 仅生成，不写入 MDC。</p>
     *
     * @return 32 位十六进制 traceId
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 获取当前线程的 traceId。
     *
     * @return 当前 traceId，未设置时返回 {@code null}
     */
    public static String currentTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }

    /**
     * 设置当前线程的 traceId。
     *
     * <p>将 traceId 写入 MDC，后续该线程的所有日志都会自动携带该 ID。
     * 调用方需在合适时机（如请求/任务结束时）调用 {@link #clear()} 清理。</p>
     *
     * @param traceId 链路追踪 ID，不能为 {@code null}
     */
    public static void setTraceId(String traceId) {
        if (traceId == null) {
            return;
        }
        MDC.put(TRACE_ID_KEY, traceId);
    }

    /**
     * 生成并设置一个新的 traceId。
     *
     * @return 新生成的 traceId
     */
    public static String generateAndSet() {
        String traceId = generateTraceId();
        MDC.put(TRACE_ID_KEY, traceId);
        return traceId;
    }

    /**
     * 清理当前线程的 traceId。
     *
     * <p><b>重要：</b>在请求或任务结束时必须调用，防止线程池复用导致 traceId 串扰与内存泄漏。</p>
     */
    public static void clear() {
        MDC.remove(TRACE_ID_KEY);
    }
}
