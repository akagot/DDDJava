package com.dddjava.extension;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 扩展点机制自动配置类（Extension Auto Configuration）。
 *
 * <p>作为 dddjava-extensions 模块的 Spring Boot 自动装配入口，
 * 通过 {@link ComponentScan} 扫描 {@code com.dddjava.extension} 包，
 * 注册 {@link ExtensionExecutorImpl} 等扩展点基础设施 Bean。</p>
 *
 * <p><b>装配说明：</b></p>
 * <ul>
 *   <li>{@link ExtensionExecutorImpl} 标注了 {@code @Component}，由本类的 {@link ComponentScan} 自动注册。</li>
 *   <li>业务侧标注 {@link Extension} 的扩展实现由业务的 {@code @SpringBootApplication} 自行扫描注册，
 *   随后由 {@link ExtensionExecutorImpl} 在容器就绪后统一收集进路由表。</li>
 * </ul>
 *
 * <p><b>启用方式：</b>引入 {@code dddjava-extensions} 依赖后，Spring Boot 会通过
 * {@code META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports}
 * 自动加载本配置类，无需手动配置。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ExtensionExecutorImpl
 * @see Extension
 */
@AutoConfiguration
@ComponentScan(basePackages = "com.dddjava.extension")
public class ExtensionAutoConfiguration {
}
