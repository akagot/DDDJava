package com.dddjava.example.order.domain.repository;

import com.dddjava.core.domain.repository.BaseRepository;
import com.dddjava.example.order.domain.model.Order;
import com.dddjava.example.order.domain.model.OrderNo;

import java.util.Optional;

/**
 * 订单仓储接口（OrderRepository）。
 *
 * <p>订单仓储是领域层定义的输出端口（Driven Port），定义了领域层对订单聚合根
 * 持久化操作的需求。基础设施层负责提供具体的持久化实现（如 MyBatis-Plus）。</p>
 *
 * <p><b>端口-适配器模式：</b></p>
 * <ul>
 *   <li><b>端口（本接口）：</b>定义在领域层，声明领域层需要的持久化能力。</li>
 *   <li><b>适配器（OrderRepositoryImpl）：</b>位于基础设施层，使用 MyBatis-Plus 实现持久化。</li>
 * </ul>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>面向聚合根：</b>只操作 Order 聚合根，不直接操作聚合内的实体。</li>
 *   <li><b>领域语言：</b>方法命名使用领域术语，如 {@code findByOrderNo} 而非 {@code selectByOrderNo}。</li>
 *   <li><b>技术无关：</b>不依赖任何持久化框架，便于切换底层实现。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseRepository
 * @see Order
 * @see OrderNo
 */
public interface OrderRepository extends BaseRepository<Order, Long> {

    /**
     * 根据订单编号查找订单。
     *
     * <p>订单编号（{@link OrderNo}）是面向业务的唯一标识，用于对外展示和查询。
     * 此方法将强类型 OrderNo 转换为底层 String 值进行查询。</p>
     *
     * @param orderNo 订单编号，不能为 {@code null}
     * @return 包含订单的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    Optional<Order> findByOrderNo(OrderNo orderNo);
}
