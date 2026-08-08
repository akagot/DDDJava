package com.dddjava.example.order.application.dto;

import com.dddjava.core.base.BaseCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 发货命令（ShipOrderCommand）。
 *
 * <p>在 CQRS 架构中，ShipOrderCommand 是一个命令对象，表示"订单发货"这一操作意图。
 * 它携带物流公司和运单号等发货信息，订单 ID 由 URL 路径参数提供。</p>
 *
 * <p>使用 Java 21 的 Record 类实现，确保不可变性和简洁性。</p>
 *
 * @param carrier    物流公司（如 "SF_EXPRESS"、"YTO"、"ZTO"）
 * @param trackingNo 物流运单号
 * @author DDDJava Team
 * @since 1.0.0
 */
@Schema(description = "发货命令")
public record ShipOrderCommand(
        @Schema(description = "物流公司", example = "SF_EXPRESS", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "物流公司不能为空")
        String carrier,

        @Schema(description = "运单号", example = "SF1234567890", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "运单号不能为空")
        String trackingNo
) implements BaseCommand {
}
