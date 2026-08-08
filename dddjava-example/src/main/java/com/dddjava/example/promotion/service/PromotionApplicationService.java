package com.dddjava.example.promotion.service;

import com.dddjava.core.annotation.ApplicationService;
import com.dddjava.example.order.domain.model.Order;
import com.dddjava.example.promotion.extension.DiscountCalculatorExtPt;
import com.dddjava.extension.BizScenario;
import com.dddjava.extension.ExtensionExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * 促销应用服务（PromotionApplicationService）。
 *
 * <p>促销应用服务演示了 DDDJava 扩展点机制的核心用法：通过 {@link ExtensionExecutor}
 * 按 {@link BizScenario 业务场景}动态路由到不同的折扣计算实现，
 * 实现同一调用入口、差异化业务逻辑的解耦设计。</p>
 *
 * <p><b>扩展点机制流程：</b></p>
 * <ol>
 *   <li>调用方通过 {@link ExtensionExecutor#execute} 传入扩展点接口和业务场景。</li>
 *   <li>执行器在注册表中按 {@code 精确 → 用例默认 → 业务默认 → 全局默认} 四级回退查找匹配实现。</li>
 *   <li>找到匹配实现后，通过 {@link com.dddjava.extension.ExtensionExecutor.Executor} 回调执行业务逻辑。</li>
 * </ol>
 *
 * <p><b>三种场景演示：</b></p>
 * <ul>
 *   <li><b>普通用户：</b>{@link BizScenario#defaultScenario()} → 路由到 {@link com.dddjava.example.promotion.extension.NormalDiscountCalculator}（不打折）</li>
 *   <li><b>VIP 用户：</b>{@link BizScenario#valueOf(String, String, String) BizScenario.valueOf("shop", "checkout", "vip")}
 *       → 路由到 {@link com.dddjava.example.promotion.extension.VipDiscountCalculator}（9 折）</li>
 *   <li><b>SVIP 用户：</b>{@link BizScenario#valueOf(String, String, String) BizScenario.valueOf("shop", "checkout", "svip")}
 *       → 路由到 {@link com.dddjava.example.promotion.extension.SvipDiscountCalculator}（8 折）</li>
 * </ul>
 *
 * <p><b>设计优势：</b></p>
 * <ul>
 *   <li><b>开闭原则：</b>新增折扣策略只需新增 @Extension 实现，无需修改本服务。</li>
 *   <li><b>场景隔离：</b>不同渠道、不同用户等级的折扣逻辑完全隔离，互不影响。</li>
 *   <li><b>统一入口：</b>调用方只需传入业务场景，执行器自动路由，无需 if-else 分支。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ApplicationService
 * @see ExtensionExecutor
 * @see BizScenario
 * @see DiscountCalculatorExtPt
 */
@ApplicationService
public class PromotionApplicationService {

    private static final Logger log = LoggerFactory.getLogger(PromotionApplicationService.class);

    /**
     * 扩展点执行器。
     * <p>由 Spring 自动注入，负责按业务场景路由到匹配的扩展实现。</p>
     */
    private final ExtensionExecutor extensionExecutor;

    /**
     * 构造促销应用服务。
     *
     * @param extensionExecutor 扩展点执行器
     */
    public PromotionApplicationService(ExtensionExecutor extensionExecutor) {
        this.extensionExecutor = extensionExecutor;
    }

    /**
     * 计算普通用户的折扣金额（不打折）。
     *
     * <p>使用 {@link BizScenario#defaultScenario()} 全局默认场景，
     * 路由到 {@link com.dddjava.example.promotion.extension.NormalDiscountCalculator}，
     * 返回订单原价（无折扣）。</p>
     *
     * @param order 订单聚合根
     * @return 订单原价（不打折）
     */
    public BigDecimal calculateForNormal(Order order) {
        BizScenario scenario = BizScenario.defaultScenario();
        log.info("促销服务 - 普通用户折扣计算: orderNo={}, scenario={}", order.getOrderNo().getValue(), scenario);

        BigDecimal result = extensionExecutor.execute(
                DiscountCalculatorExtPt.class, scenario,
                ext -> ext.calculate(order)
        );

        log.info("促销服务 - 普通用户折扣结果: orderNo={}, original={}, discounted={}",
                order.getOrderNo().getValue(), order.getTotalAmount().getAmount(), result);
        return result;
    }

    /**
     * 计算 VIP 用户的折扣金额（9 折）。
     *
     * <p>使用 {@link BizScenario#valueOf(String, String, String) BizScenario.valueOf("shop", "checkout", "vip")}
     * 精确匹配场景，路由到 {@link com.dddjava.example.promotion.extension.VipDiscountCalculator}，
     * 返回订单原价的 90%。</p>
     *
     * @param order 订单聚合根
     * @return 9 折后的应付金额
     */
    public BigDecimal calculateForVip(Order order) {
        BizScenario scenario = BizScenario.valueOf("shop", "checkout", "vip");
        log.info("促销服务 - VIP用户折扣计算: orderNo={}, scenario={}", order.getOrderNo().getValue(), scenario);

        BigDecimal result = extensionExecutor.execute(
                DiscountCalculatorExtPt.class, scenario,
                ext -> ext.calculate(order)
        );

        log.info("促销服务 - VIP用户折扣结果: orderNo={}, original={}, discounted={}",
                order.getOrderNo().getValue(), order.getTotalAmount().getAmount(), result);
        return result;
    }

    /**
     * 计算 SVIP 用户的折扣金额（8 折）。
     *
     * <p>使用 {@link BizScenario#valueOf(String, String, String) BizScenario.valueOf("shop", "checkout", "svip")}
     * 精确匹配场景，路由到 {@link com.dddjava.example.promotion.extension.SvipDiscountCalculator}，
     * 返回订单原价的 80%。</p>
     *
     * @param order 订单聚合根
     * @return 8 折后的应付金额
     */
    public BigDecimal calculateForSvip(Order order) {
        BizScenario scenario = BizScenario.valueOf("shop", "checkout", "svip");
        log.info("促销服务 - SVIP用户折扣计算: orderNo={}, scenario={}", order.getOrderNo().getValue(), scenario);

        BigDecimal result = extensionExecutor.execute(
                DiscountCalculatorExtPt.class, scenario,
                ext -> ext.calculate(order)
        );

        log.info("促销服务 - SVIP用户折扣结果: orderNo={}, original={}, discounted={}",
                order.getOrderNo().getValue(), order.getTotalAmount().getAmount(), result);
        return result;
    }
}
