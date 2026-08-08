package com.dddjava.example.order.domain.model;

import com.dddjava.statemachine.State;

/**
 * 订单状态枚举（OrderStatus）。
 *
 * <p>定义订单生命周期中的所有状态，实现 {@link State} 接口，
 * 使其可作为 {@link com.dddjava.statemachine.StateMachine 状态机}的状态类型。
 * 状态变更必须通过状态机驱动，确保流转路径合法。</p>
 *
 * <p><b>状态流转规则：</b></p>
 * <ul>
 *   <li><b>PENDING（待支付）：</b>订单创建后的初始状态，等待用户支付。</li>
 *   <li><b>PAID（已支付）：</b>用户完成支付，等待商家发货。</li>
 *   <li><b>SHIPPED（已发货）：</b>商家已发货，等待买家签收。</li>
 *   <li><b>DELIVERED（已送达）：</b>买家已签收，订单完成。</li>
 *   <li><b>CANCELLED（已取消）：</b>订单被取消，终止流转。</li>
 * </ul>
 *
 * <p><b>状态流转图：</b></p>
 * <pre>
 * PENDING ──PAY──▶ PAID ──SHIP──▶ SHIPPED ──DELIVER──▶ DELIVERED
 *    │                  │
 *    └──CANCEL──▶ CANCELLED ◀──CANCEL──┘
 * </pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see State
 * @see com.dddjava.statemachine.StateMachine
 */
public enum OrderStatus implements State {

    /**
     * 待支付 - 订单创建后的初始状态。
     */
    PENDING,

    /**
     * 已支付 - 用户完成支付，等待发货。
     */
    PAID,

    /**
     * 已发货 - 商家已发货，等待签收。
     */
    SHIPPED,

    /**
     * 已送达 - 买家已签收，订单完成。
     */
    DELIVERED,

    /**
     * 已取消 - 订单被取消，终止流转。
     */
    CANCELLED
}
