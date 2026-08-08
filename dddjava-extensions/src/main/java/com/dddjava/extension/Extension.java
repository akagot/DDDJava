package com.dddjava.extension;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 扩展实现注解（Extension Annotation）。
 *
 * <p>标注在扩展点 {@link ExtensionPoint} 的具体实现类上，声明该实现所绑定的
 * {@link BizScenario 业务场景}。框架启动时会扫描所有标注 {@code @Extension} 的 Bean，
 * 并按其声明的业务场景注册到 {@link ExtensionExecutor} 的路由表中，供运行时按场景路由调用。</p>
 *
 * <p><b>场景绑定：</b>三个属性 {@link #bizId()} / {@link #useCase()} / {@link #scenario()}
 * 共同构成该实现绑定的 {@link BizScenario}。未显式指定的维度取 {@link BizScenario#DEFAULT}，
 * 因此一个不带任何属性的 {@code @Extension} 即为“全局默认扩展”，在无精确匹配时兜底。</p>
 *
 * <p><b>Spring 注册：</b>该注解以 {@link Component} 作为元注解，标注后该类会被 Spring
 * 自动扫描注册为一个 Bean，无需再额外标注 {@code @Component}。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 绑定到 order/price/vip 场景
 * @Extension(bizId = "order", useCase = "price", scenario = "vip")
 * public class VipOrderPriceExt implements OrderPriceExt { ... }
 *
 * // 绑定到 order/price 默认场景（scenario 维度通配）
 * @Extension(bizId = "order", useCase = "price")
 * public class StandardOrderPriceExt implements OrderPriceExt { ... }
 *
 * // 全局默认兜底实现
 * @Extension
 * public class DefaultOrderPriceExt implements OrderPriceExt { ... }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ExtensionPoint
 * @see BizScenario
 * @see ExtensionExecutor
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface Extension {

    /**
     * 业务标识。
     * <p>对应 {@link BizScenario#getBizId()}，默认取 {@link BizScenario#DEFAULT}。</p>
     *
     * @return 业务标识
     */
    String bizId() default BizScenario.DEFAULT;

    /**
     * 用例标识。
     * <p>对应 {@link BizScenario#getUseCase()}，默认取 {@link BizScenario#DEFAULT}。</p>
     *
     * @return 用例标识
     */
    String useCase() default BizScenario.DEFAULT;

    /**
     * 场景标识。
     * <p>对应 {@link BizScenario#getScenario()}，默认取 {@link BizScenario#DEFAULT}。</p>
     *
     * @return 场景标识
     */
    String scenario() default BizScenario.DEFAULT;

    /**
     * Spring Bean 名称别名。
     * <p>等价于 {@link Component#value()}，可显式指定 Bean 名称；未指定时由 Spring 自动生成。</p>
     *
     * @return Bean 名称
     */
    @AliasFor(annotation = Component.class)
    String value() default "";
}
