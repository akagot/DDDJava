package com.dddjava.core.annotation;

import java.lang.annotation.*;

/**
 * 端口（Port）标记注解。
 *
 * <p>在端口-适配器架构（六边形架构）中，端口是领域层定义的接口，
 * 用于与外部世界进行交互。端口分为输入端口（Input Port）和输出端口（Output Port）。</p>
 *
 * <p><b>端口分类：</b></p>
 * <ul>
 *   <li><b>输入端口（Driving Port）：</b>由应用层或表现层调用，是领域层对外暴露的 API。
 *       如应用服务接口、用例接口等。</li>
 *   <li><b>输出端口（Driven Port）：</b>由领域层定义、基础设施层实现的接口。
 *       如仓储接口、消息发送接口、第三方服务接口等。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 输出端口：仓储接口
 * @Port
 * public interface OrderRepository {
 *     Order findById(Long id);
 *     void save(Order order);
 * }
 *
 * // 输出端口：通知服务接口
 * @Port
 * public interface NotificationService {
 *     void sendOrderConfirmation(Order order);
 * }
 *
 * // 输入端口：应用服务接口
 * @Port
 * public interface OrderApplicationService {
 *     OrderDTO createOrder(CreateOrderCommand command);
 *     OrderDTO cancelOrder(Long orderId);
 * }
 * }</pre>
 *
 * <p><b>注意：</b>此注解为标记注解，仅用于代码文档和可读性目的，
 * 不产生任何运行时行为。它帮助开发者快速识别端口接口，理解系统架构。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainService
 * @see ApplicationService
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.SOURCE)
@Documented
public @interface Port {
    // 标记注解，无需定义属性
}