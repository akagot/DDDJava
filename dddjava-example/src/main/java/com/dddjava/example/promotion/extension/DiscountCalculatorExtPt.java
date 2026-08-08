package com.dddjava.example.promotion.extension;

import com.dddjava.example.order.domain.model.Order;
import com.dddjava.extension.ExtensionPoint;

import java.math.BigDecimal;

/**
 * 折扣计算扩展点（DiscountCalculatorExtPt）。
 *
 * <p>定义订单折扣计算的能力契约，继承自 {@link ExtensionPoint}。
 * 不同用户等级（普通、VIP、SVIP）可提供差异化的折扣实现，
 * 运行时由 {@link com.dddjava.extension.ExtensionExecutor} 按
 * {@link com.dddjava.extension.BizScenario 业务场景}路由到匹配的实现。</p>
 *
 * <p><b>扩展点设计理念：</b></p>
 * <ul>
 *   <li><b>面向接口：</b>调用方只依赖本接口，无需感知具体折扣实现。</li>
 *   <li><b>多场景隔离：</b>同一扩展点可注册多个实现，每个绑定到不同的业务场景。</li>
 *   <li><b>默认兜底：</b>可提供一个未指定业务场景的"默认扩展"，无精确匹配时自动回退。</li>
 *   <li><b>解耦业务：</b>新增折扣策略只需新增扩展实现，无需修改调用方代码，符合开闭原则（OCP）。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 定义扩展点接口
 * public interface DiscountCalculatorExtPt extends ExtensionPoint {
 *     BigDecimal calculate(Order order);
 * }
 *
 * // 为不同场景提供差异化实现
 * @Extension(bizId = "shop", useCase = "checkout", scenario = "vip")
 * public class VipDiscountCalculator implements DiscountCalculatorExtPt {
 *     public BigDecimal calculate(Order order) { // VIP 9 折 }
 * }
 *
 * // 调用方按场景路由
 * BizScenario scenario = BizScenario.valueOf("shop", "checkout", "vip");
 * BigDecimal price = extensionExecutor.execute(DiscountCalculatorExtPt.class, scenario, ext -> ext.calculate(order));
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ExtensionPoint
 * @see com.dddjava.extension.Extension
 * @see com.dddjava.extension.ExtensionExecutor
 * @see com.dddjava.extension.BizScenario
 */
public interface DiscountCalculatorExtPt extends ExtensionPoint {

    /**
     * 计算订单折扣后的应付金额。
     *
     * <p>根据订单信息和当前扩展实现绑定的折扣策略，计算折扣后的最终金额。
     * 不同用户等级的扩展实现会返回不同的折扣结果。</p>
     *
     * @param order 订单聚合根，不能为 {@code null}
     * @return 折扣后的应付金额（{@link BigDecimal}）
     */
    BigDecimal calculate(Order order);
}
