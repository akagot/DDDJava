package com.dddjava.core.domain.model;

import java.util.Objects;

/**
 * 标识符值对象（Identifier）基类 —— Strong Typed ID 模式。
 *
 * <p>Identifier 是 DDDJava 框架中强类型标识符的抽象基类，继承自 {@link ValueObject}。
 * 它将原本使用基本类型（如 {@code Long}、{@code String}）表示的 ID 包装为独立的类型，
 * 从而在编译期阻止不同类型 ID 之间的误用与混淆。</p>
 *
 * <p><b>Strong Typed ID 模式：</b></p>
 *
 * <p>在传统开发中，实体 ID 普遍使用 {@code Long} 或 {@code String} 等基本类型承载。
 * 这会带来一系列隐蔽的问题：所有 ID 都是 {@code Long}，编译器无法区分「用户ID」与
 * 「订单ID」，一个 {@code transfer(Long from, Long to, Long amount)} 方法在传错参数顺序时
 * 仍能编译通过，从而在运行时引发难以排查的数据错乱。Strong Typed ID 模式通过为每种 ID
 * 定义独立类型，把「类型不匹配」错误从运行时提前到编译期。</p>
 *
 * <p><b>基本类型 ID 的痛点：</b></p>
 * <ul>
 *   <li><b>缺乏语义：</b>{@code Long} 无法表达「这是用户ID还是订单ID」。</li>
 *   <li><b>误传无校验：</b>{@code assignOrder(Long userId, Long productId)} 调用方传反参数也能编译。</li>
 *   <li><b>拼接易错：</b>日志、缓存 key 拼接时容易把不同 ID 混用。</li>
 *   <li><b>重构困难：</b>若 ID 类型从 Long 改为 String，需全局替换，风险高。</li>
 * </ul>
 *
 * <p><b>Strong Typed ID 的收益：</b></p>
 * <ul>
 *   <li><b>编译期防错：</b>把 {@code UserId} 传给需要 {@code OrderId} 的方法，编译直接报错。</li>
 *   <li><b>自文档化：</b>方法签名 {@code void ship(OrderId orderId)} 即文档，无需额外注释。</li>
 *   <li><b>类型安全：</b>不同 ID 之间不能直接赋值或比较。</li>
 *   <li><b>承载行为：</b>ID 类型可携带校验逻辑（如格式、长度、前缀）与工厂方法。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 1. 定义强类型 ID（基于 Long）
 * public final class UserId extends Identifier<Long> {
 *     public UserId(Long value) {
 *         super(value);
 *     }
 *     // 可添加校验：value 必须为正数
 * }
 *
 * // 2. 定义强类型 ID（基于 String，如业务单号）
 * public final class OrderNo extends Identifier<String> {
 *     public OrderNo(String value) {
 *         super(value);
 *     }
 * }
 *
 * // 3. 在聚合根中使用
 * public class Order extends AggregateRoot {
 *     private final OrderNo orderNo;   // 强类型，不会与 UserId 混淆
 *     private final UserId userId;
 * }
 *
 * // 4. 方法签名自带语义与类型安全
 * public void ship(OrderNo orderNo) { ... }   // 传 UserId 会编译报错
 * }</pre>
 *
 * <p><b>实现说明：</b></p>
 * <ul>
 *   <li>使用泛型参数 {@code <T>} 承载底层值类型（通常为 {@code Long} 或 {@code String}）。</li>
 *   <li>覆盖 {@link #equals(Object)} 与 {@link #hashCode()}，基于 {@code value} 字段比较，
 *       避免父类反射实现的性能开销。</li>
 *   <li>建议子类声明为 {@code final}，禁止再被继承，保证 ID 类型的封闭性。</li>
 * </ul>
 *
 * @param <T> ID 底层值类型，通常为 {@link Long} 或 {@link String}
 * @author DDDJava Team
 * @since 1.0.0
 * @see ValueObject
 */
public abstract class Identifier<T> extends ValueObject {

    private static final long serialVersionUID = 1L;

    /**
     * ID 的底层值。
     *
     * <p>存储标识符的实际取值，类型由泛型参数 {@code <T>} 决定。
     * 例如 {@code UserId} 的底层值为 {@code Long}，{@code OrderNo} 的底层值为 {@code String}。</p>
     */
    protected final T value;

    /**
     * 构造标识符值对象。
     *
     * <p>子类应在构造方法中校验值的合法性（如非空、格式、范围），确保创建出的
     * 标识符始终有效，符合值对象「自校验」的原则。</p>
     *
     * @param value ID 的底层值，通常不应为 {@code null}
     */
    protected Identifier(T value) {
        if (value == null) {
            throw new IllegalArgumentException("标识符值不能为 null");
        }
        this.value = value;
    }

    /**
     * 获取 ID 的底层值。
     *
     * @return ID 的底层值
     */
    public T getValue() {
        return value;
    }

    /**
     * 基于 {@code value} 字段判断相等性。
     *
     * <p>两个标识符相等当且仅当它们的运行时类型相同，且 {@code value} 相等。
     * 覆盖父类 {@link ValueObject#equals(Object)} 的反射实现，以获得更好的性能。</p>
     *
     * @param o 要比较的对象
     * @return {@code true} 如果类型相同且 value 相等
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Identifier<?> that = (Identifier<?>) o;
        return Objects.equals(value, that.value);
    }

    /**
     * 基于 {@code value} 字段计算哈希码。
     *
     * @return value 的哈希码
     */
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    /**
     * 返回 ID 的字符串表示。
     *
     * <p>便于日志输出、缓存 key 拼接及 JSON 序列化展示。</p>
     *
     * @return value 的字符串形式
     */
    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
