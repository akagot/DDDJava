package com.dddjava.core.application.service;

import com.dddjava.core.exception.BusinessException;
import com.dddjava.core.exception.ErrorCode;
import com.dddjava.core.exception.SysException;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/**
 * 用例执行器（UseCaseExecutor）抽象基类。
 *
 * <p>UseCaseExecutor 封装了用例执行过程中<b>日志、异常、事务</b>的统一处理逻辑，
 * 采用模板方法 + AOP 思想，将横切关注点从业务代码中剥离。应用服务通过继承本类并调用
 * {@link #execute(String, Supplier)} 方法执行业务逻辑，即可自动获得：</p>
 *
 * <ul>
 *   <li><b>统一日志：</b>自动记录方法入口、出口、执行耗时，便于问题排查与性能分析。</li>
 *   <li><b>统一异常：</b>业务异常以 WARN 记录并原样抛出；系统异常以 ERROR 记录并包装为
 *       {@link SysException}，避免技术堆栈泄漏到领域层。</li>
 *   <li><b>统一事务：</b>通过 {@link TransactionTemplate} 管理事务边界，异常时自动回滚。</li>
 * </ul>
 *
 * <p><b>AOP 模式说明：</b></p>
 *
 * <p>横切关注点（日志、事务、异常处理）若散落在每个用例中，会造成大量重复代码且难以维护。
 * 解决此问题有两种主流方式：</p>
 * <ul>
 *   <li><b>注解 + AOP 切面</b>（如 {@code @Transactional}、{@code @CatchAndLog}）：
 *       声明式，无侵入，但行为由切面决定，调试时控制流不够直观。</li>
 *   <li><b>模板方法基类</b>（本类采用）：通过基类提供统一的执行骨架，子类填充业务逻辑，
 *       控制流清晰、易于调试，且不依赖 AOP 织入。</li>
 * </ul>
 * <p>本类选择模板方法模式，使执行流程对开发者可见可控；同时与 {@code @CatchAndLog} 注解切面
 * 互补——前者用于需要显式事务边界的用例编排，后者用于方法级的轻量日志捕获。</p>
 *
 * <p><b>执行流程：</b></p>
 * <ol>
 *   <li>记录用例入口日志（描述 + 开始执行）。</li>
 *   <li>在 {@link TransactionTemplate} 管理的事务中执行业务逻辑。</li>
 *   <li>执行成功：记录出口日志（耗时），返回结果。</li>
 *   <li>抛出 {@link BusinessException}：以 WARN 级别记录，原样抛出（事务自动回滚）。</li>
 *   <li>抛出其他异常：以 ERROR 级别记录堆栈，包装为 {@link SysException} 抛出（事务自动回滚）。</li>
 * </ol>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * {@literal @}ApplicationService
 * public class OrderApplicationService extends UseCaseExecutor {
 *
 *     private final OrderRepository orderRepository;
 *
 *     public OrderApplicationService(OrderRepository orderRepository,
 *                                    CommandBus commandBus, QueryBus queryBus,
 *                                    EventBus eventBus, DomainEventPublisher eventPublisher,
 *                                    TransactionTemplate transactionTemplate) {
 *         super(commandBus, queryBus, eventBus, eventPublisher, transactionTemplate);
 *         this.orderRepository = orderRepository;
 *     }
 *
 *     public OrderDTO createOrder(CreateOrderCommand command) {
 *         return execute("创建订单", () -> {
 *             Order order = Order.create(command);
 *             orderRepository.save(order);
 *             publishDomainEvents(order);
 *             return OrderDTO.from(order);
 *         });
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseApplicationService
 * @see UseCase
 * @see SysException
 * @see TransactionTemplate
 */
public abstract class UseCaseExecutor extends BaseApplicationService {

    /**
     * 事务模板，用于管理用例的事务边界。
     *
     * <p>可为 {@code null}：当运行环境未配置事务管理器时，用例将在无事务状态下执行
     * （仅失去事务回滚能力，日志与异常处理仍生效）。</p>
     */
    protected final TransactionTemplate transactionTemplate;

    /**
     * 构造用例执行器。
     *
     * @param commandBus         CQRS 命令总线
     * @param queryBus           CQRS 查询总线
     * @param eventBus           事件总线
     * @param eventPublisher     领域事件发布器
     * @param transactionTemplate 事务模板，可为 {@code null}
     */
    protected UseCaseExecutor(com.dddjava.core.application.command.CommandBus commandBus,
                              com.dddjava.core.application.query.QueryBus queryBus,
                              com.dddjava.core.application.event.EventBus eventBus,
                              com.dddjava.core.event.DomainEventPublisher eventPublisher,
                              TransactionTemplate transactionTemplate) {
        super(commandBus, queryBus, eventBus, eventPublisher);
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * 在统一日志、异常、事务管理下执行用例。
     *
     * <p>这是本类的核心模板方法，封装了横切关注点。调用方只需传入用例描述与业务逻辑
     * （{@link Supplier}），即可获得统一的日志、异常处理与事务管理。</p>
     *
     * @param description 用例描述，用于日志标识，如 "创建订单"
     * @param action      业务逻辑，无参返回结果的 Supplier
     * @param <R>         返回值类型
     * @return 业务逻辑的返回值
     * @throws BusinessException 业务异常，原样抛出
     * @throws SysException      其他异常被包装为系统异常抛出
     */
    protected <R> R execute(String description, Supplier<R> action) {
        long startTime = System.currentTimeMillis();
        log.info("===> 开始执行用例: {}", description);
        try {
            R result = doInTransaction(action);
            long elapsed = System.currentTimeMillis() - startTime;
            log.info("<=== 用例执行完成: {}, 耗时: {}ms", description, elapsed);
            return result;
        } catch (BusinessException e) {
            // 业务异常：WARN 级别记录，原样抛出
            long elapsed = System.currentTimeMillis() - startTime;
            log.warn("<=== 用例业务异常: {}, 耗时: {}ms, code={}, msg={}",
                    description, elapsed, e.getCode(), e.getMessage());
            throw e;
        } catch (Throwable e) {
            // 系统异常：ERROR 级别记录堆栈，包装为 SysException
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("<=== 用例系统异常: {}, 耗时: {}ms", description, elapsed, e);
            if (e instanceof SysException) {
                throw (SysException) e;
            }
            throw new SysException(ErrorCode.INTERNAL_ERROR, "用例执行失败: " + description, e);
        }
    }

    /**
     * 在事务中执行业务逻辑。
     *
     * <p>若配置了 {@link TransactionTemplate}，则在事务中执行；否则直接执行。
     * 事务中抛出任何异常都会触发回滚。</p>
     *
     * @param action 业务逻辑
     * @param <R>    返回值类型
     * @return 业务逻辑的返回值
     */
    private <R> R doInTransaction(Supplier<R> action) {
        if (transactionTemplate == null) {
            return action.get();
        }
        return transactionTemplate.execute(status -> action.get());
    }

    /**
     * 在统一日志、异常、事务管理下执行无返回值的用例。
     *
     * @param description 用例描述
     * @param action      无返回值的业务逻辑
     */
    protected void execute(String description, Runnable action) {
        execute(description, () -> {
            action.run();
            return null;
        });
    }
}
