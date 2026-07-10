package com.dddjava.core.infrastructure.security;

import java.util.List;
import java.util.Optional;

/**
 * 安全上下文持有者（SecurityContextHolder）。
 *
 * <p>SecurityContextHolder 是 DDDJava 框架中安全上下文的静态持有者类，
 * 通过 {@link ThreadLocal} 在当前线程中存储和获取用户身份信息。
 * 它为应用层提供了线程安全的用户上下文访问方式，而无需依赖 Servlet API 或
 * Spring Security 的具体实现。</p>
 *
 * <p><b>设计原理：</b></p>
 * <ul>
 *   <li><b>ThreadLocal 存储：</b>每个请求对应一个线程，使用 ThreadLocal 存储该请求的
 *       用户信息，确保线程安全且不会在不同请求间混淆数据。</li>
 *   <li><b>请求生命周期：</b>在请求到达时（通过 Filter 或 Interceptor）设置用户信息，
 *       在请求结束时（通过 Filter 的 afterCompletion 或 finally 块）清理 ThreadLocal，
 *       防止内存泄漏。</li>
 *   <li><b>静态访问：</b>通过静态方法提供全局访问点，应用层任何地方都可以获取当前用户信息，
 *       无需通过方法参数层层传递。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // ====== 1. 在 Filter 中设置用户上下文 ======
 * @Component
 * public class SecurityFilter extends OncePerRequestFilter {
 *
 *     @Override
 *     protected void doFilterInternal(HttpServletRequest request,
 *                                      HttpServletResponse response,
 *                                      FilterChain filterChain) {
 *         try {
 *             // 从 JWT Token 中解析用户信息
 *             String token = request.getHeader("Authorization");
 *             UserContext context = parseToken(token);
 *
 *             // 设置当前线程的用户上下文
 *             SecurityContextHolder.setContext(context);
 *
 *             // 继续处理请求
 *             filterChain.doFilter(request, response);
 *         } finally {
 *             // 请求结束时清理，防止内存泄漏
 *             SecurityContextHolder.clear();
 *         }
 *     }
 * }
 *
 * // ====== 2. 在业务代码中获取用户信息 ======
 * @Service
 * public class AuditService {
 *
 *     public void fillAuditFields(BaseEntity entity) {
 *         Long userId = SecurityContextHolder.getCurrentUserId();
 *         String userName = SecurityContextHolder.getCurrentUserName();
 *         entity.setCreateBy(userId != null ? userId.toString() : "SYSTEM");
 *     }
 * }
 * }</pre>
 *
 * <p><b>注意事项：</b></p>
 * <ul>
 *   <li><b>必须清理：</b>请求结束后务必调用 {@link #clear()} 清理 ThreadLocal，
 *       否则在 Tomcat 线程池复用场景下会导致内存泄漏和数据错乱。</li>
 *   <li><b>异步场景：</b>在异步方法中（如 {@code @Async}），ThreadLocal 不会自动传递到新线程。
 *       需要手动传递或使用 {@link org.springframework.core.task.TaskDecorator} 进行线程上下文复制。</li>
 *   <li><b>消息消费：</b>在 MQ 消息消费场景中，消息处理线程也需要设置上下文，
 *       可从消息头中提取用户信息。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see SecurityContext
 */
public final class SecurityContextHolder {

    /**
     * ThreadLocal 存储当前线程的用户上下文。
     *
     * <p>使用 {@link InheritableThreadLocal} 替代普通 ThreadLocal，
     * 确保子线程可以继承父线程的用户上下文（适用于 {@code @Async} 等场景）。</p>
     */
    private static final ThreadLocal<UserContext> CONTEXT_HOLDER = new InheritableThreadLocal<>();

    /**
     * 私有构造函数，禁止实例化。
     */
    private SecurityContextHolder() {
    }

    /**
     * 设置当前线程的用户上下文。
     *
     * <p>通常在 Filter 或 Interceptor 中调用，从 JWT Token 或 Session 中
     * 解析出用户信息后设置到当前线程。</p>
     *
     * @param context 用户上下文对象，不能为 {@code null}
     * @throws IllegalArgumentException 如果 context 为 {@code null}
     */
    public static void setContext(UserContext context) {
        if (context == null) {
            throw new IllegalArgumentException("用户上下文不能为 null");
        }
        CONTEXT_HOLDER.set(context);
    }

    /**
     * 获取当前线程的用户上下文。
     *
     * <p>返回当前线程中存储的用户上下文，如果未设置（如后台任务、定时任务等场景），
     * 返回空的 {@link Optional}。</p>
     *
     * @return 当前线程的用户上下文，可能为 {@link Optional#empty()}
     */
    public static Optional<UserContext> getContext() {
        return Optional.ofNullable(CONTEXT_HOLDER.get());
    }

    /**
     * 获取当前用户的唯一标识。
     *
     * <p>从当前线程的用户上下文中提取用户ID。如果未设置上下文，返回 {@code null}。</p>
     *
     * @return 当前用户ID，如果未设置上下文则返回 {@code null}
     */
    public static Long getCurrentUserId() {
        return getContext()
                .map(UserContext::userId)
                .orElse(null);
    }

    /**
     * 获取当前用户的用户名。
     *
     * <p>从当前线程的用户上下文中提取用户名。如果未设置上下文，返回 {@code null}。</p>
     *
     * @return 当前用户名，如果未设置上下文则返回 {@code null}
     */
    public static String getCurrentUserName() {
        return getContext()
                .map(UserContext::userName)
                .orElse(null);
    }

    /**
     * 获取当前请求的租户ID。
     *
     * <p>在多租户 SaaS 系统中，从当前线程的用户上下文中提取租户ID。
     * 如果未设置上下文，返回 {@code null}。</p>
     *
     * @return 当前租户ID，如果未设置上下文或未启用多租户则返回 {@code null}
     */
    public static String getCurrentTenantId() {
        return getContext()
                .map(UserContext::tenantId)
                .orElse(null);
    }

    /**
     * 获取当前用户的角色列表。
     *
     * <p>从当前线程的用户上下文中提取角色列表。如果未设置上下文，返回空列表。</p>
     *
     * @return 当前用户的角色列表，不会返回 {@code null}，未设置时返回空列表
     */
    public static List<String> getCurrentRoles() {
        return getContext()
                .map(UserContext::roles)
                .orElse(List.of());
    }

    /**
     * 清理当前线程的用户上下文。
     *
     * <p><b>重要：</b>必须在请求结束时调用此方法，防止 ThreadLocal 内存泄漏
     * 和线程池复用场景下的数据错乱。推荐在 Filter 的 {@code finally} 块中调用。</p>
     *
     * <p>常见调用位置：</p>
     * <ul>
     *   <li>Filter 的 {@code doFilter} 方法的 finally 块。</li>
     *   <li>Interceptor 的 {@code afterCompletion} 方法。</li>
     *   <li>AOP 切面的 {@code @After} 通知。</li>
     * </ul>
     */
    public static void clear() {
        CONTEXT_HOLDER.remove();
    }

    /**
     * 用户上下文（UserContext）数据类。
     *
     * <p>封装当前请求的用户身份信息，包括用户ID、用户名、租户ID、角色列表。
     * 使用 Java 14 的 {@code record} 特性（或 Lombok）实现不可变数据类。</p>
     *
     * <p><b>数据字段说明：</b></p>
     * <ul>
     *   <li><b>userId：</b>用户唯一标识，通常为 Long 类型。</li>
     *   <li><b>userName：</b>用户名（登录名），用于日志和审计。</li>
     *   <li><b>tenantId：</b>租户ID，多租户场景下用于数据隔离。</li>
     *   <li><b>roles：</b>用户角色列表，用于权限校验。</li>
     * </ul>
     *
     * @param userId   用户唯一标识
     * @param userName 用户名
     * @param tenantId 租户ID
     * @param roles    用户角色列表
     */
    public record UserContext(
            Long userId,
            String userName,
            String tenantId,
            List<String> roles
    ) {

        /**
         * 创建一个仅包含用户ID的简化上下文。
         *
         * <p>适用于只需要用户ID的场景，如自动填充创建人字段。</p>
         *
         * @param userId 用户唯一标识
         * @return 包含指定用户ID的简化上下文
         */
        public static UserContext of(Long userId) {
            return new UserContext(userId, null, null, List.of());
        }

        /**
         * 创建一个包含用户ID和用户名的上下文。
         *
         * @param userId   用户唯一标识
         * @param userName 用户名
         * @return 包含指定用户ID和用户名的上下文
         */
        public static UserContext of(Long userId, String userName) {
            return new UserContext(userId, userName, null, List.of());
        }

        /**
         * 创建一个包含完整用户信息的上下文。
         *
         * @param userId   用户唯一标识
         * @param userName 用户名
         * @param tenantId 租户ID
         * @param roles    用户角色列表
         * @return 包含完整用户信息的上下文
         */
        public static UserContext of(Long userId, String userName, String tenantId, List<String> roles) {
            return new UserContext(userId, userName, tenantId, roles);
        }
    }
}