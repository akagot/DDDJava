package com.dddjava.web;

import com.dddjava.autoconfigure.DDDJavaProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * DDDJava Web 层自动配置类。
 * <p>
 * 仅在 Web 应用环境下生效（通过 {@link ConditionalOnWebApplication} 判断），
 * 负责注册 Web 层相关的组件：全局异常处理器、统一响应包装、CORS 配置、
 * 链路追踪过滤器、Jackson 序列化定制等。
 * </p>
 *
 * <h3>自动装配的 Bean</h3>
 * <ul>
 *   <li>{@link GlobalExceptionHandler} — 全局异常处理器（@RestControllerAdvice）</li>
 *   <li>{@link ResponseBodyAdvice} — 统一响应体包装切面</li>
 *   <li>{@link WebMvcConfig} — Spring MVC 配置（CORS、拦截器、消息转换器）</li>
 *   <li>{@link TraceIdFilter} — 链路追踪 ID 过滤器</li>
 *   <li>{@link SpringDocConfig} — OpenAPI / Swagger 文档配置</li>
 * </ul>
 *
 * <h3>启用条件</h3>
 * <ul>
 *   <li>当前应用必须是 Web 应用（Servlet 或 Reactive）</li>
 *   <li>{@code dddjava.enabled=true}（默认开启）</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DDDJavaProperties
 */
@AutoConfiguration
@ConditionalOnWebApplication
@ConditionalOnProperty(prefix = "dddjava", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(DDDJavaProperties.class)
public class WebAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(WebAutoConfiguration.class);

    /**
     * 注册全局异常处理器。
     * <p>
     * 捕获 Controller 层抛出的各类异常，统一转换为 {@code R.fail()} 响应格式。
     * 作为 {@code @RestControllerAdvice} 自动生效，无需额外配置。
     * </p>
     *
     * @param properties DDDJava 配置属性（用于判断是否返回详细错误信息）
     * @return GlobalExceptionHandler 实例
     */
    @Bean
    public GlobalExceptionHandler globalExceptionHandler(DDDJavaProperties properties) {
        log.info("注册 DDDJava 全局异常处理器");
        return new GlobalExceptionHandler(properties);
    }

    /**
     * 注册统一响应体包装切面。
     * <p>
     * 拦截所有 Controller 方法的返回值，非 {@code R} 类型自动包装为
     * {@code R.ok(data)}，并注入 traceId 到响应中。
     * </p>
     *
     * @return ResponseBodyAdvice 实例
     */
    @Bean
    public ResponseBodyAdvice responseBodyAdvice() {
        log.info("注册 DDDJava 统一响应体包装切面");
        return new ResponseBodyAdvice();
    }

    /**
     * 注册 Spring MVC 配置。
     * <p>
     * 配置内容包括：CORS 跨域映射、链路追踪拦截器、Jackson 消息转换器等。
     * </p>
     *
     * @param properties DDDJava 配置属性
     * @return WebMvcConfig 实例
     */
    @Bean
    public WebMvcConfig webMvcConfig(DDDJavaProperties properties) {
        log.info("注册 DDDJava WebMvc 配置（CORS={}, XSS={}）",
                properties.getSecurity().isEnableCors(),
                properties.getSecurity().isEnableXss());
        return new WebMvcConfig(properties);
    }

    /**
     * 注册链路追踪 ID 过滤器。
     * <p>
     * 在请求到达时生成唯一 traceId 并放入 MDC，响应时通过 {@code X-Trace-Id}
     * 响应头返回给客户端，实现端到端的全链路追踪。
     * </p>
     *
     * @param properties DDDJava 配置属性
     * @return TraceIdFilter 实例
     */
    @Bean
    public TraceIdFilter traceIdFilter(DDDJavaProperties properties) {
        log.info("注册 DDDJava 链路追踪过滤器（traceId 启用={}）",
                properties.getLog().isEnableTraceId());
        return new TraceIdFilter(properties);
    }

    /**
     * 注册 OpenAPI / SpringDoc 配置。
     * <p>
     * 使用 {@link DDDJavaProperties.Doc} 中的标题、描述和版本号
     * 自动配置 OpenAPI 3.0 规范文档。
     * </p>
     *
     * @param properties DDDJava 配置属性
     * @return SpringDocConfig 实例
     */
    @Bean
    public SpringDocConfig springDocConfig(DDDJavaProperties properties) {
        log.info("注册 DDDJava OpenAPI 文档配置（标题={}, 版本={}）",
                properties.getDoc().getTitle(),
                properties.getDoc().getVersion());
        return new SpringDocConfig(properties);
    }
}