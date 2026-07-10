package com.dddjava.core.infrastructure.security;

import java.util.List;

/**
 * 用户信息值对象（Record）。
 *
 * <p>使用 Java 21 的 Record 特性，创建不可变的数据载体类。
 * Record 自动提供 equals、hashCode、toString 和构造方法，
 * 非常适合作为值对象或数据传输对象。</p>
 *
 * <p><b>字段说明：</b></p>
 * <ul>
 *   <li><b>userId：</b>用户唯一标识。</li>
 *   <li><b>username：</b>用户登录名（唯一）。</li>
 *   <li><b>nickname：</b>用户昵称（显示名称）。</li>
 *   <li><b>tenantId：</b>租户标识，用于多租户数据隔离。</li>
 *   <li><b>roles：</b>用户角色列表，用于角色权限控制。</li>
 *   <li><b>permissions：</b>用户权限列表，用于细粒度权限控制。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * UserInfo user = new UserInfo(1L, "admin", "管理员", "tenant-001",
 *     List.of("ADMIN", "USER"),
 *     List.of("user:read", "user:write", "user:delete"));
 *
 * Long userId = user.userId();
 * boolean isAdmin = user.roles().contains("ADMIN");
 * }</pre>
 *
 * @param userId      用户唯一标识
 * @param username    用户登录名
 * @param nickname    用户昵称
 * @param tenantId    租户标识
 * @param roles       用户角色列表
 * @param permissions 用户权限列表
 * @author DDDJava Team
 * @since 1.0.0
 */
public record UserInfo(
        /** 用户唯一标识 */
        Long userId,

        /** 用户登录名 */
        String username,

        /** 用户昵称（显示名称） */
        String nickname,

        /** 租户标识，用于多租户数据隔离 */
        String tenantId,

        /** 用户角色列表 */
        List<String> roles,

        /** 用户权限列表 */
        List<String> permissions
) {
    /**
     * 创建一个简单的用户信息对象（无角色和权限）。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param nickname 昵称
     * @return 用户信息对象
     */
    public static UserInfo of(Long userId, String username, String nickname) {
        return new UserInfo(userId, username, nickname, null, List.of(), List.of());
    }

    /**
     * 创建一个带租户信息的用户信息对象。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param nickname 昵称
     * @param tenantId 租户ID
     * @return 用户信息对象
     */
    public static UserInfo of(Long userId, String username, String nickname, String tenantId) {
        return new UserInfo(userId, username, nickname, tenantId, List.of(), List.of());
    }
}