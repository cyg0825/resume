# 功能九：Docker 部署架构

## 一、为什么用 Docker Compose

- 一键部署：`docker compose up -d` 拉起 MySQL + 后端 + 前端三个容器
- 环境一致：开发、测试、生产都是同一套镜像，没有"在我机器上能跑"的问题
- 隔离清晰：三个服务各跑各的进程，互不干扰
- 方便扩容：以后想多后端实例，改 compose 文件就行

---

## 二、docker-compose.yml 结构

**文件**：`docker-compose.yml`

```yaml
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: resume
    volumes:
      - ./mysql/init.sql:/docker-entrypoint-initdb.d/init.sql
      - mysql-data:/var/lib/mysql
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  backend:
    build: ./backend
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DATABASE_URL: jdbc:mysql://mysql:3306/resume?useSSL=false&...
      DATABASE_USERNAME: ${DB_USER}
      DATABASE_PASSWORD: ${DB_PASS}
      JWT_SECRET: ${JWT_SECRET}
      SILICONFLOW_API_KEY: ${SILICONFLOW_API_KEY}
      APP_UPLOAD_DIR: /app/uploads
    volumes:
      - upload-data:/app/uploads
    depends_on:
      mysql:
        condition: service_healthy
    ports:
      - "8080:8080"

  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql-data:        # MySQL 数据卷，持久化数据库文件
  upload-data:        # 上传文件数据卷，持久化头像和 PDF
```

### 关键设计

**端口映射**：
- MySQL 3306 → 宿主机 3306（方便 navicat 等工具直接连）
- 后端 8080 → 宿主机 8080
- 前端 80 → 宿主机 80

实际上生产环境只需要暴露前端 80 端口，其他两个容器可以只在 Docker 内部网络通信。这里暴露是为了调试方便。

**depends_on + healthcheck**：
后端依赖 MySQL，而且必须等 MySQL 真正就绪再启动。Docker Compose 默认的 depends_on 只是"容器已启动"就满足条件，但 MySQL 启动到真正接受连接还要几秒。用 `condition: service_healthy` + healthcheck 探活彻底解决这个问题。

**数据卷 vs bind mount**：
- MySQL 用 named volume `mysql-data`：完全由 Docker 管理，好处是备份/快照方便
- 上传目录用 named volume `upload-data`：同理
- SQL 初始化脚本用 bind mount `./mysql/init.sql:/docker-entrypoint-initdb.d/init.sql`：只有第一次启动（容器数据目录为空）才会执行，方便导入示例数据

---

## 三、后端 Dockerfile

**文件**：`backend/Dockerfile`

多阶段构建：

```dockerfile
# 阶段 1：Maven 构建
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B          # 先装依赖，利用缓存
COPY src ./src
RUN mvn package -DskipTests -B          # 打 jar

# 阶段 2：运行
FROM eclipse-temurin:17-jre-alpine       # 只装 JRE，镜像小很多
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
```

**为什么多阶段**：Maven 构建环境有几百 MB（JDK + Maven + 依赖），运行时只需要 JRE + jar。两个阶段分开后最终镜像从 ~800MB 缩减到 ~170MB。

**知识点**：`dependency:go-offline` 在 COPY src 之前执行。Docker 构建时 COPY pom.xml 变了才会重新装依赖，src 变了只重新 package，利用了层缓存。这是 Dockerfile 的最佳实践。

**JRE Alpine**：`eclipse-temurin:17-jre-alpine` 基于 Alpine Linux，只有 ~170MB。JDK full image 要 500MB+。

---

## 四、前端 Dockerfile

**文件**：`frontend/Dockerfile`

```dockerfile
# 阶段 1：npm build
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci --registry=https://registry.npmmirror.com    # 用国内镜像快
COPY . .
RUN npm run build    # Vite build 输出到 dist/

# 阶段 2：Nginx serving
FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
```

Vite build 后输出纯静态文件（HTML + JS + CSS），不需要 Node 运行时。用 Nginx 托管。

---

## 五、Nginx 配置

**文件**：`frontend/nginx.conf`

```nginx
server {
    listen 80;
    server_name _;

    root /usr/share/nginx/html;
    index index.html;

    # SPA 路由 fallback：所有路径返回 index.html
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API 反向代理到后端容器
    location /api/ {
        proxy_pass http://backend:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }

    # 上传文件反向代理到后端
    location /uploads/ {
        proxy_pass http://backend:8080/uploads/;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff2)$ {
        expires 7d;
        add_header Cache-Control "public, immutable";
    }
}
```

### 关键配置解释

**SPA fallback**：`try_files $uri $uri/ /index.html`。浏览器请求 `/r/abc123` 时，Nginx 找不到这个文件，回退到 `/index.html`，让 Vue Router 的 HashHistory（本项目用的就是 Hash 模式，`#/` 开头）来处理路由。如果用 History 模式（URL 不带 `#`），刷新时浏览器会向服务器请求完整路径，服务器必须正确返回 index.html 让前端路由接管。

**proxy_pass 尾部 `/` 的区别**：
```
proxy_pass http://backend:8080/api/;   # URL 重写：/api/xxx → http://backend:8080/xxx
proxy_pass http://backend:8080;         # 保留原路径：/api/xxx → http://backend:8080/api/xxx
```

本项目后端接口全在 `/api/**`，前端 `/api/xxx` 直接透传到后端 `/api/xxx`，所以第二种写法也对。

**X-Real-IP / X-Forwarded-For**：后端要知道真实访客 IP，必须从这些 header 取。Nginx 反代后 `request.getRemoteAddr()` 拿到的是 Nginx 容器内部 IP。

**静态资源缓存**：JS/CSS/图片设置 `expires 7d` + `immutable`，浏览器 7 天内不会重新请求。Vite 构建时给 hash 文件名（如 `index-abcd1234.js`），内容变了 hash 也变，浏览器就会请求新文件。

---

## 六、环境变量（.env 文件）

```
MYSQL_ROOT_PASSWORD=change_me_please
DB_USER=root
DB_PASS=change_me_please
JWT_SECRET=your-64-char-secret-key-here
SILICONFLOW_API_KEY=sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

`.env` 文件加入 `.gitignore`，不进版本库。

---

## 七、安全最佳实践

### 1. JWT 密钥长度

HS256 签名的密钥至少 32 字节。本项目在 `application-prod.yml` 里配置，通过环境变量注入，不硬编码。

### 2. 生产禁用 Swagger UI

```yaml
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

开发环境开着方便调试，生产关掉。

### 3. 后端端口不对外暴露

Docker Compose 里后端 8080 端口只在容器网络内。如果需要宿主机访问（比如调试）才映射到 8080。

### 4. HTTPS 终结

Nginx 可以配 SSL 证书（Let's Encrypt 免费），加一个 sidecar 容器用 certbot 自动续期。

---

## 八、知识点总结

| 知识点 | 说明 |
|--------|------|
| Docker Compose | 一个 YAML 编排多个容器，声明服务、网络、卷、依赖 |
| Healthcheck | 容器健康检查，MySQL 用 `mysqladmin ping` 探活。depends_on + condition 实现真正的"就绪后再启动" |
| Named Volume vs Bind Mount | Docker 管理 vs 宿主机目录映射。数据持久化用 Named Volume 更稳妥 |
| 多阶段构建 | 构建环境和运行环境分离，大幅减小最终镜像体积 |
| 层缓存 | Dockerfile 里先 COPY pom.json 再跑 npm ci，利用依赖缓存。构建时只重新执行变化的层 |
| Alpine Linux | 极小的发行版，镜像只有 ~5MB。配合 JRE Alpine 最终镜像 ~170MB |
| try_files | Nginx 实现 SPA fallback 的标准配置，找不到文件就返回 index.html |
| proxy_pass URL 重写 | 尾部带 `/` 和不带的区别：带了会把匹配 location 的那一段去掉 |
| X-Real-IP | Nginx 把真实访客 IP 透传给后端的标准 header |
| 静态资源 + hash 文件名 | Vite 给 JS/CSS 文件名加 hash，配合 Cache-Control immutable，实现强缓存 |
| Spring Profile | `spring.profiles.active=prod` 加载 application-prod.yml 覆盖公共配置 |