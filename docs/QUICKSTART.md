# 🚀 DDDJava 5 分钟快速上手指南

> **目标**：跟随本指南，你将在 5 分钟内跑起来一个基于 DDDJava 的用户管理 API 服务。
> 全程使用 H2 内存数据库，**零外部依赖**，克隆即跑。

---

## 📋 前置准备

开始之前，请确认本地已安装以下环境：

| 工具 | 最低版本 | 推荐版本 | 说明 |
|------|----------|----------|------|
| **JDK** | 21 | 21 LTS | DDDJava 使用 Java 21 的 Record、虚拟线程等特性 |
| **Maven** | 3.9 | 3.9+ | 用于编译和运行项目 |
| **IDE** | — | IntelliJ IDEA 2024.1+ | 推荐安装 Lombok 插件 |

> [!NOTE]
> DDDJava 基于 Spring Boot 3.5.0，**必须使用 JDK 21+**。如果你还在用 JDK 8/11/17，请先升级。

验证环境是否就绪：

```bash
java -version
# 输出应包含 "21" 字样，例如 openjdk version "21.0.x"

mvn -version
# 输出应包含 "3.9" 或更高版本
```

> [!TIP]
> 如果你使用 IntelliJ IDEA，建议开启 `Settings → Build → Compiler → Annotation Processors → Enable annotation processing`，否则 Lombok 和 MapStruct 注解处理器不会生效。

---

## 🚀 创建项目

DDDJava 提供两种方式创建项目。

### 方式一：直接使用官方示例（最快）

最简单的方式是直接克隆官方仓库的示例模块，在其基础上修改：

```bash
git clone https://github.com/dddjava/dddjava.git
cd dddjava
mvn clean install -DskipTests
```

> [!IMPORTANT]
> 首次运行需要执行 `mvn clean install -DskipTests` 将 DDDJava 各模块安装到本地 Maven 仓库，因为 DDDJava 当前版本为 `1.0.0-SNAPSHOT`，尚未发布到 Maven 中央仓库。

### 方式二：从零创建（推荐学习）

如果你想从零搭建一个 DDDJava 项目，可以使用 Spring Initializr 生成骨架，然后添加 DDDJava 依赖。

```bash
# 使用 Spring Initializr 创建项目（命令行方式）
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.5.0 \
  -d baseDir=my-dddjava-app \
  -d groupId=com.example \
  -d artifactId=my-dddjava-app \
  -d javaVersion=21 \
  -o my-dddjava-app.zip

unzip my-dddjava-app.zip
cd my-dddjava-app
```

---

## 📦 添加 DDDJava 依赖

在 `pom.xml` 中添加 DDDJava 的依赖管理器和 Web Starter：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>my-dddjava-app</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>My DDDJava App</name>

    <properties>
        <java.version>21</java.version>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <dddjava.version>1.0.0-SNAPSHOT</dddjava.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <!-- DDDJava BOM: unified version management for all modules -->
            <dependency>
                <groupId>com.dddjava</groupId>
                <artifactId>dddjava-dependencies</artifactId>
                <version>${dddjava.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <!-- DDDJava Web Starter: includes core, auto-config, global exception handler, traceId, OpenAPI -->
        <dependency>
            <groupId>com.dddjava</groupId>
            <artifactId>dddjava-spring-boot-starter-web</artifactId>
        </dependency>

        <!-- MyBatis-Plus: enhanced MyBatis ORM -->
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>

        <!-- H2 Database: in-memory DB for development, zero installation -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>3.5.0</version>
            </plugin>
        </plugins>
    </build>
</project>
```

> [!TIP]
> `dddjava-spring-boot-starter-web` 会自动引入以下能力：
> - **统一响应**：所有 Controller 返回值自动包装为 `R<T>` 格式
> - **全局异常处理**：`GlobalExceptionHandler` 自动捕获并转换异常
> - **链路追踪**：`TraceIdFilter` 自动生成并传递 traceId
> - **OpenAPI 文档**：SpringDoc 自动配置 Swagger UI

---

## ⚙️ 配置 application.yml

在 `src/main/resources/` 下创建 `application.yml`，使用最小化配置：

```yaml
server:
  port: 8080

spring:
  application:
    name: my-dddjava-app

  # H2 in-memory database, no external installation required
  datasource:
    driver-class-name: org.h2.Driver
    url: jdbc:h2:mem:dddjava;DB_CLOSE_DELAY=-1;MODE=MySQL
    username: sa
    password:

  # Enable H2 web console at http://localhost:8080/h2-console
  h2:
    console:
      enabled: true
      path: /h2-console

  # Auto-initialize table structure on startup
  sql:
    init:
      mode: always
      schema-locations: classpath:schema.sql
      continue-on-error: true

# DDDJava framework configuration
dddjava:
  enabled: true                    # Enable DDDJava auto-configuration
  snowflake:
    worker-id: 1                   # Worker node ID (0-31)
    datacenter-id: 1               # Data center ID (0-31)
  log:
    enable-trace-id: true          # Enable trace ID for full-link tracing
  exception:
    enable-detail-message: true    # Show detailed error messages (dev only)
  security:
    enable-xss: true               # Enable XSS filtering
    enable-cors: true              # Enable CORS support
  doc:
    title: "My DDDJava App API"
    description: "API documentation for my first DDDJava application"
    version: "1.0.0"

# MyBatis-Plus configuration
mybatis-plus:
  type-aliases-package: com.example.*.domain.model
  global-config:
    db-config:
      id-type: ASSIGN_ID           # Snowflake ID by default
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl  # Print SQL in dev
```

> [!IMPORTANT]
> 配置中的 `dddjava.enabled: true` 是框架总开关。如果设为 `false`，DDDJava 的所有自动配置都不会生效。

---

## 🏗️ 创建第一个聚合根

聚合根是 DDD 的核心，它封装业务规则并保证数据一致性。我们创建一个 `User` 聚合根。

在 `src/main/java/com/example/user/domain/model/` 下创建 `User.java`：

```java
package com.example.user.domain.model;

import com.dddjava.core.domain.model.AggregateRoot;
import com.dddjava.core.exception.ValidationException;
import com.dddjava.example.user.domain.event.UserCreatedEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * User aggregate root.
 * <p>
 * The User is the aggregate root of the user management bounded context.
 * All modifications to user state must go through domain methods defined here
 * to ensure business invariants are not broken.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class User extends AggregateRoot {

    private static final long serialVersionUID = 1L;

    /** Username (globally unique, immutable). */
    private String username;

    /** Password (encrypted storage). */
    private String password;

    /** Nickname (mutable, for display). */
    private String nickname;

    /** Email address (globally unique). */
    private String email;

    /** Phone number (globally unique). */
    private String phone;

    /** User status: ACTIVE / DISABLED / DELETED. */
    private UserStatus status;

    /** Last login time. */
    private LocalDateTime lastLoginTime;

    /**
     * Static factory method to create a new user.
     * Initial status is ACTIVE, and a UserCreatedEvent is registered.
     *
     * @param username username
     * @param password encrypted password
     * @param email    email address
     * @return new User aggregate root
     */
    public static User create(String username, String password, String email) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        user.setNickname(username);
        user.setStatus(UserStatus.ACTIVE);
        user.setLastLoginTime(null);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // Register domain event (published after persistence)
        user.registerEvent(new UserCreatedEvent(
                null,    // ID not yet generated, filled after persistence
                username,
                email,
                username
        ));

        return user;
    }

    /**
     * Disable the user. Cannot disable a deleted user.
     */
    public void disable() {
        if (this.status == UserStatus.DELETED) {
            throw new ValidationException("Cannot disable a deleted user");
        }
        if (this.status == UserStatus.DISABLED) {
            return; // Idempotent operation
        }
        this.status = UserStatus.DISABLED;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * Enable the user (un-disable). Cannot enable a deleted user.
     */
    public void enable() {
        if (this.status == UserStatus.DELETED) {
            throw new ValidationException("Cannot enable a deleted user");
        }
        if (this.status == UserStatus.ACTIVE) {
            return; // Idempotent operation
        }
        this.status = UserStatus.ACTIVE;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * Delete the user (logical deletion, irreversible).
     */
    public void delete() {
        this.status = UserStatus.DELETED;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * Update user profile (nickname, phone, etc.).
     * Username and email cannot be modified here.
     */
    public void updateProfile(String nickname, String phone) {
        if (this.status == UserStatus.DELETED) {
            throw new ValidationException("Cannot update a deleted user");
        }
        if (nickname != null) {
            this.nickname = nickname;
        }
        if (phone != null) {
            this.phone = phone;
        }
        this.updateTime = LocalDateTime.now();
    }
}
```

> [!NOTE]
> `AggregateRoot` 是 DDDJava 提供的基类，它继承自 `BaseEntity`，内置了：
> - `id`：主键（雪花算法生成）
> - `createTime` / `updateTime`：审计字段
> - `registerEvent()`：注册领域事件
> - `getEvents()` / `clearEvents()`：事件管理

同时创建状态枚举 `UserStatus.java`：

```java
package com.example.user.domain.model;

/**
 * User status enum.
 * ACTIVE -> DISABLED -> ACTIVE (enable)
 * ACTIVE/DISABLED -> DELETED (irreversible)
 */
public enum UserStatus {
    ACTIVE("Active"),
    DISABLED("Disabled"),
    DELETED("Deleted");

    private final String description;

    UserStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
```

> [!IMPORTANT]
> 领域层是纯 POJO，**不依赖任何框架**（不依赖 Spring、MyBatis 等）。这是 DDD 的核心原则——业务逻辑与技术实现解耦。

---

## 📝 创建仓储

仓储（Repository）是聚合根持久化的抽象。接口定义在领域层，实现在基础设施层。

### 仓储接口（领域层）

在 `src/main/java/com/example/user/domain/repository/` 下创建 `UserRepository.java`：

```java
package com.example.user.domain.repository;

import com.dddjava.core.domain.repository.BaseRepository;
import com.example.user.domain.model.User;

import java.util.Optional;

/**
 * User repository interface (defined in domain layer).
 * <p>
 * This is a driven port: the domain layer declares what persistence
 * capabilities it needs, and the infrastructure layer provides the implementation.
 * </p>
 */
public interface UserRepository extends BaseRepository<User, Long> {

    /**
     * Find user by username (globally unique).
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email (globally unique).
     */
    Optional<User> findByEmail(String email);
}
```

> [!TIP]
> 方法命名使用**领域语言**（`findByUsername`），而非技术术语（`selectByUsername`）。这让代码更贴近业务。

### 仓储实现（基础设施层）

在 `src/main/java/com/example/user/infrastructure/persistence/` 下创建 `UserRepositoryImpl.java`：

```java
package com.example.user.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.user.domain.model.User;
import com.example.user.domain.repository.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * User repository implementation using MyBatis-Plus.
 * <p>
 * This is the adapter in the port-adapter pattern.
 * The domain layer defines the interface; this class provides the concrete implementation.
 * </p>
 */
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;

    public UserRepositoryImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            // Insert: ID generated by snowflake algorithm
            userMapper.insert(user);
        } else {
            // Update
            userMapper.updateById(user);
        }
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(userMapper.selectById(id));
    }

    @Override
    public List<User> findAll() {
        return userMapper.selectList(null);
    }

    @Override
    public void deleteById(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getId, id)
        ) > 0;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getEmail, email)
        );
        return Optional.ofNullable(user);
    }
}
```

同时创建 MyBatis-Plus Mapper 接口 `UserMapper.java`：

```java
package com.example.user.infrastructure.persistence;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.user.domain.model.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis-Plus mapper for User entity.
 * BaseMapper provides standard CRUD methods automatically.
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // Standard CRUD methods provided by MyBatis-Plus BaseMapper
    // Add custom query methods here if needed
}
```

> [!NOTE]
> 注意依赖方向：领域层定义 `UserRepository` 接口，基础设施层 `UserRepositoryImpl` 实现它。
> 这就是**依赖倒置**——领域层不依赖基础设施层，而是基础设施层依赖领域层。

---

## 🎯 创建应用服务

应用服务负责用例编排、事务管理和事件发布。它位于领域层之上、接口层之下。

### 创建 Command 和 DTO

在 `src/main/java/com/example/user/application/dto/` 下创建命令和 DTO：

```java
package com.example.user.application.dto;

import com.dddjava.core.base.BaseCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Command to create a user (CQRS write model).
 * Uses Java 21 Record for immutability and built-in validation.
 */
public record CreateUserCommand(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 20, message = "Username must be 3-20 characters")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 20, message = "Password must be 6-20 characters")
        String password,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        String phone
) implements BaseCommand {
}
```

```java
package com.example.user.application.dto;

import com.example.user.domain.model.User;
import com.example.user.domain.model.UserStatus;

import java.time.LocalDateTime;

/**
 * User data transfer object (read model for API responses).
 * Hides sensitive data like password from the API layer.
 */
public record UserDTO(
        Long id,
        String username,
        String nickname,
        String email,
        String phone,
        UserStatus status,
        LocalDateTime createTime
) {
    /**
     * Convert from domain aggregate to DTO.
     */
    public static UserDTO from(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getEmail(),
                user.getPhone(),
                user.getStatus(),
                user.getCreateTime()
        );
    }
}
```

> [!TIP]
> Command 是**写操作**的意图表达，Query 是**读操作**的请求。这是 CQRS（命令查询职责分离）的核心思想。

### 创建领域事件

在 `src/main/java/com/example/user/domain/event/` 下创建 `UserCreatedEvent.java`：

```java
package com.example.user.domain.event;

import com.dddjava.core.event.DomainEvent;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Domain event: user created successfully.
 * Named in past tense as it represents something that has already happened.
 */
public record UserCreatedEvent(
        String eventId,
        Long userId,
        String username,
        String email,
        String nickname,
        LocalDateTime occurredAt
) implements DomainEvent {

    public UserCreatedEvent(Long userId, String username, String email, String nickname) {
        this(UUID.randomUUID().toString(), userId, username, email, nickname, LocalDateTime.now());
    }

    @Override
    public String getEventType() {
        return "UserCreated";
    }

    @Override
    public Object getAggregateId() {
        return userId;
    }

    @Override
    public String getAggregateType() {
        return "User";
    }

    @Override
    public Map<String, Object> getEventData() {
        return Map.of(
                "userId", userId,
                "username", username,
                "email", email
        );
    }
}
```

### 创建应用服务

在 `src/main/java/com/example/user/application/service/` 下创建 `UserApplicationService.java`：

```java
package com.example.user.application.service;

import com.dddjava.core.annotation.ApplicationService;
import com.dddjava.core.event.DomainEventPublisher;
import com.dddjava.core.exception.DuplicateException;
import com.dddjava.core.exception.NotFoundException;
import com.example.user.application.dto.CreateUserCommand;
import com.example.user.application.dto.UserDTO;
import com.example.user.domain.model.User;
import com.example.user.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

/**
 * User application service.
 * <p>
 * Orchestrates the use case: validate -> create aggregate -> persist -> publish events -> return DTO.
 * Manages transaction boundaries and event publishing.
 * </p>
 */
@ApplicationService
public class UserApplicationService {

    private static final Logger log = LoggerFactory.getLogger(UserApplicationService.class);

    private final UserRepository userRepository;
    private final DomainEventPublisher eventPublisher;

    public UserApplicationService(UserRepository userRepository,
                                  DomainEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Create a new user.
     */
    @Transactional(rollbackFor = Exception.class)
    public UserDTO createUser(CreateUserCommand command) {
        log.info("Creating user: username={}, email={}", command.username(), command.email());

        // 1. Validate uniqueness (business rules)
        if (userRepository.findByUsername(command.username()).isPresent()) {
            throw new DuplicateException("Username already exists: " + command.username());
        }
        if (userRepository.findByEmail(command.email()).isPresent()) {
            throw new DuplicateException("Email already registered: " + command.email());
        }

        // 2. Create aggregate root via factory method
        User user = User.create(command.username(), command.password(), command.email());
        if (command.phone() != null) {
            user.setPhone(command.phone());
        }

        // 3. Persist the aggregate
        user = userRepository.save(user);
        log.info("User persisted: userId={}", user.getId());

        // 4. Publish domain events (async subscribers will handle them)
        var events = user.getEvents();
        eventPublisher.publishAll(events);
        user.clearEvents();

        // 5. Return DTO
        return UserDTO.from(user);
    }

    /**
     * Get user by ID.
     */
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
        return UserDTO.from(user);
    }
}
```

> [!IMPORTANT]
> `@ApplicationService` 是 DDDJava 提供的注解，标记此类为应用层服务。
> `@Transactional` 确保数据库操作的原子性——如果持久化失败，事件不会发布。

### 创建事件订阅器（可选）

在 `src/main/java/com/example/user/application/event/` 下创建 `UserCreatedSubscriber.java`：

```java
package com.example.user.application.event;

import com.example.user.domain.event.UserCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Subscriber for UserCreatedEvent.
 * Handles post-creation logic asynchronously (send welcome email, init config, etc.).
 */
@Component
public class UserCreatedSubscriber {

    private static final Logger log = LoggerFactory.getLogger(UserCreatedSubscriber.class);

    @EventListener
    @Async
    public void handleUserCreated(UserCreatedEvent event) {
        log.info("📧 [Event] User created - sending welcome email to: {}", event.email());
        log.info("  userId: {}", event.userId());
        log.info("  username: {}", event.username());
        // In production: emailService.sendWelcomeEmail(event.email(), event.username());
        // In production: userConfigService.initDefaultConfig(event.userId());
    }
}
```

> [!TIP]
> DDDJava 的**自动降级策略**：如果没有引入 RocketMQ，领域事件会自动通过 Spring 的 `ApplicationEventPublisher` 在进程内发布；如果引入了 RocketMQ，会自动切换为分布式消息队列。

---

## 🌐 创建 Controller

Controller 是接口层，负责接收 HTTP 请求、参数校验和返回响应。

在 `src/main/java/com/example/user/interfaces/rest/` 下创建 `UserController.java`：

```java
package com.example.user.interfaces.rest;

import com.dddjava.core.base.R;
import com.example.user.application.dto.CreateUserCommand;
import com.example.user.application.dto.UserDTO;
import com.example.user.application.service.UserApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * User management REST controller.
 * <p>
 * Returns are automatically wrapped into R&lt;T&gt; format by DDDJava's ResponseBodyAdvice.
 * </p>
 */
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Management", description = "User CRUD APIs")
public class UserController {

    private final UserApplicationService userApplicationService;

    public UserController(UserApplicationService userApplicationService) {
        this.userApplicationService = userApplicationService;
    }

    /**
     * Create a new user.
     */
    @PostMapping
    @Operation(summary = "Create user")
    public R<UserDTO> createUser(@Valid @RequestBody CreateUserCommand command) {
        UserDTO userDTO = userApplicationService.createUser(command);
        return R.ok("User created successfully", userDTO);
    }

    /**
     * Get user by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public R<UserDTO> getUserById(@PathVariable Long id) {
        UserDTO userDTO = userApplicationService.getUserById(id);
        return R.ok(userDTO);
    }
}
```

> [!NOTE]
> 你可能注意到了，Controller **没有处理异常**。这是因为 DDDJava 的 `GlobalExceptionHandler` 已经全局捕获了所有异常，统一转换为 `R.fail()` 格式返回。

---

## 📄 创建启动类和建表脚本

### 启动类

在 `src/main/java/com/example/` 下创建 `Application.java`：

```java
package com.example;

import com.dddjava.core.annotation.EnableDDDJava;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point.
 * @EnableDDDJava enables DDDJava auto-configuration.
 */
@SpringBootApplication
@EnableDDDJava
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("""
            ╔══════════════════════════════════════════╗
            ║   🚀 DDDJava Application Started!        ║
            ║   API: http://localhost:8080/api/v1/users║
            ║   Swagger: http://localhost:8080/swagger-ui.html
            ║   H2 Console: http://localhost:8080/h2-console
            ╚══════════════════════════════════════════╝
            """);
    }
}
```

> [!IMPORTANT]
> `@EnableDDDJava` 是 DDDJava 的启动注解，**必须添加**，否则框架的自动配置不会生效。

### 建表脚本

在 `src/main/resources/` 下创建 `schema.sql`：

```sql
-- User table (auto-executed on startup for H2)
CREATE TABLE IF NOT EXISTS user (
    id BIGINT NOT NULL PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) DEFAULT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    last_login_time DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT(1) DEFAULT 0,
    version INT DEFAULT 0,
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email)
);
```

### 项目结构总览

完成后的项目结构应该是这样的：

```text
src/main/java/com/example/
├── Application.java                          # 启动类 (@EnableDDDJava)
└── user/
    ├── application/
    │   ├── dto/
    │   │   ├── CreateUserCommand.java         # 命令 (CQRS 写模型)
    │   │   └── UserDTO.java                   # DTO (CQRS 读模型)
    │   ├── event/
    │   │   └── UserCreatedSubscriber.java      # 事件订阅器
    │   └── service/
    │       └── UserApplicationService.java     # 应用服务
    ├── domain/
    │   ├── event/
    │   │   └── UserCreatedEvent.java           # 领域事件
    │   ├── model/
    │   │   ├── User.java                       # 聚合根
    │   │   └── UserStatus.java                 # 状态枚举
    │   └── repository/
    │       └── UserRepository.java             # 仓储接口
    ├── infrastructure/
    │   └── persistence/
    │       ├── UserMapper.java                 # MyBatis-Plus Mapper
    │       └── UserRepositoryImpl.java         # 仓储实现
    └── interfaces/
        └── rest/
            └── UserController.java             # REST Controller
src/main/resources/
├── application.yml                              # 配置文件
└── schema.sql                                   # 建表脚本
```

---

## ▶️ 启动应用

一切就绪，启动应用：

```bash
mvn spring-boot:run
```

或者在 IDE 中直接运行 `Application.java` 的 `main` 方法。

启动成功后，控制台会输出：

```text
╔══════════════════════════════════════════╗
║   🚀 DDDJava Application Started!        ║
║   API: http://localhost:8080/api/v1/users║
║   Swagger: http://localhost:8080/swagger-ui.html
║   H2 Console: http://localhost:8080/h2-console
╚══════════════════════════════════════════╝
```

> [!TIP]
> 如果遇到端口冲突，可以在 `application.yml` 中修改 `server.port`。

---

## 🧪 测试 API

应用启动后，打开终端测试 API：

### 1. 创建用户

```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "zhangsan",
    "password": "123456",
    "email": "zhangsan@example.com",
    "phone": "13800138000"
  }'
```

预期响应：

```json
{
  "code": 0,
  "message": "User created successfully",
  "data": {
    "id": 1234567890123456789,
    "username": "zhangsan",
    "nickname": "zhangsan",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "status": "ACTIVE",
    "createTime": "2025-01-15T10:30:00"
  },
  "timestamp": 1750000000000,
  "traceId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

> [!NOTE]
> 注意响应中的 `traceId` 字段——这是 DDDJava 自动生成的链路追踪 ID，贯穿整个请求链路，便于问题排查。

### 2. 查询用户

```bash
# Replace {id} with the actual ID from the create response
curl http://localhost:8080/api/v1/users/1234567890123456789
```

### 3. 测试参数校验

```bash
# Username too short (min 3 characters)
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ab",
    "password": "123456",
    "email": "invalid-email"
  }'
```

预期响应（DDDJava 自动捕获校验异常）：

```json
{
  "code": 400,
  "message": "username: Username must be 3-20 characters",
  "data": null,
  "timestamp": 1750000000000,
  "traceId": "b2c3d4e5-f6a7-8901-bcde-f12345678901"
}
```

### 4. 测试业务异常

```bash
# Create duplicate username
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "zhangsan",
    "password": "123456",
    "email": "another@example.com"
  }'
```

预期响应：

```json
{
  "code": 40901,
  "message": "Username already exists: zhangsan",
  "data": null,
  "timestamp": 1750000000000,
  "traceId": "c3d4e5f6-a7b8-9012-cdef-123456789012"
}
```

### 5. 查看 API 文档

打开浏览器访问 [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)，可以看到自动生成的 OpenAPI 文档。

### 6. 查看数据库

打开 [http://localhost:8080/h2-console](http://localhost:8080/h2-console)，使用以下信息登录：
- **JDBC URL**: `jdbc:h2:mem:dddjava`
- **User**: `sa`
- **Password**: (空)

---

## 🎉 恭喜你完成了！

你已经成功创建了一个基于 DDDJava 的用户管理 API 服务！在这个过程中，你学会了：

- ✅ 创建 DDD 四层架构项目（接口层 → 应用层 → 领域层 → 基础设施层）
- ✅ 定义聚合根并封装业务规则
- ✅ 使用仓储模式实现依赖倒置
- ✅ 编写应用服务编排用例
- ✅ 使用领域事件实现解耦
- ✅ 创建 RESTful API 并自动获得统一响应格式
- ✅ 体验自动异常处理和链路追踪

### 📚 下一步建议

现在你已经入门了 DDDJava，推荐继续阅读以下文档深入了解：

1. **[架构设计文档](./ARCHITECTURE.md)** — 了解 DDDJava 的设计理念、分层架构、核心组件和自动降级策略的完整设计

2. **[DDD 概念速查表](./DDD_QUICK_REFERENCE.md)** — 5 分钟回顾 DDD 核心概念（聚合根、值对象、领域服务、仓储、CQRS 等）

3. **[框架对比文档](./COMPARISON.md)** — 了解 DDDJava 与 COLA、RuoYi-Cloud、Pig、mall-swarm 等主流框架的差异，帮助你做出技术选型

### 🔧 进阶实践

掌握基础后，可以尝试以下进阶功能：

| 功能 | 说明 | 配置方式 |
|------|------|----------|
| **切换 MySQL** | 将 H2 切换为 MySQL 生产数据库 | 修改 `application.yml` 中的 `datasource` |
| **启用 Nacos** | 接入服务注册与配置中心 | 取消 `application.yml` 中 Nacos 配置的注释 |
| **启用 Sentinel** | 接入流量控制与熔断降级 | 取消 `application.yml` 中 Sentinel 配置的注释 |
| **启用 Redis 缓存** | 接入分布式缓存 | 添加 Redis 依赖，缓存自动从 Caffeine 切换为 Redis |
| **启用 RocketMQ** | 接入分布式消息队列 | 添加 RocketMQ 依赖，事件自动从进程内切换为 MQ |
| **CQRS 完整模式** | 使用 CommandBus 和 QueryBus | 参考框架源码中的 `SpringCommandBusImpl` 和 `SpringQueryBusImpl` |
| **架构守护测试** | 使用 ArchUnit 验证分层依赖 | 参考 `dddjava-core` 中的 `ArchitectureTest.java` |

> [!TIP]
> DDDJava 的核心设计理念是 **"用户迫切需要什么，我们就提供什么"**。遇到问题随时查阅源码注释，每个类都有详尽的中文说明。

---

<p align="center">
  <strong>只有中国人才懂中国人，选来选去还是 DDDJava 好用。</strong><br>
  <em>— DDDJava Team</em>
</p>
