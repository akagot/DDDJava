package com.dddjava.core.domain.repository;

import java.util.List;
import java.util.Optional;

/**
 * DDD 仓储（Repository）基础接口。
 *
 * <p>仓储是领域驱动设计中连接领域层与基础设施层的桥梁。它提供了
 * 对聚合根的持久化操作接口，将领域模型与具体的持久化技术（如 JPA、MyBatis）解耦。</p>
 *
 * <p><b>端口-适配器模式：</b></p>
 * <ul>
 *   <li><b>端口：</b>BaseRepository 定义在领域层，作为领域层需要的持久化能力抽象。</li>
 *   <li><b>适配器：</b>具体的仓储实现（如 JpaRepository 的实现类）位于基础设施层，负责适配具体的持久化技术。</li>
 * </ul>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>面向聚合根：</b>仓储只操作聚合根，不直接操作聚合内的实体和值对象。</li>
 *   <li><b>领域友好：</b>方法命名使用领域语言，如 {@code findById} 而非 {@code selectById}。</li>
 *   <li><b>技术无关：</b>接口不依赖任何具体的持久化框架，便于切换底层实现。</li>
 *   <li><b>最小化接口：</b>只提供必要的 CRUD 操作，复杂的查询逻辑应通过 Specification 或自定义方法实现。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 领域层定义仓储接口
 * public interface OrderRepository extends BaseRepository<Order, Long> {
 *     List<Order> findByUserId(Long userId);
 *     List<Order> findByStatus(OrderStatus status);
 * }
 *
 * // 基础设施层实现仓储接口
 * @Repository
 * public class OrderRepositoryImpl implements OrderRepository {
 *     // 使用 JPA、MyBatis 等持久化技术实现
 * }
 * }</pre>
 *
 * @param <T> 聚合根类型
 * @param <ID> 聚合根标识类型
 * @author DDDJava Team
 * @since 1.0.0
 * @see com.dddjava.core.domain.model.AggregateRoot
 */
public interface BaseRepository<T, ID> {

    /**
     * 保存聚合根。
     *
     * <p>新增或更新聚合根。如果聚合根已存在标识（ID不为空），则执行更新操作；
     * 如果聚合根不存在标识，则执行新增操作。</p>
     *
     * @param entity 要保存的聚合根，不能为 {@code null}
     * @return 保存后的聚合根（包含生成的ID等字段）
     */
    T save(T entity);

    /**
     * 根据标识查找聚合根。
     *
     * <p>通过聚合根的唯一标识查找对应的聚合根实例。
     * 如果找不到，返回空 Optional。</p>
     *
     * @param id 聚合根唯一标识，不能为 {@code null}
     * @return 包含聚合根的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    Optional<T> findById(ID id);

    /**
     * 查找所有聚合根。
     *
     * <p>返回系统中所有该类型的聚合根列表。
     * 注意：数据量较大时应使用分页查询，避免内存溢出。</p>
     *
     * @return 聚合根列表，如果没有数据则返回空列表
     */
    List<T> findAll();

    /**
     * 根据标识删除聚合根。
     *
     * <p>删除指定标识的聚合根。如果启用了逻辑删除，
     * 则实际执行的是软删除操作（标记为已删除），而非物理删除。</p>
     *
     * @param id 聚合根唯一标识，不能为 {@code null}
     */
    void deleteById(ID id);

    /**
     * 判断指定标识的聚合根是否存在。
     *
     * <p>用于快速检查聚合根是否存在，无需加载完整的聚合根数据。</p>
     *
     * @param id 聚合根唯一标识，不能为 {@code null}
     * @return {@code true} 如果聚合根存在，否则 {@code false}
     */
    boolean existsById(ID id);
}