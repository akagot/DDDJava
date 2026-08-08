package com.dddjava.statemachine;

import lombok.Getter;

/**
 * 状态转换（State Transition）。
 *
 * <p>描述状态机中一条完整的状态流转规则：在 {@link #sourceState 源状态}下接收到
 * {@link #event 事件}，且 {@link #condition 条件}满足时，执行 {@link #action 动作}
 * 并流转到 {@link #targetState 目标状态}。</p>
 *
 * <p><b>转换类型：</b>通过 {@link Type} 区分外部转换与内部转换：</p>
 * <ul>
 *   <li>{@link Type#EXTERNAL 外部转换}：源状态与目标状态不同，状态会真实发生变化。</li>
 *   <li>{@link Type#INTERNAL 内部转换}：源状态与目标状态相同，仅触发动作但不改变状态，
 *   常用于“自循环”场景（如订单在已支付状态下再次收到支付事件时仅记录日志）。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * Transition<OrderState, OrderEvent, OrderContext> t = new Transition<>(
 *     OrderState.PENDING, OrderEvent.PAY, OrderState.PAID,
 *     ctx -> ctx.getAmount().compareTo(BigDecimal.ZERO) > 0,
 *     (from, event, ctx) -> log.info("订单已支付"),
 *     Transition.Type.EXTERNAL);
 * }</pre>
 *
 * @param <S> 状态类型，需实现 {@link State}
 * @param <E> 事件类型，需实现 {@link Event}
 * @param <C> 上下文类型（Context）
 * @author DDDJava Team
 * @since 1.0.0
 * @see Condition
 * @see Action
 * @see StateHelper
 */
@Getter
public class Transition<S extends State, E extends Event, C> {

    /**
     * 转换类型枚举。
     */
    public enum Type {
        /**
         * 外部转换：源状态与目标状态不同，状态发生真实变化。
         */
        EXTERNAL,

        /**
         * 内部转换：源状态与目标状态相同，仅执行动作但不改变状态。
         */
        INTERNAL
    }

    /**
     * 源状态（from-state）。
     * <p>触发该转换时状态机当前所处的状态。</p>
     */
    private final S sourceState;

    /**
     * 触发事件（event）。
     * <p>在源状态下接收到该事件时，本转换才会被评估。</p>
     */
    private final E event;

    /**
     * 目标状态（to-state）。
     * <p>转换执行后状态机进入的新状态；内部转换下与源状态相同。</p>
     */
    private final S targetState;

    /**
     * 触发条件（condition）。
     * <p>仅当该条件返回 {@code true} 时，本转换才会被真正执行。</p>
     */
    private final Condition<C> condition;

    /**
     * 转换动作（action）。
     * <p>转换被触发时执行的副作用逻辑。</p>
     */
    private final Action<S, E, C> action;

    /**
     * 转换类型（external / internal）。
     */
    private final Type type;

    /**
     * 构造状态转换。
     *
     * @param sourceState 源状态
     * @param event       触发事件
     * @param targetState 目标状态
     * @param condition   触发条件
     * @param action      转换动作
     * @param type        转换类型
     */
    public Transition(S sourceState, E event, S targetState, Condition<C> condition, Action<S, E, C> action, Type type) {
        this.sourceState = sourceState;
        this.event = event;
        this.targetState = targetState;
        this.condition = condition;
        this.action = action;
        this.type = type;
    }

    /**
     * 判断在给定上下文下本转换是否满足触发条件。
     *
     * @param context 状态机执行上下文
     * @return {@code true} 表示满足条件
     */
    public boolean transit(C context) {
        return condition == null || condition.isSatisfied(context);
    }
}
