package com.dddjava.core.infrastructure.mq;

import com.dddjava.core.mq.MessageProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 默认消息生产者实现（降级方案）。
 *
 * <p>当项目中未引入 RocketMQ 依赖时，此实现作为降级方案自动生效。
 * 基于 Spring 的 {@link ApplicationEventPublisher} 在进程内发布消息，
 * 适用于本地开发或测试环境。</p>
 *
 * <p><b>启用条件：</b></p>
 * <p>当 Spring 容器中不存在 {@link RocketMQProducerImpl} Bean 时，
 * 此实现自动生效。即类路径中无 {@code RocketMQTemplate}。</p>
 *
 * <p><b>局限性：</b></p>
 * <ul>
 *   <li><b>进程内传递：</b>消息仅在当前 JVM 进程内传递，不支持跨进程通信。</li>
 *   <li><b>无持久化：</b>消息不持久化，应用重启后丢失。</li>
 *   <li><b>无延迟：</b>不支持真正的延迟消息，延迟发送直接执行。</li>
 *   <li><b>仅开发测试：</b>生产环境应使用 RocketMQ 等真正的消息中间件。</li>
 * </ul>
 *
 * <p><b>使用场景：</b></p>
 * <ul>
 *   <li>本地开发环境（无 RocketMQ 可用）。</li>
 *   <li>单元测试中需要模拟消息发送的场景。</li>
 *   <li>单机部署且对消息可靠性要求不高的场景。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see MessageProducer
 * @see ApplicationEventPublisher
 * @see RocketMQProducerImpl
 */
@Component
@ConditionalOnMissingBean(RocketMQProducerImpl.class)
public class DefaultMessageProducerImpl implements MessageProducer {

    private static final Logger log = LoggerFactory.getLogger(DefaultMessageProducerImpl.class);

    /** Spring 事件发布器，用于进程内消息传递 */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 构造默认消息生产者实现。
     *
     * @param applicationEventPublisher Spring 事件发布器，不能为 {@code null}
     */
    @Autowired
    public DefaultMessageProducerImpl(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
        log.info("默认消息生产者初始化完成（仅适用于进程内通信）");
    }

    /**
     * 同步发送消息（进程内）。
     *
     * <p>通过 Spring 事件机制在进程内发送消息。由于是进程内通信，
     * 同步和异步效果相同。</p>
     *
     * @param topic   消息主题，不能为 {@code null}
     * @param tag     消息标签，不能为 {@code null}
     * @param message 消息内容，不能为 {@code null}
     */
    @Override
    public void send(String topic, String tag, Object message) {
        try {
            log.debug("进程内发送消息: topic={}, tag={}", topic, tag);
            applicationEventPublisher.publishEvent(new InProcessMessage(topic, tag, message));
        } catch (Exception e) {
            log.error("进程内发送消息失败: topic={}, tag={}, error={}", topic, tag, e.getMessage(), e);
        }
    }

    /**
     * 异步发送消息（进程内）。
     *
     * <p>由于是进程内通信，与同步发送效果相同。</p>
     *
     * @param topic   消息主题，不能为 {@code null}
     * @param tag     消息标签，不能为 {@code null}
     * @param message 消息内容，不能为 {@code null}
     */
    @Override
    public void sendAsync(String topic, String tag, Object message) {
        // 进程内通信，同步和异步效果相同
        send(topic, tag, message);
    }

    /**
     * 发送延迟消息（进程内）。
     *
     * <p>由于是进程内通信，不支持真正的延迟投递，直接发送消息。
     * 如需真正的延迟消息，请使用 RocketMQ。</p>
     *
     * @param topic        消息主题，不能为 {@code null}
     * @param tag          消息标签，不能为 {@code null}
     * @param message      消息内容，不能为 {@code null}
     * @param delaySeconds 延迟时间（秒），进程内模式下忽略此参数
     */
    @Override
    public void sendDelay(String topic, String tag, Object message, long delaySeconds) {
        log.debug("进程内发送延迟消息（忽略延迟）: topic={}, tag={}, delay={}s", topic, tag, delaySeconds);
        send(topic, tag, message);
    }

    /**
     * 进程内消息事件。
     *
     * <p>封装了 topic、tag 和消息内容，供 Spring 事件监听器消费。</p>
     */
    public record InProcessMessage(String topic, String tag, Object payload) {
    }
}