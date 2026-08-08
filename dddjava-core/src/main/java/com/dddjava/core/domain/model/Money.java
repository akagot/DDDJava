package com.dddjava.core.domain.model;

import com.dddjava.core.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * 金额值对象（Money）。
 *
 * <p>Money 是 DDDJava 框架提供的金额值对象示例，继承自 {@link ValueObject}，由
 * {@code amount}（金额数值）与 {@code currency}（货币代码）两部分组成。
 * 它内置了金额的加、减、乘运算与合法性校验，是「值对象」模式在金融/电商领域的典型落地。</p>
 *
 * <p><b>为什么金额不能用 double？</b></p>
 *
 * <p>这是金融系统中最经典、也最容易踩坑的问题。{@code double} 和 {@code float} 基于
 * IEEE 754 浮点数标准，使用二进制小数无法精确表示大多数十进制小数，从而产生精度误差。
 * 这种误差在累加、比较时会不断放大，直接导致资金计算错误。</p>
 *
 * <p><b>精度误差示例：</b></p>
 * <pre>{@code
 * // 1. 经典反例：0.1 + 0.2 在 double 下并不等于 0.3
 * System.out.println(0.1 + 0.2);          // 输出 0.30000000000000004
 * System.out.println(0.1 + 0.2 == 0.3);   // 输出 false
 *
 * // 2. 累加误差放大：1 分钱累加 100 次的结果
 * double total = 0.0;
 * for (int i = 0; i < 100; i++) {
 *     total += 0.01;
 * }
 * System.out.println(total);              // 输出 1.0000000000000007，而非 1.0
 *
 * // 3. 金额比较失效：直接用 == 比较浮点金额极不可靠
 * double price = 19.99;
 * System.out.println(price * 100 == 1999.0); // 可能输出 false
 * }</pre>
 *
 * <p><b>正确的做法：</b></p>
 * <ul>
 *   <li><b>使用 {@link BigDecimal}：</b>基于十进制运算，可精确表示任意精度的小数，
 *       是 Java 中处理金额的事实标准。本类即采用 {@code BigDecimal} 承载 {@code amount}。</li>
 *   <li><b>使用 {@code long}（最小货币单位）：</b>如以「分」为单位存储金额，
 *       用 {@code long} 承载整数分值，避免浮点问题。适合对性能敏感、精度固定的场景。</li>
 *   <li><b>数据库使用 DECIMAL：</b>对应 MySQL 的 {@code DECIMAL(18,2)}，避免浮点列。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * Money price = Money.of("99.50", "CNY");
 * Money discount = Money.of("10.00", "CNY");
 * Money total = price.subtract(discount);          // 89.50 CNY
 * Money tax = total.multiply(new BigDecimal("0.13")); // 按税率计算税额
 * Money payable = total.add(tax);                  // 含税应付金额
 *
 * // 跨币种运算会被拒绝
 * Money usd = Money.of("5.00", "USD");
 * price.add(usd);   // 抛出 ValidationException：货币类型不一致
 * }</pre>
 *
 * <p><b>实现说明：</b></p>
 * <ul>
 *   <li>金额运算均返回<b>新的</b> {@code Money} 实例，不修改自身状态，符合值对象不可变性原则。</li>
 *   <li>跨币种运算会抛出 {@link ValidationException}，强制调用方显式处理币种转换。</li>
 *   <li>覆盖 {@link #equals(Object)} 与 {@link #hashCode()}，基于 {@code amount} 与 {@code currency} 比较。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ValueObject
 * @see BigDecimal
 */
public final class Money extends ValueObject {

    private static final long serialVersionUID = 1L;

    /**
     * 金额数值。
     *
     * <p>使用 {@link BigDecimal} 承载，确保十进制精度，避免浮点误差。
     * 不应为 {@code null}，且应非负（金额场景通常不允许负数，除非是表示抵扣/退款等特殊语义）。</p>
     */
    private final BigDecimal amount;

    /**
     * 货币代码。
     *
     * <p>遵循 ISO 4217 标准，如 {@code "CNY"}（人民币）、{@code "USD"}（美元）、
     * {@code "EUR"}（欧元）。货币代码决定了金额的币种语义，不同货币之间不能直接运算。</p>
     */
    private final String currency;

    /**
     * 构造金额值对象。
     *
     * <p>私有构造，统一通过工厂方法 {@link #of(String, String)} / {@link #of(BigDecimal, String)}
     * 创建，便于集中校验。</p>
     *
     * @param amount   金额数值，不能为 {@code null}
     * @param currency 货币代码，不能为 {@code null} 或空
     */
    private Money(BigDecimal amount, String currency) {
        if (amount == null) {
            throw new ValidationException("金额不能为空");
        }
        if (currency == null || currency.trim().isEmpty()) {
            throw new ValidationException("货币代码不能为空");
        }
        if (amount.signum() < 0) {
            throw new ValidationException("金额不能为负数: " + amount);
        }
        this.amount = amount;
        this.currency = currency;
    }

    /**
     * 工厂方法：基于字符串金额创建 Money。
     *
     * @param amount   金额字符串，如 {@code "99.50"}，不能为 {@code null}
     * @param currency 货币代码，如 {@code "CNY"}
     * @return 金额值对象
     */
    public static Money of(String amount, String currency) {
        return new Money(new BigDecimal(amount), currency);
    }

    /**
     * 工厂方法：基于 BigDecimal 金额创建 Money。
     *
     * @param amount   金额数值，不能为 {@code null}
     * @param currency 货币代码，如 {@code "CNY"}
     * @return 金额值对象
     */
    public static Money of(BigDecimal amount, String currency) {
        return new Money(amount, currency);
    }

    /**
     * 创建零金额。
     *
     * @param currency 货币代码
     * @return 金额为 0 的 Money 实例
     */
    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    /**
     * 获取金额数值。
     *
     * @return 金额数值
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 获取货币代码。
     *
     * @return 货币代码
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * 金额加法运算。
     *
     * <p>返回一个新的 {@code Money} 实例，其金额为当前金额与参数金额之和。
     * 两个 Money 的<b>货币必须一致</b>，否则抛出 {@link ValidationException}。</p>
     *
     * @param other 加数，不能为 {@code null}，币种需与当前一致
     * @return 相加后的新 Money 实例
     * @throws ValidationException 如果货币类型不一致
     */
    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    /**
     * 金额减法运算。
     *
     * <p>返回一个新的 {@code Money} 实例，其金额为当前金额减去参数金额。
     * 结果不允许为负数，否则抛出 {@link ValidationException}（避免透支等非法状态）。</p>
     *
     * @param other 减数，不能为 {@code null}，币种需与当前一致
     * @return 相减后的新 Money 实例
     * @throws ValidationException 如果货币类型不一致或结果为负数
     */
    public Money subtract(Money other) {
        requireSameCurrency(other);
        BigDecimal result = this.amount.subtract(other.amount);
        if (result.signum() < 0) {
            throw new ValidationException("金额不足，减法结果不能为负数: " + result);
        }
        return new Money(result, this.currency);
    }

    /**
     * 金额乘法运算（按倍数）。
     *
     * <p>用于「单价 × 数量」等场景。结果按指定小数位数四舍五入。</p>
     *
     * @param factor 乘数因子，不能为 {@code null}
     * @param scale  结果保留的小数位数
     * @return 相乘并四舍五入后的新 Money 实例
     */
    public Money multiply(BigDecimal factor, int scale) {
        BigDecimal result = this.amount.multiply(factor).setScale(scale, RoundingMode.HALF_UP);
        return new Money(result, this.currency);
    }

    /**
     * 金额乘法运算（按倍数，保留 2 位小数）。
     *
     * @param factor 乘数因子
     * @return 相乘并保留 2 位小数后的新 Money 实例
     */
    public Money multiply(BigDecimal factor) {
        return multiply(factor, 2);
    }

    /**
     * 判断当前金额是否大于参数金额。
     *
     * @param other 比较对象，币种需一致
     * @return {@code true} 如果当前金额大于参数金额
     * @throws ValidationException 如果货币类型不一致
     */
    public boolean greaterThan(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }

    /**
     * 校验币种一致性。
     *
     * @param other 另一个金额
     * @throws ValidationException 如果货币代码不一致
     */
    private void requireSameCurrency(Money other) {
        if (other == null || !Objects.equals(this.currency, other.currency)) {
            throw new ValidationException("货币类型不一致，无法运算: " + this.currency + " vs " + (other == null ? "null" : other.currency));
        }
    }

    /**
     * 基于 amount 与 currency 判断相等性。
     *
     * @param o 比较对象
     * @return {@code true} 如果 amount 与 currency 均相等
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Money money = (Money) o;
        return amount.compareTo(money.amount) == 0 && Objects.equals(currency, money.currency);
    }

    /**
     * 基于 amount 与 currency 计算哈希码。
     *
     * @return 哈希码
     */
    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    /**
     * 返回金额的字符串表示。
     *
     * @return 形如 {@code "99.50 CNY"} 的字符串
     */
    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency;
    }
}
