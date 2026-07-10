package com.dddjava.example.user.domain.model;

/**
 * 用户状态枚举。
 *
 * <p>定义用户生命周期中的三种状态，用于控制用户的可操作性和可见性。
 * 状态变更应通过聚合根（User）的领域方法进行，而非直接修改状态字段。</p>
 *
 * <p><b>状态流转规则：</b></p>
 * <ul>
 *   <li><b>ACTIVE（激活）：</b>新创建用户默认为激活状态，可正常使用所有功能。</li>
 *   <li><b>DISABLED（禁用）：</b>管理员手动禁用，用户无法登录和使用系统，但数据保留。</li>
 *   <li><b>DELETED（已删除）：</b>逻辑删除标记，用户数据不可见但物理保留，满足审计合规要求。</li>
 * </ul>
 *
 * <p><b>状态流转图：</b></p>
 * <pre>
 * ACTIVE ──disable()──▶ DISABLED ──enable()──▶ ACTIVE
 *    │                                              │
 *    └────────────delete()──────────────────────────┘
 *                     ▼
 *                 DELETED（不可逆）
 * </pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
public enum UserStatus {

    /**
     * 激活状态 - 用户可以正常登录和使用系统功能。
     */
    ACTIVE("激活"),

    /**
     * 禁用状态 - 用户被管理员禁用，无法登录，但数据保留可恢复。
     */
    DISABLED("禁用"),

    /**
     * 已删除状态 - 用户被逻辑删除，数据不可见但物理保留，不可恢复。
     */
    DELETED("已删除");

    /**
     * 状态的中文描述。
     */
    private final String description;

    /**
     * 构造用户状态枚举。
     *
     * @param description 状态的中文描述
     */
    UserStatus(String description) {
        this.description = description;
    }

    /**
     * 获取状态的中文描述。
     *
     * @return 状态描述
     */
    public String getDescription() {
        return description;
    }
}