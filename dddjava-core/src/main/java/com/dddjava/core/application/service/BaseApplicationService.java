package com.dddjava.core.application.service;

import com.dddjava.core.application.command.CommandBus;
import com.dddjava.core.application.event.EventBus;
import com.dddjava.core.application.query.QueryBus;
import com.dddjava.core.domain.model.AggregateRoot;
import com.dddjava.core.event.DomainEvent;
import com.dddjava.core.event.DomainEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 应用服务基类（BaseApplicationService）。
 *
 * <p>BaseApplicationService 是所有应用服务的抽象基类，封装了应用服务层的通用依赖
 * 和常用操作，降低子类的重复代码。子类通过继承此类即可获得 CommandBus、QueryBus、
 * EventBus、DomainEventPublisher 等核心组件的引用。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>依赖注入：</b>通过构造函数注入 CommandBus、QueryBus、EventBus、
 *       DomainEventPublisher，子类无需重复声明。</li>
 *   <li><b>领域事件发布：</b>提供便捷的领域事件发布方法，封装了聚合根事件提取和发布的流程。</li>
 *   <li><b>日志支持：</b>提供统一的 Logger 实例，供子类使用。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @ApplicationService
 * public class UserApplicationService extends BaseApplicationService {
 *
 *     private final UserRepository userRepository;
 *
 *     public UserApplicationService(UserRepository userRepository,
 *                                   CommandBus commandBus, QueryBus queryBus,
 *                                   EventBus eventBus, DomainEventPublisher eventPublisher) {
 *         super(commandBus, queryBus, eventBus, eventPublisher);
 *         this.userRepository = userRepository;
 *     }
 *
 *     @Transactional
 *     public UserDTO createUser(CreateUserCommand command) {
 *         // 1. 分发命令到 CommandHandler
 *         Long userId = commandBus.dispatch(command);
 *
 *         // 2. 查询结果
 *         User user = userRepository.findById(userId).orElseThrow();
 *
 *         // 3. 发布领域事件
 *         publishDomainEvents(user);
 *
 *         return UserDTO.from(user);
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see CommandBus
 * @see QueryBus
 * @see EventBus
 * @see DomainEventPublisher
 * @see UseCase
 */
public abstract class BaseApplicationService {

    /**
     * 日志记录器，供子类使用。
     * <p>使用 SLF4J 门面，具体实现由底层日志框架（如 Logback、Log4j2）决定。</p>
     */
    protected final Logger log = LoggerFactory.getLogger(getClass());

    /**
     * CQRS 命令总线，用于分发命令到对应的 CommandHandler。
     */
    protected final CommandBus commandBus;

    /**
     * CQRS 查询总线，用于分发查询到对应的 QueryHandler。
     */
    protected final QueryBus queryBus;

    /**
     * 事件总线，用于发布领域事件和应用事件，支持同步和异步发布。
     */
    protected final EventBus eventBus;

    /**
     * 领域事件发布器，用于在进程内同步发布领域事件。
     */
    protected final DomainEventPublisher eventPublisher;

    /**
     * 构造函数，通过依赖注入初始化应用服务所需的通用组件。
     *
     * @param commandBus     CQRS 命令总线
     * @param queryBus       CQRS 查询总线
     * @param eventBus       事件总线
     * @param eventPublisher 领域事件发布器
     */
    protected BaseApplicationService(CommandBus commandBus, QueryBus queryBus,
                                      EventBus eventBus, DomainEventPublisher eventPublisher) {
        this.commandBus = commandBus;
        this.queryBus = queryBus;
        this.eventBus = eventBus;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 发布聚合根中注册的领域事件。
     *
     * <p>从聚合根中提取已注册的领域事件，通过 {@link DomainEventPublisher} 进行发布，
     * 发布完成后清空聚合根中的事件列表。这是一个便捷方法，封装了事件提取、发布和清理的完整流程。</p>
     *
     * <p><b>使用场景：</b></p>
     * <p>在聚合根持久化成功后调用此方法，确保领域事件在数据一致的前提下发布。</p>
     *
     * <p><b>执行流程：</b></p>
     * <ol>
     *   <li>从聚合根获取已注册的领域事件列表。</li>
     *   <li>如果事件列表不为空，通过 {@link DomainEventPublisher#publishAll(List)} 发布所有事件。</li>
     *   <li>调用 {@link AggregateRoot#clearEvents()} 清空事件列表。</li>
     * </ol>
     *
     * @param aggregateRoot 包含领域事件的聚合根，不能为 {@code null}
     */
    protected void publishDomainEvents(AggregateRoot aggregateRoot) {
        if (aggregateRoot == null) {
            log.warn("尝试从 null 聚合根发布领域事件，已跳过");
            return;
        }
        List<DomainEvent> events = aggregateRoot.getEvents();
        if (events != null && !events.isEmpty()) {
            log.debug("发布 {} 个领域事件，聚合根类型：{}，聚合根ID：{}",
                    events.size(), aggregateRoot.getClass().getSimpleName(), aggregateRoot.getId());
            eventPublisher.publishAll(events);
            aggregateRoot.clearEvents();
        }
    }

    /**
     * 通过事件总线异步发布聚合根中注册的领域事件。
     *
     * <p>与 {@link #publishDomainEvents(AggregateRoot)} 不同，此方法使用 {@link EventBus}
     * 进行异步发布，适用于需要跨服务通信的场景（如 ApplicationEvent 类型的集成事件）。</p>
     *
     * <p><b>使用场景：</b></p>
     * <p>当领域事件需要被其他限界上下文或外部系统消费时，使用异步发布。
     * 例如，订单创建后需要通知库存系统、物流系统等。</p>
     *
     * @param aggregateRoot 包含领域事件的聚合根，不能为 {@code null}
     */
    protected void publishDomainEventsAsync(AggregateRoot aggregateRoot) {
        if (aggregateRoot == null) {
            log.warn("尝试从 null 聚合根异步发布领域事件，已跳过");
            return;
        }
        List<DomainEvent> events = aggregateRoot.getEvents();
        if (events != null && !events.isEmpty()) {
            log.debug("异步发布 {} 个领域事件，聚合根类型：{}，聚合根ID：{}",
                    events.size(), aggregateRoot.getClass().getSimpleName(), aggregateRoot.getId());
            events.forEach(eventBus::publishAsync);
            aggregateRoot.clearEvents();
        }
    }
}