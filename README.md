# 智邻在线交流社区（ZhiLin Community）

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.2-42b883)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1)
![Redis](https://img.shields.io/badge/Redis-5.0%2B-DC382D)
![Status](https://img.shields.io/badge/Release-v1.0.0--archive-blue)

**智邻在线交流社区（ZhiLin Community）** 是一套基于前后端分离架构的在线社区交流平台（本科毕业设计归档与工程化重构初版），包含 **用户端 Web 平台**、**管理端后台系统** 与 **Spring Boot 后端服务**，支持社区发帖互动、多级评论回复、关注关系、实时 WebSocket 点对点私信与在线状态推送、消息通知聚合等核心场景。

> 本仓库当前分支（`v1.0.0`）作为**初版历史归档基线**留存：已完成敏感凭据彻底脱敏、前后端 JWT 鉴权加固、核心逻辑缺陷修复与可复现构建；后续将在此基线上持续进行功能补齐与架构演进迭代。

---

## 系统架构

```mermaid
flowchart LR
    U["用户端 Web (Vue 3 :2107)"] -->|"/api (HTTP + JWT)"| B["后端服务 (Spring Boot 3.4 :8080)"]
    U -->|"/ws-chat (SockJS/STOMP + JWT)"| B
    A["管理端 Web (Vue 3 :4869)"] -->|"/api (HTTP + Admin JWT)"| B
    B --> M[("MySQL 8.0\n12张业务表")]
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
│       │   ├── Interceptor/    # HTTP JWT + 角色拦截器 & STOMP 握手鉴权拦截器
│       │   ├── mapper/         # MyBatis Mapper 接口
│       │   ├── pojo/           # 数据模型与请求/响应 DTO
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
├── frontend-admin/             # Vue 3 管理端前端（默认端口 4869）
├── sql/
│   ├── schema.sql              # MySQL 8 完整建表 DDL（12 张表）
│   └── seed.sql                # 可选演示测试数据（含 BCrypt 示例账号）
└── README.md
```

---

## 功能概览

### 1. 用户端（`frontend-user`）
| 模块 | 已落地能力 |
| :--- | :--- |
| **账号与安全** | 社区账号 / 手机号 / 邮箱多方式登录、图形验证码（Redis 一次性校验）、注册、邮箱验证码防刷限流与安全重置密码（一次性 `resetToken` + BCrypt 加密） |
| **社区内容流** | 图文发帖、关注动态流、热门帖子流、帖子详情、多级评论与嵌套回复、点赞与收藏夹管理 |
| **社交与主页** | 关注 / 取关 / 互关状态展示、粉丝与关注列表、个人主页与资料编辑、头像裁剪上传、邮箱绑定 |
| **实时私信与通知** | SockJS + STOMP 实时文本/图片私信、消息送达 ACK、历史分页、已读同步、Redis TTL 在线状态推送、评论互动 / 点赞 / 系统公告通知中心 |

### 2. 管理端（`frontend-admin`）
- 管理员账号专属登录（JWT 携带 `role=admin` 声明，后端拦截校验权限）。
- 支持社区账号、用户个人资料、系统公告、社区帖子、评论回复 5 个核心维度的条件检索与分页浏览。
- *说明*：部分管理端写操作以及活动/商城/意见反馈/数据看板页面属于毕业设计时期的原型界面，当前归档版保留界面与查询能力，写接口与统计图表将在后续迭代中完善。

---

## 技术栈

| 层级 | 主要技术 |
| :--- | :--- |
| **后端** | Java 17、Spring Boot 3.4.2、Spring Security (`BCryptPasswordEncoder`)、MyBatis 3.0.4、PageHelper 1.4.7、Spring WebSocket (STOMP/SockJS)、JJWT 0.11.5、Kaptcha、Thymeleaf + Spring Mail、Aliyun OSS SDK |
| **前端** | Vue 3.2、Vue CLI 5、Vue Router 4、Pinia（用户端）、Element Plus 2.9、Axios、`sockjs-client` + `@stomp/stompjs`、DOMPurify |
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
| `CORS_ALLOWED_ORIGINS` | 本地 `2107` / `4869` 端口 | 跨域白名单（逗号分隔） |

### 安全约定
- 仓库内**不包含任何真实密钥、邮箱授权码、个人隐私数据或本机路径**；
- 本地私有配置请写入 `backend/application-local.yml` 或 `.env.local`（均已在 `.gitignore` 中排除），切勿提交至版本库。

---

## 版本基线与后续迭代规划（Roadmap）

- [x] **v1.0.0（当前归档基线）**：仓库重组、敏感信息脱敏、MySQL DDL 补全、HTTP/WebSocket 全链路 JWT 鉴权、安全密码重置、核心前后端 Bug 修复与单测/构建验证。
- [ ] **v1.1.0（计划）**：补齐管理端完整写接口（账号冻结/删除、公告增删改、帖子/评论审核删除）与 Dashboard 真实统计图表。
- [ ] **v1.2.0（计划）**：用户端响应式窄屏导航优化、接入真实站内搜索与帖子删除/举报闭环、清理历史静态占位页面。
- [ ] **v1.3.0（计划）**：提供 `Dockerfile` 与 `docker-compose.yml` 一键容器化部署与 CI 自动化检查。
