package com.dddjava.core.infrastructure.remote;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 远程服务（RemoteService）注解。
 *
 * <p>用于标记远程调用接口（如 Feign / OpenFeign 客户端接口），统一管理和标识
 * 应用层对外部服务的远程调用。被此注解标记的接口将由对应的框架（如 Spring Cloud OpenFeign）
 * 自动生成代理实现，简化远程调用代码。</p>
 *
 * <p><b>设计理念：</b></p>
 * <ul>
 *   <li><b>声明式调用：</b>通过接口 + 注解的方式声明远程服务，无需手动编写 HTTP 调用代码。</li>
 *   <li><b>服务网格预留：</b>为未来的服务网格（Service Mesh，如 Istio）集成预留扩展点，
 *       可在此注解上添加流量控制、熔断、重试等配置。</li>
 *   <li><b>统一管理：</b>将所有远程服务接口集中标记，便于管理和监控。</li>
 *   <li><b>防腐层：</b>远程服务接口作为防腐层（Anti-Corruption Layer），隔离外部服务模型
 *       与内部领域模型，防止外部模型污染内部代码。</li>
 * </ul>
 *
 * <p><b>与 Feign 的关系：</b></p>
 * <p>在 Spring Cloud 微服务架构中，此注解通常与 Feign 的 {@code @FeignClient} 配合使用。
 * RemoteService 注解提供了 DDD 层面的语义（"这是一个远程服务"），而 FeignClient 提供了
 * 技术实现（具体调用哪个服务）。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @RemoteService("inventory-service")
 * @FeignClient(name = "inventory-service", path = "/api/inventory")
 * public interface InventoryRemoteService {
 *
 *     @GetMapping("/stock/{productId}")
 *     R<Integer> getStock(@PathVariable("productId") Long productId);
 *
 *     @PostMapping("/stock/deduct")
 *     R<Void> deductStock(@RequestBody DeductStockRequest request);
 * }
 * }</pre>
 *
 * <p><b>服务网格（Service Mesh）预留：</b></p>
 * <p>当系统迁移到 Service Mesh 架构时，此注解可扩展为：</p>
 * <ul>
 *   <li>添加 {@code timeout} 属性：配置远程调用超时时间。</li>
 *   <li>添加 {@code retry} 属性：配置失败重试策略。</li>
 *   <li>添加 {@code circuitBreaker} 属性：配置熔断策略。</li>
 *   <li>添加 {@code rateLimit} 属性：配置限流策略。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see Component
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface RemoteService {

    /**
     * 远程服务的名称。
     *
     * <p>通常设置为被调用服务的服务名，与微服务注册中心中的服务名一致。
     * 如 {@code "inventory-service"}、{@code "user-service"}。</p>
     *
     * <p>此名称也同时作为 Spring Bean 的名称，方便在其他组件中通过
     * {@code @Qualifier} 注入指定的远程服务。</p>
     *
     * @return 远程服务名称
     */
    @AliasFor(annotation = Component.class, attribute = "value")
    String value() default "";
}