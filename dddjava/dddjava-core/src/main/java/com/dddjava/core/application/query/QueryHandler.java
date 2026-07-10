package com.dddjava.core.application.query;

import com.dddjava.core.base.BaseQuery;

/**
 * CQRS 查询处理器（QueryHandler）泛型接口。
 *
 * <p>在 CQRS（命令查询职责分离）架构中，QueryHandler 负责处理特定的查询请求。
 * 与 CommandHandler 不同，QueryHandler 只读取数据，不修改系统状态。
 * 查询处理器通常直接调用数据访问层（DAO/Repository）或通过专门的读模型获取数据。</p>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>读写分离：</b>查询操作不涉及写事务，可以绕过领域模型直接访问数据库读库或缓存。</li>
 *   <li><b>性能优化：</b>查询处理器可以针对特定的查询场景进行 SQL 优化、缓存策略配置等。</li>
 *   <li><b>泛型约束：</b>通过泛型参数明确声明可处理的查询类型和返回值类型，编译期类型安全。</li>
 *   <li><b>Spring 集成：</b>使用 {@link org.springframework.stereotype.Component} 注解标记，
 *       自动注册为 Spring Bean，由 QueryBus 通过应用上下文自动发现和调用。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Component
 * public class UserQueryHandler implements QueryHandler<UserQuery, PageResult<UserDTO>> {
 *
 *     private final UserReadRepository userReadRepository;
 *
 *     public UserQueryHandler(UserReadRepository userReadRepository) {
 *         this.userReadRepository = userReadRepository;
 *     }
 *
 *     @Override
 *     public PageResult<UserDTO> handle(UserQuery query) {
 *         // 直接从读库查询，不经过领域模型
 *         return userReadRepository.findByCondition(query);
 *     }
 * }
 * }</pre>
 *
 * @param <Q> 查询类型，必须继承 {@link BaseQuery}
 * @param <R> 查询返回的结果类型
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseQuery
 * @see QueryBus
 */
public interface QueryHandler<Q extends BaseQuery, R> {

    /**
     * 处理指定的查询请求。
     *
     * <p>执行查询逻辑，从数据源（数据库、缓存、搜索引擎等）中检索数据并返回。
     * 查询操作是只读的，不应修改任何系统状态。</p>
     *
     * <p><b>实现注意事项：</b></p>
     * <ul>
     *   <li>查询操作建议在只读事务（{@code @Transactional(readOnly = true)}）中执行，
     *       或将事务传播级别设置为 {@code SUPPORTS}。</li>
     *   <li>可结合缓存策略（如 Redis、Caffeine）减少数据库查询压力。</li>
     *   <li>分页查询应使用 {@link com.dddjava.core.base.PageResult} 统一封装分页信息。</li>
     *   <li>复杂查询可考虑使用专门的查询模型（Query Model）或 CQRS 的读模型。</li>
     * </ul>
     *
     * @param query 要处理的查询对象，不能为 {@code null}
     * @return 查询结果
     */
    R handle(Q query);
}