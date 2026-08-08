package com.dddjava.example.order.domain.model;

import com.dddjava.core.base.BaseEntity;
import com.dddjava.core.domain.model.Money;
import com.dddjava.core.exception.ValidationException;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单项实体（OrderItem）。
 *
 * <p>OrderItem 是订单聚合内的实体，描述订单中单个商品的购买信息。
 * 它由 {@link Order 聚合根}统一管理，外部不可直接创建或修改，
 * 必须通过聚合根的方法进行操作，以维护聚合内的一致性边界。</p>
 *
 * <p><b>字段说明：</b></p>
 * <ul>
 *   <li>{@code productId} — 商品标识</li>
 *   <li>{@code quantity} — 购买数量（必须为正整数）</li>
 *   <li>{@code unitPrice} — 商品单价（{@link Money} 值对象，含金额与币种）</li>
 *   <li>{@code subtotal} — 小计金额（单价 × 数量，由工厂方法自动计算）</li>
 * </ul>
 *
 * <p><b>使用 Money 值对象：</b>单价和小计均使用 {@link Money} 而非 {@link BigDecimal}，
 * 确保金额运算的精确性与币种一致性，避免浮点误差。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseEntity
 * @see Money
 * @see Order
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 商品标识。
     * <p>关联商品聚合根或外部商品系统的商品 ID。</p>
     */
    private String productId;

    /**
     * 购买数量。
     * <p>必须为正整数（≥1），表示用户购买该商品的数量。</p>
     */
    private Integer quantity;

    /**
     * 商品单价。
     * <p>使用 {@link Money} 值对象，包含金额数值与货币代码（如 "CNY"）。</p>
     */
    private Money unitPrice;

    /**
     * 小计金额（单价 × 数量）。
     * <p>由 {@link #create(String, int, Money)} 工厂方法自动计算，不应手动修改。</p>
     */
    private Money subtotal;

    /**
     * 工厂方法：创建订单项。
     *
     * <p>根据商品 ID、数量和单价创建订单项，并自动计算小计金额。
     * 创建时会校验数量和单价的合法性。</p>
     *
     * @param productId 商品标识，不能为 {@code null} 或空
     * @param quantity  购买数量，必须为正整数（≥1）
     * @param unitPrice 商品单价，不能为 {@code null}
     * @return 新创建的订单项
     * @throws ValidationException 如果商品 ID 为空、数量非正或单价为空
     */
    public static OrderItem create(String productId, int quantity, Money unitPrice) {
        if (productId == null || productId.isBlank()) {
            throw new ValidationException("商品 ID 不能为空");
        }
        if (quantity <= 0) {
            throw new ValidationException("购买数量必须为正整数");
        }
        if (unitPrice == null) {
            throw new ValidationException("商品单价不能为空");
        }

        OrderItem item = new OrderItem();
        item.productId = productId;
        item.quantity = quantity;
        item.unitPrice = unitPrice;
        item.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return item;
    }
}
