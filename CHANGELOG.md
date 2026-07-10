# 更新日志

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