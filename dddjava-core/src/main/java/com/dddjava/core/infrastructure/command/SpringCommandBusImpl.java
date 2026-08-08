package com.dddjava.core.infrastructure.command;

import com.dddjava.core.base.BaseCommand;
import com.dddjava.core.application.command.CommandBus;
import com.dddjava.core.application.command.CommandHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spring 命令总线实现。
 *
 * <p>基于 Spring 的 {@link ApplicationContext} 实现 {@link CommandBus} 接口。
 * 在应用启动时自动扫描所有 {@link CommandHandler} Bean，建立命令类型到
 * 处理器的映射关系，运行时根据命令类型快速路由到对应的处理器。</p>
 *
 * <p><b>实现原理：</b></p>
 * <ol>
 *   <li>通过 {@link ApplicationContext#getBeansOfType(Class)} 发现所有 {@link CommandHandler} Bean。</li>
 *   <li>通过反射获取每个处理器泛型参数中的命令类型。</li>
 *   <li>建立命令类型 → 处理器的映射表（使用 {@link ConcurrentHashMap} 缓存）。</li>
 *   <li>{@link #dispatch(BaseCommand)} 时根据命令类型查找处理器并执行。</li>
 * </ol>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 定义处理器
 * @Component
 * public class CreateUserCommandHandler implements CommandHandler<CreateUserCommand> {
 *     @Override
 *     public void handle(CreateUserCommand command) {
 *         // 处理创建用户命令
 *     }
 * }
 *
 * // 使用命令总线
 * private final CommandBus commandBus;
 * public void execute(CreateUserCommand command) {
 *     commandBus.dispatch(command); // 自动路由到 CreateUserCommandHandler
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see CommandBus
 * @see CommandHandler
 * @see BaseCommand
 */
@Component
public class SpringCommandBusImpl implements CommandBus {

    private static final Logger log = LoggerFactory.getLogger(SpringCommandBusImpl.class);

    /** Spring 应用上下文，用于发现 Bean */
    private final ApplicationContext applicationContext;

    /**
     * 命令类型到处理器的映射表。
     *
     * <p>Key: 命令类型的 Class 对象
     * Value: 对应的命令处理器实例
     * 使用 ConcurrentHashMap 保证线程安全。</p>
     */
    private final Map<Class<?>, CommandHandler<?, ?>> handlerMap = new ConcurrentHashMap<>();

    /**
     * 构造 Spring 命令总线实现。
     *
     * @param applicationContext Spring 应用上下文，不能为 {@code null}
     */
    @Autowired
    public SpringCommandBusImpl(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
        initHandlerMap();
    }

    /**
     * 初始化命令处理器映射表。
     *
     * <p>扫描 Spring 容器中所有 {@link CommandHandler} 的实现，
     * 通过反射获取其泛型参数中的命令类型，建立映射关系。</p>
     */
    @SuppressWarnings("unchecked")
    private void initHandlerMap() {
        // 获取所有 CommandHandler 类型的 Bean
        Map<String, CommandHandler> handlers = applicationContext.getBeansOfType(CommandHandler.class);
        for (Map.Entry<String, CommandHandler> entry : handlers.entrySet()) {
            CommandHandler<?, ?> handler = entry.getValue();
            // 获取处理器实现的泛型接口中的命令类型
            Class<?> commandType = resolveCommandType(handler.getClass());
            if (commandType != null) {
                handlerMap.put(commandType, handler);
                log.info("注册命令处理器: {} -> {}", commandType.getSimpleName(), entry.getKey());
            }
        }
        log.info("命令总线初始化完成，共注册 {} 个命令处理器", handlerMap.size());
    }

    /**
     * 通过反射解析命令处理器中的命令类型。
     *
     * <p>遍历类的所有泛型接口，找到实现了 {@link CommandHandler} 的接口，
     * 提取其泛型参数中的第一个类型参数（即命令类型）。</p>
     *
     * @param handlerClass 命令处理器类，不能为 {@code null}
     * @return 命令类型，如果无法解析则返回 {@code null}
     */
    private Class<?> resolveCommandType(Class<?> handlerClass) {
        Type[] genericInterfaces = handlerClass.getGenericInterfaces();
        for (Type genericInterface : genericInterfaces) {
            if (genericInterface instanceof ParameterizedType paramType) {
                Type rawType = paramType.getRawType();
                if (rawType == CommandHandler.class) {
                    Type[] typeArgs = paramType.getActualTypeArguments();
                    if (typeArgs.length > 0 && typeArgs[0] instanceof Class<?>) {
                        return (Class<?>) typeArgs[0];
                    }
                }
            }
        }
        // 如果直接接口没有找到，递归查找父类
        Class<?> superclass = handlerClass.getSuperclass();
        if (superclass != null && superclass != Object.class) {
            return resolveCommandType(superclass);
        }
        return null;
    }

    /**
     * 分发命令到对应的处理器。
     *
     * <p>根据命令的运行时类型查找匹配的处理器并执行。
     * 如果找不到对应的处理器，抛出 {@link IllegalStateException}。</p>
     *
     * @param <R> 命令执行后的返回值类型
     * @param command 要分发的命令对象，不能为 {@code null}
     * @return 命令处理器的执行结果
     * @throws IllegalStateException 如果找不到对应的命令处理器
     * @throws IllegalArgumentException 如果 command 为 null
     */
    @Override
    @SuppressWarnings("unchecked")
    public <R> R dispatch(BaseCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("命令不能为 null");
        }
        Class<?> commandType = command.getClass();
        CommandHandler<?, ?> handler = handlerMap.get(commandType);
        if (handler == null) {
            throw new IllegalStateException("未找到命令处理器: " + commandType.getName());
        }
        log.debug("分发命令: {} -> {}", commandType.getSimpleName(), handler.getClass().getSimpleName());
        return (R) ((CommandHandler) handler).handle(command);
    }
}