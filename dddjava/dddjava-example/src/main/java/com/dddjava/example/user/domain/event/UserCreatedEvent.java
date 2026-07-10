package com.dddjava.example.user.domain.event;

import com.dddjava.core.event.DomainEvent;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 用户创建成功领域事件。
 *
 * <p>当新用户成功创建并持久化后，由用户聚合根发布此事件。
 * 其他限界上下文或应用服务可以订阅此事件，执行后续的业务逻辑，
 * 如发送欢迎邮件、初始化用户配置、记录审计日志等。</p>
 *
 * <p><b>事件携带信息：</b></p>
 * <ul>
 *   <li>{@code eventId} — 事件唯一标识，用于幂等性处理</li>
 *   <li>{@code userId} — 新创建用户的唯一标识</li>
 *   <li>{@code username} — 新创建用户的用户名</li>
 *   <li>{@code email} — 新创建用户的邮箱地址</li>
 *   <li>{@code nickname} — 新创建用户的昵称</li>
 *   <li>{@code occurredAt} — 事件发生时间</li>
 * </ul>
 *
 * <p>使用 Java 21 的 Record 类实现，确保不可变性和简洁性。</p>
 *
 * @param eventId    事件唯一标识
 * @param userId     用户 ID
 * @param username   用户名
 * @param email      邮箱地址
 * @param nickname   昵称
 * @param occurredAt 事件发生时间
 * @author DDDJava Team
 * @since 1.0.0
 */
public record UserCreatedEvent(
        String eventId,
        Long userId,
        String username,
        String email,
        String nickname,
        LocalDateTime occurredAt
) implements DomainEvent {

    /**
     * 构造用户创建事件（自动生成事件ID和时间）。
     *
     * @param userId   用户 ID
     * @param username 用户名
     * @param email    邮箱地址
     * @param nickname 昵称
     */
    public UserCreatedEvent(Long userId, String username, String email, String nickname) {
        this(
                UUID.randomUUID().toString(),
                userId,
                username,
                email,
                nickname,
                LocalDateTime.now()
        );
    }

    /**
     * 获取领域事件的类型名称。
     *
     * <p>使用固定的事件类型字符串，便于事件订阅者识别和路由。</p>
     *
     * @return 事件类型 "UserCreated"
     */
    @Override
    public String getEventType() {
        return "UserCreated";
    }

    /**
     * 获取触发该事件的聚合根 ID。
     *
     * @return 用户聚合根 ID
     */
    @Override
    public Object getAggregateId() {
        return userId;
    }

    /**
     * 获取触发该事件的聚合根类型名称。
     *
     * @return 聚合根类型 "User"
     */
    @Override
    public String getAggregateType() {
        return "User";
    }

    /**
     * 获取事件携带的业务数据。
     *
     * <p>以 Map 形式提供，方便事件订阅者读取和处理。</p>
     *
     * @return 包含用户信息的键值对
     */
    @Override
    public Map<String, Object> getEventData() {
        return Map.of(
                "userId", userId,
                "username", username,
                "email", email,
                "nickname", nickname
        );
    }
}