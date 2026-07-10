package com.dddjava.example;

import com.dddjava.core.annotation.EnableDDDJava;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DDDJava 示例应用 - 启动类。
 *
 * <p>本应用演示了基于 DDDJava 框架构建的完整用户管理模块，
 * 严格遵循 DDD（领域驱动设计）四层架构：接口层 → 应用层 → 领域层 → 基础设施层。</p>
 *
 * <p><b>技术栈：</b></p>
 * <ul>
 *   <li>DDDJava Framework — DDD + Spring Cloud Alibaba 快速开发框架</li>
 *   <li>Spring Boot 3.5 — 企业级 Java 应用框架</li>
 *   <li>MyBatis-Plus — 增强型 ORM 持久层框架</li>
 *   <li>H2 Database — 轻量级内存数据库（开发环境）</li>
 *   <li>SpringDoc — OpenAPI 3.0 文档自动生成</li>
 *   <li>Nacos — 服务注册与配置中心（可选启用）</li>
 *   <li>Sentinel — 流量防护与熔断降级（可选启用）</li>
 * </ul>
 *
 * <p><b>启动方式：</b></p>
 * <pre>
 * # 1. 使用 IDE 直接运行 main 方法
 * # 2. 使用 Maven 命令启动
 * mvn spring-boot:run
 * # 3. 打包后运行
 * mvn clean package -DskipTests
 * java -jar target/dddjava-example-1.0.0-SNAPSHOT.jar
 * </pre>
 *
 * <p><b>访问地址：</b></p>
 * <ul>
 *   <li>API 接口：<a href="http://localhost:8080/api/v1/users">http://localhost:8080/api/v1/users</a></li>
 *   <li>Swagger UI：<a href="http://localhost:8080/swagger-ui.html">http://localhost:8080/swagger-ui.html</a></li>
 *   <li>H2 控制台：<a href="http://localhost:8080/h2-console">http://localhost:8080/h2-console</a></li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
@SpringBootApplication
@EnableDDDJava
public class DDDJavaApplication {

    /**
     * 应用启动入口。
     *
     * <p>启动 Spring Boot 应用并打印框架横幅信息。
     * 启动完成后可通过上述地址访问各功能模块。</p>
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(DDDJavaApplication.class, args);
        System.out.println("""
            ╔══════════════════════════════════════════════════════╗
            ║          🚀 DDDJava 框架启动成功！                    ║
            ║          DDD + Spring Cloud Alibaba                  ║
            ║          让 Java 开发更简单，更通用，更流行              ║
            ╚══════════════════════════════════════════════════════╝
            """);
    }
}