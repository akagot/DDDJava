package com.dddjava.example.order.domain.event;

import com.dddjava.core.event.DomainEvent;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 订单已发货领域事件（OrderShippedEvent）。
 *
 * <p>当订单通过状态机从 {@code PAID} 流转到 {@code SHIPPED} 时，由状态机 Action
 * 注册此事件。事件在订单持久化后由应用层统一发布，其他限界上下文可订阅此事件
 * 执行后续逻辑，如通知买家发货信息、更新物流跟踪系统等。</p>
 *
 * <p><b>事件携带信息：</b></p>
 * <ul>
 *   <li>{@code eventId} — 事件唯一标识，用于幂等性处理</li>
 *   <li>{@code orderId} — 订单聚合根 ID</li>
 *   <li>{@code orderNo} — 订单编号（业务单号）</li>
 *   <li>{@code occurredAt} — 事件发生时间</li>
 * </ul>
 *
 * <p>使用 Java 21 的 Record 类实现，确保不可变性和简洁性。</p>
 *
 * @param eventId    事件唯一标识
 * @param orderId    订单 ID
 * @param orderNo    订单编号
 * @param occurredAt 事件发生时间
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainEvent
 */
public record OrderShippedEvent(
        String eventId,
        Long orderId,
        String orderNo,
        LocalDateTime occurredAt
) implements DomainEvent {

    /**
     * 构造订单已发货事件（自动生成事件 ID 和时间）。
     *
     * @param orderId 订单 ID
     * @param orderNo 订单编号
     */
    public OrderShippedEvent(Long orderId, String orderNo) {
        this(
                UUID.randomUUID().toString(),
                orderId,
                orderNo,
                LocalDateTime.now()
        );
    }

    /**
     * 获取领域事件的类型名称。
     *
     * @return 事件类型 "OrderShipped"
     */
    @Override
    public String getEventType() {
        return "OrderShipped";
    }

    /**
     * 获取触发该事件的聚合根 ID。
     *
     * @return 订单聚合根 ID
     */
    @Override
    public Object getAggregateId() {
        return orderId;
    }

    /**
     * 获取触发该事件的聚合根类型名称。
     *
     * @return 聚合根类型 "Order"
     */
    @Override
    public String getAggregateType() {
        return "Order";
    }

    /**
     * 获取事件携带的业务数据。
     *
     * @return 包含订单发货信息的键值对
     */
    @Override
    public Map<String, Object> getEventData() {
        return Map.of(
                "orderId", orderId,
                "orderNo", orderNo
        );
    }
}
