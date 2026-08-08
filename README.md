<p align="center">
  <a href="https://github.com/dddjava/dddjava">
    <img src="https://img.shields.io/badge/🚀_DDDJava-1.0.0_SNAPSHOT-blue?style=for-the-badge&logo=apachespark" alt="DDDJava">
  </a>
</p>

<p align="center">
  <strong>让 Java DDD 开发更简单、更通用、更流行 🚀</strong>
</p>

<p align="center">
  <em>一个基于 DDD（领域驱动设计）+ Spring Cloud Alibaba 的 Java 服务端框架，</em><br>
  <em>受 .NET Furion 与阿里巴巴 COLA 启发，专为复杂业务系统而生。</em>
</p>

<p align="center">
  <a href="./README-en_US.md">English</a> | <strong>简体中文</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-3.5.0-brightgreen?style=flat-square&logo=springboot" alt="Spring Boot 3.5.0">
  <img src="https://img.shields.io/badge/Spring_Cloud-2025.0.0-blue?style=flat-square&logo=spring" alt="Spring Cloud 2025.0.0">
  <img src="https://img.shields.io/badge/Spring_Cloud_Alibaba-2025.0.0.0-ff69b4?style=flat-square" alt="SCA 2025.0.0.0">
  <img src="https://img.shields.io/github/license/dddjava/dddjava?style=flat-square&color=yellow" alt="MIT License">
  <img src="https://img.shields.io/github/stars/dddjava/dddjava?style=social" alt="Stars">
  <img src="https://img.shields.io/github/forks/dddjava/dddjava?style=social" alt="Forks">
  <img src="https://img.shields.io/github/issues/dddjava/dddjava?style=flat-square" alt="Issues">
  <img src="https://img.shields.io/github/workflow/status/dddjava/dddjava/CI?style=flat-square&label=CI" alt="CI">
  <img src="https://img.shields.io/badge/PRs-welcome-brightgreen?style=flat-square" alt="PRs Welcome">
  <img src="https://img.shields.io/badge/☕_Buy_Me_a_Coffee-FFDD00?style=flat-square" alt="Sponsor">
</p>

<p align="center">
  <a href="#-快速开始">🚀 快速开始</a> ·
  <a href="./docs/ARCHITECTURE.md">📖 架构设计</a> ·
  <a href="./docs/QUICKSTART.md">📚 5分钟教程</a> ·
  <a href="./docs/COMPARISON.md">🆚 框架对比</a> ·
  <a href="./docs/FAQ.md">❓ 常见问题</a> ·
  <a href="./docs/ROADMAP.md">🗺️ 路线图</a>
</p>

---

## 🤔 为什么是 DDDJava？

> 你的痛点，DDDJava 已阅已历；DDDJava 的惊喜，你且慢慢享受。

在 Java 世界里，Spring Boot 已经足够好用了——但当你面对**复杂业务系统**时，是否遇到过这些让人头疼的场景？

- 😫 **业务逻辑散落在各个 Controller 和 Service 中**，需求变更时小心翼翼，生怕引发连锁反应
- 😫 **新人入职看不懂代码**，一个 `UserService` 上千行，不知道从哪下手
- 😫 **微服务拆得七零八落**，但代码里还是"大泥球"，DDD 只停留在 PPT 上
- 😫 **技术选型纠结症**，Nacos、Sentinel、Seata、RocketMQ... 一堆组件怎么搭配？
- 😫 **架构规范靠口口相传**，新人一不小心就破坏了分层，代码腐化难以遏制

**DDDJava 就是为了解决这些问题而生的。**

我们不是重新发明轮子，而是把业界最佳实践（COLA 分层、Furion 自动装配、Axon CQRS、Spring Cloud Alibaba 全家桶）**封装成开箱即用的框架**，让你：

✅ 用**清晰的 DDD 四层架构**组织代码，业务逻辑一目了然  
✅ 用**聚合根、值对象、领域事件**表达业务，代码即文档  
✅ 用**CQRS 命令查询分离**，读写分离，性能翻倍  
✅ 用**扩展点机制**优雅处理多业务场景差异化  
✅ 用**状态机**让复杂状态流转清晰可控  
✅ 用**ArchUnit 架构守卫**，分层违规自动失败  
✅ 用**一行依赖**接入 Spring Cloud Alibaba 全家桶  
✅ 用**自动降级策略**，开发环境零依赖启动  

---

## 🎯 核心特性

### 🏗️ DDD 原生支持

不是简单的"分层"——我们从底层就按照 DDD 思想设计：

| 组件 | 说明 |
|------|------|
| **聚合根 `AggregateRoot`** | 内置领域事件管理，封装一致性边界 |
| **软删除聚合根 `SoftDeletableAggregateRoot`** | 软删除模式开箱即用 |
| **值对象 `ValueObject`** | 不可变设计，结构相等 |
| **强类型 ID `Identifier<T>`** | 避免 Long/String 基本类型滥用 |
| **金额值对象 `Money`** | 解决浮点数精度问题 |
| **仓储 `BaseRepository`** | 接口在领域层，实现在基础设施层（依赖倒置） |
| **规约 `Specification`** | 业务规则可组合（AND/OR/NOT） |
| **领域事件 `DomainEvent`** | 事务提交后异步发布 |

### ⚡ CQRS 开箱即用

内置命令总线（`CommandBus`）和查询总线（`QueryBus`），自动发现处理器：

```java
// 命令：写操作
CreateUserCommand cmd = new CreateUserCommand("张三", "zhangsan@dddjava.dev");
UserDTO user = commandBus.dispatch(cmd);

// 查询：读操作（可缓存）
UserQuery query = new UserQuery("张三", null);
PageResult<UserDTO> page = queryBus.dispatch(query);
```

### 🧩 扩展点机制（COLA 风格）

用 `@Extension` 注解 + 三元组（bizId, useCase, scenario）优雅处理多业务差异化：

```java
// 定义扩展点
public interface CheckoutExtPt extends ExtensionPoint {
    Order checkout(Cart cart);
}

// 淘宝 VIP 结算扩展
@Extension(bizId = "tmall", useCase = "checkout", scenario = "vip")
public class TmallVipCheckoutExt implements CheckoutExtPt {
    public Order checkout(Cart cart) { /* VIP 折扣逻辑 */ }
}

// 执行器自动路由到对应实现
Order order = extensionExecutor.execute(CheckoutExtPt.class,
    BizScenario.valueOf("tmall", "checkout", "vip"),
    ext -> ext.checkout(cart));
```

**路由优先级**：精确匹配 → 用例默认 → 业务默认 → 全局默认

### 🎮 轻量级状态机

链式 API，让复杂状态流转一目了然：

```java
StateMachine<OrderState, OrderEvent, OrderContext> sm = StateMachineBuilder
    .<OrderState, OrderEvent, OrderContext>create("order")
    .externalTransition()
        .from(PENDING).to(PAID)
        .on(PAY)
        .when(order -> order.getAmount().compareTo(ZERO) > 0)
        .perform(ctx -> { log.info("订单已支付"); return null; })
    .externalTransition()
        .from(PAID).to(SHIPPED)
        .on(SHIP)
        .perform(ctx -> shipOrder(ctx))
    .build("order");

// 触发状态流转
sm.fire(PENDING, PAY, orderContext);
```

### 🛡️ 架构守卫（ArchUnit）

让架构规范变成**会自动失败的测试**，新人违规直接构建失败：

```java
@ArchTest
static final ArchRule 领域层不依赖应用层 =
    noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat().resideInAPackage("..application..");

@ArchTest
static final ArchRule 领域层不依赖Spring =
    noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat().resideInAPackage("org.springframework..");
```

### 🔧 自动降级策略

没有 Redis？自动用 Caffeine 本地缓存。没有 Redisson？自动用本地锁。没有 RocketMQ？自动用进程内事件。

> [!TIP]
> **开发环境零依赖，生产环境一键切换。** 这是 DDDJava 最贴心的设计。

### 🎨 统一响应与异常体系

所有 API 自动包装为 `R<T>` 格式，全局异常处理，traceId 全链路追踪：

```json
{
  "code": 0,
  "message": "操作成功",
  "data": { "id": 1, "username": "admin" },
  "timestamp": 1750000000000,
  "traceId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

业务异常 vs 系统异常明确分离：

```java
// 业务异常 - WARN 级别日志
throw new NotFoundException("订单不存在");
throw new ValidationException("邮箱格式不正确");
throw new DuplicateException("用户名已存在");

// 系统异常 - ERROR 级别日志
throw new SysException(ErrorCode.DB_ERROR, "数据库连接失败", e);
```

### 📚 其他亮点

- **`@CatchAndLog`**：AOP 自动捕获异常并记录方法入参、返回值、耗时
- **`SecurityUtils`**：一行获取当前登录用户
- **`TraceIdUtils`**：MDC 全链路追踪集成
- **`@DomainService` / `@ApplicationService`**：领域服务与应用服务语义化区分
- **多级缓存 `MultiLevelCacheService`**：L1=Caffeine + L2=Redis，自动降级
- **雪花 ID 多策略**：IP 默认 / Redis 分布式分配（解决时钟回拨）
- **完整的 CI/CD**：GitHub Actions 自动测试、发布、安全扫描

---

## 🚀 快速开始

### 1️⃣ 添加依赖

```xml
<dependency>
    <groupId>com.dddjava</groupId>
    <artifactId>dddjava-spring-boot-starter-web</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 2️⃣ 启用框架

```java
@SpringBootApplication
@EnableDDDJava
public class MyApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyApplication.class, args);
    }
}
```

### 3️⃣ 写你的第一个聚合根

```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user")
public class User extends AggregateRoot {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String username;
    private String email;
    private UserStatus status;

    // 工厂方法 - 封装不变量校验
    public static User create(String username, String email) {
        Assert.hasText(username, "用户名不能为空");
        Assert.hasText(email, "邮箱不能为空");
        User user = new User();
        user.username = username;
        user.email = email;
        user.status = UserStatus.ACTIVE;
        user.registerEvent(new UserCreatedEvent(user)); // 注册领域事件
        return user;
    }

    // 业务方法 - 表达业务语义
    public void deactivate() {
        this.status = UserStatus.INACTIVE;
    }
}
```

### 4️⃣ 启动应用

```bash
mvn spring-boot:run
```

> [!TIP]
> 完整的 5 分钟教程请查看 [📚 QUICKSTART.md](./docs/QUICKSTART.md)

---

## 🏗️ 架构设计

DDDJava 采用经典的 **DDD 四层架构**，参考阿里巴巴 COLA 框架：

```
┌──────────────────────────────────────────────────────────┐
│              接口层 (Interfaces / Adapter)                 │
│  · REST Controller    · WebSocket    · 定时任务            │
│  职责：接收请求、参数校验、调用应用服务、返回响应              │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                  应用层 (Application)                     │
│  · ApplicationService    · Command / CommandHandler       │
│  · Query / QueryHandler  · EventSubscriber               │
│  职责：用例编排、事务管理、权限校验、发布领域事件              │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                 领域层 (Domain) ★ 核心                    │
│  · AggregateRoot    · ValueObject    · DomainService      │
│  · DomainEvent      · Repository Interface                │
│  · Specification    · Extension Point                     │
│  职责：业务规则、领域逻辑、不变性约束                        │
│  ⚠️ 不依赖任何框架或外部技术组件（POJO 原则）                │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                基础设施层 (Infrastructure)                 │
│  · Repository 实现    · MyBatis Mapper    · Feign Client   │
│  · MQ Producer/Consumer    · Cache 实现    · 分布式锁       │
│  职责：技术实现，依赖倒置，实现领域层定义的接口                │
└──────────────────────────────────────────────────────────┘
```

**依赖规则**：上层可调下层，下层绝不依赖上层（单向依赖），通过依赖倒置（DIP）让领域层定义接口、基础设施层实现接口。

> 📖 详细架构设计请查看 [ARCHITECTURE.md](./docs/ARCHITECTURE.md)

---

## 📦 模块说明

| 模块 | 说明 | 关键能力 |
|------|------|---------|
| **dddjava-dependencies** | BOM 依赖管理 | 统一版本管理 |
| **dddjava-core** | DDD 核心 | 聚合根、值对象、仓储、事件、规约、异常、缓存、锁、MQ、AOP、安全、TraceId |
| **dddjava-extensions** | 扩展点机制 | COLA 风格 `@Extension` + 三元组路由 |
| **dddjava-statemachine** | 轻量级状态机 | 链式 API + 状态机工厂 |
| **dddjava-spring-boot-starter** | 自动装配 | `@EnableDDDJava` + `DDDJavaProperties` |
| **dddjava-spring-boot-starter-web** | Web 层 | 统一响应 `R<T>`、全局异常、TraceId Filter、SpringDoc |
| **dddjava-example** | 完整示例 | User 聚合全链路示例 |

**模块依赖关系**：

```
dddjava-dependencies (BOM)
        │
        ▼
dddjava-core ◄── dddjava-extensions
        │           dddjava-statemachine
        ▼
dddjava-spring-boot-starter
        │
        ▼
dddjava-spring-boot-starter-web
        │
        ▼
dddjava-example
```

---

## 🆚 框架对比

| 特性 | DDDJava | Spring Boot 原生 | COLA | RuoYi-Cloud | Pig | mall-swarm |
|------|---------|-----------------|------|-------------|-----|-----------|
| DDD 聚合根/值对象/事件 | ✅ 原生 | ❌ | ✅ | ❌ | ❌ | ❌ |
| CQRS 命令查询分离 | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| 扩展点机制 | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| 状态机 | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| 架构守卫 ArchUnit | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| Spring Cloud Alibaba | ✅ | 🔧 手动 | ❌ | ✅ | ✅ | ✅ |
| 自动降级（零依赖启动） | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| 统一响应 + 异常体系 | ✅ | ❌ | ✅ | ✅ | ✅ | ✅ |
| 中文文档 | ✅ | ⚠️ 部分 | ✅ | ✅ | ✅ | ✅ |
| 学习曲线 | 🟢 平缓 | 🟢 平缓 | 🟡 中等 | 🟢 平缓 | 🟡 中等 | 🟡 中等 |
| 定位 | DDD 框架 | 通用 | DDD 架构 | 脚手架 | 脚手架 | 电商脚手架 |
| License | MIT | Apache-2.0 | LGPL-2.1 | MIT | MIT | Apache-2.0 |

> [!NOTE]
> DDDJava 的核心差异化是**让 DDD 真正可落地、可强制、可维护**，同时提供 Spring Cloud Alibaba 微服务全家桶的开箱即用集成。详见 [COMPARISON.md](./docs/COMPARISON.md)

---

## 💻 示例代码

完整的 User 聚合示例位于 [dddjava-example](./dddjava-example/) 模块，覆盖：

- 📦 **领域层**：`User` 聚合根 + `UserProfile` 值对象 + `UserStatus` 枚举 + `UserCreatedEvent` 事件
- 🎯 **应用层**：`UserApplicationService` + `CreateUserCommand` / `UpdateUserCommand` / `UserQuery`
- 🔧 **基础设施层**：`UserRepositoryImpl` + `UserMapper`（MyBatis-Plus）
- 🌐 **接口层**：`UserController`（REST API）
- 📡 **事件订阅**：`UserCreatedSubscriber`

```bash
# 启动示例
cd dddjava-example
mvn spring-boot:run

# 测试 API
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","email":"zhangsan@dddjava.dev"}'
```

---

## ⚙️ 配置指南

核心 `application.yml` 配置项：

```yaml
dddjava:
  enabled: true                    # 是否启用框架
  snowflake:
    enabled: true                  # 雪花 ID 生成器
    worker-id: 1                   # 工作节点 ID
    datacenter-id: 1               # 数据中心 ID
  log:
    enabled: true                  # 日志 AOP
    print-result: true             # 打印返回值
  exception:
    enabled: true                  # 全局异常处理
  security:
    enabled: true                  # 安全上下文
  doc:
    enabled: true                  # SpringDoc 文档
```

> [!TIP]
> 所有配置项都有合理默认值，**零配置即可启动**！

---

## 🌟 最佳实践

1. **聚合要小，跨聚合只引用 ID**：避免大事务、避免加载整个对象图
2. **领域事件在事务提交后发布**：使用 `@TransactionalEventListener`
3. **应用层薄，领域层厚**：应用层只做编排，业务规则下沉到领域层
4. **仓储接口在领域层，实现在基础设施层**：真正的依赖倒置
5. **使用规约封装业务规则**：避免散落的 if-else，支持组合复用
6. **使用扩展点处理差异化**：多租户/多业务场景用 `@Extension` 而非 if-else
7. **使用状态机管理状态流转**：复杂状态用 `StateMachineBuilder` 而非 switch-case
8. **用 ArchUnit 守护架构**：分层违规自动构建失败

---

## 🤝 社区与贡献

### 参与贡献

我们欢迎所有形式的贡献！无论是 Bug 报告、新功能建议、文档改进还是代码提交。

- 🐛 [报告 Bug](https://github.com/dddjava/dddjava/issues/new?template=bug_report.yml)
- 💡 [功能建议](https://github.com/dddjava/dddjava/issues/new?template=feature_request.yml)
- ❓ [提问讨论](https://github.com/dddjava/dddjava/discussions)
- 📖 [贡献指南](./CONTRIBUTING.md)
- 📜 [行为准则](./CODE_OF_CONDUCT.md)
- 🗺️ [路线图](./docs/ROADMAP.md)

### 贡献者

<a href="https://github.com/dddjava/dddjava/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=dddjava/dddjava" />
</a>

### Star History

[![Star History Chart](https://api.star-history.com/svg?repos=dddjava/dddjava&type=Date)](https://star-history.com/#dddjava/dddjava&Date)

---

## 📈 谁在使用 DDDJava

> [!NOTE]
> 如果你的项目正在使用 DDDJava，欢迎在 [这里](https://github.com/dddjava/dddjava/discussions/categories/showcase) 留言，我们会将你的项目添加到列表中！

---

## ❓ 常见问题

详见 [FAQ.md](./docs/FAQ.md)，涵盖入门、架构、使用、部署、社区五大类共 29 个常见问题。

---

## 📄 开源协议

本项目基于 [MIT License](./LICENSE) 开源协议，可自由用于个人和商业项目。

---

## 🙏 致谢

DDDJava 的诞生离不开以下优秀的开源项目：

- [Spring Boot](https://spring.io/projects/spring-boot) — 应用框架
- [Spring Cloud Alibaba](https://github.com/alibaba/spring-cloud-alibaba) — 微服务全家桶
- [COLA](https://github.com/alibaba/COLA) — 应用架构（扩展点 + 状态机灵感来源）
- [Furion](https://github.com/MonkSoul/Furion) — .NET 框架（自动装配灵感来源）
- [Axon Framework](https://github.com/AxonIQ/AxonFramework) — CQRS / 事件溯源参考
- [ddd-by-examples/library](https://github.com/ddd-by-examples/library) — DDD 示例
- [Sa-Token](https://github.com/dromara/Sa-Token) — 权限认证
- [Hutool](https://github.com/dromara/hutool) — 工具类库
- [ArchUnit](https://github.com/TNG/ArchUnit) — 架构守卫

---

<p align="center">
  如果 DDDJava 对你有帮助，请给个 ⭐ Star 支持我们！<br>
  <em>你的 Star 是我们持续维护的动力 🚀</em>
</p>

<p align="center">
  <a href="https://www.buymeacoffee.com/dddjava">
    <img src="https://img.shields.io/badge/☕_Buy_Me_a_Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee" alt="Buy Me a Coffee">
  </a>
  <a href="https://github.com/sponsors/dddjava">
    <img src="https://img.shields.io/badge/Sponsor-❤️-EA4AAA?style=for-the-badge&logo=githubsponsors" alt="Sponsor">
  </a>
</p>
