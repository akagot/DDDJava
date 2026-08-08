package com.dddjava.core.specification;

/**
 * 抽象规约（AbstractSpecification）基类。
 *
 * <p>AbstractSpecification 是 {@link Specification} 接口的骨架实现，采用<b>模板方法模式</b>
 * （Template Method）将 {@code isSatisfiedBy} 声明为抽象方法，由子类提供具体判断逻辑；
 * 同时提供 {@code and}/{@code or}/{@code not} 的默认组合实现，返回 {@link Specification}
 * 类型的组合规约，便于链式拼接。</p>
 *
 * <p><b>设计动机：</b></p>
 * <p>{@link Specification} 接口已通过 default 方法提供了 {@code and}/{@code or}/{@code not}，
 * 但当一个规约需要同时承载「判断逻辑」与「可被仓储翻译为查询条件」的能力时，使用抽象类作为
 * 统一基类更利于扩展：仓储可针对 {@code AbstractSpecification} 子类做类型识别与转换
 * （如翻译为 MyBatis-Plus 的 QueryWrapper、JPA 的 Predicate），而接口的 default 方法
 * 无法承载这种「可被识别的复合结构」语义。本类为这种扩展场景提供了统一骨架。</p>
 *
 * <p><b>模板方法模式：</b></p>
 * <ul>
 *   <li><b>抽象步骤：</b>{@link #isSatisfiedBy(Object)} 由子类实现，定义具体的业务判断规则。</li>
 *   <li><b>固定流程：</b>{@code and}/{@code or}/{@code not} 的组合语义由基类统一保证，
 *       子类无需重复实现组合逻辑。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 1. 定义具体规约（继承 AbstractSpecification）
 * public class VipUserSpec extends AbstractSpecification<User> {
 *     {@literal @}Override
 *     public boolean isSatisfiedBy(User user) {
 *         return user.getLevel() >= 5 && user.getPoints() > 1000;
 *     }
 * }
 *
 * public class AdultSpec extends AbstractSpecification<User> {
 *     {@literal @}Override
 *     public boolean isSatisfiedBy(User user) {
 *         return user.getAge() >= 18;
 *     }
 * }
 *
 * // 2. 链式组合
 * Specification<User> target = new VipUserSpec().and(new AdultSpec());
 * List<User> users = userRepository.findBySpecification(target);
 * }</pre>
 *
 * @param <T> 规约适用的候选对象类型
 * @author DDDJava Team
 * @since 1.0.0
 * @see Specification
 */
public abstract class AbstractSpecification<T> implements Specification<T> {

    /**
     * 判断候选对象是否满足当前规约。
     *
     * <p>这是模板方法中的抽象步骤，由子类提供具体的业务判断逻辑。
     * 基类不提供默认实现，强制子类明确表达规则。</p>
     *
     * @param candidate 要验证的候选对象，不能为 {@code null}
     * @return {@code true} 如果候选对象满足规约，否则 {@code false}
     */
    @Override
    public abstract boolean isSatisfiedBy(T candidate);
}
