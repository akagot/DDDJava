# 贡献指南

首先，感谢你考虑为 DDDJava 做贡献！🎉

DDDJava 是一个开源项目，我们欢迎所有人参与贡献。无论是修 Bug、提建议、写文档还是贡献代码，每一点帮助都很有价值。

## 行为准则

请保持友善和尊重。我们希望 DDDJava 社区是一个友好、包容的地方。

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