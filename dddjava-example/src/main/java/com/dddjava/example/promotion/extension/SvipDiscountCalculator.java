package com.dddjava.example.promotion.extension;

import com.dddjava.example.order.domain.model.Order;
import com.dddjava.extension.Extension;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * SVIP 用户折扣计算器（SvipDiscountCalculator）。
 *
 * <p>SVIP 用户的折扣策略：<b>8 折</b>（即原价的 80%）。
 * 通过 {@link Extension} 注解绑定到业务场景 {@code shop/checkout/svip}，
 * 当 {@link com.dddjava.extension.ExtensionExecutor} 收到该场景的调用请求时，
 * 会路由到本实现。</p>
 *
 * <p><b>场景绑定：</b></p>
 * <pre>{@code
 * @Extension(bizId = "shop", useCase = "checkout", scenario = "svip")
 * }</pre>
 * <p>对应 {@link com.dddjava.extension.BizScenario#valueOf(String, String, String) BizScenario.valueOf("shop", "checkout", "svip")}。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see Extension
 * @see DiscountCalculatorExtPt
 */
@Extension(bizId = "shop", useCase = "checkout", scenario = "svip")
public class SvipDiscountCalculator implements DiscountCalculatorExtPt {

    /**
     * SVIP 折扣率（8 折 = 0.8）。
     */
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.8");

    /**
     * 计算 SVIP 用户的折扣金额（8 折）。
     *
     * <p>将订单原始总金额乘以 0.8，保留 2 位小数（四舍五入）。</p>
     *
     * @param order 订单聚合根
     * @return 8 折后的应付金额
     */
    @Override
    public BigDecimal calculate(Order order) {
        BigDecimal originalAmount = order.getTotalAmount().getAmount();
        return originalAmount.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
