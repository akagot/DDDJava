package com.dddjava.core.exception;

import lombok.Getter;

/**
 * 业务异常基类。
 *
 * <p>BusinessException 是 DDDJava 框架中所有业务异常的根类，继承自 {@link RuntimeException}，
 * 因此业务异常均为非受检异常（Unchecked Exception），无需在方法签名中显式声明 throws。</p>
 *
 * <p><b>设计理念：</b></p>
 * <ul>
 *   <li><b>业务驱动：</b>异常应由业务规则触发，而非技术细节。每个异常都携带明确的业务状态码和描述。</li>
 *   <li><b>非受检：</b>继承 RuntimeException，避免异常声明污染代码，由全局异常处理器统一捕获处理。</li>
 *   <li><b>可扩展：</b>通过 {@code data} 字段可携带额外的业务数据，便于前端展示或日志记录。</li>
 *   <li><b>语义化子类：</b>提供 NotFoundException、ValidationException 等语义化子类，让异常类型即文档。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 直接抛出
 * throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
 *
 * // 使用语义化子类
 * throw new NotFoundException("订单不存在");
 * throw new ValidationException("邮箱格式不正确");
 * throw new DuplicateException("用户名已存在");
 * throw new UnauthorizedException("登录已过期，请重新登录");
 * throw new ForbiddenException("无权删除该资源");
 *
 * // 全局异常处理器中统一捕获
 * @ExceptionHandler(BusinessException.class)
 * public R<?> handleBusinessException(BusinessException e) {
 *     return R.fail(e.getCode(), e.getMessage());
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ErrorCode
 * @see NotFoundException
 * @see ValidationException
 * @see DuplicateException
 * @see UnauthorizedException
 * @see ForbiddenException
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 业务错误码。
     * <p>对应 {@link ErrorCode} 中定义的常量，用于标识异常类型。</p>
     */
    private final int code;

    /**
     * 异常附加数据。
     * <p>可携带与异常相关的业务数据，如校验失败的字段信息、冲突的资源ID等。</p>
     */
    private final Object data;

    /**
     * 构造业务异常。
     *
     * @param code    业务错误码，参见 {@link ErrorCode}
     * @param message 错误描述信息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.data = null;
    }

    /**
     * 构造业务异常（带附加数据）。
     *
     * @param code    业务错误码，参见 {@link ErrorCode}
     * @param message 错误描述信息
     * @param data    异常附加数据
     */
    public BusinessException(int code, String message, Object data) {
        super(message);
        this.code = code;
        this.data = data;
    }
}