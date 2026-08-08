package com.dddjava.statemachine;

import java.util.HashMap;
import java.util.Map;

/**
 * 状态机构建器（State Machine Builder）。
 *
 * <p>提供 COLA 风格的链式 API，用于声明式地定义状态机的转换规则，并最终构建出
 * {@link StateMachine} 实例。支持外部转换（{@link #externalTransition()}）与
 * 内部转换（{@link #internalTransition()}）两种链式入口。</p>
 *
 * <p><b>链式 API：</b>构建过程通过一组内部接口串联，调用顺序为：</p>
 * <pre>{@code
 * builder.externalTransition()
 *        .from(SOURCE)        // ExternalTransitionBuilder -> From
 *        .to(TARGET)          // From -> On
 *        .on(EVENT)           // On  -> When
 *        .when(condition)     // When -> Perform
 *        .perform(action);    // Perform -> StateMachineBuilder
 * }</pre>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * StateMachineBuilder<OrderState, OrderEvent, OrderContext> builder = new StateMachineBuilder<>();
 *
 * // PENDING --PAY--> PAID
 * builder.externalTransition()
 *         .from(OrderState.PENDING).to(OrderState.PAID).on(OrderEvent.PAY)
 *         .when(ctx -> true)
 *         .perform((from, event, ctx) -> System.out.println("已支付"));
 *
 * // PAID --SHIP--> SHIPPED
 * builder.externalTransition()
 *         .from(OrderState.PAID).to(OrderState.SHIPPED).on(OrderEvent.SHIP)
 *         .when(ctx -> true)
 *         .perform((from, event, ctx) -> System.out.println("已发货"));
 *
 * // 内部转换：PAID 状态下再次收到 PAY 事件仅记录日志，不改变状态
 * builder.internalTransition()
 *         .within(OrderState.PAID).on(OrderEvent.PAY)
 *         .when(ctx -> true)
 *         .perform((from, event, ctx) -> System.out.println("重复支付忽略"));
 *
 * StateMachine<OrderState, OrderEvent, OrderContext> sm = builder.build("ORDER_SM");
 * }</pre>
 *
 * @param <S> 状态类型，需实现 {@link State}
 * @param <E> 事件类型，需实现 {@link Event}
 * @param <C> 上下文类型（Context）
 * @author DDDJava Team
 * @since 1.0.0
 * @see StateMachine
 * @see StateMachineImpl
 * @see Transition
 */
public class StateMachineBuilder<S extends State, E extends Event, C> {

    /**
     * 构建期的转换表：源状态 -> 状态辅助节点。
     */
    private final Map<S, StateHelper<S, E, C>> stateMap = new HashMap<>();

    /**
     * 默认空操作的失败回调。
     */
    private FailCallback<S, E, C> failCallback = (sourceState, event, context) -> {
    };

    /**
     * 开始定义一条外部转换（源状态与目标状态不同）。
     *
     * @return 外部转换流式构建入口
     */
    public ExternalTransition<S, E, C> externalTransition() {
        return new TransitionBuilderImpl<>(this, Transition.Type.EXTERNAL);
    }

    /**
     * 开始定义一条内部转换（源状态与目标状态相同，仅执行动作不改变状态）。
     *
     * @return 内部转换流式构建入口
     */
    public InternalTransition<S, E, C> internalTransition() {
        return new TransitionBuilderImpl<>(this, Transition.Type.INTERNAL);
    }

    /**
     * 设置状态机默认失败回调，构建出的状态机将使用该回调。
     *
     * @param failCallback 失败回调
     * @return 当前构建器，便于链式调用
     */
    public StateMachineBuilder<S, E, C> setFailCallback(FailCallback<S, E, C> failCallback) {
        this.failCallback = failCallback;
        return this;
    }

    /**
     * 构建并返回状态机实例。
     *
     * @param machineId 状态机标识
     * @return 状态机实例
     */
    public StateMachine<S, E, C> build(String machineId) {
        StateMachineImpl<S, E, C> stateMachine = new StateMachineImpl<>(machineId, stateMap);
        stateMachine.setFailCallback(failCallback);
        return stateMachine;
    }

    /**
     * 注册一条转换规则到转换表。
     *
     * @param transition 转换规则
     */
    private void registerTransition(Transition<S, E, C> transition) {
        StateHelper<S, E, C> stateHelper = stateMap.computeIfAbsent(transition.getSourceState(), StateHelper::new);
        stateHelper.addTransition(transition.getEvent(), transition);
        // 为目标状态也建立节点，保证 fire 到任意已声明状态时均能定位
        stateMap.computeIfAbsent(transition.getTargetState(), StateHelper::new);
    }

    /**
     * 外部转换流式构建入口：声明源状态后返回 {@link From}。
     *
     * @param <S> 状态类型
     * @param <E> 事件类型
     * @param <C> 上下文类型
     */
    public interface ExternalTransition<S extends State, E extends Event, C> {

        /**
         * 声明源状态（from-state）。
         *
         * @param state 源状态
         * @return 目标状态声明阶段
         */
        From<S, E, C> from(S state);
    }

    /**
     * 内部转换流式构建入口：声明自循环状态后返回 {@link On}。
     *
     * @param <S> 状态类型
     * @param <E> 事件类型
     * @param <C> 上下文类型
     */
    public interface InternalTransition<S extends State, E extends Event, C> {

        /**
         * 声明自循环状态（源状态与目标状态相同）。
         *
         * @param state 自循环状态
         * @return 事件声明阶段
         */
        On<S, E, C> within(S state);
    }

    /**
     * 目标状态声明阶段：声明目标状态后返回 {@link On}。
     *
     * @param <S> 状态类型
     * @param <E> 事件类型
     * @param <C> 上下文类型
     */
    public interface From<S extends State, E extends Event, C> {

        /**
         * 声明目标状态（to-state）。
         *
         * @param state 目标状态
         * @return 事件声明阶段
         */
        On<S, E, C> to(S state);
    }

    /**
     * 事件声明阶段：声明触发事件后返回 {@link When}。
     *
     * @param <S> 状态类型
     * @param <E> 事件类型
     * @param <C> 上下文类型
     */
    public interface On<S extends State, E extends Event, C> {

        /**
         * 声明触发事件。
         *
         * @param event 触发事件
         * @return 条件声明阶段
         */
        When<S, E, C> on(E event);
    }

    /**
     * 条件声明阶段：声明触发条件后返回 {@link Perform}。
     *
     * @param <S> 状态类型
     * @param <E> 事件类型
     * @param <C> 上下文类型
     */
    public interface When<S extends State, E extends Event, C> {

        /**
         * 声明触发条件。
         *
         * @param condition 触发条件
         * @return 动作声明阶段
         */
        Perform<S, E, C> when(Condition<C> condition);
    }

    /**
     * 动作声明阶段：声明动作后完成本次转换定义并返回构建器。
     *
     * @param <S> 状态类型
     * @param <E> 事件类型
     * @param <C> 上下文类型
     */
    public interface Perform<S extends State, E extends Event, C> {

        /**
         * 声明转换动作，完成转换注册。
         *
         * @param action 转换动作
         * @return 状态机构建器，便于继续链式定义下一条转换
         */
        StateMachineBuilder<S, E, C> perform(Action<S, E, C> action);
    }

    /**
     * 转换流式构建实现，串联各阶段：
     * {@link ExternalTransition}/{@link InternalTransition} → {@link From} → {@link On} → {@link When} → {@link Perform}。
     */
    private static class TransitionBuilderImpl<S extends State, E extends Event, C>
            implements ExternalTransition<S, E, C>, InternalTransition<S, E, C>,
            From<S, E, C>, On<S, E, C>, When<S, E, C>, Perform<S, E, C> {

        private final StateMachineBuilder<S, E, C> builder;
        private final Transition.Type type;

        private S sourceState;
        private S targetState;
        private E event;
        private Condition<C> condition;

        /**
         * 构造转换构建器。
         *
         * @param builder 所属状态机构建器
         * @param type    转换类型
         */
        TransitionBuilderImpl(StateMachineBuilder<S, E, C> builder, Transition.Type type) {
            this.builder = builder;
            this.type = type;
        }

        @Override
        public From<S, E, C> from(S state) {
            this.sourceState = state;
            return this;
        }

        @Override
        public On<S, E, C> to(S state) {
            this.targetState = state;
            return this;
        }

        @Override
        public On<S, E, C> within(S state) {
            this.sourceState = state;
            this.targetState = state;
            return this;
        }

        @Override
        public When<S, E, C> on(E event) {
            this.event = event;
            return this;
        }

        @Override
        public Perform<S, E, C> when(Condition<C> condition) {
            this.condition = condition;
            return this;
        }

        @Override
        public StateMachineBuilder<S, E, C> perform(Action<S, E, C> action) {
            Transition<S, E, C> transition =
                    new Transition<>(sourceState, event, targetState, condition, action, type);
            builder.registerTransition(transition);
            return builder;
        }
    }
}
