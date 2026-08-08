package com.dddjava.statemachine;

/**
 * 状态机接口（State Machine）。
 *
 * <p>定义状态机的核心行为：在给定源状态下触发事件，依据预先注册的转换规则，
 * 执行匹配的动作并返回流转后的目标状态。</p>
 *
 * <p><b>触发流程：</b></p>
 * <ol>
 *   <li>根据源状态定位其 {@link StateHelper}；</li>
 *   <li>在该状态下查找绑定到事件的 {@link Transition} 列表；</li>
 *   <li>依次评估各转换的 {@link Condition}，首个满足者执行其 {@link Action} 并返回目标状态；</li>
 *   <li>若无任何转换满足，则调用 {@link FailCallback} 并返回源状态。</li>
 * </ol>
 *
 * @param <S> 状态类型，需实现 {@link State}
 * @param <E> 事件类型，需实现 {@link Event}
 * @param <C> 上下文类型（Context）
 * @author DDDJava Team
 * @since 1.0.0
 * @see StateMachineBuilder
 * @see StateMachineImpl
 * @see StateMachineFactory
 */
public interface StateMachine<S extends State, E extends Event, C> {

    /**
     * 获取状态机标识。
     *
     * @return 状态机标识（machineId）
     */
    String getMachineId();

    /**
     * 触发事件，执行状态流转。
     *
     * @param sourceState 当前源状态
     * @param event       触发的事件
     * @param context     状态机执行上下文
     * @return 流转后的目标状态；若无匹配转换则返回源状态
     */
    S fire(S sourceState, E event, C context);

    /**
     * 设置事件处理失败时的回调。
     *
     * @param callback 失败回调
     */
    void setFailCallback(FailCallback<S, E, C> callback);
}
