package com.dddjava.example.user.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dddjava.example.user.domain.model.User;
import com.dddjava.example.user.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户仓储实现（UserRepositoryImpl）。
 *
 * <p>UserRepositoryImpl 是 {@link UserRepository} 接口的 MyBatis-Plus 实现，
 * 位于基础设施层。它将领域层的仓储接口与 MyBatis-Plus 持久化技术进行适配，
 * 实现了端口-适配器架构中的适配器（Adapter）角色。</p>
 *
 * <p><b>端口-适配器架构：</b></p>
 * <ul>
 *   <li><b>端口（UserRepository）：</b>定义在领域层，声明领域层需要的持久化能力。</li>
 *   <li><b>适配器（本类）：</b>位于基础设施层，使用 MyBatis-Plus 实现端口。</li>
 * </ul>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>单一职责：</b>本类仅负责持久化操作，不包含任何业务逻辑。</li>
 *   <li><b>依赖倒置：</b>领域层定义接口，基础设施层实现接口，领域层不依赖基础设施层。</li>
 *   <li><b>技术隔离：</b>更换持久化技术（如切换到 JPA）只需修改本类，领域层不受影响。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see UserRepository
 * @see UserMapper
 */
@Repository
public class UserRepositoryImpl implements UserRepository {

    private static final Logger log = LoggerFactory.getLogger(UserRepositoryImpl.class);

    /**
     * MyBatis-Plus 用户 Mapper。
     */
    private final UserMapper userMapper;

    /**
     * 构造用户仓储实现。
     *
     * @param userMapper MyBatis-Plus 用户 Mapper
     */
    public UserRepositoryImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 保存用户聚合根（新增或更新）。
     *
     * <p>如果用户 ID 为 null，则执行新增操作（INSERT）；
     * 如果用户 ID 不为 null，则执行更新操作（UPDATE）。
     * MyBatis-Plus 的 saveOrUpdate 方法会自动判断。</p>
     *
     * @param user 要保存的用户聚合根，不能为 {@code null}
     * @return 保存后的用户聚合根（包含生成的 ID 等字段）
     */
    @Override
    public User save(User user) {
        if (user.getId() == null) {
            // 新增操作：ID 由雪花算法生成
            userMapper.insert(user);
            log.debug("用户仓储 - 新增用户: userId={}, username={}", user.getId(), user.getUsername());
        } else {
            // 更新操作
            userMapper.updateById(user);
            log.debug("用户仓储 - 更新用户: userId={}, username={}", user.getId(), user.getUsername());
        }
        return user;
    }

    /**
     * 根据 ID 查找用户。
     *
     * <p>通过用户唯一标识查找用户聚合根。如果找不到，返回空 Optional。</p>
     *
     * @param id 用户 ID，不能为 {@code null}
     * @return 包含用户的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    @Override
    public Optional<User> findById(Long id) {
        User user = userMapper.selectById(id);
        return Optional.ofNullable(user);
    }

    /**
     * 查找所有用户。
     *
     * <p>返回系统中所有用户列表。注意：数据量较大时应使用分页查询，
     * 避免一次性加载过多数据导致内存溢出。</p>
     *
     * @return 用户列表，如果没有数据则返回空列表
     */
    @Override
    public List<User> findAll() {
        return userMapper.selectList(null);
    }

    /**
     * 根据 ID 删除用户（物理删除）。
     *
     * <p>注意：此方法执行物理删除，直接从数据库中移除记录。
     * 业务上推荐使用逻辑删除（通过聚合根的 delete() 方法），
     * 此方法仅用于测试或特殊场景。</p>
     *
     * @param id 用户 ID，不能为 {@code null}
     */
    @Override
    public void deleteById(Long id) {
        userMapper.deleteById(id);
        log.debug("用户仓储 - 物理删除用户: userId={}", id);
    }

    /**
     * 判断指定 ID 的用户是否存在。
     *
     * <p>用于快速检查用户是否存在，无需加载完整的用户数据。</p>
     *
     * @param id 用户 ID，不能为 {@code null}
     * @return {@code true} 如果用户存在，否则 {@code false}
     */
    @Override
    public boolean existsById(Long id) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getId, id)
        ) > 0;
    }

    /**
     * 根据用户名查找用户。
     *
     * <p>用户名在系统中全局唯一，使用 MyBatis-Plus 的 LambdaQueryWrapper
     * 构建类型安全的查询条件。</p>
     *
     * @param username 用户名，不能为 {@code null}
     * @return 包含用户的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    @Override
    public Optional<User> findByUsername(String username) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        return Optional.ofNullable(user);
    }

    /**
     * 根据邮箱地址查找用户。
     *
     * <p>邮箱在系统中全局唯一，用于注册时检查邮箱是否已被占用。</p>
     *
     * @param email 邮箱地址，不能为 {@code null}
     * @return 包含用户的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    @Override
    public Optional<User> findByEmail(String email) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getEmail, email)
        );
        return Optional.ofNullable(user);
    }

    /**
     * 根据手机号码查找用户。
     *
     * <p>手机号在系统中全局唯一，用于注册时检查手机号是否已被占用。</p>
     *
     * @param phone 手机号码，不能为 {@code null}
     * @return 包含用户的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    @Override
    public Optional<User> findByPhone(String phone) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
        );
        return Optional.ofNullable(user);
    }
}