package com.dddjava.example.order.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dddjava.example.order.domain.model.Order;
import com.dddjava.example.order.domain.model.OrderNo;
import com.dddjava.example.order.domain.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 订单仓储实现（OrderRepositoryImpl）。
 *
 * <p>OrderRepositoryImpl 是 {@link OrderRepository} 接口的 MyBatis-Plus 实现，
 * 位于基础设施层。它将领域层的仓储接口与 MyBatis-Plus 持久化技术进行适配，
 * 实现了端口-适配器架构中的适配器（Adapter）角色。</p>
 *
 * <p><b>端口-适配器架构：</b></p>
 * <ul>
 *   <li><b>端口（OrderRepository）：</b>定义在领域层，声明领域层需要的持久化能力。</li>
 *   <li><b>适配器（本类）：</b>位于基础设施层，使用 MyBatis-Plus 实现端口。</li>
 * </ul>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>单一职责：</b>本类仅负责持久化操作，不包含任何业务逻辑。</li>
 *   <li><b>依赖倒置：</b>领域层定义接口，基础设施层实现接口，领域层不依赖基础设施层。</li>
 *   <li><b>技术隔离：</b>更换持久化技术（如切换到 JPA）只需修改本类，领域层不受影响。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see OrderRepository
 * @see OrderMapper
 */
@Repository
public class OrderRepositoryImpl implements OrderRepository {

    private static final Logger log = LoggerFactory.getLogger(OrderRepositoryImpl.class);

    /**
     * MyBatis-Plus 订单 Mapper。
     */
    private final OrderMapper orderMapper;

    /**
     * 构造订单仓储实现。
     *
     * @param orderMapper MyBatis-Plus 订单 Mapper
     */
    public OrderRepositoryImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    /**
     * 保存订单聚合根（新增或更新）。
     *
     * <p>如果订单 ID 为 null，则执行新增操作（INSERT）；
     * 如果订单 ID 不为 null，则执行更新操作（UPDATE）。</p>
     *
     * @param order 要保存的订单聚合根，不能为 {@code null}
     * @return 保存后的订单聚合根（包含生成的 ID 等字段）
     */
    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            orderMapper.insert(order);
            log.debug("订单仓储 - 新增订单: orderId={}, orderNo={}", order.getId(), order.getOrderNo());
        } else {
            orderMapper.updateById(order);
            log.debug("订单仓储 - 更新订单: orderId={}, orderNo={}", order.getId(), order.getOrderNo());
        }
        return order;
    }

    /**
     * 根据 ID 查找订单。
     *
     * @param id 订单 ID，不能为 {@code null}
     * @return 包含订单的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    @Override
    public Optional<Order> findById(Long id) {
        Order order = orderMapper.selectById(id);
        return Optional.ofNullable(order);
    }

    /**
     * 查找所有订单。
     *
     * @return 订单列表，如果没有数据则返回空列表
     */
    @Override
    public List<Order> findAll() {
        return orderMapper.selectList(null);
    }

    /**
     * 根据 ID 删除订单。
     *
     * @param id 订单 ID，不能为 {@code null}
     */
    @Override
    public void deleteById(Long id) {
        orderMapper.deleteById(id);
        log.debug("订单仓储 - 删除订单: orderId={}", id);
    }

    /**
     * 判断指定 ID 的订单是否存在。
     *
     * @param id 订单 ID，不能为 {@code null}
     * @return {@code true} 如果订单存在，否则 {@code false}
     */
    @Override
    public boolean existsById(Long id) {
        return orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getId, id)
        ) > 0;
    }

    /**
     * 根据订单编号查找订单。
     *
     * <p>订单编号（{@link OrderNo}）是面向业务的唯一标识。
     * 此方法将强类型 OrderNo 转换为底层 String 值进行查询。</p>
     *
     * @param orderNo 订单编号，不能为 {@code null}
     * @return 包含订单的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    @Override
    public Optional<Order> findByOrderNo(OrderNo orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        return Optional.ofNullable(order);
    }
}
