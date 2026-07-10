package com.dddjava.core.event;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 领域事件（DomainEvent）接口。
 *
 * <p>在领域驱动设计中，领域事件用于捕获领域内发生的重要业务事实。
 * 当聚合根的状态发生变更时，会发布相应的领域事件，其他限界上下文或领域服务
 * 可以订阅这些事件，实现跨聚合、跨限界上下文的松耦合通信。</p>
 *
 * <p><b>核心概念：</b></p>
 * <ul>
 *   <li><b>事件ID：</b>每个领域事件的唯一标识，用于幂等性处理和事件去重。</li>
 *   <li><b>事件类型：</b>描述事件的业务含义，如 "OrderCreated"、"PaymentCompleted"。</li>
 *   <li><b>聚合标识：</b>触发该事件的聚合根ID和类型，用于追踪事件的来源。</li>
 *   <li><b>发生时间：</b>事件发生的时间点，用于事件排序和审计。</li>
 *   <li><b>事件数据：</b>事件携带的业务数据，供订阅者处理使用。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * public class OrderCreatedEvent implements DomainEvent {
 *     private final String eventId = UUID.randomUUID().toString();
 *     private final Long orderId;
 *     private final BigDecimal amount;
 *     private final LocalDateTime occurredAt = LocalDateTime.now();
 *
 *     @Override
 *     public String getEventType() { return "OrderCreated"; }
 *
 *     @Override
 *     public Long getAggregateId() { return orderId; }
 *
 *     @Override
 *     public String getAggregateType() { return "Order"; }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainEventPublisher
 * @see DomainEventSubscriber
 */
public interface DomainEvent extends Serializable {

    /**
     * 获取领域事件的唯一标识。
     *
     * <p>默认使用 UUID 生成，确保事件的全局唯一性。
     * 子类可覆盖此方法自定义事件ID的生成策略。</p>
     *
     * @return 事件唯一标识
     */
    default String getEventId() {
        return UUID.randomUUID().toString();
    }

    /**
     * 获取领域事件的类型名称。
     *
     * <p>用于标识事件的业务语义，同时也是事件订阅的路由依据。
     * 建议使用有意义的业务名称，如 "UserRegistered"、"OrderCancelled"。</p>
     *
     * @return 事件类型名称
     */
    String getEventType();

    /**
     * 获取触发该事件的聚合根ID。
     *
     * <p>用于追踪事件来源，便于问题排查和审计。</p>
     *
     * @return 聚合根唯一标识
     */
    Object getAggregateId();

    /**
     * 获取触发该事件的聚合根类型名称。
     *
     * <p>如 "User"、"Order"、"Product" 等。</p>
     *
     * @return 聚合根类型名称
     */
    String getAggregateType();

    /**
     * 获取事件发生的时间。
     *
     * <p>默认返回当前时间，子类可覆盖以支持自定义时间。</p>
     *
     * @return 事件发生时间
     */
    default LocalDateTime getOccurredAt() {
        return LocalDateTime.now();
    }

    /**
     * 获取事件携带的业务数据。
     *
     * <p>以键值对形式存储，订阅者可根据需要读取相关数据。
     * 默认返回空 Map，子类可覆盖以提供具体的事件数据。</p>
     *
     * @return 事件数据键值对
     */
    default Map<String, Object> getEventData() {
        return Map.of();
    }
}