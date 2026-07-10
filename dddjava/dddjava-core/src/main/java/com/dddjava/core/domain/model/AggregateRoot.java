package com.dddjava.core.domain.model;

import com.dddjava.core.base.BaseEntity;
import com.dddjava.core.event.DomainEvent;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * DDD 聚合根（AggregateRoot）抽象类。
 *
 * <p>聚合根是领域驱动设计中的核心概念，它是一组相关领域对象的入口（根实体）。
 * 聚合根负责维护聚合内部的一致性边界，外部对象只能通过聚合根来访问聚合内的其他实体和值对象。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>一致性边界：</b>聚合根确保聚合内所有对象的状态变更符合业务规则。</li>
 *   <li><b>事件管理：</b>管理聚合内产生的领域事件，在持久化后统一发布。</li>
 *   <li><b>身份标识：</b>基于ID实现 equals 和 hashCode，确保实体标识的唯一性。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Data
 * @EqualsAndHashCode(callSuper = true)
 * public class Order extends AggregateRoot {
 *     private String orderNo;
 *     private BigDecimal totalAmount;
 *     private OrderStatus status;
 *     private List<OrderItem> items;
 *
 *     public void confirm() {
 *         this.status = OrderStatus.CONFIRMED;
 *         registerEvent(new OrderConfirmedEvent(this));
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseEntity
 * @see ValueObject
 * @see DomainEvent
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public abstract class AggregateRoot extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 聚合内暂存的领域事件列表。
     *
     * <p>使用 transient 修饰，避免事件列表被持久化到数据库。
     * 事件在聚合根持久化后由应用层统一发布，发布后清空列表。</p>
     */
    private transient List<DomainEvent> events = new ArrayList<>();

    /**
     * 注册领域事件。
     *
     * <p>在聚合根执行业务操作时，将产生的领域事件注册到事件列表中。
     * 事件不会立即发布，而是在聚合根持久化成功后由应用层统一发布。</p>
     *
     * @param event 要注册的领域事件，不能为 {@code null}
     */
    protected void registerEvent(DomainEvent event) {
        if (event == null) {
            return;
        }
        if (this.events == null) {
            this.events = new ArrayList<>();
        }
        this.events.add(event);
    }

    /**
     * 清空已注册的领域事件。
     *
     * <p>在领域事件发布完成后调用，清空事件列表以释放内存。
     * 通常在应用层的事件发布流程中调用。</p>
     */
    public void clearEvents() {
        if (this.events != null) {
            this.events.clear();
        }
    }

    /**
     * 获取所有已注册的领域事件（只读视图）。
     *
     * <p>返回不可变列表，防止外部代码直接修改事件列表。</p>
     *
     * @return 领域事件列表的不可变视图
     */
    public List<DomainEvent> getEvents() {
        if (this.events == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(this.events);
    }
}