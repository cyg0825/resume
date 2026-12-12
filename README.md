# 个人简历网站 Personal Resume Website

基于 **Vue 3 + Spring Boot 3 + H2** 的全栈个人简历网站，支持 **Web 部署 + Electron 桌面端**。包含私密分享访问的简历展示前台、JWT 鉴权管理后台，以及多主题切换、访客统计、AI 智能问答、简历多版本、PDF 简历导入与导出等扩展功能。

## 一、功能总览

### 基础功能
- 前台单页简历：左侧信息卡（头像/姓名/职位/电话/邮箱/微信/所在地）、专业技能、教育经历、在线链接；右侧关于我、工作/项目经历（时间线）、荣誉证书、作品集
- 简历 PDF 导出（html2canvas-pro + jsPDF，A4 自动分页）
- 后台 JWT 登录鉴权，基本信息、教育、经历、技能、荣誉、作品集的增删改查
- 图片上传（头像、作品封面、荣誉证书），本地存储并按日期分目录
- 私密分享：访客须通过专属分享链接（`/r/{token}`）进入，未持有效令牌会被引导到拦截页

### 扩展功能
| 功能 | 说明 |
|------|------|
| 多主题切换 | 内置 **档案 / 夜读 / 新闻纸** 3 套主题，CSS 变量一键换肤；访客选择持久化在 localStorage；后台可配置默认主题 |
| 访客访问统计 | 记录每次访问的真实 IP、UA、来源 Referer、路径、时间；独立 IP 去重统计；后台仪表盘提供总览卡片、近 7/15/30 天趋势图（ECharts）、来源分布饼图、活跃 IP Top 10 |
| AI 智能问答 | 以数据库中指定版本简历的全部内容作为知识库，对接 OpenAI 兼容大模型接口（RAG 向量检索）；未配置 API Key 时自动降级为本地关键词问答；问答历史后台可查可删 |
| AI 配置管理 | 后台「主题与站点 → AI 设置」在线配置接口地址、模型、API Key 等，保存即生效并持久化到 `ai_config` 表 |
| 简历版本管理 | 可创建多套独立简历（内容互不影响），支持从已有版本一键克隆、重命名、删除、设置默认版本，前台通过 `?versionId=x` 预览任意版本 |
| PDF 简历导入 | 上传 PDF 简历 → 后端抽取文本 → 调用大模型结构化 → 生成新的简历版本，管理员校对后一键设为默认 |
| Electron 桌面端 | 前端内置 Electron 壳，可打包为 macOS/Windows/Linux 桌面应用，内置后端 jar，开箱即用 |

## 二、技术栈

- 前端：Vue 3 + Vite 5 + Element Plus + Pinia + Vue Router 4 + Axios + ECharts + html2canvas-pro + jsPDF + Electron
- 后端：Spring Boot 3.2 + Spring Security + JJWT 0.12 + MyBatis-Plus 3.5 + H2 Database + Knife4j + Apache PDFBox + Lombok
- 数据库：H2 2.2（文件模式，MySQL 兼容语法，数据持久化在磁盘，零外部依赖）
- 部署：单 jar（内嵌前端静态资源）+ Electron 桌面端打包

## 三、目录结构

```
Resume
├── backend/                     # Spring Boot 后端
│   ├── src/main/java/com/example/resume
│   │   ├── common/              # 统一响应 Result、全局异常、限流器
│   │   ├── config/              # Security、CORS、MyBatis-Plus、静态资源
│   │   ├── controller/          # REST 控制器
│   │   ├── dto/ vo/             # 请求/响应模型
│   │   ├── entity/ mapper/      # 实体与 Mapper
│   │   ├── init/                # 启动数据兜底初始化（建表 + 默认管理员）
│   │   ├── security/            # JWT 工具与认证过滤器
│   │   ├── service/             # 业务层（含 AI、统计、版本、导入等）
│   │   └── util/                # IP、图片压缩工具
│   ├── src/main/resources/
│   │   ├── schema.sql           # H2 建表脚本（空库首次启动自动执行）
│   │   ├── application.yml      # 公共配置
│   │   └── application-prod.yml # 生产覆盖配置
│   ├── pom.xml
│   └── Dockerfile               # 后端单 jar 镜像（JRE 运行）
├── frontend/                    # Vue 3 前端
│   ├── src/
│   │   ├── api/                 # 接口封装
│   │   ├── components/          # 复用组件（home / admin）
│   │   ├── composables/         # 版本作用域等组合式函数
│   │   ├── layouts/             # 后台布局
│   │   ├── router/ store/       # 路由与 Pinia
│   │   ├── styles/theme.css     # 三套主题 CSS 变量
│   │   ├── utils/               # axios 封装、PDF 导出、访客令牌存取
│   │   └── views/               # 页面（home / admin）
│   ├── electron/                # Electron 主进程（桌面端）
│   ├── index.html
│   ├── package.json
│   └── vite.config.js           # dev 端口 5175
└── README.md
```

## 四、快速开始

### 方式 A：单 jar 部署（推荐，零外部依赖）

```bash
# 1. 先构建前端（产出 dist/，后端打包时会一并内嵌）
cd frontend
npm install
npm run build

# 2. 再打包后端（单 jar，内嵌前端静态资源）
cd ../backend
mvn clean package -DskipTests

# 3. 运行
java -jar target/resume-backend.jar
```

- 首次启动自动建表 + 自动创建管理员账号（零外部数据库依赖）
- 前端地址：http://localhost:8080 （单 jar 同时托管前端静态资源与 API）
- 默认管理员：**admin / admin123**（由后端首次启动自动创建，登录后请尽快修改）

可用环境变量覆盖默认配置（见 `application.yml`）：
`H2_USERNAME`、`H2_PASSWORD`、`H2_DATA_DIR`、`SERVER_PORT`、`UPLOAD_DIR`、
`ADMIN_USERNAME`、`ADMIN_PASSWORD`、`JWT_SECRET`、`AI_API_URL`、`AI_API_KEY`、`AI_MODEL`、`AI_EMBED_URL`、`AI_EMBED_MODEL`、`KNIFE4J_PRODUCTION`。

### 方式 B：本地开发运行

**1. 启动后端**

```bash
cd backend
mvn spring-boot:run
```

后端运行在 http://localhost:8080。首次启动自动：
- H2 以文件模式在 `./data/resume.mv.db` 创建数据库（仅首次，后续启动不重复跑脚本）
- 空库自动执行 `schema.sql` 建表
- 创建默认管理员账号（admin/admin123，可用 `ADMIN_USERNAME`/`ADMIN_PASSWORD` 覆盖）
- 兜底创建默认简历版本与站点配置

> 需要清空数据重来？停掉后端 → 删除 `backend/data/` 目录 → 再启动。

**2. 启动前端**

```bash
cd frontend
npm install
npm run dev
```

访问 http://localhost:5175 （Vite 已配置 `/api`、`/uploads` 代理到 8080 端口）。

### 方式 C：Electron 桌面端

```bash
cd frontend
npm install
npm run electron:dev      # 开发调试（启动 Vite + Electron 窗口）
npm run electron:build    # 打包桌面应用（输出到 frontend/release）
```

桌面端内置后端 jar 与 H2 数据目录，无需单独启动后端。

## 五、功能使用说明

1. 前台首页顶部工具栏可**导出 PDF**、**切换主题**、进入后台；右下角为 **AI 问答入口**。
2. 使用 admin/admin123 登录后台：
   - **数据概览**：查看累计/今日访问量、独立 IP、趋势图、来源分布、活跃 IP Top 10 与快捷操作。
   - **基本信息 / 教育 / 工作项目 / 技能**：页面顶部先选择要编辑的**简历版本**再增删改；**荣誉 / 作品集**按**归属人（姓名）**筛选管理；头像与封面通过上传接口保存到后端。
   - **简历版本**：创建新版本时可选择从现有版本克隆全部内容；「设为默认」即一键切换前台展示版本；「预览」打开 `/?versionId=ID` 查看该版本。
   - **分享链接**：生成/吊销专属访问链接，可设置有效期、最大访问次数，随时重置 token。
   - **PDF 导入**：上传 PDF 简历，后端抽取文本并调用大模型结构化生成新版本，校对后设为默认。
   - **主题与站点**：配置站点标题、默认主题、AI 问答开关与 **AI 设置**（接口地址/模型/Key）。
   - **AI 问答记录**：按会话筛选、单条删除或清空。

### 启用大模型问答

在后台「主题与站点 → AI 设置」中配置 OpenAI 兼容接口（支持任意兼容 Chat Completions 协议的服务），例如：

```yaml
api-url: https://api.siliconflow.cn/v1/chat/completions
api-key: sk-xxxxxx
model: Qwen/Qwen2.5-7B-Instruct
```

不配置 `api-key` 时系统自动使用内置本地关键词问答，功能依然可用（回答来源会标记为「本地问答」）。

## 六、接口文档（Knife4j + springdoc-openapi）

项目已集成 **Knife4j 4.5.0**（底层 springdoc-openapi 3，适配 Spring Boot 3 / Jakarta），全部接口均带中文注解，并按职责分组。

**访问地址**（后端启动后）：

| 入口 | 地址 |
|------|------|
| Knife4j 文档 UI（推荐） | http://localhost:8080/doc.html |
| 原生 Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

**调试需要 JWT 的后台接口**：

1. 调用 `POST /api/auth/login`（admin/admin123），从响应复制 `data.token`；
2. 点击文档页右上角 **Authorize** 按钮，粘贴 token（系统自动拼接 `Bearer ` 前缀）；
3. 之后所有 `/api/admin/**` 接口都会自动携带 `Authorization` 头。

**生产环境关闭文档**：设置环境变量 `KNIFE4J_PRODUCTION=true` 即可屏蔽文档资源。

## 七、RESTful 接口一览

统一响应格式：`{ "code": 200, "msg": "success", "data": ... }`

**公开/访客接口**

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 登录获取 JWT |
| POST | /api/auth/logout | 退出 |
| GET | /api/share/access?token= | 访客通过专属链接换取访问令牌 |
| GET | /api/share/latest | 本机获取默认访问链接（仅回环地址） |
| GET | /api/profile?versionId= | 个人信息 |
| GET | /api/educations?versionId= | 教育经历 |
| GET | /api/experiences?versionId=&type= | 工作(1)/项目(2)经历 |
| GET | /api/skills?versionId= | 技能 |
| GET | /api/honors | 荣誉证书 |
| GET | /api/portfolios?versionId= | 作品集 |
| GET | /api/config | 站点配置（默认主题、开关） |
| POST | /api/ai/chat | AI 提问 |
| POST | /api/visit | 访问上报 |

**管理接口（/api/admin/**，均需 `Authorization: Bearer <token>`）**

- `PUT /api/admin/profile`
- `POST|PUT /api/admin/educations`、`DELETE /api/admin/educations/{id}`（经历/技能同理）
- `GET|POST|PUT /api/admin/honors`、`DELETE /api/admin/honors/{id}`
- `GET|POST|PUT /api/admin/portfolios`、`DELETE /api/admin/portfolios/{id}`、`GET /api/admin/portfolios/owners`
- `GET|POST|PUT /api/admin/versions`、`PUT /api/admin/versions/{id}/default`、`DELETE /api/admin/versions/{id}`
- `GET|POST /api/admin/share-links`、`PUT /api/admin/share-links/{id}/disable|token`
- `POST /api/admin/import/pdf`（multipart，字段名 file）
- `GET|PUT /api/admin/ai-config`
- `GET|DELETE /api/admin/ai/history[/{id}]`
- `GET|PUT /api/admin/config`
- `GET /api/admin/stats/overview|trend|sources|top-ips`
- `GET /api/admin/owners`
- `PUT /api/admin/account/password`
- `POST /api/admin/cache/refresh`
- `POST /api/admin/upload`（multipart，字段名 file）

## 八、部署注意事项

1. 务必通过环境变量覆盖 `JWT_SECRET` 与 `ADMIN_PASSWORD`。
2. 生产环境设置 `KNIFE4J_PRODUCTION=true` 关闭 `/doc.html` 接口文档，避免接口结构外泄。
3. 上传文件默认存于后端 `./uploads`，可通过 `UPLOAD_DIR` 指定绝对路径。
4. H2 数据库文件存于后端 `./data/resume.mv.db`，备份直接复制该文件即可；也可用 `H2_DATA_DIR` 指定目录。
5. 单 jar 部署时，前端资源内嵌在 jar 的 `static/` 中，反代只需把 80 端口指向后端 8080 即可。

## 九、数据库说明（H2）

本项目使用 **H2 内嵌数据库**，MySQL 兼容语法模式，具备以下特性：

| 特性 | 说明 |
|------|------|
| 运行模式 | 文件模式（`jdbc:h2:file:...`），数据持久化在磁盘，重启不丢失 |
| 兼容模式 | `MODE=MySQL`，保留反引号、AUTO_INCREMENT、LIMIT/OFFSET 等 MySQL 语法 |
| 自动初始化 | 空库首次启动时后端自动执行 `schema.sql` 建表（表已存在则跳过），并自动创建默认管理员账号 |
| 重置方式 | 停后端 → 删除 `data/` 目录 → 重启，H2 自动重建库并建表 |
| 备份方式 | 停后端 → 复制 `data/resume.mv.db` 即可，单文件完整快照 |

数据表：`profile`、`education`、`experience`、`skill`、`honor`、`portfolio`、`resume_version`、`share_link`、`site_config`、`ai_config`、`ai_chat_history`、`visit_log`、`user`。
