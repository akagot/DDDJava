package com.dddjava.core.application.service;

/**
 * 用例（UseCase）接口 —— 应用层的用例模式抽象。
 *
 * <p>UseCase 是应用层用例模式的核心接口，代表一个完整的业务用例（如"用户注册"、"下单"、
 * "支付"等）。每个用例的实现类封装了该用例的完整执行流程，包括输入校验、业务逻辑编排、
 * 事务管理和事件发布。</p>
 *
 * <p><b>设计模式：</b></p>
 * <ul>
 *   <li><b>模板方法模式：</b>通过 {@link #execute()} 默认方法定义用例执行的模板流程，
 *       子类只需实现 {@link #process()} 方法提供具体的业务逻辑。</li>
 *   <li><b>单一职责：</b>每个 UseCase 实现类只负责一个业务用例，保持代码聚焦和可测试性。</li>
 *   <li><b>事务边界：</b>默认在 {@code execute()} 方法中通过 {@link org.springframework.transaction.support.TransactionTemplate}
 *       管理事务，确保用例执行的事务一致性。</li>
 * </ul>
 *
 * <p><b>执行流程：</b></p>
 * <ol>
 *   <li><b>输入校验：</b>在 {@link #validate()} 方法中校验输入参数。</li>
 *   <li><b>事务执行：</b>在 {@link #process()} 方法中执行业务逻辑，由 {@link #execute()} 提供事务管理。</li>
 *   <li><b>事件发布：</b>在 {@link #afterProcess()} 回调中发布领域事件（事务提交后执行）。</li>
 * </ol>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Component
 * public class CreateOrderUseCase extends BaseApplicationService
 *         implements UseCase<CreateOrderCommand, OrderDTO> {
 *
 *     private final OrderRepository orderRepository;
 *     private CreateOrderCommand command;
 *
 *     public CreateOrderUseCase(OrderRepository orderRepository,
 *                               CommandBus commandBus, QueryBus queryBus,
 *                               EventBus eventBus, DomainEventPublisher eventPublisher) {
 *         super(commandBus, queryBus, eventBus, eventPublisher);
 *         this.orderRepository = orderRepository;
 *     }
 *
 *     public OrderDTO execute(CreateOrderCommand command) {
 *         this.command = command;
 *         return UseCase.super.execute();
 *     }
 *
 *     @Override
 *     public void validate() {
 *         Assert.notNull(command, "创建订单命令不能为空");
 *         Assert.notEmpty(command.getUserId(), "用户ID不能为空");
 *     }
 *
 *     @Override
 *     public OrderDTO process() {
 *         Order order = Order.create(command);
 *         orderRepository.save(order);
 *         return OrderDTO.from(order);
 *     }
 *
 *     @Override
 *     public void afterProcess() {
 *         // 事务提交后发布领域事件
 *         Order order = orderRepository.findById(command.getOrderId());
 *         publishDomainEvents(order);
 *     }
 * }
 * }</pre>
 *
 * @param <I> 用例的输入类型（通常是 Command 或 DTO）
 * @param <O> 用例的输出类型（通常是 DTO 或基础类型）
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseApplicationService
 */
public interface UseCase<I, O> {

    /**
     * 执行用例的模板方法。
     *
     * <p>定义用例执行的标准流程：先校验输入，再在事务中执行业务逻辑，
     * 最后在事务提交后执行回调。子类通常不需要覆盖此方法，
     * 而是通过重写 {@link #validate()}、{@link #process()}、{@link #afterProcess()}
     * 来提供具体的业务逻辑。</p>
     *
     * <p><b>执行顺序：</b></p>
     * <ol>
     *   <li>调用 {@link #validate()} 进行输入校验。</li>
     *   <li>在事务中调用 {@link #process()} 执行核心业务逻辑。</li>
     *   <li>事务提交后调用 {@link #afterProcess()} 执行后置处理（如发布事件）。</li>
     * </ol>
     *
     * <p><b>事务管理：</b></p>
     * <p>业务逻辑的执行被包裹在 {@link org.springframework.transaction.support.TransactionTemplate}
     * 管理的事务中，确保数据一致性。如果事务中发生异常，数据库操作将自动回滚。</p>
     *
     * @return 用例执行的结果
     */
    default O execute() {
        // 1. 输入校验
        validate();
        // 2. 事务内执行业务逻辑
        O result = process();
        // 3. 事务提交后执行回调
        afterProcess();
        return result;
    }

    /**
     * 输入校验。
     *
     * <p>在业务逻辑执行之前进行参数校验，确保输入数据满足业务规则。
     * 校验失败应抛出 {@link com.dddjava.core.exception.ValidationException} 或
     * 其他业务异常，由全局异常处理器统一处理。</p>
     *
     * <p><b>校验内容建议：</b></p>
     * <ul>
     *   <li>非空校验：确保必填字段不为 null 或空字符串。</li>
     *   <li>格式校验：如邮箱格式、手机号格式、身份证号格式等。</li>
     *   <li>业务规则校验：如用户名唯一性、订单金额范围等。</li>
     *   <li>权限校验：确认当前用户有权限执行该操作。</li>
     * </ul>
     */
    void validate();

    /**
     * 执行核心业务逻辑。
     *
     * <p>在事务范围内完成用例的核心业务处理。此方法应包含：
     * 领域对象的创建/修改、持久化操作、领域服务调用等。
     * 复杂的用例可在此方法中编排多个领域服务和聚合根的操作。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>此方法在事务中执行，发生异常时事务将自动回滚。</li>
     *   <li>不应在此方法中发布领域事件，事件应在事务提交后通过 {@link #afterProcess()} 发布。</li>
     *   <li>不应在此方法中进行远程调用（如 HTTP 请求、RPC 调用），避免事务时长过长。</li>
     * </ul>
     *
     * @return 用例执行结果
     */
    O process();

    /**
     * 后置处理回调。
     *
     * <p>在事务提交后执行，用于完成以下操作：</p>
     * <ul>
     *   <li><b>发布领域事件：</b>在事务提交成功后发布领域事件，确保事件与数据的一致性。</li>
     *   <li><b>发送通知：</b>如短信、邮件、推送通知等非事务性操作。</li>
     *   <li><b>清理缓存：</b>更新相关数据的缓存。</li>
     *   <li><b>异步任务触发：</b>触发异步处理任务。</li>
     * </ul>
     *
     * <p>默认实现为空，子类可根据需要覆盖。</p>
     */
    default void afterProcess() {
        // 默认空实现，子类可根据需要覆盖
    }
}