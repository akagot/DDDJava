package com.dddjava.core.infrastructure.mq;

import com.dddjava.core.mq.MessageProducer;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/**
 * RocketMQ 消息生产者实现。
 *
 * <p>基于 RocketMQ 的 {@link RocketMQTemplate} 实现 {@link MessageProducer} 接口，
 * 提供同步、异步和延迟消息发送能力。</p>
 *
 * <p><b>启用条件：</b></p>
 * <p>当类路径中存在 {@code RocketMQTemplate} 类时，此实现自动生效。
 * 这通常意味着项目中已引入 {@code rocketmq-spring-boot-starter} 依赖。</p>
 *
 * <p><b>RocketMQ 消息模型：</b></p>
 * <ul>
 *   <li><b>Topic（主题）：</b>消息的分类，类似邮件的主题。</li>
 *   <li><b>Tag（标签）：</b>主题下的二级分类，用于消息过滤。</li>
 *   <li><b>Producer Group（生产者组）：</b>同一类生产者的集合，用于事务消息。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * private final MessageProducer messageProducer;
 *
 * // 同步发送
 * messageProducer.send("order-topic", "created", orderMessage);
 *
 * // 异步发送
 * messageProducer.sendAsync("order-topic", "created", orderMessage);
 *
 * // 延迟发送（30秒后投递）
 * messageProducer.sendDelay("order-topic", "timeout", orderMessage, 30);
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see MessageProducer
 * @see RocketMQTemplate
 * @see DefaultMessageProducerImpl
 */
@Component
@ConditionalOnClass(RocketMQTemplate.class)
public class RocketMQProducerImpl implements MessageProducer {

    private static final Logger log = LoggerFactory.getLogger(RocketMQProducerImpl.class);

    /** RocketMQ 模板，由 Spring Boot 自动配置 */
    private final RocketMQTemplate rocketMQTemplate;

    /**
     * 构造 RocketMQ 消息生产者实现。
     *
     * @param rocketMQTemplate RocketMQ 模板，不能为 {@code null}
     */
    @Autowired
    public RocketMQProducerImpl(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
        log.info("RocketMQ 消息生产者初始化完成");
    }

    /**
     * 同步发送普通消息。
     *
     * <p>等待消息发送完成后返回，确保消息已成功发送到 Broker。
     * 适用于需要确保消息发送成功的业务场景。</p>
     *
     * @param topic   消息主题，不能为 {@code null}
     * @param tag     消息标签，用于消息过滤，可以为 {@code null}
     * @param message 消息内容，不能为 {@code null}
     */
    @Override
    public void send(String topic, String tag, Object message) {
        try {
            String destination = buildDestination(topic, tag);
            rocketMQTemplate.syncSend(destination, message);
            log.debug("RocketMQ 同步发送成功: topic={}, tag={}", topic, tag);
        } catch (Exception e) {
            log.error("RocketMQ 同步发送失败: topic={}, tag={}, error={}", topic, tag, e.getMessage(), e);
            throw new RuntimeException("RocketMQ 消息发送失败", e);
        }
    }

    /**
     * 异步发送消息。
     *
     * <p>不等待发送结果，立即返回。适用于消息量较大或不关心发送结果的场景。
     * 发送失败时会在回调中记录错误日志。</p>
     *
     * @param topic   消息主题，不能为 {@code null}
     * @param tag     消息标签，用于消息过滤，可以为 {@code null}
     * @param message 消息内容，不能为 {@code null}
     */
    @Override
    public void sendAsync(String topic, String tag, Object message) {
        try {
            String destination = buildDestination(topic, tag);
            // 异步发送，添加回调处理
            rocketMQTemplate.asyncSend(destination, message, new org.apache.rocketmq.client.producer.SendCallback() {
                @Override
                public void onSuccess(org.apache.rocketmq.client.producer.SendResult sendResult) {
                    log.debug("RocketMQ 异步发送成功: topic={}, tag={}, msgId={}",
                            topic, tag, sendResult.getMsgId());
                }

                @Override
                public void onException(Throwable e) {
                    log.error("RocketMQ 异步发送失败: topic={}, tag={}, error={}",
                            topic, tag, e.getMessage(), e);
                }
            });
        } catch (Exception e) {
            log.error("RocketMQ 异步发送异常: topic={}, tag={}, error={}", topic, tag, e.getMessage(), e);
        }
    }

    /**
     * 发送延迟消息。
     *
     * <p>发送一条延迟消息，消息将在指定延迟时间后被消费者接收。
     * RocketMQ 支持 18 个延迟级别：1s/5s/10s/30s/1m/2m/3m/4m/5m/6m/7m/8m/9m/10m/20m/30m/1h/2h。
     * 本方法会自动选择最接近的延迟级别。</p>
     *
     * @param topic        消息主题，不能为 {@code null}
     * @param tag          消息标签，用于消息过滤，可以为 {@code null}
     * @param message      消息内容，不能为 {@code null}
     * @param delaySeconds 延迟时间（秒），必须大于 0
     */
    @Override
    public void sendDelay(String topic, String tag, Object message, long delaySeconds) {
        try {
            String destination = buildDestination(topic, tag);
            // 构建 Spring 消息，设置延迟级别
            int delayLevel = convertDelayLevel(delaySeconds);
            org.springframework.messaging.Message<?> springMessage = MessageBuilder
                    .withPayload(message)
                    .setHeader("DELAY", delayLevel)
                    .build();
            rocketMQTemplate.syncSend(destination, springMessage, rocketMQTemplate.getProducer().getSendMsgTimeout());
            log.debug("RocketMQ 延迟发送成功: topic={}, tag={}, delay={}s, level={}",
                    topic, tag, delaySeconds, delayLevel);
        } catch (Exception e) {
            log.error("RocketMQ 延迟发送失败: topic={}, tag={}, delay={}s, error={}",
                    topic, tag, delaySeconds, e.getMessage(), e);
            throw new RuntimeException("RocketMQ 延迟消息发送失败", e);
        }
    }

    /**
     * 构建 RocketMQ 消息目标地址。
     *
     * <p>格式为 {@code topic:tag}，例如 "order-topic:created"。
     * 如果 tag 为空或 null，则只使用 topic。</p>
     *
     * @param topic 消息主题，不能为 {@code null}
     * @param tag   消息标签，可以为 {@code null}
     * @return 目标地址字符串
     */
    private String buildDestination(String topic, String tag) {
        if (tag == null || tag.isEmpty()) {
            return topic;
        }
        return topic + ":" + tag;
    }

    /**
     * 将延迟秒数转换为 RocketMQ 延迟级别。
     *
     * <p>RocketMQ 支持以下延迟级别（从 1 开始）：</p>
     * <pre>
     * 1: 1s    2: 5s    3: 10s    4: 30s
     * 5: 1m    6: 2m    7: 3m     8: 4m
     * 9: 5m   10: 6m   11: 7m    12: 8m
     * 13: 9m  14: 10m  15: 20m   16: 30m
     * 17: 1h  18: 2h
     * </pre>
     *
     * @param delaySeconds 延迟秒数
     * @return 最接近的延迟级别（1-18）
     */
    private int convertDelayLevel(long delaySeconds) {
        if (delaySeconds <= 1) return 1;
        if (delaySeconds <= 5) return 2;
        if (delaySeconds <= 10) return 3;
        if (delaySeconds <= 30) return 4;
        if (delaySeconds <= 60) return 5;
        if (delaySeconds <= 120) return 6;
        if (delaySeconds <= 180) return 7;
        if (delaySeconds <= 240) return 8;
        if (delaySeconds <= 300) return 9;
        if (delaySeconds <= 360) return 10;
        if (delaySeconds <= 420) return 11;
        if (delaySeconds <= 480) return 12;
        if (delaySeconds <= 540) return 13;
        if (delaySeconds <= 600) return 14;
        if (delaySeconds <= 1200) return 15;
        if (delaySeconds <= 1800) return 16;
        if (delaySeconds <= 3600) return 17;
        return 18; // 最大 2 小时
    }
}