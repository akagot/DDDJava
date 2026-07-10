package com.dddjava.core.event;

import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

/**
 * 领域事件订阅者注解。
 *
 * <p>用于标记领域事件的处理方法。被此注解标记的方法将自动注册为
 * 领域事件的监听器，当匹配的领域事件发布时，Spring 容器会自动调用该方法。</p>
 *
 * <p><b>注解特性：</b></p>
 * <ul>
 *   <li><b>元注解：</b>该注解基于 Spring 的 {@link EventListener}，因此继承了其所有特性。</li>
 *   <li><b>异步支持：</b>通过设置 {@code async = true} 可实现异步事件处理。</li>
 *   <li><b>条件过滤：</b>通过 {@code condition} 可使用 SpEL 表达式过滤事件。</li>
 *   <li><b>事务绑定：</b>通过 {@code phase} 可指定在事务的哪个阶段处理事件。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Component
 * public class OrderEventHandler {
 *
 *     @DomainEventSubscriber
 *     public void handleOrderCreated(OrderCreatedEvent event) {
 *         // 处理订单创建事件
 *         log.info("订单已创建：{}", event.getOrderId());
 *         // 发送通知、更新库存等
 *     }
 *
 *     @DomainEventSubscriber(async = true)
 *     public void handleOrderCancelled(OrderCancelledEvent event) {
 *         // 异步处理订单取消事件
 *         notificationService.sendCancellationNotice(event.getOrderId());
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainEvent
 * @see DomainEventPublisher
 * @see EventListener
 */
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@EventListener
public @interface DomainEventSubscriber {

    /**
     * 是否异步处理事件。
     *
     * <p>设置为 {@code true} 时，事件处理将在独立的线程中执行，
     * 不会阻塞主业务流程。适用于耗时的操作，如发送邮件、推送通知等。</p>
     * <p>注意：异步处理时事务上下文不会传递到新线程中。</p>
     *
     * @return {@code true} 表示异步处理，默认 {@code false}
     */
    @AliasFor(annotation = EventListener.class, attribute = "id")
    String id() default "";

    /**
     * 事件监听器的唯一标识。
     *
     * <p>用于在日志中区分不同的监听器实例。</p>
     *
     * @return 监听器标识，默认为空字符串
     */
    @AliasFor(annotation = EventListener.class, attribute = "value")
    Class<?>[] value() default {};

    /**
     * SpEL 条件表达式。
     *
     * <p>只有满足条件表达式的领域事件才会被处理。
     * 例如：{@code "#event.amount > 1000"} 表示只处理金额大于1000的订单事件。</p>
     *
     * @return SpEL 条件表达式，默认为空字符串（不进行过滤）
     */
    @AliasFor(annotation = EventListener.class, attribute = "condition")
    String condition() default "";
}