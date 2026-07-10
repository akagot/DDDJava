package com.dddjava.core.infrastructure.aop;

import com.dddjava.core.annotation.RateLimiter;
import com.dddjava.core.exception.BusinessException;
import com.dddjava.core.exception.ErrorCode;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 限流切面。
 *
 * <p>通过 AOP 拦截带有 {@link RateLimiter} 注解的方法，使用令牌桶算法
 * 进行请求速率限制。当请求超过限制速率时，抛出业务异常拒绝请求。</p>
 *
 * <p><b>限流算法：</b></p>
 * <p>采用令牌桶（Token Bucket）算法：</p>
 * <ul>
 *   <li>令牌以固定速率（permitsPerSecond）生成，放入桶中。</li>
 *   <li>桶的容量有限，满后不再生成新令牌。</li>
 *   <li>每个请求需要从桶中获取一个令牌才能执行。</li>
 *   <li>无令牌可用时，根据 timeout 决定等待或立即拒绝。</li>
 * </ul>
 *
 * <p><b>实现说明：</b></p>
 * <p>本实现使用自实现的令牌桶算法，不依赖 Guava RateLimiter。
 * 这是因为 Guava 是可选依赖，当类路径中无 Guava 时也能正常工作。
 * 如果类路径中存在 Guava，可以使用 Guava 的 RateLimiter 获得更好的性能。</p>
 *
 * <p><b>使用方式：</b></p>
 * <p>在需要限流的方法上添加 {@link RateLimiter} 注解即可：</p>
 * <pre>{@code
 * @RateLimiter(permitsPerSecond = 10, timeout = 500)
 * public R<UserDTO> getUser(Long id) {
 *     // 业务逻辑
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see RateLimiter
 */
@Aspect
@Component
public class RateLimiterAspect {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterAspect.class);

    /**
     * 令牌桶实例映射表。
     *
     * <p>Key: 方法签名（全限定类名 + 方法名）
     * Value: 对应的令牌桶实例
     * 每个被限流注解标记的方法拥有独立的令牌桶。</p>
     */
    private final ConcurrentHashMap<String, TokenBucket> bucketMap = new ConcurrentHashMap<>();

    /**
     * 切点定义：匹配所有带有 {@link RateLimiter} 注解的方法。
     */
    @Pointcut("@annotation(com.dddjava.core.annotation.RateLimiter)")
    public void rateLimiterPointcut() {
        // 切点定义，无需方法体
    }

    /**
     * 环绕通知：在方法执行前进行限流检查。
     *
     * <p>执行流程：</p>
     * <ol>
     *   <li>获取方法上的 {@link RateLimiter} 注解，读取限流参数。</li>
     *   <li>获取或创建对应方法的令牌桶实例。</li>
     *   <li>尝试从令牌桶获取令牌，如果获取失败则拒绝请求。</li>
     *   <li>获取令牌成功则执行目标方法。</li>
     * </ol>
     *
     * @param joinPoint 连接点，提供目标方法的信息
     * @return 目标方法的返回值
     * @throws Throwable 如果目标方法抛出异常或限流拒绝
     */
    @Around("rateLimiterPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimiter rateLimiter = method.getAnnotation(RateLimiter.class);

        // 获取注解属性
        double permitsPerSecond = rateLimiter.permitsPerSecond();
        long timeout = rateLimiter.timeout();

        // 构建方法唯一键
        String methodKey = joinPoint.getTarget().getClass().getName() + "." + method.getName();

        // 获取或创建令牌桶
        TokenBucket bucket = bucketMap.computeIfAbsent(methodKey, k -> new TokenBucket(permitsPerSecond));

        // 尝试获取令牌
        boolean acquired = bucket.tryAcquire(timeout, TimeUnit.MILLISECONDS);

        if (!acquired) {
            log.warn("限流拒绝: method={}, rate={}/s", methodKey, permitsPerSecond);
            throw new BusinessException(ErrorCode.SERVICE_UNAVAILABLE,
                    String.format("请求过于频繁，请稍后再试（限流：%.0f次/秒）", permitsPerSecond));
        }

        // 获取令牌成功，执行目标方法
        return joinPoint.proceed();
    }

    /**
     * 令牌桶实现。
     *
     * <p>基于简单的令牌桶算法实现：</p>
     * <ul>
     *   <li>令牌以固定速率生成。</li>
     *   <li>桶的最大容量等于速率（permitsPerSecond），防止突发流量。</li>
     *   <li>使用 {@code synchronized} 保证线程安全。</li>
     * </ul>
     */
    private static class TokenBucket {

        /** 令牌生成速率（每秒） */
        private final double rate;

        /** 当前可用令牌数 */
        private double tokens;

        /** 上次补充令牌的时间（纳秒） */
        private long lastRefillTime;

        /**
         * 构造令牌桶。
         *
         * @param permitsPerSecond 每秒生成的令牌数
         */
        TokenBucket(double permitsPerSecond) {
            this.rate = permitsPerSecond;
            // 初始令牌数设为速率，允许启动时有一定的突发能力
            this.tokens = permitsPerSecond;
            this.lastRefillTime = System.nanoTime();
        }

        /**
         * 尝试获取令牌。
         *
         * <p>先根据时间差补充令牌，再检查是否有可用令牌。
         * 如果 timeout 为 0，立即返回结果；否则等待指定时间。</p>
         *
         * @param timeout  超时时间
         * @param timeUnit 时间单位
         * @return {@code true} 如果获取到令牌，{@code false} 如果被限流
         */
        synchronized boolean tryAcquire(long timeout, TimeUnit timeUnit) {
            // 补充令牌
            refillTokens();

            if (tokens >= 1.0) {
                // 有可用令牌，消耗一个
                tokens -= 1.0;
                return true;
            }

            if (timeout <= 0) {
                // 无可用令牌且不等待，立即返回失败
                return false;
            }

            // 计算需要等待的时间
            double tokensNeeded = 1.0 - tokens;
            long waitNanos = (long) (tokensNeeded / rate * 1_000_000_000L);
            long timeoutNanos = timeUnit.toNanos(timeout);

            if (waitNanos > timeoutNanos) {
                // 等待超时也获取不到令牌
                return false;
            }

            try {
                // 等待直到令牌生成
                long waitMillis = TimeUnit.NANOSECONDS.toMillis(waitNanos);
                Thread.sleep(Math.max(1, waitMillis));
                // 等待后再次补充令牌
                refillTokens();
                if (tokens >= 1.0) {
                    tokens -= 1.0;
                    return true;
                }
                return false;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        /**
         * 补充令牌。
         *
         * <p>根据自上次补充以来的时间差，计算应生成的令牌数并添加到桶中。
         * 桶的容量限制为 rate（每秒速率），防止突发流量过大。</p>
         */
        private void refillTokens() {
            long now = System.nanoTime();
            long elapsedNanos = now - lastRefillTime;
            if (elapsedNanos > 0) {
                // 计算应生成的新令牌数
                double newTokens = elapsedNanos / 1_000_000_000.0 * rate;
                // 令牌数不超过桶的容量（rate）
                tokens = Math.min(rate, tokens + newTokens);
                lastRefillTime = now;
            }
        }
    }
}