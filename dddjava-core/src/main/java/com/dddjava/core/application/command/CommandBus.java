package com.dddjava.core.application.command;

import com.dddjava.core.base.BaseCommand;

/**
 * CQRS 命令总线（CommandBus）接口。
 *
 * <p>CommandBus 是 CQRS 架构中命令分发的核心组件，负责将命令路由到对应的
 * {@link CommandHandler} 执行。调用方只需将命令对象提交给命令总线，无需关心
 * 具体的处理器实现，实现了命令的发送者与处理者之间的解耦。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>命令路由：</b>根据命令类型自动查找匹配的 {@link CommandHandler}，并将命令派发到对应的处理器。</li>
 *   <li><b>类型安全：</b>通过泛型确保命令与处理器的类型匹配，编译期即可发现类型错误。</li>
 *   <li><b>解耦：</b>命令的发送者（Controller）与接收者（Handler）之间无直接依赖关系。</li>
 *   <li><b>扩展点：</b>可在命令分派前后插入拦截器（如日志、性能监控、权限校验等）。</li>
 * </ul>
 *
 * <p><b>实现原理：</b></p>
 * <p>默认实现通过 Spring 的 {@link org.springframework.context.ApplicationContext} 查找所有
 * 实现了 {@link CommandHandler} 接口的 Bean，利用泛型类型信息匹配命令类型与处理器。
 * 具体实现使用 {@link org.springframework.core.ResolvableType} 解析泛型参数，
 * 找到能处理该命令类型的唯一处理器。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @RestController
 * public class UserController {
 *
 *     private final CommandBus commandBus;
 *
 *     public UserController(CommandBus commandBus) {
 *         this.commandBus = commandBus;
 *     }
 *
 *     @PostMapping("/users")
 *     public R<Long> createUser(@Valid @RequestBody CreateUserCommand command) {
 *         Long userId = commandBus.dispatch(command);
 *         return R.ok(userId);
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see CommandHandler
 * @see BaseCommand
 */
public interface CommandBus {

    /**
     * 分发（派发）命令到对应的处理器执行。
     *
     * <p>根据命令的实际类型，在 Spring 容器中查找匹配的 {@link CommandHandler} Bean，
     * 并调用其 {@link CommandHandler#handle(BaseCommand)} 方法执行命令。
     * 如果找不到匹配的处理器，将抛出异常。</p>
     *
     * <p><b>查找流程：</b></p>
     * <ol>
     *   <li>获取命令对象的实际类型（运行时类型）。</li>
     *   <li>在 Spring 容器中查找所有 {@link CommandHandler} 的实现 Bean。</li>
     *   <li>通过 {@link org.springframework.core.ResolvableType} 解析每个 Handler 的泛型参数，
     *       匹配命令类型。</li>
     *   <li>如果找到唯一匹配的 Handler，调用其 {@code handle} 方法。</li>
     *   <li>如果找到多个匹配的 Handler，抛出 {@code IllegalStateException}。</li>
     *   <li>如果未找到匹配的 Handler，抛出 {@code IllegalStateException}。</li>
     * </ol>
     *
     * @param <R>     命令执行后的返回值类型
     * @param command 要分发的命令对象，不能为 {@code null}
     * @return 命令处理器的执行结果
     * @throws IllegalArgumentException 如果 command 为 {@code null}
     * @throws IllegalStateException    如果找不到匹配的处理器，或找到多个匹配的处理器
     */
    <R> R dispatch(BaseCommand command);
}