package com.dddjava.core.application.query;

import com.dddjava.core.base.BaseQuery;

/**
 * CQRS 查询总线（QueryBus）接口。
 *
 * <p>QueryBus 是 CQRS 架构中查询分发的核心组件，负责将查询请求路由到对应的
 * {@link QueryHandler} 执行。调用方只需将查询对象提交给查询总线，无需关心
 * 具体的处理器实现，实现了查询的发送者与处理者之间的解耦。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>查询路由：</b>根据查询类型自动查找匹配的 {@link QueryHandler}，并将查询派发到对应的处理器。</li>
 *   <li><b>类型安全：</b>通过泛型确保查询与处理器的类型匹配，编译期即可发现类型错误。</li>
 *   <li><b>读写分离：</b>查询总线仅处理查询操作，与命令总线明确分离，体现 CQRS 的读写分离思想。</li>
 *   <li><b>扩展点：</b>可在查询分派前后插入拦截器（如缓存、日志、性能监控等）。</li>
 * </ul>
 *
 * <p><b>与 CommandBus 的区别：</b></p>
 * <ul>
 *   <li><b>CommandBus：</b>处理命令（写操作），涉及事务和领域模型，修改系统状态。</li>
 *   <li><b>QueryBus：</b>处理查询（读操作），不涉及事务，不修改系统状态，可直接访问数据层。</li>
 * </ul>
 *
 * <p><b>实现原理：</b></p>
 * <p>默认实现通过 Spring 的 {@link org.springframework.context.ApplicationContext} 查找所有
 * 实现了 {@link QueryHandler} 接口的 Bean，利用泛型类型信息匹配查询类型与处理器。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @RestController
 * public class UserController {
 *
 *     private final QueryBus queryBus;
 *
 *     public UserController(QueryBus queryBus) {
 *         this.queryBus = queryBus;
 *     }
 *
 *     @GetMapping("/users")
 *     public R<PageResult<UserDTO>> listUsers(UserQuery query) {
 *         PageResult<UserDTO> result = queryBus.dispatch(query);
 *         return R.ok(result);
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see QueryHandler
 * @see BaseQuery
 */
public interface QueryBus {

    /**
     * 分发（派发）查询到对应的处理器执行。
     *
     * <p>根据查询的实际类型，在 Spring 容器中查找匹配的 {@link QueryHandler} Bean，
     * 并调用其 {@link QueryHandler#handle(BaseQuery)} 方法执行查询。
     * 如果找不到匹配的处理器，将抛出异常。</p>
     *
     * <p><b>查找流程：</b></p>
     * <ol>
     *   <li>获取查询对象的实际类型（运行时类型）。</li>
     *   <li>在 Spring 容器中查找所有 {@link QueryHandler} 的实现 Bean。</li>
     *   <li>通过 {@link org.springframework.core.ResolvableType} 解析每个 Handler 的泛型参数，
     *       匹配查询类型。</li>
     *   <li>如果找到唯一匹配的 Handler，调用其 {@code handle} 方法。</li>
     *   <li>如果找到多个匹配的 Handler，抛出 {@code IllegalStateException}。</li>
     *   <li>如果未找到匹配的 Handler，抛出 {@code IllegalStateException}。</li>
     * </ol>
     *
     * @param <R>   查询返回的结果类型
     * @param query 要分发的查询对象，不能为 {@code null}
     * @return 查询处理器返回的结果
     * @throws IllegalArgumentException 如果 query 为 {@code null}
     * @throws IllegalStateException    如果找不到匹配的处理器，或找到多个匹配的处理器
     */
    <R> R dispatch(BaseQuery query);
}