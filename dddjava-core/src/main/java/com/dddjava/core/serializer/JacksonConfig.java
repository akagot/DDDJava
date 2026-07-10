package com.dddjava.core.serializer;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

/**
 * Jackson 序列化配置类。
 *
 * <p>对 Spring Boot 默认的 Jackson ObjectMapper 进行定制化配置，
 * 以适配 DDDJava 框架的序列化需求。主要配置包括：</p>
 *
 * <p><b>配置项说明：</b></p>
 * <ul>
 *   <li><b>Java 8 时间支持：</b>注册 {@link JavaTimeModule}，支持 LocalDate、LocalTime、LocalDateTime 的序列化与反序列化。</li>
 *   <li><b>空值处理：</b>序列化时忽略 null 值字段，减少响应体积。</li>
 *   <li><b>未知属性：</b>反序列化时忽略未知属性，提高接口兼容性。</li>
 *   <li><b>时区设置：</b>统一使用 "Asia/Shanghai" 时区，确保时间显示一致。</li>
 *   <li><b>日期格式：</b>统一的日期时间格式化模式，如 {@code yyyy-MM-dd HH:mm:ss}。</li>
 *   <li><b>枚举序列化：</b>枚举值序列化为字符串而非数字，提高可读性。</li>
 * </ul>
 *
 * <p><b>使用方式：</b></p>
 * <p>在 Spring Boot 项目中，只需在配置类上添加 {@code @Configuration} 和
 * {@code @Bean} 注解，将此 ObjectMapper 注册为 Spring Bean 即可自动生效。</p>
 *
 * <pre>{@code
 * @Configuration
 * public class JacksonConfig {
 *     @Bean
 *     public ObjectMapper objectMapper() {
 *         return JacksonConfig.createObjectMapper();
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
public final class JacksonConfig {

    /** 默认日期格式：yyyy-MM-dd */
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    /** 默认时间格式：HH:mm:ss */
    private static final String TIME_PATTERN = "HH:mm:ss";
    /** 默认日期时间格式：yyyy-MM-dd HH:mm:ss */
    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    /** 默认时区 */
    private static final String DEFAULT_TIMEZONE = "Asia/Shanghai";

    private JacksonConfig() {
        // 工具类，禁止实例化
    }

    /**
     * 创建预配置的 ObjectMapper 实例。
     *
     * <p>返回的 ObjectMapper 已配置好所有 DDDJava 框架所需的序列化特性，
     * 可直接注册为 Spring Bean 使用。</p>
     *
     * @return 预配置的 ObjectMapper 实例
     */
    public static ObjectMapper createObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();

        // ==================== 序列化特性配置 ====================

        // 序列化时忽略 null 值字段，减少 JSON 体积
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        // 日期时间序列化为时间戳（毫秒值），而非字符串
        // 如需序列化为字符串格式，请设置此值为 false
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 序列化枚举为字符串（如 "ACTIVE"），而非数字（如 0）
        objectMapper.enable(SerializationFeature.WRITE_ENUMS_USING_TO_STRING);

        // 缩进输出，便于调试（生产环境建议关闭以减小体积）
        // objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        // ==================== 反序列化特性配置 ====================

        // 反序列化时忽略 JSON 中存在但 Java 对象中没有的字段
        // 提高接口兼容性，避免因新增字段导致反序列化失败
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        // 允许将空字符串 ("") 反序列化为 null
        // objectMapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);

        // ==================== 时区配置 ====================

        // 统一设置时区为 Asia/Shanghai，确保时间序列化的一致性
        objectMapper.setTimeZone(TimeZone.getTimeZone(DEFAULT_TIMEZONE));

        // ==================== Java 8 时间模块注册 ====================

        JavaTimeModule javaTimeModule = new JavaTimeModule();

        // 注册 LocalDate 序列化器与反序列化器
        javaTimeModule.addSerializer(LocalDate.class,
                new LocalDateSerializer(DateTimeFormatter.ofPattern(DATE_PATTERN)));
        javaTimeModule.addDeserializer(LocalDate.class,
                new LocalDateDeserializer(DateTimeFormatter.ofPattern(DATE_PATTERN)));

        // 注册 LocalTime 序列化器与反序列化器
        javaTimeModule.addSerializer(LocalTime.class,
                new LocalTimeSerializer(DateTimeFormatter.ofPattern(TIME_PATTERN)));
        javaTimeModule.addDeserializer(LocalTime.class,
                new LocalTimeDeserializer(DateTimeFormatter.ofPattern(TIME_PATTERN)));

        // 注册 LocalDateTime 序列化器与反序列化器
        javaTimeModule.addSerializer(LocalDateTime.class,
                new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATETIME_PATTERN)));
        javaTimeModule.addDeserializer(LocalDateTime.class,
                new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DATETIME_PATTERN)));

        // 注册 Java 8 时间模块
        objectMapper.registerModule(javaTimeModule);

        return objectMapper;
    }
}