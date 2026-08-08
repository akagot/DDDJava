package com.dddjava.example.order.domain.model;

import com.dddjava.statemachine.Event;

/**
 * 订单事件枚举（OrderEvent）。
 *
 * <p>定义驱动订单状态流转的事件集合，实现 {@link Event} 接口，
 * 使其可作为 {@link com.dddjava.statemachine.StateMachine 状态机}的事件类型。
 * 每个事件对应一条或多条状态转换规则，由状态机根据当前状态和事件匹配执行转换。</p>
 *
 * <p><b>事件说明：</b></p>
 * <ul>
 *   <li><b>PAY（支付）：</b>用户发起支付，将订单从 PENDING 流转到 PAID。</li>
 *   <li><b>SHIP（发货）：</b>商家发起发货，将订单从 PAID 流转到 SHIPPED。</li>
 *   <li><b>DELIVER（送达）：</b>确认送达签收，将订单从 SHIPPED 流转到 DELIVERED。</li>
 *   <li><b>CANCEL（取消）：</b>取消订单，将订单从 PENDING 或 PAID 流转到 CANCELLED。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see Event
 * @see OrderStatus
 * @see com.dddjava.statemachine.StateMachine
 */
public enum OrderEvent implements Event {

    /**
     * 支付事件 - 驱动 PENDING → PAID 流转。
     */
    PAY,

    /**
     * 发货事件 - 驱动 PAID → SHIPPED 流转。
     */
    SHIP,

    /**
     * 送达事件 - 驱动 SHIPPED → DELIVERED 流转。
     */
    DELIVER,

    /**
     * 取消事件 - 驱动 PENDING/PAID → CANCELLED 流转。
     */
    CANCEL
}
