package com.dddjava.example.user.application.dto;

import com.dddjava.core.base.BaseCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 创建用户命令（CreateUserCommand）。
 *
 * <p>在 CQRS（命令查询职责分离）架构中，CreateUserCommand 是一个命令对象，
 * 表示"创建用户"这一操作意图。它携带了创建用户所需的所有参数，
 * 并内置了 Jakarta Bean Validation 校验注解，确保参数合法性。</p>
 *
 * <p><b>字段校验规则：</b></p>
 * <ul>
 *   <li><b>username：</b>必填，长度 3-20 个字符。</li>
 *   <li><b>password：</b>必填，长度 6-20 个字符。</li>
 *   <li><b>nickname：</b>可选，长度 2-20 个字符。</li>
 *   <li><b>email：</b>必填，需符合邮箱格式。</li>
 *   <li><b>phone：</b>可选，需符合手机号格式。</li>
 * </ul>
 *
 * <p>使用 Java 21 的 Record 类实现，确保不可变性和简洁性。</p>
 *
 * @param username 用户名
 * @param password 密码（明文，应用层将进行加密）
 * @param nickname 昵称
 * @param email    邮箱地址
 * @param phone    手机号码
 * @author DDDJava Team
 * @since 1.0.0
 */
@Schema(description = "创建用户命令")
public record CreateUserCommand(
        @Schema(description = "用户名", example = "zhangsan", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 20, message = "用户名长度必须在 3-20 个字符之间")
        String username,

        @Schema(description = "密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 20, message = "密码长度必须在 6-20 个字符之间")
        String password,

        @Schema(description = "昵称", example = "张三")
        @Size(min = 2, max = 20, message = "昵称长度必须在 2-20 个字符之间")
        String nickname,

        @Schema(description = "邮箱", example = "zhangsan@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        String email,

        @Schema(description = "手机号", example = "13800138000")
        @Size(min = 11, max = 11, message = "手机号长度为 11 位")
        String phone
) implements BaseCommand {
}