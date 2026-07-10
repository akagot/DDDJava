package com.dddjava.core.annotation;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 领域服务（DomainService）注解。
 *
 * <p>用于标记领域层的服务类。领域服务是领域驱动设计中的重要概念，
 * 当某个业务逻辑不属于任何单一的实体或值对象时，应将其封装在领域服务中。</p>
 *
 * <p><b>使用场景：</b></p>
 * <ul>
 *   <li>跨多个聚合的业务逻辑，如"转账"涉及两个账户聚合。</li>
 *   <li>复杂的计算逻辑，不适合放在实体中。</li>
 *   <li>与外部领域的交互逻辑，如调用第三方服务进行风控校验。</li>
 *   <li>领域事件的编排和处理。</li>
 * </ul>
 *
 * <p><b>与 ApplicationService 的区别：</b></p>
 * <ul>
 *   <li><b>DomainService：</b>属于领域层，包含核心业务逻辑，不依赖基础设施。</li>
 *   <li><b>ApplicationService：</b>属于应用层，负责协调领域对象完成用例，处理事务和权限。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @DomainService
 * public class TransferService {
 *     public void transfer(Account from, Account to, Money amount) {
 *         from.debit(amount);
 *         to.credit(amount);
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ApplicationService
 * @see Component
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface DomainService {

    /**
     * Spring Bean 的名称。
     *
     * <p>如果不指定，则默认使用类名首字母小写作为 Bean 名称。</p>
     *
     * @return Bean 名称
     */
    @AliasFor(annotation = Component.class, attribute = "value")
    String value() default "";
}