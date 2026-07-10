package com.dddjava.example.shared;

import com.dddjava.core.exception.NotFoundException;

/**
 * 用户不存在异常（UserNotFoundException）。
 *
 * <p>当根据 ID、用户名、邮箱等条件查询用户但未找到时抛出此异常。
 * 继承自 {@link NotFoundException}，自动携带 HTTP 404 错误码。</p>
 *
 * <p><b>使用场景：</b></p>
 * <ul>
 *   <li>根据 ID 查询用户时，用户不存在。</li>
 *   <li>根据用户名查询用户时，用户不存在。</li>
 *   <li>更新/删除操作时，目标用户已被删除。</li>
 *   <li>登录验证时，用户名对应的用户不存在。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * User user = userRepository.findById(userId)
 *         .orElseThrow(() -> new UserNotFoundException(userId));
 *
 * User user = userRepository.findByUsername(username)
 *         .orElseThrow(() -> new UserNotFoundException("用户不存在: " + username));
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see NotFoundException
 */
public class UserNotFoundException extends NotFoundException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造用户不存在异常（根据用户 ID）。
     *
     * @param userId 用户 ID
     */
    public UserNotFoundException(Long userId) {
        super("用户不存在，ID: " + userId, userId);
    }

    /**
     * 构造用户不存在异常（自定义消息）。
     *
     * @param message 错误描述信息
     */
    public UserNotFoundException(String message) {
        super(message);
    }
}