package com.dddjava.web;

import com.dddjava.core.base.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * DDDJava 统一响应体包装切面。
 * <p>
 * 实现 Spring 的 {@link ResponseBodyAdvice} 接口，在 Controller 方法返回结果
 * 写入 HTTP 响应体之前进行拦截处理。如果返回值不是 {@link R} 类型，
 * 则自动包装为 {@code R.ok(data)} 格式，确保前端始终收到统一的响应结构。
 * </p>
 *
 * <h3>包装规则</h3>
 * <ul>
 *   <li>返回值已是 {@link R} 类型 → 不包装，直接放行</li>
 *   <li>返回值为 {@code null}（void 方法） → 包装为 {@code R.ok()}</li>
 *   <li>其他任意类型 → 包装为 {@code R.ok(data)}</li>
 * </ul>
 *
 * <h3>traceId 注入</h3>
 * 包装时自动从 MDC 中读取当前请求的 traceId 并注入到 R 对象中，
 * 实现端到端的链路追踪。
 *
 * <h3>使用示例</h3>
 * <pre>{@code
 * // 原始返回: "Hello"
 * // 包装后: { "code": 200, "message": "success", "data": "Hello", "traceId": "abc123" }
 *
 * // 原始返回: R.ok(user)
 * // 包装后: 不处理，直接返回原 R 对象
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
@RestControllerAdvice
public class ResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    private static final Logger log = LoggerFactory.getLogger(ResponseBodyAdvice.class);

    /**
     * MDC 中 traceId 的键名。
     */
    private static final String TRACE_ID_KEY = "traceId";

    /**
     * 判断是否需要对此返回值进行包装。
     * <p>
     * 仅当返回值不是 {@link R} 类型或其子类时返回 {@code true}，
     * 表示需要由 {@link #beforeBodyWrite} 进行包装。
     * </p>
     *
     * @param returnType    方法返回类型
     * @param converterType 消息转换器类型
     * @return {@code true} 需要包装；{@code false} 跳过包装
     */
    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        // 如果返回值已经是 R 类型，则不需要包装
        return !R.class.isAssignableFrom(returnType.getParameterType());
    }

    /**
     * 在响应体写入前进行包装处理。
     * <p>
     * 将非 {@link R} 类型的返回值包装为 {@code R.ok(data)} 格式，
     * 并注入当前请求的 traceId。如果返回值为 {@code null}，
     * 则包装为 {@code R.ok()}（data 为 null）。
     * </p>
     *
     * @param body                  原始返回值
     * @param returnType            方法返回类型
     * @param selectedContentType   选定的内容类型
     * @param selectedConverterType 选定的消息转换器
     * @param request               HTTP 请求
     * @param response              HTTP 响应
     * @return 包装后的 R 对象
     */
    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request,
                                  ServerHttpResponse response) {
        // 获取当前请求的 traceId
        String traceId = MDC.get(TRACE_ID_KEY);

        // 构造统一响应
        R<Object> result = R.ok(body);

        // 注入 traceId（如果存在）
        if (traceId != null && !traceId.isEmpty()) {
            result.setTraceId(traceId);
        }

        log.debug("[响应包装] 原始类型={}, traceId={}",
                body != null ? body.getClass().getSimpleName() : "null", traceId);

        return result;
    }
}