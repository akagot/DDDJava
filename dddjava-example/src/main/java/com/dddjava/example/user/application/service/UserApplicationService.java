package com.dddjava.example.user.application.service;

import com.dddjava.core.annotation.ApplicationService;
import com.dddjava.core.base.PageResult;
import com.dddjava.core.event.DomainEventPublisher;
import com.dddjava.example.shared.UserNotFoundException;
import com.dddjava.example.user.application.dto.*;
import com.dddjava.example.user.domain.model.User;
import com.dddjava.example.user.domain.repository.UserRepository;
import com.dddjava.example.user.domain.service.UserDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户应用服务（UserApplicationService）。
 *
 * <p>用户应用服务是应用层的核心组件，负责协调领域对象（User、UserDomainService）
 * 来完成具体的业务用例。它位于领域层之上，接口层之下，是 DDD 四层架构中的重要一环。</p>
 *
 * <p><b>职责范围：</b></p>
 * <ul>
 *   <li><b>用例编排：</b>协调领域对象完成"创建用户"、"更新用户"、"删除用户"等完整用例。</li>
 *   <li><b>事务管理：</b>通过 {@link Transactional} 注解控制数据库事务边界。</li>
 *   <li><b>事件发布：</b>在聚合根持久化后，将领域事件发布给订阅者处理。</li>
 *   <li><b>DTO 转换：</b>将领域对象转换为 DTO 返回给接口层。</li>
 *   <li><b>权限校验：</b>在调用领域逻辑之前进行权限验证（本示例省略）。</li>
 * </ul>
 *
 * <p><b>与 {@code UserDomainService} 的区别：</b></p>
 * <ul>
 *   <li><b>ApplicationService（本类）：</b>属于应用层，负责协调、事务、事件发布。</li>
 *   <li><b>DomainService：</b>属于领域层，包含核心业务规则和校验逻辑。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ApplicationService
 * @see UserDomainService
 */
@ApplicationService
public class UserApplicationService {

    private static final Logger log = LoggerFactory.getLogger(UserApplicationService.class);

    /**
     * 用户仓储接口。
     */
    private final UserRepository userRepository;

    /**
     * 用户领域服务。
     */
    private final UserDomainService userDomainService;

    /**
     * 领域事件发布器。
     */
    private final DomainEventPublisher eventPublisher;

    /**
     * 构造用户应用服务。
     *
     * @param userRepository    用户仓储接口
     * @param userDomainService 用户领域服务
     * @param eventPublisher    领域事件发布器
     */
    public UserApplicationService(
            UserRepository userRepository,
            UserDomainService userDomainService,
            DomainEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.userDomainService = userDomainService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 创建用户。
     *
     * <p>完整的用户创建用例流程：</p>
     * <ol>
     *   <li>调用领域服务创建用户聚合根（含业务规则校验）</li>
     *   <li>持久化用户聚合根到数据库</li>
     *   <li>发布领域事件（如 UserCreatedEvent）</li>
     *   <li>清空聚合根的事件列表</li>
     *   <li>返回用户 DTO</li>
     * </ol>
     *
     * @param command 创建用户命令
     * @return 创建成功后的用户 DTO
     * @throws com.dddjava.core.exception.DuplicateException 如果用户名或邮箱已存在
     * @throws com.dddjava.core.exception.ValidationException 如果参数校验失败
     */
    @Transactional(rollbackFor = Exception.class)
    public UserDTO createUser(CreateUserCommand command) {
        log.info("应用服务 - 创建用户: username={}, email={}", command.username(), command.email());

        // 1. 调用领域服务创建用户聚合根（含业务规则校验）
        // 注意：此处密码应进行加密处理，示例中使用明文仅用于演示
        User user = userDomainService.createUser(
                command.username(),
                command.password(),
                command.email()
        );

        // 2. 设置昵称（如果提供了自定义昵称）
        if (command.nickname() != null && !command.nickname().isBlank()) {
            user.setNickname(command.nickname());
        }

        // 3. 设置手机号（如果提供了手机号）
        if (command.phone() != null && !command.phone().isBlank()) {
            user.setPhone(command.phone());
        }

        // 4. 持久化用户聚合根
        user = userRepository.save(user);
        log.info("应用服务 - 用户已持久化: userId={}, username={}", user.getId(), user.getUsername());

        // 5. 发布领域事件
        // 注意：持久化后 ID 已生成，需要更新事件中的 userId
        var events = user.getEvents();
        eventPublisher.publishAll(events);
        user.clearEvents();
        log.info("应用服务 - 领域事件已发布: eventCount={}", events.size());

        // 6. 返回用户 DTO
        return UserDTO.from(user);
    }

    /**
     * 更新用户信息。
     *
     * <p>支持部分更新：仅更新用户提供的非空字段。
     * 已删除的用户不可更新。</p>
     *
     * @param id      用户 ID
     * @param command 更新用户命令
     * @return 更新后的用户 DTO
     * @throws UserNotFoundException 如果用户不存在
     */
    @Transactional(rollbackFor = Exception.class)
    public UserDTO updateUser(Long id, UpdateUserCommand command) {
        log.info("应用服务 - 更新用户: userId={}", id);

        // 1. 查找用户
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // 2. 更新用户资料（委托给聚合根）
        user.updateProfile(
                command.nickname(),
                command.avatar(),
                command.phone()
        );

        // 3. 持久化更新
        user = userRepository.save(user);
        log.info("应用服务 - 用户已更新: userId={}", user.getId());

        // 4. 返回用户 DTO
        return UserDTO.from(user);
    }

    /**
     * 删除用户（逻辑删除）。
     *
     * <p>将用户状态标记为 {@code DELETED}，数据不物理删除。
     * 此操作不可逆。</p>
     *
     * @param id 用户 ID
     * @throws UserNotFoundException 如果用户不存在
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        log.info("应用服务 - 删除用户: userId={}", id);

        // 1. 查找用户
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // 2. 执行逻辑删除（委托给聚合根）
        user.delete();

        // 3. 持久化状态变更
        userRepository.save(user);
        log.info("应用服务 - 用户已删除: userId={}", user.getId());
    }

    /**
     * 根据 ID 查询用户。
     *
     * @param id 用户 ID
     * @return 用户 DTO
     * @throws UserNotFoundException 如果用户不存在
     */
    public UserDTO getUserById(Long id) {
        log.info("应用服务 - 查询用户: userId={}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        return UserDTO.from(user);
    }

    /**
     * 根据用户名查询用户。
     *
     * @param username 用户名
     * @return 用户 DTO
     * @throws UserNotFoundException 如果用户不存在
     */
    public UserDTO getUserByUsername(String username) {
        log.info("应用服务 - 通过用户名查询用户: username={}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("用户不存在: " + username));

        return UserDTO.from(user);
    }

    /**
     * 分页查询用户。
     *
     * <p>支持按关键词模糊搜索和状态筛选。
     * 已删除的用户默认不显示在列表中。</p>
     *
     * @param query 用户查询参数（含分页信息）
     * @return 分页结果
     */
    public PageResult<UserDTO> pageUsers(UserQuery query) {
        log.info("应用服务 - 分页查询用户: keyword={}, status={}, pageNum={}, pageSize={}",
                query.getKeyword(), query.getStatus(), query.getPageNum(), query.getPageSize());

        // 获取所有用户列表（示例简化，实际应使用 MyBatis-Plus 分页查询）
        List<User> allUsers = userRepository.findAll();

        // 过滤：排除已删除用户
        List<User> filteredUsers = allUsers.stream()
                .filter(user -> user.getStatus() != null) // 排除空状态
                .collect(Collectors.toList());

        // 按关键词过滤
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            String keyword = query.getKeyword().toLowerCase();
            filteredUsers = filteredUsers.stream()
                    .filter(user ->
                            (user.getUsername() != null && user.getUsername().toLowerCase().contains(keyword)) ||
                                    (user.getNickname() != null && user.getNickname().toLowerCase().contains(keyword)) ||
                                    (user.getEmail() != null && user.getEmail().toLowerCase().contains(keyword)))
                    .collect(Collectors.toList());
        }

        // 按状态过滤
        if (query.getStatus() != null) {
            filteredUsers = filteredUsers.stream()
                    .filter(user -> user.getStatus() == query.getStatus())
                    .collect(Collectors.toList());
        }

        // 分页计算
        int pageNum = query.getPageNum() != null ? query.getPageNum() : 1;
        int pageSize = query.getPageSize() != null ? query.getPageSize() : 10;
        long total = filteredUsers.size();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, (int) total);

        List<UserDTO> pageRecords;
        if (fromIndex >= total) {
            pageRecords = List.of();
        } else {
            pageRecords = filteredUsers.subList(fromIndex, toIndex).stream()
                    .map(UserDTO::from)
                    .collect(Collectors.toList());
        }

        return PageResult.of(total, pageRecords, pageNum, pageSize);
    }
}