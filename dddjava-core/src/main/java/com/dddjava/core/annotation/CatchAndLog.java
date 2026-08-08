package com.dddjava.core.annotation;

import java.lang.annotation.*;

/**
 * 异常捕获与日志记录注解（CatchAndLog）。
 *
 * <p>标注在方法上，由 {@link com.dddjava.core.infrastructure.aop.CatchAndLogAspect} 切面
 * 自动捕获方法执行过程中抛出的异常并记录日志，同时统一记录方法入参、返回值与执行耗时。
 * 适用于需要统一异常处理与日志审计的业务方法，减少重复的 try-catch 与日志代码。</p>
 *
 * <p><b>COLA CatchAndLog 模式：</b></p>
 *
 * <p>本注解借鉴阿里巴巴 COLA（Clean Object-oriented & Layered Architecture）框架的
 * CatchAndLog 模式。其核心思想是：将「异常捕获 + 日志记录」这类横切关注点通过 AOP 声明式
 * 处理，让业务方法聚焦于核心逻辑，而不被异常处理样板代码淹没。</p>
 *
 * <p><b>典型场景：</b></p>
 * <ul>
 *   <li>领域事件处理器：事件处理失败不应中断主流程，需捕获并记录。</li>
 *   <li>异步任务、定时任务：异常需被捕获记录，避免任务静默失败。</li>
 *   <li>外部集成调用：统一记录调用入参、结果与异常，便于排查。</li>
 * </ul>
 *
 * <p><b>与 {@link Log} 注解的区别：</b></p>
 * <ul>
 *   <li>{@link Log}：侧重「操作审计日志」，记录入参/返回值/耗时，异常会原样抛出。</li>
 *   <li>{@code @CatchAndLog}：侧重「异常捕获 + 日志」，可配置捕获后是否重新抛出，
 *       适用于需要吞掉异常或统一兜底的场景。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 捕获异常并记录后重新抛出（默认行为）
 * {@literal @}CatchAndLog("发送欢迎邮件")
 * public void sendWelcomeEmail(Long userId) {
 *     mailClient.send(user.getEmail(), template);
 * }
 *
 * // 捕获异常后不抛出（吞掉异常，仅记录日志），适用于非关键副作用
 * {@literal @}CatchAndLog(value = "刷新用户标签", rethrow = false)
 * public void refreshUserTags(Long userId) {
 *     tagService.refresh(userId);
 * }
 * }</pre>
 *
 * <p><b>注意：</b>需配合 {@link com.dddjava.core.infrastructure.aop.CatchAndLogAspect} 使用，
 * 单独标注注解不会生效。{@code rethrow = false} 会吞掉异常，仅用于对主流程无影响的副作用操作，
 * 切勿滥用以免掩盖真实故障。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see com.dddjava.core.infrastructure.aop.CatchAndLogAspect
 * @see Log
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CatchAndLog {

    /**
     * 操作描述。
     *
     * <p>用于日志标识当前操作的业务含义，便于检索与排查。</p>
     *
     * @return 操作描述，默认为空字符串
     */
    String value() default "";

    /**
     * 捕获异常后是否重新抛出。
     *
     * <p>{@code true}（默认）：记录日志后将异常重新抛出，由上层统一处理。
     * {@code false}：记录日志后吞掉异常，方法正常返回（返回值为默认值）。
     * 仅在异常对主流程无影响时（如刷新缓存、发送通知等副作用操作）才设为 {@code false}。</p>
     *
     * @return {@code true} 重新抛出异常，默认 {@code true}
     */
    boolean rethrow() default true;

    /**
     * 是否记录方法入参。
     *
     * <p>包含敏感信息（密码、Token）的方法建议设为 {@code false}。</p>
     *
     * @return {@code true} 记录入参，默认 {@code true}
     */
    boolean enableArgs() default true;
}
