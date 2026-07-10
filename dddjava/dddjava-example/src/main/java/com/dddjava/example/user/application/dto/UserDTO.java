package com.dddjava.example.user.application.dto;

import com.dddjava.example.user.domain.model.User;
import com.dddjava.example.user.domain.model.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 用户数据传输对象（UserDTO）。
 *
 * <p>UserDTO 是用户数据的传输载体，用于在应用层与接口层之间传递用户信息。
 * 它将领域模型（User 聚合根）转换为前端友好的展示格式，隐藏领域层的内部实现细节。</p>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>数据隔离：</b>不暴露密码等敏感信息，仅包含前端需要展示的字段。</li>
 *   <li><b>不可变性：</b>使用 Java 21 Record 实现，确保线程安全和数据一致性。</li>
 *   <li><b>领域友好：</b>提供静态工厂方法 {@code from(User)} 从领域对象转换。</li>
 * </ul>
 *
 * <p>使用 Java 21 的 Record 类实现，确保不可变性和简洁性。</p>
 *
 * @param id         用户 ID
 * @param username   用户名
 * @param nickname   昵称
 * @param email      邮箱地址
 * @param phone      手机号码
 * @param avatar     头像 URL
 * @param status     用户状态
 * @param createTime 创建时间
 * @author DDDJava Team
 * @since 1.0.0
 */
@Schema(description = "用户信息")
public record UserDTO(
        @Schema(description = "用户ID", example = "1234567890123456789")
        Long id,

        @Schema(description = "用户名", example = "zhangsan")
        String username,

        @Schema(description = "昵称", example = "张三")
        String nickname,

        @Schema(description = "邮箱", example = "zhangsan@example.com")
        String email,

        @Schema(description = "手机号", example = "13800138000")
        String phone,

        @Schema(description = "头像URL", example = "https://cdn.example.com/avatars/001.jpg")
        String avatar,

        @Schema(description = "用户状态", example = "ACTIVE")
        UserStatus status,

        @Schema(description = "创建时间")
        LocalDateTime createTime
) {
    /**
     * 从用户聚合根创建 UserDTO。
     *
     * <p>将领域模型（User）转换为数据传输对象（DTO）。
     * 此方法会过滤掉密码等敏感信息，仅暴露前端需要的字段。</p>
     *
     * @param user 用户聚合根，不能为 {@code null}
     * @return 用户 DTO 实例
     */
    public static UserDTO from(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getEmail(),
                user.getPhone(),
                user.getAvatar(),
                user.getStatus(),
                user.getCreateTime()
        );
    }
}