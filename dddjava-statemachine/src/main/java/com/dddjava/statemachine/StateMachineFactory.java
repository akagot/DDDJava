package com.dddjava.statemachine;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 状态机工厂（State Machine Factory）。
 *
 * <p>按 {@code machineId} 统一管理多个已构建的 {@link StateMachine} 实例，提供注册与获取能力。
 * 适用于一个应用内存在多套独立状态机模型（如订单状态机、支付状态机、审批状态机）的场景，
 * 通过工厂集中存取，避免重复构建。</p>
 *
 * <p><b>线程安全：</b>内部使用 {@link ConcurrentHashMap}，支持并发注册与获取。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * StateMachineFactory<OrderState, OrderEvent, OrderContext> factory = new StateMachineFactory<>();
 *
 * // 构建并注册
 * StateMachine<OrderState, OrderEvent, OrderContext> orderSm = builder.build("ORDER_SM");
 * factory.register(orderSm);
 *
 * // 按 machineId 获取
 * StateMachine<OrderState, OrderEvent, OrderContext> sm = factory.get("ORDER_SM");
 * sm.fire(OrderState.PENDING, OrderEvent.PAY, ctx);
 * }</pre>
 *
 * @param <S> 状态类型，需实现 {@link State}
 * @param <E> 事件类型，需实现 {@link Event}
 * @param <C> 上下文类型（Context）
 * @author DDDJava Team
 * @since 1.0.0
 * @see StateMachine
 * @see StateMachineBuilder
 */
public class StateMachineFactory<S extends State, E extends Event, C> {

    /**
     * 状态机注册表：machineId -> 状态机实例。
     */
    private final Map<String, StateMachine<S, E, C>> stateMachineMap = new ConcurrentHashMap<>();

    /**
     * 注册一个状态机实例。
     *
     * @param stateMachine 状态机实例，其 {@link StateMachine#getMachineId()} 作为存取键
     */
    public void register(StateMachine<S, E, C> stateMachine) {
        stateMachineMap.put(stateMachine.getMachineId(), stateMachine);
    }

    /**
     * 按 {@code machineId} 获取已注册的状态机实例。
     *
     * @param machineId 状态机标识
     * @return 状态机实例；若未注册则返回 {@code null}
     */
    public StateMachine<S, E, C> get(String machineId) {
        return stateMachineMap.get(machineId);
    }

    /**
     * 判断是否已注册指定 {@code machineId} 的状态机。
     *
     * @param machineId 状态机标识
     * @return {@code true} 表示已注册
     */
    public boolean contains(String machineId) {
        return stateMachineMap.containsKey(machineId);
    }
}
