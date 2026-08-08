package com.dddjava.core.infrastructure.aop;

import com.dddjava.core.annotation.CatchAndLog;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 异常捕获与日志记录切面（CatchAndLogAspect）。
 *
 * <p>CatchAndLogAspect 通过 AOP 环绕通知拦截标注了 {@link CatchAndLog} 的方法，
 * 自动完成「入参记录 → 执行 → 返回值/耗时记录 → 异常捕获与日志」的统一处理，
 * 让业务方法摆脱重复的 try-catch 与日志样板代码。</p>
 *
 * <p><b>COLA CatchAndLog 模式：</b></p>
 *
 * <p>本切面落地阿里巴巴 COLA 架构中的 CatchAndLog 模式。该模式主张：异常处理与日志记录
 * 属于横切关注点，应通过 AOP 声明式织入，而非侵入每个业务方法。其收益包括：</p>
 * <ul>
 *   <li><b>关注点分离：</b>业务方法只写核心逻辑，异常/日志由切面统一处理。</li>
 *   <li><b>一致性：</b>所有标注方法的日志格式、异常处理策略保持统一。</li>
 *   <li><b>可维护：</b>调整日志格式或异常策略只需修改切面，无需逐方法改动。</li>
 * </ul>
 *
 * <p><b>执行流程（环绕通知）：</b></p>
 * <ol>
 *   <li>解析方法上的 {@link CatchAndLog} 注解属性。</li>
 *   <li>记录方法入口日志（描述 + 方法名 + 入参）。</li>
 *   <li>执行目标方法，计时。</li>
 *   <li>正常返回：记录出口日志（耗时 + 返回值摘要），返回结果。</li>
 *   <li>抛出异常：以 ERROR 级别记录异常堆栈；若 {@code rethrow=true} 则重新抛出，
 *       否则吞掉异常并返回 {@code null}。</li>
 * </ol>
 *
 * <p><b>日志级别约定：</b></p>
 * <ul>
 *   <li>方法入口/出口：INFO</li>
 *   <li>异常捕获：ERROR（含完整堆栈）</li>
 * </ul>
 *
 * <p><b>使用方式：</b></p>
 * <p>在需要统一异常与日志处理的方法上标注 {@link CatchAndLog} 即可，无需额外配置。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see CatchAndLog
 * @see LogAspect
 */
@Aspect
@Component
public class CatchAndLogAspect {

    private static final Logger log = LoggerFactory.getLogger(CatchAndLogAspect.class);

    /** 返回值序列化的最大长度，超过则截断 */
    private static final int MAX_RESULT_LENGTH = 2000;

    /** Jackson 序列化工具 */
    private final ObjectMapper objectMapper;

    /**
     * 构造异常捕获与日志记录切面。
     *
     * @param objectMapper Jackson 对象映射器，不能为 {@code null}
     */
    @Autowired
    public CatchAndLogAspect(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 切点定义：匹配所有带有 {@link CatchAndLog} 注解的方法。
     */
    @org.aspectj.lang.annotation.Pointcut("@annotation(com.dddjava.core.annotation.CatchAndLog)")
    public void catchAndLogPointcut() {
        // 切点定义，无需方法体
    }

    /**
     * 环绕通知：统一处理入参记录、执行、返回值/耗时记录与异常捕获。
     *
     * @param joinPoint 连接点
     * @return 目标方法的返回值；若 {@code rethrow=false} 且发生异常，返回 {@code null}
     * @throws Throwable 当 {@code rethrow=true} 时，将原始异常重新抛出
     */
    @Around("catchAndLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        CatchAndLog annotation = method.getAnnotation(CatchAndLog.class);

        String description = annotation.value();
        boolean rethrow = annotation.rethrow();
        boolean enableArgs = annotation.enableArgs();
        String methodName = joinPoint.getTarget().getClass().getSimpleName() + "." + method.getName();

        long startTime = System.currentTimeMillis();

        // 方法入口日志
        if (enableArgs) {
            log.info("===> [CatchAndLog] 开始: {} [{}], 参数: {}", description, methodName, serialize(joinPoint.getArgs()));
        } else {
            log.info("===> [CatchAndLog] 开始: {} [{}]", description, methodName);
        }

        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - startTime;
            log.info("<=== [CatchAndLog] 完成: {} [{}], 耗时: {}ms, 结果: {}",
                    description, methodName, elapsed, serialize(result));
            return result;
        } catch (Throwable e) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("<=== [CatchAndLog] 异常: {} [{}], 耗时: {}ms, 异常: {}",
                    description, methodName, elapsed, e.getMessage(), e);
            if (rethrow) {
                throw e;
            }
            // 吞掉异常，返回默认值
            return null;
        }
    }

    /**
     * 序列化对象为 JSON 字符串，失败时回退为 toString。
     *
     * @param obj 待序列化对象
     * @return JSON 字符串
     */
    private String serialize(Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            if (obj instanceof Object[] arr) {
                if (arr.length == 0) {
                    return "[]";
                }
                if (arr.length == 1) {
                    return objectMapper.writeValueAsString(arr[0]);
                }
                return objectMapper.writeValueAsString(arr);
            }
            String json = objectMapper.writeValueAsString(obj);
            if (json.length() > MAX_RESULT_LENGTH) {
                return json.substring(0, MAX_RESULT_LENGTH) + "... (截断)";
            }
            return json;
        } catch (Exception e) {
            log.warn("CatchAndLog 序列化失败: {}", e.getMessage());
            return String.valueOf(obj);
        }
    }
}
