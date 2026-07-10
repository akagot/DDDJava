package com.dddjava.core.infrastructure.event;

import com.dddjava.core.event.DomainEvent;
import com.dddjava.core.event.DomainEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Spring 领域事件发布器实现。
 *
 * <p>基于 Spring 的 {@link ApplicationEventPublisher} 实现 {@link DomainEventPublisher} 接口，
 * 负责将领域事件广播给所有已注册的订阅者。</p>
 *
 * <p><b>发布流程：</b></p>
 * <ol>
 *   <li>领域层执行业务操作，聚合根注册领域事件。</li>
 *   <li>应用层在聚合根持久化后，调用 {@link #publish(DomainEvent)} 发布事件。</li>
 *   <li>Spring 容器将事件路由到所有匹配的 {@link com.dddjava.core.event.DomainEventSubscriber} 监听器。</li>
 *   <li>监听器执行业务处理（如发送通知、更新缓存）。</li>
 * </ol>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * private final DomainEventPublisher eventPublisher;
 *
 * @Transactional
 * public void createOrder(Order order) {
 *     // 1. 持久化聚合根
 *     orderRepository.save(order);
 *     // 2. 发布领域事件
 *     eventPublisher.publishAll(order.getEvents());
 *     // 3. 清空事件列表
 *     order.clearEvents();
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainEventPublisher
 * @see DomainEvent
 * @see ApplicationEventPublisher
 */
@Component
public class SpringDomainEventPublisher implements DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(SpringDomainEventPublisher.class);

    /** Spring 事件发布器，用于广播领域事件 */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 构造 Spring 领域事件发布器。
     *
     * @param applicationEventPublisher Spring 事件发布器，不能为 {@code null}
     */
    @Autowired
    public SpringDomainEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * 发布单个领域事件。
     *
     * <p>将领域事件广播给所有匹配的订阅者。事件发布失败时记录错误日志，
     * 但不影响主业务流程的返回值。</p>
     *
     * @param event 要发布的领域事件，不能为 {@code null}
     */
    @Override
    public void publish(DomainEvent event) {
        try {
            log.debug("发布领域事件: type={}, aggregateId={}, aggregateType={}",
                    event.getEventType(), event.getAggregateId(), event.getAggregateType());
            applicationEventPublisher.publishEvent(event);
            log.debug("领域事件发布完成: {}", event.getEventType());
        } catch (Exception e) {
            log.error("领域事件发布失败: type={}, error={}", event.getEventType(), e.getMessage(), e);
        }
    }

    /**
     * 批量发布多个领域事件。
     *
     * <p>将多个领域事件一次性广播给所有匹配的订阅者。
     * 适用于聚合根变更后需要发布多个关联事件的场景。
     * 批量发布时，每个事件独立发布，一个事件发布失败不影响其他事件。</p>
     *
     * @param events 要发布的领域事件列表，不能为 {@code null}
     */
    @Override
    public void publishAll(List<DomainEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        log.debug("批量发布领域事件: 数量={}", events.size());
        for (DomainEvent event : events) {
            // 每个事件独立发布，一个失败不影响其他
            publish(event);
        }
        log.debug("批量领域事件发布完成: 数量={}", events.size());
    }
}