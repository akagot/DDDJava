package com.dddjava.core.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 限流注解。
 *
 * <p>用于标记需要限流保护的方法。被此注解标记的方法在调用时，
 * 会自动进行请求速率限制，超过限制的请求将被拒绝。</p>
 *
 * <p><b>限流算法：</b></p>
 * <p>基于 Guava {@code RateLimiter} 的令牌桶算法实现。令牌桶以固定速率
 * 生成令牌，请求需要获取令牌才能执行，无令牌可用时请求被拒绝。</p>
 *
 * <p><b>注解属性说明：</b></p>
 * <ul>
 *   <li><b>permitsPerSecond：</b>每秒允许的请求数，默认 10。</li>
 *   <li><b>timeout：</b>等待获取令牌的超时时间（毫秒），默认 0 表示不等待，立即失败。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 每秒最多 10 个请求，超过立即拒绝
 * @RateLimiter
 * public R<UserDTO> getUser(Long id) {
 *     // 业务逻辑
 * }
 *
 * // 每秒最多 100 个请求，等待最多 500ms
 * @RateLimiter(permitsPerSecond = 100, timeout = 500)
 * public R<UserDTO> login(LoginCommand command) {
 *     // 业务逻辑
 * }
 *
 * // 每秒最多 5 个请求，用于限制短信发送接口
 * @RateLimiter(permitsPerSecond = 5)
 * public R<Void> sendSms(SendSmsCommand command) {
 *     // 业务逻辑
 * }
 * }</pre>
 *
 * <p><b>注意：</b>此注解需要配合 {@link com.dddjava.core.infrastructure.aop.RateLimiterAspect} 切面类使用，
 * 单独使用注解不会生效。需要引入 Guava 依赖。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see com.dddjava.core.infrastructure.aop.RateLimiterAspect
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimiter {

    /**
     * 每秒允许的请求数。
     *
     * <p>控制令牌桶的令牌生成速率。值越大，允许的并发请求越多。
     * 建议根据接口的实际处理能力和业务需求设置合理的值。</p>
     *
     * @return 每秒请求数，默认 10
     */
    double permitsPerSecond() default 10.0;

    /**
     * 获取令牌的超时时间（毫秒）。
     *
     * <p>当令牌桶中没有可用令牌时，请求可以等待的最大时间。
     * 设置为 0 表示不等待，立即拒绝请求。设置为正数表示等待
     * 指定毫秒数后仍无令牌可用时拒绝请求。</p>
     *
     * @return 超时时间（毫秒），默认 0（不等待）
     */
    long timeout() default 0;
}