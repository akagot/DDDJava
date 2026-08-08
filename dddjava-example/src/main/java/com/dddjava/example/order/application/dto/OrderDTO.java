package com.dddjava.example.order.application.dto;

import com.dddjava.example.order.domain.model.Order;
import com.dddjava.example.order.domain.model.OrderItem;
import com.dddjava.example.order.domain.model.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单数据传输对象（OrderDTO）。
 *
 * <p>OrderDTO 是订单数据的传输载体，用于在应用层与接口层之间传递订单信息。
 * 它将领域模型（Order 聚合根）转换为前端友好的展示格式，隐藏领域层的内部实现细节。</p>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>数据隔离：</b>将 {@link com.dddjava.core.domain.model.Money} 值对象转换为 {@link BigDecimal}，简化前端展示。</li>
 *   <li><b>不可变性：</b>使用 Java 21 Record 实现，确保线程安全和数据一致性。</li>
 *   <li><b>领域友好：</b>提供静态工厂方法 {@code from(Order)} 从领域对象转换。</li>
 * </ul>
 *
 * @param id          订单 ID
 * @param orderNo     订单编号
 * @param status      订单状态
 * @param totalAmount 订单总金额
 * @param items       订单项列表
 * @param createTime  创建时间
 * @author DDDJava Team
 * @since 1.0.0
 */
@Schema(description = "订单信息")
public record OrderDTO(
        @Schema(description = "订单ID", example = "1234567890123456789")
        Long id,

        @Schema(description = "订单编号", example = "ORD1234567890123456789")
        String orderNo,

        @Schema(description = "订单状态", example = "PENDING")
        OrderStatus status,

        @Schema(description = "订单总金额", example = "199.00")
        BigDecimal totalAmount,

        @Schema(description = "订单项列表")
        List<ItemDTO> items,

        @Schema(description = "创建时间")
        LocalDateTime createTime
) {

    /**
     * 从订单聚合根创建 OrderDTO。
     *
     * <p>将领域模型（Order）转换为数据传输对象（DTO）。
     * 会将 {@link com.dddjava.core.domain.model.Money} 值对象转换为 {@link BigDecimal}，
     * 并将订单项实体转换为 {@link ItemDTO}。</p>
     *
     * @param order 订单聚合根，不能为 {@code null}
     * @return 订单 DTO 实例
     */
    public static OrderDTO from(Order order) {
        List<ItemDTO> itemDTOs = order.getItems().stream()
                .map(ItemDTO::from)
                .toList();
        return new OrderDTO(
                order.getId(),
                order.getOrderNo().getValue(),
                order.getStatus(),
                order.getTotalAmount().getAmount(),
                itemDTOs,
                order.getCreateTime()
        );
    }

    /**
     * 订单项数据传输对象（嵌套 Record）。
     *
     * <p>作为 {@link OrderDTO} 的嵌套结构，展示订单项的关键信息。</p>
     *
     * @param productId 商品标识
     * @param quantity  购买数量
     * @param unitPrice 商品单价
     * @param subtotal  小计金额
     */
    @Schema(description = "订单项信息")
    public record ItemDTO(
            @Schema(description = "商品ID", example = "P001")
            String productId,

            @Schema(description = "购买数量", example = "2")
            Integer quantity,

            @Schema(description = "商品单价", example = "99.50")
            BigDecimal unitPrice,

            @Schema(description = "小计金额", example = "199.00")
            BigDecimal subtotal
    ) {

        /**
         * 从订单项实体创建 ItemDTO。
         *
         * @param item 订单项实体
         * @return 订单项 DTO 实例
         */
        public static ItemDTO from(OrderItem item) {
            return new ItemDTO(
                    item.getProductId(),
                    item.getQuantity(),
                    item.getUnitPrice().getAmount(),
                    item.getSubtotal().getAmount()
            );
        }
    }
}
