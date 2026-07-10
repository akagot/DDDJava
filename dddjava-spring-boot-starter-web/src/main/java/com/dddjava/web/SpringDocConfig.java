package com.dddjava.web;

import com.dddjava.autoconfigure.DDDJavaProperties;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DDDJava OpenAPI 3.0（SpringDoc）自动配置类。
 * <p>
 * 基于 SpringDoc OpenAPI 规范，自动生成 API 文档配置。
 * 文档信息从 {@link DDDJavaProperties.Doc} 中读取，包括标题、描述和版本号。
 * 配合 Swagger UI（{@code /swagger-ui.html}）或 Knife4j 可视化展示。
 * </p>
 *
 * <h3>依赖</h3>
 * 需要项目中引入 SpringDoc 依赖：
 * <pre>{@code
 * <dependency>
 *     <groupId>org.springdoc</groupId>
 *     <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
 *     <version>2.6.0</version>
 * </dependency>
 * }</pre>
 *
 * <h3>访问地址</h3>
 * <ul>
 *   <li>Swagger UI: {@code http://localhost:8080/swagger-ui.html}</li>
 *   <li>OpenAPI JSON: {@code http://localhost:8080/v3/api-docs}</li>
 * </ul>
 *
 * <h3>配置示例</h3>
 * <pre>{@code
 * dddjava:
 *   doc:
 *     title: "用户中心 API"
 *     description: "提供用户注册、登录、信息管理等功能"
 *     version: "2.0.0"
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DDDJavaProperties.Doc
 */
@Configuration
public class SpringDocConfig {

    private static final Logger log = LoggerFactory.getLogger(SpringDocConfig.class);

    /**
     * DDDJava 配置属性。
     */
    private final DDDJavaProperties properties;

    /**
     * 构造 SpringDoc 配置。
     *
     * @param properties DDDJava 配置属性
     */
    public SpringDocConfig(DDDJavaProperties properties) {
        this.properties = properties;
    }

    /**
     * 创建并配置 OpenAPI 文档实例。
     * <p>
     * 使用 {@link DDDJavaProperties.Doc} 中的 title、description 和 version
     * 构建 OpenAPI 规范的 {@link Info} 对象，并注册为 Spring Bean。
     * SpringDoc 会自动扫描此 Bean 并生成对应的 API 文档。
     * </p>
     *
     * @return 配置完成的 OpenAPI 实例
     */
    @Bean
    public OpenAPI dddJavaOpenAPI() {
        DDDJavaProperties.Doc doc = properties.getDoc();

        Info info = new Info()
                .title(doc.getTitle())                    // API 文档标题
                .description(doc.getDescription())         // API 文档描述
                .version(doc.getVersion())                 // API 版本号
                .contact(new Contact()
                        .name("DDDJava Team")              // 联系人/团队名称
                        .url("https://github.com/dddjava")) // 项目主页
                .license(new License()
                        .name("Apache 2.0")                // 许可证名称
                        .url("https://www.apache.org/licenses/LICENSE-2.0")); // 许可证地址

        log.info("OpenAPI 文档已配置 — 标题: {}, 版本: {}", doc.getTitle(), doc.getVersion());

        return new OpenAPI().info(info);
    }
}