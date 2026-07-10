package com.dddjava.core.base;

import com.dddjava.core.exception.ErrorCode;
import lombok.Builder;
import lombok.Data;
import org.slf4j.MDC;

import java.io.Serializable;

/**
 * 统一响应结果封装类。
 *
 * <p>R（Result）是 DDDJava 框架中的统一响应模型，所有 API 接口的返回值都应使用此类进行包装。
 * 借鉴了 Furion 框架的设计理念，提供链式调用和 Builder 模式，简化接口开发。</p>
 *
 * <p><b>响应结构：</b></p>
 * <ul>
 *   <li><b>code：</b>业务状态码，{@code 0} 表示成功，非 0 表示异常。参见 {@link ErrorCode}。</li>
 *   <li><b>message：</b>响应消息，成功时为 {@code "操作成功"}，失败时为具体的错误描述。</li>
 *   <li><b>data：</b>响应数据，泛型类型，可以是任意对象。</li>
 *   <li><b>timestamp：</b>响应时间戳（毫秒），用于日志追踪和性能分析。</li>
 *   <li><b>traceId：</b>链路追踪ID，从 SLF4J MDC 中自动获取，用于分布式链路追踪。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 成功响应 - 无数据
 * return R.ok();
 *
 * // 成功响应 - 带数据
 * return R.ok(userDTO);
 *
 * // 成功响应 - 自定义消息和数据
 * return R.ok("登录成功", tokenDTO);
 *
 * // 失败响应 - 简单消息
 * return R.fail("用户名或密码错误");
 *
 * // 失败响应 - 自定义状态码
 * return R.fail(ErrorCode.UNAUTHORIZED, "未授权访问");
 *
 * // 失败响应 - 自定义状态码和数据
 * return R.fail(ErrorCode.NOT_FOUND, "用户不存在", null);
 * }</pre>
 *
 * @param <T> 响应数据的类型
 * @author DDDJava Team
 * @since 1.0.0
 * @see ErrorCode
 */
@Data
@Builder
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 默认成功消息 */
    private static final String DEFAULT_SUCCESS_MESSAGE = "操作成功";
    /** 默认失败消息 */
    private static final String DEFAULT_FAIL_MESSAGE = "操作失败";
    /** MDC中TraceId的Key */
    private static final String TRACE_ID_KEY = "traceId";

    /**
     * 业务状态码。
     * <p>{@code 0} 表示成功，其他值参见 {@link ErrorCode}。</p>
     */
    private Integer code;

    /**
     * 响应消息。
     * <p>成功时为 "操作成功"，失败时为具体的错误信息。</p>
     */
    private String message;

    /**
     * 响应数据。
     * <p>可以是任意类型的对象，无数据时为 {@code null}。</p>
     */
    private T data;

    /**
     * 响应时间戳（毫秒）。
     * <p>用于记录响应生成的时间点，便于日志追踪和性能分析。</p>
     */
    private Long timestamp;

    /**
     * 链路追踪ID。
     * <p>从 SLF4J MDC（Mapped Diagnostic Context）中自动获取，
     * 用于在分布式系统中追踪一次完整的请求链路。</p>
     */
    private String traceId;

    // ==================== 静态工厂方法 ====================

    /**
     * 成功响应 - 无数据。
     *
     * <p>返回状态码为 0，消息为 "操作成功" 的成功响应。</p>
     *
     * @param <T> 数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok() {
        return ok(DEFAULT_SUCCESS_MESSAGE, null);
    }

    /**
     * 成功响应 - 带数据。
     *
     * <p>返回状态码为 0，消息为 "操作成功"，附带指定数据的成功响应。</p>
     *
     * @param data 响应数据
     * @param <T>  数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(T data) {
        return ok(DEFAULT_SUCCESS_MESSAGE, data);
    }

    /**
     * 成功响应 - 自定义消息和数据。
     *
     * @param msg  成功消息
     * @param data 响应数据
     * @param <T>  数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(String msg, T data) {
        return build(ErrorCode.SUCCESS, msg, data);
    }

    /**
     * 失败响应 - 简单消息。
     *
     * <p>返回状态码为 500，附带指定错误消息的失败响应。</p>
     *
     * @param msg 错误消息
     * @param <T> 数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(String msg) {
        return fail(ErrorCode.INTERNAL_ERROR, msg, null);
    }

    /**
     * 失败响应 - 自定义状态码和消息。
     *
     * @param code 业务状态码，参见 {@link ErrorCode}
     * @param msg  错误消息
     * @param <T>  数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(int code, String msg) {
        return fail(code, msg, null);
    }

    /**
     * 失败响应 - 自定义状态码、消息和数据。
     *
     * @param code 业务状态码，参见 {@link ErrorCode}
     * @param msg  错误消息
     * @param data 响应数据（通常为 {@code null}）
     * @param <T>  数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(int code, String msg, T data) {
        return build(code, msg, data);
    }

    /**
     * 构建统一的响应对象。
     *
     * <p>内部方法，统一构造响应对象，自动填充时间戳和链路追踪ID。</p>
     *
     * @param code 业务状态码
     * @param msg  响应消息
     * @param data 响应数据
     * @param <T>  数据类型
     * @return 构建完成的响应对象
     */
    private static <T> R<T> build(int code, String msg, T data) {
        return R.<T>builder()
                .code(code)
                .message(msg)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .traceId(MDC.get(TRACE_ID_KEY))
                .build();
    }
}