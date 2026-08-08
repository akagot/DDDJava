package com.dddjava.example.order.domain.model;

import com.dddjava.core.domain.model.Identifier;
import com.dddjava.core.utils.SnowflakeIdGenerator;

/**
 * 订单编号（OrderNo）—— 强类型标识符。
 *
 * <p>OrderNo 继承自 {@link Identifier}，将订单编号包装为独立的强类型，
 * 避免与用户 ID、商品 ID 等其他 String 类型混淆。
 * 在方法签名中使用 {@code OrderNo} 而非 {@code String}，可在编译期防止参数误传。</p>
 *
 * <p><b>Strong Typed ID 的收益：</b></p>
 * <ul>
 *   <li><b>编译期防错：</b>将 {@code String} 类型的订单号传给需要 {@code UserId} 的方法会编译报错。</li>
 *   <li><b>自文档化：</b>方法签名 {@code void ship(OrderNo orderNo)} 即文档，无需额外注释。</li>
 *   <li><b>承载行为：</b>提供工厂方法 {@link #of(String)} 和 {@link #generate()}，封装创建逻辑。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 从已有编号创建
 * OrderNo orderNo = OrderNo.of("ORD1234567890");
 *
 * // 自动生成（基于雪花算法）
 * OrderNo newOrderNo = OrderNo.generate();
 *
 * // 获取底层 String 值
 * String value = newOrderNo.getValue();
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see Identifier
 * @see SnowflakeIdGenerator
 */
public final class OrderNo extends Identifier<String> {

    private static final long serialVersionUID = 1L;

    /**
     * 订单编号前缀，用于区分不同业务单据。
     */
    private static final String ORDER_NO_PREFIX = "ORD";

    /**
     * 雪花算法 ID 生成器（静态共享实例，{@code nextId()} 为 synchronized 方法，线程安全）。
     */
    private static final SnowflakeIdGenerator ID_GENERATOR = new SnowflakeIdGenerator();

    /**
     * 构造订单编号。
     *
     * @param value 订单编号的底层 String 值，不能为 {@code null}
     */
    public OrderNo(String value) {
        super(value);
    }

    /**
     * 工厂方法：根据已有的订单编号字符串创建 OrderNo。
     *
     * @param value 订单编号字符串，不能为 {@code null}
     * @return OrderNo 实例
     */
    public static OrderNo of(String value) {
        return new OrderNo(value);
    }

    /**
     * 工厂方法：基于雪花算法自动生成订单编号。
     *
     * <p>生成的编号格式为 {@code "ORD" + 雪花ID}，例如 {@code "ORD1234567890123456789"}。
     * 雪花算法保证分布式环境下的全局唯一性和趋势递增。</p>
     *
     * @return 自动生成的 OrderNo 实例
     * @see SnowflakeIdGenerator#nextId()
     */
    public static OrderNo generate() {
        return new OrderNo(ORDER_NO_PREFIX + ID_GENERATOR.nextId());
    }
}
