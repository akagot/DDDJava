package com.dddjava.core.annotation;

import java.lang.annotation.*;

/**
 * 日志记录注解。
 *
 * <p>用于标记需要记录操作日志的方法。被此注解标记的方法在调用时，
 * 会自动记录方法入口、出口、参数、返回值以及执行时间。</p>
 *
 * <p><b>注解属性说明：</b></p>
 * <ul>
 *   <li><b>value：</b>操作描述，用于标识该操作的业务含义，如 "用户登录"、"创建订单"。</li>
 *   <li><b>enableArgs：</b>是否记录方法参数，默认 {@code true}。敏感接口可设置为 {@code false}。</li>
 *   <li><b>enableResult：</b>是否记录方法返回值，默认 {@code true}。返回值较大时可设置为 {@code false}。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Log("用户登录")
 * public R<UserDTO> login(LoginCommand command) {
 *     // 业务逻辑
 * }
 *
 * @Log(value = "创建订单", enableArgs = true, enableResult = true)
 * public OrderDTO createOrder(CreateOrderCommand command) {
 *     // 业务逻辑
 * }
 *
 * @Log(value = "更新密码", enableArgs = false) // 不记录密码参数
 * public void updatePassword(UpdatePasswordCommand command) {
 *     // 业务逻辑
 * }
 * }</pre>
 *
 * <p><b>注意：</b>此注解需要配合 {@link com.dddjava.core.infrastructure.aop.LogAspect} 切面类使用，
 * 单独使用注解不会生效。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see com.dddjava.core.infrastructure.aop.LogAspect
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 操作描述。
     *
     * <p>用于标识当前操作的业务含义，如 "用户登录"、"创建订单"、"删除商品"。
     * 此描述将出现在日志输出中，便于问题排查和审计。</p>
     *
     * @return 操作描述，默认为空字符串
     */
    String value() default "";

    /**
     * 是否记录方法参数。
     *
     * <p>设置为 {@code true} 时，方法入参将被序列化为 JSON 并记录到日志。
     * 对于包含敏感信息（如密码、身份证号）的接口，建议设置为 {@code false}。</p>
     *
     * @return {@code true} 记录参数，默认 {@code true}
     */
    boolean enableArgs() default true;

    /**
     * 是否记录方法返回值。
     *
     * <p>设置为 {@code true} 时，方法返回值将被序列化为 JSON 并记录到日志。
     * 对于返回值较大的方法（如返回列表数据），建议设置为 {@code false}。</p>
     *
     * @return {@code true} 记录返回值，默认 {@code true}
     */
    boolean enableResult() default true;
}