package com.dddjava.core.exception;

/**
 * 未授权异常（未登录）。
 *
 * <p>当用户未登录或登录凭证已过期时抛出此异常。
 * 与 {@link ForbiddenException} 的区别在于：UnauthorizedException 表示用户"未认证"，
 * 而 ForbiddenException 表示用户"已认证但无权限"。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * String token = request.getHeader("Authorization");
 * if (token == null || tokenService.isExpired(token)) {
 *     throw new UnauthorizedException("登录已过期，请重新登录");
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BusinessException
 * @see ForbiddenException
 * @see ErrorCode#UNAUTHORIZED
 */
public class UnauthorizedException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造未授权异常。
     *
     * @param message 未授权的具体描述信息
     */
    public UnauthorizedException(String message) {
        super(ErrorCode.UNAUTHORIZED, message);
    }

    /**
     * 构造未授权异常（带附加数据）。
     *
     * @param message 未授权的具体描述信息
     * @param data    附加数据
     */
    public UnauthorizedException(String message, Object data) {
        super(ErrorCode.UNAUTHORIZED, message, data);
    }
}