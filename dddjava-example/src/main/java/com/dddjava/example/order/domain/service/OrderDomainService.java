package com.dddjava.example.order.domain.service;

import com.dddjava.core.annotation.DomainService;
import com.dddjava.core.domain.model.Money;
import com.dddjava.core.exception.ValidationException;
import com.dddjava.example.order.domain.model.Order;
import com.dddjava.example.order.domain.model.OrderEvent;
import com.dddjava.example.order.domain.model.OrderItem;
import com.dddjava.example.order.domain.model.OrderNo;
import com.dddjava.example.order.domain.model.OrderStatus;
import com.dddjava.example.order.domain.repository.OrderRepository;
import com.dddjava.statemachine.StateMachine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.List;

/**
 * 订单领域服务（OrderDomainService）。
 *
 * <p>订单领域服务负责处理跨实体或依赖外部资源的订单业务逻辑，
 * 包括订单创建（含校验和总金额计算）以及基于状态机的订单状态流转驱动。</p>
 *
 * <p><b>与 {@code OrderApplicationService} 的区别：</b></p>
 * <ul>
 *   <li><b>DomainService（本类）：</b>属于领域层，包含核心业务逻辑和规则，不处理事务和事件发布。</li>
 *   <li><b>ApplicationService：</b>属于应用层，负责协调领域对象、管理事务、发布事件。</li>
 * </ul>
 *
 * <p><b>状态机集成：</b>本服务注入订单状态机 {@link StateMachine}，
 * 在调用订单聚合根的业务方法时传入状态机，由状态机验证状态流转的合法性，
 * 并在 Action 中记录日志和注册领域事件。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainService
 * @see Order
 * @see StateMachine
 */
@DomainService
public class OrderDomainService {

    private static final Logger log = LoggerFactory.getLogger(OrderDomainService.class);

    /**
     * 默认货币代码（人民币）。
     */
    private static final String DEFAULT_CURRENCY = "CNY";

    /**
     * 订单仓储接口。
     * <p>通过构造函数注入，领域服务依赖仓储接口而非具体实现。</p>
     */
    private final OrderRepository orderRepository;

    /**
     * 订单状态机实例。
     * <p>通过 {@link Qualifier} 指定 Bean 名称注入，用于驱动订单状态流转。</p>
     */
    private final StateMachine<OrderStatus, OrderEvent, Order> orderStateMachine;

    /**
     * 构造订单领域服务。
     *
     * @param orderRepository  订单仓储接口
     * @param orderStateMachine 订单状态机实例（由 {@link com.dddjava.example.order.infrastructure.statemachine.OrderStateMachineConfig} 提供）
     */
    public OrderDomainService(
            OrderRepository orderRepository,
            @Qualifier("orderStateMachine") StateMachine<OrderStatus, OrderEvent, Order> orderStateMachine) {
        this.orderRepository = orderRepository;
        this.orderStateMachine = orderStateMachine;
    }

    /**
     * 创建订单（领域服务）。
     *
     * <p>执行订单创建的业务规则校验，并将应用层传入的商品列表转换为订单项实体，
     * 最终调用 {@link Order#create(OrderNo, List)} 工厂方法创建订单聚合根。</p>
     *
     * <p><b>处理步骤：</b></p>
     * <ol>
     *   <li>生成订单编号（基于雪花算法）</li>
     *   <li>将商品信息转换为订单项实体（自动计算小计）</li>
     *   <li>调用工厂方法创建订单聚合根（自动计算总金额）</li>
     * </ol>
     *
     * @param items 商品列表，每项包含商品 ID、数量和单价
     * @return 新创建的订单聚合根
     * @throws ValidationException 如果商品列表为空或参数不合法
     */
    public Order createOrder(List<OrderItem> items) {
        log.info("创建订单领域服务 - 开始处理: itemCount={}", items.size());

        if (items == null || items.isEmpty()) {
            throw new ValidationException("订单项列表不能为空");
        }

        // 生成订单编号
        OrderNo orderNo = OrderNo.generate();

        // 创建订单聚合根（工厂方法内部会校验并计算总金额）
        Order order = Order.create(orderNo, items);

        log.info("创建订单领域服务 - 订单已创建: orderNo={}, totalAmount={}",
                order.getOrderNo().getValue(), order.getTotalAmount());
        return order;
    }

    /**
     * 支付订单。
     *
     * <p>通过状态机驱动订单从 {@link OrderStatus#PENDING} 流转到 {@link OrderStatus#PAID}。
     * 状态机的 Action 会记录日志并注册 {@link com.dddjava.example.order.domain.event.OrderPaidEvent}。</p>
     *
     * @param order 待支付的订单聚合根
     */
    public void pay(Order order) {
        log.info("支付订单领域服务 - 开始处理: orderNo={}", order.getOrderNo().getValue());
        order.pay(orderStateMachine);
        log.info("支付订单领域服务 - 支付完成: orderNo={}, status={}",
                order.getOrderNo().getValue(), order.getStatus());
    }

    /**
     * 发货。
     *
     * <p>通过状态机驱动订单从 {@link OrderStatus#PAID} 流转到 {@link OrderStatus#SHIPPED}。
     * 状态机的 Action 会记录日志并注册 {@link com.dddjava.example.order.domain.event.OrderShippedEvent}。</p>
     *
     * @param order 待发货的订单聚合根
     */
    public void ship(Order order) {
        log.info("发货领域服务 - 开始处理: orderNo={}", order.getOrderNo().getValue());
        order.ship(orderStateMachine);
        log.info("发货领域服务 - 发货完成: orderNo={}, status={}",
                order.getOrderNo().getValue(), order.getStatus());
    }

    /**
     * 确认送达。
     *
     * <p>通过状态机驱动订单从 {@link OrderStatus#SHIPPED} 流转到 {@link OrderStatus#DELIVERED}。</p>
     *
     * @param order 待确认送达的订单聚合根
     */
    public void deliver(Order order) {
        log.info("送达确认领域服务 - 开始处理: orderNo={}", order.getOrderNo().getValue());
        order.deliver(orderStateMachine);
        log.info("送达确认领域服务 - 送达确认完成: orderNo={}, status={}",
                order.getOrderNo().getValue(), order.getStatus());
    }

    /**
     * 取消订单。
     *
     * <p>通过状态机驱动订单从 {@link OrderStatus#PENDING} 或 {@link OrderStatus#PAID}
     * 流转到 {@link OrderStatus#CANCELLED}。</p>
     *
     * @param order 待取消的订单聚合根
     */
    public void cancel(Order order) {
        log.info("取消订单领域服务 - 开始处理: orderNo={}", order.getOrderNo().getValue());
        order.cancel(orderStateMachine);
        log.info("取消订单领域服务 - 取消完成: orderNo={}, status={}",
                order.getOrderNo().getValue(), order.getStatus());
    }
}
