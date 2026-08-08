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

---

## 扩展点机制速查

**是什么**：按业务场景（bizId + useCase + scenario）动态路由到差异化实现，替代 if-else 堆叠。

**何时用**：同一逻辑在不同渠道 / 租户 / 业务线下的实现不同时。

**DDDJava 中的用法**：

```java
// 1. 定义扩展点接口
public interface OrderPriceExt extends ExtensionPoint {
    BigDecimal calculate(Order order);
}

// 2. 差异化实现（按场景绑定）
@Extension(bizId = "order", useCase = "price", scenario = "vip")
public class VipOrderPriceExt implements OrderPriceExt { ... }

@Extension  // 全局默认兜底
public class DefaultOrderPriceExt implements OrderPriceExt { ... }

// 3. 路由调用
@Resource
private ExtensionExecutor extensionExecutor;

BigDecimal price = extensionExecutor.execute(
    OrderPriceExt.class,
    BizScenario.valueOf("order", "price", order.getChannel()),
    ext -> ext.calculate(order));
```

**路由优先级**（逐级回退）：精确匹配 → 用例默认 → 业务默认 → 全局默认。

> [!TIP]
> 详见 [架构设计 - 扩展点机制](./ARCHITECTURE.md#扩展点机制设计extension-路由原理)。

## 状态机速查

**是什么**：声明式定义对象状态流转规则，约束合法转换，拦截非法流转。

**何时用**：订单、审批、账户等有复杂状态流转且需严格约束的场景。

**DDDJava 中的用法**：

```java
// 1. 定义状态与事件
public enum OrderState implements State { PENDING, PAID, SHIPPED }
public enum OrderEvent implements Event { PAY, SHIP }

// 2. 链式构建转换规则
StateMachineBuilder<OrderState, OrderEvent, OrderCtx> builder = new StateMachineBuilder<>();

builder.externalTransition()                          // 外部转换：状态变化
    .from(OrderState.PENDING).to(OrderState.PAID).on(OrderEvent.PAY)
    .when(ctx -> ctx.getAmount().compareTo(ZERO) > 0)
    .perform((from, event, ctx) -> log.info("已支付"));

builder.internalTransition()                           // 内部转换：仅执行动作
    .within(OrderState.PAID).on(OrderEvent.PAY)
    .when(ctx -> true)
    .perform((from, event, ctx) -> log.info("重复支付忽略"));

StateMachine<OrderState, OrderEvent, OrderCtx> sm = builder.build("ORDER_SM");

// 3. 触发事件
OrderState next = sm.fire(OrderState.PENDING, OrderEvent.PAY, ctx);
```

| 转换类型 | 状态变化 | 用途 |
|----------|----------|------|
| `externalTransition()` | 变化 | 正常状态流转 |
| `internalTransition()` | 不变 | 自循环仅执行动作 |

> [!TIP]
> 多套状态机用 `StateMachineFactory` 按 `machineId` 集中管理。详见 [架构设计 - 状态机](./ARCHITECTURE.md#状态机设计statehelper--transition-结构)。

## 多级缓存速查

**是什么**：L1（Caffeine 本地）+ L2（Redis 分布式）两级缓存，兼顾性能与一致性，自动降级。

**何时用**：读多写少、可容忍短暂不一致的查询场景。

**DDDJava 中的用法**：

```java
@Service
public class UserService {
    private final CacheService cacheService;  // 自动注入 MultiLevelCacheService

    public UserDTO getUser(Long userId) {
        String key = "user:" + userId;
        // 读取：L1 → L2 → null
        UserDTO cached = cacheService.get(key, UserDTO.class);
        if (cached != null) return cached;
        // 回源
        UserDTO user = userRepository.findById(userId).toDTO();
        // 写入：同时写 L1 + L2
        cacheService.set(key, user, 30, TimeUnit.MINUTES);
        return user;
    }

    public void updateUser(Long userId, UserDTO dto) {
        userRepository.save(dto);
        cacheService.delete("user:" + userId);  // 同时删 L1 + L2
    }
}
```

| 层级 | 实现 | 速度 | TTL |
|------|------|------|-----|
| L1 | Caffeine | 纳秒级 | ≤5 分钟 |
| L2 | Redis | 毫秒级 | 10~60 分钟 |

> [!WARNING]
> 引入 Redis + Caffeine 依赖后自动启用。无 Redis 时自动降级为仅 Caffeine。

## SysException 速查

**是什么**：系统异常基类，表示技术性、非业务预期的异常（如 DB 超时、RPC 失败、NPE）。

**与 BusinessException 的区别**：

| 维度 | `BusinessException` | `SysException` |
|------|---------------------|----------------|
| 原因 | 业务规则不满足 | 技术故障 |
| 日志级别 | WARN | ERROR |
| 用户可见 | 是（返回前端） | 否（脱敏为"系统繁忙"） |
| 示例 | 余额不足、参数非法 | DB 连接失败、序列化错误 |

**DDDJava 中的用法**：

```java
// 业务异常：业务规则不满足
throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");

// 系统异常：技术故障（包装底层异常，保留堆栈）
try {
    String json = objectMapper.writeValueAsString(obj);
} catch (JsonProcessingException e) {
    throw new SysException(ErrorCode.INTERNAL_ERROR, "对象序列化失败", e);
}

// 系统异常：可携带诊断数据（仅日志，不返回前端）
throw new SysException(ErrorCode.INTERNAL_ERROR, "RPC 调用失败", cause, requestData);
```

> [!TIP]
> 判定口诀：业务规则不满足 → `BusinessException`；系统跑不动 → `SysException`。

## 强类型 ID 速查

**是什么**：将 `Long` / `String` 类型的 ID 包装为独立类型，编译期阻止不同 ID 误用。

**为什么用**：`transfer(Long from, Long to)` 传反参数也能编译，强类型 ID 让此类错误在编译期暴露。

**DDDJava 中的用法**：

```java
// 1. 定义强类型 ID
public final class UserId extends Identifier<Long> {
    public UserId(Long value) { super(value); }
}
public final class OrderId extends Identifier<String> {
    public OrderId(String value) { super(value); }
}

// 2. 在聚合根中使用
public class Order extends AggregateRoot {
    private final OrderId orderId;   // 不会与 UserId 混淆
    private final UserId userId;
}

// 3. 方法签名自带类型安全
public void ship(OrderId orderId) { ... }  // 传 UserId 会编译报错！

// 获取底层值
Long id = userId.getValue();
```

| 收益 | 说明 |
|------|------|
| 编译期防错 | 类型不匹配直接编译失败 |
| 自文档化 | 方法签名即文档 |
| 可携带校验 | 工厂方法中校验格式 / 范围 |

> [!NOTE]
> 建议子类声明为 `final`，保证 ID 类型封闭性。详见 [Identifier 源码](../dddjava-core/src/main/java/com/dddjava/core/domain/model/Identifier.java)。

## 软删除聚合根速查

**是什么**：删除时不物理移除记录，而是标记 `deleted=true`，查询自动过滤，支持恢复与审计。

**何时用**：订单、用户、合同等需要审计追溯 / 可恢复的核心业务数据。

**DDDJava 中的用法**：

```java
public class Order extends SoftDeletableAggregateRoot {
    private String orderNo;
    private OrderStatus status;

    // 业务删除入口：封装在聚合根内，保证规则完整
    public void cancel() {
        if (status == OrderStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "已完成订单不可取消");
        }
        // 执行软删除 + 注册事件
        softDelete(new OrderCancelledEvent(this.id));
    }
}

// 应用层调用
order.cancel();
orderRepository.save(order);          // deleted=true 被持久化
domainEventPublisher.publishAll(order.getEvents());
```

| 维度 | 软删除 | 硬删除 |
|------|--------|--------|
| 数据保留 | 是 | 否 |
| 可恢复 | 是 | 否 |
| 审计合规 | 满足 | 不满足 |
| 唯一约束 | 需配合 deleted 联合约束 | 无此问题 |

> [!TIP]
> `softDelete()` 是幂等的，重复调用无副作用。MyBatis-Plus 逻辑删除插件会自动过滤已删除数据。详见 [SoftDeletableAggregateRoot 源码](../dddjava-core/src/main/java/com/dddjava/core/domain/model/SoftDeletableAggregateRoot.java)。