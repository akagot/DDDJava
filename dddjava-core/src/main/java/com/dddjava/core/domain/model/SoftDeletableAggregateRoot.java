package com.dddjava.core.domain.model;

import com.dddjava.core.event.DomainEvent;

/**
 * 软删除聚合根（SoftDeletableAggregateRoot）抽象类。
 *
 * <p>SoftDeletableAggregateRoot 继承自 {@link AggregateRoot}，为聚合根提供「软删除」
 * 能力。软删除是一种常见的数据保留策略：执行删除操作时，并不真正从数据库物理移除记录，
 * 而是将其标记为「已删除」（{@code deleted = true}），后续查询自动过滤已删除数据。</p>
 *
 * <p><b>软删除 vs 硬删除的选择：</b></p>
 *
 * <table border="1">
 * <caption>软删除与硬删除对照表</caption>
 * <tr><th>维度</th><th>软删除（Soft Delete）</th><th>硬删除（Hard Delete）</th></tr>
 * <tr><td>实现方式</td><td>标记 deleted=true，数据仍保留在表中</td><td>执行 DELETE，数据从表中物理移除</td></tr>
 * <tr><td>数据恢复</td><td>可恢复，将 deleted 改回 false 即可</td><td>不可恢复（除非有备份）</td></tr>
 * <tr><td>审计合规</td><td>保留历史轨迹，满足审计与合规要求</td><td>历史数据丢失</td></tr>
 * <tr><td>存储成本</td><td>数据持续累积，存储成本随时间增长</td><td>存储占用低</td></tr>
 * <tr><td>查询性能</td><td>需额外 WHERE deleted=0 过滤，索引需包含 deleted 字段</td><td>无需过滤，查询更简洁</td></tr>
 * <tr><td>唯一约束</td><td>需配合 deleted 字段做联合唯一约束，否则删除后无法重建同名记录</td><td>无此问题</td></tr>
 * <tr><td>适用场景</td><td>订单、用户、合同等需要审计/可恢复的核心业务数据</td><td>临时数据、日志、缓存等无需保留的数据</td></tr>
 * </table>
 *
 * <p><b>选型建议：</b></p>
 * <ul>
 *   <li><b>优先软删除：</b>面向用户的核心业务实体（订单、账户、合同），需要审计追溯、
 *       数据恢复能力，或受合规（如 GDPR、等保）要求必须保留历史。</li>
 *   <li><b>采用硬删除：</b>纯技术性数据（验证码、临时令牌、过期缓存、消息日志）、
 *       用户主动要求彻底删除且法律允许的数据（如 GDPR「被遗忘权」场景）。</li>
 *   <li><b>混合策略：</b>对核心实体软删除，对其中无审计价值的子表硬删除；
 *       或软删除后由定时任务在保留期满后归档/物理清理。</li>
 * </ul>
 *
 * <p><b>实现说明：</b></p>
 * <ul>
 *   <li>本类复用 {@link com.dddjava.core.base.BaseEntity} 中已有的 {@code deleted} 字段
 *       （{@code Boolean} 类型，{@code true} 表示已删除），不重复声明。</li>
 *   <li>{@link #softDelete()} 方法将 {@code deleted} 置为 {@code true}，并支持注册
 *       「已删除」领域事件，便于触发级联清理、缓存失效等后续流程。</li>
 *   <li>查询过滤、唯一约束等持久化层细节由具体的仓储实现（如 MyBatis-Plus 逻辑删除插件）
 *       负责，本类只关注领域语义。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Data
 * @EqualsAndHashCode(callSuper = true)
 * public class Order extends SoftDeletableAggregateRoot {
 *     private String orderNo;
 *
 *     // 业务删除入口：封装在聚合根内，保证删除规则的完整性
 *     public void cancel() {
 *         // 1. 业务规则校验
 *         if (status == OrderStatus.COMPLETED) {
 *             throw new BusinessException(ErrorCode.BAD_REQUEST, "已完成订单不可取消");
 *         }
 *         // 2. 执行软删除
 *         softDelete();
 *     }
 * }
 *
 * // 仓储调用后事件会被应用层统一发布
 * order.cancel();
 * orderRepository.save(order);
 * applicationService.publishDomainEvents(order);
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see AggregateRoot
 * @see com.dddjava.core.base.BaseEntity
 */
public abstract class SoftDeletableAggregateRoot extends AggregateRoot {

    private static final long serialVersionUID = 1L;

    /**
     * 判断当前聚合根是否已被软删除。
     *
     * <p>仅当 {@code deleted} 字段为 {@code Boolean.TRUE} 时返回 {@code true}。
     * {@code null} 或 {@code false} 均视为未删除。</p>
     *
     * @return {@code true} 如果已软删除，否则 {@code false}
     */
    public boolean isDeleted() {
        return Boolean.TRUE.equals(getDeleted());
    }

    /**
     * 执行软删除。
     *
     * <p>将聚合根的 {@code deleted} 标记置为 {@code true}，表示该聚合根在业务上已被删除。
     * 数据仍保留在数据库中，但查询时会自动过滤。调用此方法<b>不会</b>触发数据库写操作，
     * 持久化仍需由仓储的 {@code save} 完成。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>建议在聚合根的具体业务方法（如 {@code cancel()}、{@code archive()}）中调用本方法，
     *       而非由应用层直接调用，以保证删除前置业务规则的一致性。</li>
     *   <li>对已删除的聚合根重复调用是幂等的，不会产生副作用。</li>
     * </ul>
     */
    public void softDelete() {
        if (isDeleted()) {
            // 幂等：已删除则直接返回，避免重复注册事件
            return;
        }
        setDeleted(true);
    }

    /**
     * 执行软删除并注册领域事件。
     *
     * <p>在执行软删除的同时，将指定的领域事件注册到聚合根的事件列表中。
     * 事件将在聚合根持久化成功后由应用层统一发布，用于触发级联清理、缓存失效、
     * 通知下游等后续流程。</p>
     *
     * @param event 软删除后需要发布的领域事件，为 {@code null} 时仅执行软删除不注册事件
     */
    public void softDelete(DomainEvent event) {
        softDelete();
        if (event != null) {
            registerEvent(event);
        }
    }
}
