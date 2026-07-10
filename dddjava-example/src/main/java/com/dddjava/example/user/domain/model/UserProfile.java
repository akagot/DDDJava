package com.dddjava.example.user.domain.model;

import com.dddjava.core.domain.model.ValueObject;
import com.dddjava.core.exception.ValidationException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * 用户资料值对象（UserProfile）。
 *
 * <p>用户资料是用户聚合中的值对象，封装了用户的展示信息（昵称、头像、个人简介）。
 * 作为值对象，它具有以下特征：</p>
 * <ul>
 *   <li><b>不可变性：</b>所有字段均为 {@code final}，一旦创建不可修改。</li>
 *   <li><b>可替换性：</b>当资料需要更新时，整体替换整个值对象，而非修改单个字段。</li>
 *   <li><b>基于值的相等性：</b>两个 UserProfile 实例如果所有字段值相同，则视为相等。</li>
 *   <li><b>自验证：</b>构造时进行字段校验，确保创建的值对象始终有效。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 创建用户资料
 * UserProfile profile = UserProfile.builder()
 *         .nickname("张三")
 *         .avatar("https://cdn.example.com/avatars/001.jpg")
 *         .bio("热爱编程的 Java 开发者")
 *         .build();
 *
 * // 更新用户资料（整体替换）
 * UserProfile updatedProfile = profile.withNickname("张三丰");
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ValueObject
 * @see User
 */
@Getter
@Builder
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserProfile extends ValueObject {

    private static final long serialVersionUID = 1L;

    /**
     * 用户昵称。
     * <p>用于前端展示，支持中文、英文、数字，长度 2-20 个字符。</p>
     */
    private final String nickname;

    /**
     * 用户头像 URL。
     * <p>指向头像图片的完整 URL 地址，可为空（使用默认头像）。</p>
     */
    private final String avatar;

    /**
     * 用户个人简介。
     * <p>展示在用户主页，长度限制 200 个字符以内。</p>
     */
    private final String bio;

    /**
     * 创建默认的用户资料。
     *
     * <p>当用户未提供个性化资料时，使用此方法创建默认资料。
     * 昵称使用用户名，头像和个人简介为空。</p>
     *
     * @param username 用户名，将作为默认昵称
     * @return 默认的用户资料
     */
    public static UserProfile createDefault(String username) {
        validateNickname(username);
        return UserProfile.builder()
                .nickname(username)
                .avatar(null)
                .bio(null)
                .build();
    }

    /**
     * 更新昵称（返回新的值对象）。
     *
     * <p>值对象是不可变的，因此"更新"操作实际上是创建一个新的值对象，
     * 将新昵称与原对象中的其他字段合并。</p>
     *
     * @param newNickname 新的昵称
     * @return 包含新昵称的新 UserProfile 实例
     * @throws ValidationException 如果昵称不符合规范
     */
    public UserProfile withNickname(String newNickname) {
        validateNickname(newNickname);
        return UserProfile.builder()
                .nickname(newNickname)
                .avatar(this.avatar)
                .bio(this.bio)
                .build();
    }

    /**
     * 更新头像（返回新的值对象）。
     *
     * @param newAvatar 新的头像 URL
     * @return 包含新头像的新 UserProfile 实例
     */
    public UserProfile withAvatar(String newAvatar) {
        return UserProfile.builder()
                .nickname(this.nickname)
                .avatar(newAvatar)
                .bio(this.bio)
                .build();
    }

    /**
     * 更新个人简介（返回新的值对象）。
     *
     * @param newBio 新的个人简介
     * @return 包含新简介的新 UserProfile 实例
     * @throws ValidationException 如果简介长度超过限制
     */
    public UserProfile withBio(String newBio) {
        if (newBio != null && newBio.length() > 200) {
            throw new ValidationException("个人简介长度不能超过 200 个字符");
        }
        return UserProfile.builder()
                .nickname(this.nickname)
                .avatar(this.avatar)
                .bio(newBio)
                .build();
    }

    /**
     * 校验昵称格式。
     *
     * <p>昵称要求：长度在 2-20 个字符之间，不能为空。</p>
     *
     * @param nickname 待校验的昵称
     * @throws ValidationException 如果昵称不符合规范
     */
    private static void validateNickname(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new ValidationException("昵称不能为空");
        }
        if (nickname.length() < 2 || nickname.length() > 20) {
            throw new ValidationException("昵称长度必须在 2-20 个字符之间");
        }
    }
}