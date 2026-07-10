package com.dddjava.example.user.domain.service;

import com.dddjava.core.annotation.DomainService;
import com.dddjava.core.exception.DuplicateException;
import com.dddjava.core.exception.ValidationException;
import com.dddjava.example.user.domain.model.User;
import com.dddjava.example.user.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 用户领域服务（UserDomainService）。
 *
 * <p>当某个业务逻辑不属于任何单一实体或值对象时，将其封装在领域服务中。
 * 用户领域服务负责处理跨实体的用户业务逻辑，如用户创建、密码修改、唯一性校验等。</p>
 *
 * <p><b>与 {@code UserApplicationService} 的区别：</b></p>
 * <ul>
 *   <li><b>DomainService（本类）：</b>属于领域层，包含核心业务逻辑和规则，不处理事务和权限。</li>
 *   <li><b>ApplicationService：</b>属于应用层，负责协调领域对象、管理事务、发布事件。</li>
 * </ul>
 *
 * <p><b>职责范围：</b></p>
 * <ul>
 *   <li>用户创建时的业务规则校验（唯一性检查）</li>
 *   <li>密码修改时的安全规则校验</li>
 *   <li>跨聚合的业务逻辑编排</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainService
 * @see User
 */
@DomainService
public class UserDomainService {

    private static final Logger log = LoggerFactory.getLogger(UserDomainService.class);

    /**
     * 用户仓储接口。
     * <p>通过构造函数注入，领域服务依赖仓储接口而非具体实现。</p>
     */
    private final UserRepository userRepository;

    /**
     * 构造用户领域服务。
     *
     * @param userRepository 用户仓储接口
     */
    public UserDomainService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 创建用户（领域服务）。
     *
     * <p>执行用户创建前的业务规则校验，包括：</p>
     * <ul>
     *   <li>用户名唯一性检查</li>
     *   <li>邮箱唯一性检查</li>
     *   <li>参数合法性校验</li>
     * </ul>
     *
     * <p>校验通过后，调用 {@link User#create(String, String, String)} 静态工厂方法
     * 创建用户聚合根实例。</p>
     *
     * @param username 用户名
     * @param password 密码（加密后的密文）
     * @param email    邮箱地址
     * @return 新创建的用户聚合根
     * @throws DuplicateException 如果用户名或邮箱已被占用
     * @throws ValidationException 如果参数不符合规范
     */
    public User createUser(String username, String password, String email) {
        log.info("创建用户领域服务 - 开始校验: username={}, email={}", username, email);

        // 1. 校验用户名唯一性
        validateUniqueUsername(username);

        // 2. 校验邮箱唯一性
        validateUniqueEmail(email);

        // 3. 校验密码强度
        validatePasswordStrength(password);

        // 4. 创建用户聚合根
        User user = User.create(username, password, email);

        log.info("创建用户领域服务 - 校验通过，用户聚合根已创建: username={}", username);
        return user;
    }

    /**
     * 修改用户密码（领域服务）。
     *
     * <p>对密码修改操作进行业务规则校验，包括：</p>
     * <ul>
     *   <li>旧密码验证</li>
     *   <li>新密码强度校验</li>
     *   <li>新旧密码不能相同</li>
     * </ul>
     *
     * @param user        用户聚合根
     * @param oldPassword 旧密码（加密后的密文）
     * @param newPassword 新密码（加密后的密文）
     * @throws ValidationException 如果密码校验失败
     */
    public void changePassword(User user, String oldPassword, String newPassword) {
        log.info("修改密码领域服务 - 开始校验: userId={}", user.getId());

        // 校验新密码强度
        validatePasswordStrength(newPassword);

        // 委托给用户聚合根执行密码修改
        user.changePassword(oldPassword, newPassword);

        log.info("修改密码领域服务 - 密码修改成功: userId={}", user.getId());
    }

    /**
     * 校验用户名唯一性。
     *
     * <p>查询数据库确认用户名是否已被占用，如果已存在则抛出异常。</p>
     *
     * @param username 待校验的用户名
     * @throws DuplicateException 如果用户名已被占用
     * @throws ValidationException 如果用户名为空
     */
    public void validateUniqueUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("用户名不能为空");
        }
        if (username.length() < 3 || username.length() > 20) {
            throw new ValidationException("用户名长度必须在 3-20 个字符之间");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new DuplicateException("用户名已存在: " + username);
        }
    }

    /**
     * 校验邮箱唯一性。
     *
     * <p>查询数据库确认邮箱是否已被注册，如果已存在则抛出异常。</p>
     *
     * @param email 待校验的邮箱地址
     * @throws DuplicateException 如果邮箱已被注册
     */
    private void validateUniqueEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ValidationException("邮箱不能为空");
        }
        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidationException("邮箱格式不正确");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateException("邮箱已被注册: " + email);
        }
    }

    /**
     * 校验密码强度。
     *
     * <p>密码要求：长度至少 6 位，建议包含字母和数字。</p>
     *
     * @param password 待校验的密码（加密后的密文）
     * @throws ValidationException 如果密码不符合安全要求
     */
    private void validatePasswordStrength(String password) {
        if (password == null || password.isBlank()) {
            throw new ValidationException("密码不能为空");
        }
        if (password.length() < 6) {
            throw new ValidationException("密码长度至少为 6 位");
        }
    }
}