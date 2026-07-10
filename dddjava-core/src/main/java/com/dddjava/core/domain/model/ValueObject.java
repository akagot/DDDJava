package com.dddjava.core.domain.model;

import com.dddjava.core.base.BaseVO;

import java.io.Serializable;
import java.util.Objects;

/**
 * DDD 值对象（ValueObject）抽象类。
 *
 * <p>值对象是领域驱动设计中描述性特征的载体，它没有独立的身份标识，
 * 通过其属性值来定义相等性。值对象通常作为聚合根或实体的属性存在。</p>
 *
 * <p><b>核心特征：</b></p>
 * <ul>
 *   <li><b>基于值的相等性：</b>两个值对象如果所有属性值相同，则视为相等。equals/hashCode 基于所有字段计算。</li>
 *   <li><b>不可变性：</b>值对象一旦创建，其内部状态不应被修改。如需变更，应整体替换。</li>
 *   <li><b>无副作用：</b>值对象的方法应是无副作用的，即不修改自身状态，而是返回新的值对象。</li>
 *   <li><b>自包含：</b>值对象应包含自身的验证逻辑，确保创建的值对象始终有效。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Data
 * @Builder
 * @AllArgsConstructor
 * @EqualsAndHashCode(callSuper = true)
 * public class Money extends ValueObject {
 *     private final BigDecimal amount;
 *     private final String currency;
 *
 *     public Money add(Money other) {
 *         if (!this.currency.equals(other.currency)) {
 *             throw new ValidationException("货币类型不一致");
 *         }
 *         return new Money(this.amount.add(other.amount), this.currency);
 *     }
 * }
 * }</pre>
 *
 * <p><b>注意：</b>值对象应使用 {@code final} 字段并配合 {@code @AllArgsConstructor} 和 {@code @Builder} 模式，
 * 以确保不可变性。子类需要覆盖 {@code equals} 和 {@code hashCode} 方法，
 * 使用 Lombok 的 {@code @EqualsAndHashCode(callSuper = false)} 是推荐的做法。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseVO
 * @see AggregateRoot
 */
public abstract class ValueObject implements BaseVO {

    private static final long serialVersionUID = 1L;

    /**
     * 基于值的相等性比较。
     *
     * <p>使用反射比较所有字段的值，两个值对象的所有字段值都相等时，
     * 才认为它们相等。注意：此方法效率较低，生产环境建议子类自行覆盖实现。</p>
     *
     * @param o 要比较的对象
     * @return 如果所有字段值都相等则返回 {@code true}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        // 使用反射比较所有声明字段
        ValueObject that = (ValueObject) o;
        for (java.lang.reflect.Field field : this.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object thisValue = field.get(this);
                Object thatValue = field.get(that);
                if (!Objects.equals(thisValue, thatValue)) {
                    return false;
                }
            } catch (IllegalAccessException e) {
                return false;
            }
        }
        return true;
    }

    /**
     * 基于所有字段的哈希码。
     *
     * <p>计算所有字段的哈希码组合，确保值相等的两个值对象具有相同的哈希码。</p>
     *
     * @return 组合哈希码
     */
    @Override
    public int hashCode() {
        int result = 1;
        for (java.lang.reflect.Field field : this.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object value = field.get(this);
                result = 31 * result + (value != null ? value.hashCode() : 0);
            } catch (IllegalAccessException e) {
                // 忽略无法访问的字段
            }
        }
        return result;
    }
}