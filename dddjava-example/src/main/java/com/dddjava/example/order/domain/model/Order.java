package com.dddjava.example.order.domain.model;

import com.dddjava.core.domain.model.AggregateRoot;
import com.dddjava.core.domain.model.Money;
import com.dddjava.core.event.DomainEvent;
import com.dddjava.core.exception.ValidationException;
import com.dddjava.example.order.domain.event.OrderPaidEvent;
import com.dddjava.example.order.domain.event.OrderShippedEvent;
import com.dddjava.statemachine.StateMachine;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 订单聚合根（Order）。
 *
 * <p>订单是订单管理限界上下文的聚合根，负责维护订单相关业务规则的一致性边界。
 * 所有对订单状态的修改都必须通过本聚合根提供的领域方法进行，确保业务规则不被破坏。</p>
 *
 * <p><b>聚合边界：</b></p>
 * <ul>
 *   <li><b>根实体：</b>Order（本类）</li>
 *   <li><b>实体：</b>{@link OrderItem} — 订单项（商品、数量、单价、小计）</li>
 *   <li><b>值对象：</b>{@link OrderNo} — 订单编号（强类型 ID）</li>
 *   <li><b>值对象：</b>{@link Money} — 金额（含币种）</li>
 *   <li><b>枚举：</b>{@link OrderStatus} — 订单状态（实现 {@link com.dddjava.statemachine.State}）</li>
 *   <li><b>枚举：</b>{@link OrderEvent} — 订单事件（实现 {@link com.dddjava.statemachine.Event}）</li>
 * </ul>
 *
 * <p><b>状态机驱动：</b>订单的状态流转由 {@link StateMachine 状态机} 驱动，
 * 业务方法（{@link #pay}、{@link #ship}、{@link #deliver}、{@link #cancel}）将状态机作为参数传入，
 * 通过状态机的 {@link StateMachine#fire fire()} 方法验证并执行状态转换。
 * 状态机的 Action 负责记录日志和注册领域事件，实现状态流转与事件发布的统一管理。</p>
 *
 * <p><b>业务规则：</b></p>
 * <ul>
 *   <li>订单创建后初始状态为 PENDING（待支付）。</li>
 *   <li>订单必须包含至少一个订单项。</li>
 *   <li>状态变更必须通过状态机驱动，非法流转将被拒绝。</li>
 *   <li>每次状态变更都会注册对应的领域事件。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see AggregateRoot
 * @see OrderItem
 * @see OrderNo
 * @see OrderStatus
 * @see StateMachine
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Order extends AggregateRoot {

    private static final long serialVersionUID = 1L;

    /**
     * 默认货币代码（人民币）。
     */
    private static final String DEFAULT_CURRENCY = "CNY";

    /**
     * 订单编号（强类型 ID）。
     * <p>全局唯一，创建后不可修改。使用 {@link OrderNo} 强类型，避免与其他 String ID 混淆。</p>
     */
    private OrderNo orderNo;

    /**
     * 订单项列表。
     * <p>订单聚合内的实体集合，至少包含一个订单项。外部获取时返回不可变视图。</p>
     */
    private List<OrderItem> items;

    /**
     * 订单总金额。
     * <p>所有订单项小计之和，使用 {@link Money} 值对象，确保金额精确性与币种一致性。</p>
     */
    private Money totalAmount;

    /**
     * 订单状态。
     * <p>实现 {@link com.dddjava.statemachine.State} 接口，由状态机驱动流转。</p>
     */
    private OrderStatus status;

    /**
     * 创建订单（静态工厂方法）。
     *
     * <p>创建一个新的订单聚合根，初始状态为 {@link OrderStatus#PENDING}。
     * 创建时会校验订单项列表的合法性，并自动计算订单总金额。</p>
     *
     * @param orderNo 订单编号，不能为 {@code null}
     * @param items   订单项列表，不能为 {@code null} 且至少包含一个订单项
     * @return 新创建的订单聚合根
     * @throws ValidationException 如果订单编号为空、订单项列表为空
     */
    public static Order create(OrderNo orderNo, List<OrderItem> items) {
        if (orderNo == null) {
            throw new ValidationException("订单编号不能为空");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidationException("订单项列表不能为空");
        }

        Order order = new Order();
        order.orderNo = orderNo;
        order.items = new ArrayList<>(items);
        order.status = OrderStatus.PENDING;
        order.createTime = LocalDateTime.now();
        order.updateTime = LocalDateTime.now();
        order.calculateTotal();
        return order;
    }

    /**
     * 支付订单。
     *
     * <p>通过状态机驱动订单从 {@link OrderStatus#PENDING} 流转到 {@link OrderStatus#PAID}。
     * 状态机的 Action 会记录日志并注册 {@link OrderPaidEvent} 领域事件。</p>
     *
     * @param stateMachine 订单状态机实例
     * @throws com.dddjava.core.exception.BusinessException 如果当前状态不允许支付（由状态机失败回调触发）
     */
    public void pay(StateMachine<OrderStatus, OrderEvent, Order> stateMachine) {
        this.status = stateMachine.fire(this.status, OrderEvent.PAY, this);
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 发货。
     *
     * <p>通过状态机驱动订单从 {@link OrderStatus#PAID} 流转到 {@link OrderStatus#SHIPPED}。
     * 状态机的 Action 会记录日志并注册 {@link OrderShippedEvent} 领域事件。</p>
     *
     * @param stateMachine 订单状态机实例
     * @throws com.dddjava.core.exception.BusinessException 如果当前状态不允许发货
     */
    public void ship(StateMachine<OrderStatus, OrderEvent, Order> stateMachine) {
        this.status = stateMachine.fire(this.status, OrderEvent.SHIP, this);
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 确认送达。
     *
     * <p>通过状态机驱动订单从 {@link OrderStatus#SHIPPED} 流转到 {@link OrderStatus#DELIVERED}。
     * 状态机的 Action 会记录流转日志。</p>
     *
     * @param stateMachine 订单状态机实例
     * @throws com.dddjava.core.exception.BusinessException 如果当前状态不允许送达确认
     */
    public void deliver(StateMachine<OrderStatus, OrderEvent, Order> stateMachine) {
        this.status = stateMachine.fire(this.status, OrderEvent.DELIVER, this);
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 取消订单。
     *
     * <p>通过状态机驱动订单从 {@link OrderStatus#PENDING} 或 {@link OrderStatus#PAID}
     * 流转到 {@link OrderStatus#CANCELLED}。状态机的 Action 会记录流转日志。</p>
     *
     * @param stateMachine 订单状态机实例
     * @throws com.dddjava.core.exception.BusinessException 如果当前状态不允许取消
     */
    public void cancel(StateMachine<OrderStatus, OrderEvent, Order> stateMachine) {
        this.status = stateMachine.fire(this.status, OrderEvent.CANCEL, this);
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 注册领域事件（供状态机 Action 调用）。
     *
     * <p>由于 {@link AggregateRoot#registerEvent} 是 {@code protected} 方法，
     * 状态机配置类（位于基础设施层）无法直接调用。本方法将其暴露为 {@code public}，
     * 供状态机 Action 在状态流转时注册对应的领域事件。</p>
     *
     * <p><b>设计说明：</b>订单业务方法（{@link #pay} 等）通过状态机驱动状态流转，
     * 领域事件的注册由状态机 Action 统一完成，实现"业务方法触发 → 状态机验证 → Action 注册事件"的闭环。</p>
     *
     * @param event 要注册的领域事件，不能为 {@code null}
     */
    public void registerDomainEvent(DomainEvent event) {
        registerEvent(event);
    }

    /**
     * 获取订单项列表（不可变视图）。
     *
     * <p>返回不可变列表，防止外部代码直接修改订单项集合，
     * 确保聚合内状态变更只能通过聚合根的方法进行。</p>
     *
     * @return 订单项列表的不可变视图
     */
    public List<OrderItem> getItems() {
        if (this.items == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(this.items);
    }

    /**
     * 计算订单总金额。
     *
     * <p>遍历所有订单项，将各订单项的小计金额累加，得到订单总金额。
     * 使用 {@link Money#add(Money)} 进行金额运算，确保币种一致性和精确性。</p>
     */
    private void calculateTotal() {
        Money total = Money.zero(DEFAULT_CURRENCY);
        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }
        this.totalAmount = total;
    }
}
