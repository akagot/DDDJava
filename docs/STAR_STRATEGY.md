# DDDJava Star 增长运营策略

> 本文档为 DDDJava 仓库的内部 Star 运营指南，不对外公开。
> 目标：6 个月内获得 1000+ Star，1 年内进入主流技术圈层。
> 最后更新：2026-08-08

---

## 目录

1. [🎯 目标设定](#-目标设定)
2. [📊 竞品分析](#-竞品分析)
3. [🎨 仓库门面优化](#-仓库门面优化)
4. [📢 推广渠道矩阵](#-推广渠道矩阵)
5. [📅 内容运营计划](#-内容运营计划)
6. [🎁 用户激励机制](#-用户激励机制)
7. [🏆 社区运营](#-社区运营)
8. [🤝 与其他项目合作](#-与其他项目合作)
9. [📈 数据监控](#-数据监控)
10. [🚀 发布节奏](#-发布节奏)
11. [⚠️ 风险与应对](#-风险与应对)
12. [📋 行动清单（Checklist）](#-行动清单checklist)

---

## 🎯 目标设定

DDDJava 作为新生 Java DDD 框架，Star 增长分为四个阶段。每个阶段配以明确指标与验证方式，避免空喊口号。

| 时间节点 | Star 目标 | Fork 目标 | 核心动作 | 验证方式 |
|---------|----------|----------|---------|---------|
| 1 个月 | 100 Star | 10 Fork | 种子用户冷启动，门面优化 | star-history.com 截图 |
| 3 个月 | 500 Star | 50 Fork | 内容矩阵铺设，进入 awesome-java | 进入 awesome-java PR 合并 |
| 6 个月 | 1000+ Star | 100+ Fork | 海外渠道 + 技术大会曝光 | Hacker News Show HN 上榜 |
| 1 年 | 进入 Awesome Lists + 主流技术圈层 | — | 与 COLA/Sa-Token 互推，建立生态 | 行业 KOL 转发/引用 |

> [!NOTE]
> Star 数仅是结果指标，过程指标（文档访问量、Discussions 活跃度、PR 数）更值得关注。冷启动期 1 个高质量 Star 的价值远高于 10 个机器/僵尸 Star，因此全程**拒绝刷量**。

### 阶段性里程碑

- **M1（第 1 个月）**：完成门面优化、首篇爆款文章、10 位种子用户内测。
- **M2（第 3 个月）**：v1.0.0 正式发布、进入 awesome-java、中文社区基础认知建立。
- **M3（第 6 个月）**：海外渠道打开、Show HN 上榜、Discussions 周活跃用户 ≥ 20。
- **M4（第 1 年）**：技术大会演讲 ≥ 1 场、与 2 个以上同类项目建立互推。

---

## 📊 竞品分析

选取 Java 生态中具备代表性的框架进行对标，分析其 Star 增长路径与运营策略，提炼可复用的打法。

### 竞品概览

| 项目 | Star 数 | 定位 | 增长路径特征 |
|------|--------|------|------------|
| [COLA](https://github.com/alibaba/COLA) | 12.8k | 阿里出品 DDD 脚手架 | 大厂背书 + 《代码不朽》书籍 + 阿里技术生态 |
| [Sa-Token](https://github.com/dromara/sa-token) | 19k | 轻量鉴权框架 | 文档极度详尽 + dromara 社区 + 持续 SEO |
| [Pig](https://gitee.com/log4j/pig) | 6.7k（Gitee） | 微服务快速开发 | 企业级脚手架 + 商业化支撑 + 中文社区 |
| [Hutool](https://github.com/dromara/hutool) | 28k | Java 工具集 | 工具属性强 + dromara 生态 + 长期 SEO |
| [RuoYi](https://gitee.com/y_project/RuoYi) | 30k+（Gitee） | 后台管理脚手架 | 开箱即用 + 中文教程铺满 + 视频课程 |

### 增长路径拆解

#### COLA —— 大厂背书型

- **优势**：阿里技术品牌、张建飞个人影响力、配套书籍《代码不朽》。
- **打法**：阿里技术公众号首发 → 阿里云开发者社区二次传播 → InfoQ/掘金长文扩散。
- **可借鉴**：架构图清晰、COLA ArchUnit 守卫理念、配套书籍提升权威性。
- **不可复制**：大厂背书。

#### Sa-Token —— 文档+SEO 型

- **优势**：官方文档站极其详尽（中文最佳），几乎覆盖所有鉴权场景。
- **打法**：文档站 SEO 长尾词覆盖 → "Sa-Token 教程" 在百度/Google 持续带量 → dromara 社区互推。
- **可借鉴**：**文档即营销**、长尾 SEO、社区互推。
- **DDDJava 行动**：搭建文档站，覆盖 "Java DDD 框架"、"DDD 实战" 等长尾词。

#### Pig / RuoYi —— 脚手架型

- **优势**：开箱即用、视频教程多、企业级落地。
- **打法**：Gitee GVP 加持 + B站视频教程 + 商业版导流。
- **可借鉴**：示例项目完善度、视频教程、Gitee 双平台策略。
- **DDDJava 行动**：提供开箱即用的 `dddjava-example`，录制 5-10 分钟入门视频。

#### Hutool —— 工具属性型

- **优势**：工具属性强，几乎每个 Java 项目都能用上。
- **打法**：dromara 社区 + 长期 SEO + 工具类文档站。
- **可借鉴**：长期主义 SEO、社区归属感。
- **DDDJava 行动**：进入 dromara 或类似开源组织（详见第 8 节）。

### 竞品对比结论

> [!IMPORTANT]
> DDDJava 不与上述项目正面竞争 Star 数，而是**补位 DDD 落地工具空白**。差异化点：自动降级 + 架构守卫 + 全家桶集成（详见 [COMPARISON.md](./COMPARISON.md)）。运营策略上，**优先学 Sa-Token 的文档 SEO + Pig 的示例 + COLA 的架构权威感**。

---

## 🎨 仓库门面优化

仓库门面（README、徽章、Demo）是用户进入仓库后的第一印象，直接决定 Star 转化率。下表为优化清单与状态。

| 优化项 | 状态 | 负责人 | 备注 |
|-------|------|-------|------|
| 徽章墙（CI / License / Star / Forks / Issues / Java 21 / Spring Boot 3.5 / SCA） | ✅ 已完成 | — | 已嵌入 README 顶部 |
| 双语 README（中英文） | ✅ 已完成 | — | 主 README 中文，`README.en.md` 英文 |
| 对比表格（vs COLA / RuoYi / Pig / Sa-Token） | ✅ 已完成 | — | 详见 [COMPARISON.md](./COMPARISON.md) |
| 完整文档体系 | ✅ 已完成 | — | ARCHITECTURE / QUICKSTART / COMPARISON / FAQ / ROADMAP / DDD_QUICK_REFERENCE |
| GIF Demo（asciinema 录制启动示例） | ⏳ 进行中 | — | 计划录制 `mvn spring-boot:run` 启动 + 接口调用 |
| 在线 Demo（Railway / Render） | ⏳ 进行中 | — | 部署 `dddjava-example`，提供 Swagger UI |
| Logo 设计（SVG） | ⏳ 进行中 | — | 计划找设计师，预算 ¥500-1000 |
| Star History 图表 | ⏳ 进行中 | — | 嵌入 star-history.com 链接 |
| 文档站（VitePress / MkDocs） | 📋 计划 | — | 复用 Sa-Token 文档策略，覆盖长尾 SEO |

### README 结构优化建议

> [!TIP]
> README 前 3 屏决定 70% 的 Star 转化。建议遵循如下顺序：
> 1. 一句话定位 + Logo + 徽章墙
> 2. 30 秒 GIF Demo（最直观的"它能跑"证明）
> 3. 核心特性（6 条以内，配 emoji）
> 4. 30 秒 Quick Start（复制即用代码块）
> 5. 对比表格（差异化锚定）
> 6. 完整文档链接
> 7. 谁在用 + 贡献者墙
> 8. Star History + License

### 视觉资产清单

- [ ] Logo（SVG，浅色/深色双版本）
- [ ] 启动 GIF（≤ 2MB，循环播放）
- [ ] 架构总览图（高分辨率 PNG/SVG）
- [ ] OG Image（社交分享卡片，1200×630）
- [ ] Star History 嵌入图

---

## 📢 推广渠道矩阵

按"投入产出比"与"目标用户密度"划分渠道，分阶段投入资源。

### 渠道总览

| 渠道类型 | 渠道 | 优先级 | 阶段 | 预期 ROI |
|---------|------|-------|------|---------|
| 技术社区 | 掘金 | P0 | M1-M3 | 高（Java 用户密集） |
| 技术社区 | 知乎 | P0 | M1-M6 | 中高（长尾搜索） |
| 技术社区 | CSDN | P1 | M1-M6 | 中（SEO，但口碑一般） |
| 技术社区 | 博客园 | P2 | M2-M6 | 中（.NET/Java 老用户） |
| 技术社区 | SegmentFault | P1 | M2-M6 | 中 |
| 技术社区 | InfoQ | P1 | M3-M6 | 高（架构师人群） |
| 社交平台 | 微博 | P2 | M1-M6 | 低（技术声量弱） |
| 社交平台 | 微信公众号 | P0 | M1-M6 | 中高（私域沉淀） |
| 社交平台 | B 站 | P1 | M2-M6 | 中（视频教程） |
| 海外 | Hacker News（Show HN） | P0 | M3 | 极高（一次性爆发） |
| 海外 | Reddit（r/java、r/programming） | P1 | M3-M6 | 中高 |
| 海外 | Dev.to | P1 | M3-M6 | 中 |
| 海外 | Medium | P2 | M3-M6 | 中 |
| 海外 | Twitter/X | P1 | M3-M6 | 中（Java 圈 KOL） |
| Awesome Lists | awesome-java | P0 | M2 | 高（长期带量） |
| Awesome Lists | awesome-spring-boot | P0 | M2 | 高 |
| Awesome Lists | awesome-ddd | P0 | M2 | 高（精准人群） |
| GitHub 自身 | Topics / About / Discussions | P0 | M1 | 高（站内发现） |
| 技术大会 | QCon / ArchSummit / GIAC | P1 | M6-M12 | 高（权威性） |

### 技术社区策略

#### 掘金（P0）

- 首篇文章选题：**《2026 年了，为什么还要再造一个 Java DDD 框架？》**，差异化切入。
- 后续选题方向：DDD 落地实战、架构守卫、自动降级机制、与 COLA 对比。
- 节奏：每周 1 篇，标题含 "DDD"、"Java"、"Spring Boot" 等高频搜索词。
- 配套：每篇文章底部嵌入 GitHub Star 引导卡。

#### 知乎（P0）

- 在 "Java 框架"、"DDD"、"领域驱动设计" 等话题下回答高赞问题。
- 选题示例：《COLA、Sa-Token、DDDJava 怎么选？》《Java 项目如何落地 DDD？》
- 长尾价值高，单篇优质回答可持续带量 6-12 个月。

#### CSDN / 博客园 / SegmentFault（P1-P2）

- 主要做 SEO 长尾覆盖，将掘金/知乎文章同步发布。
- 注意：避免内容农场化，保持质量。

#### InfoQ（P1）

- M3 后投稿深度架构文章，目标是 InfoQ 顶置推荐。
- 投稿方向：DDD 落地、架构守卫、微服务治理。

### 社交平台策略

#### 微信公众号（P0）

- 注册 "DDDJava" 公众号，作为私域沉淀阵地。
- 内容：版本发布通知、月报、精选 Discussions、用户案例。
- 互推：与 Java 后端类公众号（如 "码农翻身"、"_import 慢慢"）建立互推。

#### B 站（P1）

- M2 起录制 5-10 分钟入门视频，标题 "5 分钟上手 DDDJava"。
- 后续做系列：DDD 实战、架构守卫、自动降级。
- B 站长尾搜索价值高，单视频可持续带量。

### 海外渠道策略

#### Hacker News（P0，一次性爆发机会）

> [!WARNING]
> Show HN 一年只有 1-2 次最佳窗口，需精心准备。建议在 v1.0.0 正式发布 + 在线 Demo 上线后投稿。
> 标题模板：`Show HN: DDDJava – A DDD framework with auto-degradation and architecture guards`
> 投稿时间：北京时间周二/周三 22:00（美西周一上午 9 点流量高峰）。
> 首条评论务必由维护者亲自写一段背景介绍。

#### Reddit（P1）

- 投稿版块：`r/java`、`r/programming`、`r/springboot`、`r/learnjava`。
- 注意遵守各版块 self-promotion 比例规则（10:1）。
- 标题客观，避免营销话术。

#### Dev.to / Medium / Twitter/X（P1-P2）

- Dev.to：英文技术文章首发。
- Medium：同步发布，利用其 SEO。
- Twitter/X：关注 Java 圈 KOL（@springboot、@Java、@vlad_mihalcea 等），互动 + 转发。

### Awesome Lists 策略

> [!IMPORTANT]
> Awesome Lists 是长期带量的核心渠道，需在 v1.0.0 后立即提交 PR。

| List | 提交位置 | PR 策略 |
|------|---------|--------|
| awesome-java | Frameworks / Misc | 遵循格式，附简介 |
| awesome-spring-boot | Tools / Bootiful | 强调 Spring Boot 3.5 集成 |
| awesome-ddd | Libraries / Java | 强调 DDD 落地工具 |
| awesome-selfhosted | （如适用） | 在线 Demo |

### GitHub 自身优化

- **Topics**：`java` `ddd` `spring-boot` `spring-cloud` `microservices` `framework` `domain-driven-design` `architecture` `cola` `ddd-framework`（最多 20 个，精选高搜索量词）。
- **About**：一句话定位 + 官网/Demo 链接。
- **Discussions**：开启（详见第 7 节）。
- **Releases**：每个版本附完整 changelog + 升级指南。
- **Sponsor**：开启 GitHub Sponsors（可选）。

### 技术大会策略

- M6 后投稿 QCon / ArchSummit / GIAC，议题方向：
  - 《DDDJava：从脚手架到架构守卫的 DDD 落地实践》
  - 《自动降级：让 DDD 不再是"贵族架构"》
- 大会演讲是建立权威性的关键，1 场演讲 ≈ 100-200 Star 长尾带量。

---

## 📅 内容运营计划

内容是 Star 增长的燃料。下表为内容发布节奏。

| 周期 | 内容类型 | 渠道 | 数量 |
|------|---------|------|------|
| 每周 | 技术文章 | 掘金 / 知乎 | 1 篇 |
| 每两周 | 示例或最佳实践 | GitHub + 公众号 | 1 个 |
| 每月 | 版本更新 + 月报 | GitHub Release + 公众号 | 1 次 |
| 每季度 | 对比评测文章 + 路线图更新 | 掘金 / InfoQ | 1 篇 |

### 月度内容选题库

| 月份 | 主题 | 形式 | 目标渠道 |
|------|------|------|---------|
| M1 | 《为什么再造一个 Java DDD 框架？》 | 长文 | 掘金首推 |
| M1 | 《DDDJava 30 秒上手》 | 视频 | B 站 |
| M2 | 《DDD 落地：聚合根、值对象、领域事件实战》 | 长文 | 知乎 |
| M2 | 《DDDJava vs COLA：架构守卫视角的对比》 | 对比 | 掘金 |
| M3 | 《自动降级：DDD 不再是"贵族架构"》 | 深度 | InfoQ |
| M3 | 《用 ArchUnit 守卫你的 DDD 架构》 | 实战 | 掘金 |
| M4 | 《DDDJava 在微服务场景的实践》 | 案例 | 知乎 |
| M5 | 《DDDJava v1.x 路线图与社区共建》 | 月报 | 公众号 |
| M6 | 《半年复盘：1000 Star 背后的运营方法论》 | 复盘 | 掘金 + 公众号 |

### 内容质量底线

> [!NOTE]
> 所有对外内容遵循以下底线：
> - 不踩竞品，对比表格客观陈述事实。
> - 不浮夸，"最好"、"最强"等词禁用。
> - 代码可复现，每篇文章配套可运行示例。
> - 标注数据来源与时间，避免误导。

---

## 🎁 用户激励机制

激励核心目标：**让早期用户有获得感，从而主动传播**。

### 谁在使用 DDDJava（Showcase）

- README 单独区块，列出已采用项目（含 Logo + 链接 + 一句话简介）。
- 首批种子用户：邀请 10 位内测用户，承诺展示 + 致谢。
- 申请方式：在 Discussions → "Show and tell" 发帖。

### 贡献者墙

- 使用 [contrib.rocks](https://contrib.rocks) 生成贡献者头像墙，嵌入 README。
- 每个被合并的 PR 贡献者自动进入墙。
- 季度评选 "Top Contributor"，公众号 + Twitter 双平台公示。

### 优秀 Issue / PR 月度评选

- 每月评选 1 个 "Best Issue"、1 个 "Best PR"。
- 奖励：贴纸 + 公众号公示 + Discord 数字徽章。

### 实物奖励

| 奖励 | 触发条件 | 预算 |
|------|---------|------|
| DDDJava 贴纸 | 首个被合并的 PR | ¥5/份 |
| DDDJava 马克杯 | 累计 3 个被合并 PR / 月度 Best PR | ¥30/份 |
| DDDJava 卫衣 | 季度 Top Contributor | ¥80/份 |

> [!TIP]
> 实物奖励预算建议季度 ¥500-1000，可由维护者自掏或寻求 Sponsor。早期阶段精神激励（公示 + 致谢）比实物更重要。

### 数字徽章

- 在 Discord 服务器配置角色徽章：`Contributor`、`Early Adopter`、`Top Contributor`。
- 通过 GitHub Actions 自动同步 PR 状态到 Discord 角色（可选）。

---

## 🏆 社区运营

社区是 Star 之外的长期资产，决定项目能否从"工具"升级为"生态"。

### GitHub Discussions

开启 5 个分类：

| 分类 | 用途 |
|------|------|
| 📢 Announcements | 版本发布、重要通知 |
| 💡 Ideas | 新功能建议、方向讨论 |
| ❓ Q&A | 使用问题求助 |
| 🙌 Show and tell | 用户案例、二次开发展示 |
| 🗯️ General | 闲聊、运维 |

> [!IMPORTANT]
> Discussions 首月维护者需保证 **24 小时内回复所有帖**，建立活跃氛围。冷场是社区第一杀手。

### 微信群

- 限 500 人，入群需审核（提供 GitHub ID + 用途）。
- 群公告固定置顶：文档链接、版本信息、贡献指南。
- 每月清理 30 天未发言的非贡献者，保持群质量。

### Discord 服务器（国际化）

- 频道：`#announcements`、`#general`、`#help`、`#showcase`、`#dev`。
- 配置 MEE6 机器人自动欢迎 + 角色管理。
- 目标：M3 起作为海外用户主阵地。

### Office Hour（每月线上直播答疑）

- 每月最后一个周六 20:00，B 站直播 1 小时。
- 内容：版本进展 + 现场 Q&A + 案例分享。
- 录播上传 B 站，长尾带量。

### 季度 AMA（Ask Me Anything）

- 每季度在 GitHub Discussions 开一个 AMA 帖，持续 1 周。
- 维护者集中回答社区问题，沉淀为 FAQ。

---

## 🤝 与其他项目合作

合作原则：**先贡献，后互推**。空手套白狼的互推请求基本无效。

### 互推对象

| 项目 | 合作形式 | 前提条件 |
|------|---------|---------|
| COLA | 在 COMPARISON.md 客观对比 + 致敬 | 不贬低 |
| Sa-Token | 集成示例（DDDJava + Sa-Token 鉴权） | 提供 dddjava-sa-token 示例 |
| Hutool | 工具兼容性测试 + 示例 | 在 example 中使用 Hutool |
| dromara 系列 | 申请加入 dromara 组织 | 项目成熟度达标（M6+） |
| Spring Cloud Alibaba | 集成示例 + 官方文档引用 | 提供完整集成 demo |

### 生态合作

- **阿里云**：M6 后申请进入阿里云开发者社区开源项目展示。
- **华为云**：参与华为云开源沙龙。
- **Spring 官方**：在 Spring Initializr 社区提交 starter（长期目标）。

### 合作行动

- [ ] 在 example 中提供 Sa-Token 集成示例（M2）
- [ ] 在 example 中提供 Hutool 集成示例（M2）
- [ ] 向 COLA 提交 1-2 个非营销性 PR（修复文档/小 bug，M3）
- [ ] 申请加入 dromara 组织（M6+）

---

## 📈 数据监控

数据驱动迭代，每周 review 一次。

### 监控指标

| 指标 | 工具 | 频率 |
|------|------|------|
| Star / Fork / Issue / PR 增长 | star-history.com + GitHub Insights | 每周 |
| 仓库流量（Clones / Unique visitors） | github.com/dddjava/dddjava/graphs/traffic | 每周 |
| 文档访问量 | 文档站统计（Vercel Analytics / Umami） | 每周 |
| Maven Central 下载量 | mvnrepository.com / search.maven.org | 每月（发布后） |
| 公众号阅读 / 关注增长 | 公众号后台 | 每周 |
| 文章阅读 / 收藏 | 掘金 / 知乎后台 | 每篇 |

### 数据看板

- 使用 star-history.com 生成 Star 增长曲线，嵌入 README。
- 每月初在公众号发布 "DDDJava 月报"，公示核心指标。

### 异常监控

> [!WARNING]
> 若出现以下异常需立即排查：
> - Star 单日增长异常（> 50）→ 排查是否刷量，必要时公开声明。
> - Star 单日负增长（> 10）→ 排查是否因某篇文章/争议引发。
> - Issue 响应中位数 > 48 小时 → 增加维护人力。

---

## 🚀 发布节奏

### v1.0.0 正式发布计划

> [!IMPORTANT]
> v1.0.0 是 Star 增长的关键节点，需精心策划。

#### 发布前（T-14 天）

- [ ] 邀请 10 位种子用户内测，收集反馈。
- [ ] 完成在线 Demo 部署（Railway / Render）。
- [ ] 录制 GIF Demo + 入门视频。
- [ ] 准备 Show HN 文案、掘金首推文章、公众号推文。
- [ ] 准备 awesome-java / awesome-spring-boot / awesome-ddd 的 PR。

#### 发布日（T 日）

- [ ] 09:00 打 Tag + GitHub Release（附完整 changelog）。
- [ ] 09:30 同步推送：掘金、知乎、公众号、Twitter/X、Discord。
- [ ] 10:00 提交 awesome-java 等 PR。
- [ ] 22:00 投稿 Hacker News（Show HN）。
- [ ] 全天 48 小时内回应所有 Issue / 评论。

#### 发布后（T+1 ~ T+7）

- [ ] 每日复盘流量与 Star 增长。
- [ ] 收集首批用户反馈，快速迭代 v1.0.1。
- [ ] 在公众号发布 "v1.0.0 发布 7 日复盘"。

### 后续版本节奏

- v1.0.x：每月 1 次小版本（bug fix + 小特性）。
- v1.1 / v1.2：每季度 1 次大版本（路线图特性）。
- 全年至少 4 次版本发布，回应 "维护不稳定" 质疑。

---

## ⚠️ 风险与应对

| 风险 | 应对策略 |
|------|---------|
| 被质疑"重复造轮子" | 明确差异化：自动降级 + 架构守卫 + 全家桶集成；在 FAQ 与 COMPARISON.md 中正面回应 |
| 被质疑"维护不稳定" | 承诺 1 年内至少 4 次版本发布；月报公示进展；公开 ROADMAP |
| 被质疑"文档不全" | 持续完善文档；欢迎社区 PR；文档站 SEO 长尾覆盖 |
| License 争议 | MIT 开放，无商业风险；FAQ 明确说明 |
| 大厂同类项目挤压 | 错位竞争：COLA 重架构、DDDJava 重落地工具 + 守卫 |
| 维护者精力不足 | 早期单维护者可接受；M3 起招募 2-3 名核心贡献者 |
| 刷量反噬 | 全程拒绝刷量；异常增长公开说明 |
| 海外渠道水土不服 | 英文 README + 在线 Demo + Twitter KOL 互动 |

> [!NOTE]
> 上述风险中，"重复造轮子" 与 "维护不稳定" 是最高频质疑，需在 README / FAQ 中预先回应，化被动为主动。

---

## 📋 行动清单（Checklist）

未来 30 天具体行动项，按优先级排序。完成一项打勾一项。

### P0（第 1 周）

- [ ] 完成 README 中英文双版本最终校对
- [ ] 录制 GIF Demo（asciinema，≤ 2MB）
- [ ] 部署在线 Demo（Railway / Render）
- [ ] 在掘金发布首篇文章《为什么再造一个 Java DDD 框架？》
- [ ] 提交到 awesome-java（PR）
- [ ] 提交到 awesome-spring-boot（PR）
- [ ] 提交到 awesome-ddd（PR）
- [ ] 开启 GitHub Discussions（5 个分类）
- [ ] 配置 GitHub Topics（java / ddd / spring-boot / spring-cloud / microservices / framework / domain-driven-design / architecture）
- [ ] 完善 About 描述 + Demo 链接

### P0（第 2 周）

- [ ] 创建微信群（限 500 人，审核制）
- [ ] 创建 Discord 服务器（国际化）
- [ ] 注册微信公众号 "DDDJava"
- [ ] 在知乎回答 3 个 DDD / Java 框架高赞问题
- [ ] 设计 Logo（SVG，浅色/深色双版本）
- [ ] 嵌入 Star History 图表

### P1（第 3 周）

- [ ] 发布第二篇文章《DDD 落地：聚合根、值对象、领域事件实战》
- [ ] 在 example 中提供 Sa-Token 集成示例
- [ ] 在 example 中提供 Hutool 集成示例
- [ ] 录制 5 分钟入门视频上传 B 站
- [ ] 同步内容到 CSDN / SegmentFault / 博客园
- [ ] 搭建文档站（VitePress / MkDocs）

### P1（第 4 周）

- [ ] 发布 v0.9.x 预发布版本（为 v1.0.0 预热）
- [ ] 邀请 10 位种子用户内测
- [ ] 准备 v1.0.0 发布全套物料（Show HN 文案、文章、视频）
- [ ] 在 README 添加 "谁在使用" Showcase 区块
- [ ] 配置 contrib.rocks 贡献者墙
- [ ] 制定 v1.0.0 发布日时间表

### P2（持续）

- [ ] 每周一篇技术文章（掘金 / 知乎）
- [ ] 每两周一个示例或最佳实践
- [ ] 每月 Office Hour 直播
- [ ] 每月月报（公众号 + Discussions）
- [ ] 每周 review 数据看板
- [ ] 持续完善 FAQ（基于真实 Issue）

---

## 附录：关键链接

| 资源 | 链接 |
|------|------|
| 仓库主页 | https://github.com/dddjava/dddjava |
| 流量分析 | https://github.com/dddjava/dddjava/graphs/traffic |
| Star History | https://star-history.com/#dddjava/dddjava |
| Discussions | https://github.com/dddjava/dddjava/discussions |
| 在线 Demo | （待部署） |
| 文档站 | （待搭建） |
| 公众号 | DDDJava（待注册） |
| Discord | （待创建） |

---

> [!TIP]
> 本文档为活文档，每月随月报同步更新。所有行动项完成后归档至 `docs/retro/` 目录，沉淀为运营方法论。

---

*最后更新：2026-08-08 · 维护者：DDDJava Team · 内部文档，请勿外传*
