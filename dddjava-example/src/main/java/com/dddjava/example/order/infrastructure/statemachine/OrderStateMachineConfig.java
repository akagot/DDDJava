package com.dddjava.example.order.infrastructure.statemachine;

import com.dddjava.core.exception.BusinessException;
import com.dddjava.core.exception.ErrorCode;
import com.dddjava.example.order.domain.event.OrderPaidEvent;
import com.dddjava.example.order.domain.event.OrderShippedEvent;
import com.dddjava.example.order.domain.model.Order;
import com.dddjava.example.order.domain.model.OrderEvent;
import com.dddjava.example.order.domain.model.OrderStatus;
import com.dddjava.statemachine.StateMachine;
import com.dddjava.statemachine.StateMachineBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * 订单状态机配置（OrderStateMachineConfig）。
 *
 * <p>使用 {@link StateMachineBuilder} 声明式地定义订单状态机的所有转换规则，
 * 并将其注册为 Spring Bean，供 {@link com.dddjava.example.order.domain.service.OrderDomainService}
 * 注入使用。</p>
 *
 * <p><b>状态流转规则：</b></p>
 * <ul>
 *   <li>PENDING --PAY--> PAID（待支付 → 已支付）</li>
 *   <li>PAID --SHIP--> SHIPPED（已支付 → 已发货）</li>
 *   <li>SHIPPED --DELIVER--> DELIVERED（已发货 → 已送达）</li>
 *   <li>PENDING --CANCEL--> CANCELLED（待支付 → 已取消）</li>
 *   <li>PAID --CANCEL--> CANCELLED（已支付 → 已取消）</li>
 * </ul>
 *
 * <p><b>状态流转图：</b></p>
 * <pre>
 * PENDING ──PAY──▶ PAID ──SHIP──▶ SHIPPED ──DELIVER──▶ DELIVERED
 *    │                  │
 *    └──CANCEL──▶ CANCELLED ◀──CANCEL──┘
 * </pre>
 *
 * <p><b>每个转换的组成：</b></p>
 * <ul>
 *   <li><b>Condition（条件）：</b>校验订单当前状态是否与状态机源状态一致，作为安全防护。</li>
 *   <li><b>Action（动作）：</b>记录状态流转日志，并注册对应的领域事件到订单聚合根。</li>
 * </ul>
 *
 * <p><b>失败回调：</b>当事件在当前状态下无匹配转换时（如已取消的订单尝试支付），
 * 抛出 {@link BusinessException}，由全局异常处理器统一处理。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see StateMachineBuilder
 * @see StateMachine
 * @see OrderStatus
 * @see OrderEvent
 */
@Configuration
public class OrderStateMachineConfig {

    private static final Logger log = LoggerFactory.getLogger(OrderStateMachineConfig.class);

    /**
     * 状态机标识。
     */
    private static final String MACHINE_ID = "ORDER_SM";

    /**
     * 构建并注册订单状态机 Bean。
     *
     * <p>使用 {@link StateMachineBuilder} 的链式 API 定义所有状态转换规则，
     * 每条转换包含源状态、目标状态、触发事件、守卫条件和执行动作。</p>
     *
     * <p><b>上下文类型：</b>状态机的上下文（Context）为 {@link Order} 订单聚合根本身，
     * Action 可直接通过上下文访问订单数据并注册领域事件。</p>
     *
     * @return 订单状态机实例
     */
    @Bean("orderStateMachine")
    public StateMachine<OrderStatus, OrderEvent, Order> orderStateMachine() {
        StateMachineBuilder<OrderStatus, OrderEvent, Order> builder = new StateMachineBuilder<>();

        // 设置失败回调：非法状态流转时抛出业务异常
        builder.setFailCallback((sourceState, event, order) -> {
            log.warn("订单状态流转失败: orderNo={}, 当前状态={}, 事件={}",
                    order.getOrderNo().getValue(), sourceState, event);
            throw new BusinessException(ErrorCode.BAD_REQUEST,
                    String.format("订单[%s]当前状态[%s]不支持操作[%s]",
                            order.getOrderNo().getValue(), sourceState, event));
        });

        // ================================================================
        // 1. PENDING --PAY--> PAID（待支付 → 已支付）
        // ================================================================
        builder.externalTransition()
                .from(OrderStatus.PENDING).to(OrderStatus.PAID).on(OrderEvent.PAY)
                .when(order -> order.getStatus() == OrderStatus.PENDING)
                .perform((from, event, order) -> {
                    log.info("订单[{}]状态流转: {} -> PAID (支付)", order.getOrderNo().getValue(), from);
                    // 注册订单已支付领域事件
                    BigDecimal paidAmount = order.getTotalAmount() != null
                            ? order.getTotalAmount().getAmount()
                            : BigDecimal.ZERO;
                    order.registerDomainEvent(
                            new OrderPaidEvent(order.getId(), order.getOrderNo().getValue(), paidAmount));
                });

        // ================================================================
        // 2. PAID --SHIP--> SHIPPED（已支付 → 已发货）
        // ================================================================
        builder.externalTransition()
                .from(OrderStatus.PAID).to(OrderStatus.SHIPPED).on(OrderEvent.SHIP)
                .when(order -> order.getStatus() == OrderStatus.PAID)
                .perform((from, event, order) -> {
                    log.info("订单[{}]状态流转: {} -> SHIPPED (发货)", order.getOrderNo().getValue(), from);
                    // 注册订单已发货领域事件
                    order.registerDomainEvent(
                            new OrderShippedEvent(order.getId(), order.getOrderNo().getValue()));
                });

        // ================================================================
        // 3. SHIPPED --DELIVER--> DELIVERED（已发货 → 已送达）
        // ================================================================
        builder.externalTransition()
                .from(OrderStatus.SHIPPED).to(OrderStatus.DELIVERED).on(OrderEvent.DELIVER)
                .when(order -> order.getStatus() == OrderStatus.SHIPPED)
                .perform((from, event, order) -> {
                    log.info("订单[{}]状态流转: {} -> DELIVERED (送达确认)", order.getOrderNo().getValue(), from);
                });

        // ================================================================
        // 4. PENDING --CANCEL--> CANCELLED（待支付 → 已取消）
        // ================================================================
        builder.externalTransition()
                .from(OrderStatus.PENDING).to(OrderStatus.CANCELLED).on(OrderEvent.CANCEL)
                .when(order -> order.getStatus() == OrderStatus.PENDING)
                .perform((from, event, order) -> {
                    log.info("订单[{}]状态流转: {} -> CANCELLED (取消)", order.getOrderNo().getValue(), from);
                });

        // ================================================================
        // 5. PAID --CANCEL--> CANCELLED（已支付 → 已取消）
        // ================================================================
        builder.externalTransition()
                .from(OrderStatus.PAID).to(OrderStatus.CANCELLED).on(OrderEvent.CANCEL)
                .when(order -> order.getStatus() == OrderStatus.PAID)
                .perform((from, event, order) -> {
                    log.info("订单[{}]状态流转: {} -> CANCELLED (取消)", order.getOrderNo().getValue(), from);
                });

        log.info("订单状态机配置完成: machineId={}", MACHINE_ID);
        return builder.build(MACHINE_ID);
    }
}
