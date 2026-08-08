package com.dddjava.statemachine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 状态机模块单元测试（State Machine Unit Test）。
 *
 * <p>以订单状态流转为示例，验证 {@link StateMachineBuilder} 链式构建、
 * {@link StateMachine#fire} 状态流转、内部转换以及失败回调等核心能力。</p>
 *
 * <p><b>覆盖场景：</b></p>
 * <ul>
 *   <li>订单外部转换：PENDING → PAID → SHIPPED → DELIVERED。</li>
 *   <li>内部转换：状态自循环仅触发动作不改变状态。</li>
 *   <li>失败回调：无法处理事件时触发 {@link FailCallback}。</li>
 *   <li>工厂：按 machineId 注册与获取状态机。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
@DisplayName("订单状态机测试")
class StateMachineTest {

    /**
     * 订单状态枚举。
     */
    enum OrderState implements State {
        /** 待支付 */
        PENDING,
        /** 已支付 */
        PAID,
        /** 已发货 */
        SHIPPED,
        /** 已签收 */
        DELIVERED
    }

    /**
     * 订单事件枚举。
     */
    enum OrderEvent implements Event {
        /** 支付 */
        PAY,
        /** 发货 */
        SHIP,
        /** 签收 */
        DELIVER
    }

    /**
     * 测试订单状态流转：PENDING → PAID → SHIPPED → DELIVERED。
     */
    @Test
    @DisplayName("订单状态流转：PENDING → PAID → SHIPPED → DELIVERED")
    void shouldTransitOrderStates() {
        List<String> actions = new ArrayList<>();
        StateMachineBuilder<OrderState, OrderEvent, Object> builder = new StateMachineBuilder<>();

        // PENDING --PAY--> PAID
        builder.externalTransition()
                .from(OrderState.PENDING).to(OrderState.PAID).on(OrderEvent.PAY)
                .when(ctx -> true)
                .perform((from, event, ctx) -> actions.add("PENDING->PAID"));

        // PAID --SHIP--> SHIPPED
        builder.externalTransition()
                .from(OrderState.PAID).to(OrderState.SHIPPED).on(OrderEvent.SHIP)
                .when(ctx -> true)
                .perform((from, event, ctx) -> actions.add("PAID->SHIPPED"));

        // SHIPPED --DELIVER--> DELIVERED
        builder.externalTransition()
                .from(OrderState.SHIPPED).to(OrderState.DELIVERED).on(OrderEvent.DELIVER)
                .when(ctx -> true)
                .perform((from, event, ctx) -> actions.add("SHIPPED->DELIVERED"));

        StateMachine<OrderState, OrderEvent, Object> sm = builder.build("ORDER_SM");

        OrderState state = OrderState.PENDING;
        state = sm.fire(state, OrderEvent.PAY, null);
        assertEquals(OrderState.PAID, state);
        state = sm.fire(state, OrderEvent.SHIP, null);
        assertEquals(OrderState.SHIPPED, state);
        state = sm.fire(state, OrderEvent.DELIVER, null);
        assertEquals(OrderState.DELIVERED, state);

        assertEquals(List.of("PENDING->PAID", "PAID->SHIPPED", "SHIPPED->DELIVERED"), actions);
    }

    /**
     * 测试内部转换：在 PAID 状态下再次收到 PAY 事件时，仅触发动作但不改变状态。
     */
    @Test
    @DisplayName("内部转换：自循环仅触发动作不改变状态")
    void shouldHandleInternalTransition() {
        List<String> actions = new ArrayList<>();
        StateMachineBuilder<OrderState, OrderEvent, Object> builder = new StateMachineBuilder<>();

        builder.externalTransition()
                .from(OrderState.PENDING).to(OrderState.PAID).on(OrderEvent.PAY)
                .when(ctx -> true)
                .perform((from, event, ctx) -> actions.add("PENDING->PAID"));

        // 内部转换：PAID --PAY--> PAID
        builder.internalTransition()
                .within(OrderState.PAID).on(OrderEvent.PAY)
                .when(ctx -> true)
                .perform((from, event, ctx) -> actions.add("PAID->PAID(internal)"));

        StateMachine<OrderState, OrderEvent, Object> sm = builder.build("ORDER_SM");

        OrderState state = sm.fire(OrderState.PENDING, OrderEvent.PAY, null);
        assertEquals(OrderState.PAID, state);

        // 再次支付：状态不变，仅触发内部转换动作
        state = sm.fire(state, OrderEvent.PAY, null);
        assertEquals(OrderState.PAID, state);

        assertEquals(List.of("PENDING->PAID", "PAID->PAID(internal)"), actions);
    }

    /**
     * 测试失败回调：当事件在当前状态下无匹配转换时触发 {@link FailCallback}。
     */
    @Test
    @DisplayName("失败回调：无匹配转换时触发回调并保持原状态")
    void shouldTriggerFailCallback() {
        StateMachineBuilder<OrderState, OrderEvent, Object> builder = new StateMachineBuilder<>();
        builder.externalTransition()
                .from(OrderState.PENDING).to(OrderState.PAID).on(OrderEvent.PAY)
                .when(ctx -> true)
                .perform((from, event, ctx) -> {
                });

        boolean[] failed = {false};
        builder.setFailCallback((sourceState, event, context) -> failed[0] = true);

        StateMachine<OrderState, OrderEvent, Object> sm = builder.build("ORDER_SM");

        // SHIPPED 状态下没有注册任何转换，触发失败回调且状态不变
        OrderState state = sm.fire(OrderState.SHIPPED, OrderEvent.PAY, null);
        assertEquals(OrderState.SHIPPED, state);
        assertTrue(failed[0], "失败回调应被触发");
    }

    /**
     * 测试工厂：按 machineId 注册与获取状态机。
     */
    @Test
    @DisplayName("工厂：按 machineId 注册与获取状态机")
    void shouldRegisterAndGetViaFactory() {
        StateMachineBuilder<OrderState, OrderEvent, Object> builder = new StateMachineBuilder<>();
        builder.externalTransition()
                .from(OrderState.PENDING).to(OrderState.PAID).on(OrderEvent.PAY)
                .when(ctx -> true)
                .perform((from, event, ctx) -> {
                });

        StateMachine<OrderState, OrderEvent, Object> sm = builder.build("ORDER_SM");

        StateMachineFactory<OrderState, OrderEvent, Object> factory = new StateMachineFactory<>();
        factory.register(sm);

        assertTrue(factory.contains("ORDER_SM"));
        StateMachine<OrderState, OrderEvent, Object> fetched = factory.get("ORDER_SM");
        assertEquals("ORDER_SM", fetched.getMachineId());
        assertEquals(OrderState.PAID, fetched.fire(OrderState.PENDING, OrderEvent.PAY, null));
    }
}
