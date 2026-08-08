# DDDJava 路线图（Roadmap）

> 本文档描述 DDDJava 框架的演进方向与版本规划。路线图并非承诺，可能根据社区反馈与实际进展调整。
>
> 最后更新：2026-08-08

## 📋 目录

- [🎯 项目愿景](#-项目愿景)
- [📅 版本规划](#-版本规划)
  - [v1.0.0（2025 Q4）- 当前版本，已完成](#v1002025-q4---当前版本已完成)
  - [v1.1.0（2025 Q4）- 计划中](#v1102025-q4---计划中)
  - [v1.2.0（2026 Q1）](#v1202026-q1)
  - [v2.0.0（2026 Q2）- LTS](#v2002026-q2---lts)
- [🚧 进行中](#-进行中)
- [📋 待办列表（投票决定优先级）](#-待办列表投票决定优先级)
- [💡 已否决的提案](#-已否决的提案)
- [🤝 如何参与规划讨论](#-如何参与规划讨论)

---

## 🎯 项目愿景

DDDJava 的使命是：**让 Java 开发更简单，更通用，更流行。**

我们希望成为 Java 生态中 DDD 落地的**事实标准框架**，让每一个 Java 开发者——无论是否学过 DDD——都能写出结构清晰、易于维护、符合最佳实践的复杂业务系统。

### 三大目标

1. **简单（Simple）**：开箱即用，零配置启动，自动降级让开发环境零依赖。
2. **通用（Universal）**：覆盖电商、金融、ERP、SaaS 等典型业务场景，不绑死特定技术栈。
3. **流行（Popular）**：中文文档优先，降低国内开发者上手门槛，打造活跃社区。

### 设计原则

| 原则 | 含义 |
|------|------|
| **约定优于配置** | 提供合理默认值，按需覆盖 |
| **渐进式增强** | 可当普通 Spring Boot 用，按需引入 DDD 高级特性 |
| **自动降级** | 缺 Redis 用 Caffeine，缺 MQ 用进程内事件，永远可用 |
| **领域层纯净** | 领域层零框架依赖，可独立测试 |
| **架构可守卫** | ArchUnit 自动拦截违规依赖，防止架构腐化 |

---

## 📅 版本规划

DDDJava 遵循[语义化版本](https://semver.org/lang/zh-CN/)（SemVer）：`MAJOR.MINOR.PATCH`。

- **PATCH**（x.x.→）：Bug 修复，向下兼容
- **MINOR**（x.→.x）：新特性，向下兼容
- **MAJOR**（→.x.x）：不兼容变更，提供迁移指南

### v1.0.0（2025 Q4）- 当前版本，已完成

**里程碑：首个正式版本发布** ✅

基于 Spring Boot 3.5.0 + Spring Cloud Alibaba 2025.0.0.0 + JDK 21，奠定框架核心能力。

#### 已完成特性

| 模块 | 特性 | 状态 |
|------|------|------|
| **DDD 核心组件** | `AggregateRoot` 聚合根（内置领域事件管理） | ✅ |
| | `ValueObject` 值对象（不可变设计） | ✅ |
| | `Identifier<T>` 强类型 ID | ✅ |
| | `Money` 金额值对象（BigDecimal 运算） | ✅ |
| | `SoftDeletableAggregateRoot` 软删除聚合根 | ✅ |
| | `BaseRepository` 仓储抽象（依赖倒置） | ✅ |
| | `AbstractSpecification` 规约模式 | ✅ |
| **CQRS** | `CommandBus` / `QueryBus` 命令查询分离 | ✅ |
| **领域事件** | `DomainEvent` / `DomainEventPublisher` / 订阅者 | ✅ |
| **异常体系** | `BusinessException` / `SysException` / `ErrorCode` | ✅ |
| **扩展点机制** | `@Extension` + `BizScenario` + `ExtensionExecutor`（四级路由回退） | ✅ |
| **状态机** | `StateMachineBuilder` 链式 API（COLA 风格，外部/内部转换） | ✅ |
| **多级缓存** | `MultiLevelCacheService`（Caffeine L1 + Redis L2，自动降级） | ✅ |
| **分布式锁** | Redisson + 本地锁降级 | ✅ |
| **消息队列** | RocketMQ + 进程内事件降级 | ✅ |
| **WorkerId 策略** | `IpWorkerIdProvider` + `RedisWorkerIdProvider`（时钟回拨处理） | ✅ |
| **安全上下文** | `SecurityUtils` / `SecurityContextHolder`（支持 Sa-Token 桥接） | ✅ |
| **链路追踪** | `TraceIdUtils` + `TraceIdFilter`（MDC 全链路 traceId） | ✅ |
| **AOP 切面** | `@Log` / `@RateLimiter` / `@CatchAndLog` | ✅ |
| **Spring Cloud Alibaba** | Nacos / Sentinel / Seata / RocketMQ 集成 | ✅ |
| **架构守卫** | ArchUnit 自动化分层依赖验证 | ✅ |
| **CI/CD** | GitHub Actions（构建 / 测试 / ArchUnit 检查 / CodeQL 安全扫描） | ✅ |
| **社区治理** | Issue / PR 模板、CODEOWNERS、行为准则 | ✅ |
| **文档** | 中英文 README、架构设计、DDD 速查、FAQ、快速开始、对比文档 | ✅ |

> [!NOTE]
> v1.0.0 详细变更记录见 [CHANGELOG.md](../CHANGELOG.md)。

---

### v1.1.0（2025 Q4）- 计划中

**主题：开发效率与可观测性提升**

聚焦降低样板代码、增强微服务可观测性，让开发更快、排障更容易。

#### 计划特性

- **动态 API Controller（Furion 风格）**
  - 通过注解将应用服务方法自动暴露为 REST 接口，减少 Controller 样板代码
  - 参考 .NET Furion 的 `[DynamicApiController]` 设计
  - 支持自动路由生成、参数绑定、响应包装

  ```java
  // 目标用法：无需手写 Controller
  @DynamicApiController
  public interface UserApi {
      @Post("/users")
      UserDTO create(@Body CreateUserCommand cmd);

      @Get("/users/{id}")
      UserDTO getById(@Path Long id);
  }
  ```

- **接口标记式自动注册**
  - 标记接口即可自动注册为 Spring Bean，零 `@Component` 注解
  - 统一 `CommandHandler` / `QueryHandler` / `EventSubscriber` 的注册体验

- **`@DDDJavaApplication` 组合注解**
  - 一键替代 `@SpringBootApplication` + `@EnableDDDJava` + 常用扫描
  - 内置合理默认的包扫描策略

  ```java
  @DDDJavaApplication  // 替代多个注解组合
  public class MyApplication { ... }
  ```

- **Knife4j 网关聚合**
  - 网关层聚合多个微服务的 OpenAPI 文档，统一 Swagger UI 入口
  - 自动服务发现 + 文档路由

- **SkyWalking 集成**
  - 接入 Apache SkyWalking 分布式追踪，与 DDDJava 的 traceId 体系打通
  - 自动埋点 Controller / ApplicationService / Repository / 远程调用
  - 拓扑图可视化微服务调用关系

> [!TIP]
> v1.1.0 预计在 v1.0.0 发布后 4-6 周交付，欢迎在 [Discussions](https://github.com/dddjava/dddjava/discussions) 投票决定优先级。

---

### v1.2.0（2026 Q1）

**主题：开发者体验与生态扩展**

降低项目初始化成本，拥抱云原生与 GraalVM 生态。

#### 计划特性

- **事件溯源（Event Sourcing）**
  - 通过聚合根事件历史重建聚合状态，天然审计 + 时间旅行调试
  - 提供事件存储仓储抽象 + 快照（Snapshot）机制优化性能
  - 与现有领域事件体系无缝衔接

  ```java
  // 通过事件流重建聚合
  Order order = eventStore.replay(Order.class, orderId);
  ```

- **Maven Archetype 代码生成器**
  - 一行命令生成符合 DDD 四层架构的完整项目骨架
  - 支持自定义聚合根、限界上下文、模块结构

  ```bash
  mvn archetype:generate \
    -DarchetypeGroupId=com.dddjava \
    -DarchetypeArtifactId=dddjava-archetype \
    -DgroupId=com.example -DartifactId=my-app
  ```

- **Spring Native 支持**
  - 支持 GraalVM Native Image 编译，启动时间 <100ms，内存占用 <50MB
  - 适配 Caffeine / Redisson / MyBatis-Plus 的 Native 兼容性
  - 提供 Native 构建配置与反射元数据生成

- **更多示例**
  - 电商订单全流程示例（含状态机 + 扩展点 + 事件溯源）
  - 多租户 SaaS 示例
  - 事件驱动微服务示例（Nacos + RocketMQ + Seata）

---

### v2.0.0（2026 Q2）- LTS

**主题：企业级能力升级，首个长期支持版本**

v2.0.0 是首个 **LTS（Long Term Support）** 版本，将提供至少 18 个月的维护支持。引入企业级核心能力，适配复杂业务场景。

> [!WARNING]
> v2.0.0 含不兼容变更（如部分接口签名调整、包结构调整），将提供详细迁移指南。

#### 计划特性

- **Sa-Token 深度集成**
  - 内置 Sa-Token 自动配置，开箱即用的认证授权
  - 与 `SecurityContext` / `SecurityUtils` 深度打通，注解鉴权 + 会话治理
  - 提供 RBAC / ABAC 权限模型模板

- **Seata TCC 模式封装**
  - 封装 TCC（Try-Confirm-Cancel）模式，降低分布式事务接入成本
  - 注解式声明 TCC 接口，自动生成补偿逻辑骨架
  - 与聚合根 / 领域事件协同，保证最终一致性

- **多租户支持**
  - 内置多租户数据隔离（共享数据库 / 独立 Schema / 独立数据库）
  - `SecurityContext` 携带 `tenantId`，MyBatis-Plus 自动租户过滤
  - 租户级缓存命名空间隔离

- **GraphQL 支持**
  - 提供 GraphQL 查询层，与 CQRS 的 Query 侧融合
  - 声明式 Schema 定义，自动对接 QueryHandler
  - 支持数据加载器（DataLoader）解决 N+1 问题

- **反应式编程支持**
  - 提供 `ReactiveCommandBus` / `ReactiveQueryBus`
  - 适配 Spring WebFlux 与虚拟线程（Virtual Thread）
  - 反应式仓储抽象（`ReactiveRepository`）

#### LTS 支持策略

| 版本 | 支持周期 | 维护内容 |
|------|----------|----------|
| **v2.0.0 LTS** | 发布后 18 个月 | Bug 修复、安全补丁、依赖升级 |
| v1.x | v2.0.0 发布后 6 个月 | 仅安全补丁 |

---

## 🚧 进行中

当前正在开发的工作项（按优先级排序）：

| 工作项 | 负责人 | 进度 | 预计完成 |
|--------|--------|------|----------|
| 扩展点机制文档完善 | — | 🟡 70% | 2026 Q3 |
| 状态机使用示例 | — | 🟡 50% | 2026 Q3 |
| 多级缓存一致性方案（Pub/Sub 失效） | — | 🔴 规划中 | 2026 Q4 |
| 动态 API Controller 原型验证 | — | 🔴 调研中 | 2026 Q4 |
| Maven Archetype 脚手架 | — | 🔴 规划中 | 2026 Q4 |

> [!NOTE]
> 进度图例：🟢 已完成 / 🟡 进行中 / 🔴 未开始

---

## 📋 待办列表（投票决定优先级）

以下特性已列入候选，**优先级由社区投票决定**。请在 [GitHub Discussions](https://github.com/dddjava/dddjava/discussions) 的 `#roadmap` 标签下投票。

### 高票候选

- [ ] **批处理任务框架**：内置分片 / 重试 / 监控的批处理抽象
- [ ] **数据权限框架**：行级 / 字段级数据权限控制
- [ ] **审计日志增强**：自动记录实体变更历史（谁在何时改了什么）
- [ ] **API 限流增强**：基于 Sentinel 的多维度限流（用户 / IP / 接口）
- [ ] **WebSocket 实时推送**：内置 WebSocket + STOMP 支持，简化实时通信
- [ ] **文件存储抽象**：统一本地 / OSS / MinIO / S3 的文件操作接口

### 中票候选

- [ ] **定时任务调度**：集成 XXL-Job 或内置轻量调度器
- [ ] **数据导入导出**：Excel / CSV 批量导入导出工具
- [ ] **国际化（i18n）**：多语言异常消息与业务文案
- [ ] **API 版本管理**：多版本接口共存与平滑迁移
- [ ] **灰度发布支持**：基于扩展点的灰度路由
- [ ] **监控指标导出**：Micrometer + Prometheus 集成

### 低票候选

- [ ] **代码生成器 IDE 插件**：IntelliJ IDEA 插件，可视化生成 DDD 代码
- [ ] **管理后台脚手架**：内置 RBAC 管理后台模板
- [ ] **CLI 工具**：命令行创建聚合根 / 仓储 / 事件等脚手架代码
- [ ] **区块链存证示例**：领域事件上链存证的最佳实践

> [!TIP]
> 想要某个特性尽快排上？去 Discussions 给它点赞 👍，票数越高优先级越高。也可以认领实现，加速落地。

---

## 💡 已否决的提案

以下提案经过社区讨论后**已否决**，不会纳入路线图。记录否决原因以避免重复讨论。

| 提案 | 否决原因 | 替代方案 |
|------|----------|----------|
| **集成 Spring Security 作为默认安全框架** | Spring Security 过重，且与 Sa-Token 生态冲突；DDDJava 保持安全框架无关 | 提供 `SecurityContext` 抽象，由用户自行桥接任意安全框架 |
| **内置 ORM 框架（替代 MyBatis-Plus）** | 自研 ORM 维护成本高，且 MyBatis-Plus 已足够优秀 | 继续基于 MyBatis-Plus，保持仓储抽象的可替换性 |
| **强制 GraphQL 替代 REST** | REST 仍是主流，GraphQL 学习成本高 | REST 为默认，GraphQL 作为 v2.0.0 可选支持 |
| **集成 Netty 自研 RPC** | 已有 gRPC / Feign / Dubbo 等成熟方案 | 提供远程调用抽象，由用户选择具体 RPC 框架 |
| **内置前端框架** | 框架职责应聚焦后端 | 不提供前端，但提供 OpenAPI 文档便于前端对接 |
| **支持 JDK 8 / 11 / 17** | 虚拟线程、Record、模式匹配等 JDK 21 特性是核心优势 | 仅支持 JDK 21+，拥抱新特性 |
| **废弃 CQRS 改用单一模型** | CQRS 是 DDDJava 的核心差异化能力 | 继续维护 CQRS，并增强其易用性 |

> [!NOTE]
> 如果你不同意某个否决决定，可以在 Discussions 中发起讨论，提供新的论据。充分的社区共识可以重新评估。

---

## 🤝 如何参与规划讨论

DDDJava 的路线图由社区共同决定。以下是参与方式：

### 1. 投票决定优先级

在 [GitHub Discussions](https://github.com/dddjava/dddjava/discussions) 的 `#roadmap` 标签下，对待办列表中的特性用 👍 投票。每月统计票数，调整优先级。

### 2. 提出新特性提案

在 Discussions 中使用「Feature Proposal」模板发起提案，说明：

- 要解决的问题（Pain Point）
- 提议的解决方案
- 是否有替代方案
- 是否愿意参与实现

提案经社区讨论 + Maintainer 评审后，可能进入待办列表。

### 3. 认领实现

看到待办列表中想要的特性？直接认领实现！在对应 Issue 下留言「I'd like to work on this」，Maintainer 会与你对接细节。详见 [贡献指南](../CONTRIBUTING.md)。

### 4. 参与版本评审

每个版本发布前会召开线上评审会（通过 Discussions 公告），讨论版本范围与时间节点。欢迎参与。

### 5. 反馈使用体验

在实际项目中使用 DDDJava 后，欢迎反馈：

- 哪些特性很好用，希望增强
- 哪些特性缺失，阻碍了采用
- 文档哪里不清楚
- 性能 / 稳定性问题

你的反馈是路线图调整的核心依据。

---

### 决策流程

```
社区提案 → Discussions 讨论 → Maintainer 评审
    ↓                              ↓
  进入待办列表 ← ← ← ← ← ← 投票决定优先级
    ↓
  认领实现 → PR Review → 合并发布
```

> [!IMPORTANT]
> 路线图是「方向指引」而非「合同」。实际发布内容与时间可能因社区贡献、技术调研结果而调整。我们会保持透明，及时更新本文件。

---

<p align="center">
  <em>DDDJava 的未来，由每一位使用者共同塑造。</em><br>
  <em>— DDDJava Team</em>
</p>
