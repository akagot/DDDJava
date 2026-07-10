# DDD 概念速查表

> 5 分钟快速了解 DDD 核心概念，提升你的架构设计能力！

## 限界上下文 (Bounded Context)

**是什么**：一个业务领域的边界，在边界内术语和规则自洽。

**举例**：
- 在「订单上下文」中，"商品"关注价格、数量、SKU
- 在「库存上下文」中，"商品"关注库位、库存数量、预警阈值
- 在「营销上下文」中，"商品"关注活动标签、满减规则

**DDDJava 中的用法**：
- 每个限界上下文对应一个顶层包，如 `com.dddjava.example.user`
- 不同上下文之间通过领域事件通信

## 实体 (Entity)

**是什么**：有唯一标识的业务对象，标识在整个生命周期中不变。

**特点**：
- 有 ID（唯一标识）
- 可变（属性可以修改）
- 基于 ID 判断相等

**DDDJava 中的用法**：
```java
public class User extends AggregateRoot {
    // id 继承自 BaseEntity
    private String username;
    private String email;
}
```

## 值对象 (Value Object)

**是什么**：没有唯一标识的不可变对象，通过属性值定义相等性。

**特点**：
- 没有 ID
- 不可变
- 基于所有属性判断相等

**DDDJava 中的用法**：
```java
public class Money extends ValueObject {
    private final BigDecimal amount;
    private final String currency;
    
    public Money withAmount(BigDecimal newAmount) {
        return new Money(newAmount, this.currency);
    }
}
```

## 聚合 (Aggregate)

**是什么**：一组相关对象的集合，有一个聚合根作为入口。

**聚合根职责**：
- 保证聚合内的业务不变性
- 对外提供操作接口
- 管理领域事件

**DDDJava 中的用法**：
```java
public class Order extends AggregateRoot {
    private List<OrderItem> items;  // 聚合内的实体
    private OrderStatus status;
    
    public void addItem(Product product, int quantity) {
        // 通过聚合根修改聚合内实体
        items.add(new OrderItem(product, quantity));
        recalculateTotal();
    }
}
```

## 领域服务 (Domain Service)

**是什么**：当一个业务操作不属于任何实体或值对象时，使用领域服务。

**何时用**：
- 操作涉及多个聚合
- 业务规则复杂，不适合放在实体中
- 无状态的业务操作

**DDDJava 中的用法**：
```java
@DomainService
public class UserDomainService {
    public User createUser(String username, String password, String email) {
        validateUniqueUsername(username);
        return User.create(username, password, email);
    }
}
```

## 领域事件 (Domain Event)

**是什么**：领域中已经发生的事实。

**命名规则**：过去式，如 `UserCreatedEvent`、`OrderPaidEvent`

**DDDJava 中的用法**：
```java
// 注册事件
user.registerEvent(new UserCreatedEvent(user.getId(), user.getUsername()));

// 发布事件（在应用服务中）
domainEventPublisher.publishAll(user.getEvents());

// 处理事件
@EventListener
@Async
public void onUserCreated(UserCreatedEvent event) {
    // 发送欢迎邮件、初始化配置...
}
```

## 仓储 (Repository)

**是什么**：聚合的持久化抽象，提供"像集合一样"的访问方式。

**原则**：
- 接口定义在领域层
- 实现在基础设施层
- 每个聚合根有一个仓储

**DDDJava 中的用法**：
```java
// 领域层 - 接口
public interface UserRepository extends BaseRepository<User, Long> {
    Optional<User> findByUsername(String username);
}

// 基础设施层 - 实现
@Repository
public class UserRepositoryImpl extends BaseRepositoryImpl<User, Long> 
    implements UserRepository {
    // 使用 MyBatis-Plus BaseMapper
}
```

## 应用服务 (Application Service)

**是什么**：用例的编排者，不包含业务逻辑。

**职责**：
- 编排领域对象，完成用例
- 管理事务边界
- 发布领域事件
- 权限校验

**DDDJava 中的用法**：
```java
@ApplicationService
@RequiredArgsConstructor
public class UserApplicationService {
    private final UserRepository userRepository;
    private final UserDomainService userDomainService;
    private final DomainEventPublisher eventPublisher;
    
    @Transactional
    public UserDTO createUser(CreateUserCommand command) {
        // 1. 调用领域服务
        User user = userDomainService.createUser(...);
        // 2. 持久化
        userRepository.save(user);
        // 3. 发布领域事件
        eventPublisher.publishAll(user.getEvents());
        // 4. 返回 DTO
        return UserDTO.from(user);
    }
}
```

## CQRS (命令查询职责分离)

**是什么**：将读操作（Query）和写操作（Command）分离到不同的模型。

**DDDJava 中的用法**：
```java
// 命令 - 写操作
CreateUserCommand cmd = new CreateUserCommand("张三", "password", "email@example.com");
UserDTO user = commandBus.dispatch(cmd);

// 查询 - 读操作
UserQuery query = new UserQuery("张三", null);
PageResult<UserDTO> page = queryBus.dispatch(query);
```

## DDDJava 分层速查

| 层 | 职责 | 注解 | 能依赖 |
|----|------|------|--------|
| 接口层 | 接收请求、返回响应 | `@RestController` | 应用层 |
| 应用层 | 用例编排、事务管理 | `@ApplicationService` | 领域层、基础设施层 |
| 领域层 | 业务规则、领域逻辑 | `@DomainService` | 无（纯 POJO） |
| 基础设施层 | 技术实现、外部集成 | `@Repository`、`@Component` | 领域层（实现接口） |

## 常见误区

| 误区 | 正确做法 |
|------|----------|
| 把所有 Service 都放在一个包里 | 区分领域服务和应用程序服务 |
| 在 Controller 中写业务逻辑 | 业务逻辑在领域层，Controller 只做参数校验和调用 |
| 聚合设计得太大 | 小聚合，通过 ID 引用其他聚合 |
| 跨聚合的强一致性 | 使用领域事件实现最终一致性 |
| 领域层依赖 Spring 注解 | 领域层只使用 `@DomainService` 等框架注解，不依赖 Spring 基础设施 |