# 知趣在线交流社区（ZhiQu Community）

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.2-42b883)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1)
![Redis](https://img.shields.io/badge/Redis-5.0%2B-DC382D)
![Status](https://img.shields.io/badge/Release-v1.4.0-1677FF)

**知趣在线交流社区（ZhiQu Community）**（原名：智邻在线交流社区）是一套基于前后端分离架构、面向年轻群体的现代化日常分享与观点共鸣交流平台，包含 **用户端 Web 平台**、**管理端后台系统** 与 **Spring Boot 后端服务**，支持社区发帖与结构化话题聚合、长文折叠阅读、好友点赞社交背书、多级评论回复、关注关系、实时 WebSocket 点对点私信与在线状态推送、消息通知聚合与管理端全量治理看板等核心场景。

> 当前版本（`v1.4.0`）聚焦 **内容聚合与阅读微体验升级**：正式落地 **结构化 `#话题` 与置顶话题体系**（独立话题详情页、话题广场、自定义发起话题、发帖话题选择器与 B 站动态风话题徽标）、**信息流长文 5 行智能折叠与「展开全文 / 收起」**、**好友已点赞社交背书提醒（零 N+1 批量装配）**、**全站点赞/收藏微动效去重载抖动**，以及 **可配置的节日限定 60fps 暖色浮动烟花惊喜特效**（2027 元旦首周生效）。此前各阶段基线均保留在 `v1.0.0` ~ `v1.3.0` Tag。

---

## 系统架构

```mermaid
flowchart LR
    U["用户端 Web (Vue 3 :2107)"] -->|"/api (HTTP + JWT)"| B["后端服务 (Spring Boot 3.4 :8080)"]
    U -->|"/ws-chat (SockJS/STOMP + JWT)"| B
    A["管理端 Web (Vue 3 :4869)"] -->|"/api (HTTP + Admin JWT)"| B
    B --> M[("MySQL 8.0\n14张业务表")]
    B --> R[("Redis\n验证码/限流/在线状态/重置凭证")]
    B -.->|"可选配置，默认本地回退"| O["阿里云 OSS / 本地 uploads"]
    B -.->|"可选配置，默认日志回退"| E["SMTP 邮件服务"]
```

---

## 目录结构

```text
ZhiLin-Community/
├── backend/                    # Spring Boot 3.4.2 后端服务（默认端口 8080）
│   ├── .mvn/wrapper/           # Maven Wrapper 3.9.9（免受本机 Maven 版本限制）
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/zhilin/community/
│       │   ├── config/         # Security、Web/CORS/静态资源、WebSocket、Redis、Kaptcha
│       │   ├── controller/     # REST 接口与 STOMP 消息控制器
│       │   ├── exception/      # BusinessException 与全局异常处理
│       │   ├── handler/        # MyBatis JSON 数组类型处理器
│       │   ├── interceptor/    # HTTP JWT + 角色拦截器 & STOMP 握手鉴权拦截器
│       │   ├── mapper/         # MyBatis Mapper 接口
│       │   ├── pojo/           # 数据模型与请求/响应 DTO、管理端脱敏 VO
│       │   ├── security/       # @CurrentUser 参数解析器与 Redis JWT 吊销服务
│       │   ├── service/        # 业务逻辑层
│       │   ├── task/           # WebSocket 心跳超时清理定时任务
│       │   ├── utils/          # JWT、Redis、OSS/本地文件存储、验证码工具类
│       │   └── websocket/      # WebSocket 会话生命周期管理
│       └── main/resources/
│           ├── application.yml         # 环境变量驱动配置（零真实密钥）
│           ├── application-example.yml # 本地/生产配置模板
│           ├── com/zhilin/community/mapper/*.xml
│           └── templates/email/verification.html
├── frontend-user/              # Vue 3 用户端前端（默认端口 2107）
│   └── src/
│       ├── api/                # 领域化接口层（auth / post / topic / user / chat / notify）
│       ├── components/         # 公共品牌与栏位组件、节日特效、聊天室子组件、帖子与评论组件
│       ├── composables/        # useChatSocket WebSocket 组合式封装
│       ├── config/             # 节日限定特效等可配置开关模块
│       ├── stores/             # Pinia 状态层（user / notify）
│       └── views/              # 首页欢迎广场、社区流、话题详情/广场、登录注册、个人主页、私信与设置
├── frontend-admin/             # Vue 3 管理端前端（默认端口 4869）
│   └── src/
│       ├── api/                # 管理端统一接口层（admin.js）
│       ├── components/         # 品牌标识组件（BrandMark.vue）
│       ├── stores/             # Pinia 管理员鉴权状态（auth.js）
│       └── views/              # 数据看板、用户治理、社区公告、内容审计与登录页
├── sql/
│   ├── schema.sql              # MySQL 8 完整建表 DDL（14 张表）
│   └── seed.sql                # 可选演示测试数据（含 BCrypt 示例账号）
└── README.md
```

---

## 功能概览

### 1. 用户端（`frontend-user`）
| 模块 | 已落地能力 |
| :--- | :--- |
| **品牌与阅读体验** | 纯白开放式无套框双栏排版、一体化行锋 `Z` 徽标 ×《演示夏行楷》「知趣」矢量字标、首页一次性手绘纸飞机标题联动滑翔特效与 298px 恒高实体翻页「拾刻 · 热议」便签本（点击纸飞机可翻页）、**可配置节日限定 60fps 暖色浮动烟花祝福特效（支持有效期自动下线与单会话频控）**、全站统一 `lucide-vue-next` 矢量图标、移动端自适应搜索栏 |
| **账号与安全** | 社区账号 / 手机号 / 邮箱多方式登录、图形验证码（Redis 一次性校验）、注册（支持自定义昵称、账号回显及 8 款官方青年插画默认头像随机分配）、邮箱验证码防刷限流、登录态修改密码与安全重置密码（一次性 `resetToken` + BCrypt） |
| **社区内容与话题** | 访客免登畅游广场 / 热门 / 最新 / 话题页 / 帖子详情与评论预览、**结构化 `#话题` 与置顶话题体系（发帖器点选/搜索/自定义发起新话题、B 站动态风独立话题徽标、独立话题详情页与一键「参与话题」、话题广场）**、**长文 5 行智能折叠与「展开全文 / 收起」**、**好友已点赞社交背书提示（点击直达主页）**、顶部综合搜索（用户 + 帖子）、多级评论与嵌套回复、去抖动图标微弹赞同与收藏、**全站 28 款手绘简笔表情 + 兼容经典 Emoji + 颜文字安全富文本渲染** |
| **社交与主页** | 关注 / 取关 / 互关即好友体系、他人主页「关注 / 回关 / 互关」与「发私信」直达操作、粉丝与关注列表（含即时筛选）、个人主页与资料编辑（区分本人与访客隐私权限）、个性化主页封面（6 款官方精选封面 + 本地 16:5 微调裁剪 + 恢复默认，同步至侧边栏）、官方插画头像库切换与本地头像裁剪上传、邮箱绑定与**私信接收隐私设置（4 档策略）** |
| **实时私信与通知** | 清爽自适应视口消息中心（4 分类 Tab 未读角标 + 「返回广场」零历史污染）、模块化聊天室（`SessionList` / `ChatWindow` / `NewChatDialog` + `useChatSocket`）、互关/关注快选与昵称/账号全站搜人发起新对话、SockJS + STOMP 实时文本/图片/**8 款手绘大图贴纸**私信（支持 `Ctrl+V` 粘贴截图）、**未互关/未回复前限发 1 条文字且禁图防骚扰校验**、**全站在线态自动节流保活与 WS 断开解耦**、5 分钟聚合时间线与点击头像直达主页 |

### 2. 管理端（`frontend-admin`）
- 管理员账号专属登录（JWT 携带 `role=admin` 声明，后端 `/admin/**` 全链路强制鉴权）。
- **ECharts 实时数据看板**：展示用户/帖子/评论/在线人数等 KPI、近 7 日新增趋势折线图、账号状态环形分布、活跃发帖作者 Top 5 及最新帖子。
- **全量治理 CRUD 闭环**：账号脱敏查询与冻结/解冻/封禁/级联删除（同步即时吊销对方 JWT）、用户资料编辑与头像上传、系统公告增删改（同步广播/更新/清理用户通知）、帖子详情预览与批量下架、评论/回复按真实主键批量删除与计数修正、私信记录分页审计。

---

## 技术栈

| 层级 | 主要技术 |
| :--- | :--- |
| **后端** | Java 17、Spring Boot 3.4.2、Spring Security (`BCryptPasswordEncoder`)、Bean Validation (`@Valid`)、MyBatis 3.0.4、PageHelper 1.4.7、Spring WebSocket (STOMP/SockJS)、JJWT 0.11.5、Kaptcha、Thymeleaf + Spring Mail、Aliyun OSS SDK |
| **前端** | Vue 3.2、Vue CLI 5、Vue Router 4、Pinia（用户端 & 管理端）、Element Plus 2.9、`lucide-vue-next`、ECharts 5、Axios、`sockjs-client` + `@stomp/stompjs`、DOMPurify |
| **数据与中间件** | MySQL 8.0+、Redis 5.0+ |

---

## 快速开始（本地运行）

### 1. 环境要求
- **JDK 17+**
- **Node.js 18+**（自带 `npm`）
- **MySQL 8.0+**（默认监听 `127.0.0.1:3306`）
- **Redis 5.0+**（默认监听 `127.0.0.1:6379`）

### 2. 初始化数据库
```bash
mysql -u root -p < sql/schema.sql

# 可选：导入演示初始化数据（演示账号见 sql/seed.sql 顶部注释）
mysql -u root -p < sql/seed.sql
```

### 3. 配置并启动后端服务
后端默认通过环境变量读取配置，也支持在 `backend/` 目录下创建 gitignored 的 `application-local.yml` 覆盖本地参数：

```bash
cd backend
cp src/main/resources/application-example.yml application-local.yml
```

> **零云依赖本地调试特性**：
> - 未配置阿里云 OSS 凭据时，上传的图片会自动保存至本地 `backend/uploads/` 并通过 `/uploads/**` 访问；
> - 未配置真实 SMTP 邮箱授权码时，邮箱验证码会直接打印在后端控制台日志中，无需外部邮箱即可完整联调。

使用自带的 Maven Wrapper 启动（自动使用 Maven 3.9.9，无需手动升级系统 Maven）：

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

健康检查：`http://localhost:8080/actuator/health` 返回 `{"status":"UP"}` 即启动成功。

### 4. 启动用户端前端
```bash
cd frontend-user
npm install
npm run serve
```
访问地址：`http://localhost:2107`

### 5. 启动管理端前端
```bash
cd frontend-admin
npm install
npm run serve
```
访问地址：`http://localhost:4869`

---

## 环境变量与安全说明

| 环境变量 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `3306` / `community` | MySQL 服务地址与库名 |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `root` | MySQL 账密（生产环境务必通过环境变量注入） |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | `localhost` / `6379` / 空 | Redis 连接配置 |
| `JWT_SECRET` | 本地开发占位值 | HS256 签名密钥（**生产部署务必替换为 ≥32 字节强随机字符串**） |
| `JWT_EXPIRATION_MS` | `43200000` (12h) | JWT 过期时间（毫秒） |
| `MAIL_HOST` / `MAIL_PORT` / `MAIL_USERNAME` / `MAIL_PASSWORD` | 空（日志回退） | SMTP 邮件服务配置 |
| `ALIYUN_OSS_ENDPOINT` / `ALIYUN_OSS_ACCESS_KEY_ID` / `ALIYUN_OSS_ACCESS_KEY_SECRET` / `ALIYUN_OSS_BUCKET_NAME` | 空（本地存储回退） | 阿里云 OSS 对象存储配置 |
| `CORS_ALLOWED_ORIGINS` | 本地 + 常见局域网及主流内网穿透域名 | 跨域与 WebSocket 白名单（逗号分隔，支持通配符模式） |
| `UPLOAD_PUBLIC_BASE_URL` | 空（相对路径 `/uploads/...`） | 本地上传图片前缀（留空可无缝兼容本地、局域网、穿透与 Nginx 代理） |

### 安全约定
- 仓库内**不包含任何真实密钥、邮箱授权码、个人隐私数据或本机路径**；
- 本地私有配置请写入 `backend/application-local.yml` 或 `.env.local`（均已在 `.gitignore` 中排除），切勿提交至版本库。

---

## 版本基线与后续迭代规划（Roadmap）

- [x] **v1.0.0（初版归档基线）**：仓库重组、敏感信息脱敏、MySQL DDL 补全、HTTP/WebSocket 全链路 JWT 鉴权、安全密码重置、核心前后端 Bug 修复与单测/构建验证。
- [x] **v1.1.0（安全纵深 + 管理端闭环）**：全接口防 IDOR 水平越权（`@CurrentUser`）、Bean Validation 校验、Redis JWT 主动吊销、文件头校验、SQL 与计数修复、管理端全量 CRUD 接口与 ECharts 真实数据看板。
- [x] **v1.2.0（前端架构重构 + 青年社区 UI/UX 全面焕新）**：
  - **架构重构**：双端全量 API 模块化（`src/api/*`）、双端 Pinia 状态管理、`WhisperView` 聊天室拆分为 `SessionList / ChatWindow / NewChatDialog` 与 `useChatSocket` 组合式函数。
  - **视觉与品牌升级**：纯白开放式编辑风排版（零多余圆角大框与俗套多色渐变）、纯正品牌蓝 `#1677FF`、一体化行锋双 `Z` 徽标 ×《演示夏行楷》矢量书法字标、首屏 298px 恒高实体翻页便签本、全站统一 `lucide-vue-next` 矢量图标、全屏分栏登录与管理端视觉焕新。
  - **全流程体验修复**：开放访客只读浏览 `/posts/all` `/posts/{id}` `/posts/comments` `/comments/replies` 与公开帖子详情页（写操作严格维持鉴权）、修复「最新发布」作者头像与发布时间倒序、解耦首屏热议便签数据源、补齐登录态修改密码接口与注册昵称支持、修复收藏夹/个人主页/关注粉丝列表/公告弹窗层级等全站交互细节。
- [x] **v1.2.1（第二阶段品牌焕新与体验精修）**：
  - **品牌升级为「知趣 ZhiQu」**：重绘双端（用户端 & 管理端）行锋双 `Z` ×《演示夏行楷》「知趣」一体化矢量字标，同步更新页面标题、导航栏、登录/注册分栏外壳、交流公约、新用户默认昵称（`知趣新友-XXXX`）与邮件验证码模板。
  - **特色栏目与导语精修**：首页右侧 298px 恒高实体翻页便签本升级为品牌特色栏目 **「拾刻 · 热议」**，优化首屏导语为「分享日常光影、灵感瞬间与真诚见解，让每一份热爱都有回响。」。
- [x] **v1.2.2（第二阶段收官：纸飞机互动特效、个性化主页与全栈深度体检修复）**：
  - **首页手绘纸飞机标题联动特效**：新增 `HeroPaperPlane.vue`，首屏加载/刷新播放一次 3.25 秒手绘纸飞机滑翔动画——轻旋点亮眉标星芒 `✦`、拂过副标题光泽、以原生 SVG `clipPath` 一笔绘出「有趣日常」蓝笔弧线、优雅回环落于「拾刻 · 热议」便签左上角成为点缀，并内置点击纸飞机轻点头翻页彩蛋。
  - **个性化主页封面与官方插画头像库**：新增 `information.cover_url` 字段与 `PUT /user/update-cover/{chatNumber}`、`GET /user/presets` 接口；内置 6 款高清 16:5 精选封面（含本地上传上下构图微调与恢复默认）及 8 款青年扁平插画头像（新用户注册随机分配，主页与编辑页随时切换或裁剪自传）；同步修复侧边栏个人卡片文字压图问题并联动展示自定义封面。
  - **全栈 P0/P1/P2 深度体检清零**：修复 WebSocket `Instant` 序列化与 ACK 双重编码、心跳路径与断连下线同步、验证码重试 Redis 500、邮件内联附件顺序、SQL 触发器大小写与无符号防下溢、非本人访问隐私字段脱敏、他人主页上下文透传、评论与嵌套回复 ID 碰撞/点赞/IME 回车防误发、管理端路由守卫与图表 `ResizeObserver` 自适应，并消除全部 9 条前端 CSS 构建顺序警告与 17 张遗留旧素材。
- [x] **v1.3.0（社交闭环升级、消息中心重构与手绘表情贴纸系统）**：
  - **全站在线状态保活与会话解耦**：新增 `PresenceService.touchPresence()`（单用户 60s 节流续期）接入 `LoginCheckInterceptor`，前端主壳 `HubView` 增加 2 分钟保活心跳与前台恢复补发；修复离开私信页断开 WS 误杀全站在线态问题，并将 WS 心跳超时放宽至 180s 兼容浏览器后台节流。
  - **消息中心清爽重构与私信防骚扰闭环**：新增 `information.dm_policy`（4 档私信接收策略）及 `ChatPermissionService` 服务端强校验——默认策略下未互关且对方未回复前限发 1 条文字消息、禁发图片与贴纸，并消除未发消息时的空白会话骚扰；正式激活「账号设置 → 私信与隐私」模块；消息中心改为自适应视口、顶部 4 Tab 未读角标、「返回广场」与 `router.replace` 去历史污染、去左侧蓝竖线、气泡双方头像 + 5 分钟时间聚合 + `Ctrl+V` 粘图 + 点击对方直达主页。
  - **互关社交与找人入口补齐**：新增 `GET /user/search` 全站搜人接口；他人个人主页补齐「关注 / 回关 / 互关」与「发私信」按钮；顶部全局搜索升级为「相关用户 + 帖子」同步检索；「发起新对话」弹窗升级为「互关好友 / 我关注的人」快选 + 实时搜人。
  - **手绘线条简笔风表情与贴纸系统**：打造 28 款知趣手绘简笔矢量小表情（`[短码]` 存库 + 零 `v-html` 的 `<RichTextContent />` 全站统一渲染）及 8 款搭配《演示悠然小楷》的高清手绘贴纸（私信一键发送）；抽离全局 `<EmojiPicker />` 统一发帖、评论、私信三处入口，支持中文搜索、独立防重叠的最近使用栏（图标 8 个 / 颜文字 6 个）、光标位置精准插入与连续多选，彻底消除 Windows 10 缺字 `▯` 乱码。
  - **内网穿透单端口体验适配**：本地上传图片切换为通用相对路径 `/uploads/...`，配置主流内网穿透域名 CORS/WS 白名单、`forward-headers-strategy: native` 与前端 `devServer.client.webSocketURL` 自适应。
- [x] **v1.4.0（结构化话题体系、阅读社交精修与 2027 新年限定特效）**：
  - **结构化 `#话题` 与置顶话题闭环**：新增 `topics`（含 `is_official` / `is_pinned` 置顶与官方标记）与 `post_topics` 业务表及 `/topics` 全套 REST 接口（热门话题、话题分页检索、话题详情与浏览计数、热门/最新话题讨论流、自定义发起新话题）；升级发帖器为单选主话题选择器（兼容正文开头 `#标签#` 自动解析），帖子正文上方展示 B 站动态风 `<TopicBadge />`；左侧导航升级为实时联动的「热门话题」并支持置顶排位；新建支持访客直达的独立话题详情页（含一键「参与话题」锁定发帖）与话题广场，官方话题自动隐藏管理员账号 ID。
  - **长文智能折叠与好友点赞背书**：`PostList` 实现 5 行视觉截断 + DOM 溢出检测，长文自动提供非冒泡「展开全文 / 收起」（不破坏行内表情）；后端 `TopicService.enrichPosts` 一次性批量装配好友点赞人（关注的人触发、互关好友优先、零 N+1 查询），在 `PostActions` 操作栏右侧以 `| 👍 昵称 等 N 人赞了` 轻量呈现并支持点击跳转主页。
  - **微交互去抖与 2027 新年限定烟花特效**：彻底解耦 `.liked` 持久态与点击反馈动效，消除刷新/切 Tab 时全站已赞按钮集体晃动，改为仅在主动点赞/收藏瞬间图标轻弹；新增可独立配置开关与活动有效期的 `NewYearOverlay`（`2027-01-01 ~ 2027-01-07` 元旦首周生效、每账号单会话首次登录触发、18 朵 4 形态 60fps `dt` 时间步长长拖尾暖色烟花 + 点击即跳）。
- [ ] **v1.5.0（计划）**：举报与意见反馈工单审核闭环、`/ws-notice` 实时通知红点推送、Vite 构建迁移、Flyway + OpenAPI、`Dockerfile` + `docker-compose.yml` 一键容器化部署与 GitHub Actions CI。

---

## 开源致谢

- 品牌书法字标与手绘贴纸手写字源自开源字体 **《演示夏行楷》**、**《演示悠然小楷》（SlideFont）**，遵循 [SIL Open Font License 1.1](https://github.com/maoken-fonts/slidefont) 开源协议；
- 界面图标采用 [Lucide Icons](https://lucide.dev/)（ISC License）与 Element Plus Icons；
- 内置青年扁平插画预设头像基于 [DiceBear Micah](https://www.dicebear.com/styles/micah/)（Avatar Illustration System by Micah Lanier，CC BY 4.0）定制生成并本地托管。
