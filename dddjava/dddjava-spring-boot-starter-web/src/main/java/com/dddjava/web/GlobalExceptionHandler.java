package com.dddjava.web;

import com.dddjava.autoconfigure.DDDJavaProperties;
import com.dddjava.core.exception.BusinessException;
import com.dddjava.core.base.R;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * DDDJava 全局异常处理器。
 * <p>
 * 使用 {@code @RestControllerAdvice} 拦截所有 Controller 层抛出的异常，
 * 统一转换为 {@link R#fail()} 格式的 JSON 响应，确保前端收到一致的错误结构。
 * 通过 MDC 中的 traceId 关联日志与响应，便于问题排查。
 * </p>
 *
 * <h3>异常处理优先级</h3>
 * <ol>
 *   <li>{@link BusinessException} 及其子类 — 业务异常（含错误码和业务消息）</li>
 *   <li>{@link MethodArgumentNotValidException} — 请求体参数校验失败（@Valid）</li>
 *   <li>{@link ConstraintViolationException} — 方法参数校验失败（@Validated）</li>
 *   <li>{@link HttpMessageNotReadableException} — 请求体 JSON 解析失败</li>
 *   <li>{@link MissingServletRequestParameterException} — 缺少必填请求参数</li>
 *   <li>{@link NoHandlerFoundException} — 404 未找到处理器</li>
 *   <li>{@link Exception} — 兜底处理（未知异常，HTTP 500）</li>
 * </ol>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * MDC 中 traceId 的键名。
     */
    private static final String TRACE_ID_KEY = "traceId";

    /**
     * DDDJava 配置属性，用于控制是否返回详细错误信息。
     */
    private final DDDJavaProperties properties;

    /**
     * 构造全局异常处理器。
     *
     * @param properties DDDJava 配置属性（不可为 null）
     */
    public GlobalExceptionHandler(DDDJavaProperties properties) {
        this.properties = properties;
    }

    // ==================== 业务异常处理 ====================

    /**
     * 处理业务异常及其所有子类。
     * <p>
     * {@link BusinessException} 是 DDDJava 框架中所有业务异常的基类，
     * 包含错误码（code）和业务消息（message）。此方法统一捕获所有业务异常，
     * 返回 HTTP 200 但业务状态码为失败的结构，不修改 HTTP 状态码。
     * </p>
     *
     * @param e 业务异常实例
     * @return 包含错误码和错误消息的 R 对象
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleBusinessException(BusinessException e) {
        // 根据配置决定是否记录详细堆栈
        if (properties.getException().isEnableDetailMessage()) {
            log.error("[业务异常] code={}, message={}, traceId={}",
                    e.getCode(), e.getMessage(), currentTraceId(), e);
        } else {
            log.warn("[业务异常] code={}, message={}, traceId={}",
                    e.getCode(), e.getMessage(), currentTraceId());
        }
        return R.fail(e.getCode(), e.getMessage());
    }

    // ==================== 参数校验异常处理 ====================

    /**
     * 处理请求体参数校验失败异常（@Valid / @Validated）。
     * <p>
     * 当 Controller 方法参数使用 {@code @Valid} 或 {@code @Validated} 注解，
     * 且请求体中的字段不符合校验规则时，Spring 会抛出此异常。
     * 此方法提取第一个校验失败的错误信息返回给前端。
     * </p>
     *
     * @param e 方法参数校验异常
     * @return 包含校验错误信息的 R 对象
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        // 提取第一个字段校验失败的错误信息
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .orElse("参数校验失败");

        log.warn("[参数校验失败] message={}, traceId={}", message, currentTraceId());
        return R.fail(400, message);
    }

    /**
     * 处理方法参数校验失败异常（@Validated 在类级别）。
     * <p>
     * 当在 Controller 类上使用 {@code @Validated} 注解校验方法参数时，
     * 校验失败会抛出 {@link ConstraintViolationException}。
     * </p>
     *
     * @param e 约束违反异常
     * @return 包含校验错误信息的 R 对象
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .findFirst()
                .map(ConstraintViolation::getMessage)
                .orElse("参数校验失败");

        log.warn("[约束校验失败] message={}, traceId={}", message, currentTraceId());
        return R.fail(400, message);
    }

    // ==================== 请求解析异常处理 ====================

    /**
     * 处理 HTTP 请求体不可读异常。
     * <p>
     * 当请求体的 JSON 格式错误、类型不匹配或请求体为空时，
     * Spring 会抛出 {@link HttpMessageNotReadableException}。
     * 此方法返回友好的错误提示，避免暴露内部细节。
     * </p>
     *
     * @param e 请求体解析异常
     * @return 包含错误提示的 R 对象
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("[请求体解析失败] message={}, traceId={}", e.getMessage(), currentTraceId());
        return R.fail(400, "请求体格式错误，请检查 JSON 数据格式");
    }

    /**
     * 处理缺少必填请求参数异常。
     * <p>
     * 当请求缺少 {@code @RequestParam(required = true)} 标注的必填参数时抛出。
     * </p>
     *
     * @param e 缺少请求参数异常
     * @return 包含错误提示的 R 对象
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleMissingServletRequestParameter(MissingServletRequestParameterException e) {
        log.warn("[缺少请求参数] param={}, traceId={}", e.getParameterName(), currentTraceId());
        return R.fail(400, "缺少必填参数: " + e.getParameterName());
    }

    // ==================== 404 处理 ====================

    /**
     * 处理 404 未找到处理器异常。
     * <p>
     * 当请求的 URL 路径没有匹配的 Controller 方法时抛出。
     * 需要在 application.yml 中配置 {@code spring.mvc.throw-exception-if-no-handler-found=true}
     * 和 {@code spring.web.resources.add-mappings=false} 才能生效。
     * </p>
     *
     * @param e 未找到处理器异常
     * @return 包含 404 错误信息的 R 对象
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public R<Void> handleNoHandlerFound(NoHandlerFoundException e) {
        log.warn("[接口不存在] method={}, url={}, traceId={}",
                e.getHttpMethod(), e.getRequestURL(), currentTraceId());
        return R.fail(404, "请求的接口不存在: " + e.getRequestURL());
    }

    // ==================== 兜底异常处理 ====================

    /**
     * 处理所有未被上述处理器捕获的异常（兜底处理）。
     * <p>
     * 此方法作为最后的防线，捕获所有未知异常，返回 HTTP 500 内部服务器错误。
     * 根据 {@code dddjava.exception.enable-detail-message} 配置决定是否
     * 在响应中包含详细的异常堆栈信息。
     * </p>
     *
     * @param e 未知异常
     * @return 包含错误信息的 R 对象
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<Void> handleException(Exception e) {
        String traceId = currentTraceId();

        if (properties.getException().isEnableDetailMessage()) {
            log.error("[系统异常] message={}, traceId={}", e.getMessage(), traceId, e);
            return R.fail(500, "系统内部错误: " + e.getMessage());
        } else {
            log.error("[系统异常] type={}, message={}, traceId={}",
                    e.getClass().getSimpleName(), e.getMessage(), traceId);
            return R.fail(500, "系统内部错误，请联系管理员");
        }
    }

    // ==================== 内部工具方法 ====================

    /**
     * 获取当前请求的链路追踪 ID。
     * <p>
     * 从 MDC（Mapped Diagnostic Context）中读取 traceId，
     * 如果不存在则返回 "N/A"。
     * </p>
     *
     * @return 当前 traceId 或 "N/A"
     */
    private String currentTraceId() {
        String traceId = MDC.get(TRACE_ID_KEY);
        return traceId != null ? traceId : "N/A";
    }
}