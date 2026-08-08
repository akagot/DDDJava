# 📊 DDDJava 与主流框架对比

> **定位声明**：本文档基于各框架**公开的真实数据**（截至 2025 年发布的版本与社区指标）进行客观对比。
> DDDJava 是一个**新生框架**，社区规模与成熟度尚不及文中若干成熟项目，本文不回避这一事实，
> 而是从**设计理念、架构能力、适用场景**等维度进行诚实的横向对照，帮助你在选型时做出判断。

---

## 📖 目录

- [概览：为什么需要对比](#-概览为什么需要对比)
- [对比对象列表](#-对比对象列表)
- [多维度对比表](#-多维度对比表)
- [选型决策树](#-选型决策树)
- [DDDJava 的差异化优势](#-dddjava-的差异化优势)
- [诚实说明：DDDJava 的局限](#-诚实说明dddjava-的局限)
- [相关链接](#-相关链接)

---

## 🔭 概览：为什么需要对比

Java 服务端生态极其繁荣，但"繁荣"本身也带来了**选择困难**：

- 🏗️ **架构层面**：有人需要 DDD 落地，有人只需要一个能跑的 CRUD 脚手架
- 🔐 **能力层面**：有人需要完整的权限认证体系，有人只需要轻量级鉴权
- 🌐 **部署层面**：有人单体即可，有人必须微服务全家桶
- 🧠 **学习层面**：有人追求零配置开箱即用，有人愿意为架构严谨性付出学习成本

没有一个框架能"通吃"所有场景。**对比的目的不是分高下，而是厘清每个框架的设计取向与边界**，让你根据自身团队的规模、业务复杂度和长期目标做出匹配。

> [!NOTE]
> 本文对比对象涵盖三类：①**通用应用框架**（Spring Boot 原生、COLA、DDDJava、Furion）；②**微服务脚手架/权限平台**（Pig、RuoYi-Cloud、mall-swarm）；③**垂直能力框架**（Sa-Token）。它们解决的问题层次不同，对比时请结合自身需求权重解读。

---

## 🗂️ 对比对象列表

| # | 框架 | 仓库 | 类型 | 一句话定位 |
|---|------|------|------|------------|
| 1 | **Spring Boot Starter（原生）** | spring-projects/spring-boot | 通用基础框架 | Java 生态的事实标准，一切脚手架的地基 |
| 2 | **COLA** | alibaba/COLA | 应用架构框架 | 阿里出品的"整洁面向对象分层架构"，DDD/Clean Architecture 落地 |
| 3 | **RuoYi-Cloud** | yangzongzhuan/RuoYi-Cloud | 微服务脚手架 | 若依体系的微服务版，国内最流行的后台脚手架之一 |
| 4 | **Pig** | pig-mesh/pig | 微服务权限平台 | 基于 Spring Cloud + OAuth2 的 RBAC 权限管理平台 |
| 5 | **mall-swarm** | macrozheng/mall-swarm | 电商微服务系统 | mall 生态的微服务版，电商场景的完整落地方案 |
| 6 | **Sa-Token** | dromara/Sa-Token | 鉴权框架 | 轻量级 Java 权限认证框架，功能全面、上手极简 |
| 7 | **Furion** | monksoul/Furion | .NET 应用框架 | .NET 生态的"先知"框架，DDDJava 的设计灵感来源 |
| — | **DDDJava** | dddjava/dddjava | DDD + 微服务框架 | 本文主角，DDD + Spring Cloud Alibaba + CQRS 一体化框架 |

### 各对象基础信息（截至 2025 年公开数据）

> [!IMPORTANT]
> 以下 GitHub Star 数为**近似值**，会随时间变化。数据来源为各项目 GitHub/Gitee 主页及公开统计站点，采集于 2025 年中至 2026 年初。商业版本信息以各项目官网为准。

| 框架 | GitHub/Gitee Star | 最新版本 | License | 主语言 | 活跃度 |
|------|------------------|----------|---------|--------|--------|
| Spring Boot | ~76k+（GitHub） | 3.5.x（2025） | Apache-2.0 | Java | 极高（Spring 官方维护） |
| COLA | ~12.8k（GitHub） | v5.0.0（2024-06） | LGPL-2.1 | Java | 中（阿里个人维护，迭代趋缓） |
| RuoYi-Cloud | ~1.2k（GitHub）/ Gitee 生态 17k+ forks | v3.6.8（2026-03） | MIT | Java | 高（社区生态庞大） |
| Pig | ~6.7k（GitHub） | v4.1.0（2026-07） | Apache-2.0 | Java | 高（开源 + 商业双版本） |
| mall-swarm | 属 mall 生态（mall 单体 ~84.4k） | Spring Cloud 2025 + Boot 3.5（2026-05） | Apache-2.0 | Java | 高（macrozheng 持续维护） |
| Sa-Token | ~19k（GitHub） | v1.42.0（2025-04） | Apache-2.0 | Java | 极高（dromara 基金会，迭代活跃） |
| Furion | ~2.2k+（GitHub）/ Gitee 高热度 | v4.9.9.66（2026-08） | MIT + Apache-2.0 | C#/.NET | 极高（NuGet 下载 2140 万+） |
| DDDJava | 新生（起步阶段） | 1.0.0-SNAPSHOT | MIT | Java | 建设中 |

> [!TIP]
> Star 数反映的是**社区关注度与历史沉淀**，并不直接等同于"技术先进性"或"是否适合你"。Spring Boot 之所以 Star 最高，是因为它是整个生态的基石；而 Furion 虽 GitHub Star 不算极高，但其 NuGet 下载量（2140 万+）证明在 .NET 圈的实际采用率非常可观。

---

## 📐 多维度对比表

### 维度一：架构理念与 DDD 支持

| 框架 | 架构理念 | DDD 支持 | 聚合根/值对象 | 仓储模式 | 领域事件 |
|------|----------|----------|---------------|----------|----------|
| Spring Boot 原生 | 约定优于配置，不强制架构 | ❌ 不内置，需自行实现 | ❌ | ❌ | ❌ |
| COLA | Clean Architecture + 分层 | ✅ 原生（架构核心） | ⚠️ 部分（需配合 Archetype） | ✅ Gateway | ✅ |
| RuoYi-Cloud | 传统三层（Controller-Service-Mapper） | ❌ 无 | ❌ | ❌ | ❌ |
| Pig | 微服务分层 + RBAC | ❌ 无（侧重权限治理） | ❌ | ❌ | ❌ |
| mall-swarm | 电商业务分层 | ❌ 无 | ❌ | ❌ | ❌ |
| Sa-Token | 单一职责（鉴权） | ➖ 不涉及 | ➖ | ➖ | ➖ |
| Furion | 极简 + 动态 API | ⚠️ 不内置 DDD，但架构开放 | ❌ | ❌ | ❌ |
| **DDDJava** | **DDD 四层 + CQRS** | **✅ 原生（框架核心）** | **✅ AggregateRoot/ValueObject** | **✅ 依赖倒置** | **✅ 内置管理** |

> [!NOTE]
> DDD 不是"银弹"。如果你的业务以表驱动 CRUD 为主（如大量后台管理系统），强行套 DDD 反而增加复杂度。COLA 与 DDDJava 适合**业务规则复杂、领域模型稳定演进**的系统。

### 维度二：CQRS 与读写分离

| 框架 | CQRS 支持 | 命令/查询总线 | 读写模型分离 | 查询缓存 |
|------|----------|---------------|--------------|----------|
| Spring Boot 原生 | ❌ | ❌ | ❌ | ❌ |
| COLA | ✅（Executors 命令执行器） | ✅ | ⚠️ 半分离 | ❌ |
| RuoYi-Cloud | ❌ | ❌ | ❌ | ❌ |
| Pig | ❌ | ❌ | ❌ | ❌ |
| mall-swarm | ❌ | ❌ | ❌ | ❌ |
| Sa-Token | ➖ | ➖ | ➖ | ➖ |
| Furion | ❌ | ❌ | ❌ | ❌ |
| **DDDJava** | **✅ 开箱即用** | **✅ CommandBus/QueryBus** | **✅** | **✅ QueryBus 自动缓存** |

### 维度三：微服务集成（Spring Cloud Alibaba 全家桶）

| 框架 | Nacos | Sentinel | Seata | RocketMQ | 一行依赖搞定 |
|------|-------|---------|-------|----------|--------------|
| Spring Boot 原生 | 需手动集成 | 需手动集成 | 需手动集成 | 需手动集成 | ❌ |
| COLA | ➖ 不内置 | ➖ | ➖ | ➖ | ❌（聚焦应用架构） |
| RuoYi-Cloud | ✅ | ✅ | ✅ | ⚠️ | ⚠️ 需逐个配置 |
| Pig | ✅ | ✅ | ✅ | ✅ | ⚠️ 需逐个配置 |
| mall-swarm | ✅ | ✅ | ✅ | ✅（RabbitMQ） | ⚠️ 需逐个配置 |
| Sa-Token | ➖ | ➖ | ➖ | ➖ | ➖ |
| Furion | ➖（.NET 生态） | ➖ | ➖ | ➖ | ➖ |
| **DDDJava** | **✅** | **✅** | **✅** | **✅** | **✅ Starter 自动装配** |

> [!TIP]
> DDDJava 的差异点在于：它把 Nacos/Sentinel/Seata/RocketMQ 的集成做成**自动装配 + 自动降级**——开发环境无 Redis 自动用 Caffeine、无 Redisson 自动用本地锁、无 RocketMQ 自动用进程内事件。这是多数脚手架没有的设计。

### 维度四：开发体验与自动化

| 框架 | 自动装配 | 统一响应模型 | 全局异常处理 | 链路追踪 traceId | OpenAPI 文档 |
|------|----------|--------------|--------------|------------------|--------------|
| Spring Boot 原生 | ✅（基础） | ❌ | ❌ | ❌ | ⚠️ 需集成 SpringDoc |
| COLA | ⚠️ 部分 | ✅ | ✅ | ❌ | ❌ |
| RuoYi-Cloud | ⚠️ | ✅ | ✅ | ❌ | ✅（Knife4j） |
| Pig | ✅ | ✅ | ✅ | ⚠️ | ✅ |
| mall-swarm | ⚠️ | ✅ | ✅ | ❌ | ✅ |
| Sa-Token | ✅（鉴权域） | ➖ | ➖ | ➖ | ➖ |
| Furion | ✅（极强） | ✅ | ✅ | ⚠️ | ✅ |
| **DDDJava** | **✅** | **✅ R\<T\>** | **✅ GlobalExceptionHandler** | **✅ TraceIdFilter** | **✅ SpringDoc** |

### 维度五：非功能性指标

| 框架 | 学习曲线 | 中文文档 | 商业支持 | 社区活跃度 | License 商用友好 |
|------|----------|----------|----------|------------|------------------|
| Spring Boot 原生 | 中（生态大） | ✅ 丰富 | ✅（商业版） | 极高 | ✅ Apache-2.0 |
| COLA | 中高（架构概念多） | ✅ | ❌ | 中 | ⚠️ LGPL-2.1（需注意传染性） |
| RuoYi-Cloud | 低 | ✅ 极全 | ❌ | 高 | ✅ MIT |
| Pig | 低中 | ✅ | ✅（pig4cloud 商业版） | 高 | ✅ Apache-2.0 |
| mall-swarm | 中（业务复杂） | ✅ | ❌ | 高 | ✅ Apache-2.0 |
| Sa-Token | 极低 | ✅ 极全 | ❌ | 极高 | ✅ Apache-2.0 |
| Furion | 低 | ✅ 极全 | ❌ | 极高 | ✅ MIT + Apache-2.0 |
| **DDDJava** | **中（DDD 概念）** | **✅ 保姆级** | **❌** | **起步阶段** | **✅ MIT** |

> [!WARNING]
> **关于 LGPL-2.1（COLA）**：LGPL 对"链接/依赖"方相对宽松，但对"修改并分发"有传染性要求。若你的项目需要对 COLA 源码进行修改并闭源分发，需谨慎评估合规义务。DDDJava 采用 MIT 协议，对商用最为宽松。

### 维度六：定位与适用场景速览

| 框架 | 核心定位 | 最适合的场景 |
|------|----------|--------------|
| Spring Boot 原生 | 基础设施 | 一切 Java 项目的起点 |
| COLA | 应用架构规范 | 中大型系统追求架构整洁、可复制 |
| RuoYi-Cloud | 后台脚手架 | 快速搭建后台管理系统、CRUD 为主的业务 |
| Pig | 权限管理平台 | 以 RBAC 权限为核心的企业级微服务 |
| mall-swarm | 电商系统 | 电商类业务，需要完整商城能力 |
| Sa-Token | 鉴权能力 | 任何需要登录/权限/SSO/OAuth2 的项目 |
| Furion | .NET 全栈框架 | .NET 生态的快速应用开发 |
| **DDDJava** | **DDD + 微服务一体化** | **业务复杂、领域模型需长期演进、希望 DDD 真正落地而非停留在 PPT** |

---

## 🌳 选型决策树

```
你要解决的核心问题是什么？
│
├─ 【鉴权/登录/权限】→ 需要的不是全栈框架，而是鉴权能力
│   └─ 选择 Sa-Token（轻量、功能全面、上手极简）
│
├─ 【快速搭建后台管理系统】→ 业务以 CRUD 为主，追求开箱即用
│   ├─ 需要电商能力？ → mall-swarm
│   ├─ 以 RBAC 权限为核心？ → Pig（有商业版兜底）
│   └─ 通用后台、社区大、够稳？ → RuoYi-Cloud（若依生态）
│
├─ 【追求架构整洁 / DDD 落地】→ 业务复杂，领域模型需长期演进
│   ├─ 已有阿里技术栈、倾向 Clean Architecture？
│   │   └─ COLA（注意 LGPL 协议与迭代节奏）
│   └─ 希望 DDD + CQRS + 微服务全家桶 + 自动降级一体化？
│       └─ DDDJava（适合愿意陪伴新框架成长的团队）
│
├─ 【.NET 生态】→ 跨语言选择
│   └─ Furion（DDDJava 的灵感来源，极简 + 动态 API）
│
└─ 【只要最纯粹的基础能力，自己掌控一切】
    └─ Spring Boot 原生
```

> [!TIP]
> 决策的关键不是"哪个框架最强"，而是"哪个框架的**设计取向**与你的**团队现状 + 业务特征**最匹配"。一个 CRUD 为主的后台系统套上 DDD 是过度设计；一个领域逻辑复杂的交易系统用纯脚手架则会演变成"大泥球"。

---

## 🌟 DDDJava 的差异化优势

在承认 DDDJava 社区规模尚小的前提下，以下是其**设计取向**上的真实差异化点：

### 1. DDD 与 CQRS 的"一体化"开箱即用

多数框架要么不做 DDD（RuoYi/Pig/mall），要么做了 DDD 但不含 CQRS（COLA）。DDDJava 把**聚合根、值对象、仓储、领域事件、命令总线、查询总线**做成一套连贯的抽象：

```java
// Command: 写操作走 CommandBus
CreateUserCommand cmd = new CreateUserCommand("张三", "pwd", "zhangsan@dddjava.dev");
UserDTO user = commandBus.dispatch(cmd);

// Query: 读操作走 QueryBus（自动缓存）
UserQuery query = new UserQuery("张三", null);
PageResult<UserDTO> page = queryBus.dispatch(query);
```

这让读写分离不再需要从零搭建，而是框架原生能力。

### 2. 自动降级策略：开发零依赖，生产一键切换

这是 DDDJava 区别于多数微服务脚手架的设计：

| 能力 | 有中间件 | 无中间件（自动降级） |
|------|----------|----------------------|
| 缓存 | Redis | Caffeine 本地缓存 |
| 分布式锁 | Redisson | 本地锁 |
| 事件发布 | RocketMQ | Spring 进程内事件 |

**意义**：开发者 clone 下来用 H2 内存库即可跑通完整流程，无需安装 Redis/Nacos/RocketMQ；上线时通过配置切换到生产中间件，代码零改动。这降低了 DDD 微服务的本地体验门槛。

### 3. 统一响应与全链路追踪的框架级保障

`R<T>` 统一响应、`GlobalExceptionHandler` 全局异常、`TraceIdFilter` 链路追踪，由 Web Starter 自动装配，Controller 无需手动包装：

```java
// Controller 直接返回业务对象，框架自动包装为 R<UserDTO>
@GetMapping("/{id}")
public UserDTO getById(@PathVariable Long id) {
    return userApplicationService.getUserById(id);
}
// 实际响应：{ "code":0, "message":"操作成功", "data":{...}, "traceId":"a1b2..." }
```

### 4. 领域层零框架依赖的纯粹性

DDDJava 的领域层（`AggregateRoot`/`ValueObject`/`DomainService`）是**纯 POJO**，不依赖 Spring、MyBatis 等任何技术框架。依赖方向严格为：

```
Interfaces ──→ Application ──→ Domain ←── Infrastructure
```

这意味着领域核心逻辑可被单独测试、可随业务演进而不被技术栈绑架——这是 DDD 落地最容易被忽视、却最关键的一点。

### 5. 受 Furion 启发的"保姆级中文文档"理念

DDDJava 借鉴 Furion 的文档哲学：每个类、每个方法都附带**解释"为什么这么设计、何时用、怎么用"的中文注释**，而非简单翻译 Javadoc。对国内团队的新人上手友好。

---

## ⚖️ 诚实说明：DDDJava 的局限

> [!WARNING]
> 客观选型必须看到局限。以下是不回避的事实：

1. **社区与生态尚在建设**：DDDJava 当前为 `1.0.0-SNAPSHOT`，尚未发布到 Maven 中央仓库，GitHub Star 与成熟项目相比有数量级差距。这意味着**第三方教程、踩坑记录、招聘匹配度**短期内不如 RuoYi/Pig 等。

2. **生产案例较少**：框架设计完备性不等于生产验证充分性。若你的系统对稳定性有极高要求（金融核心交易等），建议优先考察有大量生产案例的成熟方案。

3. **迭代节奏依赖核心团队**：不同于 Spring 官方或 dromara 基金会，DDDJava 由小团队维护，长期可持续性需观察。

4. **DDD 本身的认知门槛**：DDDJava 降低了 DDD 的工程门槛，但无法替代团队对 DDD 思想的理解。若团队未接受过 DDD 训练，再好的框架也可能被用成"分层的大泥球"。

**结论**：如果你的团队**认可 DDD 理念、业务足够复杂到值得用 DDD、且愿意陪伴一个设计严谨的新框架成长**，DDDJava 是值得尝试的选择；若你追求"最稳妥、最多人用、最少踩坑"，成熟脚手架（RuoYi-Cloud/Pig）仍是更务实之选。

---

## 🔗 相关链接

### 对比对象官方资源

| 框架 | 官方仓库 | 官网/文档 |
|------|----------|-----------|
| Spring Boot | [spring-projects/spring-boot](https://github.com/spring-projects/spring-boot) | [spring.io/projects/spring-boot](https://spring.io/projects/spring-boot) |
| COLA | [alibaba/COLA](https://github.com/alibaba/COLA) | [阿里云 COLA 应用生成器](https://start.aliyun.com/bootstrap.html) |
| RuoYi-Cloud | [yangzongzhuan/RuoYi-Cloud](https://github.com/yangzongzhuan/RuoYi-Cloud) | [ruoyi.vip](http://www.ruoyi.vip/) |
| RuoYi-Cloud-Plus | [dromara/RuoYi-Cloud-Plus](https://github.com/dromara/RuoYi-Cloud-Plus) | [dromara.org](https://dromara.org/) |
| Pig | [pig-mesh/pig](https://github.com/pig-mesh/pig) | [pig4cloud.com](https://pig4cloud.com/) |
| mall-swarm | [macrozheng/mall-swarm](https://github.com/macrozheng/mall-swarm) | [macrozheng/mall](https://github.com/macrozheng/mall) |
| Sa-Token | [dromara/Sa-Token](https://github.com/dromara/Sa-Token) | [sa-token.cc](https://sa-token.cc/) |
| Furion | [monksoul/Furion](https://github.com/monksoul/Furion) | [furion.net](https://furion.net/) |

### DDDJava 内部文档

- [快速上手指南](./QUICKSTART.md)
- [架构设计](./ARCHITECTURE.md)
- [DDD 速查手册](./DDD_QUICK_REFERENCE.md)
- [常见问题](./FAQ.md)
- [路线图](./ROADMAP.md)

---

> [!NOTE]
> **数据声明**：本文 Star 数、版本号、License 等数据采集于 2025 年中至 2026 年初的公开信息，可能随时间变化。如发现数据过期，欢迎提交 Issue 更正。本文秉持客观立场，既肯定各框架的价值，也如实呈现 DDDJava 作为新生项目的局限——选型应基于真实需求与数据，而非营销话术。
