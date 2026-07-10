package com.dddjava.core.exception;

/**
 * 数据重复异常。
 *
 * <p>当尝试创建或修改的数据与系统中已存在的数据产生唯一性冲突时抛出此异常。
 * 常见场景：用户名已存在、邮箱已注册、订单号重复、唯一索引冲突等。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * if (userRepository.existsByUsername(username)) {
 *     throw new DuplicateException("用户名已存在：" + username);
 * }
 * if (userRepository.existsByEmail(email)) {
 *     throw new DuplicateException("邮箱已被注册：" + email);
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BusinessException
 * @see ErrorCode#CONFLICT
 */
public class DuplicateException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造数据重复异常。
     *
     * @param message 冲突的具体描述信息，建议包含冲突的字段名和值
     */
    public DuplicateException(String message) {
        super(ErrorCode.CONFLICT, message);
    }

    /**
     * 构造数据重复异常（带附加数据）。
     *
     * @param message 冲突的具体描述信息
     * @param data    附加数据，如冲突的字段名和值
     */
    public DuplicateException(String message, Object data) {
        super(ErrorCode.CONFLICT, message, data);
    }
}