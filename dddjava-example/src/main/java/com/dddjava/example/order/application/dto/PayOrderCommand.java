package com.dddjava.example.order.application.dto;

import com.dddjava.core.base.BaseCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 支付订单命令（PayOrderCommand）。
 *
 * <p>在 CQRS 架构中，PayOrderCommand 是一个命令对象，表示"支付订单"这一操作意图。
 * 它携带支付方式等辅助信息，订单 ID 由 URL 路径参数提供。</p>
 *
 * <p>使用 Java 21 的 Record 类实现，确保不可变性和简洁性。</p>
 *
 * @param paymentMethod 支付方式（如 "ALIPAY"、"WECHAT"、"BANK_CARD"）
 * @author DDDJava Team
 * @since 1.0.0
 */
@Schema(description = "支付订单命令")
public record PayOrderCommand(
        @Schema(description = "支付方式", example = "ALIPAY", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "支付方式不能为空")
        String paymentMethod
) implements BaseCommand {
}
