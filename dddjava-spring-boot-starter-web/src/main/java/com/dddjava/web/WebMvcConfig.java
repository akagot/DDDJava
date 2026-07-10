package com.dddjava.web;

import com.dddjava.autoconfigure.DDDJavaProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DDDJava Spring MVC 配置类。
 * <p>
 * 实现 {@link WebMvcConfigurer} 接口，对 Spring MVC 进行定制化配置：
 * </p>
 * <ul>
 *   <li><b>CORS 跨域映射</b> — 根据 {@code dddjava.security.enable-cors} 配置全局跨域策略</li>
 *   <li><b>traceId 拦截器</b> — 在请求进入 Controller 前将 traceId 注入 MDC</li>
 *   <li><b>Jackson 消息转换器</b> — 配置日期格式化、时区、空值序列化等</li>
 * </ul>
 *
 * <h3>配置示例</h3>
 * <pre>{@code
 * dddjava:
 *   security:
 *     enable-cors: true   # 开启跨域支持
 *   log:
 *     enable-trace-id: true  # 开启链路追踪
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebMvcConfig.class);

    /**
     * 默认日期时间格式化模式。
     */
    private static final String DEFAULT_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * MDC 中 traceId 的键名。
     */
    private static final String TRACE_ID_KEY = "traceId";

    /**
     * DDDJava 配置属性。
     */
    private final DDDJavaProperties properties;

    /**
     * 构造 WebMvc 配置。
     *
     * @param properties DDDJava 配置属性
     */
    public WebMvcConfig(DDDJavaProperties properties) {
        this.properties = properties;
    }

    // ==================== CORS 跨域配置 ====================

    /**
     * 配置全局 CORS（跨域资源共享）映射规则。
     * <p>
     * 当 {@code dddjava.security.enable-cors=true} 时启用，
     * 允许所有来源、所有方法和所有请求头的跨域请求。
     * 生产环境建议缩小范围，仅允许特定域名。
     * </p>
     *
     * @param registry CORS 注册表
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (properties.getSecurity().isEnableCors()) {
            log.info("启用全局 CORS 跨域配置 — 允许所有来源");
            registry.addMapping("/**")
                    .allowedOriginPatterns("*")               // 允许所有来源
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS") // 允许的 HTTP 方法
                    .allowedHeaders("*")                       // 允许所有请求头
                    .allowCredentials(true)                    // 允许携带凭证（Cookie）
                    .maxAge(3600);                             // 预检请求缓存时间（秒）
        } else {
            log.debug("CORS 跨域配置未启用（dddjava.security.enable-cors=false）");
        }
    }

    // ==================== 拦截器配置 ====================

    /**
     * 注册 traceId 拦截器。
     * <p>
     * 在请求到达 Controller 之前，先从请求头中读取 {@code X-Trace-Id}，
     * 如果不存在则生成新的 UUID 作为 traceId，并放入 MDC 中。
     * 同时将 traceId 设置到响应头 {@code X-Trace-Id} 中。
     * </p>
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        if (properties.getLog().isEnableTraceId()) {
            registry.addInterceptor(new TraceIdInterceptor())
                    .addPathPatterns("/**")                    // 拦截所有请求
                    .excludePathPatterns("/actuator/**", "/static/**"); // 排除健康检查和静态资源
            log.debug("注册 traceId 拦截器 — 拦截路径: /**");
        }
    }

    // ==================== 消息转换器配置 ====================

    /**
     * 配置 HTTP 消息转换器。
     * <p>
     * 在默认的 Jackson 转换器基础上，添加以下配置：
     * </p>
     * <ul>
     *   <li>注册 Java 8 时间模块（{@link JavaTimeModule}），支持 LocalDateTime 等类型</li>
     *   <li>设置日期时间格式为 {@code yyyy-MM-dd HH:mm:ss}</li>
     *   <li>禁用将日期写为时间戳（输出可读的字符串格式）</li>
     * </ul>
     *
     * @param converters 消息转换器列表
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 创建并配置 Jackson 消息转换器
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        ObjectMapper objectMapper = converter.getObjectMapper();

        // 注册 Java 8 时间模块，支持 LocalDate、LocalDateTime 等类型
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addSerializer(LocalDateTime.class,
                new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_PATTERN)));
        objectMapper.registerModule(javaTimeModule);

        // 禁用将日期序列化为时间戳
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 将自定义转换器添加到列表首位，优先使用
        converters.add(0, converter);

        log.debug("配置 Jackson 消息转换器 — 日期格式: {}", DEFAULT_DATE_TIME_PATTERN);
    }

    // ==================== 内部拦截器 ====================

    /**
     * traceId 拦截器。
     * <p>
     * 在请求到达 Controller 之前执行，负责：
     * </p>
     * <ol>
     *   <li>从请求头 {@code X-Trace-Id} 中读取上游传递的 traceId</li>
     *   <li>如果不存在，则生成新的 UUID 作为 traceId</li>
     *   <li>将 traceId 放入 MDC，供日志和响应使用</li>
     *   <li>将 traceId 设置到响应头 {@code X-Trace-Id} 中</li>
     * </ol>
     * <p>
     * 注意：此拦截器是 {@link TraceIdFilter} 的补充，用于在 Filter 未覆盖到
     * 的场景下保障 traceId 可用。实际使用中优先依赖 Filter。
     * </p>
     */
    private static class TraceIdInterceptor implements HandlerInterceptor {

        @Override
        public boolean preHandle(HttpServletRequest request,
                                 HttpServletResponse response,
                                 Object handler) {
            // 尝试从请求头获取上游传递的 traceId
            String traceId = request.getHeader("X-Trace-Id");

            // 如果上游没有传递，则从 TraceIdFilter 设置的 MDC 中读取
            if (traceId == null || traceId.isEmpty()) {
                traceId = org.slf4j.MDC.get(TRACE_ID_KEY);
            }

            // 如果 MDC 中也没有，生成新的 traceId（兜底）
            if (traceId == null || traceId.isEmpty()) {
                traceId = java.util.UUID.randomUUID().toString().replace("-", "");
                org.slf4j.MDC.put(TRACE_ID_KEY, traceId);
            }

            // 注入到响应头中，方便客户端追踪
            response.setHeader("X-Trace-Id", traceId);

            return true;
        }

        @Override
        public void afterCompletion(HttpServletRequest request,
                                     HttpServletResponse response,
                                     Object handler,
                                     Exception ex) {
            // 请求完成后清除 MDC，防止内存泄漏
            org.slf4j.MDC.remove(TRACE_ID_KEY);
        }
    }
}