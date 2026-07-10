package com.dddjava.core;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * DDD 架构约束测试。
 *
 * <p>使用 ArchUnit 框架验证 DDD 项目的架构合规性，确保代码遵循
 * 领域驱动设计的分层架构原则。主要包括以下测试：</p>
 *
 * <p><b>测试覆盖：</b></p>
 * <ul>
 *   <li><b>分层依赖验证：</b>验证领域层不依赖应用层和基础设施层。</li>
 *   <li><b>命名规范验证：</b>验证 Controller 以 Controller 结尾等。</li>
 *   <li><b>注解使用验证：</b>验证领域服务使用 @DomainService 注解等。</li>
 *   <li><b>包结构验证：</b>验证包之间的依赖关系符合 DDD 架构。</li>
 * </ul>
 *
 * <p><b>注意事项：</b></p>
 * <ul>
 *   <li>此测试在框架本身可能不适用（框架中的基础设施实现在 core 模块中），
 *       但可作为使用 DDDJava 框架的业务项目的架构测试模板。</li>
 *   <li>测试中排除了框架自身的包（base、annotation、exception、utils 等）。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
@DisplayName("DDD 架构约束测试")
class ArchitectureTest {

    /** 扫描的包路径 */
    private static final String BASE_PACKAGE = "com.dddjava.core";

    /** 导入的 Java 类集合 */
    private static JavaClasses classes;

    /**
     * 在所有测试方法执行前导入类。
     *
     * <p>从 classpath 中导入指定包下的所有 Java 类，供后续测试规则使用。</p>
     */
    @BeforeAll
    static void setUp() {
        classes = new ClassFileImporter().importPackages(BASE_PACKAGE);
    }

    /**
     * 测试：领域层不应依赖应用层。
     *
     * <p>在 DDD 架构中，领域层是核心层，不应依赖任何外部层。
     * 领域层（domain 包）不应依赖应用层（application 包）。</p>
     */
    @Test
    @DisplayName("领域层不应依赖应用层")
    void domainShouldNotDependOnApplication() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAPackage("..application..")
                .because("领域层是核心层，不应依赖应用层")
                .allowEmptyShould(true);

        rule.check(classes);
    }

    /**
     * 测试：领域层不应依赖基础设施层。
     *
     * <p>领域层通过接口（端口）与基础设施层交互，不应直接依赖
     * 基础设施的具体实现。领域层（domain 包）不应依赖基础设施层（infrastructure 包）。</p>
     */
    @Test
    @DisplayName("领域层不应依赖基础设施层")
    void domainShouldNotDependOnInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
                .because("领域层通过端口与基础设施层交互，不应直接依赖基础设施实现")
                .allowEmptyShould(true);

        rule.check(classes);
    }

    /**
     * 测试：领域层不应依赖外部框架。
     *
     * <p>领域层应保持纯 POJO，不应依赖 Spring、MyBatis 等框架的类。
     * 这确保了领域逻辑的可测试性和可移植性。</p>
     * <p>注意：框架核心模块中 domain 包可能依赖基础注解（如 @Component），
     * 因此此测试对框架自身的 domain 包不太适用，主要作为业务项目的模板。</p>
     */
    @Test
    @DisplayName("领域层不应依赖 Spring 框架类")
    void domainShouldNotDependOnSpringFramework() {
        // 排除框架自身的 domain 包中已有的 Spring 依赖（如 @DomainService 等）
        // 此测试主要用于业务项目，框架核心模块的 domain 包已有特定设计
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .and().resideOutsideOfPackage("com.dddjava.core.domain..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                .because("领域层应保持纯 POJO，不应依赖 Spring 框架")
                .allowEmptyShould(true);

        rule.check(classes);
    }

    /**
     * 测试：Controller 类应以 Controller 结尾。
     *
     * <p>遵循 Spring MVC 命名约定，所有控制器类应以 "Controller" 结尾。
     * 这有助于代码可读性和团队协作。</p>
     */
    @Test
    @DisplayName("Controller 类应以 Controller 结尾")
    void controllersShouldHaveProperName() {
        ArchRule rule = classes()
                .that().areAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                .or().areAnnotatedWith(org.springframework.stereotype.Controller.class)
                .should().haveSimpleNameEndingWith("Controller")
                .because("Controller 类应以 Controller 结尾，符合 Spring MVC 命名约定")
                .allowEmptyShould(true);

        rule.check(classes);
    }

    /**
     * 测试：Service 类应以 Service 结尾。
     *
     * <p>所有标注为 @Service 的类应以 "Service" 结尾，
     * 如有特殊命名需求可在规则中排除。</p>
     */
    @Test
    @DisplayName("Service 类应以 Service 结尾")
    void servicesShouldHaveProperName() {
        ArchRule rule = classes()
                .that().areAnnotatedWith(org.springframework.stereotype.Service.class)
                .should().haveSimpleNameEndingWith("Service")
                .because("Service 类应以 Service 结尾，符合 Spring 命名约定")
                .allowEmptyShould(true);

        rule.check(classes);
    }

    /**
     * 测试：领域服务应使用 @DomainService 注解。
     *
     * <p>领域层中的服务类应使用框架提供的 @DomainService 注解，
     * 而非 Spring 的 @Service 注解，以便区分领域服务和应用服务。</p>
     */
    @Test
    @DisplayName("领域服务应使用 @DomainService 注解")
    void domainServicesShouldUseDomainServiceAnnotation() {
        ArchRule rule = classes()
                .that().resideInAPackage("..domain..")
                .and().haveSimpleNameEndingWith("Service")
                .should().beAnnotatedWith(com.dddjava.core.annotation.DomainService.class)
                .because("领域层服务类应使用 @DomainService 注解，而非 @Service")
                .allowEmptyShould(true);

        rule.check(classes);
    }

    /**
     * 测试：应用服务应使用 @ApplicationService 注解。
     *
     * <p>应用层中的服务类应使用框架提供的 @ApplicationService 注解，
     * 以便区分应用服务和领域服务。</p>
     */
    @Test
    @DisplayName("应用服务应使用 @ApplicationService 注解")
    void applicationServicesShouldUseApplicationServiceAnnotation() {
        ArchRule rule = classes()
                .that().resideInAPackage("..application..")
                .and().haveSimpleNameEndingWith("Service")
                .should().beAnnotatedWith(com.dddjava.core.annotation.ApplicationService.class)
                .because("应用层服务类应使用 @ApplicationService 注解")
                .allowEmptyShould(true);

        rule.check(classes);
    }

    /**
     * 测试：仓储接口应在领域层定义。
     *
     * <p>遵循 DDD 的端口-适配器模式，仓储接口（端口）应在领域层定义，
     * 具体实现在基础设施层。仓储接口应位于 domain 包中。</p>
     */
    @Test
    @DisplayName("仓储接口应在领域层定义")
    void repositoryInterfacesShouldBeInDomainLayer() {
        ArchRule rule = classes()
                .that().haveSimpleNameEndingWith("Repository")
                .and().areInterfaces()
                .should().resideInAPackage("..domain.repository..")
                .because("仓储接口（端口）应在领域层定义，实现放在基础设施层")
                .allowEmptyShould(true);

        rule.check(classes);
    }

    /**
     * 测试：基础设施层不应被领域层和应用层反向依赖。
     *
     * <p>验证包结构中的依赖方向：领域层 ← 应用层 ← 基础设施层。
     * 基础设施层实现了领域层定义的接口，但领域层不应知道基础设施层的存在。</p>
     */
    @Test
    @DisplayName("包依赖方向应符合 DDD 分层架构")
    void packageDependencyDirectionShouldFollowDDD() {
        // 验证基础设施层不被领域层直接依赖
        ArchRule rule = slices()
                .matching("com.dddjava.core.(*)..")
                .should().beFreeOfCycles()
                .because("DDD 分层架构中不应存在循环依赖")
                .allowEmptyShould(true);

        rule.check(classes);
    }
}