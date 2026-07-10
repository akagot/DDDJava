package com.dddjava.example.user.domain.repository;

import com.dddjava.core.domain.repository.BaseRepository;
import com.dddjava.example.user.domain.model.User;

import java.util.Optional;

/**
 * 用户仓储接口（UserRepository）。
 *
 * <p>用户仓储是领域层定义的输出端口（Driven Port），定义了领域层对用户聚合根
 * 持久化操作的需求。基础设施层负责提供具体的持久化实现（如 MyBatis-Plus、JPA）。</p>
 *
 * <p><b>端口-适配器模式：</b></p>
 * <ul>
 *   <li><b>端口（本接口）：</b>定义在领域层，声明领域层需要的持久化能力。</li>
 *   <li><b>适配器（UserRepositoryImpl）：</b>位于基础设施层，使用 MyBatis-Plus 实现持久化。</li>
 * </ul>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>面向聚合根：</b>只操作 User 聚合根，不直接操作聚合内的值对象。</li>
 *   <li><b>领域语言：</b>方法命名使用领域术语，如 {@code findByUsername} 而非 {@code selectByUsername}。</li>
 *   <li><b>技术无关：</b>不依赖任何持久化框架，便于切换底层实现。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseRepository
 * @see User
 */
public interface UserRepository extends BaseRepository<User, Long> {

    /**
     * 根据用户名查找用户。
     *
     * <p>用户名在系统中全局唯一，此方法用于登录验证、唯一性检查等场景。</p>
     *
     * @param username 用户名，不能为 {@code null}
     * @return 包含用户的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱地址查找用户。
     *
     * <p>邮箱在系统中全局唯一，用于注册时检查邮箱是否已被占用。</p>
     *
     * @param email 邮箱地址，不能为 {@code null}
     * @return 包含用户的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    Optional<User> findByEmail(String email);

    /**
     * 根据手机号码查找用户。
     *
     * <p>手机号在系统中全局唯一，用于注册时检查手机号是否已被占用。</p>
     *
     * @param phone 手机号码，不能为 {@code null}
     * @return 包含用户的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    Optional<User> findByPhone(String phone);
}