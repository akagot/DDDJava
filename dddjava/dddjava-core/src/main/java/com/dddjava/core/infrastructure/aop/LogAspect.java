package com.dddjava.core.infrastructure.aop;

import com.dddjava.core.annotation.Log;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * 日志记录切面。
 *
 * <p>通过 AOP 拦截带有 {@link Log} 注解的方法，自动记录方法调用的
 * 入口、出口、参数、返回值以及执行时间。使用 SLF4J MDC 实现链路追踪。</p>
 *
 * <p><b>记录内容：</b></p>
 * <ul>
 *   <li><b>方法入口：</b>记录方法名、操作描述、参数。</li>
 *   <li><b>方法出口：</b>记录方法名、返回值、执行时间。</li>
 *   <li><b>异常记录：</b>方法抛出异常时记录异常信息。</li>
 *   <li><b>链路追踪：</b>自动生成 traceId 并设置到 MDC 中，便于跨服务追踪。</li>
 * </ul>
 *
 * <p><b>日志格式示例：</b></p>
 * <pre>
 * INFO  [traceId=abc123] ===> 开始执行: 用户登录, 参数: {"username":"admin","password":"***"}
 * INFO  [traceId=abc123] <=== 执行完成: 用户登录, 耗时: 125ms, 结果: {"code":0,"message":"成功"}
 * </pre>
 *
 * <p><b>使用方式：</b></p>
 * <p>在需要记录日志的方法上添加 {@link Log} 注解即可，无需额外配置。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see Log
 * @see MDC
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    /** MDC 中 TraceId 的 Key */
    private static final String TRACE_ID_KEY = "traceId";

    /** Jackson 序列化工具，用于将参数和返回值转换为 JSON 字符串 */
    private final ObjectMapper objectMapper;

    /**
     * 构造日志记录切面。
     *
     * @param objectMapper Jackson 对象映射器，不能为 {@code null}
     */
    @Autowired
    public LogAspect(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 切点定义：匹配所有带有 {@link Log} 注解的方法。
     */
    @Pointcut("@annotation(com.dddjava.core.annotation.Log)")
    public void logPointcut() {
        // 切点定义，无需方法体
    }

    /**
     * 环绕通知：在方法执行前后记录日志。
     *
     * <p>环绕通知的执行流程：</p>
     * <ol>
     *   <li>设置 traceId 到 MDC。</li>
     *   <li>记录方法入口日志（方法名、参数）。</li>
     *   <li>执行目标方法。</li>
     *   <li>记录方法出口日志（返回值、执行时间）。</li>
     *   <li>清理 MDC 中的 traceId。</li>
     * </ol>
     *
     * @param joinPoint 连接点，提供目标方法的信息
     * @return 目标方法的返回值
     * @throws Throwable 如果目标方法抛出异常
     */
    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Log logAnnotation = method.getAnnotation(Log.class);

        // 获取注解属性
        String description = logAnnotation.value();
        boolean enableArgs = logAnnotation.enableArgs();
        boolean enableResult = logAnnotation.enableResult();

        // 设置 TraceId 到 MDC，用于链路追踪
        String traceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        MDC.put(TRACE_ID_KEY, traceId);

        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getTarget().getClass().getSimpleName() + "." + method.getName();

        try {
            // ==================== 方法入口日志 ====================
            if (enableArgs) {
                String args = serializeArgs(joinPoint.getArgs());
                log.info("===> 开始执行: {} [{}], 参数: {}", description, methodName, args);
            } else {
                log.info("===> 开始执行: {} [{}]", description, methodName);
            }

            // ==================== 执行目标方法 ====================
            Object result = joinPoint.proceed();

            // ==================== 方法出口日志 ====================
            long elapsedTime = System.currentTimeMillis() - startTime;
            if (enableResult) {
                String resultStr = serializeResult(result);
                log.info("<=== 执行完成: {} [{}], 耗时: {}ms, 结果: {}",
                        description, methodName, elapsedTime, resultStr);
            } else {
                log.info("<=== 执行完成: {} [{}], 耗时: {}ms",
                        description, methodName, elapsedTime);
            }

            return result;
        } catch (Throwable e) {
            // ==================== 异常日志 ====================
            long elapsedTime = System.currentTimeMillis() - startTime;
            log.error("<=== 执行异常: {} [{}], 耗时: {}ms, 异常: {}",
                    description, methodName, elapsedTime, e.getMessage(), e);
            throw e;
        } finally {
            // 清理 MDC，防止内存泄漏和线程池复用时的数据串扰
            MDC.remove(TRACE_ID_KEY);
        }
    }

    /**
     * 序列化方法参数为 JSON 字符串。
     *
     * <p>将方法参数数组序列化为 JSON 格式，便于日志查看。
     * 如果序列化失败，返回原始数组的 toString。</p>
     *
     * @param args 方法参数数组
     * @return 序列化后的 JSON 字符串
     */
    private String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        try {
            // 如果只有一个参数，直接序列化该参数
            if (args.length == 1) {
                return objectMapper.writeValueAsString(args[0]);
            }
            // 多个参数序列化为数组
            return objectMapper.writeValueAsString(args);
        } catch (Exception e) {
            log.warn("参数序列化失败: {}", e.getMessage());
            return java.util.Arrays.toString(args);
        }
    }

    /**
     * 序列化方法返回值为 JSON 字符串。
     *
     * <p>将返回值序列化为 JSON 格式。如果返回值为 null，返回 "null"。
     * 如果返回值过大（超过 2000 字符），进行截断处理。</p>
     *
     * @param result 方法返回值
     * @return 序列化后的 JSON 字符串
     */
    private String serializeResult(Object result) {
        if (result == null) {
            return "null";
        }
        try {
            String json = objectMapper.writeValueAsString(result);
            // 如果返回值过长，进行截断处理，防止日志过大
            if (json.length() > 2000) {
                return json.substring(0, 2000) + "... (截断)";
            }
            return json;
        } catch (Exception e) {
            log.warn("返回值序列化失败: {}", e.getMessage());
            return result.toString();
        }
    }
}