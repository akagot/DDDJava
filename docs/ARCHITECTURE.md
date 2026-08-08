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

---

## 模块依赖关系图

DDDJava 采用多模块 Maven 结构，模块间依赖严格遵循单向原则，避免循环依赖。

### 模块拓扑

```mermaid
graph TD
    DEP[dddjava-dependencies<br/>BOM 版本管理]
    CORE[dddjava-core<br/>核心框架]
    EXT[dddjava-extensions<br/>扩展点机制]
    SM[dddjava-statemachine<br/>状态机]
    STARTER[dddjava-spring-boot-starter<br/>自动配置]
    WEB[dddjava-spring-boot-starter-web<br/>Web 自动配置]
    EX[dddjava-example<br/>示例应用]

    DEP -.->|版本管理| CORE
    DEP -.->|版本管理| EXT
    DEP -.->|版本管理| SM
    CORE --> EXT
    CORE --> SM
    CORE --> STARTER
    STARTER --> WEB
    CORE --> EX
    STARTER --> EX
    WEB --> EX
```

### ASCII 依赖图

```
                         ┌──────────────────────┐
                         │ dddjava-dependencies │  ← BOM（仅版本管理，不含代码）
                         └──────────┬───────────┘
                                    │ 管理所有模块版本
              ┌─────────────────────┼─────────────────────┐
              ▼                     ▼                     ▼
   ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
   │   dddjava-core   │  │dddjava-extensions│  │dddjava-statemachine│
   │  核心框架（DDD）  │←─│   扩展点机制     │  │    状态机        │
   │                  │←─│                  │  │                  │
   └────────┬─────────┘  └──────────────────┘  └──────────────────┘
            │                      ↑                      ↑
            ▼                      │                      │
   ┌──────────────────┐            │                      │
   │dddjava-spring-   │            │                      │
   │boot-starter      │────────────┘──────────────────────┘
   │ 自动配置         │
   └────────┬─────────┘
            ▼
   ┌──────────────────┐
   │dddjava-spring-   │
   │boot-starter-web  │
   │ Web 自动配置     │
   └────────┬─────────┘
            ▼
   ┌──────────────────┐
   │ dddjava-example  │  ← 聚合以上所有模块
   │ 示例应用         │
   └──────────────────┘
```

### 依赖原则

| 原则 | 说明 |
|------|------|
| **BOM 统一版本** | `dddjava-dependencies` 集中管理所有第三方与内部模块版本，子模块不声明版本号 |
| **core 为基石** | 所有功能模块依赖 `dddjava-core`，但 core 不反向依赖任何模块 |
| **starter 聚合** | `dddjava-spring-boot-starter` 聚合 core + extensions + statemachine 的自动配置 |
| **无循环依赖** | ArchUnit 的 `beFreeOfCycles` 规则保证模块间无环 |

> [!NOTE]
> `dddjava-extensions` 与 `dddjava-statemachine` 是**可选模块**，不引入则对应能力不可用，但不影响 core 的核心 DDD 能力。

---

## 扩展点机制设计（@Extension 路由原理）

扩展点机制是 DDDJava 应对「多业务场景差异化」的核心能力，参考 alibaba/COLA 的 Extension 设计思想，实现按业务场景的动态路由。

### 核心组件

| 组件 | 职责 |
|------|------|
| `ExtensionPoint` | 扩展点根接口（空标记），所有扩展点接口继承自它 |
| `Extension` | 扩展实现注解，声明 `bizId` / `useCase` / `scenario` 三维业务场景 |
| `BizScenario` | 业务场景三元组，作为路由定位键 |
| `ExtensionExecutor` | 执行器，按场景路由到匹配的扩展实现 |

### 注册流程

```
Spring 容器启动
       │
       ▼
ExtensionExecutorImpl.init()  (@PostConstruct)
       │
       ├─ 1. 扫描所有 @Extension Bean
       │
       ├─ 2. 读取注解构造 BizScenario(bizId, useCase, scenario)
       │
       ├─ 3. 遍历 Bean 实现的接口，识别 ExtensionPoint 子接口
       │
       └─ 4. 注册到二级注册表：
              Map<扩展点Class, Map<场景身份, 实现实例>>
              （冲突检测：同场景同扩展点重复注册抛异常）
```

### 路由原理（四级回退）

`ExtensionExecutorImpl.locate()` 在查找扩展实现时，按以下优先级**逐级回退**，命中即返回：

```
传入 BizScenario("order", "price", "vip")
                    │
    ┌───────────────┼───────────────────────────┐
    ▼               ▼                           ▼
 ①精确匹配     ②用例默认                  ③业务默认            ④全局默认
 order#price#vip  order#price#DEFAULT      order#DEFAULT#DEFAULT  DEFAULT#DEFAULT#DEFAULT
   │               │                           │                    │
   ▼               ▼                           ▼                    ▼
 命中→返回      未命中→继续               未命中→继续            兜底返回
```

```java
// 候选身份生成顺序
private List<String> candidateIdentities(BizScenario bizScenario) {
    return List.of(
        new BizScenario(bizId, useCase, scenario).getUniqueIdentity(),         // ① 精确
        new BizScenario(bizId, useCase, BizScenario.DEFAULT).getUniqueIdentity(), // ② 用例默认
        new BizScenario(bizId, BizScenario.DEFAULT, BizScenario.DEFAULT).getUniqueIdentity(), // ③ 业务默认
        BizScenario.defaultScenario().getUniqueIdentity()                       // ④ 全局默认
    );
}
```

### 设计要点

- **调用方零感知**：只依赖扩展点接口，不感知具体业务实现，符合开闭原则（OCP）。
- **默认兜底**：未指定场景的 `@Extension` 作为全局默认，保证总有实现可用。
- **冲突即失败**：同扩展点同场景重复注册时抛 `IllegalStateException`，避免路由歧义。
- **线程安全**：注册表使用 `ConcurrentHashMap`，构建后只读，支持并发路由。

> [!TIP]
> 详见 [扩展点机制速查](./DDD_QUICK_REFERENCE.md#扩展点机制速查) 与 [FAQ - 如何使用扩展点](./FAQ.md#如何使用扩展点机制)。

---

## 状态机设计（StateHelper + Transition 结构）

DDDJava 内置轻量级状态机，采用 COLA 风格的链式 API，支持外部转换与内部转换，适用于复杂状态流转场景。

### 核心结构

```
StateMachine
    │
    ├── machineId: String                    ← 状态机标识
    ├── stateMap: Map<State, StateHelper>    ← 源状态 → 状态节点
    └── failCallback: FailCallback           ← 处理失败回调
            │
            ▼
        StateHelper（状态节点）
            ├── stateId: S                       ← 该节点对应的状态
            └── eventTransitions: Map<E, List<Transition>>  ← 事件 → 转换列表
                    │
                    ▼
                Transition（转换规则）
                    ├── sourceState: S      ← 源状态
                    ├── event: E            ← 触发事件
                    ├── targetState: S      ← 目标状态
                    ├── condition: Condition ← 触发条件
                    ├── action: Action       ← 转换动作
                    └── type: Type           ← EXTERNAL / INTERNAL
```

### 转换类型

| 类型 | 含义 | 状态变化 | 典型场景 |
|------|------|----------|----------|
| `EXTERNAL` | 外部转换 | 源状态 ≠ 目标状态，状态真实变化 | 待支付 → 已支付 |
| `INTERNAL` | 内部转换 | 源状态 = 目标状态，仅执行动作 | 已支付状态下重复支付，仅记录日志 |

### 触发流程（fire）

```java
public S fire(S sourceState, E event, C context) {
    StateHelper<S, E, C> stateHelper = stateMap.get(sourceState);
    if (stateHelper == null) {
        failCallback.onFail(sourceState, event, context);  // 未知状态，回调降级
        return sourceState;
    }
    for (Transition<S, E, C> t : stateHelper.getEventTransitions(event)) {
        if (t.transit(context)) {                    // 条件满足？
            t.getAction().execute(sourceState, event, context);  // 执行动作
            return t.getTargetState();               // 返回目标状态
        }
    }
    failCallback.onFail(sourceState, event, context); // 无匹配转换，回调降级
    return sourceState;                              // 状态不变
}
```

### 设计要点

- **同一状态同一事件可绑多条转换**：按注册顺序依次评估，首个满足条件者生效。
- **构建后不可变**：状态机构建后转换表只读，`fire` 仅做读操作，线程安全。
- **失败回调可定制**：通过 `setFailCallback` 设置非法流转的降级处理（如抛异常、记日志）。
- **工厂集中管理**：`StateMachineFactory` 按 `machineId` 存取多套状态机（订单、支付、审批等）。

> [!TIP]
> 详见 [状态机速查](./DDD_QUICK_REFERENCE.md#状态机速查) 与 [StateMachineBuilder 源码](../dddjava-statemachine/src/main/java/com/dddjava/statemachine/StateMachineBuilder.java)。

---

## 多级缓存架构（L1/L2 + 降级策略）

`MultiLevelCacheService` 采用 **L1 本地缓存 + L2 分布式缓存** 两级架构，兼顾性能与一致性，并具备自动降级能力。

### 两级缓存架构

```
                     读取请求 (get)
                          │
                          ▼
                ┌──────────────────┐
                │  L1: Caffeine    │  ← 进程内本地缓存（纳秒级）
                │  最大 10000 条    │
                │  TTL ≤ 5 分钟    │
                └────────┬─────────┘
                    命中? │
              ┌──────────┴──────────┐
            是 ▼                    否 ▼
        直接返回          ┌──────────────────┐
                          │  L2: Redis       │  ← 分布式缓存（毫秒级）
                          │  全集群共享       │
                          │  TTL 10~60 分钟  │
                          └────────┬─────────┘
                              命中? │
                        ┌──────────┴──────────┐
                      是 ▼                    否 ▼
                  回填 L1 后返回            返回 null
```

### 读写流程

| 操作 | L1（Caffeine） | L2（Redis） | 说明 |
|------|---------------|-------------|------|
| **get** | 先查 L1 | L1 未命中查 L2 | L2 命中后回填 L1 |
| **set** | 写入 L1（TTL 取较小值） | 写入 L2 | L1 的 TTL 不超过 L2，避免本地持有过期数据 |
| **delete** | 删除 L1 | 删除 L2 | 保证一致性 |
| **expire** | 失效 L1 | 刷新 L2 TTL | L1 由下次读取回填 |

### 自动降级策略

```
L2(Redis) 不可用？
    ├─ 是 → 捕获异常，降级为仅使用 L1，记录 WARN 日志，服务不中断
    └─ 否 → 正常读写 L2

L1(Caffeine) 异常？
    └─ 是 → 降级为仅使用 L2

序列化失败？
    └─ 是 → 记录错误日志，按缓存未命中处理，不影响业务
```

### 缓存一致性策略

多级缓存的最大挑战是 **L1 各节点独立导致的数据不一致**。DDDJava 提供三种策略：

| 策略 | 一致性 | 复杂度 | 适用场景 |
|------|--------|--------|----------|
| **短 TTL 兜底**（默认） | 最终一致（≤5 分钟） | 低 | 容忍短暂不一致的大多数场景 |
| **主动失效**（推荐扩展） | 准实时 | 中 | 数据变更时通过 Redis Pub/Sub 广播失效 L1 |
| **Canal 监听 binlog** | 准实时 | 高 | 不侵入业务，监听 DB 变更精准失效 |

### 启用条件

当类路径**同时存在** `StringRedisTemplate`（Redis）与 `Cache`（Caffeine）时自动生效。仅有一方时使用对应的单级实现。

> [!WARNING]
> L1 的 TTL 上限为 5 分钟（`L1_TTL_CAP_MILLIS`），即使 L2 设置更长 TTL，L1 也不会持有数据超过 5 分钟，这是最终一致性的兜底保障。

---

## 架构守卫（ArchUnit 规则详解）

DDDJava 使用 [ArchUnit](https://www.archunit.org/) 在测试阶段自动验证架构合规性，防止代码随演进腐化。测试位于 `dddjava-core/src/test/.../ArchitectureTest.java`。

### 守卫规则一览

| 规则 | 验证内容 | 违反后果 |
|------|----------|----------|
| **领域层不依赖应用层** | `..domain..` 不依赖 `..application..` | 测试失败 |
| **领域层不依赖基础设施层** | `..domain..` 不依赖 `..infrastructure..` | 测试失败 |
| **领域层不依赖 Spring** | `..domain..` 不依赖 `org.springframework..` | 测试失败 |
| **Controller 命名规范** | `@RestController` 类以 `Controller` 结尾 | 测试失败 |
| **Service 命名规范** | `@Service` 类以 `Service` 结尾 | 测试失败 |
| **领域服务用 @DomainService** | `..domain..` 下 Service 类标注 `@DomainService` | 测试失败 |
| **应用服务用 @ApplicationService** | `..application..` 下 Service 类标注 `@ApplicationService` | 测试失败 |
| **仓储接口在领域层** | `*Repository` 接口位于 `..domain.repository..` | 测试失败 |
| **无循环依赖** | 模块切片无环 | 测试失败 |

### 核心规则示例

```java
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
```

### CI/CD 集成

架构测试通过 GitHub Actions 在每次 PR 时自动执行（`.github/workflows/archunit-check.yml`），违反规则的 PR 无法合并，从流程上保证架构不腐化。

> [!NOTE]
> 框架自身的 `core` 模块中基础设施实现在 core 内（设计需要），因此部分规则对框架自身使用 `allowEmptyShould(true)` 宽松处理，主要作为**业务项目的架构测试模板**。

---

## WorkerId 分配策略（IP / Redis）

雪花算法（`SnowflakeIdGenerator`）依赖全局唯一的 `workerId`（5 bit，0~31）。DDDJava 将获取策略抽象为 `WorkerIdProvider` 接口，提供两种实现。

### 策略对比

| 维度 | `IpWorkerIdProvider` | `RedisWorkerIdProvider` |
|------|----------------------|-------------------------|
| 依赖 | 无（纯本地计算） | Redis |
| 唯一性保证 | 不保证（≤32 节点大概率不冲突） | 保证（SETNX 原子抢占） |
| 动态扩缩容 | 不支持（IP 变化则漂移） | 支持（TTL + 心跳续约） |
| 时钟回拨处理 | 无 | 有（借换 workerId） |
| 适用场景 | 单机房、节点少、IP 稳定 | 大规模集群、K8s 动态调度 |

### IpWorkerIdProvider 派生算法

```
本机 IPv4: 192.168.1.100  →  字节 [192, 168, 1, 100]
                                      ↓ 取最后两字节
                          b3=1, b4=100
                                      ↓ 异或后取低 5 位
                          (1 ^ 100) & 0x1F = 97 & 31 = 1
                                      ↓
                          workerId = 1
```

### RedisWorkerIdProvider 分配流程

```
节点启动
    │
    ▼
getWorkerId() 首次调用
    │
    ├─ 1. 从 0 开始遍历 [0, 31]
    │
    ├─ 2. SETNX snowflake:worker:slot:{candidate} {nodeId} TTL=60s
    │      （原子抢占，成功则占用该槽位）
    │
    ├─ 3. 抢占成功 → 缓存 workerId，返回
    │      抢占失败 → 尝试下一个 candidate
    │
    └─ 4. 全部占用 → 抛 IllegalStateException

运行期
    │
    ├─ 心跳续约 renew(): 每 TTL/3 周期刷新 TTL，节点存活期间不释放
    │
    ├─ 记录时间戳 recordLastTimestamp(): 用于时钟回拨检测
    │
    └─ 时钟回拨处理 reallocateWorkerId():
         检测到 currentTime < lastTimestamp
            → 释放当前 workerId
            → 申请新 workerId（时间戳从当前重新开始，避免重复）
```

### 时钟回拨问题

雪花算法依赖单调递增的时间戳。当时钟回拨（NTP 同步、人为调整、VM 迁移）时，可能生成重复 ID。`RedisWorkerIdProvider` 通过**借换 workerId** 解决：新 workerId 的时间戳从回拨后的当前时间开始，与旧 workerId 的历史时间戳不重合。

> [!IMPORTANT]
> K8s 环境下 Pod 副本数可能超过 32，此时 `IpWorkerIdProvider` 必然冲突，必须使用 `RedisWorkerIdProvider`。详见 [FAQ - 部署到 K8s](./FAQ.md#部署到-k8s-有什么注意点)。

---

## TraceId 全链路追踪流程

DDDJava 基于 SLF4J MDC（Mapped Diagnostic Context）实现全链路追踪，一次请求在所有日志中携带相同 traceId，实现「一点出问题，全链可追溯」。

### 追踪流程

```
HTTP 请求进入
    │
    ▼
TraceIdFilter（Web 层过滤器）
    │
    ├─ 1. 从请求头 X-Trace-Id 获取上游传递的 traceId
    │      无则生成新的（UUID 去连字符，32 位十六进制）
    │
    ├─ 2. TraceIdUtils.setTraceId(traceId) → 写入 MDC
    │
    ├─ 3. 请求处理（所有日志自动携带 [%X{traceId}]）
    │      │
    │      ├─ Controller
    │      ├─ ApplicationService
    │      ├─ DomainService
    │      ├─ Repository（SQL 日志）
    │      └─ 远程调用（传递 X-Trace-Id 给下游）
    │
    └─ 4. 响应头回传 X-Trace-Id
           TraceIdUtils.clear() → 清理 MDC（防线程池复用串扰）
```

### 跨服务与跨线程传递

| 场景 | 传递方式 |
|------|----------|
| **跨服务（HTTP）** | 下游从请求头 `X-Trace-Id` 复用上游 traceId |
| **跨服务（MQ）** | 生产者将 traceId 写入消息头，消费者取出后 `setTraceId` |
| **跨线程（异步）** | 提交异步任务时捕获 traceId，子线程内 `setTraceId` + finally `clear` |
| **定时任务** | 任务入口 `TraceIdUtils.generateAndSet()`，结束 `clear()` |

### 日志模板配置

```xml
<!-- logback-spring.xml -->
<pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{traceId}] %-5level %logger{36} - %msg%n</pattern>
```

输出示例：

```
2026-08-08 10:30:45.123 [http-nio-8080-exec-1] [a1b2c3d4e5f67890] INFO  UserController - 创建用户
2026-08-08 10:30:45.125 [http-nio-8080-exec-1] [a1b2c3d4e5f67890] DEBUG UserApplicationService - 调用领域服务
2026-08-08 10:30:45.130 [http-nio-8080-exec-1] [a1b2c3d4e5f67890] DEBUG BaseRepositoryImpl - INSERT INTO user ...
```

### 核心组件

| 组件 | 职责 |
|------|------|
| `TraceIdUtils` | traceId 生成、存取、清理的静态工具类 |
| `TraceIdFilter` | Web 层过滤器，HTTP 请求入口设置 / 清理 traceId |
| `LogAspect` | 日志切面，方法级日志自动携带 traceId |

> [!WARNING]
> 异步线程中 MDC 不会自动传递，必须显式捕获并设置，否则异步日志的 traceId 为空。线程池建议配置 `TaskDecorator` 自动传递 MDC。

> [!TIP]
> v1.1.0 计划接入 SkyWalking，将 MDC traceId 与分布式追踪系统的 traceId 打通，实现跨服务拓扑可视化。详见 [路线图](./ROADMAP.md#v1102025-q4---计划中)。