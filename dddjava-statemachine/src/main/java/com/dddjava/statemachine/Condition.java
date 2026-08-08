package com.dddjava.statemachine;

/**
 * 状态转换条件接口（Transition Condition）。
 *
 * <p>定义一个状态转换是否满足触发条件的断言。在 {@link StateMachine#fire} 触发事件时，
 * 会依次检查当前状态下绑定到该事件的所有 {@link Transition}，第一个 {@link #isSatisfied}
 * 返回 {@code true} 的转换将被执行。</p>
 *
 * <p>这是一个函数式接口，可通过 Lambda 表达式或方法引用简洁地声明条件逻辑。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 仅当上下文中订单已支付时允许发货
 * Condition<OrderContext> canShip = ctx -> ctx.isPaid();
 *
 * // 始终满足的条件
 * Condition<OrderContext> alwaysTrue = ctx -> true;
 * }</pre>
 *
 * @param <C> 上下文类型（Context），用于承载状态机执行所需的业务数据
 * @author DDDJava Team
 * @since 1.0.0
 * @see Action
 * @see Transition
 * @see StateMachine
 */
@FunctionalInterface
public interface Condition<C> {

    /**
     * 判断在给定上下文下，该状态转换是否满足触发条件。
     *
     * @param context 状态机执行上下文
     * @return {@code true} 表示满足条件可触发转换；{@code false} 表示不满足
     */
    boolean isSatisfied(C context);
}
