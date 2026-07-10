package com.dddjava.autoconfigure;

import com.dddjava.core.utils.SnowflakeIdGenerator;
import com.dddjava.core.serializer.JacksonConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * DDDJava 框架核心自动配置类。
 * <p>
 * 这是整个 DDDJava Starter 的入口，负责按条件装配核心基础设施 Bean，
 * 包括雪花算法 ID 生成器、Jackson 序列化配置等。
 * 通过 {@code dddjava.enabled=true}（默认开启）控制全部自动装配的开关。
 * </p>
 *
 * <h3>自动装配的 Bean</h3>
 * <ul>
 *   <li>{@link SnowflakeIdGenerator} — 分布式 ID 生成器，基于雪花算法</li>
 *   <li>{@link ObjectMapper} — Jackson 序列化/反序列化核心对象</li>
 * </ul>
 *
 * <h3>条件装配说明</h3>
 * <ul>
 *   <li>所有 Bean 标注了 {@link ConditionalOnMissingBean}，如果用户已自定义，则跳过自动装配</li>
 *   <li>{@link ConditionalOnProperty} 通过 {@code dddjava.enabled} 控制总开关</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DDDJavaProperties
 */
@AutoConfiguration
@EnableConfigurationProperties(DDDJavaProperties.class)
@ConditionalOnProperty(prefix = "dddjava", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DDDJavaAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(DDDJavaAutoConfiguration.class);

    /**
     * 注册雪花算法 ID 生成器。
     * <p>
     * 使用 {@link DDDJavaProperties.Snowflake} 中的 workerId 和 datacenterId 进行初始化。
     * 如果用户已自定义了 {@link SnowflakeIdGenerator} Bean，则此方法不会执行。
     * </p>
     *
     * @param properties DDDJava 自动配置属性
     * @return SnowflakeIdGenerator 实例，用于生成全局唯一分布式 ID
     */
    @Bean
    @ConditionalOnMissingBean
    public SnowflakeIdGenerator snowflakeIdGenerator(DDDJavaProperties properties) {
        DDDJavaProperties.Snowflake snowflake = properties.getSnowflake();
        long workerId = snowflake.getWorkerId();
        long datacenterId = snowflake.getDatacenterId();

        log.info("初始化雪花算法 ID 生成器 — workerId: {}, datacenterId: {}", workerId, datacenterId);
        return new SnowflakeIdGenerator(workerId, datacenterId);
    }

    /**
     * 注册 Jackson {@link ObjectMapper} 实例。
     * <p>
     * 通过 {@link JacksonConfig} 工具类创建预配置的 ObjectMapper，
     * 包含常用的序列化特性（如日期格式化、驼峰命名、空值处理等）。
     * 如果用户已自定义了 ObjectMapper Bean，则此方法不会执行。
     * </p>
     *
     * @return 预配置的 ObjectMapper 实例
     */
    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        log.info("初始化 Jackson ObjectMapper（DDDJava 默认配置）");
        return JacksonConfig.createObjectMapper();
    }
}