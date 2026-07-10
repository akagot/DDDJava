package com.dddjava.core.event;

import java.util.List;

/**
 * 领域事件发布器接口。
 *
 * <p>DomainEventPublisher 是 DDDJava 框架中领域事件的发布入口，
 * 负责将领域事件广播给所有已注册的订阅者。内部基于 Spring 的
 * {@link org.springframework.context.ApplicationEventPublisher} 实现事件发布。</p>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>异步发布：</b>默认推荐使用异步方式发布事件，避免阻塞主业务流程。</li>
 *   <li><b>事务一致性：</b>事件应在聚合根持久化成功后发布，确保数据一致性。</li>
 *   <li><b>批量发布：</b>支持批量发布多个事件，减少网络开销。</li>
 *   <li><b>松耦合：</b>发布者与订阅者之间无直接依赖，通过事件类型进行解耦。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Service
 * public class OrderService {
 *     private final DomainEventPublisher eventPublisher;
 *
 *     public void createOrder(Order order) {
 *         // 1. 持久化聚合根
 *         orderRepository.save(order);
 *
 *         // 2. 发布领域事件
 *         eventPublisher.publish(new OrderCreatedEvent(order));
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainEvent
 * @see DomainEventSubscriber
 */
public interface DomainEventPublisher {

    /**
     * 发布单个领域事件。
     *
     * <p>将领域事件广播给所有匹配的订阅者。如果事件发布失败，
     * 应记录日志但不影响主业务流程的返回值。</p>
     *
     * @param event 要发布的领域事件，不能为 {@code null}
     */
    void publish(DomainEvent event);

    /**
     * 批量发布多个领域事件。
     *
     * <p>将多个领域事件一次性广播给所有匹配的订阅者。
     * 适用于聚合根变更后需要发布多个关联事件的场景。</p>
     *
     * @param events 要发布的领域事件列表，不能为 {@code null}
     */
    void publishAll(List<DomainEvent> events);
}