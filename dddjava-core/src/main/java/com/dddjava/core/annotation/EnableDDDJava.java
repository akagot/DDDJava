package com.dddjava.core.annotation;

import com.dddjava.autoconfigure.DDDJavaAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 启用 DDDJava 框架注解。
 *
 * <p>将此注解添加到 Spring Boot 启动类上，即可自动启用 DDDJava 框架的所有功能。
 * 该注解通过 {@link Import} 导入 {@link DDDJavaAutoConfiguration} 自动配置类，
 * 完成雪花算法 ID 生成器、Jackson 序列化、全局异常处理、API 文档等基础设施的初始化。</p>
 *
 * <p><b>核心功能：</b></p>
 * <ul>
 *   <li><b>雪花算法 ID 生成器：</b>自动注册 {@code SnowflakeIdGenerator}，生成分布式唯一 ID。</li>
 *   <li><b>Jackson 序列化：</b>自动配置 ObjectMapper，支持 Java 8 时间、驼峰命名等。</li>
 *   <li><b>全局异常处理：</b>统一拦截业务异常，返回标准化的 {@code R} 响应格式。</li>
 *   <li><b>API 文档：</b>自动生成 OpenAPI 3.0 规范文档，配合 SpringDoc 可视化展示。</li>
 *   <li><b>响应包装：</b>自动将 Controller 返回值包装为 {@code R} 统一响应格式。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @SpringBootApplication
 * @EnableDDDJava
 * public class MyApplication {
 *     public static void main(String[] args) {
 *         SpringApplication.run(MyApplication.class, args);
 *     }
 * }
 * }</pre>
 *
 * <p><b>配置方式：</b></p>
 * 通过 {@code application.yml} 中的 {@code dddjava.*} 配置项进行自定义设置：
 * <pre>{@code
 * dddjava:
 *   enabled: true
 *   snowflake:
 *     worker-id: 1
 *     datacenter-id: 1
 *   log:
 *     enable-trace-id: true
 *   exception:
 *     enable-detail-message: true
 *   doc:
 *     title: "我的 API"
 *     version: "1.0.0"
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DDDJavaAutoConfiguration
 * @see ApplicationService
 * @see DomainService
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(DDDJavaAutoConfiguration.class)
public @interface EnableDDDJava {

    /**
     * 是否启用 DDDJava 框架。
     * <p>默认 {@code true}，设置为 {@code false} 可禁用框架自动配置。</p>
     *
     * @return 是否启用框架
     */
    boolean enabled() default true;
}