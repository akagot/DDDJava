<p align="center">
  <a href="https://github.com/dddjava/dddjava">
    <img src="https://img.shields.io/badge/🚀_DDDJava-1.0.0_SNAPSHOT-blue?style=for-the-badge&logo=apachespark" alt="DDDJava">
  </a>
</p>

<p align="center">
  <strong>Making Java DDD development simpler, more universal, and more popular 🚀</strong>
</p>

<p align="center">
  <em>A Java server-side framework based on DDD (Domain-Driven Design) + Spring Cloud Alibaba,</em><br>
  <em>inspired by .NET Furion and Alibaba COLA, built for complex business systems.</em>
</p>

<p align="center">
  <strong>English</strong> | <a href="./README.md">简体中文</a>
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
  <a href="#-quick-start">🚀 Quick Start</a> ·
  <a href="./docs/ARCHITECTURE.md">📖 Architecture</a> ·
  <a href="./docs/QUICKSTART.md">📚 5-Minute Tutorial</a> ·
  <a href="./docs/COMPARISON.md">🆚 Framework Comparison</a> ·
  <a href="./docs/FAQ.md">❓ FAQ</a> ·
  <a href="./docs/ROADMAP.md">🗺️ Roadmap</a>
</p>

---

## 🤔 Why DDDJava?

> Your pain points? DDDJava has been there. DDDJava's surprises? Take your time and enjoy.

In the Java world, Spring Boot is already good enough — but when you face **complex business systems**, have you encountered these headaches?

- 😫 **Business logic scattered across Controllers and Services**, tiptoeing around requirement changes for fear of triggering a chain reaction
- 😫 **New hires can't understand the code**, a `UserService` with thousands of lines, not knowing where to start
- 😫 **Microservices split into pieces**, but the code is still a "big ball of mud", DDD exists only in slides
- 😫 **Technology selection paralysis**, Nacos, Sentinel, Seata, RocketMQ... how do all these components fit together?
- 😫 **Architecture rules passed by word of mouth**, new hires accidentally break the layering, code rot is hard to contain

**DDDJava was born to solve these problems.**

We're not reinventing the wheel. Instead, we package industry best practices (COLA layering, Furion auto-wiring, Axon CQRS, Spring Cloud Alibaba suite) into an **out-of-the-box framework**, so you can:

✅ Organize code with a **clear DDD four-layer architecture**, business logic at a glance  
✅ Express business with **Aggregate Roots, Value Objects, Domain Events**, code as documentation  
✅ Use **CQRS (Command Query Responsibility Segregation)**, read-write separation, doubled performance  
✅ Gracefully handle multi-business scenario variations with the **Extension Point mechanism**  
✅ Make complex state transitions clear and controllable with a **State Machine**  
✅ Use **ArchUnit architecture guards**, layering violations automatically fail the build  
✅ Integrate the Spring Cloud Alibaba suite with a **single dependency**  
✅ Use **auto degradation strategy**, zero-dependency startup in development environment  

---

## 🎯 Core Features

### 🏗️ Native DDD Support

Not just simple "layering" — we designed it from the ground up following DDD principles:

| Component | Description |
|------|------|
| **Aggregate Root `AggregateRoot`** | Built-in domain event management, encapsulates consistency boundaries |
| **Soft-Delete Aggregate Root `SoftDeletableAggregateRoot`** | Soft delete pattern out of the box |
| **Value Object `ValueObject`** | Immutable design, structural equality |
| **Strongly Typed ID `Identifier<T>`** | Avoids Long/String primitive type abuse |
| **Money Value Object `Money`** | Solves floating-point precision issues |
| **Repository `BaseRepository`** | Interface in domain layer, implementation in infrastructure layer (dependency inversion) |
| **Specification `Specification`** | Composable business rules (AND/OR/NOT) |
| **Domain Event `DomainEvent`** | Asynchronous publishing after transaction commit |

### ⚡ CQRS Out of the Box

Built-in Command Bus (`CommandBus`) and Query Bus (`QueryBus`), with automatic handler discovery:

```java
// Command: write operation
CreateUserCommand cmd = new CreateUserCommand("张三", "zhangsan@dddjava.dev");
UserDTO user = commandBus.dispatch(cmd);

// Query: read operation (cacheable)
UserQuery query = new UserQuery("张三", null);
PageResult<UserDTO> page = queryBus.dispatch(query);
```

### 🧩 Extension Point Mechanism (COLA Style)

Use the `@Extension` annotation + triple (bizId, useCase, scenario) to gracefully handle multi-business variations:

```java
// Define extension point
public interface CheckoutExtPt extends ExtensionPoint {
    Order checkout(Cart cart);
}

// Tmall VIP checkout extension
@Extension(bizId = "tmall", useCase = "checkout", scenario = "vip")
public class TmallVipCheckoutExt implements CheckoutExtPt {
    public Order checkout(Cart cart) { /* VIP discount logic */ }
}

// Executor auto-routes to the corresponding implementation
Order order = extensionExecutor.execute(CheckoutExtPt.class,
    BizScenario.valueOf("tmall", "checkout", "vip"),
    ext -> ext.checkout(cart));
```

**Routing priority**: Exact match → Use case default → Business default → Global default

### 🎮 Lightweight State Machine

Fluent API, making complex state transitions clear at a glance:

```java
StateMachine<OrderState, OrderEvent, OrderContext> sm = StateMachineBuilder
    .<OrderState, OrderEvent, OrderContext>create("order")
    .externalTransition()
        .from(PENDING).to(PAID)
        .on(PAY)
        .when(order -> order.getAmount().compareTo(ZERO) > 0)
        .perform(ctx -> { log.info("Order paid"); return null; })
    .externalTransition()
        .from(PAID).to(SHIPPED)
        .on(SHIP)
        .perform(ctx -> shipOrder(ctx))
    .build("order");

// Trigger state transition
sm.fire(PENDING, PAY, orderContext);
```

### 🛡️ Architecture Guard (ArchUnit)

Turn architecture rules into **tests that automatically fail**, new hire violations fail the build directly:

```java
@ArchTest
static final ArchRule domainShouldNotDependOnApplication =
    noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat().resideInAPackage("..application..");

@ArchTest
static final ArchRule domainShouldNotDependOnSpring =
    noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat().resideInAPackage("org.springframework..");
```

### 🔧 Auto Degradation Strategy

No Redis? Automatically use Caffeine local cache. No Redisson? Automatically use local locks. No RocketMQ? Automatically use in-process events.

> [!TIP]
> **Zero dependencies in development, one-click switch in production.** This is DDDJava's most thoughtful design.

### 🎨 Unified Response & Exception System

All APIs are automatically wrapped in `R<T>` format, with global exception handling and traceId full-chain tracing:

```json
{
  "code": 0,
  "message": "Operation successful",
  "data": { "id": 1, "username": "admin" },
  "timestamp": 1750000000000,
  "traceId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

Business exceptions vs system exceptions are clearly separated:

```java
// Business exception - WARN level logging
throw new NotFoundException("Order not found");
throw new ValidationException("Invalid email format");
throw new DuplicateException("Username already exists");

// System exception - ERROR level logging
throw new SysException(ErrorCode.DB_ERROR, "Database connection failed", e);
```

### 📚 Other Highlights

- **`@CatchAndLog`**: AOP auto-catches exceptions and logs method inputs, return values, and execution time
- **`SecurityUtils`**: Get the current logged-in user in one line
- **`TraceIdUtils`**: MDC full-chain tracing integration
- **`@DomainService` / `@ApplicationService`**: Semantic distinction between domain services and application services
- **Multi-level cache `MultiLevelCacheService`**: L1=Caffeine + L2=Redis, with auto degradation
- **Snowflake ID multi-strategy**: IP default / Redis distributed allocation (handles clock rollback)
- **Complete CI/CD**: GitHub Actions for automated testing, release, and security scanning

---

## 🚀 Quick Start

### 1️⃣ Add Dependency

```xml
<dependency>
    <groupId>com.dddjava</groupId>
    <artifactId>dddjava-spring-boot-starter-web</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 2️⃣ Enable the Framework

```java
@SpringBootApplication
@EnableDDDJava
public class MyApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyApplication.class, args);
    }
}
```

### 3️⃣ Write Your First Aggregate Root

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

    // Factory method - encapsulate invariant validation
    public static User create(String username, String email) {
        Assert.hasText(username, "Username must not be empty");
        Assert.hasText(email, "Email must not be empty");
        User user = new User();
        user.username = username;
        user.email = email;
        user.status = UserStatus.ACTIVE;
        user.registerEvent(new UserCreatedEvent(user)); // Register domain event
        return user;
    }

    // Business method - express business semantics
    public void deactivate() {
        this.status = UserStatus.INACTIVE;
    }
}
```

### 4️⃣ Start the Application

```bash
mvn spring-boot:run
```

> [!TIP]
> For the complete 5-minute tutorial, see [📚 QUICKSTART.md](./docs/QUICKSTART.md)

---

## 🏗️ Architecture Design

DDDJava adopts the classic **DDD four-layer architecture**, referencing the Alibaba COLA framework:

```
┌──────────────────────────────────────────────────────────┐
│              Interfaces / Adapter Layer                   │
│  · REST Controller    · WebSocket    · Scheduled Tasks     │
│  Responsibility: Request handling, parameter validation,  │
│  application service invocation, response                   │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                   Application Layer                       │
│  · ApplicationService    · Command / CommandHandler       │
│  · Query / QueryHandler  · EventSubscriber               │
│  Responsibility: Use case orchestration, transaction      │
│  management, authorization, domain event publishing       │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                Domain Layer ★ Core                       │
│  · AggregateRoot    · ValueObject    · DomainService      │
│  · DomainEvent      · Repository Interface                │
│  · Specification    · Extension Point                     │
│  Responsibility: Business rules, domain logic,            │
│  invariant constraints                                   │
│  ⚠️ No dependency on any framework or external tech       │
│  components (POJO principle)                              │
└────────────────────────────┬─────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────┐
│                Infrastructure Layer                       │
│  · Repository Impl    · MyBatis Mapper    · Feign Client  │
│  · MQ Producer/Consumer    · Cache Impl    · Dist. Lock   │
│  Responsibility: Technical implementation, dependency     │
│  inversion, implementing interfaces defined by domain     │
└──────────────────────────────────────────────────────────┘
```

**Dependency rule**: Upper layers may call lower layers, lower layers never depend on upper layers (unidirectional dependency). Dependency Inversion Principle (DIP) allows the domain layer to define interfaces and the infrastructure layer to implement them.

> 📖 For detailed architecture design, see [ARCHITECTURE.md](./docs/ARCHITECTURE.md)

---

## 📦 Module Description

| Module | Description | Key Capabilities |
|------|------|---------|
| **dddjava-dependencies** | BOM dependency management | Unified version management |
| **dddjava-core** | DDD core | Aggregate Root, Value Object, Repository, Event, Specification, Exception, Cache, Lock, MQ, AOP, Security, TraceId |
| **dddjava-extensions** | Extension point mechanism | COLA-style `@Extension` + triple routing |
| **dddjava-statemachine** | Lightweight state machine | Fluent API + state machine factory |
| **dddjava-spring-boot-starter** | Auto-configuration | `@EnableDDDJava` + `DDDJavaProperties` |
| **dddjava-spring-boot-starter-web** | Web layer | Unified response `R<T>`, global exception, TraceId Filter, SpringDoc |
| **dddjava-example** | Complete example | User aggregate end-to-end example |

**Module dependency graph**:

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

## 🆚 Framework Comparison

| Feature | DDDJava | Spring Boot Native | COLA | RuoYi-Cloud | Pig | mall-swarm |
|------|---------|-----------------|------|-------------|-----|-----------|
| DDD Aggregate Root/Value Object/Event | ✅ Native | ❌ | ✅ | ❌ | ❌ | ❌ |
| CQRS Command Query Separation | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| Extension Point Mechanism | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| State Machine | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| Architecture Guard ArchUnit | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| Spring Cloud Alibaba | ✅ | 🔧 Manual | ❌ | ✅ | ✅ | ✅ |
| Auto Degradation (zero-dep startup) | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Unified Response + Exception System | ✅ | ❌ | ✅ | ✅ | ✅ | ✅ |
| Chinese Documentation | ✅ | ⚠️ Partial | ✅ | ✅ | ✅ | ✅ |
| Learning Curve | 🟢 Gentle | 🟢 Gentle | 🟡 Medium | 🟢 Gentle | 🟡 Medium | 🟡 Medium |
| Positioning | DDD Framework | General | DDD Architecture | Scaffold | Scaffold | E-commerce Scaffold |
| License | MIT | Apache-2.0 | LGPL-2.1 | MIT | MIT | Apache-2.0 |

> [!NOTE]
> DDDJava's core differentiation is **making DDD truly implementable, enforceable, and maintainable**, while providing out-of-the-box integration with the Spring Cloud Alibaba microservices suite. See [COMPARISON.md](./docs/COMPARISON.md) for details.

---

## 💻 Example Code

The complete User aggregate example is in the [dddjava-example](./dddjava-example/) module, covering:

- 📦 **Domain Layer**: `User` Aggregate Root + `UserProfile` Value Object + `UserStatus` Enum + `UserCreatedEvent` Event
- 🎯 **Application Layer**: `UserApplicationService` + `CreateUserCommand` / `UpdateUserCommand` / `UserQuery`
- 🔧 **Infrastructure Layer**: `UserRepositoryImpl` + `UserMapper` (MyBatis-Plus)
- 🌐 **Interfaces Layer**: `UserController` (REST API)
- 📡 **Event Subscription**: `UserCreatedSubscriber`

```bash
# Start the example
cd dddjava-example
mvn spring-boot:run

# Test the API
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","email":"zhangsan@dddjava.dev"}'
```

---

## ⚙️ Configuration Guide

Core `application.yml` configuration options:

```yaml
dddjava:
  enabled: true                    # Enable the framework
  snowflake:
    enabled: true                  # Snowflake ID generator
    worker-id: 1                   # Worker node ID
    datacenter-id: 1               # Datacenter ID
  log:
    enabled: true                  # Logging AOP
    print-result: true             # Print return values
  exception:
    enabled: true                  # Global exception handling
  security:
    enabled: true                  # Security context
  doc:
    enabled: true                  # SpringDoc documentation
```

> [!TIP]
> All configuration options have sensible defaults — **zero-config startup**!

---

## 🌟 Best Practices

1. **Keep aggregates small, reference only IDs across aggregates**: Avoid large transactions, avoid loading entire object graphs
2. **Publish domain events after transaction commit**: Use `@TransactionalEventListener`
3. **Thin application layer, thick domain layer**: Application layer only orchestrates, business rules sink to the domain layer
4. **Repository interface in domain layer, implementation in infrastructure layer**: True dependency inversion
5. **Use Specification to encapsulate business rules**: Avoid scattered if-else, support composition and reuse
6. **Use Extension Points for variations**: Multi-tenant/multi-business scenarios use `@Extension` instead of if-else
7. **Use State Machine for state transitions**: Complex states use `StateMachineBuilder` instead of switch-case
8. **Guard architecture with ArchUnit**: Layering violations automatically fail the build

---

## 🤝 Community & Contribution

### Contributing

We welcome contributions of all forms! Whether it's bug reports, feature suggestions, documentation improvements, or code submissions.

- 🐛 [Report a Bug](https://github.com/dddjava/dddjava/issues/new?template=bug_report.yml)
- 💡 [Feature Request](https://github.com/dddjava/dddjava/issues/new?template=feature_request.yml)
- ❓ [Ask a Question](https://github.com/dddjava/dddjava/discussions)
- 📖 [Contributing Guide](./CONTRIBUTING.md)
- 📜 [Code of Conduct](./CODE_OF_CONDUCT.md)
- 🗺️ [Roadmap](./docs/ROADMAP.md)

### Contributors

<a href="https://github.com/dddjava/dddjava/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=dddjava/dddjava" />
</a>

### Star History

[![Star History Chart](https://api.star-history.com/svg?repos=dddjava/dddjava&type=Date)](https://star-history.com/#dddjava/dddjava&Date)

---

## 📈 Who's Using DDDJava

> [!NOTE]
> If your project is using DDDJava, feel free to leave a message [here](https://github.com/dddjava/dddjava/discussions/categories/showcase), and we'll add your project to the list!

---

## ❓ FAQ

See [FAQ.md](./docs/FAQ.md) for details, covering 29 common questions across 5 categories: Getting Started, Architecture, Usage, Deployment, and Community.

---

## 📄 License

This project is licensed under the [MIT License](./LICENSE) and is free for personal and commercial use.

---

## 🙏 Acknowledgments

DDDJava wouldn't exist without these excellent open-source projects:

- [Spring Boot](https://spring.io/projects/spring-boot) — Application framework
- [Spring Cloud Alibaba](https://github.com/alibaba/spring-cloud-alibaba) — Microservices suite
- [COLA](https://github.com/alibaba/COLA) — Application architecture (inspiration for extension points + state machine)
- [Furion](https://github.com/MonkSoul/Furion) — .NET framework (inspiration for auto-wiring)
- [Axon Framework](https://github.com/AxonIQ/AxonFramework) — CQRS / event sourcing reference
- [ddd-by-examples/library](https://github.com/ddd-by-examples/library) — DDD example
- [Sa-Token](https://github.com/dromara/Sa-Token) — Authentication & authorization
- [Hutool](https://github.com/dromara/hutool) — Utility library
- [ArchUnit](https://github.com/TNG/ArchUnit) — Architecture guard

---

<p align="center">
  If DDDJava helps you, please give us a ⭐ Star!<br>
  <em>Your Stars are our motivation to keep maintaining 🚀</em>
</p>

<p align="center">
  <a href="https://www.buymeacoffee.com/dddjava">
    <img src="https://img.shields.io/badge/☕_Buy_Me_a_Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee" alt="Buy Me a Coffee">
  </a>
  <a href="https://github.com/sponsors/dddjava">
    <img src="https://img.shields.io/badge/Sponsor-❤️-EA4AAA?style=for-the-badge&logo=githubsponsors" alt="Sponsor">
  </a>
</p>
