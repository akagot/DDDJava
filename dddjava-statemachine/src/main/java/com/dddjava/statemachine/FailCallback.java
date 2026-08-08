package com.dddjava.statemachine;

/**
 * 状态机失败回调接口（Fail Callback）。
 *
 * <p>当 {@link StateMachine#fire} 无法处理某事件时被调用，例如：</p>
 * <ul>
 *   <li>当前源状态未注册任何转换；</li>
 *   <li>该状态下未绑定传入的事件；</li>
 *   <li>绑定的所有转换的条件均不满足。</li>
 * </ul>
 * <p>调用方可通过设置失败回调，在不抛异常的情况下执行降级处理（如记录告警、返回原状态等）。</p>
 *
 * <p>这是一个函数式接口，可通过 Lambda 表达式简洁地声明回调逻辑。</p>
 *
 * @param <S> 状态类型，需实现 {@link State}
 * @param <E> 事件类型，需实现 {@link Event}
 * @param <C> 上下文类型（Context）
 * @author DDDJava Team
 * @since 1.0.0
 * @see StateMachine
 */
@FunctionalInterface
public interface FailCallback<S extends State, E extends Event, C> {

    /**
     * 状态机处理事件失败时的回调。
     *
     * @param sourceState 触发时的源状态
     * @param event       触发的事件
     * @param context     状态机执行上下文
     */
    void onFail(S sourceState, E event, C context);
}
