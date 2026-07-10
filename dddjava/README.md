<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-3.5.0-brightgreen?style=for-the-badge&logo=springboot" alt="Spring Boot 3.5.0">
  <img src="https://img.shields.io/badge/Spring_Cloud-2025.0.0-blue?style=for-the-badge&logo=spring" alt="Spring Cloud 2025.0.0">
  <img src="https://img.shields.io/badge/Spring_Cloud_Alibaba-2025.0.0.0-ff69b4?style=for-the-badge" alt="SCA 2025.0.0.0">
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" alt="MIT License">
</p>

<h1 align="center">🚀 DDDJava</h1>

<p align="center">
  <strong>让 Java 开发更简单，更通用，更流行。</strong>
</p>

<p align="center">
  <em>一个基于 DDD（领域驱动设计）+ Spring Cloud Alibaba 的 Java 服务端框架，</em><br>
  <em>受 .NET Furion 框架启发，专为复杂业务系统而生。</em>
</p>

---

## 📖 目录

- [为什么是 DDDJava？](#-为什么是-dddjava)
- [核心优势](#-核心优势)
- [技术栈](#-技术栈)
- [快速开始](#-快速开始)
- [架构设计](#-架构设计)
- [模块说明](#-模块说明)
- [示例代码](#-示例代码)
- [配置指南](#-配置指南)
- [最佳实践](#-最佳实践)
- [贡献指南](#-贡献指南)
- [开源协议](#-开源协议)

---

## 🤔 为什么是 DDDJava？

> 你的痛点，DDDJava 已阅已历；DDDJava 的惊喜，你且慢慢享受。

在 Java 世界里，Spring Boot 已经足够好用了——但当你面对**复杂业务系统**时，是否遇到过这些让人头疼的场景？

- 😫 **业务逻辑散落在各个 Controller 和 Service 中**，需求变更时小心翼翼，生怕引发连锁反应
- 😫 **新人入职看不懂代码**，一个 `UserService` 上千行，不知道从哪下手
- 😫 **微服务拆得七零八落**，但代码里还是"大泥球"，DDD 只停留在 PPT 上
- 😫 **技术选型纠结症**，Nacos、Sentinel、Seata、RocketMQ... 一堆组件怎么搭配？

**DDDJava 就是为了解决这些问题而生的。**

我们不是重新发明轮子，而是把业界最佳实践**封装成开箱即用的框架**，让你：

✅ 用**清晰的 DDD 四层架构**组织代码，业务逻辑一目了然  
✅ 用**聚合根、值对象、领域事件**表达业务，代码即文档  
✅ 用**CQRS 命令查询分离**，读写分离，性能翻倍  
✅ 用**自动化配置**，一行依赖搞定 Spring Cloud Alibaba 全家桶  
✅ 实习生来了也能**直接上手**，因为架构足够清晰

---

## 🎯 核心优势

### 1. 🏗️ DDD 原生支持

不是简单的"分层"——我们从底层就按照 DDD 思想设计：

- **聚合根**：`AggregateRoot` 内置领域事件管理
- **值对象**：`ValueObject` 不可变设计，安全可靠
- **仓储模式**：`BaseRepository` 接口在领域层，实现在基础设施层，真正的依赖倒置
- **领域服务 vs 应用服务**：`@DomainService` 和 `@ApplicationService` 清晰分工

### 2. ⚡ CQRS 开箱即用

内置命令总线（`CommandBus`）和查询总线（`QueryBus`），自动发现处理器：

```java
// 命令：写操作
CreateUserCommand cmd = new CreateUserCommand("张三", "password", "zhangsan@dddjava.dev");
UserDTO user = commandBus.dispatch(cmd);

// 查询：读操作（可缓存）
UserQuery query = new UserQuery("张三", null);
PageResult<UserDTO> page = queryBus.dispatch(query);
```

### 3. 🧩 自动降级策略

没有 Redis？自动用 Caffeine 本地缓存。没有 Redisson？自动用本地锁。没有 RocketMQ？自动用进程内事件。**开发环境零依赖，生产环境一键切换。**

### 4. 🎨 统一响应模型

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

### 5. 📚 保姆级文档

每个类、每个方法都有**详尽的中文注释**，不是"翻译 Javadoc"，而是真正解释"为什么这么设计"、"什么时候用"、"怎么用"。

---

## 🛠️ 技术栈

| 分类 | 技术 | 版本 | 说明 |
|------|------|------|------|
| **基础** | Java | 21 LTS | 虚拟线程、Record、模式匹配 |
| **框架** | Spring Boot | 3.5.0 | 企业级应用框架 |
| **微服务** | Spring Cloud | 2025.0.0 | 微服务全家桶 |
| | Spring Cloud Alibaba | 2025.0.0.0 | 阿里微服务生态 |
| **注册/配置** | Nacos | 3.0.3 | 服务发现、配置中心 |
| **限流/熔断** | Sentinel | 1.8.9 | 流量控制、系统保护 |
| **分布式事务** | Seata | 2.5.0 | AT/TCC/Saga 模式 |
| **消息队列** | RocketMQ | 5.3.1 | 分布式消息中间件 |
| **ORM** | MyBatis-Plus | 3.5.9 | 增强版 MyBatis |
| **缓存** | Redis + Caffeine | — | 分布式 + 本地二级缓存 |
| **分布式锁** | Redisson | — | Redis 分布式锁 |
| **文档** | SpringDoc OpenAPI | 2.7.0 | Swagger 3 / OpenAPI 3 |
| **工具** | Hutool | 5.8.32 | Java 工具类库 |
| | Lombok | 1.18.36 | 消除样板代码 |
| | MapStruct | 1.6.3 | 对象映射 |
| **测试** | ArchUnit | — | 架构守护测试 |
| | Testcontainers | — | 集成测试容器化 |

---

## 🚀 快速开始

### 环境要求

- **JDK 21+**
- **Maven 3.9+**

### 三步启动

#### 步骤 1：克隆项目

```bash
git clone https://github.com/dddjava/dddjava.git
cd dddjava
```

#### 步骤 2：编译安装

```bash
mvn clean install -DskipTests
```

#### 步骤 3：运行示例

```bash
cd dddjava-example
mvn spring-boot:run
```

打开浏览器访问：
- 🌐 应用地址：http://localhost:8080
- 📖 API 文档：http://localhost:8080/doc.html
- 🗄️ H2 控制台：http://localhost:8080/h2-console

### 5 分钟写一个 CRUD

```java
// 1. 定义聚合根
@Data
@EqualsAndHashCode(callSuper = true)
public class Product extends AggregateRoot {
    private String name;
    private BigDecimal price;
    private Integer stock;
    
    public void deductStock(int quantity) {
        if (this.stock < quantity) {
            throw new BusinessException("库存不足");
        }
        this.stock -= quantity;
        registerEvent(new StockDeductedEvent(this.id, quantity));
    }
}

// 2. 定义仓储接口
public interface ProductRepository extends BaseRepository<Product, Long> {
    List<Product> findByName(String name);
}

// 3. 定义 DTO（Java 21 Record）
public record ProductDTO(Long id, String name, BigDecimal price, Integer stock) {
    public static ProductDTO from(Product product) {
        return new ProductDTO(product.getId(), product.getName(), 
                              product.getPrice(), product.getStock());
    }
}

// 4. 编写应用服务
@ApplicationService
@RequiredArgsConstructor
public class ProductApplicationService {
    private final ProductRepository productRepository;
    
    @Transactional
    public ProductDTO createProduct(CreateProductCommand cmd) {
        Product product = new Product();
        product.setName(cmd.name());
        product.setPrice(cmd.price());
        product.setStock(cmd.stock());
        productRepository.save(product);
        return ProductDTO.from(product);
    }
}

// 5. 编写控制器
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "商品管理")
public class ProductController {
    private final ProductApplicationService productService;
    
    @PostMapping
    @Operation(summary = "创建商品")
    public R<ProductDTO> create(@Valid @RequestBody CreateProductCommand cmd) {
        return R.ok(productService.createProduct(cmd));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "查询商品")
    public R<ProductDTO> getById(@PathVariable Long id) {
        return R.ok(productService.getProductById(id));
    }
}
```

**搞定！** 不用写任何配置，DDDJava 自动处理统一的响应格式、异常处理、traceId 追踪。启动后直接访问 `http://localhost:8080/api/v1/products`。

---

## 🏛️ 架构设计

### DDD 四层架构

```
┌─────────────────────────────────────────────────────────┐
│                    接口层 (Interfaces)                    │
│   Controller / WebSocket / gRPC / 定时任务               │
│   职责：接收请求、参数校验、返回响应                        │
└──────────────────────────┬──────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────┐
│                    应用层 (Application)                   │
│   ApplicationService / CQRS / 事件处理 / 事务编排          │
│   职责：用例编排、事务管理、权限校验、调用领域服务           │
└──────────────────────────┬──────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────┐
│                    领域层 (Domain) ★ 核心                  │
│   AggregateRoot / Entity / ValueObject / DomainService   │
│   职责：业务规则、领域逻辑、领域事件                        │
│   ⚠️ 不依赖任何框架，纯 POJO                               │
└──────────────────────────┬──────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────┐
│                   基础设施层 (Infrastructure)              │
│   RepositoryImpl / Cache / MQ / 远程调用 / 安全           │
│   职责：技术实现、数据库访问、外部集成                      │
└─────────────────────────────────────────────────────────┘
```

### 依赖方向

```
Interfaces ──→ Application ──→ Domain ←── Infrastructure
                                  ↑
                        所有层都可以依赖领域层
                        领域层不依赖任何外层
```

### 项目模块结构

```
dddjava/
├── dddjava-dependencies/          # 依赖 BOM（版本统一管理）
├── dddjava-core/                  # 核心框架
│   ├── base/                      # 基础类（Entity, VO, DTO, R, PageResult）
│   ├── domain/                    # 领域层抽象（AggregateRoot, ValueObject, Repository）
│   ├── application/               # 应用层抽象（CommandBus, QueryBus, EventBus）
│   ├── exception/                 # 异常体系（BusinessException, ErrorCode）
│   ├── event/                     # 领域事件（DomainEvent, DomainEventPublisher）
│   ├── annotation/                # 注解（@DomainService, @ApplicationService, @Log）
│   ├── lock/                      # 分布式锁抽象
│   ├── specification/             # 规约模式
│   ├── infrastructure/            # 基础设施实现
│   │   ├── persistence/           # MyBatis-Plus 集成
│   │   ├── cache/                 # Redis + Caffeine 缓存
│   │   ├── mq/                    # RocketMQ 消息队列
│   │   ├── event/                 # Spring 事件实现
│   │   ├── lock/                  # Redisson / 本地锁实现
│   │   ├── command/               # 命令总线实现
│   │   ├── query/                 # 查询总线实现
│   │   ├── security/              # 安全上下文
│   │   └── aop/                   # 日志、限流切面
│   └── utils/                     # 工具类（Assert, SnowflakeId, BeanUtils）
├── dddjava-spring-boot-starter/   # 自动配置 Starter
├── dddjava-spring-boot-starter-web/ # Web 层自动配置
└── dddjava-example/               # 示例应用（用户管理 CRUD）
```

---

## 📦 模块说明

### dddjava-core

框架核心，提供 DDD 基础抽象和通用实现：

| 包 | 核心类 | 功能 |
|----|--------|------|
| `base` | `R<T>`, `PageResult<T>`, `BaseEntity`, `BaseQuery` | 统一响应、分页、实体基类 |
| `domain` | `AggregateRoot`, `ValueObject`, `BaseRepository` | DDD 领域模型抽象 |
| `application` | `CommandBus`, `QueryBus`, `EventBus`, `Assembler` | CQRS 和事件总线 |
| `exception` | `BusinessException`, `NotFoundException`, `ErrorCode` | 业务异常体系 |
| `annotation` | `@DomainService`, `@ApplicationService`, `@Log`, `@RateLimiter` | 框架注解 |
| `infrastructure` | 各种实现类 | 数据库、缓存、MQ、锁的具体实现 |

### dddjava-spring-boot-starter

自动配置模块，引入即生效：

- `DDDJavaProperties`：所有配置项（`dddjava.*`）
- `DDDJavaAutoConfiguration`：自动注册框架 Bean
- 配置元数据支持 IDE 提示

### dddjava-spring-boot-starter-web

Web 层自动配置：

- `GlobalExceptionHandler`：全局异常处理，统一返回 `R.fail()`
- `ResponseBodyAdvice`：自动包装控制器返回值为 `R<T>`
- `TraceIdFilter`：全链路追踪 ID 生成与传递
- `SpringDocConfig`：OpenAPI 文档自动配置

### dddjava-example

完整的示例应用，展示用户管理模块的 DDD 实践：

```
user/
├── interfaces/rest/       # UserController（REST 接口）
├── application/
│   ├── service/           # UserApplicationService（用例编排）
│   ├── dto/               # UserDTO, CreateUserCommand, UserQuery
│   └── event/             # UserCreatedSubscriber（事件处理）
├── domain/
│   ├── model/             # User（聚合根）, UserProfile（值对象）, UserStatus
│   ├── repository/        # UserRepository（仓储接口）
│   ├── service/           # UserDomainService（领域服务）
│   └── event/             # UserCreatedEvent（领域事件）
└── infrastructure/
    └── persistence/       # UserRepositoryImpl, UserMapper
```

---

## 📝 示例代码

### 创建用户（完整 DDD 流程）

```java
// 1. 前端发送请求
POST /api/v1/users
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三",
  "email": "zhangsan@dddjava.dev",
  "phone": "13800138000"
}

// 2. Controller 接收并委派给应用服务
@PostMapping
public R<UserDTO> create(@Valid @RequestBody CreateUserCommand command) {
    return R.ok(userApplicationService.createUser(command));
}

// 3. 应用服务编排流程
@Transactional
public UserDTO createUser(CreateUserCommand command) {
    // 3.1 调用领域服务执行业务校验
    User user = userDomainService.createUser(
        command.username(), command.password(), command.email());
    // 3.2 持久化
    userRepository.save(user);
    // 3.3 发布领域事件（异步：发送欢迎邮件、初始化配置等）
    domainEventPublisher.publishAll(user.getEvents());
    // 3.4 返回 DTO
    return UserDTO.from(user);
}

// 4. 领域服务封装业务规则
@DomainService
public class UserDomainService {
    public User createUser(String username, String password, String email) {
        // 业务规则：用户名唯一性校验
        validateUniqueUsername(username);
        // 创建聚合根（静态工厂方法）
        User user = User.create(username, password, email);
        // 注册领域事件
        user.registerEvent(new UserCreatedEvent(user.getId(), user.getUsername(), user.getEmail()));
        return user;
    }
}

// 5. 领域事件异步处理
@Component
public class UserCreatedSubscriber {
    @EventListener
    @Async
    public void onUserCreated(UserCreatedEvent event) {
        log.info("用户创建成功，发送欢迎邮件：{}", event.getUsername());
        // 发送邮件、初始化用户配置、记录审计日志...
    }
}
```

### 分页查询用户

```java
@GetMapping("/page")
public R<PageResult<UserDTO>> page(@Valid UserQuery query) {
    return R.ok(userApplicationService.pageUsers(query));
}
```

### 缓存查询

```java
// QueryBus 自动支持缓存
@QueryHandler
public class UserQueryHandler implements QueryHandler<UserQuery, PageResult<UserDTO>> {
    @Override
    public PageResult<UserDTO> handle(UserQuery query) {
        // 查询逻辑，结果自动缓存
    }
}
```

---

## ⚙️ 配置指南

### 基础配置

```yaml
# application.yml
dddjava:
  # 雪花算法 ID 生成器
  snowflake:
    worker-id: 1          # 工作机器 ID（0-31）
    datacenter-id: 1      # 数据中心 ID（0-31）
  
  # 日志配置
  log:
    enable-trace-id: true # 启用全链路追踪 ID
  
  # 异常处理
  exception:
    enable-detail-message: true  # 开发环境显示详细异常信息
  
  # 安全配置
  security:
    enable-xss: true      # 启用 XSS 过滤
    enable-cors: true     # 启用跨域支持
  
  # API 文档
  doc:
    title: "DDDJava API"
    description: "DDDJava 框架示例应用接口文档"
    version: "1.0.0"
```

### Spring Cloud Alibaba 配置

```yaml
spring:
  cloud:
    # Nacos 服务发现
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848
        namespace: dev
        group: DEFAULT_GROUP
      config:
        server-addr: 127.0.0.1:8848
        namespace: dev
        file-extension: yaml
    
    # Sentinel 流量控制
    sentinel:
      transport:
        dashboard: 127.0.0.1:8080
      datasource:
        ds1:
          nacos:
            server-addr: 127.0.0.1:8848
            data-id: ${spring.application.name}-sentinel
            data-type: json
            rule-type: flow
```

### 数据源配置

```yaml
spring:
  datasource:
    # 开发环境使用 H2（无需安装）
    driver-class-name: org.h2.Driver
    url: jdbc:h2:mem:dddjava;DB_CLOSE_DELAY=-1
    username: sa
    password:
    
  # 生产环境使用 MySQL
  # datasource:
  #   driver-class-name: com.mysql.cj.jdbc.Driver
  #   url: jdbc:mysql://localhost:3306/dddjava?useSSL=false&serverTimezone=Asia/Shanghai
  #   username: root
  #   password: 123456
```

---

## 💡 最佳实践

### 1. 聚合设计原则

- **小聚合**：一个聚合尽量只包含一个聚合根，减少并发冲突
- **通过 ID 引用**：聚合之间通过 ID 引用，而不是对象引用
- **最终一致性**：聚合间通过领域事件实现最终一致性

### 2. 应用服务 vs 领域服务

| 维度 | 应用服务 | 领域服务 |
|------|----------|----------|
| 职责 | 用例编排、事务管理 | 业务规则、领域逻辑 |
| 依赖 | 可以依赖领域服务和基础设施 | 只依赖领域对象 |
| 注解 | `@ApplicationService` | `@DomainService` |
| 事务 | 管理事务边界 | 不管理事务 |

### 3. CQRS 使用场景

- **命令（Command）**：创建、更新、删除操作，走 CommandBus
- **查询（Query）**：只读查询，走 QueryBus，支持缓存
- **何时用**：读写模型差异大、查询需要跨聚合、需要独立优化读写性能

### 4. 领域事件

- 领域事件在聚合根中注册：`registerEvent(new XxxEvent(...))`
- 应用服务在事务提交后发布：`domainEventPublisher.publishAll(aggregate.getEvents())`
- 使用 `@EventListener` + `@Async` 异步处理

---

## 🤝 贡献指南

我们欢迎所有形式的贡献！无论是 Bug 反馈、功能建议、文档改进还是代码 PR。

### 贡献流程

1. **Fork** 本仓库
2. 创建特性分支：`git checkout -b feature/amazing-feature`
3. 提交代码：`git commit -m 'feat: 添加了某某功能'`
4. 推送分支：`git push origin feature/amazing-feature`
5. 提交 **Pull Request**

### 提交规范

使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范：

- `feat:` 新功能
- `fix:` Bug 修复
- `docs:` 文档更新
- `refactor:` 重构
- `test:` 测试相关
- `chore:` 构建/工具相关

### 代码规范

- 遵循 [阿里巴巴 Java 开发手册](https://github.com/alibaba/p3c)
- 所有公共类和方法必须有中文注释
- 领域层不依赖任何框架
- 通过 ArchUnit 架构测试

---

## 📄 开源协议

本项目基于 [MIT License](LICENSE) 开源，**可自由用于商业项目**。

---

## 🙏 致谢

DDDJava 的诞生离不开以下优秀项目的启发：

- [Furion](https://gitee.com/dotnetchina/Furion) — .NET 生态的标杆框架，DDDJava 的灵感来源
- [Spring Boot](https://spring.io/projects/spring-boot) — Java 生态的基石
- [Spring Cloud Alibaba](https://github.com/alibaba/spring-cloud-alibaba) — 微服务全家桶
- [MyBatis-Plus](https://baomidou.com/) — 增强版 MyBatis
- [Cola](https://github.com/alibaba/COLA) — 阿里的 DDD 落地实践

---

## 🌟 Star 历史

如果 DDDJava 对你有帮助，请给我们一个 **Star** ⭐ 支持一下！

---

<p align="center">
  <strong>只有中国人才懂中国人，选来选去还是 DDDJava 好用。</strong><br>
  <em>— DDDJava Team</em>
</p>