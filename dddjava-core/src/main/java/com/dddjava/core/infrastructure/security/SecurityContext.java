package com.dddjava.core.infrastructure.security;

import java.util.List;
import java.util.Optional;

/**
 * 安全上下文（SecurityContext）接口。
 *
 * <p>SecurityContext 是 DDDJava 框架中安全上下文的抽象接口，为应用层提供统一的
 * 当前用户身份信息访问 API。通过此接口，应用服务可以获取当前请求的用户信息，
 * 而无需直接依赖 Servlet API 或 Spring Security 的具体实现。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>用户身份获取：</b>获取当前请求的用户ID、用户名、租户ID等身份信息。</li>
 *   <li><b>权限信息获取：</b>获取当前用户的角色列表和权限列表。</li>
 *   <li><b>框架解耦：</b>隔离应用层与安全框架（如 Spring Security、Shiro）的直接依赖，
 *       通过接口抽象实现解耦。</li>
 *   <li><b>多租户支持：</b>提供租户ID获取方法，支持 SaaS 多租户场景。</li>
 * </ul>
 *
 * <p><b>实现方式：</b></p>
 * <p>默认实现基于 {@link SecurityContextHolder} 中的 {@link ThreadLocal} 存储当前用户信息。
 * 在请求到达时（通常通过 Filter 或 Interceptor），从 JWT Token 或 Session 中解析用户信息
 * 并设置到 SecurityContextHolder 中，请求结束时清理。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @ApplicationService
 * public class OrderApplicationService extends BaseApplicationService {
 *
 *     private final SecurityContext securityContext;
 *
 *     public OrderApplicationService(SecurityContext securityContext, ...) {
 *         this.securityContext = securityContext;
 *     }
 *
 *     @Transactional
 *     public OrderDTO createOrder(CreateOrderCommand command) {
 *         // 1. 获取当前用户信息
 *         Long userId = securityContext.getCurrentUserId();
 *         String tenantId = securityContext.getCurrentTenantId();
 *
 *         // 2. 校验权限
 *         if (!securityContext.getCurrentRoles().contains("VIP_USER")) {
 *             throw new ForbiddenException("仅 VIP 用户可下单");
 *         }
 *
 *         // 3. 创建订单（注入当前用户信息）
 *         Order order = Order.create(command, userId, tenantId);
 *         orderRepository.save(order);
 *
 *         return OrderDTO.from(order);
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see SecurityContextHolder
 */
public interface SecurityContext {

    /**
     * 获取当前登录用户的唯一标识。
     *
     * <p>返回当前请求上下文中的用户ID。通常从 JWT Token 的 {@code sub} 字段
     * 或 Session 中的用户信息中提取。</p>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>数据权限过滤：查询数据时按当前用户ID过滤。</li>
     *   <li>审计字段填充：自动填充 {@code createBy}、{@code updateBy} 字段。</li>
     *   <li>业务规则校验：校验用户是否有权限操作特定资源。</li>
     * </ul>
     *
     * @return 当前用户ID，如果用户未登录则返回 {@code null}
     */
    Long getCurrentUserId();

    /**
     * 获取当前登录用户的用户名。
     *
     * <p>返回当前请求上下文中的用户名（登录名）。通常用于日志记录、审计追踪等场景。</p>
     *
     * @return 当前用户名，如果用户未登录则返回 {@code null}
     */
    String getCurrentUserName();

    /**
     * 获取当前请求的租户ID。
     *
     * <p>在多租户（Multi-Tenant）SaaS 系统中，每个请求都属于一个特定的租户。
     * 租户ID用于数据隔离，确保不同租户的数据相互独立。</p>
     *
     * <p><b>获取方式：</b></p>
     * <ul>
     *   <li>从 JWT Token 的 {@code tenant_id} 字段中提取。</li>
     *   <li>从请求头 {@code X-Tenant-Id} 中提取。</li>
     *   <li>从子域名中解析（如 {@code tenant-a.example.com}）。</li>
     * </ul>
     *
     * @return 当前租户ID，如果系统未启用多租户则返回 {@code null}
     */
    String getCurrentTenantId();

    /**
     * 获取当前用户的角色列表。
     *
     * <p>返回当前用户拥有的所有角色。角色通常用于粗粒度的权限控制，
     * 如 {@code "ADMIN"}、{@code "USER"}、{@code "VIP"} 等。</p>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>角色校验：判断用户是否拥有特定角色。</li>
     *   <li>功能开关：根据角色显示/隐藏某些功能。</li>
     *   <li>数据权限：根据角色决定数据访问范围。</li>
     * </ul>
     *
     * @return 当前用户的角色列表，如果用户未登录或无角色则返回空列表，不会返回 {@code null}
     */
    List<String> getCurrentRoles();
}