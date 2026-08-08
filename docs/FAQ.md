# DDDJava 常见问题（FAQ）

> 这里收集了 DDDJava 社区中最常见的问题与解答。如果你的问题不在列表中，欢迎[提交 Issue](https://github.com/dddjava/dddjava/issues) 或在讨论区提问。

## 📋 目录

- [🚀 入门篇](#-入门篇)
  - [DDDJava 是什么？](#dddjava-是什么)
  - [为什么选择 DDDJava 而不是 Spring Boot 原生？](#为什么选择-dddjava-而不是-spring-boot-原生)
  - [我需要先学习 DDD 才能用 DDDJava 吗？](#我需要先学习-ddd-才能用-dddjava-吗)
  - [DDDJava 适合什么规模的项目？](#dddjava-适合什么规模的项目)
  - [DDDJava 的学习曲线如何？](#dddjava-的学习曲线如何)
- [🏗️ 架构篇](#️-架构篇)
  - [DDDJava 的四层架构是什么？](#dddjava-的四层架构是什么)
  - [聚合根、实体、值对象的区别？](#聚合根实体值对象的区别)
  - [为什么领域事件不立即发布？](#为什么领域事件不立即发布)
  - [仓储接口为什么定义在领域层？](#仓储接口为什么定义在领域层)
  - [扩展点（Extension Point）什么时候用？](#扩展点extension-point什么时候用)
  - [状态机什么时候用？](#状态机什么时候用)
- [🔧 使用篇](#-使用篇)
  - [如何配置多数据源？](#如何配置多数据源)
  - [如何处理分布式事务？](#如何处理分布式事务)
  - [如何做权限认证？支持 Sa-Token 吗？](#如何做权限认证支持-sa-token-吗)
  - [如何自定义异常码？](#如何自定义异常码)
  - [如何禁用某些自动配置？](#如何禁用某些自动配置)
  - [如何在测试环境不依赖 Redis/RocketMQ？](#如何在测试环境不依赖-redisrocketmq)
  - [如何添加自定义的领域事件订阅者？](#如何添加自定义的领域事件订阅者)
  - [如何使用扩展点机制？](#如何使用扩展点机制)
  - [如何使用状态机？](#如何使用状态机)
  - [如何启用多级缓存？](#如何启用多级缓存)
- [🚢 部署篇](#-部署篇)
  - [部署到 K8s 有什么注意点？](#部署到-k8s-有什么注意点)
  - [如何打包 Docker 镜像？](#如何打包-docker-镜像)
  - [如何配置 Nacos 配置中心？](#如何配置-nacos-配置中心)
  - [如何使用 Seata AT 模式？](#如何使用-seata-at-模式)
- [🤝 社区篇](#-社区篇)
  - [如何参与贡献？](#如何参与贡献)
  - [发现 bug 怎么报告？](#发现-bug-怎么报告)
  - [商业使用需要付费吗？](#商业使用需要付费吗)
  - [如何获取技术支持？](#如何获取技术支持)

---

## 🚀 入门篇

### DDDJava 是什么？

DDDJava 是一个基于 **DDD（领域驱动设计）+ Spring Cloud Alibaba** 的 Java 服务端框架，受 .NET [Furion](https://gitee.com/dotnetchina/Furion) 框架启发，专为复杂业务系统而生。

它将 DDD 最佳实践（聚合根、值对象、领域事件、CQRS）封装成开箱即用的组件，让你无需从零搭建架构，专注于业务本身。

**核心特性**：

- DDD 四层架构原生支持（接口层 / 应用层 / 领域层 / 基础设施层）
- 内置 CQRS 命令查询分离（`CommandBus` / `QueryBus`）
- 扩展点机制（`@Extension` + `BizScenario` 多场景路由）
- 轻量级状态机（COLA 风格链式 API）
- 多级缓存 + 自动降级（Redis / Caffeine）
- 基于 JDK 21 + Spring Boot 3.5.0

```java
@SpringBootApplication
@EnableDDDJava
public class MyApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyApplication.class, args);
    }
}
```

> [!NOTE]
> 详见 [README.md](../README.md) 与 [架构设计文档](./ARCHITECTURE.md)。

### 为什么选择 DDDJava 而不是 Spring Boot 原生？

Spring Boot 本身是优秀的应用框架，但它不约束你如何组织业务代码。当业务复杂后，容易出现「大 Service、逻辑散落、新人难懂」的大泥球问题。DDDJava 在 Spring Boot 之上补充了 DDD 落地所需的脚手架：

| 维度 | Spring Boot 原生 | DDDJava |
|------|------------------|---------|
| 架构约束 | 无强制约束，依赖团队自觉 | 内置 ArchUnit 架构守卫，编译期即可拦截违规依赖 |
| 业务建模 | 自由发挥 | 聚合根 / 值对象 / 领域事件 / 仓储 一套现成基类 |
| 读写分离 | 需自行设计 | 内置 `CommandBus` / `QueryBus` |
| 多场景差异 | if-else 堆叠 | 扩展点机制按业务场景路由，零 if-else |
| 状态流转 | 手写状态判断 | 轻量级状态机，声明式定义转换 |
| 自动降级 | 需手动配置 | 无 Redis 自动用 Caffeine，无 RocketMQ 自动用进程内事件 |
| 开箱即用 | 需大量样板配置 | 一行 `@EnableDDDJava` 搞定 |

> [!TIP]
> DDDJava 不是替代 Spring Boot，而是在其之上提供 DDD 落地的约定与工具。你仍然可以使用 Spring Boot 的所有原生能力。

### 我需要先学习 DDD 才能用 DDDJava 吗？

**不需要。** DDDJava 的设计目标就是「让不会 DDD 的人也能写出符合 DDD 思想的代码」。

你可以按渐进式路径上手：

1. **第一步（5 分钟）**：把它当成普通 Spring Boot 用，写 `Controller → Service → Repository`，享受统一响应、异常处理、traceId 追踪。
2. **第二步（1 小时）**：开始用 `AggregateRoot` 组织实体，把业务规则收敛到聚合根方法里。
3. **第三步（1 天）**：用 `@DomainService` / `@ApplicationService` 区分领域逻辑与用例编排，引入领域事件。
4. **第四步（按需）**：按需引入 CQRS、扩展点、状态机等高级特性。

> [!TIP]
> 想快速理解 DDD 概念，请阅读 [DDD 概念速查表](./DDD_QUICK_REFERENCE.md)，5 分钟掌握核心术语。

### DDDJava 适合什么规模的项目？

DDDJava 适合**中等及以上复杂度**的业务系统：

- ✅ **适合**：电商、ERP、CRM、SaaS、金融、供应链等业务规则复杂的系统
- ✅ **适合**：微服务架构下的单体服务（每个服务是一个限界上下文）
- ✅ **适合**：团队规模 3 人以上、需要架构约束协作的项目
- ⚠️ **谨慎**：纯 CRUD 无复杂业务逻辑的小工具（杀鸡用牛刀，但也能用）
- ❌ **不适合**：纯前端 BFF、网关聚合等无领域逻辑的薄服务层

> [!NOTE]
> 「复杂度」不看代码量，而看业务规则的丰富程度。如果一个订单的创建涉及定价、优惠、库存、风控等多规则，就值得用 DDDJava。

### DDDJava 的学习曲线如何？

| 阶段 | 学习内容 | 预计耗时 | 难度 |
|------|----------|----------|------|
| 入门 | 基础 CRUD、统一响应、异常处理 | 1 小时 | ⭐ |
| 进阶 | 聚合根、值对象、领域事件 | 1 天 | ⭐⭐ |
| 熟练 | CQRS、仓储模式、应用服务编排 | 3 天 | ⭐⭐ |
| 高级 | 扩展点、状态机、多级缓存 | 1 周 | ⭐⭐⭐ |
| 精通 | 架构守卫、自动降级、分布式事务 | 2 周 | ⭐⭐⭐⭐ |

> [!TIP]
> 框架每个类和方法都有详尽的中文 Javadoc，不是「翻译文档」而是解释「为什么这么设计」。配合 [快速开始](../README.md#-快速开始) 的示例，上手很快。

---

## 🏗️ 架构篇

### DDDJava 的四层架构是什么？

DDDJava 采用经典的 DDD 四层架构，依赖方向遵循**依赖倒置原则**：

```
接口层 (Interfaces)     → Controller / WebSocket / 定时任务
        ↓
应用层 (Application)    → ApplicationService / CQRS / 事件编排
        ↓
领域层 (Domain) ★核心   → AggregateRoot / ValueObject / DomainService
        ↑
基础设施层 (Infrastructure) → RepositoryImpl / Cache / MQ / Lock
```

**核心原则**：领域层是纯 POJO，不依赖任何框架；基础设施层实现领域层定义的接口（依赖倒置）。

> [!NOTE]
> 详见 [架构设计文档 - 分层架构](./ARCHITECTURE.md#分层架构) 与 [DDD 分层速查](./DDD_QUICK_REFERENCE.md#dddjava-分层速查)。

### 聚合根、实体、值对象的区别？

| 概念 | 有无 ID | 可变性 | 相等性判断 | 示例 |
|------|---------|--------|------------|------|
| **聚合根** | 有 | 可变 | 基于 ID | `Order`、`User` |
| **实体** | 有 | 可变 | 基于 ID | `OrderItem`（聚合内实体） |
| **值对象** | 无 | 不可变 | 基于所有属性 | `Money`、`Address` |

```java
// 聚合根：有 ID，管理聚合内实体与事件
public class Order extends AggregateRoot {
    private OrderNo orderNo;          // 强类型 ID（值对象）
    private List<OrderItem> items;    // 聚合内实体
    private Money totalAmount;        // 值对象

    public void addItem(Product product, int qty) {
        items.add(new OrderItem(product.getId(), qty));
        recalculate();
        registerEvent(new OrderItemAddedEvent(this.id));
    }
}

// 值对象：无 ID，不可变，基于属性判等
public final class Money extends ValueObject {
    private final BigDecimal amount;
    private final String currency;
    public Money add(Money other) { ... }  // 返回新对象，不改自身
}
```

> [!TIP]
> 强类型 ID（`Identifier<T>`）也是值对象的一种，详见 [强类型 ID 速查](./DDD_QUICK_REFERENCE.md#强类型-id-速查)。

### 为什么领域事件不立即发布？

DDDJava 中，领域事件在聚合根内通过 `registerEvent()` 注册，但**不立即发布**，而是在应用服务持久化成功后统一发布：

```java
@Transactional
public void createOrder(CreateOrderCommand cmd) {
    Order order = orderDomainService.create(cmd);  // 1. 注册事件（不发布）
    orderRepository.save(order);                    // 2. 持久化
    domainEventPublisher.publishAll(order.getEvents());  // 3. 持久化成功后才发布
    order.clearEvents();
}
```

**原因**：

1. **一致性保证**：如果事件在聚合根方法内立即发布，而后续持久化失败（事务回滚），订阅者已经执行了副作用（发邮件、扣库存），造成数据不一致。
2. **事务边界清晰**：事件发布与业务保存同处一个事务边界，回滚则事件不发布，提交则事件一定发布。
3. **可测试性**：测试时可断言聚合根注册了哪些事件，无需启动事件总线。

> [!WARNING]
> 若需在事务提交后异步处理事件（避免延长事务），可配合 `@TransactionalEventListener(phase = AFTER_COMMIT)` + `@Async`。

### 仓储接口为什么定义在领域层？

这是 DDD **依赖倒置原则（DIP）** 的核心体现：

```java
// 领域层：定义接口（端口）
public interface UserRepository extends BaseRepository<User, Long> {
    Optional<User> findByUsername(String username);
}

// 基础设施层：实现接口（适配器）
@Repository
public class UserRepositoryImpl extends BaseRepositoryImpl<User, Long>
        implements UserRepository {
    // 用 MyBatis-Plus 实现
}
```

**好处**：

- 领域层不依赖 MyBatis / JPA 等技术细节，保持纯 POJO，可独立单元测试。
- 切换持久化技术（如 MyBatis → JPA）只需替换基础设施层实现，领域层零改动。
- 应用层依赖领域层的仓储接口，由 Spring 注入具体实现，符合开闭原则。

> [!NOTE]
> 架构守卫（ArchUnit）会自动验证领域层不依赖基础设施层，详见 [架构守卫](./ARCHITECTURE.md#架构守卫archunit-规则详解)。

### 扩展点（Extension Point）什么时候用？

当同一段逻辑需要**按业务场景差异化**执行时使用。典型场景：

- 不同渠道（App / 小程序 / 海外）的定价规则不同
- 不同租户 / 业务线的审批流程不同
- 同一接口需要支持多种支付方式（支付宝 / 微信 / 银联）

**对比 if-else 方案**：

```java
// ❌ 传统 if-else：逻辑耦合，新增渠道需改原方法
public BigDecimal calculate(Order order) {
    if ("vip".equals(order.getChannel())) { ... }
    else if ("overseas".equals(order.getChannel())) { ... }
    else { ... }
}

// ✅ 扩展点：每个场景独立实现，新增场景不改老代码
@Extension(bizId = "order", useCase = "price", scenario = "vip")
public class VipOrderPriceExt implements OrderPriceExt { ... }

BigDecimal price = extensionExecutor.execute(
    OrderPriceExt.class,
    BizScenario.valueOf("order", "price", order.getChannel()),
    ext -> ext.calculate(order));
```

> [!TIP]
> 详见 [扩展点机制速查](./DDD_QUICK_REFERENCE.md#扩展点机制速查) 与 [架构设计 - 扩展点机制](./ARCHITECTURE.md#扩展点机制设计extension-路由原理)。

### 状态机什么时候用？

当对象有**复杂的状态流转**且流转规则需要严格约束时使用。典型场景：

- 订单状态：待支付 → 已支付 → 已发货 → 已签收 / 已取消
- 审批流：草稿 → 待审批 → 审批中 → 通过 / 驳回
- 账户状态：正常 → 冻结 → 注销

**好处**：

- 非法状态流转在触发时被拦截（如已签收的订单不能再取消）
- 状态流转规则集中定义，避免散落在各处的 `if (status == XX)` 判断
- 支持条件触发（`when`）与动作执行（`perform`）

```java
builder.externalTransition()
    .from(OrderState.PENDING).to(OrderState.PAID).on(OrderEvent.PAY)
    .when(ctx -> ctx.getAmount().compareTo(BigDecimal.ZERO) > 0)
    .perform((from, event, ctx) -> log.info("订单已支付"));
```

> [!TIP]
> 详见 [状态机速查](./DDD_QUICK_REFERENCE.md#状态机速查) 与 [架构设计 - 状态机设计](./ARCHITECTURE.md#状态机设计statehelper--transition-结构)。

---

## 🔧 使用篇

### 如何配置多数据源？

DDDJava 基于 MyBatis-Plus，多数据源推荐使用 `dynamic-datasource-spring-boot-starter`：

```yaml
spring:
  datasource:
    dynamic:
      primary: master
      strict: false
      datasource:
        master:
          url: jdbc:mysql://localhost:3306/dddjava
          username: root
          password: 123456
          driver-class-name: com.mysql.cj.jdbc.Driver
        slave:
          url: jdbc:mysql://localhost:3307/dddjava
          username: root
          password: 123456
          driver-class-name: com.mysql.cj.jdbc.Driver
```

```java
@DS("slave")  // 切换到从库
public List<User> findAllUsers() { ... }
```

> [!NOTE]
> DDDJava 的 `BaseRepositoryImpl` 与多数据源兼容，读写分离时可结合 CQRS 在命令走主库、查询走从库。

### 如何处理分布式事务？

DDDJava 集成 Seata，支持三种模式：

| 模式 | 场景 | 一致性 | 侵入性 |
|------|------|--------|--------|
| **AT** | 大多数跨库事务 | 强一致 | 低（注解即可） |
| **TCC** | 需要自定义补偿 | 强一致 | 高（需实现 try/confirm/cancel） |
| **Saga** | 长事务 | 最终一致 | 中 |

**AT 模式最快接入**：

```java
@GlobalTransactional
public void createOrder(CreateOrderCommand cmd) {
    orderRepository.save(order);        // 订单库
    inventoryService.deduct(cmd);       // 库存库
    pointService.add(cmd.getUserId());  // 积分库
}
```

> [!IMPORTANT]
> 跨聚合的强一致性优先用 Seata AT；若可接受最终一致，优先用领域事件 + 幂等消费，性能更优。

### 如何做权限认证？支持 Sa-Token 吗？

DDDJava 的安全体系以 `SecurityContext` 接口为抽象核心，**天然支持 Sa-Token** 集成。框架不强耦合任何安全框架，由 Web 层拦截器桥接：

```java
@Component
public class SaTokenSecurityInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        StpUtil.checkLogin();                              // Sa-Token 登录校验
        Long userId = StpUtil.getLoginIdAsLong();
        SecurityContextHolder.setContext(                  // 桥接到 DDDJava 上下文
            SecurityContextHolder.UserContext.of(userId, ...));
        return true;
    }

    @Override
    public void afterCompletion(...) {
        SecurityContextHolder.clear();                     // 必须清理，防线程泄漏
    }
}
```

业务代码统一通过 `SecurityUtils` 访问身份，不直接依赖 Sa-Token：

```java
Long userId = SecurityUtils.getCurrentUserId();
if (!SecurityUtils.hasPermission("order:create")) {
    throw new ForbiddenException("无创建订单权限");
}
```

> [!TIP]
> 也支持 Spring Security、JWT 等方案，只需实现桥接拦截器即可。详见 [SecurityUtils 源码](../dddjava-core/src/main/java/com/dddjava/core/security/SecurityUtils.java)。

### 如何自定义异常码？

实现 `ErrorCode` 接口或直接使用常量，框架默认提供 HTTP 语义错误码：

```java
public interface ErrorCode {
    int SUCCESS = 0;
    int BAD_REQUEST = 400;
    int UNAUTHORIZED = 401;
    int FORBIDDEN = 403;
    int NOT_FOUND = 404;
    int CONFLICT = 409;
    int INTERNAL_ERROR = 500;
    int SERVICE_UNAVAILABLE = 503;
}
```

**自定义业务错误码**（建议用 5 位以上数字区分模块）：

```java
public class UserErrorCode {
    public static final int USERNAME_EXISTS = 10001;
    public static final int PASSWORD_TOO_WEAK = 10002;
}

// 使用
throw new BusinessException(UserErrorCode.USERNAME_EXISTS, "用户名已存在");
```

> [!NOTE]
> 区分业务异常（`BusinessException`，WARN 日志，返回前端）与系统异常（`SysException`，ERROR 日志，对前端脱敏）。详见 [SysException 速查](./DDD_QUICK_REFERENCE.md#sysexception-速查)。

### 如何禁用某些自动配置？

DDDJava 提供全局开关与单项排除两种方式：

**方式一：全局开关**（关闭所有自动配置）

```yaml
dddjava:
  enabled: false
```

**方式二：排除特定自动配置类**

```java
@SpringBootApplication(exclude = {
    DDDJavaAutoConfiguration.class,
    WebAutoConfiguration.class
})
public class MyApplication { ... }
```

**方式三：按条件排除**（如禁用 XSS 过滤）

```yaml
dddjava:
  security:
    enable-xss: false
    enable-cors: true
  exception:
    enable-detail-message: false  # 生产环境关闭详细堆栈
```

> [!TIP]
> 各组件均有 `@ConditionalOnClass` 注解，未引入对应依赖（如未引 Redis）时对应实现不会加载，自动降级。

### 如何在测试环境不依赖 Redis/RocketMQ？

DDDJava 的**自动降级**机制让你在测试环境零外部依赖：

| 组件 | 有外部依赖时 | 无外部依赖时（自动降级） |
|------|-------------|------------------------|
| 缓存 | Redis（分布式） | Caffeine（进程内本地） |
| 分布式锁 | Redisson | `ReentrantLock`（本地） |
| 消息队列 | RocketMQ | Spring `ApplicationEvent`（进程内） |
| WorkerId | Redis 分配 | IP 派生 |
| 数据库 | MySQL | H2 内存数据库 |

**测试时无需任何额外配置**，只要 classpath 中没有 Redis / RocketMQ 依赖，框架自动降级为本地实现。

```xml
<!-- 测试 scope 不引入 Redis/RocketMQ 即可 -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

> [!IMPORTANT]
> 降级实现仅用于开发/测试，生产环境务必引入完整依赖以获得分布式能力。

### 如何添加自定义的领域事件订阅者？

定义事件 → 注册事件 → 发布事件 → 订阅处理，四步完成：

```java
// 1. 定义领域事件
public record UserCreatedEvent(Long userId, String username) implements DomainEvent {}

// 2. 在聚合根中注册事件
public class User extends AggregateRoot {
    public static User create(String username, ...) {
        User user = new User(...);
        user.registerEvent(new UserCreatedEvent(user.getId(), username));  // 不立即发布
        return user;
    }
}

// 3. 应用服务持久化后发布
@Transactional
public UserDTO createUser(CreateUserCommand cmd) {
    User user = userDomainService.createUser(...);
    userRepository.save(user);
    domainEventPublisher.publishAll(user.getEvents());  // 持久化成功后发布
    return UserDTO.from(user);
}

// 4. 订阅处理（异步）
@Component
public class UserCreatedSubscriber {
    @EventListener
    @Async
    public void onUserCreated(UserCreatedEvent event) {
        mailService.sendWelcome(event.username());
    }
}
```

> [!TIP]
> 事件命名用过去式（`UserCreatedEvent`），表示「已经发生的事实」。详见 [DDD 概念速查 - 领域事件](./DDD_QUICK_REFERENCE.md#领域事件-domain-event)。

### 如何使用扩展点机制？

四步走：定义扩展点 → 实现差异化扩展 → 注入执行器 → 按场景路由。

```java
// 1. 定义扩展点接口
public interface OrderPriceExt extends ExtensionPoint {
    BigDecimal calculate(Order order);
}

// 2. 为不同场景提供实现
@Extension(bizId = "order", useCase = "price", scenario = "vip")
public class VipOrderPriceExt implements OrderPriceExt {
    public BigDecimal calculate(Order order) { return order.getAmount().multiply("0.8"); }
}

@Extension  // 全局默认兜底
public class DefaultOrderPriceExt implements OrderPriceExt {
    public BigDecimal calculate(Order order) { return order.getAmount(); }
}

// 3. 注入执行器并路由调用
@Resource
private ExtensionExecutor extensionExecutor;

public BigDecimal price(Order order) {
    BizScenario scenario = BizScenario.valueOf("order", "price", order.getChannel());
    return extensionExecutor.execute(OrderPriceExt.class, scenario, ext -> ext.calculate(order));
}
```

路由优先级：精确匹配 → 用例默认 → 业务默认 → 全局默认，四级回退保证总有实现可用。

> [!TIP]
> 详见 [架构设计 - 扩展点机制](./ARCHITECTURE.md#扩展点机制设计extension-路由原理)。

### 如何使用状态机？

使用 `StateMachineBuilder` 链式定义转换规则，再通过 `fire` 触发：

```java
// 1. 定义状态与事件枚举
public enum OrderState implements State { PENDING, PAID, SHIPPED, CANCELLED }
public enum OrderEvent implements Event { PAY, SHIP, CANCEL }

// 2. 构建状态机
StateMachineBuilder<OrderState, OrderEvent, OrderContext> builder = new StateMachineBuilder<>();

builder.externalTransition()
    .from(OrderState.PENDING).to(OrderState.PAID).on(OrderEvent.PAY)
    .when(ctx -> ctx.getAmount().compareTo(BigDecimal.ZERO) > 0)
    .perform((from, event, ctx) -> log.info("订单 {} 已支付", ctx.getOrderId()));

builder.externalTransition()
    .from(OrderState.PAID).to(OrderState.SHIPPED).on(OrderEvent.SHIP)
    .when(ctx -> true)
    .perform((from, event, ctx) -> log.info("已发货"));

// 内部转换：已支付状态下再次收到 PAY 仅记录，不改状态
builder.internalTransition()
    .within(OrderState.PAID).on(OrderEvent.PAY)
    .when(ctx -> true)
    .perform((from, event, ctx) -> log.info("重复支付忽略"));

StateMachine<OrderState, OrderEvent, OrderContext> sm = builder.build("ORDER_SM");

// 3. 触发事件
OrderState newState = sm.fire(OrderState.PENDING, OrderEvent.PAY, context);
```

> [!TIP]
> 多套状态机可用 `StateMachineFactory` 按 `machineId` 集中管理。详见 [状态机速查](./DDD_QUICK_REFERENCE.md#状态机速查)。

### 如何启用多级缓存？

多级缓存在引入 Redis + Caffeine 依赖后**自动启用**，无需额外配置：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>com.github.ben-manes.caffeine</groupId>
    <artifactId>caffeine</artifactId>
</dependency>
```

```java
@Service
public class UserService {
    private final CacheService cacheService;  // 自动注入 MultiLevelCacheService

    public UserDTO getUser(Long userId) {
        String key = "user:" + userId;
        UserDTO cached = cacheService.get(key, UserDTO.class);  // L1→L2→null
        if (cached != null) return cached;
        UserDTO user = userRepository.findById(userId).toDTO();
        cacheService.set(key, user, 30, TimeUnit.MINUTES);      // 同时写 L1+L2
        return user;
    }
}
```

| 层级 | 实现 | 速度 | 作用域 | TTL |
|------|------|------|--------|-----|
| L1 | Caffeine | 纳秒级 | 单节点 | ≤5 分钟 |
| L2 | Redis | 毫秒级 | 全集群 | 10~60 分钟 |

> [!WARNING]
> L1 各节点独立，存在短暂不一致。对一致性要求高的场景，建议数据变更时通过 Redis Pub/Sub 广播失效 L1。详见 [多级缓存速查](./DDD_QUICK_REFERENCE.md#多级缓存速查)。

---

## 🚢 部署篇

### 部署到 K8s 有什么注意点？

**1. WorkerId 分配**：K8s Pod 频繁创建销毁，基于 IP 的 `IpWorkerIdProvider` 可能冲突，建议用 `RedisWorkerIdProvider`（自动分配 + 心跳续约 + 时钟回拨处理）。

```yaml
dddjava:
  snowflake:
    worker-id: 0  # 使用 RedisWorkerIdProvider 时此项被覆盖
```

**2. 健康检查**：配置 Actuator 探针，K8s liveness/readiness 探针指向 `/actuator/health`。

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      probes:
        enabled: true
```

**3. 优雅停机**：Spring Boot 3.5 内置优雅停机，配合 K8s `terminationGracePeriodSeconds`。

```yaml
server:
  shutdown: graceful
spring:
  lifecycle:
    timeout-per-shutdown-phase: 30s
```

**4. 配置外置**：敏感配置（数据库密码、密钥）通过 K8s Secret 注入环境变量，业务配置走 Nacos。

> [!IMPORTANT]
> Pod 副本数超过 32 时，雪花算法 workerId（5 bit，0~31）必然冲突，必须用 `RedisWorkerIdProvider`。详见 [WorkerId 分配策略](./ARCHITECTURE.md#workerid-分配策略ip--redis)。

### 如何打包 Docker 镜像？

**方式一：Spring Boot 分层 JAR（推荐，缓存友好）**

```dockerfile
FROM eclipse-temurin:21-jre AS builder
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY dddjava-dependencies dddjava-dependencies
RUN ./mvnw dependency:go-offline
COPY . .
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/dddjava-example/target/*.jar app.jar
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseZGC"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

**方式二：分层打包（优化镜像构建速度）**

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <layers><enabled>true</enabled></layers>
    </configuration>
</plugin>
```

> [!TIP]
> 生产镜像用 `eclipse-temurin:21-jre-alpine` 进一步缩小体积（约 180MB）。务必使用 JDK 21 运行时。

### 如何配置 Nacos 配置中心？

**1. 引入依赖**（`dddjava-dependencies` 已管理版本）：

```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
</dependency>
```

**2. 配置 `bootstrap.yml`**：

```yaml
spring:
  application:
    name: dddjava-example
  cloud:
    nacos:
      config:
        server-addr: 127.0.0.1:8848
        namespace: prod
        group: DEFAULT_GROUP
        file-extension: yaml
        refresh-enabled: true          # 支持配置热更新
      discovery:
        server-addr: 127.0.0.1:8848
        namespace: prod
```

**3. Nacos 中创建配置**：Data ID 为 `${spring.application.name}.${file-extension}`（如 `dddjava-example.yaml`）。

> [!NOTE]
> 使用 `@RefreshScope` 注解的 Bean 可在 Nacos 配置变更后自动刷新，无需重启。

### 如何使用 Seata AT 模式？

**1. 部署 Seata Server**（TC 事务协调器）：

```bash
docker run --name seata-server -p 8091:8091 -d seataio/seata-server:2.5.0
```

**2. 引入依赖并配置**：

```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-seata</artifactId>
</dependency>
```

```yaml
seata:
  enabled: true
  application-id: ${spring.application.name}
  tx-service-group: dddjava-tx-group
  service:
    vgroup-mapping:
      dddjava-tx-group: default
    grouplist:
      default: 127.0.0.1:8091
```

**3. 业务表添加 `undo_log`**（Seata AT 用于回滚记录）：

```sql
CREATE TABLE undo_log (
    branch_id BIGINT NOT NULL,
    xid VARCHAR(128) NOT NULL,
    context VARCHAR(128) NOT NULL,
    rollback_info LONGBLOB NOT NULL,
    log_status INT NOT NULL,
    log_created DATETIME NOT NULL,
    log_modified DATETIME NOT NULL,
    PRIMARY KEY (branch_id)
);
```

**4. 使用 `@GlobalTransactional`**：

```java
@GlobalTransactional(timeoutMills = 60000)
public void createOrder(CreateOrderCommand cmd) {
    orderRepository.save(order);
    inventoryFeignClient.deduct(cmd.getProductId(), cmd.getQty());
    accountFeignClient.debit(cmd.getUserId(), cmd.getAmount());
}
```

> [!IMPORTANT]
> AT 模式要求所有参与方共享同一个 Seata Server 且数据源被 Seata 代理。跨服务的 TCC 模式封装将在 v2.0.0 LTS 提供。

---

## 🤝 社区篇

### 如何参与贡献？

DDDJava 欢迎所有形式的贡献：修 Bug、提建议、写文档、贡献代码。详见 [贡献指南](../CONTRIBUTING.md)。

**快速开始**：

1. Fork 仓库并克隆到本地
2. 创建分支：`git checkout -b feature/your-feature`
3. 编码并通过测试：`./mvnw test`
4. 遵循 [Conventional Commits](https://www.conventionalcommits.org/) 提交
5. 提交 PR 并等待 Review

**贡献者等级**：Contributor → Collaborator → Maintainer，详见 [贡献指南 - 贡献者等级](../CONTRIBUTING.md#-贡献者等级)。

### 发现 bug 怎么报告？

请通过 [GitHub Issues](https://github.com/dddjava/dddjava/issues) 提交 Bug 报告，使用 `.github/ISSUE_TEMPLATE/bug_report.yml` 模板。

一个好的 Bug 报告应包含：

1. **环境信息**：JDK 版本、操作系统、DDDJava 版本
2. **复现步骤**：尽可能详细
3. **期望行为** vs **实际行为**
4. **日志 / 截图**（如有）

> [!TIP]
> 提交前请先搜索是否已有相同 Issue，避免重复。安全漏洞请勿公开 Issue，参考 [安全政策](https://github.com/dddjava/dddjava/security/policy) 私下披露。

### 商业使用需要付费吗？

**不需要。** DDDJava 基于 [MIT License](../LICENSE) 开源，可自由用于商业项目，包括：

- ✅ 商业产品中使用
- ✅ 修改源码后闭源使用
- ✅ 销售基于 DDDJava 的产品

唯一要求是保留原始版权声明与许可证文本。

> [!NOTE]
> MIT 是最宽松的开源协议之一，无「传染性」（不像 GPL 要求衍生作品也开源）。你可以放心用于闭源商业项目。

### 如何获取技术支持？

| 渠道 | 适用场景 | 响应速度 |
|------|----------|----------|
| [GitHub Issues](https://github.com/dddjava/dddjava/issues) | Bug 报告、功能建议 | 1-3 天 |
| [GitHub Discussions](https://github.com/dddjava/dddjava/discussions) | 技术讨论、使用疑问 | 1-2 天 |
| [FAQ](./FAQ.md) | 常见问题自查 | 即时 |
| [架构设计文档](./ARCHITECTURE.md) | 深入理解设计 | 即时 |
| 源码 Javadoc | API 细节查询 | 即时 |

> [!TIP]
> 提问前请先搜索 FAQ、Issue 与文档，避免重复提问。提问时附上环境信息与复现步骤，能更快获得帮助。

---

<p align="center">
  <em>还有疑问？欢迎在 <a href="https://github.com/dddjava/dddjava/discussions">讨论区</a> 留言，社区会尽快回复！</em>
</p>
