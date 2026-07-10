package com.dddjava.core.exception;

/**
 * 禁止访问异常（权限不足）。
 *
 * <p>当用户已登录但权限不足，无权执行当前操作或访问当前资源时抛出此异常。
 * 与 {@link UnauthorizedException} 的区别在于：ForbiddenException 表示用户"已认证但无权限"，而 UnauthorizedException 表示用户"未认证"。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * if (!currentUser.hasPermission("user:delete")) {
 *     throw new ForbiddenException("无权删除用户");
 * }
 * if (!currentUser.isAdmin() && !order.belongsTo(currentUser.getId())) {
 *     throw new ForbiddenException("无权查看他人订单");
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BusinessException
 * @see UnauthorizedException
 * @see ErrorCode#FORBIDDEN
 */
public class ForbiddenException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造禁止访问异常。
     *
     * @param message 权限不足的具体描述信息
     */
    public ForbiddenException(String message) {
        super(ErrorCode.FORBIDDEN, message);
    }

    /**
     * 构造禁止访问异常（带附加数据）。
     *
     * @param message 权限不足的具体描述信息
     * @param data    附加数据，如需要的权限标识
     */
    public ForbiddenException(String message, Object data) {
        super(ErrorCode.FORBIDDEN, message, data);
    }
}