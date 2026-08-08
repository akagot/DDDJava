package com.dddjava.statemachine;

/**
 * 状态机事件标记接口（Event Marker Interface）。
 *
 * <p>实现该接口的类（通常是枚举）即代表状态机可响应的事件集合。
 * 状态机以泛型 {@code <E extends Event>} 约束事件类型，保证类型安全。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * public enum OrderEvent implements Event {
 *     PAY, SHIP, DELIVER
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see State
 * @see StateMachine
 */
public interface Event {
}
