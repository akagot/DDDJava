package com.dddjava.example.order.application.dto;

import com.dddjava.core.base.BaseCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * 创建订单命令（CreateOrderCommand）。
 *
 * <p>在 CQRS 架构中，CreateOrderCommand 是一个命令对象，表示"创建订单"这一操作意图。
 * 它携带了创建订单所需的商品列表，并内置 Jakarta Bean Validation 校验注解。</p>
 *
 * <p><b>字段校验规则：</b></p>
 * <ul>
 *   <li><b>items：</b>必填，至少包含一个订单项。</li>
 *   <li><b>Item.productId：</b>必填，商品标识。</li>
 *   <li><b>Item.quantity：</b>必填，正整数。</li>
 *   <li><b>Item.unitPrice：</b>必填，商品单价（字符串形式，如 "99.50"）。</li>
 * </ul>
 *
 * <p>使用 Java 21 的 Record 类实现，确保不可变性和简洁性。</p>
 *
 * @param items 订单项列表
 * @author DDDJava Team
 * @since 1.0.0
 */
@Schema(description = "创建订单命令")
public record CreateOrderCommand(
        @Schema(description = "订单项列表", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotEmpty(message = "订单项列表不能为空")
        @Valid
        List<Item> items
) implements BaseCommand {

    /**
     * 订单项请求（嵌套 Record）。
     *
     * <p>描述创建订单时单个商品的购买信息，作为 {@link CreateOrderCommand} 的嵌套结构，
     * 避免创建额外的 DTO 文件。</p>
     *
     * @param productId 商品标识
     * @param quantity  购买数量
     * @param unitPrice 商品单价（字符串形式，如 "99.50"）
     */
    @Schema(description = "订单项请求")
    public record Item(
            @Schema(description = "商品ID", example = "P001", requiredMode = Schema.RequiredMode.REQUIRED)
            @NotBlank(message = "商品ID不能为空")
            String productId,

            @Schema(description = "购买数量", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
            @NotNull(message = "购买数量不能为空")
            @Positive(message = "购买数量必须为正整数")
            Integer quantity,

            @Schema(description = "商品单价", example = "99.50", requiredMode = Schema.RequiredMode.REQUIRED)
            @NotBlank(message = "商品单价不能为空")
            String unitPrice
    ) {
    }
}
