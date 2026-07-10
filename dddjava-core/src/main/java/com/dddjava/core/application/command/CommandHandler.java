package com.dddjava.core.application.command;

import com.dddjava.core.base.BaseCommand;

/**
 * CQRS 命令处理器（CommandHandler）泛型接口。
 *
 * <p>在 CQRS（命令查询职责分离）架构中，CommandHandler 负责处理特定的命令。
 * 每个 CommandHandler 对应一个具体的命令类型，封装了该命令的业务处理逻辑。
 * 命令处理器通常由应用服务（ApplicationService）实现，也可以通过独立的 Handler 类实现。</p>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>单一职责：</b>一个 CommandHandler 只处理一种类型的命令，保持代码聚焦。</li>
 *   <li><b>泛型约束：</b>通过泛型参数明确声明可处理的命令类型和返回值类型，编译期类型安全。</li>
 *   <li><b>Spring 集成：</b>使用 {@link Component} 注解标记，自动注册为 Spring Bean，由 CommandBus 通过
 *       应用上下文自动发现和调用。</li>
 *   <li><b>事务管理：</b>命令处理通常涉及数据库写操作，应在事务范围内执行。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Component
 * public class CreateUserCommandHandler implements CommandHandler<CreateUserCommand, Long> {
 *
 *     private final UserRepository userRepository;
 *     private final PasswordEncoder passwordEncoder;
 *
 *     public CreateUserCommandHandler(UserRepository userRepository, PasswordEncoder passwordEncoder) {
 *         this.userRepository = userRepository;
 *         this.passwordEncoder = passwordEncoder;
 *     }
 *
 *     @Override
 *     @Transactional
 *     public Long handle(CreateUserCommand command) {
 *         // 1. 参数校验
 *         Assert.notEmpty(command.getUsername(), "用户名不能为空");
 *         Assert.isTrue(!userRepository.existsByUsername(command.getUsername()),
 *                 () -> new DuplicateException("用户名已存在"));
 *
 *         // 2. 创建领域对象
 *         User user = User.create(command.getUsername(), command.getEmail(),
 *                 passwordEncoder.encode(command.getPassword()));
 *
 *         // 3. 持久化聚合根
 *         userRepository.save(user);
 *
 *         // 4. 发布领域事件
 *         user.getEvents().forEach(eventPublisher::publish);
 *         user.clearEvents();
 *
 *         return user.getId();
 *     }
 * }
 * }</pre>
 *
 * @param <C> 命令类型，必须继承 {@link BaseCommand}
 * @param <R> 命令执行后的返回值类型。如果命令不需要返回值，可设为 {@code Void}
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseCommand
 * @see CommandBus
 */
public interface CommandHandler<C extends BaseCommand, R> {

    /**
     * 处理指定的命令。
     *
     * <p>执行命令对应的业务逻辑，在事务范围内完成领域对象的创建、修改和持久化。
     * 命令处理完成后应返回结果，供调用方（如 Controller）获取执行结果。</p>
     *
     * <p><b>实现注意事项：</b></p>
     * <ul>
     *   <li>建议在方法上添加 {@code @Transactional} 注解，确保数据一致性。</li>
     *   <li>涉及多个聚合的操作，应通过领域事件实现最终一致性。</li>
     *   <li>异常情况应抛出 {@link com.dddjava.core.exception.BusinessException} 及其子类，
     *       由全局异常处理器统一处理。</li>
     * </ul>
     *
     * @param command 要处理的命令对象，不能为 {@code null}
     * @return 命令执行结果，如果命令无返回值可返回 {@code null}
     * @throws com.dddjava.core.exception.BusinessException 业务规则校验失败时抛出
     */
    R handle(C command);
}