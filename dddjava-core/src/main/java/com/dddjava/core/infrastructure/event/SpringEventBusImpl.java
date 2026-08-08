package com.dddjava.core.infrastructure.event;

import com.dddjava.core.application.event.EventBus;
import com.dddjava.core.event.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Spring 事件总线实现。
 *
 * <p>基于 Spring 的 {@link ApplicationEventPublisher} 实现 {@link EventBus} 接口，
 * 提供同步和异步两种事件发布方式。</p>
 *
 * <p><b>发布方式：</b></p>
 * <ul>
 *   <li><b>同步发布：</b>通过 {@link ApplicationEventPublisher#publishEvent(Object)} 在当前线程中发布事件，
 *       所有监听器将在当前线程中同步执行。适用于需要等待事件处理结果的场景。</li>
 *   <li><b>异步发布：</b>通过 {@link Async} 注解在独立线程池中发布事件，
 *       不阻塞当前线程。适用于耗时操作（如发送邮件、推送通知）。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * private final EventBus eventBus;
 *
 * // 同步发布
 * eventBus.publish(new UserLoginEvent(userId));
 *
 * // 异步发布（需要启用 @EnableAsync）
 * eventBus.publishAsync(new SendEmailEvent(email));
 * }</pre>
 *
 * <p><b>注意事项：</b></p>
 * <ul>
 *   <li>异步发布需要在 Spring 配置类上添加 {@code @EnableAsync} 注解。</li>
 *   <li>异步事件处理时事务上下文不会传递到新线程中。</li>
 *   <li>Spring 事件机制默认使用 Observer 模式，事件发布后所有匹配的监听器都会被调用。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see EventBus
 * @see ApplicationEventPublisher
 */
@Component
public class SpringEventBusImpl implements EventBus {

    private static final Logger log = LoggerFactory.getLogger(SpringEventBusImpl.class);

    /** Spring 事件发布器，由 Spring 容器自动注入 */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 构造 Spring 事件总线实现。
     *
     * @param applicationEventPublisher Spring 事件发布器，不能为 {@code null}
     */
    @Autowired
    public SpringEventBusImpl(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * 同步发布事件。
     *
     * <p>在当前线程中发布事件，所有监听器将在当前线程中同步执行。
     * 发布完成后事件处理也已完成，可以确保事件处理的顺序性。</p>
     *
     * @param event 要发布的事件对象，不能为 {@code null}
     */
    @Override
    public void publish(DomainEvent event) {
        log.debug("同步发布事件: {}", event.getClass().getSimpleName());
        applicationEventPublisher.publishEvent(event);
        log.debug("同步事件发布完成: {}", event.getClass().getSimpleName());
    }

    /**
     * 异步发布事件。
     *
     * <p>在独立线程池中发布事件，不阻塞当前线程。
     * 需要启用 Spring 的异步支持（在配置类上添加 {@code @EnableAsync}）。
     * 异步事件处理失败不会影响主业务流程，但会记录错误日志。</p>
     *
     * @param event 要发布的事件对象，不能为 {@code null}
     */
    @Override
    @Async
    public void publishAsync(DomainEvent event) {
        log.debug("异步发布事件: {}", event.getClass().getSimpleName());
        try {
            applicationEventPublisher.publishEvent(event);
            log.debug("异步事件发布完成: {}", event.getClass().getSimpleName());
        } catch (Exception e) {
            log.error("异步事件发布失败: event={}, error={}", event.getClass().getSimpleName(), e.getMessage(), e);
        }
    }
}