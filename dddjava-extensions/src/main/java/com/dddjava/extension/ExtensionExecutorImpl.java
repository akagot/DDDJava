package com.dddjava.extension;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 扩展点执行器默认实现（Default Extension Executor Implementation）。
 *
 * <p>维护一个二级注册表：{@code 扩展点接口 Class -> (业务场景身份 -> 扩展实现实例)}。
 * 在 Spring 容器初始化完成后（{@link PostConstruct}），扫描容器中所有标注 {@link Extension} 的 Bean，
 * 按其实现的扩展点接口与声明的 {@link BizScenario} 注册到该表中，供运行时路由查询。</p>
 *
 * <p><b>注册机制：</b></p>
 * <ul>
 *   <li>通过 {@link ListableBeanFactory#getBeansWithAnnotation} 获取所有 {@code @Extension} Bean。</li>
 *   <li>读取 Bean 上的 {@link Extension} 注解，构造对应的 {@link BizScenario}。</li>
 *   <li>遍历 Bean 实现的接口，将所有继承自 {@link ExtensionPoint} 的接口作为扩展点注册。</li>
 * </ul>
 *
 * <p><b>路由优先级（从高到低逐级回退）：</b></p>
 * <ol>
 *   <li><b>精确匹配：</b>{@code bizId + useCase + scenario} 全部一致 —— 命中即返回。</li>
 *   <li><b>用例默认：</b>场景维度回退为 {@link BizScenario#DEFAULT}，
 *   即 {@code bizId + useCase + DEFAULT} —— 适用于“某业务某用例下的通用实现”。</li>
 *   <li><b>业务默认：</b>用例与场景均回退为 {@link BizScenario#DEFAULT}，
 *   即 {@code bizId + DEFAULT + DEFAULT} —— 适用于“某业务下的全局兜底实现”。</li>
 *   <li><b>全局默认：</b>三个维度均为 {@link BizScenario#DEFAULT}，
 *   即 {@code DEFAULT + DEFAULT + DEFAULT} —— 适用于跨业务的最终兜底实现。</li>
 * </ol>
 * <p>以上四级依次尝试，命中第一个非空结果即返回；若全部未命中，抛出 {@link RuntimeException}
 * 提示“无法找到对应业务场景的扩展实现”。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Resource
 * private ExtensionExecutor extensionExecutor;
 *
 * public BigDecimal price(Order order) {
 *     BizScenario scenario = BizScenario.valueOf("order", "price", order.getChannel());
 *     return extensionExecutor.execute(OrderPriceExt.class, scenario, ext -> ext.calculate(order));
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see ExtensionExecutor
 * @see Extension
 * @see BizScenario
 * @see ExtensionPoint
 */
@Component
public class ExtensionExecutorImpl implements ExtensionExecutor {

    private static final Logger log = LoggerFactory.getLogger(ExtensionExecutorImpl.class);

    /**
     * 扩展注册表：扩展点接口 Class -> (业务场景唯一身份 -> 扩展实现实例)。
     * <p>使用 {@link ConcurrentHashMap} 保证并发读写的线程安全。</p>
     */
    private final Map<Class<? extends ExtensionPoint>, Map<String, ExtensionPoint>> extensionRepository =
            new ConcurrentHashMap<>();

    /**
     * Spring Bean 工厂，用于扫描容器中的 {@code @Extension} Bean。
     */
    private final ListableBeanFactory beanFactory;

    /**
     * 构造执行器，注入 Spring {@link ListableBeanFactory} 用于后续扫描扩展 Bean。
     *
     * @param beanFactory Spring 可列举 Bean 工厂
     */
    public ExtensionExecutorImpl(ListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    /**
     * 容器初始化后扫描并注册所有 {@code @Extension} Bean。
     * <p>读取每个扩展 Bean 的 {@link Extension} 注解，构造 {@link BizScenario}，
     * 并按其实现的 {@link ExtensionPoint} 接口注册到 {@link #extensionRepository}。</p>
     */
    @PostConstruct
    public void init() {
        Map<String, Object> extensionBeans = beanFactory.getBeansWithAnnotation(Extension.class);
        for (Object bean : extensionBeans.values()) {
            Extension annotation = AnnotationUtils.findAnnotation(bean.getClass(), Extension.class);
            if (annotation == null) {
                continue;
            }
            BizScenario scenario = new BizScenario(annotation.bizId(), annotation.useCase(), annotation.scenario());
            register(bean, scenario);
        }
        log.info("DDDJava 扩展点注册完成，共注册 {} 个扩展实现", extensionBeans.size());
    }

    /**
     * 将扩展实现按其实现的扩展点接口注册到注册表。
     *
     * @param bean     扩展实现 Bean 实例
     * @param scenario 该实现绑定的业务场景
     */
    @SuppressWarnings("unchecked")
    private void register(Object bean, BizScenario scenario) {
        Class<?> beanClass = bean.getClass();
        for (Class<?> intf : beanClass.getInterfaces()) {
            if (ExtensionPoint.class.isAssignableFrom(intf) && intf != ExtensionPoint.class) {
                Class<? extends ExtensionPoint> extPtClass = (Class<? extends ExtensionPoint>) intf;
                Map<String, ExtensionPoint> scenarioMap =
                        extensionRepository.computeIfAbsent(extPtClass, k -> new ConcurrentHashMap<>());
                String identity = scenario.getUniqueIdentity();
                if (scenarioMap.containsKey(identity)) {
                    throw new IllegalStateException(String.format(
                            "扩展实现注册冲突：扩展点 [%s] 业务场景 [%s] 已被 [%s] 占用，无法注册 [%s]",
                            extPtClass.getName(), identity,
                            scenarioMap.get(identity).getClass().getName(), beanClass.getName()));
                }
                scenarioMap.put(identity, (ExtensionPoint) bean);
                log.debug("注册扩展实现：扩展点=[{}] 场景=[{}] 实现=[{}]",
                        extPtClass.getSimpleName(), identity, beanClass.getSimpleName());
            }
        }
    }

    @Override
    public <Ext extends ExtensionPoint> Ext locate(Class<Ext> extPtClass, BizScenario bizScenario) {
        Map<String, ExtensionPoint> scenarioMap = extensionRepository.get(extPtClass);
        if (scenarioMap == null || scenarioMap.isEmpty()) {
            throw new RuntimeException(String.format(
                    "无法找到扩展点 [%s] 的任何扩展实现", extPtClass.getName()));
        }
        // 按优先级从高到低逐级回退查找
        for (String identity : candidateIdentities(bizScenario)) {
            ExtensionPoint ext = scenarioMap.get(identity);
            if (ext != null) {
                return extPtClass.cast(ext);
            }
        }
        throw new RuntimeException(String.format(
                "无法找到扩展点 [%s] 在业务场景 [%s] 下的扩展实现（已尝试精确/用例默认/业务默认/全局默认四级回退）",
                extPtClass.getName(), bizScenario.getUniqueIdentity()));
    }

    @Override
    public <Ext extends ExtensionPoint, R> R execute(Class<Ext> extPtClass, BizScenario bizScenario, Executor<Ext, R> executor) {
        Ext extension = locate(extPtClass, bizScenario);
        return executor.execute(extension);
    }

    /**
     * 生成给定业务场景的路由候选身份列表（按优先级从高到低）。
     * <p>顺序为：精确匹配 → 用例默认 → 业务默认 → 全局默认。</p>
     *
     * @param bizScenario 原始业务场景
     * @return 候选路由身份列表
     */
    private List<String> candidateIdentities(BizScenario bizScenario) {
        String bizId = bizScenario.getBizId();
        String useCase = bizScenario.getUseCase();
        String scenario = bizScenario.getScenario();
        List<String> identities = new ArrayList<>(4);
        identities.add(new BizScenario(bizId, useCase, scenario).getUniqueIdentity());
        identities.add(new BizScenario(bizId, useCase, BizScenario.DEFAULT).getUniqueIdentity());
        identities.add(new BizScenario(bizId, BizScenario.DEFAULT, BizScenario.DEFAULT).getUniqueIdentity());
        identities.add(BizScenario.defaultScenario().getUniqueIdentity());
        return identities;
    }
}
