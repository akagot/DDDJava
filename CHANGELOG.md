# 更新日志

本项目遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/) 格式，版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [Unreleased]

本次升级新增扩展点机制、状态机模块及多项领域模型增强，完善文档体系与社区治理基础设施。

### Added

#### 新模块

- **扩展点机制模块（`dddjava-extensions`）**：参考 alibaba/COLA 设计，提供 `@Extension` + `BizScenario` + `ExtensionExecutor` 多业务场景路由能力，支持四级回退（精确 → 用例默认 → 业务默认 → 全局默认）。
- **状态机模块（`dddjava-statemachine`）**：COLA 风格链式 API，支持外部转换（`externalTransition`）与内部转换（`internalTransition`），含 `StateMachineBuilder` / `StateHelper` / `Transition` / `StateMachineFactory`。

#### 领域模型增强

- `SysException`：系统异常基类，与 `BusinessException` 平级，区分技术性异常（DB 超时、RPC 失败）与业务异常，携带 `code` 与 `data` 诊断字段。
- `SoftDeletableAggregateRoot`：软删除聚合根基类，`softDelete()` 幂等标记删除并支持注册领域事件，配合 MyBatis-Plus 逻辑删除插件。
- `Identifier<T>`：强类型 ID 基类（Strong Typed ID 模式），编译期阻止不同类型 ID 误用，泛型承载 `Long` / `String`。
- `Money`：金额值对象，基于 `BigDecimal` 运算，内置加 / 减 / 乘运算与币种一致性校验，跨币种运算抛 `ValidationException`。
- `AbstractSpecification`：规约模式骨架实现（模板方法），支持 `and` / `or` / `not` 链式组合，可被仓储翻译为查询条件。

#### 基础设施增强

- `WorkerIdProvider` 多策略：`IpWorkerIdProvider`（基于 IP 派生，无外部依赖）+ `RedisWorkerIdProvider`（Redis 原子分配 + 心跳续约 + 时钟回拨借换处理）。
- `MultiLevelCacheService`：L1（Caffeine）+ L2（Redis）两级缓存，自动降级（Redis 不可用回退 Caffeine），L1 TTL 上限 5 分钟兜底一致性。
- `@CatchAndLog`：异常捕获与日志记录注解（COLA 风格），支持 `rethrow` 控制是否重新抛出，配合 `CatchAndLogAspect` 切面。
- `SecurityUtils`：安全工具类，基于 `SecurityContextHolder`（ThreadLocal）提供当前用户 / 权限访问，支持 Sa-Token 桥接。
- `TraceIdUtils`：链路追踪工具，基于 SLF4J MDC 生成 / 存取 / 清理 traceId，配合 `TraceIdFilter` 实现 HTTP 全链路追踪。

#### CI/CD 与社区治理

- GitHub Actions CI/CD 流水线：`ci.yml`（构建测试）、`archunit-check.yml`（架构守卫）、`codeql.yml`（安全扫描）、`release.yml`（发布）。
- Issue 模板（`.github/ISSUE_TEMPLATE/`）：bug_report / feature_request / question 三类模板 + config.yml。
- PR 模板（`.github/PULL_REQUEST_TEMPLATE.md`）：规范化 PR 描述。
- `CODEOWNERS`：代码所有者配置，自动触发 review。
- `dependabot.yml`：依赖自动更新配置。

#### 文档

- 中英文 README：双语 README，国际化支持。
- `docs/QUICKSTART.md`：快速上手指南。
- `docs/COMPARISON.md`：与主流框架对比文档。
- `docs/FAQ.md`：常见问题（29 个问题，覆盖入门 / 架构 / 使用 / 部署 / 社区五篇）。
- `docs/ROADMAP.md`：项目路线图（v1.0.0 ~ v2.0.0 LTS 四版本规划）。
- `ARCHITECTURE.md` 升级：新增模块依赖图、扩展点机制设计、状态机设计、多级缓存架构、架构守卫详解、WorkerId 分配策略、TraceId 全链路追踪 7 个章节。
- `DDD_QUICK_REFERENCE.md` 升级：新增扩展点、状态机、多级缓存、SysException、强类型 ID、软删除聚合根 6 个速查。

### Changed

- **DDDJava 核心模块编译兼容性**：调整 `dddjava-core` 中部分内部实现，确保 JDK 21 + Spring Boot 3.5.0 下全模块编译通过，无未使用导入与告警。
- **接口签名一致性**：统一 `CommandBus` / `QueryBus` / `EventBus` / `MessageProducer` 等核心接口的方法签名与泛型约束，保证接口与实现的类型安全。
- **Maven Wrapper**：引入 `mvnw` / `mvnw.cmd` 及 `.mvn/` 配置，统一构建环境，无需本地预装 Maven。

### Fixed

- `SpringCommandBusImpl` 接口签名不匹配：修正 `CommandBus` 接口与 `SpringCommandBusImpl` 实现的方法签名差异，确保命令分发类型安全。
- `SpringEventBusImpl` 接口签名不匹配：修正 `EventBus` 接口与 `SpringEventBusImpl` 实现的泛型与方法签名，事件分发与订阅类型一致。
- `DefaultMessageProducerImpl` 接口签名不匹配：修正 `MessageProducer` 接口与 `DefaultMessageProducerImpl` 实现的签名差异，消息发送 API 一致。

## [1.0.0-SNAPSHOT] - 2026-07-10

### 🎉 首个版本发布

DDDJava 框架首次发布，基于 Spring Boot 3.5.0 + Spring Cloud Alibaba 2025.0.0.0 + JDK 21。

### ✨ 核心功能

- **DDD 四层架构支持**
  - `AggregateRoot`：聚合根基类，内置领域事件管理
  - `ValueObject`：值对象基类，不可变设计
  - `BaseRepository`：仓储接口抽象
  - `@DomainService` / `@ApplicationService`：清晰的职责划分

- **CQRS 命令查询分离**
  - `CommandBus`：命令总线，自动发现 CommandHandler
  - `QueryBus`：查询总线，支持结果缓存
  - `BaseCommand` / `BaseQuery`：命令/查询基类

- **领域事件**
  - `DomainEvent`：领域事件接口
  - `DomainEventPublisher`：事件发布器
  - `@DomainEventSubscriber`：事件订阅注解

- **统一响应模型**
  - `R<T>`：统一 API 响应格式
  - `PageResult<T>`：统一分页结果
  - 全局异常处理，自动包装
  - TraceId 全链路追踪

- **基础设施自动化**
  - MyBatis-Plus 集成（分页、乐观锁、自动填充）
  - Redis + Caffeine 二级缓存，自动降级
  - Redisson 分布式锁，本地锁降级
  - RocketMQ 消息队列，进程内事件降级
  - SpringDoc OpenAPI 文档自动配置

- **注解与 AOP**
  - `@Log`：方法日志切面
  - `@RateLimiter`：接口限流切面
  - `@EnableDDDJava`：一键启用框架

- **示例应用**
  - 完整的用户管理 CRUD 模块
  - DDD 四层架构最佳实践
  - H2 内存数据库，开箱即用

### 🛠️ 技术栈

| 组件 | 版本 |
|------|------|
| Java | 21 LTS |
| Spring Boot | 3.5.0 |
| Spring Cloud | 2025.0.0 |
| Spring Cloud Alibaba | 2025.0.0.0 |
| Nacos | 3.0.3 |
| Sentinel | 1.8.9 |
| Seata | 2.5.0 |
| RocketMQ | 5.3.1 |
| MyBatis-Plus | 3.5.9 |
| SpringDoc | 2.7.0 |
| Hutool | 5.8.32 |
| Lombok | 1.18.36 |
| MapStruct | 1.6.3 |