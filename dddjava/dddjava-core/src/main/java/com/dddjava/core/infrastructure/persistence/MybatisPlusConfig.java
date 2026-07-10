package com.dddjava.core.infrastructure.persistence;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置类。
 *
 * <p>本配置类负责注册 MyBatis-Plus 的核心插件，包括：</p>
 * <ul>
 *   <li><b>分页插件：</b>支持物理分页，自动处理不同数据库方言。</li>
 *   <li><b>乐观锁插件：</b>通过 {@code version} 字段实现并发控制。</li>
 *   <li><b>防全表更新/删除插件：</b>阻止无 WHERE 条件的全表更新或删除操作。</li>
 *   <li><b>自动填充处理器：</b>配合 {@link MyMetaObjectHandler} 实现审计字段自动填充。</li>
 * </ul>
 *
 * <p><b>启用的插件列表：</b></p>
 * <table>
 *   <tr><th>插件名称</th><th>功能</th></tr>
 *   <tr><td>PaginationInnerInterceptor</td><td>分页插件，支持 MySQL、PostgreSQL 等多种数据库</td></tr>
 *   <tr><td>OptimisticLockerInnerInterceptor</td><td>乐观锁插件，基于 version 字段实现并发控制</td></tr>
 *   <tr><td>BlockAttackInnerInterceptor</td><td>阻止全表更新/删除，防止误操作导致数据丢失</td></tr>
 * </table>
 *
 * <p><b>使用方式：</b></p>
 * <p>此配置类仅在类路径中存在 MyBatis-Plus 依赖时生效。
 * 配置完成后，以下功能自动启用：</p>
 * <ul>
 *   <li>分页查询：使用 {@code Page<T>} 对象即可实现分页。</li>
 *   <li>乐观锁：实体类中包含 {@code @Version} 注解的字段自动启用乐观锁。</li>
 *   <li>防全表操作：无 WHERE 条件的 UPDATE/DELETE 操作将被拦截。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see MyMetaObjectHandler
 * @see PaginationInnerInterceptor
 * @see OptimisticLockerInnerInterceptor
 * @see BlockAttackInnerInterceptor
 */
@Configuration
@ConditionalOnClass(com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor.class)
public class MybatisPlusConfig {

    /**
     * 注册 MyBatis-Plus 拦截器链。
     *
     * <p>按顺序注册以下拦截器：</p>
     * <ol>
     *   <li><b>分页拦截器：</b>默认使用 MySQL 数据库类型。如需使用其他数据库，
     *       请修改 {@link DbType} 参数。</li>
     *   <li><b>乐观锁拦截器：</b>自动检测实体类中带有 {@code @Version} 注解的字段，
     *       更新时自动进行版本号比对。</li>
     *   <li><b>防全表操作拦截器：</b>拦截无 WHERE 条件的全表 UPDATE 和 DELETE 操作，
     *       防止误操作导致数据丢失。</li>
     * </ol>
     *
     * @return 配置完成的 MybatisPlusInterceptor 实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // ==================== 1. 分页插件 ====================
        // 配置 MySQL 数据库方言，其他数据库请修改 DbType 参数
        // 可选参数：
        //   - overflow: true 表示超过总页数后回到首页（默认 false）
        //   - maxLimit: 单页最大限制（默认 500）
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        // 设置最大单页限制为 1000 条，防止一次性查询过多数据
        paginationInterceptor.setMaxLimit(1000L);
        // 设置溢出处理：当请求页码超过总页数时，返回首页数据
        paginationInterceptor.setOverflow(true);
        interceptor.addInnerInterceptor(paginationInterceptor);

        // ==================== 2. 乐观锁插件 ====================
        // 自动检测实体类中带有 @Version 注解的字段
        // 更新时 WHERE 条件会自动加入 version 比对，UPDATE 后 version 自动 +1
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

        // ==================== 3. 防全表更新/删除插件 ====================
        // 拦截无 WHERE 条件的全表 UPDATE 和 DELETE 操作
        // 防止误操作（如忘记加 WHERE 条件）导致数据全部丢失
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());

        return interceptor;
    }
}