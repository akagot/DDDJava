package com.dddjava.statemachine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 状态辅助类（State Helper）。
 *
 * <p>封装单个状态节点的事件 -> 转换列表 的查找逻辑。状态机内部以
 * {@code 源状态 -> StateHelper} 的形式组织所有转换，{@link StateMachineImpl}
 * 触发事件时通过本类快速定位该状态下绑定到指定事件的所有 {@link Transition}。</p>
 *
 * <p><b>设计说明：</b></p>
 * <ul>
 *   <li>同一状态下、同一事件可绑定多条转换，按注册顺序依次评估，首个满足条件者生效。</li>
 *   <li>查找结果返回不可变视图，避免外部误改内部结构。</li>
 * </ul>
 *
 * @param <S> 状态类型，需实现 {@link State}
 * @param <E> 事件类型，需实现 {@link Event}
 * @param <C> 上下文类型（Context）
 * @author DDDJava Team
 * @since 1.0.0
 * @see Transition
 * @see StateMachineImpl
 */
public class StateHelper<S extends State, E extends Event, C> {

    /**
     * 该节点对应的状态标识。
     */
    private final S stateId;

    /**
     * 事件 -> 转换列表 的映射。
     */
    private final Map<E, List<Transition<S, E, C>>> eventTransitions = new HashMap<>();

    /**
     * 构造状态辅助节点。
     *
     * @param stateId 该节点对应的状态标识
     */
    public StateHelper(S stateId) {
        this.stateId = stateId;
    }

    /**
     * 获取该节点对应的状态标识。
     *
     * @return 状态标识
     */
    public S getStateId() {
        return stateId;
    }

    /**
     * 为该状态添加一条转换规则。
     *
     * @param event      触发事件
     * @param transition 转换规则
     */
    public void addTransition(E event, Transition<S, E, C> transition) {
        eventTransitions.computeIfAbsent(event, e -> new ArrayList<>()).add(transition);
    }

    /**
     * 查找该状态下绑定到指定事件的所有转换（不可变视图）。
     *
     * @param event 触发事件
     * @return 转换列表，若无匹配则返回空列表
     */
    public List<Transition<S, E, C>> getEventTransitions(E event) {
        List<Transition<S, E, C>> transitions = eventTransitions.get(event);
        if (transitions == null || transitions.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(transitions);
    }
}
