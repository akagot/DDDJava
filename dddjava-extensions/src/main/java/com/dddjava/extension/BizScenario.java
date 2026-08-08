package com.dddjava.extension;

import java.util.Objects;

/**
 * 业务场景（Business Scenario）三元组。
 *
 * <p>{@code BizScenario} 用三个维度刻画一个具体的业务场景，作为扩展点路由的定位键：
 * {@code bizId}（业务标识）、{@code useCase}（用例）、{@code scenario}（场景）。
 * 三者组合形成唯一的路由身份（unique identity），由 {@link ExtensionExecutor} 用于在
 * 注册表中查找匹配的扩展实现。</p>
 *
 * <p><b>三维度含义：</b></p>
 * <ul>
 *   <li><b>bizId（业务标识）：</b>标识一个业务域或业务线，例如 {@code "order"}（订单）、{@code "payment"}（支付）。
 *   它是路由的最高优先级维度。</li>
 *   <li><b>useCase（用例）：</b>标识业务域内的一个用例或能力点，例如 {@code "price"}（定价）、{@code "delivery"}（配送）。
 *   它在 {@code bizId} 之下做二级细分。</li>
 *   <li><b>scenario（场景）：</b>标识用例下的具体场景或渠道，例如 {@code "vip"}（VIP 渠道）、{@code "overseas"}（海外场景）。
 *   它是路由的最细粒度维度。</li>
 * </ul>
 *
 * <p><b>默认场景：</b>当三个维度均取 {@link #DEFAULT} 时，表示“全局默认场景”，
 * 对应一个未指定业务场景的兜底扩展实现。{@link ExtensionExecutor} 在找不到精确匹配时，
 * 会按 {@code 精确 → useCase 默认 → bizId 默认 → 全局默认} 的优先级逐级回退。</p>
 *
 * <p><b>不可变性与相等性：</b>{@code BizScenario} 为不可变值对象，
 * {@link #equals(Object)} / {@link #hashCode()} 基于三个维度字段判定，
 * 因此可安全地作为 {@link java.util.Map} 的键使用。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 精确场景
 * BizScenario vip = BizScenario.valueOf("order", "price", "vip");
 *
 * // 仅指定业务与用例（场景为默认）
 * BizScenario price = BizScenario.valueOf("order", "price");
 *
 * // 仅指定业务标识
 * BizScenario order = BizScenario.valueOf("order");
 *
 * // 全局默认场景
 * BizScenario def = BizScenario.defaultScenario();
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see Extension
 * @see ExtensionExecutor
 */
public final class BizScenario {

    /**
     * 默认场景标识。
     * <p>当 {@code bizId}/{@code useCase}/{@code scenario} 未显式指定时取此值，
     * 用于表示“任意/兜底”的通配语义。三个维度均为 {@code DEFAULT} 即为全局默认场景。</p>
     */
    public static final String DEFAULT = "DEFAULT";

    /**
     * 业务标识。
     * <p>路由定位的最高优先级维度，标识一个业务域或业务线。</p>
     */
    private final String bizId;

    /**
     * 用例标识。
     * <p>路由定位的二级维度，标识业务域内的一个用例或能力点。</p>
     */
    private final String useCase;

    /**
     * 场景标识。
     * <p>路由定位的最细粒度维度，标识用例下的具体场景或渠道。</p>
     */
    private final String scenario;

    /**
     * 构造业务场景三元组。
     *
     * @param bizId    业务标识，不应为 {@code null}
     * @param useCase  用例标识，不应为 {@code null}
     * @param scenario 场景标识，不应为 {@code null}
     */
    public BizScenario(String bizId, String useCase, String scenario) {
        this.bizId = bizId;
        this.useCase = useCase;
        this.scenario = scenario;
    }

    /**
     * 根据业务标识、用例、场景构造业务场景。
     *
     * @param bizId    业务标识
     * @param useCase  用例标识
     * @param scenario 场景标识
     * @return 业务场景实例
     */
    public static BizScenario valueOf(String bizId, String useCase, String scenario) {
        return new BizScenario(bizId, useCase, scenario);
    }

    /**
     * 根据业务标识、用例构造业务场景，场景维度取默认值 {@link #DEFAULT}。
     *
     * @param bizId   业务标识
     * @param useCase 用例标识
     * @return 业务场景实例
     */
    public static BizScenario valueOf(String bizId, String useCase) {
        return new BizScenario(bizId, useCase, DEFAULT);
    }

    /**
     * 根据业务标识构造业务场景，用例与场景维度均取默认值 {@link #DEFAULT}。
     *
     * @param bizId 业务标识
     * @return 业务场景实例
     */
    public static BizScenario valueOf(String bizId) {
        return new BizScenario(bizId, DEFAULT, DEFAULT);
    }

    /**
     * 构造全局默认业务场景（三个维度均为 {@link #DEFAULT}）。
     *
     * @return 全局默认业务场景实例
     */
    public static BizScenario defaultScenario() {
        return new BizScenario(DEFAULT, DEFAULT, DEFAULT);
    }

    /**
     * 获取业务标识。
     *
     * @return 业务标识
     */
    public String getBizId() {
        return bizId;
    }

    /**
     * 获取用例标识。
     *
     * @return 用例标识
     */
    public String getUseCase() {
        return useCase;
    }

    /**
     * 获取场景标识。
     *
     * @return 场景标识
     */
    public String getScenario() {
        return scenario;
    }

    /**
     * 生成该业务场景的唯一路由身份字符串。
     * <p>格式为 {@code bizId#useCase#scenario}，用作扩展注册表的查找键。</p>
     *
     * @return 唯一路由身份字符串
     */
    public String getUniqueIdentity() {
        return bizId + "#" + useCase + "#" + scenario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BizScenario that)) {
            return false;
        }
        return Objects.equals(bizId, that.bizId)
                && Objects.equals(useCase, that.useCase)
                && Objects.equals(scenario, that.scenario);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bizId, useCase, scenario);
    }

    @Override
    public String toString() {
        return getUniqueIdentity();
    }
}
