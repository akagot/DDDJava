package com.dddjava.example.order.application.service;

import com.dddjava.core.annotation.ApplicationService;
import com.dddjava.core.annotation.CatchAndLog;
import com.dddjava.core.domain.model.Money;
import com.dddjava.core.event.DomainEventPublisher;
import com.dddjava.core.exception.NotFoundException;
import com.dddjava.example.order.application.dto.CreateOrderCommand;
import com.dddjava.example.order.application.dto.OrderDTO;
import com.dddjava.example.order.application.dto.PayOrderCommand;
import com.dddjava.example.order.application.dto.ShipOrderCommand;
import com.dddjava.example.order.domain.model.Order;
import com.dddjava.example.order.domain.model.OrderItem;
import com.dddjava.example.order.domain.repository.OrderRepository;
import com.dddjava.example.order.domain.service.OrderDomainService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 订单应用服务（OrderApplicationService）。
 *
 * <p>订单应用服务是应用层的核心组件，负责协调领域对象（Order、OrderDomainService）
 * 来完成具体的业务用例。它位于领域层之上，接口层之下，是 DDD 四层架构中的重要一环。</p>
 *
 * <p><b>职责范围：</b></p>
 * <ul>
 *   <li><b>用例编排：</b>协调领域对象完成"创建订单"、"支付"、"发货"、"取消"等完整用例。</li>
 *   <li><b>事务管理：</b>通过 {@link Transactional} 注解控制数据库事务边界。</li>
 *   <li><b>事件发布：</b>在聚合根持久化后，将领域事件发布给订阅者处理。</li>
 *   <li><b>DTO 转换：</b>将领域对象转换为 DTO 返回给接口层。</li>
 * </ul>
 *
 * <p><b>{@link CatchAndLog} 注解：</b>所有方法均标注 {@link CatchAndLog} 注解，
 * 由 {@link com.dddjava.core.infrastructure.aop.CatchAndLogAspect} 切面自动捕获异常并记录日志，
 * 同时统一记录方法入参、返回值与执行耗时，减少重复的 try-catch 与日志代码。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ApplicationService
 * @see CatchAndLog
 * @see OrderDomainService
 */
@ApplicationService
public class OrderApplicationService {

    /**
     * 默认货币代码（人民币）。
     */
    private static final String DEFAULT_CURRENCY = "CNY";

    /**
     * 订单仓储接口。
     */
    private final OrderRepository orderRepository;

    /**
     * 订单领域服务。
     */
    private final OrderDomainService orderDomainService;

    /**
     * 领域事件发布器。
     */
    private final DomainEventPublisher eventPublisher;

    /**
     * 构造订单应用服务。
     *
     * @param orderRepository   订单仓储接口
     * @param orderDomainService 订单领域服务
     * @param eventPublisher    领域事件发布器
     */
    public OrderApplicationService(
            OrderRepository orderRepository,
            OrderDomainService orderDomainService,
            DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.orderDomainService = orderDomainService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 创建订单。
     *
     * <p>完整的订单创建用例流程：</p>
     * <ol>
     *   <li>将命令中的商品列表转换为订单项实体</li>
     *   <li>调用领域服务创建订单聚合根（含校验和总金额计算）</li>
     *   <li>持久化订单聚合根到数据库</li>
     *   <li>发布领域事件</li>
     *   <li>返回订单 DTO</li>
     * </ol>
     *
     * @param command 创建订单命令
     * @return 创建成功后的订单 DTO
     * @throws com.dddjava.core.exception.ValidationException 如果参数校验失败
     */
    @CatchAndLog("创建订单")
    @Transactional(rollbackFor = Exception.class)
    public OrderDTO createOrder(CreateOrderCommand command) {
        // 1. 将命令中的商品列表转换为订单项实体
        List<OrderItem> items = command.items().stream()
                .map(item -> OrderItem.create(
                        item.productId(),
                        item.quantity(),
                        Money.of(item.unitPrice(), DEFAULT_CURRENCY)
                ))
                .toList();

        // 2. 调用领域服务创建订单聚合根
        Order order = orderDomainService.createOrder(items);

        // 3. 持久化订单聚合根
        order = orderRepository.save(order);

        // 4. 发布领域事件
        var events = order.getEvents();
        eventPublisher.publishAll(events);
        order.clearEvents();

        // 5. 返回订单 DTO
        return OrderDTO.from(order);
    }

    /**
     * 支付订单。
     *
     * <p>通过领域服务驱动状态机将订单从 PENDING 流转到 PAID，
     * 状态机 Action 会注册 {@link com.dddjava.example.order.domain.event.OrderPaidEvent}。</p>
     *
     * @param orderId 订单 ID
     * @param command 支付命令（含支付方式）
     * @return 更新后的订单 DTO
     * @throws NotFoundException 如果订单不存在
     */
    @CatchAndLog("支付订单")
    @Transactional(rollbackFor = Exception.class)
    public OrderDTO payOrder(Long orderId, PayOrderCommand command) {
        // 1. 查找订单
        Order order = findOrderById(orderId);

        // 2. 调用领域服务执行支付（状态机驱动）
        orderDomainService.pay(order);

        // 3. 持久化状态变更
        order = orderRepository.save(order);

        // 4. 发布领域事件
        var events = order.getEvents();
        eventPublisher.publishAll(events);
        order.clearEvents();

        // 5. 返回订单 DTO
        return OrderDTO.from(order);
    }

    /**
     * 发货。
     *
     * <p>通过领域服务驱动状态机将订单从 PAID 流转到 SHIPPED，
     * 状态机 Action 会注册 {@link com.dddjava.example.order.domain.event.OrderShippedEvent}。</p>
     *
     * @param orderId 订单 ID
     * @param command 发货命令（含物流公司和运单号）
     * @return 更新后的订单 DTO
     * @throws NotFoundException 如果订单不存在
     */
    @CatchAndLog("订单发货")
    @Transactional(rollbackFor = Exception.class)
    public OrderDTO shipOrder(Long orderId, ShipOrderCommand command) {
        // 1. 查找订单
        Order order = findOrderById(orderId);

        // 2. 调用领域服务执行发货（状态机驱动）
        orderDomainService.ship(order);

        // 3. 持久化状态变更
        order = orderRepository.save(order);

        // 4. 发布领域事件
        var events = order.getEvents();
        eventPublisher.publishAll(events);
        order.clearEvents();

        // 5. 返回订单 DTO
        return OrderDTO.from(order);
    }

    /**
     * 确认送达。
     *
     * <p>通过领域服务驱动状态机将订单从 SHIPPED 流转到 DELIVERED。</p>
     *
     * @param orderId 订单 ID
     * @return 更新后的订单 DTO
     * @throws NotFoundException 如果订单不存在
     */
    @CatchAndLog("确认送达")
    @Transactional(rollbackFor = Exception.class)
    public OrderDTO deliverOrder(Long orderId) {
        // 1. 查找订单
        Order order = findOrderById(orderId);

        // 2. 调用领域服务执行送达确认（状态机驱动）
        orderDomainService.deliver(order);

        // 3. 持久化状态变更
        order = orderRepository.save(order);

        // 4. 发布领域事件
        var events = order.getEvents();
        eventPublisher.publishAll(events);
        order.clearEvents();

        // 5. 返回订单 DTO
        return OrderDTO.from(order);
    }

    /**
     * 取消订单。
     *
     * <p>通过领域服务驱动状态机将订单从 PENDING 或 PAID 流转到 CANCELLED。</p>
     *
     * @param orderId 订单 ID
     * @return 更新后的订单 DTO
     * @throws NotFoundException 如果订单不存在
     */
    @CatchAndLog("取消订单")
    @Transactional(rollbackFor = Exception.class)
    public OrderDTO cancelOrder(Long orderId) {
        // 1. 查找订单
        Order order = findOrderById(orderId);

        // 2. 调用领域服务执行取消（状态机驱动）
        orderDomainService.cancel(order);

        // 3. 持久化状态变更
        order = orderRepository.save(order);

        // 4. 发布领域事件
        var events = order.getEvents();
        eventPublisher.publishAll(events);
        order.clearEvents();

        // 5. 返回订单 DTO
        return OrderDTO.from(order);
    }

    /**
     * 根据 ID 查询订单。
     *
     * @param orderId 订单 ID
     * @return 订单 DTO
     * @throws NotFoundException 如果订单不存在
     */
    @CatchAndLog("查询订单")
    public OrderDTO getOrderById(Long orderId) {
        Order order = findOrderById(orderId);
        return OrderDTO.from(order);
    }

    /**
     * 根据 ID 查找订单聚合根（内部方法）。
     *
     * @param orderId 订单 ID
     * @return 订单聚合根
     * @throws NotFoundException 如果订单不存在
     */
    private Order findOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在，ID: " + orderId, orderId));
    }
}
