package com.dddjava.core.application.event;

import com.dddjava.core.event.DomainEvent;

/**
 * 事件总线（EventBus）接口。
 *
 * <p>EventBus 是 DDDJava 框架中事件发布的核心组件，负责将领域事件和应用事件
 * 发布到消息中间件（如 RabbitMQ、Kafka、RocketMQ），实现跨限界上下文和跨服务的
 * 异步通信。它是 DomainEventPublisher 的增强版，提供了异步发布和集成事件能力。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>同步发布：</b>在当前线程中同步发布事件，适用于需要立即处理的场景。</li>
 *   <li><b>异步发布：</b>通过异步线程池发布事件，不阻塞主业务流程，适用于耗时操作。</li>
 *   <li><b>集成事件：</b>将 ApplicationEvent 发布到消息中间件，实现跨服务通信。</li>
 *   <li><b>事件持久化：</b>可配合事件存储（Event Store）实现事件溯源和重放。</li>
 * </ul>
 *
 * <p><b>与 DomainEventPublisher 的区别：</b></p>
 * <ul>
 *   <li><b>DomainEventPublisher：</b>领域层事件发布器，在进程内同步发布领域事件，
 *       用于聚合间的通信。适合简单的、不涉及外部系统的事件。</li>
 *   <li><b>EventBus：</b>应用层事件总线，支持同步和异步发布，可集成消息中间件，
 *       用于跨服务、跨限界上下文的通信。适合复杂的、需要分布式处理的事件。</li>
 * </ul>
 *
 * <p><b>实现原理：</b></p>
 * <p>默认实现基于 Spring 的 {@link org.springframework.context.ApplicationEventPublisher}
 * 进行进程内事件发布，同时集成消息中间件（通过 {@link com.dddjava.core.infrastructure.mq.MessageProducer}）
 * 实现分布式事件发布。异步发布使用 Spring 的 {@code @Async} 和 {@link java.util.concurrent.Executor}
 * 线程池支持。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @ApplicationService
 * public class OrderApplicationService {
 *
 *     private final EventBus eventBus;
 *     private final OrderRepository orderRepository;
 *
 *     public OrderApplicationService(EventBus eventBus, OrderRepository orderRepository) {
 *         this.eventBus = eventBus;
 *         this.orderRepository = orderRepository;
 *     }
 *
 *     @Transactional
 *     public void createOrder(CreateOrderCommand command) {
 *         // 1. 创建聚合根并持久化
 *         Order order = Order.create(command);
 *         orderRepository.save(order);
 *
 *         // 2. 发布领域事件（进程内同步）
 *         OrderCreatedEvent domainEvent = new OrderCreatedEvent(order);
 *         eventBus.publish(domainEvent);
 *
 *         // 3. 发布集成事件（异步，通过消息中间件跨服务通知）
 *         OrderCreatedIntegrationEvent integrationEvent = new OrderCreatedIntegrationEvent(domainEvent);
 *         eventBus.publishAsync(integrationEvent);
 *
 *         order.clearEvents();
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainEvent
 * @see ApplicationEvent
 * @see com.dddjava.core.event.DomainEventPublisher
 */
public interface EventBus {

    /**
     * 同步发布领域事件。
     *
     * <p>在当前线程中同步发布事件，事件处理完成后方法才返回。
     * 适用于需要立即处理或需要事务性保证的场景。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>同步发布会阻塞当前线程，不适合处理耗时较长的操作。</li>
     *   <li>如果事件处理器抛出异常，会直接传播到当前方法。</li>
     *   <li>建议在事务提交后调用，避免事件处理过程中的异常导致事务回滚。</li>
     * </ul>
     *
     * @param event 要发布的领域事件，不能为 {@code null}
     */
    void publish(DomainEvent event);

    /**
     * 异步发布领域事件。
     *
     * <p>通过异步线程池发布事件，方法立即返回，不等待事件处理完成。
     * 适用于耗时操作（如发送邮件、推送通知、更新搜索引擎索引等），
     * 避免阻塞主业务流程。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>异步发布时，事务上下文不会传递到异步线程中。</li>
     *   <li>如果事件是 ApplicationEvent 类型，将通过消息中间件发布到其他服务。</li>
     *   <li>异步发布失败通常不会影响主业务流程，但需要记录日志和告警。</li>
     *   <li>使用 {@code @Async} 注解和 Spring 的 {@link org.springframework.scheduling.annotation.AsyncConfigurer}
     *       配置的线程池执行。</li>
     * </ul>
     *
     * @param event 要发布的领域事件，不能为 {@code null}
     */
    void publishAsync(DomainEvent event);
}