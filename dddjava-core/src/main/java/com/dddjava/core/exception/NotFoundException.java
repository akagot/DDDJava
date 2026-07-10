package com.dddjava.core.exception;

/**
 * 资源不存在异常。
 *
 * <p>当请求的目标资源在系统中不存在时抛出此异常。
 * 常见场景：根据ID查询数据库记录但未找到、请求的API路径不存在等。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * User user = userRepository.findById(userId);
 * if (user == null) {
 *     throw new NotFoundException("用户不存在，ID：" + userId);
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BusinessException
 * @see ErrorCode#NOT_FOUND
 */
public class NotFoundException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造资源不存在异常。
     *
     * @param message 错误描述信息，建议包含资源类型和标识
     */
    public NotFoundException(String message) {
        super(ErrorCode.NOT_FOUND, message);
    }

    /**
     * 构造资源不存在异常（带附加数据）。
     *
     * @param message 错误描述信息
     * @param data    附加数据，如查询的资源ID
     */
    public NotFoundException(String message, Object data) {
        super(ErrorCode.NOT_FOUND, message, data);
    }
}