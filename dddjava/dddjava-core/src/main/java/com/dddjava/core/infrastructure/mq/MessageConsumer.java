package com.dddjava.core.infrastructure.mq;

/**
 * 消息消费者（MessageConsumer）接口。
 *
 * <p>MessageConsumer 是 DDDJava 框架中消息队列（MQ）的抽象消费者接口，
 * 为应用层提供统一的消息消费 API。所有消息消费者实现类都应实现此接口，
 * 并通过 {@link Component} 注解注册为 Spring Bean。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>消息接收：</b>从消息队列中接收消息并进行业务处理。</li>
 *   <li><b>幂等性保证：</b>通过消息 ID 或业务 ID 去重，确保消息处理的幂等性。</li>
 *   <li><b>异常处理：</b>处理消息消费过程中的异常，支持重试和死信队列。</li>
 *   <li><b>顺序消费：</b>对于需要严格顺序的业务场景，支持顺序消息消费。</li>
 * </ul>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>单一职责：</b>每个 MessageConsumer 实现类只处理一种 Topic 的消息。</li>
 *   <li><b>幂等性：</b>消息可能被重复投递，消费者必须保证幂等性（通过业务 ID 去重）。</li>
 *   <li><b>快速失败：</b>消息处理失败时应快速返回，避免阻塞队列消费。</li>
 *   <li><b>异步处理：</b>耗时操作应异步执行，避免阻塞消息消费线程。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Component
 * public class OrderCreatedConsumer implements MessageConsumer {
 *
 *     private final InventoryService inventoryService;
 *     private final CacheService cacheService;
 *
 *     public OrderCreatedConsumer(InventoryService inventoryService, CacheService cacheService) {
 *         this.inventoryService = inventoryService;
 *         this.cacheService = cacheService;
 *     }
 *
 *     @Override
 *     public void onMessage(String topic, Object message) {
 *         if (!"order.created".equals(topic)) {
 *             return;
 *         }
 *
 *         OrderCreatedMessage msg = (OrderCreatedMessage) message;
 *         String dedupKey = "msg:dedup:" + msg.getMessageId();
 *
 *         // 幂等性检查：防止重复消费
 *         if (cacheService.exists(dedupKey)) {
 *             log.warn("重复消息，已跳过：{}", msg.getMessageId());
 *             return;
 *         }
 *
 *         try {
 *             // 处理业务逻辑：扣减库存
 *             inventoryService.deductStock(msg.getProductId(), msg.getQuantity());
 *
 *             // 记录消息已处理（幂等标记）
 *             cacheService.set(dedupKey, "1", 24, TimeUnit.HOURS);
 *         } catch (Exception e) {
 *             log.error("处理订单创建消息失败：{}", msg.getMessageId(), e);
 *             throw e; // 抛出异常，由 MQ 框架进行重试
 *         }
 *     }
 * }
 * }</pre>
 *
 * <p><b>消息消费可靠性保障：</b></p>
 * <ul>
 *   <li><b>At Most Once：</b>最多消费一次，消息可能丢失，不推荐。</li>
 *   <li><b>At Least Once：</b>至少消费一次（默认），消息可能重复，需保证幂等性。</li>
 *   <li><b>Exactly Once：</b>精确消费一次，实现成本高，需要在业务层面做幂等性保证。</li>
 * </ul>
 *
 * <p>DDDJava 框架采用 "At Least Once + 业务幂等" 的组合策略，确保消息消费的可靠性。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see MessageProducer
 */
public interface MessageConsumer {

    /**
     * 接收并处理消息。
     *
     * <p>当消息队列中有新消息到达时，此方法被调用。实现类应根据 {@code topic}
     * 判断消息类型，并执行相应的业务处理逻辑。</p>
     *
     * <p><b>实现注意事项：</b></p>
     * <ul>
     *   <li><b>幂等性：</b>必须保证消息处理的幂等性，因为消息可能被重复投递。</li>
     *   <li><b>异常处理：</b>如果处理失败，应抛出异常，由 MQ 框架根据配置进行重试。
     *       不要吞掉异常（除非业务上明确不需要重试）。</li>
     *   <li><b>性能：</b>避免在消息处理中执行耗时操作（如复杂的数据库查询、远程调用等），
     *       如确实需要，应异步执行。</li>
     *   <li><b>类型转换：</b>message 参数通常为 JSON 字符串或特定类型的对象，
     *       实现类需要根据实际情况进行类型转换。</li>
     *   <li><b>死信处理：</b>对于重试多次仍失败的消息，可将其发送到死信队列进行人工处理。</li>
     * </ul>
     *
     * @param topic   消息主题，标识消息的业务类型，如 {@code "order.created"}
     * @param message 消息体，内容格式取决于生产者发送的消息类型
     * @throws RuntimeException 处理失败时抛出，由 MQ 框架进行重试
     */
    void onMessage(String topic, Object message);
}