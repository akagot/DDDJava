package com.dddjava.core.infrastructure.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 默认安全上下文实现。
 *
 * <p>基于 {@link ThreadLocal} 实现 {@link SecurityContext} 接口，
 * 每个请求线程拥有独立的安全上下文。用户信息在请求开始时设置，
 * 请求结束时清理，确保线程安全。</p>
 *
 * <p><b>实现原理：</b></p>
 * <ul>
 *   <li><b>ThreadLocal 存储：</b>使用 {@link ThreadLocal} 存储当前线程的用户信息。</li>
 *   <li><b>自动清理：</b>使用 try-finally 或过滤器在请求结束时清理上下文。</li>
 *   <li><b>内存泄漏防护：</b>ThreadLocal 使用后及时清理，防止内存泄漏。</li>
 * </ul>
 *
 * <p><b>典型使用流程：</b></p>
 * <ol>
 *   <li>认证过滤器解析 JWT/Token，获取用户信息。</li>
 *   <li>调用 {@link #setCurrentUser(Object)} 设置用户信息。</li>
 *   <li>业务代码通过 {@link #getCurrentUserId()} 等方法获取用户信息。</li>
 *   <li>请求结束时，过滤器调用 {@link #clear()} 清理上下文。</li>
 * </ol>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 在过滤器中设置用户信息
 * securityContext.setCurrentUser(new UserInfo(1L, "admin", "管理员", "tenant-001",
 *     List.of("ADMIN"), List.of("user:read")));
 *
 * // 在业务代码中获取用户信息
 * Long userId = securityContext.getCurrentUserId();
 * boolean hasAdmin = securityContext.hasRole("ADMIN");
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see SecurityContext
 * @see UserInfo
 */
@Component
public class DefaultSecurityContext implements SecurityContext {

    private static final Logger log = LoggerFactory.getLogger(DefaultSecurityContext.class);

    /**
     * ThreadLocal 存储当前线程的用户信息。
     *
     * <p>使用 ThreadLocal 确保每个线程拥有独立的安全上下文，
     * 避免多线程环境下的数据串扰。</p>
     */
    private static final ThreadLocal<Object> USER_CONTEXT = new ThreadLocal<>();

    /**
     * 设置当前用户信息。
     *
     * <p>在请求开始时（如认证过滤器中）调用，将认证后的用户信息
     * 存入当前线程的 ThreadLocal 中。通常在过滤器的 preHandle 阶段调用。</p>
     *
     * @param userInfo 用户信息，推荐使用 {@link UserInfo} Record 类型，不能为 {@code null}
     */
    public void setCurrentUser(Object userInfo) {
        if (userInfo == null) {
            log.warn("尝试设置 null 用户信息，已忽略");
            return;
        }
        USER_CONTEXT.set(userInfo);
        log.debug("设置当前用户信息: {}", userInfo);
    }

    /**
     * 获取当前用户信息。
     *
     * <p>从当前线程的 ThreadLocal 中获取用户信息。
     * 如果未设置或已清除，返回 {@code null}。</p>
     *
     * @param <T> 用户信息类型，通常为 {@link UserInfo}
     * @return 当前用户信息，如果未设置则返回 {@code null}
     */
    @SuppressWarnings("unchecked")
    public <T> T getCurrentUser() {
        return (T) USER_CONTEXT.get();
    }

    /**
     * 清除当前用户信息。
     *
     * <p>在请求结束时调用，移除当前线程的 ThreadLocal 数据，
     * 防止内存泄漏和线程池复用时的数据串扰。</p>
     */
    public void clear() {
        USER_CONTEXT.remove();
        log.debug("清除当前用户信息");
    }

    /**
     * 获取当前用户ID。
     *
     * <p>从当前用户信息中获取用户ID。如果用户信息未设置或类型不匹配，
     * 返回 {@code null}。</p>
     *
     * @return 当前用户ID，如果未设置则返回 {@code null}
     */
    @Override
    public Long getCurrentUserId() {
        Object user = USER_CONTEXT.get();
        if (user instanceof UserInfo userInfo) {
            return userInfo.userId();
        }
        return null;
    }

    /**
     * 获取当前用户名。
     *
     * <p>从当前用户信息中获取登录用户名。</p>
     *
     * @return 当前用户名，如果未设置则返回 {@code null}
     */
    @Override
    public String getCurrentUserName() {
        Object user = USER_CONTEXT.get();
        if (user instanceof UserInfo userInfo) {
            return userInfo.username();
        }
        return null;
    }

    /**
     * 获取当前用户昵称。
     *
     * <p>从当前用户信息中获取显示昵称。</p>
     *
     * @return 当前用户昵称，如果未设置则返回 {@code null}
     */
    public String getCurrentNickname() {
        Object user = USER_CONTEXT.get();
        if (user instanceof UserInfo userInfo) {
            return userInfo.nickname();
        }
        return null;
    }

    /**
     * 获取当前用户租户ID。
     *
     * <p>在多租户架构中，用于数据隔离。如果未设置租户ID，返回 {@code null}。</p>
     *
     * @return 当前租户ID，如果未设置则返回 {@code null}
     */
    @Override
    public String getCurrentTenantId() {
        Object user = USER_CONTEXT.get();
        if (user instanceof UserInfo userInfo) {
            return userInfo.tenantId();
        }
        return null;
    }

    /**
     * 获取当前用户的角色列表。
     *
     * <p>从当前用户信息中获取角色列表。如果用户信息未设置或无角色，
     * 返回空列表。</p>
     *
     * @return 当前用户的角色列表，如果未设置则返回空列表，不会返回 {@code null}
     */
    @Override
    public List<String> getCurrentRoles() {
        Object user = USER_CONTEXT.get();
        if (user instanceof UserInfo userInfo) {
            return userInfo.roles() != null ? userInfo.roles() : Collections.emptyList();
        }
        return Collections.emptyList();
    }

    /**
     * 判断当前用户是否拥有指定角色。
     *
     * <p>如果用户信息未设置，返回 {@code false}。</p>
     *
     * @param role 角色名称，不能为 {@code null}
     * @return {@code true} 如果拥有该角色，否则 {@code false}
     */
    public boolean hasRole(String role) {
        Object user = USER_CONTEXT.get();
        if (user instanceof UserInfo userInfo) {
            return userInfo.roles() != null && userInfo.roles().contains(role);
        }
        return false;
    }

    /**
     * 判断当前用户是否拥有指定权限。
     *
     * <p>如果用户信息未设置，返回 {@code false}。</p>
     *
     * @param permission 权限标识，不能为 {@code null}
     * @return {@code true} 如果拥有该权限，否则 {@code false}
     */
    public boolean hasPermission(String permission) {
        Object user = USER_CONTEXT.get();
        if (user instanceof UserInfo userInfo) {
            return userInfo.permissions() != null && userInfo.permissions().contains(permission);
        }
        return false;
    }
}