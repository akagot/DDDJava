package com.dddjava.example.user.application.event;

import com.dddjava.example.user.domain.event.UserCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 用户创建事件订阅器（UserCreatedSubscriber）。
 *
 * <p>当用户创建成功后，此订阅器会自动接收到 {@link UserCreatedEvent} 领域事件，
 * 并执行后续的业务处理逻辑，如发送欢迎邮件、初始化用户配置等。</p>
 *
 * <p><b>订阅的事件类型：</b></p>
 * <ul>
 *   <li>{@link UserCreatedEvent} — 用户创建成功事件</li>
 * </ul>
 *
 * <p><b>处理逻辑：</b></p>
 * <ul>
 *   <li>发送欢迎邮件（模拟 - 打印日志）</li>
 *   <li>初始化用户默认配置（模拟 - 打印日志）</li>
 *   <li>记录审计日志（模拟 - 打印日志）</li>
 * </ul>
 *
 * <p><b>注意：</b>在生产环境中，这些模拟操作应替换为实际的服务调用，
 * 如调用邮件服务、配置服务等。事件处理建议使用异步方式，避免阻塞主流程。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see UserCreatedEvent
 */
@Component
public class UserCreatedSubscriber {

    private static final Logger log = LoggerFactory.getLogger(UserCreatedSubscriber.class);

    /**
     * 处理用户创建事件。
     *
     * <p>当系统发布 {@link UserCreatedEvent} 时，Spring 自动调用此方法。
     * 使用 {@link EventListener} 注解实现事件驱动架构，发布者与订阅者完全解耦。</p>
     *
     * <p><b>处理步骤：</b></p>
     * <ol>
     *   <li>发送欢迎邮件给新用户</li>
     *   <li>初始化用户默认配置（如默认关注、默认标签等）</li>
     *   <li>记录用户创建审计日志</li>
     * </ol>
     *
     * @param event 用户创建事件，包含用户的基本信息
     */
    @EventListener
    public void handleUserCreated(UserCreatedEvent event) {
        log.info("========================================");
        log.info("📧 [事件处理] 用户创建事件 - 开始处理");
        log.info("  事件ID: {}", event.eventId());
        log.info("  用户ID: {}", event.userId());
        log.info("  用户名: {}", event.username());
        log.info("  邮箱: {}", event.email());
        log.info("  昵称: {}", event.nickname());
        log.info("  发生时间: {}", event.occurredAt());
        log.info("----------------------------------------");

        // 模拟：发送欢迎邮件
        sendWelcomeEmail(event.username(), event.email());

        // 模拟：初始化用户默认配置
        initDefaultProfile(event.userId(), event.username());

        // 模拟：记录审计日志
        recordAuditLog(event.userId(), event.username());

        log.info("✅ [事件处理] 用户创建事件 - 处理完成");
        log.info("========================================");
    }

    /**
     * 模拟发送欢迎邮件。
     *
     * <p>在生产环境中，应调用实际的邮件服务（如阿里云邮件推送、SendGrid 等）
     * 发送 HTML 格式的欢迎邮件，包含用户注册信息和激活链接。</p>
     *
     * @param username 用户名
     * @param email    邮箱地址
     */
    private void sendWelcomeEmail(String username, String email) {
        log.info("  ✉️  [模拟] 发送欢迎邮件到: {} (用户: {})", email, username);
        // 生产环境示例：
        // emailService.sendWelcomeEmail(email, username);
    }

    /**
     * 模拟初始化用户默认配置。
     *
     * <p>为新用户创建默认的系统配置，如默认关注列表、偏好设置、通知设置等。
     * 在生产环境中，应调用配置服务进行初始化。</p>
     *
     * @param userId   用户 ID
     * @param username 用户名
     */
    private void initDefaultProfile(Long userId, String username) {
        log.info("  ⚙️  [模拟] 初始化用户默认配置: userId={}, username={}", userId, username);
        // 生产环境示例：
        // userConfigService.initDefaultConfig(userId);
    }

    /**
     * 模拟记录审计日志。
     *
     * <p>将用户创建操作记录到审计日志系统，用于合规审计和安全追踪。
     * 在生产环境中，应调用审计服务或写入专用的审计日志表。</p>
     *
     * @param userId   用户 ID
     * @param username 用户名
     */
    private void recordAuditLog(Long userId, String username) {
        log.info("  📋 [模拟] 记录审计日志: 用户创建 - userId={}, username={}", userId, username);
        // 生产环境示例：
        // auditLogService.record("USER_CREATE", userId, "用户注册成功");
    }
}