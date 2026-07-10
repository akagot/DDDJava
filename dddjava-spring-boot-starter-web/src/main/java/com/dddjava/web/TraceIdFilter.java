package com.dddjava.web;

import com.dddjava.autoconfigure.DDDJavaProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

/**
 * DDDJava 链路追踪 ID 过滤器。
 * <p>
 * 继承 {@link OncePerRequestFilter}，确保每个请求只执行一次过滤逻辑。
 * 在请求到达时生成唯一的 traceId 并放入 MDC（Mapped Diagnostic Context），
 * 响应时通过 {@code X-Trace-Id} 响应头返回给客户端。
 * 请求完成后自动清理 MDC 中的 traceId，防止内存泄漏。
 * </p>
 *
 * <h3>工作流程</h3>
 * <ol>
 *   <li>检查请求头中是否已有 {@code X-Trace-Id}（上游传递）</li>
 *   <li>如果有 → 复用上游的 traceId</li>
 *   <li>如果没有 → 生成新的 UUID（去掉连字符）作为 traceId</li>
 *   <li>将 traceId 放入 MDC，供日志框架和全局异常处理器使用</li>
 *   <li>将 traceId 设置到响应头 {@code X-Trace-Id}</li>
 *   <li>请求结束后从 MDC 中移除 traceId</li>
 * </ol>
 *
 * <h3>启用条件</h3>
 * 由 {@code dddjava.log.enable-trace-id=true}（默认开启）控制，
 * 如果设为 {@code false}，则 WebAutoConfiguration 不会注册此 Bean。
 *
 * <h3>日志配置示例（logback-spring.xml）</h3>
 * <pre>{@code
 * <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{traceId}] %-5level %logger{36} - %msg%n</pattern>
 * }</pre>
 * 使用 {@code %X{traceId}} 占位符即可在日志中输出链路追踪 ID。
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see OncePerRequestFilter
 */
public class TraceIdFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TraceIdFilter.class);

    /**
     * 链路追踪 ID 的 HTTP 请求头/响应头名称。
     */
    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    /**
     * MDC 中 traceId 的键名。
     */
    private static final String TRACE_ID_KEY = "traceId";

    /**
     * DDDJava 配置属性。
     */
    private final DDDJavaProperties properties;

    /**
     * 构造链路追踪过滤器。
     *
     * @param properties DDDJava 配置属性
     */
    public TraceIdFilter(DDDJavaProperties properties) {
        this.properties = properties;
    }

    /**
     * 执行过滤逻辑。
     * <p>
     * 核心流程：获取/生成 traceId → 放入 MDC → 设置响应头 → 执行后续过滤器链 → 清理 MDC。
     * 整个流程使用 try-finally 确保 MDC 在异常情况下也能被正确清理。
     * </p>
     *
     * @param request     HTTP 请求
     * @param response    HTTP 响应
     * @param filterChain 过滤器链
     * @throws ServletException 如果过滤过程中发生 Servlet 异常
     * @throws IOException      如果过滤过程中发生 I/O 异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 如果未启用链路追踪，直接放行
        if (!properties.getLog().isEnableTraceId()) {
            filterChain.doFilter(request, response);
            return;
        }

        // 获取或生成 traceId
        String traceId = resolveTraceId(request);

        try {
            // 将 traceId 放入 MDC，供后续日志和全局异常处理器使用
            MDC.put(TRACE_ID_KEY, traceId);

            // 将 traceId 设置到响应头，方便客户端追踪
            response.setHeader(TRACE_ID_HEADER, traceId);

            log.debug("[链路追踪] 请求 {} {} — traceId: {}",
                    request.getMethod(), request.getRequestURI(), traceId);

            // 继续执行后续过滤器链
            filterChain.doFilter(request, response);

        } finally {
            // 请求完成后必须清除 MDC，防止内存泄漏和线程池复用时的数据污染
            MDC.remove(TRACE_ID_KEY);
        }
    }

    /**
     * 解析或生成 traceId。
     * <p>
     * 优先从请求头 {@code X-Trace-Id} 中获取上游传递的 traceId，
     * 如果不存在则生成新的 UUID（去掉连字符，32 位十六进制字符串）。
     * 这种设计支持分布式链路追踪：前端或网关可以在请求头中传递 traceId，
     * 后端服务复用该 ID，实现跨服务追踪。
     * </p>
     *
     * @param request HTTP 请求
     * @return traceId 字符串（32 位十六进制，不含连字符）
     */
    private String resolveTraceId(HttpServletRequest request) {
        // 第一步：尝试从请求头获取上游传递的 traceId
        String traceId = request.getHeader(TRACE_ID_HEADER);

        if (traceId != null && !traceId.isEmpty()) {
            log.debug("复用上游 traceId: {}", traceId);
            return traceId;
        }

        // 第二步：生成新的 traceId（UUID 去掉连字符，32 位）
        String newTraceId = UUID.randomUUID().toString().replace("-", "");
        log.debug("生成新 traceId: {}", newTraceId);
        return newTraceId;
    }
}