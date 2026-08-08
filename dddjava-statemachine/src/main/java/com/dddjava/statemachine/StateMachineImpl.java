package com.dddjava.statemachine;

import java.util.Map;

/**
 * 状态机默认实现（State Machine Implementation）。
 *
 * <p>持有构建期生成的 {@code 源状态 -> StateHelper} 转换表，在 {@link #fire} 时
 * 按转换表查找并执行匹配的 {@link Transition}。当无法处理事件时，调用
 * {@link FailCallback} 进行降级处理（默认为空操作）。</p>
 *
 * <p><b>线程安全：</b>该实现构建后转换表不再变更，{@code fire} 仅做读操作，可安全用于并发场景；
 * {@link #setFailCallback} 不应在多线程并发触发事件期间调用。</p>
 *
 * @param <S> 状态类型，需实现 {@link State}
 * @param <E> 事件类型，需实现 {@link Event}
 * @param <C> 上下文类型（Context）
 * @author DDDJava Team
 * @since 1.0.0
 * @see StateMachine
 * @see StateMachineBuilder
 * @see StateHelper
 */
public class StateMachineImpl<S extends State, E extends Event, C> implements StateMachine<S, E, C> {

    /**
     * 状态机标识。
     */
    private final String machineId;

    /**
     * 源状态 -> 状态辅助节点 的转换表。
     */
    private final Map<S, StateHelper<S, E, C>> stateMap;

    /**
     * 事件处理失败回调，默认为空操作。
     */
    private FailCallback<S, E, C> failCallback = (sourceState, event, context) -> {
    };

    /**
     * 构造状态机实例。
     *
     * @param machineId 状态机标识
     * @param stateMap  构建期生成的转换表
     */
    public StateMachineImpl(String machineId, Map<S, StateHelper<S, E, C>> stateMap) {
        this.machineId = machineId;
        this.stateMap = stateMap;
    }

    @Override
    public String getMachineId() {
        return machineId;
    }

    @Override
    public S fire(S sourceState, E event, C context) {
        StateHelper<S, E, C> stateHelper = stateMap.get(sourceState);
        if (stateHelper == null) {
            failCallback.onFail(sourceState, event, context);
            return sourceState;
        }
        for (Transition<S, E, C> transition : stateHelper.getEventTransitions(event)) {
            if (transition.transit(context)) {
                transition.getAction().execute(sourceState, event, context);
                return transition.getTargetState();
            }
        }
        failCallback.onFail(sourceState, event, context);
        return sourceState;
    }

    @Override
    public void setFailCallback(FailCallback<S, E, C> callback) {
        this.failCallback = callback;
    }
}
