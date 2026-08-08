package com.dddjava.extension;

/**
 * 扩展点执行器（Extension Point Executor）。
 *
 * <p>{@code ExtensionExecutor} 是扩展点机制的运行时入口，负责按 {@link BizScenario 业务场景}
 * 在注册表中定位匹配的扩展实现，并执行调用方传入的逻辑。</p>
 *
 * <p><b>核心能力：</b></p>
 * <ul>
 *   <li>{@link #locate} —— 仅定位扩展实现实例，返回后由调用方自行调用其方法。</li>
 *   <li>{@link #execute} —— 定位扩展实现并通过 {@link Executor} 函数式接口执行，返回执行结果。</li>
 * </ul>
 *
 * <p><b>路由优先级：</b>当传入的业务场景未精确命中时，执行器会按以下顺序逐级回退，
 * 直到找到匹配的扩展实现为止；若所有级别均未命中，则抛出运行时异常：</p>
 * <ol>
 *   <li><b>精确匹配：</b>{@code bizId + useCase + scenario} 三维度完全一致。</li>
 *   <li><b>用例默认：</b>{@code bizId + useCase + DEFAULT}，场景维度回退到默认。</li>
 *   <li><b>业务默认：</b>{@code bizId + DEFAULT + DEFAULT}，用例与场景均回退到默认。</li>
 *   <li><b>全局默认：</b>{@code DEFAULT + DEFAULT + DEFAULT}，兜底默认扩展。</li>
 * </ol>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 方式一：定位后自行调用
 * OrderPriceExt ext = extensionExecutor.locate(OrderPriceExt.class, scenario);
 * BigDecimal price = ext.calculate(order);
 *
 * // 方式二：一次性定位并执行（推荐）
 * BigDecimal price = extensionExecutor.execute(
 *         OrderPriceExt.class, scenario,
 *         e -> e.calculate(order));
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ExtensionPoint
 * @see BizScenario
 * @see Extension
 * @see ExtensionExecutorImpl
 */
public interface ExtensionExecutor {

    /**
     * 定位指定扩展点在给定业务场景下匹配的扩展实现实例。
     *
     * @param extPtClass  扩展点接口的 {@link Class} 对象
     * @param bizScenario 当前业务场景
     * @param <Ext>       扩展点接口的具体类型
     * @return 匹配的扩展实现实例
     * @throws RuntimeException 若所有路由级别均未匹配到任何扩展实现
     */
    <Ext extends ExtensionPoint> Ext locate(Class<Ext> extPtClass, BizScenario bizScenario);

    /**
     * 定位扩展实现并通过 {@link Executor} 执行，返回执行结果。
     *
     * @param extPtClass  扩展点接口的 {@link Class} 对象
     * @param bizScenario 当前业务场景
     * @param executor    对定位到的扩展实现执行操作的函数式回调
     * @param <Ext>       扩展点接口的具体类型
     * @param <R>         执行结果的类型
     * @return 执行结果
     * @throws RuntimeException 若所有路由级别均未匹配到任何扩展实现
     */
    <Ext extends ExtensionPoint, R> R execute(Class<Ext> extPtClass, BizScenario bizScenario, Executor<Ext, R> executor);

    /**
     * 扩展执行回调函数式接口（Functional Interface）。
     *
     * <p>调用方通过实现 {@link #execute} 方法，对定位到的扩展实现执行具体业务调用，
     * 并返回结果。配合 {@link ExtensionExecutor#execute} 使用，实现“定位 + 执行”一体化。</p>
     *
     * @param <T> 扩展点接口的具体类型
     * @param <R> 执行结果的类型
     * @author DDDJava Team
     * @since 1.0.0
     */
    @FunctionalInterface
    interface Executor<T extends ExtensionPoint, R> {

        /**
         * 对定位到的扩展实现执行操作。
         *
         * @param extension 已定位到的扩展实现实例
         * @return 执行结果
         */
        R execute(T extension);
    }
}
