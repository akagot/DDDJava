package com.dddjava.core.base;

import java.io.Serializable;

/**
 * DDD 值对象（Value Object）标记接口。
 *
 * <p>在领域驱动设计中，值对象（Value Object）是没有唯一标识符的领域对象，
 * 通过其属性值来定义相等性。值对象通常是不可变的，用于描述领域的某个方面。</p>
 *
 * <p><b>核心特征：</b></p>
 * <ul>
 *   <li><b>无标识：</b>值对象没有独立的ID，两个值对象如果所有属性值相同，则认为相等。</li>
 *   <li><b>不可变性：</b>推荐将值对象设计为不可变对象，一旦创建就不能修改其内部状态。</li>
 *   <li><b>可替换性：</b>当需要修改时，整体替换整个值对象，而不是修改其内部属性。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Data
 * @Builder
 * @AllArgsConstructor
 * public class Address extends ValueObject {
 *     private final String province;
 *     private final String city;
 *     private final String district;
 *     private final String detail;
 * }
 * }</pre>
 *
 * <p>实现 {@link Serializable} 是为了支持值对象的序列化传输和持久化。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see com.dddjava.core.domain.model.ValueObject
 */
public interface BaseVO extends Serializable {
}