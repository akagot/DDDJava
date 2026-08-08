package com.dddjava.example.promotion.extension;

import com.dddjava.example.order.domain.model.Order;
import com.dddjava.extension.Extension;

import java.math.BigDecimal;

/**
 * 普通用户折扣计算器（NormalDiscountCalculator）。
 *
 * <p>普通用户的默认折扣策略：<b>不打折</b>，按订单原价返回。
 * 使用 {@link Extension} 注解但不指定任何业务场景参数，
 * 作为全局默认扩展（{@link com.dddjava.extension.BizScenario#defaultScenario()}），
 * 当无精确匹配的场景时自动兜底。</p>
 *
 * <p><b>路由优先级：</b>{@link com.dddjava.extension.ExtensionExecutor} 在找不到精确匹配的
 * VIP/SVIP 扩展时，会逐级回退到本默认实现。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see Extension
 * @see DiscountCalculatorExtPt
 */
@Extension
public class NormalDiscountCalculator implements DiscountCalculatorExtPt {

    /**
     * 计算普通用户的折扣金额（不打折）。
     *
     * <p>普通用户无折扣优惠，直接返回订单原始总金额。</p>
     *
     * @param order 订单聚合根
     * @return 订单原始总金额（不打折）
     */
    @Override
    public BigDecimal calculate(Order order) {
        BigDecimal originalAmount = order.getTotalAmount().getAmount();
        return originalAmount;
    }
}
