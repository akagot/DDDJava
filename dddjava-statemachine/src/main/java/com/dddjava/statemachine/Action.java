package com.dddjava.statemachine;

/**
 * 状态转换动作接口（Transition Action）。
 *
 * <p>定义当一个 {@link Transition} 被触发时所执行的副作用动作（如发送通知、更新领域对象、
 * 发布领域事件等）。动作在状态转换被确认满足条件后、目标状态生效前执行。</p>
 *
 * <p>这是一个函数式接口，可通过 Lambda 表达式或方法引用简洁地声明动作逻辑。</p>
 *
 * @param <S> 状态类型，需实现 {@link State}
 * @param <E> 事件类型，需实现 {@link Event}
 * @param <C> 上下文类型（Context），用于承载状态机执行所需的业务数据
 * @author DDDJava Team
 * @since 1.0.0
 * @see Condition
 * @see Transition
 * @see StateMachine
 */
@FunctionalInterface
public interface Action<S extends State, E extends Event, C> {

    /**
     * 执行状态转换的副作用动作。
     *
     * @param from    转换前的源状态
     * @param event   触发本次转换的事件
     * @param context 状态机执行上下文
     */
    void execute(S from, E event, C context);
}
