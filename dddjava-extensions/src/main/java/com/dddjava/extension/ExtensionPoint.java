package com.dddjava.extension;

/**
 * 扩展点根接口（Extension Point Root Interface）。
 *
 * <p>{@code ExtensionPoint} 是 DDDJava 扩展点机制中所有扩展点的根标记接口，
 * 参考 alibaba/COLA 的 Extension 设计思想。任何需要支持多业务场景差异化的能力，
 * 都应定义一个继承自本接口的扩展点接口，并为不同业务场景提供差异化的扩展实现。</p>
 *
 * <p><b>设计理念：</b></p>
 * <ul>
 *   <li><b>面向接口：</b>扩展点本身是一个空标记接口，仅用于类型约束，由业务定义具体的方法签名。</li>
 *   <li><b>多场景隔离：</b>同一扩展点可注册多个实现，每个实现绑定到一个 {@link BizScenario 业务场景}，
 *       运行时由 {@link ExtensionExecutor} 按 {@link BizScenario} 路由到匹配的实现。</li>
 *   <li><b>默认兜底：</b>可提供一个未指定业务场景的“默认扩展”，当无精确匹配时自动回退到该实现。</li>
 *   <li><b>解耦业务：</b>调用方只依赖扩展点接口，无需感知具体业务实现，符合开闭原则（OCP）。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 1. 定义扩展点接口
 * public interface OrderPriceExt extends ExtensionPoint {
 *     BigDecimal calculate(Order order);
 * }
 *
 * // 2. 为不同业务场景提供差异化实现
 * @Extension(bizId = "order", useCase = "price", scenario = "vip")
 * public class VipOrderPriceExt implements OrderPriceExt {
 *     public BigDecimal calculate(Order order) { // VIP 折扣逻辑 }
 * }
 *
 * @Extension  // 默认扩展（兜底）
 * public class DefaultOrderPriceExt implements OrderPriceExt {
 *     public BigDecimal calculate(Order order) { // 标准定价逻辑 }
 * }
 *
 * // 3. 调用方按业务场景路由
 * BizScenario scenario = BizScenario.valueOf("order", "price", "vip");
 * BigDecimal price = extensionExecutor.execute(OrderPriceExt.class, scenario, ext -> ext.calculate(order));
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BizScenario
 * @see Extension
 * @see ExtensionExecutor
 */
public interface ExtensionPoint {
}
