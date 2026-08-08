package com.dddjava.core.security;

import com.dddjava.core.infrastructure.security.SecurityContextHolder;
import com.dddjava.core.infrastructure.security.UserInfo;

import java.util.List;

/**
 * 安全工具类（SecurityUtils）。
 *
 * <p>SecurityUtils 是一个静态工具类，为应用层提供便捷的当前用户身份与权限访问 API。
 * 它基于 {@link SecurityContextHolder} 的 {@link ThreadLocal} 上下文，封装了「获取当前用户ID」、
 * 「获取当前用户信息」、「判断登录状态」、「校验权限」等高频操作，避免业务代码直接依赖
 * 具体安全框架，实现安全能力的统一入口。</p>
 *
 * <p><b>SecurityContext 与 Sa-Token 的集成：</b></p>
 *
 * <p>DDDJava 框架的安全体系以 {@link com.dddjava.core.infrastructure.security.SecurityContext}
 * 接口为抽象核心，通过 {@link SecurityContextHolder}（基于 {@link InheritableThreadLocal}）
 * 在请求线程中传递用户上下文。这一抽象天然支持与各类安全框架集成，<b>Sa-Token</b> 是推荐
 * 的集成方案之一：</p>
 *
 * <ul>
 *   <li><b>认证桥接：</b>在统一的认证拦截器（Filter/Interceptor）中，调用 Sa-Token 的
 *       {@code StpUtil.getLoginIdAsString()} 解析登录态，构建 {@code UserContext} 并通过
 *       {@link SecurityContextHolder#setContext} 设置到当前线程。</li>
 *   <li><b>权限委托：</b>细粒度权限校验可直接委托给 Sa-Token 的 {@code StpUtil.hasPermission(permission)}，
 *       将其结果映射到 {@link #hasPermission(String)}，享受 Sa-Token 的注解鉴权、会话治理等能力。</li>
 *   <li><b>请求结束清理：</b>在拦截器的 {@code afterCompletion} 中调用 {@link SecurityContextHolder#clear()}，
 *       防止线程池复用导致的上下文泄漏。</li>
 * </ul>
 *
 * <p><b>与 Sa-Token 集成示例（在 Web 层拦截器中）：</b></p>
 * <pre>{@code
 * {@literal @}Component
 * public class SaTokenSecurityInterceptor implements HandlerInterceptor {
 *     {@literal @}Override
 *     public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
 *         // 1. Sa-Token 登录校验
 *         StpUtil.checkLogin();
 *         // 2. 桥接到 DDDJava 的 SecurityContext
 *         Long userId = StpUtil.getLoginIdAsLong();
 *         List<String> roles = StpUtil.getRoleList();
 *         SecurityContextHolder.setContext(SecurityContextHolder.UserContext.of(userId, ...));
 *         return true;
 *     }
 *     {@literal @}Override
 *     public void afterCompletion(...) {
 *         SecurityContextHolder.clear();   // 必须清理
 *     }
 * }
 *
 * // 业务代码中通过 SecurityUtils 静态访问
 * Long userId = SecurityUtils.getCurrentUserId();
 * if (!SecurityUtils.hasPermission("order:create")) {
 *     throw new ForbiddenException("无创建订单权限");
 * }
 * }</pre>
 *
 * <p><b>注意：</b>本类为纯静态工具，不直接依赖 Sa-Token（避免强耦合）。Sa-Token 的接入由
 * Web 层拦截器负责桥接，业务层始终通过本工具或 {@link SecurityContext} 接口访问身份信息，
 * 从而保持领域层的安全框架无关性。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see SecurityContextHolder
 * @see com.dddjava.core.infrastructure.security.SecurityContext
 * @see UserInfo
 */
public final class SecurityUtils {

    /**
     * 私有构造函数，禁止实例化。
     */
    private SecurityUtils() {
    }

    /**
     * 获取当前登录用户的唯一标识。
     *
     * @return 当前用户ID，未登录时返回 {@code null}
     */
    public static Long getCurrentUserId() {
        return SecurityContextHolder.getCurrentUserId();
    }

    /**
     * 获取当前登录用户的信息。
     *
     * <p>基于 {@link SecurityContextHolder} 的上下文构建 {@link UserInfo}。
     * 未登录时返回 {@code null}。</p>
     *
     * @return 当前用户信息，未登录时返回 {@code null}
     */
    public static UserInfo getCurrentUser() {
        return SecurityContextHolder.getContext()
                .map(ctx -> new UserInfo(
                        ctx.userId(),
                        ctx.userName(),
                        ctx.userName(),
                        ctx.tenantId(),
                        ctx.roles(),
                        List.of()))
                .orElse(null);
    }

    /**
     * 判断当前用户是否已登录。
     *
     * <p>通过上下文中是否存在用户ID判断登录状态。</p>
     *
     * @return {@code true} 如果已登录，否则 {@code false}
     */
    public static boolean isLogin() {
        return SecurityContextHolder.getCurrentUserId() != null;
    }

    /**
     * 校验当前用户是否拥有指定权限/角色。
     *
     * <p>基于 {@link SecurityContextHolder} 中的角色列表进行<b>粗粒度</b>校验：
     * 若用户的角色列表包含给定的权限标识，则视为通过。</p>
     *
     * <p><b>细粒度权限集成：</b>如需细粒度的资源权限校验（如 {@code "order:create"}），
     * 推荐在 Web 层桥接 Sa-Token，并将 {@link SecurityContextHolder.UserContext} 扩展为
     * 携带权限列表，或直接委托 Sa-Token 的 {@code StpUtil.hasPermission(permission)}。</p>
     *
     * @param permission 权限/角色标识，不能为 {@code null}
     * @return {@code true} 如果当前用户拥有该权限/角色
     */
    public static boolean hasPermission(String permission) {
        if (permission == null) {
            return false;
        }
        List<String> roles = SecurityContextHolder.getCurrentRoles();
        return roles.contains(permission);
    }
}
