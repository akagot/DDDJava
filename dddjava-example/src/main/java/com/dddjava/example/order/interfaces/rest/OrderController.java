package com.dddjava.example.order.interfaces.rest;

import com.dddjava.core.base.R;
import com.dddjava.example.order.application.dto.CreateOrderCommand;
import com.dddjava.example.order.application.dto.OrderDTO;
import com.dddjava.example.order.application.dto.PayOrderCommand;
import com.dddjava.example.order.application.dto.ShipOrderCommand;
import com.dddjava.example.order.application.service.OrderApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 订单管理 REST 控制器（OrderController）。
 *
 * <p>订单控制器是 DDD 四层架构中的接口层（Interfaces Layer），
 * 负责接收 HTTP 请求、参数校验、调用应用服务、返回统一响应格式。</p>
 *
 * <p><b>接口列表：</b></p>
 * <ul>
 *   <li>POST /api/orders — 创建订单</li>
 *   <li>POST /api/orders/{id}/pay — 支付订单</li>
 *   <li>POST /api/orders/{id}/ship — 发货</li>
 *   <li>POST /api/orders/{id}/deliver — 确认送达</li>
 *   <li>POST /api/orders/{id}/cancel — 取消订单</li>
 *   <li>GET /api/orders/{id} — 查询订单</li>
 * </ul>
 *
 * <p><b>状态机驱动：</b>支付、发货、送达、取消接口均通过应用服务调用领域服务，
 * 由领域服务驱动 {@link com.dddjava.statemachine.StateMachine 状态机}完成订单状态流转，
 * 确保状态变更路径合法。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see OrderApplicationService
 * @see R
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "订单管理", description = "订单创建、支付、发货、送达、取消及查询接口")
public class OrderController {

    /**
     * 订单应用服务。
     */
    private final OrderApplicationService orderApplicationService;

    /**
     * 构造订单控制器。
     *
     * @param orderApplicationService 订单应用服务
     */
    public OrderController(OrderApplicationService orderApplicationService) {
        this.orderApplicationService = orderApplicationService;
    }

    /**
     * 创建订单。
     *
     * <p>接收 CreateOrderCommand 命令，执行订单创建流程。
     * 创建成功后返回完整的订单信息，初始状态为 PENDING（待支付）。</p>
     *
     * @param command 创建订单命令（请求体，JSON 格式）
     * @return 包含订单 DTO 的统一响应
     */
    @PostMapping
    @Operation(summary = "创建订单", description = "创建一个新订单，初始状态为待支付(PENDING)")
    public R<OrderDTO> createOrder(
            @Valid @RequestBody CreateOrderCommand command) {
        OrderDTO orderDTO = orderApplicationService.createOrder(command);
        return R.ok("订单创建成功", orderDTO);
    }

    /**
     * 支付订单。
     *
     * <p>通过状态机驱动订单从 PENDING 流转到 PAID。
     * 支付成功后会触发 {@link com.dddjava.example.order.domain.event.OrderPaidEvent} 领域事件。</p>
     *
     * @param id      订单 ID（路径参数）
     * @param command 支付命令（含支付方式）
     * @return 包含更新后订单 DTO 的统一响应
     */
    @PostMapping("/{id}/pay")
    @Operation(summary = "支付订单", description = "通过状态机驱动订单从PENDING流转到PAID")
    public R<OrderDTO> payOrder(
            @Parameter(description = "订单ID", required = true, example = "1234567890123456789")
            @PathVariable Long id,
            @Valid @RequestBody PayOrderCommand command) {
        OrderDTO orderDTO = orderApplicationService.payOrder(id, command);
        return R.ok("订单支付成功", orderDTO);
    }

    /**
     * 发货。
     *
     * <p>通过状态机驱动订单从 PAID 流转到 SHIPPED。
     * 发货成功后会触发 {@link com.dddjava.example.order.domain.event.OrderShippedEvent} 领域事件。</p>
     *
     * @param id      订单 ID（路径参数）
     * @param command 发货命令（含物流公司和运单号）
     * @return 包含更新后订单 DTO 的统一响应
     */
    @PostMapping("/{id}/ship")
    @Operation(summary = "订单发货", description = "通过状态机驱动订单从PAID流转到SHIPPED")
    public R<OrderDTO> shipOrder(
            @Parameter(description = "订单ID", required = true, example = "1234567890123456789")
            @PathVariable Long id,
            @Valid @RequestBody ShipOrderCommand command) {
        OrderDTO orderDTO = orderApplicationService.shipOrder(id, command);
        return R.ok("订单发货成功", orderDTO);
    }

    /**
     * 确认送达。
     *
     * <p>通过状态机驱动订单从 SHIPPED 流转到 DELIVERED。</p>
     *
     * @param id 订单 ID（路径参数）
     * @return 包含更新后订单 DTO 的统一响应
     */
    @PostMapping("/{id}/deliver")
    @Operation(summary = "确认送达", description = "通过状态机驱动订单从SHIPPED流转到DELIVERED")
    public R<OrderDTO> deliverOrder(
            @Parameter(description = "订单ID", required = true, example = "1234567890123456789")
            @PathVariable Long id) {
        OrderDTO orderDTO = orderApplicationService.deliverOrder(id);
        return R.ok("订单送达确认成功", orderDTO);
    }

    /**
     * 取消订单。
     *
     * <p>通过状态机驱动订单从 PENDING 或 PAID 流转到 CANCELLED。
     * 已发货或已送达的订单无法取消。</p>
     *
     * @param id 订单 ID（路径参数）
     * @return 包含更新后订单 DTO 的统一响应
     */
    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消订单", description = "通过状态机驱动订单从PENDING或PAID流转到CANCELLED")
    public R<OrderDTO> cancelOrder(
            @Parameter(description = "订单ID", required = true, example = "1234567890123456789")
            @PathVariable Long id) {
        OrderDTO orderDTO = orderApplicationService.cancelOrder(id);
        return R.ok("订单取消成功", orderDTO);
    }

    /**
     * 根据 ID 查询订单。
     *
     * <p>通过订单唯一标识查询订单详情。
     * 如果订单不存在，返回 404 错误。</p>
     *
     * @param id 订单 ID（路径参数）
     * @return 包含订单 DTO 的统一响应
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询订单", description = "根据订单ID查询订单详情")
    public R<OrderDTO> getOrderById(
            @Parameter(description = "订单ID", required = true, example = "1234567890123456789")
            @PathVariable Long id) {
        OrderDTO orderDTO = orderApplicationService.getOrderById(id);
        return R.ok(orderDTO);
    }
}
