package com.dddjava.core.domain.repository;

import com.dddjava.core.domain.model.AggregateRoot;
import com.dddjava.core.specification.Specification;

import java.util.List;
import java.util.Optional;

/**
 * 基于规约（Specification）的查询仓储接口。
 *
 * <p>SpecificationRepository 在 {@link BaseRepository} 的基础上扩展了「按规约查询」能力，
 * 允许调用方以<b>声明式</b>的方式表达查询条件（业务规则），由仓储实现负责将规约翻译为
 * 底层持久化框架的查询条件（如 MyBatis-Plus 的 QueryWrapper、JPA 的 Predicate）。
 * 这样领域层的业务规则可被复用于「校验」与「查询」两个场景，避免规则散落。</p>
 *
 * <p><b>设计动机：</b></p>
 * <ul>
 *   <li><b>规则复用：</b>同一规约既可用于 {@link Specification#isSatisfiedBy(Object)} 内存校验，
 *       也可作为查询条件交给仓储，实现「规则一处定义、多处使用」。</li>
 *   <li><b>查询语义化：</b>调用方传入的是<b>业务规则对象</b>而非 SQL 片段，更贴近领域语言。</li>
 *   <li><b>解耦持久化：</b>领域层只依赖规约接口，不感知具体的查询框架。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 1. 定义规约
 * Specification<Order> pendingVipOrders = new PendingStatusSpec().and(new VipUserSpec());
 *
 * // 2. 通过仓储按规约查询
 * List<Order> orders = orderRepository.findBySpecification(pendingVipOrders);
 * long count = orderRepository.countBySpecification(pendingVipOrders);
 *
 * // 3. 查询满足规约的第一条
 * Optional<Order> first = orderRepository.findOneBySpecification(pendingVipOrders);
 * }</pre>
 *
 * @param <T>  聚合根类型
 * @param <ID> 聚合根标识类型
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseRepository
 * @see Specification
 */
public interface SpecificationRepository<T extends AggregateRoot, ID> extends BaseRepository<T, ID> {

    /**
     * 查询所有满足指定规约的聚合根。
     *
     * @param specification 查询规约，不能为 {@code null}
     * @return 满足规约的聚合根列表，无匹配时返回空列表
     */
    List<T> findBySpecification(Specification<T> specification);

    /**
     * 统计满足指定规约的聚合根数量。
     *
     * @param specification 查询规约，不能为 {@code null}
     * @return 满足规约的记录数
     */
    long countBySpecification(Specification<T> specification);

    /**
     * 查询满足指定规约的第一条聚合根。
     *
     * <p>适用于规约预期至多匹配一条记录的场景（如按业务单号查询）。
     * 若匹配多条，返回第一条（具体顺序由底层实现决定）。</p>
     *
     * @param specification 查询规约，不能为 {@code null}
     * @return 包含聚合根的 Optional，无匹配时返回 {@link Optional#empty()}
     */
    Optional<T> findOneBySpecification(Specification<T> specification);
}
