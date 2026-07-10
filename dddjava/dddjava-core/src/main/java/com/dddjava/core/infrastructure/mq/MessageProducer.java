package com.dddjava.core.infrastructure.mq;

import java.util.concurrent.TimeUnit;

/**
 * 消息生产者（MessageProducer）接口。
 *
 * <p>MessageProducer 是 DDDJava 框架中消息队列（MQ）的抽象生产者接口，
 * 为应用层提供统一的消息发送 API。通过接口抽象，上层业务代码无需感知底层
 * 消息中间件的具体实现（如 RabbitMQ、Kafka、RocketMQ）。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>同步发送：</b>同步发送消息，等待 Broker 确认后返回，确保消息可靠性。</li>
 *   <li><b>异步发送：</b>异步发送消息，不阻塞主线程，适用于高吞吐量场景。</li>
 *   <li><b>延迟发送：</b>发送延迟消息，指定时间后投递，适用于定时任务、超时处理等场景。</li>
 *   <li><b>消息序列化：</b>自动将消息对象序列化为 JSON 或二进制格式发送。</li>
 * </ul>
 *
 * <p><b>使用场景：</b></p>
 * <ul>
 *   <li><b>异步解耦：</b>订单创建后异步通知库存系统、物流系统，不阻塞主流程。</li>
 *   <li><b>削峰填谷：</b>高并发场景下将请求写入消息队列，由消费者匀速处理。</li>
 *   <li><b>最终一致性：</b>分布式事务中通过消息队列实现跨服务的数据最终一致性。</li>
 *   <li><b>延迟处理：</b>订单超时未支付自动取消（延迟 30 分钟发送消息）。</li>
 *   <li><b>日志收集：</b>将操作日志异步发送到消息队列，由日志服务统一处理。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Service
 * public class OrderService {
 *
 *     private final MessageProducer messageProducer;
 *
 *     public OrderService(MessageProducer messageProducer) {
 *         this.messageProducer = messageProducer;
 *     }
 *
 *     @Transactional
 *     public void createOrder(CreateOrderCommand command) {
 *         // 1. 创建订单并持久化
 *         Order order = orderRepository.save(Order.create(command));
 *
 *         // 2. 发送订单创建消息（异步通知库存系统）
 *         OrderCreatedMessage message = OrderCreatedMessage.from(order);
 *         messageProducer.sendAsync("order.created", message);
 *
 *         // 3. 发送延迟消息（30 分钟后检查订单是否已支付）
 *         messageProducer.sendDelay("order.timeout.check", message, 30, TimeUnit.MINUTES);
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see MessageConsumer
 */
public interface MessageProducer {

    /**
     * 同步发送消息到指定主题（Topic）。
     *
     * <p>同步发送消息，等待 Broker 确认后返回。此方法保证消息一定被发送到 Broker，
     * 适用于对消息可靠性要求较高的场景（如订单创建、支付通知等）。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>同步发送会阻塞当前线程，直到 Broker 返回确认。</li>
     *   <li>如果发送失败（如网络超时、Broker 不可用），会抛出异常。</li>
     *   <li>消息对象将自动序列化为 JSON 格式（通过 Jackson 序列化器）。</li>
     *   <li>Topic 命名建议：使用点号分隔的命名空间，如 {@code "order.created"}、{@code "user.registered"}。</li>
     * </ul>
     *
     * @param topic   消息主题，不能为 {@code null} 或空字符串。用于路由消息到对应的消费者
     * @param message 消息体，不能为 {@code null}。将自动序列化为 JSON 格式
     */
    void send(String topic, Object message);

    /**
     * 异步发送消息到指定主题（Topic）。
     *
     * <p>异步发送消息，方法立即返回，不等待 Broker 确认。适用于高吞吐量场景，
     * 以及不需要严格保证消息可靠性的场景（如日志记录、埋点数据等）。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>异步发送不阻塞主线程，性能优于同步发送。</li>
     *   <li>发送失败时通常通过回调（Callback）处理，不会直接抛出异常。</li>
     *   <li>在高并发场景下，异步发送能显著提升系统吞吐量。</li>
     *   <li>腾讯云 RocketMQ 等消息中间件实现时，使用异步发送 API。</li>
     * </ul>
     *
     * @param topic   消息主题，不能为 {@code null} 或空字符串
     * @param message 消息体，不能为 {@code null}
     */
    void sendAsync(String topic, Object message);

    /**
     * 发送延迟消息到指定主题（Topic）。
     *
     * <p>发送延迟消息，消息在指定的延迟时间后才投递给消费者。适用于需要定时处理
     * 的场景，如订单超时取消、定时提醒等。</p>
     *
     * <p><b>延迟消息级别：</b></p>
     * <p>不同的消息中间件对延迟消息的支持程度不同：</p>
     * <ul>
     *   <li><b>RocketMQ：</b>支持 18 个固定延迟级别（1s/5s/10s/30s/1m/2m/3m/4m/5m/6m/7m/8m/9m/10m/20m/30m/1h/2h）。</li>
     *   <li><b>RabbitMQ：</b>通过死信队列（DLX）+ TTL 实现延迟消息。</li>
     *   <li><b>Kafka：</b>原生不支持延迟消息，需通过外部组件实现。</li>
     * </ul>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li><b>订单超时取消：</b>下单后延迟 30 分钟发送消息，消费者检查订单是否支付，未支付则取消。</li>
     *   <li><b>定时提醒：</b>会议开始前 15 分钟发送提醒消息。</li>
     *   <li><b>延迟重试：</b>消息处理失败后延迟一段时间重试。</li>
     * </ul>
     *
     * @param topic   消息主题，不能为 {@code null} 或空字符串
     * @param message 消息体，不能为 {@code null}
     * @param delay   延迟时间数值
     * @param unit    延迟时间单位
     */
    void sendDelay(String topic, Object message, long delay, TimeUnit unit);
}