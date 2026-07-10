package com.dddjava.core.specification;

/**
 * DDD 规约模式（Specification）接口。
 *
 * <p>规约模式是领域驱动设计中的一种设计模式，用于将业务规则封装为可组合的对象。
 * 通过规约模式，可以将复杂的业务判断逻辑从实体或服务中分离出来，实现规则的复用和组合。</p>
 *
 * <p><b>核心能力：</b></p>
 * <ul>
 *   <li><b>规则验证：</b>通过 {@link #isSatisfiedBy(Object)} 判断候选对象是否满足规则。</li>
 *   <li><b>AND 组合：</b>通过 {@link #and(Specification)} 将多个规约组合为"与"逻辑。</li>
 *   <li><b>OR 组合：</b>通过 {@link #or(Specification)} 将多个规约组合为"或"逻辑。</li>
 *   <li><b>NOT 取反：</b>通过 {@link #not()} 对规约取反。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 定义规约
 * Specification<Order> isExpensive = order -> order.getAmount() > 1000;
 * Specification<Order> isVip = order -> order.getUserType() == UserType.VIP;
 * Specification<Order> isPending = order -> order.getStatus() == OrderStatus.PENDING;
 *
 * // 组合规约
 * Specification<Order> specialOrder = isExpensive.and(isVip).and(isPending.not());
 *
 * // 使用规约
 * if (specialOrder.isSatisfiedBy(order)) {
 *     // 执行特殊处理逻辑
 * }
 * }</pre>
 *
 * @param <T> 规约适用的候选对象类型
 * @author DDDJava Team
 * @since 1.0.0
 */
@FunctionalInterface
public interface Specification<T> {

    /**
     * 判断候选对象是否满足当前规约。
     *
     * <p>这是规约模式的核心方法，每个规约实现必须提供具体的判断逻辑。</p>
     *
     * @param candidate 要验证的候选对象，不能为 {@code null}
     * @return {@code true} 如果候选对象满足规约，否则 {@code false}
     */
    boolean isSatisfiedBy(T candidate);

    /**
     * 与（AND）组合规约。
     *
     * <p>将当前规约与另一个规约进行 AND 组合，只有当两个规约都满足时，
     * 组合规约才返回 {@code true}。</p>
     *
     * @param other 另一个规约，不能为 {@code null}
     * @return AND 组合后的规约
     */
    default Specification<T> and(Specification<T> other) {
        return candidate -> this.isSatisfiedBy(candidate) && other.isSatisfiedBy(candidate);
    }

    /**
     * 或（OR）组合规约。
     *
     * <p>将当前规约与另一个规约进行 OR 组合，只要有一个规约满足，
     * 组合规约就返回 {@code true}。</p>
     *
     * @param other 另一个规约，不能为 {@code null}
     * @return OR 组合后的规约
     */
    default Specification<T> or(Specification<T> other) {
        return candidate -> this.isSatisfiedBy(candidate) || other.isSatisfiedBy(candidate);
    }

    /**
     * 非（NOT）取反规约。
     *
     * <p>对当前规约的结果取反，即原规约返回 {@code true} 时返回 {@code false}，
     * 原规约返回 {@code false} 时返回 {@code true}。</p>
     *
     * @return 取反后的规约
     */
    default Specification<T> not() {
        return candidate -> !this.isSatisfiedBy(candidate);
    }
}