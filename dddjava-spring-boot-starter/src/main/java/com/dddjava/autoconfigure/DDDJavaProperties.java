package com.dddjava.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

/**
 * DDDJava 框架自动配置属性类。
 * <p>
 * 所有属性通过 {@code dddjava.*} 前缀进行配置，支持 YAML / Properties 两种格式。
 * 分为五个子模块：雪花算法、日志、异常处理、安全防护、文档配置。
 * </p>
 *
 * <h3>配置示例（application.yml）</h3>
 * <pre>{@code
 * dddjava:
 *   enabled: true
 *   snowflake:
 *     worker-id: 1
 *     datacenter-id: 1
 *   log:
 *     enable-trace-id: true
 *     level: INFO
 *   exception:
 *     enable-detail-message: true
 *   security:
 *     enable-xss: true
 *     enable-cors: false
 *   doc:
 *     title: "DDDJava API"
 *     description: "基于 DDD 架构的 Java 快速开发框架"
 *     version: "1.0.0"
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
@Data
@ConfigurationProperties(prefix = "dddjava")
public class DDDJavaProperties {

    /**
     * 全局开关：是否启用 DDDJava 自动配置。
     * 设为 {@code false} 将完全禁用所有自动装配的 Bean。
     */
    private boolean enabled = true;

    /**
     * 雪花算法 ID 生成器相关配置。
     * 用于分布式环境下生成全局唯一 ID，避免主键冲突。
     */
    @NestedConfigurationProperty
    private Snowflake snowflake = new Snowflake();

    /**
     * 日志相关配置。
     * 控制链路追踪 ID 的输出以及全局日志级别。
     */
    @NestedConfigurationProperty
    private Log log = new Log();

    /**
     * 异常处理相关配置。
     * 控制是否在响应中暴露详细异常堆栈信息（生产环境建议关闭）。
     */
    @NestedConfigurationProperty
    private Exception exception = new Exception();

    /**
     * 安全防护相关配置。
     * 包括 XSS 过滤、跨域请求（CORS）等 Web 安全策略。
     */
    @NestedConfigurationProperty
    private Security security = new Security();

    /**
     * API 文档（OpenAPI / SpringDoc）相关配置。
     * 用于生成 Swagger UI 页面中的标题、描述和版本号。
     */
    @NestedConfigurationProperty
    private Doc doc = new Doc();

    // ==================== 雪花算法子属性 ====================

    /**
     * 雪花算法 ID 生成器配置。
     * <p>
     * 雪花算法（Snowflake）是 Twitter 开源的分布式 ID 生成算法，
     * 生成的 64 位长整型 ID 由时间戳 + 数据中心 ID + 机器 ID + 序列号组成。
     * </p>
     */
    @Data
    public static class Snowflake {

        /**
         * 工作节点 ID（0 ~ 31）。
         * 在同一数据中心内必须唯一，通常通过环境变量或启动参数注入。
         */
        private long workerId = 1;

        /**
         * 数据中心 ID（0 ~ 31）。
         * 用于区分不同的数据中心或机房。
         */
        private long datacenterId = 1;
    }

    // ==================== 日志子属性 ====================

    /**
     * 日志配置。
     * <p>
     * 通过 MDC（Mapped Diagnostic Context）机制在日志中注入 traceId，
     * 实现全链路追踪，方便线上问题排查。
     * </p>
     */
    @Data
    public static class Log {

        /**
         * 是否在日志中启用链路追踪 ID。
         * 启用后，每次请求的日志都会携带唯一的 traceId，贯穿整个调用链。
         */
        private boolean enableTraceId = true;

        /**
         * 全局日志级别。
         * 可选值：TRACE, DEBUG, INFO, WARN, ERROR。
         * 注意：此配置仅影响 DDDJava 框架内部的日志输出。
         */
        private String level = "INFO";
    }

    // ==================== 异常处理子属性 ====================

    /**
     * 异常处理配置。
     * <p>
     * 控制全局异常处理器在返回错误信息时是否包含详细堆栈。
     * 生产环境建议关闭，避免敏感信息泄露。
     * </p>
     */
    @Data
    public static class Exception {

        /**
         * 是否在异常响应中返回详细错误信息（含堆栈跟踪）。
         * {@code true}：返回完整异常消息和堆栈（适合开发/测试环境）；
         * {@code false}：仅返回简化的错误提示（生产环境推荐）。
         */
        private boolean enableDetailMessage = true;
    }

    // ==================== 安全防护子属性 ====================

    /**
     * 安全防护配置。
     * <p>
     * 提供开箱即用的 Web 安全能力，包括 XSS 过滤和 CORS 跨域支持。
     * 更复杂的安全需求（如 CSRF、OAuth2）建议集成 Spring Security。
     * </p>
     */
    @Data
    public static class Security {

        /**
         * 是否启用 XSS（跨站脚本攻击）过滤。
         * 启用后会自动对请求参数进行 HTML 转义，防止恶意脚本注入。
         */
        private boolean enableXss = true;

        /**
         * 是否启用 CORS（跨域资源共享）。
         * 启用后会自动配置全局跨域策略，允许前端跨域调用 API。
         */
        private boolean enableCors = false;
    }

    // ==================== 文档配置子属性 ====================

    /**
     * API 文档（OpenAPI 3.0 / SpringDoc）配置。
     * <p>
     * 自动生成 OpenAPI 规范文档，配合 Swagger UI 或 Knife4j 可视化展示。
     * 无需额外编写注解即可获得基本的 API 文档。
     * </p>
     */
    @Data
    public static class Doc {

        /**
         * API 文档标题。
         * 显示在 Swagger UI 页面顶部，通常为项目名称。
         */
        private String title = "DDDJava API";

        /**
         * API 文档描述。
         * 对项目的简要说明，支持 Markdown 格式。
         */
        private String description = "基于 DDD（领域驱动设计）架构的 Java 快速开发框架";

        /**
         * API 文档版本号。
         * 遵循语义化版本规范（SemVer），如 1.0.0。
         */
        private String version = "1.0.0";
    }
}