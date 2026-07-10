package com.dddjava.core.application.event;

import com.dddjava.core.event.DomainEvent;

/**
 * 应用事件 / 集成事件（ApplicationEvent / IntegrationEvent）接口。
 *
 * <p>ApplicationEvent 是 DomainEvent 的扩展，用于跨限界上下文（Bounded Context）的通信。
 * 当领域事件需要被其他限界上下文或外部系统感知时，通过 ApplicationEvent 进行集成事件发布。</p>
 *
 * <p><b>与 DomainEvent 的层次关系：</b></p>
 * <ul>
 *   <li><b>DomainEvent（领域事件）：</b>领域层内部的事件，用于聚合间的通信。由聚合根注册，
 *       在领域层内传播，不泄露到外部系统。</li>
 *   <li><b>ApplicationEvent（应用事件 / 集成事件）：</b>应用层的事件，用于跨限界上下文的通信。
 *       它是领域事件在应用层的"投影"，携带了对外发布所需的最小信息集。</li>
 * </ul>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>事件溯源：</b>通过 {@link #getSource()} 方法追踪事件来源（哪个服务/模块发布的）。</li>
 *   <li><b>适配器模式：</b>ApplicationEvent 通常包装一个 DomainEvent，将领域事件转换为对外发布格式。</li>
 *   <li><b>最小信息原则：</b>只暴露外部系统需要的数据，避免内部领域模型泄露。</li>
 *   <li><b>幂等性：</b>集成事件应支持幂等处理，消费方可使用事件ID进行去重。</li>
 * </ul>
 *
 * <p><b>使用场景：</b></p>
 * <ul>
 *   <li>订单创建后通知库存系统扣减库存。</li>
 *   <li>用户注册后通知积分系统发放新用户积分。</li>
 *   <li>支付成功后通知物流系统创建发货单。</li>
 *   <li>数据变更后通知搜索引擎更新索引。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * public class OrderCreatedIntegrationEvent implements ApplicationEvent {
 *
 *     private final String eventId;
 *     private final Long orderId;
 *     private final BigDecimal amount;
 *     private final String source;
 *     private final LocalDateTime occurredAt;
 *
 *     public OrderCreatedIntegrationEvent(OrderCreatedDomainEvent domainEvent) {
 *         this.eventId = domainEvent.getEventId();
 *         this.orderId = domainEvent.getOrderId();
 *         this.amount = domainEvent.getAmount();
 *         this.source = "order-service";
 *         this.occurredAt = domainEvent.getOccurredAt();
 *     }
 *
 *     @Override
 *     public String getEventType() { return "OrderCreated"; }
 *
 *     @Override
 *     public Object getAggregateId() { return orderId; }
 *
 *     @Override
 *     public String getAggregateType() { return "Order"; }
 *
 *     @Override
 *     public String getSource() { return source; }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainEvent
 * @see EventBus
 */
public interface ApplicationEvent extends DomainEvent {

    /**
     * 获取事件的来源服务名称。
     *
     * <p>标识发布该应用事件的服务或模块，用于分布式追踪和事件溯源。
     * 通常设置为服务名，如 {@code "order-service"}、{@code "user-service"}。</p>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>日志记录：在日志中记录事件来源，便于问题排查。</li>
     *   <li>链路追踪：配合分布式链路追踪系统（如 SkyWalking、Jaeger）记录事件传播路径。</li>
     *   <li>事件审计：在事件表中记录来源，用于事后审计和数据回溯。</li>
     * </ul>
     *
     * @return 事件来源的服务名称，不能为 {@code null} 或空字符串
     */
    String getSource();
}