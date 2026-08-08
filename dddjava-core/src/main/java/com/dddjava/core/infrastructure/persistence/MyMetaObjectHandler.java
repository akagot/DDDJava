package com.dddjava.core.infrastructure.persistence;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.dddjava.core.infrastructure.security.DefaultSecurityContext;
import com.dddjava.core.infrastructure.security.UserInfo;
import org.apache.ibatis.reflection.MetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 元对象自动填充处理器。
 *
 * <p>实现 MyBatis-Plus 的 {@link MetaObjectHandler} 接口，在插入和更新操作时
 * 自动填充审计字段，包括：创建时间、更新时间、创建人、更新人。</p>
 *
 * <p><b>自动填充策略：</b></p>
 * <ul>
 *   <li><b>插入操作：</b>自动填充 {@code createTime}、{@code updateTime}、{@code createBy}、{@code updateBy}。</li>
 *   <li><b>更新操作：</b>自动填充 {@code updateTime} 和 {@code updateBy}。</li>
 *   <li><b>用户信息获取：</b>通过 {@link DefaultSecurityContext} 获取当前登录用户信息。</li>
 *   <li><b>安全降级：</b>当无法获取当前用户时，使用默认值 "system" 填充。</li>
 * </ul>
 *
 * <p><b>使用方式：</b></p>
 * <p>此处理器会在 MyBatis-Plus 配置中自动注册（参见 {@link MybatisPlusConfig}），
 * 无需手动配置。只要实体类继承了 {@link com.dddjava.core.base.BaseEntity}，
 * 审计字段就会自动填充。</p>
 *
 * <p><b>填充字段说明：</b></p>
 * <ul>
 *   <li><b>createTime：</b>实体首次持久化时自动设置为当前时间。</li>
 *   <li><b>updateTime：</b>实体每次更新时自动设置为当前时间。</li>
 *   <li><b>createBy：</b>实体首次持久化时自动设置为当前登录用户。</li>
 *   <li><b>updateBy：</b>实体每次更新时自动设置为当前登录用户。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see MetaObjectHandler
 * @see MybatisPlusConfig
 * @see DefaultSecurityContext
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    private static final Logger log = LoggerFactory.getLogger(MyMetaObjectHandler.class);

    /** 默认操作人，当无法获取当前用户时使用 */
    private static final String DEFAULT_OPERATOR = "system";

    /**
     * 安全上下文，用于获取当前登录用户信息。
     */
    @Autowired(required = false)
    private DefaultSecurityContext securityContext;

    /**
     * 插入操作时自动填充审计字段。
     *
     * <p>在实体首次持久化时，自动填充以下字段：</p>
     * <ul>
     *   <li>{@code createTime} - 当前时间</li>
     *   <li>{@code updateTime} - 当前时间</li>
     *   <li>{@code createBy} - 当前登录用户</li>
     *   <li>{@code updateBy} - 当前登录用户</li>
     * </ul>
     *
     * @param metaObject MyBatis 元对象，用于访问和修改实体属性
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        String operator = getCurrentOperator();

        log.debug("插入自动填充 - 操作人: {}, 时间: {}", operator, now);

        // 填充创建时间（如果字段已存在值则不覆盖）
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        // 填充更新时间
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        // 填充创建人
        this.strictInsertFill(metaObject, "createBy", String.class, operator);
        // 填充更新人
        this.strictInsertFill(metaObject, "updateBy", String.class, operator);
    }

    /**
     * 更新操作时自动填充审计字段。
     *
     * <p>在实体更新时，自动填充以下字段：</p>
     * <ul>
     *   <li>{@code updateTime} - 当前时间</li>
     *   <li>{@code updateBy} - 当前登录用户</li>
     * </ul>
     *
     * @param metaObject MyBatis 元对象，用于访问和修改实体属性
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        String operator = getCurrentOperator();

        log.debug("更新自动填充 - 操作人: {}, 时间: {}", operator, now);

        // 填充更新时间
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, now);
        // 填充更新人
        this.strictUpdateFill(metaObject, "updateBy", String.class, operator);
    }

    /**
     * 获取当前操作人。
     *
     * <p>优先从安全上下文获取当前登录用户，如果无法获取则返回默认值 "system"。</p>
     *
     * @return 当前操作人标识
     */
    private String getCurrentOperator() {
        try {
            if (securityContext != null) {
                String username = securityContext.getCurrentUserName();
                if (username != null && !username.isEmpty()) {
                    return username;
                }
            }
        } catch (Exception e) {
            log.warn("获取当前用户失败，使用默认操作人: {}", e.getMessage());
        }
        return DEFAULT_OPERATOR;
    }
}