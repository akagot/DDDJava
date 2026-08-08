package com.dddjava.core.infrastructure.query;

import com.dddjava.core.base.BaseQuery;
import com.dddjava.core.cache.CacheService;
import com.dddjava.core.application.query.QueryBus;
import com.dddjava.core.application.query.QueryHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Spring 查询总线实现。
 *
 * <p>基于 Spring 的 {@link ApplicationContext} 实现 {@link QueryBus} 接口。
 * 在应用启动时自动扫描所有 {@link QueryHandler} Bean，建立查询类型到
 * 处理器的映射关系，支持查询结果缓存。</p>
 *
 * <p><b>核心特性：</b></p>
 * <ul>
 *   <li><b>查询路由：</b>根据查询类型自动匹配对应的处理器，与命令总线原理相同。</li>
 *   <li><b>缓存支持：</b>可选地集成 {@link CacheService}，对查询结果进行缓存。</li>
 *   <li><b>处理器发现：</b>通过反射解析泛型参数，自动建立映射关系。</li>
 * </ul>
 *
 * <p><b>与命令总线的区别：</b></p>
 * <ul>
 *   <li><b>命令总线：</b>处理修改操作，不返回结果（void）。</li>
 *   <li><b>查询总线：</b>处理读取操作，返回查询结果（泛型 R）。</li>
 *   <li><b>缓存：</b>查询总线支持结果缓存，命令总线不支持。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 定义处理器
 * @Component
 * public class UserQueryHandler implements QueryHandler<UserQuery, PageResult<UserDTO>> {
 *     @Override
 *     public PageResult<UserDTO> handle(UserQuery query) {
 *         return userReadRepository.findByPage(query);
 *     }
 * }
 *
 * // 使用查询总线
 * private final QueryBus queryBus;
 * PageResult<UserDTO> result = queryBus.dispatch(new UserQuery());
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see QueryBus
 * @see QueryHandler
 * @see BaseQuery
 * @see CacheService
 */
@Component
public class SpringQueryBusImpl implements QueryBus {

    private static final Logger log = LoggerFactory.getLogger(SpringQueryBusImpl.class);

    /** Spring 应用上下文 */
    private final ApplicationContext applicationContext;

    /**
     * 查询类型到处理器的映射表。
     *
     * <p>Key: 查询类型的 Class 对象
     * Value: 对应的查询处理器实例
     * 使用 ConcurrentHashMap 保证线程安全。</p>
     */
    private final Map<Class<?>, QueryHandler<?, ?>> handlerMap = new ConcurrentHashMap<>();

    /**
     * 缓存服务（可选）。
     *
     * <p>如果 Spring 容器中存在 CacheService Bean，则自动注入，
     * 用于查询结果的缓存。如果不存在，则不启用缓存功能。</p>
     */
    @Autowired(required = false)
    private CacheService cacheService;

    /**
     * 构造 Spring 查询总线实现。
     *
     * @param applicationContext Spring 应用上下文，不能为 {@code null}
     */
    @Autowired
    public SpringQueryBusImpl(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
        initHandlerMap();
    }

    /**
     * 初始化查询处理器映射表。
     *
     * <p>扫描 Spring 容器中所有 {@link QueryHandler} 的实现，
     * 通过反射获取其泛型参数中的查询类型，建立映射关系。</p>
     */
    @SuppressWarnings("unchecked")
    private void initHandlerMap() {
        Map<String, QueryHandler> handlers = applicationContext.getBeansOfType(QueryHandler.class);
        for (Map.Entry<String, QueryHandler> entry : handlers.entrySet()) {
            QueryHandler<?, ?> handler = entry.getValue();
            Class<?> queryType = resolveQueryType(handler.getClass());
            if (queryType != null) {
                handlerMap.put(queryType, handler);
                log.info("注册查询处理器: {} -> {}", queryType.getSimpleName(), entry.getKey());
            }
        }
        log.info("查询总线初始化完成，共注册 {} 个查询处理器", handlerMap.size());
    }

    /**
     * 通过反射解析查询处理器中的查询类型。
     *
     * <p>遍历类的所有泛型接口，找到实现了 {@link QueryHandler} 的接口，
     * 提取其泛型参数中的第一个类型参数（即查询类型）。</p>
     *
     * @param handlerClass 查询处理器类，不能为 {@code null}
     * @return 查询类型，如果无法解析则返回 {@code null}
     */
    private Class<?> resolveQueryType(Class<?> handlerClass) {
        Type[] genericInterfaces = handlerClass.getGenericInterfaces();
        for (Type genericInterface : genericInterfaces) {
            if (genericInterface instanceof ParameterizedType paramType) {
                Type rawType = paramType.getRawType();
                if (rawType == QueryHandler.class) {
                    Type[] typeArgs = paramType.getActualTypeArguments();
                    if (typeArgs.length > 0 && typeArgs[0] instanceof Class<?>) {
                        return (Class<?>) typeArgs[0];
                    }
                }
            }
        }
        Class<?> superclass = handlerClass.getSuperclass();
        if (superclass != null && superclass != Object.class) {
            return resolveQueryType(superclass);
        }
        return null;
    }

    /**
     * 分发查询到对应的处理器。
     *
     * <p>根据查询的运行时类型查找匹配的处理器并执行。
     * 如果配置了缓存服务，优先从缓存中获取结果；缓存未命中时执行查询并缓存结果。</p>
     *
     * @param query 要分发的查询对象，不能为 {@code null}
     * @param <R>   查询结果类型
     * @return 查询结果，可能为 {@code null}
     * @throws IllegalStateException 如果找不到对应的查询处理器
     * @throws IllegalArgumentException 如果 query 为 null
     */
    @Override
    @SuppressWarnings("unchecked")
    public <R> R dispatch(BaseQuery query) {
        if (query == null) {
            throw new IllegalArgumentException("查询不能为 null");
        }
        Class<?> queryType = query.getClass();
        QueryHandler<BaseQuery, R> handler = (QueryHandler<BaseQuery, R>) handlerMap.get(queryType);
        if (handler == null) {
            throw new IllegalStateException("未找到查询处理器: " + queryType.getName());
        }

        // 尝试从缓存中获取结果
        if (cacheService != null) {
            String cacheKey = buildCacheKey(query);
            R cachedResult = cacheService.get(cacheKey, (Class<R>) Object.class);
            if (cachedResult != null) {
                log.debug("查询缓存命中: {}", queryType.getSimpleName());
                return cachedResult;
            }
            // 执行查询并缓存结果
            R result = handler.handle(query);
            if (result != null) {
                cacheService.set(cacheKey, result, 5, TimeUnit.MINUTES);
                log.debug("查询结果已缓存: {}", queryType.getSimpleName());
            }
            return result;
        }

        // 无缓存时直接执行查询
        log.debug("分发查询: {} -> {}", queryType.getSimpleName(), handler.getClass().getSimpleName());
        return handler.handle(query);
    }

    /**
     * 构建查询缓存键。
     *
     * <p>基于查询对象的类名和 toString 方法生成唯一的缓存键。
     * 确保相同查询参数的查询可以命中缓存。</p>
     *
     * @param query 查询对象，不能为 {@code null}
     * @return 缓存键
     */
    private String buildCacheKey(BaseQuery query) {
        return "query:" + query.getClass().getName() + ":" + query.hashCode();
    }
}