# DDDJava 架构设计文档

## 设计理念

DDDJava 受 .NET Furion 框架的启发，核心理念是：

> **用户迫切需要什么，我们就提供什么。**

我们不是要做一个"大而全"的框架，而是要做一个**开箱即用、简单易懂、符合 DDD 最佳实践**的 Java 服务端框架。

## 架构总览

### 分层架构

```
┌──────────────────────────────────────────────────────────┐
│                    接口层 (Interfaces)                     │
│  · REST Controller（@RestController）                     │
│  · WebSocket Endpoint                                     │
│  · gRPC Service                                           │
│  · 定时任务（@Scheduled）                                  │
│                                                           │
│  职责：接收请求、参数校验、调用应用服务、返回响应              │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                    应用层 (Application)                    │
│  · ApplicationService（用例编排）                          │
│  · Command / CommandHandler（CQRS 写）                    │
│  · Query / QueryHandler（CQRS 读）                        │
│  · EventSubscriber（事件处理）                             │
│                                                           │
│  职责：用例编排、事务管理、权限校验、发布领域事件              │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                   领域层 (Domain) ★ 核心                    │
│  · AggregateRoot（聚合根）                                 │
│  · Entity（实体）                                          │
│  · ValueObject（值对象）                                   │
│  · DomainService（领域服务）                               │
│  · DomainEvent（领域事件）                                 │
│  · Repository Interface（仓储接口）                        │
│                                                           │
│  职责：业务规则、领域逻辑、不变性约束                        │
│  ⚠️ 不依赖任何框架或外部技术组件                            │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                 基础设施层 (Infrastructure)                 │
│  · RepositoryImpl（MyBatis-Plus）                         │
│  · CacheService（Redis / Caffeine）                       │
│  · MessageProducer（RocketMQ）                            │
│  · DistributedLock（Redisson）                            │
│  · SecurityContext（认证授权）                             │
│                                                           │
│  职责：技术实现、数据库访问、外部集成、消息处理               │
└──────────────────────────────────────────────────────────┘
```

### 依赖方向

核心原则：**依赖倒置（Dependency Inversion）**

```
Interfaces ──→ Application ──→ Domain ←── Infrastructure
                                    ↑
                          所有层都可以依赖领域层
                          领域层不依赖任何外层
```

- 领域层定义 Repository 接口
- 基础设施层实现 Repository 接口
- 应用层通过依赖注入使用 Repository（依赖倒置）
- 领域层是纯 POJO，零框架依赖

## 核心组件设计

### 1. 聚合根 (AggregateRoot)

```java
public abstract class AggregateRoot extends BaseEntity {
    // 领域事件集合
    private transient List<DomainEvent> events = new ArrayList<>();
    
    // 注册领域事件
    protected void registerEvent(DomainEvent event) { ... }
    
    // 获取并清空事件
    public List<DomainEvent> getEvents() { ... }
}
```

聚合根是 DDD 的核心概念：
- 每个聚合有一个聚合根，通过聚合根访问聚合内的实体
- 聚合根保证业务不变性
- 领域事件在聚合根中注册，在应用服务中发布

### 2. 值对象 (ValueObject)

```java
public abstract class ValueObject implements BaseVO {
    // equals 和 hashCode 基于所有字段
    // 不可变设计
}
```

值对象的特点：
- 没有唯一标识
- 不可变（通过 `withXxx()` 返回新对象）
- 被实体引用

### 3. 命令总线 (CommandBus)

```
用户请求 → Command → CommandBus → CommandHandler → 业务逻辑
```

- 命令（Command）是意图的表达
- 命令总线自动发现匹配的处理器
- 每个命令只有一个处理器

### 4. 查询总线 (QueryBus)

```
用户请求 → Query → QueryBus → QueryHandler → 查询结果（可缓存）
```

- 查询（Query）是数据请求
- 查询总线支持结果缓存
- 查询不修改数据

### 5. 领域事件 (DomainEvent)

```
聚合根注册事件 → 应用服务发布事件 → EventBus 分发 → 订阅者处理
```

- 领域事件是"已经发生的事实"
- 命名使用过去式：`UserCreatedEvent`
- 异步处理，不阻塞主流程

## 自动降级策略

DDDJava 的一大特色是**自动降级**：

```
有 Redis → 使用 Redis 缓存
没有 Redis → 自动降级为 Caffeine 本地缓存

有 Redisson → 使用 Redisson 分布式锁
没有 Redisson → 自动降级为本地 ReentrantLock

有 RocketMQ → 使用 RocketMQ 消息队列
没有 RocketMQ → 自动降级为进程内 Spring Event
```

这意味着：
- **开发环境**：零外部依赖，H2 数据库 + 本地缓存 + 本地锁，启动即用
- **测试环境**：根据需要引入外部组件
- **生产环境**：引入完整依赖，自动切换为分布式模式

## 技术选型理由

| 技术 | 选择理由 |
|------|----------|
| **JDK 21** | LTS 版本，虚拟线程、Record、模式匹配 |
| **Spring Boot 3.5.0** | 最新稳定版，Jakarta EE 10 |
| **Spring Cloud Alibaba** | 国产微服务全家桶，Nacos + Sentinel + Seata + RocketMQ |
| **MyBatis-Plus** | 增强 MyBatis，代码生成、分页、乐观锁 |
| **MapStruct** | 编译期生成映射代码，性能最优 |
| **Lombok** | 消除样板代码，代码更简洁 |
| **Hutool** | Java 工具类库，常用功能一应俱全 |
| **SpringDoc** | OpenAPI 3.0 文档，Swagger 3 替代 |
| **ArchUnit** | 架构守护，自动化验证分层依赖 |

## 与 Furion 的对比

| 特性 | Furion (.NET) | DDDJava (Java) |
|------|---------------|----------------|
| 动态 API 控制器 | `[DynamicApiController]` | 暂无（Spring 本身已足够灵活） |
| 一键启动 | `Serve.Run()` | Spring Boot 自启动 |
| 统一响应 | 有 | `R<T>` |
| DDD 支持 | 有 | 原生支持（聚合根、值对象、领域事件） |
| CQRS | 无 | 内置命令/查询总线 |
| 自动降级 | 无 | Redis/Caffeine、Redisson/Local、RocketMQ/Event |
| 文档 | 400 万字 | 持续完善中 |
| 开源协议 | MIT | MIT |