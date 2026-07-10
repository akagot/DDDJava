package com.dddjava.example.user.application.dto;

import com.dddjava.core.base.BaseCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/**
 * 更新用户命令（UpdateUserCommand）。
 *
 * <p>在 CQRS 架构中，UpdateUserCommand 是一个命令对象，
 * 表示"更新用户信息"这一操作意图。所有字段均为可选，
 * 仅更新用户提供的非空字段。</p>
 *
 * <p>使用 Java 21 的 Record 类实现，确保不可变性和简洁性。</p>
 *
 * @param nickname 昵称
 * @param avatar   头像 URL
 * @param phone    手机号码
 * @author DDDJava Team
 * @since 1.0.0
 */
@Schema(description = "更新用户命令")
public record UpdateUserCommand(
        @Schema(description = "昵称", example = "张三丰")
        @Size(min = 2, max = 20, message = "昵称长度必须在 2-20 个字符之间")
        String nickname,

        @Schema(description = "头像URL", example = "https://cdn.example.com/avatars/002.jpg")
        String avatar,

        @Schema(description = "手机号", example = "13900139000")
        @Size(min = 11, max = 11, message = "手机号长度为 11 位")
        String phone
) implements BaseCommand {
}