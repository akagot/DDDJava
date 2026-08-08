# 贡献指南

**语言 / Language**：[简体中文](./CONTRIBUTING.md) | [English](./CONTRIBUTING_EN.md)

首先，感谢你考虑为 DDDJava 做贡献！🎉

DDDJava 是一个开源项目，我们欢迎所有人参与贡献。无论是修 Bug、提建议、写文档还是贡献代码，每一点帮助都很有价值。

## 行为准则

参与本项目即代表你同意遵守 [行为准则](./CODE_OF_CONDUCT.md)。请保持友善和尊重，我们希望 DDDJava 社区是一个友好、包容的地方。如遇不当行为，请通过 Issue 私下联系 Maintainer 团队。

---

## 🏗️ 开发环境搭建

### 环境要求

| 工具 | 版本 | 说明 |
|------|------|------|
| JDK | 21 LTS | 必须，框架依赖虚拟线程 / Record / 模式匹配 |
| Maven | 3.9+ | 可选，项目内置 Maven Wrapper |
| Git | 2.30+ | 版本控制 |
| IDE | IntelliJ IDEA 2024.1+ | 推荐，支持 JDK 21 与 Spring Boot 3.5 |

### 安装 JDK 21

**方式一：使用 [mise](https://mise.jdx.dev/)（推荐，多版本管理）**

```bash
# 安装 mise
curl https://mise.run | sh

# 在项目根目录自动切换 JDK 版本（项目已含 mise.toml）
cd dddjava
mise install   # 自动读取 mise.toml 安装 JDK 21
```

**方式二：使用 [SDKMAN](https://sdkman.io/)**

```bash
# 安装 SDKMAN
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

# 安装 JDK 21
sdk install java 21.0.5-tem

# 验证
java -version
```

### Maven Wrapper 使用

项目已内置 Maven Wrapper（`mvnw` / `mvnw.cmd`），**无需本地预装 Maven**：

```bash
# Linux / macOS
./mvnw clean install -DskipTests

# Windows
mvnw.cmd clean install -DskipTests

# 运行测试
./mvnw test

# 运行示例
cd dddjava-example
./mvnw spring-boot:run
```

> [!TIP]
> Maven Wrapper 会自动下载指定版本的 Maven 到 `.mvn/` 目录，保证所有贡献者使用统一的构建版本。

### 验证环境

```bash
# 克隆项目
git clone https://github.com/dddjava/dddjava.git
cd dddjava

# 编译全部模块
./mvnw clean compile

# 运行全部测试（含 ArchUnit 架构测试）
./mvnw test

# 启动示例应用验证
cd dddjava-example && ./mvnw spring-boot:run
```

---

## 🧪 测试规范

### 测试要求

所有 PR **必须通过 `./mvnw test`**，包括 ArchUnit 架构测试。未通过的 PR 不予合并。

### 测试分层

| 层 | 测试类型 | 工具 | 要求 |
|----|----------|------|------|
| 领域层 | 单元测试 | JUnit 5 | 必须，覆盖业务规则与不变性 |
| 应用层 | Mock 测试 | JUnit 5 + Mockito | 必须，验证用例编排 |
| 基础设施层 | 集成测试 | Testcontainers | 推荐，验证外部集成 |
| 架构 | 架构测试 | ArchUnit | 必须，验证分层依赖 |

### ArchUnit 架构测试

DDDJava 内置架构守卫测试（`dddjava-core/src/test/.../ArchitectureTest.java`），验证：

- 领域层不依赖应用层 / 基础设施层 / Spring 框架
- Controller / Service 命名规范
- 仓储接口位于领域层
- 模块间无循环依赖

```bash
# 单独运行架构测试
cd dddjava-core
./mvnw test -Dtest=ArchitectureTest
```

### 编写测试示例

```java
@DisplayName("订单领域逻辑测试")
class OrderTest {

    @Test
    @DisplayName("库存不足时应抛出异常")
    void shouldThrowWhenStockInsufficient() {
        Order order = Order.create("NO001", BigDecimal.ZERO);
        assertThrows(BusinessException.class, () -> order.deductStock(100));
    }

    @Test
    @DisplayName("扣减库存后应注册领域事件")
    void shouldRegisterEventWhenStockDeducted() {
        Order order = Order.create("NO001", new BigDecimal("100"));
        order.deductStock(10);
        assertFalse(order.getEvents().isEmpty());
    }
}
```

> [!IMPORTANT]
> 新增功能必须附带测试。Bug 修复应附带回归测试，防止复现。测试覆盖率建议 ≥ 70%。

---

## 📝 提交规范

DDDJava 遵循 [Conventional Commits](https://www.conventionalcommits.org/zh-hans/) 规范，统一提交信息格式，便于自动生成 CHANGELOG。

### 格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

### 类型（type）

| 类型 | 含义 | 示例 |
|------|------|------|
| `feat` | 新功能 | `feat(extension): 新增扩展点四级路由回退` |
| `fix` | Bug 修复 | `fix(core): 修复 CommandBus 接口签名不匹配` |
| `docs` | 文档变更 | `docs: 新增 FAQ 与 ROADMAP 文档` |
| `refactor` | 重构（不改功能） | `refactor(cache): 重构多级缓存降级逻辑` |
| `perf` | 性能优化 | `perf(snowflake): 优化 workerId 分配性能` |
| `test` | 测试相关 | `test(statemachine): 补充状态机边界测试` |
| `chore` | 构建 / 工具变动 | `chore: 升级 Maven Wrapper 版本` |
| `style` | 代码格式（不影响逻辑） | `style: 统一缩进为 4 空格` |
| `ci` | CI/CD 变更 | `ci: 新增 ArchUnit 检查工作流` |

### 作用域（scope）

常用 scope：`core` / `extension` / `statemachine` / `starter` / `web` / `example` / `docs` / `ci`。

### 示例

```bash
# 功能提交
git commit -m "feat(statemachine): 支持内部转换（internalTransition）"

# Bug 修复（带 body）
git commit -m "fix(core): 修复多级缓存 L1 过期校验问题

L1 缓存条目过期后未正确失效，导致读到脏数据。
增加 isExpired() 校验并在过期时主动 invalidate。"

# 关联 Issue
git commit -m "fix(core): 修复 Redis workerId 心跳续约失败

Closes #123"
```

> [!WARNING]
> 提交信息使用中文或英文均可，但 `type` 与 `scope` 必须用英文。一个提交只做一件事，避免混合多个变更。

---

## 🌐 文档翻译规范

DDDJava 文档采用**中英文同步维护**，中文为主版本，英文为同步翻译。

### 文档清单

| 文档 | 中文 | 英文 |
|------|------|------|
| README | `README.md` | `README_EN.md` |
| 贡献指南 | `CONTRIBUTING.md` | `CONTRIBUTING_EN.md` |
| 行为准则 | `CODE_OF_CONDUCT.md` | `CODE_OF_CONDUCT_EN.md` |
| 架构设计 | `docs/ARCHITECTURE.md` | `docs/ARCHITECTURE_EN.md` |
| 更新日志 | `CHANGELOG.md` | 中英双语混合 |

### 同步流程

1. **先改中文**：以中文版为源头，修改后提交。
2. **同步英文**：在同一 PR 中更新对应英文文档，保持内容一致。
3. **链接互指**：每个文档顶部提供语言切换链接。
4. **术语统一**：参考术语表（DDD 专有名词保持一致翻译）。

### 常用术语对照

| 中文 | English |
|------|---------|
| 聚合根 | Aggregate Root |
| 值对象 | Value Object |
| 领域事件 | Domain Event |
| 仓储 | Repository |
| 应用服务 | Application Service |
| 领域服务 | Domain Service |
| 扩展点 | Extension Point |
| 状态机 | State Machine |

> [!TIP]
> 欢迎参与翻译贡献！若发现中英文不一致，提 Issue 标注 `documentation` 标签即可。

---

## 🐛 Issue 报告规范

### 使用模板

提交 Issue 请使用 `.github/ISSUE_TEMPLATE/` 下的模板：

| 模板 | 用途 |
|------|------|
| `bug_report.yml` | Bug 报告 |
| `feature_request.yml` | 功能建议 |
| `question.yml` | 使用疑问 |

### Bug 报告要求

一个好的 Bug 报告应包含：

1. **标题**：简洁描述问题（如「多级缓存在 Redis 断连时未降级」）
2. **环境信息**：JDK 版本、操作系统、DDDJava 版本、相关依赖版本
3. **复现步骤**：尽可能详细，最好有最小可复现示例
4. **期望行为** vs **实际行为**
5. **日志 / 截图**（如有，注意脱敏）

### 提交前检查

> [!IMPORTANT]
> 提交前请先搜索已有 Issue，避免重复。安全漏洞请勿公开 Issue，私下联系 Maintainer。

---

## 🔄 PR 流程

### 完整流程

```
1. Fork 仓库
   ↓
2. 克隆 Fork 并创建分支
   git checkout -b feature/your-feature
   ↓
3. 编码 + 测试
   ./mvnw test  （必须全部通过）
   ↓
4. 提交（遵循 Conventional Commits）
   git commit -m "feat(xxx): 你的功能"
   ↓
5. 推送到你的 Fork
   git push origin feature/your-feature
   ↓
6. 创建 PR（使用 PR 模板）
   目标分支：main
   ↓
7. 等待 Review（CODEOWNERS 自动指定 Reviewer）
   ↓
8. 根据 Review 意见修改并推送
   ↓
9. Review 通过 → 合并
```

### 分支命名

| 前缀 | 用途 | 示例 |
|------|------|------|
| `feature/` | 新功能 | `feature/dynamic-controller` |
| `fix/` | Bug 修复 | `fix/cache-degradation` |
| `docs/` | 文档 | `docs/add-faq` |
| `refactor/` | 重构 | `refactor/state-machine` |
| `chore/` | 构建 / 工具 | `chore/upgrade-deps` |

### PR 检查清单

提交 PR 前请确认：

- [ ] `./mvnw test` 全部通过
- [ ] ArchUnit 架构测试通过
- [ ] 遵循 Conventional Commits 提交规范
- [ ] 新增功能附带测试
- [ ] 公共 API 有中文 Javadoc
- [ ] 文档已更新（含中英文同步）
- [ ] 无硬编码的密码 / 密钥

> [!NOTE]
> PR 合并后，你的贡献将出现在 [CHANGELOG](./CHANGELOG.md) 中。感谢你的付出！

---

## 🏆 贡献者等级

DDDJava 根据贡献程度划分三个等级，等级越高权限越大。

| 等级 | 获取条件 | 权限 |
|------|----------|------|
| **Contributor** | 至少 1 个 PR 被合并 | 头像列入贡献者名单 |
| **Collaborator** | 持续贡献，累计 5+ 个 PR 被 Maintainer 认可 | 可参与 Review、分配 Issue、合并非核心模块 PR |
| **Maintainer** | 长期活跃贡献，获团队邀请 | 可合并任意 PR、发布版本、参与路线图决策 |

### 升级路径

```
Contributor（1+ PR 合并）
       │ 持续贡献
       ▼
Collaborator（5+ PR，Maintainer 邀请）
       │ 长期活跃
       ▼
Maintainer（团队邀请，参与核心决策）
```

### 贡献形式

不仅限于代码，以下形式均计入贡献：

- 📝 文档撰写与翻译
- 🐛 高质量 Bug 报告
- 💡 功能建议与设计讨论
- 🧪 测试用例补充
- 📢 在技术社区推广 DDDJava
- 🤝 帮助解答 Issue 中的疑问

> [!TIP]
> 想成为 Collaborator？持续提交高质量 PR，或在 Discussions 中积极帮助其他用户，Maintainer 会主动关注。

---

## 如何贡献

### 报告 Bug

如果你发现了 Bug，请通过 Issue 告诉我们。一个好的 Bug 报告应该包含：

1. **标题**：简洁描述问题
2. **环境信息**：JDK 版本、操作系统、框架版本
3. **复现步骤**：尽可能详细地描述如何复现
4. **期望行为**：你期望发生什么
5. **实际行为**：实际发生了什么
6. **截图/日志**：如果有的话

### 功能建议

有好的想法？欢迎提出！请先在 Issue 中描述：

- 你想要解决什么问题
- 你的解决方案是什么
- 有没有替代方案

### 提交代码

1. **Fork** 本仓库
2. 克隆到本地：
   ```bash
   git clone https://github.com/YOUR_USERNAME/dddjava.git
   ```
3. 创建分支：
   ```bash
   git checkout -b feature/your-feature-name
   ```
4. 编写代码并测试
5. 提交：
   ```bash
   git commit -m "feat: 你的功能描述"
   ```
6. 推送并创建 PR：
   ```bash
   git push origin feature/your-feature-name
   ```

## 开发规范

### 提交信息规范

使用 [Conventional Commits](https://www.conventionalcommits.org/zh-hans/) 格式：

```
<type>(<scope>): <subject>

<body>

<footer>
```

类型（type）：
- `feat`：新功能
- `fix`：修复 Bug
- `docs`：文档
- `style`：格式（不影响代码运行的变动）
- `refactor`：重构
- `perf`：性能优化
- `test`：测试
- `chore`：构建过程或辅助工具的变动

### 代码风格

- 遵循 [阿里巴巴 Java 开发手册](https://github.com/alibaba/p3c)
- 使用 Lombok 减少样板代码
- 所有公共 API 必须有中文 Javadoc
- 领域层代码不依赖任何框架（Spring、MyBatis 等）
- 使用 Java 21 特性（Record、模式匹配、文本块等）

### DDD 分层规范

```
领域层 (domain)：
  - 不依赖任何框架
  - 只包含业务逻辑
  - 定义 Repository 接口

应用层 (application)：
  - 编排领域对象
  - 管理事务边界
  - 处理 DTO 转换

基础设施层 (infrastructure)：
  - 实现 Repository 接口
  - 集成外部系统
  - 提供技术能力

接口层 (interfaces)：
  - 接收 HTTP/gRPC 请求
  - 参数校验
  - 返回统一响应 R<T>
```

### 测试规范

- 领域层必须有单元测试
- 应用层使用 Mock 测试
- 基础设施层使用集成测试（Testcontainers）
- 架构测试使用 ArchUnit 验证分层依赖

## 本地开发

```bash
# 克隆项目
git clone https://github.com/dddjava/dddjava.git
cd dddjava

# 编译安装
mvn clean install -DskipTests

# 运行示例
cd dddjava-example
mvn spring-boot:run

# 运行测试
mvn test

# 运行架构测试
cd dddjava-core
mvn test -Dtest=ArchitectureTest
```

## 项目结构

```
dddjava/
├── dddjava-core/              # 核心框架代码
├── dddjava-spring-boot-starter/    # 自动配置
├── dddjava-spring-boot-starter-web/ # Web 自动配置
├── dddjava-example/           # 示例应用
└── docs/                      # 文档
```

## 获取帮助

- 提交 [Issue](https://github.com/dddjava/dddjava/issues)
- 查看 [README](README.md)

---

再次感谢你的贡献！❤️