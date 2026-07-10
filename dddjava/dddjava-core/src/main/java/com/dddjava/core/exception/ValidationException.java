package com.dddjava.core.exception;

/**
 * 数据校验异常。
 *
 * <p>当请求参数或业务数据不满足校验规则时抛出此异常。
 * 常见场景：字段为空、格式不正确、长度超出限制、数值范围不合法等。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * if (StringUtils.isBlank(username)) {
 *     throw new ValidationException("用户名不能为空");
 * }
 * if (age < 0 || age > 150) {
 *     throw new ValidationException("年龄必须在0-150之间");
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BusinessException
 * @see ErrorCode#BAD_REQUEST
 */
public class ValidationException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造数据校验异常。
     *
     * @param message 校验失败的具体描述信息
     */
    public ValidationException(String message) {
        super(ErrorCode.BAD_REQUEST, message);
    }

    /**
     * 构造数据校验异常（带附加数据）。
     *
     * @param message 校验失败的具体描述信息
     * @param data    附加数据，如校验失败的字段名和值
     */
    public ValidationException(String message, Object data) {
        super(ErrorCode.BAD_REQUEST, message, data);
    }
}