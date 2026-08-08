package com.dddjava.statemachine;

/**
 * 状态机状态标记接口（State Marker Interface）。
 *
 * <p>实现该接口的类（通常是枚举）即代表状态机中的一组状态集合。
 * 状态机以泛型 {@code <S extends State>} 约束状态类型，保证类型安全。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * public enum OrderState implements State {
 *     PENDING, PAID, SHIPPED, DELIVERED
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see Event
 * @see StateMachine
 */
public interface State {
}
