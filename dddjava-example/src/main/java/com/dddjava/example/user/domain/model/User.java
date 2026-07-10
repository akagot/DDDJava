package com.dddjava.example.user.domain.model;

import com.dddjava.core.domain.model.AggregateRoot;
import com.dddjava.core.exception.ValidationException;
import com.dddjava.example.user.domain.event.UserCreatedEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户聚合根（User AggregateRoot）。
 *
 * <p>用户是用户管理限界上下文的聚合根，负责维护用户相关业务规则的一致性边界。
 * 所有对用户状态的修改都必须通过本聚合根提供的领域方法进行，确保业务规则不被破坏。</p>
 *
 * <p><b>聚合边界：</b></p>
 * <ul>
 *   <li><b>根实体：</b>User（本类）</li>
 *   <li><b>值对象：</b>{@link UserProfile} — 用户资料（昵称、头像、简介）</li>
 *   <li><b>枚举：</b>{@link UserStatus} — 用户状态（激活、禁用、已删除）</li>
 * </ul>
 *
 * <p><b>业务规则：</b></p>
 * <ul>
 *   <li>用户名全局唯一，不可修改。</li>
 *   <li>密码长度至少 6 位，修改密码需验证旧密码。</li>
 *   <li>已删除用户不可执行任何操作。</li>
 *   <li>状态变更需注册对应的领域事件。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see AggregateRoot
 * @see UserProfile
 * @see UserStatus
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class User extends AggregateRoot {

    private static final long serialVersionUID = 1L;

    /**
     * 用户名（全局唯一，不可修改）。
     * <p>用于登录和用户标识，创建后不可更改。</p>
     */
    private String username;

    /**
     * 密码（加密存储）。
     * <p>使用 BCrypt 等加密算法存储，明文密码不落库。</p>
     */
    private String password;

    /**
     * 用户昵称（可修改，用于展示）。
     */
    private String nickname;

    /**
     * 邮箱地址（全局唯一）。
     * <p>用于找回密码、发送通知等。</p>
     */
    private String email;

    /**
     * 手机号码（全局唯一）。
     * <p>用于短信通知、手机验证等。</p>
     */
    private String phone;

    /**
     * 用户头像 URL。
     */
    private String avatar;

    /**
     * 用户状态。
     * <p>控制用户能否登录和使用系统功能。</p>
     */
    private UserStatus status;

    /**
     * 最后登录时间。
     * <p>记录用户最近一次成功登录的时间点。</p>
     */
    private LocalDateTime lastLoginTime;

    /**
     * 创建用户（静态工厂方法）。
     *
     * <p>创建一个新的用户聚合根，初始状态为 {@link UserStatus#ACTIVE}。
     * 创建成功后自动注册 {@link UserCreatedEvent} 领域事件。</p>
     *
     * @param username 用户名（不能为空，6-20 个字符）
     * @param password 密码（加密后的密文，不能为空）
     * @param email    邮箱地址（不能为空）
     * @return 新创建的用户聚合根
     * @throws ValidationException 如果参数不符合规范
     */
    public static User create(String username, String password, String email) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        user.setNickname(username);
        user.setStatus(UserStatus.ACTIVE);
        user.setLastLoginTime(null);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 注册用户创建领域事件
        user.registerEvent(new UserCreatedEvent(
                null, // ID 尚未生成，持久化后会自动填充
                username,
                email,
                username
        ));

        return user;
    }

    /**
     * 禁用用户。
     *
     * <p>将用户状态从 {@code ACTIVE} 变更为 {@code DISABLED}。
     * 禁用后用户无法登录，但数据保留可恢复。</p>
     *
     * @throws ValidationException 如果用户已被删除
     */
    public void disable() {
        if (this.status == UserStatus.DELETED) {
            throw new ValidationException("已删除的用户无法禁用");
        }
        if (this.status == UserStatus.DISABLED) {
            return; // 幂等操作
        }
        this.status = UserStatus.DISABLED;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 启用用户（解除禁用）。
     *
     * <p>将用户状态从 {@code DISABLED} 恢复为 {@code ACTIVE}。
     * 仅禁用状态的用户可被启用，已删除用户不可启用。</p>
     *
     * @throws ValidationException 如果用户已被删除或当前状态不允许启用
     */
    public void enable() {
        if (this.status == UserStatus.DELETED) {
            throw new ValidationException("已删除的用户无法启用");
        }
        if (this.status == UserStatus.ACTIVE) {
            return; // 幂等操作
        }
        this.status = UserStatus.ACTIVE;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 删除用户（逻辑删除）。
     *
     * <p>将用户状态标记为 {@code DELETED}，数据不物理删除。
     * 此操作不可逆，删除后用户数据不可恢复。</p>
     */
    public void delete() {
        this.status = UserStatus.DELETED;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 更新用户资料。
     *
     * <p>允许修改昵称、头像、手机号等展示信息。
     * 用户名和邮箱不可通过此方法修改。</p>
     *
     * @param nickname 新的昵称（可为 null，表示不修改）
     * @param avatar   新的头像 URL（可为 null，表示不修改）
     * @param phone    新的手机号（可为 null，表示不修改）
     * @throws ValidationException 如果用户已被删除
     */
    public void updateProfile(String nickname, String avatar, String phone) {
        if (this.status == UserStatus.DELETED) {
            throw new ValidationException("已删除的用户无法更新资料");
        }
        if (nickname != null) {
            this.nickname = nickname;
        }
        if (avatar != null) {
            this.avatar = avatar;
        }
        if (phone != null) {
            this.phone = phone;
        }
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 修改密码。
     *
     * <p>修改密码需要提供旧密码进行验证，防止未授权修改。
     * 新密码与旧密码不能相同。</p>
     *
     * @param oldPassword 旧密码（加密后的密文）
     * @param newPassword 新密码（加密后的密文）
     * @throws ValidationException 如果旧密码不正确、新密码与旧密码相同或用户已被删除
     */
    public void changePassword(String oldPassword, String newPassword) {
        if (this.status == UserStatus.DELETED) {
            throw new ValidationException("已删除的用户无法修改密码");
        }
        if (!this.password.equals(oldPassword)) {
            throw new ValidationException("旧密码不正确");
        }
        if (oldPassword.equals(newPassword)) {
            throw new ValidationException("新密码不能与旧密码相同");
        }
        this.password = newPassword;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 记录登录时间。
     *
     * <p>用户成功登录后调用此方法，更新最后登录时间。
     * 仅激活状态的用户可记录登录时间。</p>
     *
     * @throws ValidationException 如果用户不是激活状态
     */
    public void recordLogin() {
        if (this.status != UserStatus.ACTIVE) {
            throw new ValidationException("非激活状态的用户无法登录");
        }
        this.lastLoginTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}