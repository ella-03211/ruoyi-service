# Docker 部署操作指南

> 基于若依(RuoYi) Vue 前后端分离项目实战整理，适用于 Spring Boot + Vue2 + MySQL + Redis 类项目

---

## 一、环境准备

### 1. 安装 Docker Desktop（Windows）

1. 下载并安装 Docker Desktop
2. 安装后需要 **WSL2 内核支持**，在管理员 PowerShell 执行：

```powershell
# 强制从官网下载最新 WSL
wsl --update --web-download

# 设置默认版本为 WSL2
wsl --set-default-version 2

# 重启 WSL
wsl --shutdown
```

3. 重新打开 Docker Desktop，等待托盘图标稳定（不转圈）
4. 验证是否就绪：

```powershell
docker ps
# 能看到表头不报错即成功
```

---

## 二、项目文件结构

部署前需在项目根目录创建以下文件：

```
项目根目录/
├── Dockerfile                  ← 后端镜像构建文件
├── docker-compose.yml          ← 容器编排文件
├── .dockerignore               ← 构建忽略文件
├── docker/
│   └── mysql/
│       ├── my.cnf              ← MySQL 字符集配置
│       └── init.sh             ← SQL 初始化脚本
└── 前端目录/
    ├── Dockerfile              ← 前端镜像构建文件
    └── nginx.conf              ← Nginx 配置
```

---

## 三、各配置文件内容

### 1. 后端 Dockerfile

```dockerfile
# 第一阶段：Maven 打包
FROM maven:3.8.6-eclipse-temurin-8 AS builder
WORKDIR /build

# 配置阿里云 Maven 镜像（解决国内网络问题）
RUN mkdir -p /root/.m2 && cat > /root/.m2/settings.xml << 'EOF'
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>*</mirrorOf>
      <name>阿里云公共仓库</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
EOF

COPY . .
# -Dmaven.test.skip=true 同时跳过测试编译和运行（比 -DskipTests 更彻底）
RUN mvn clean package -DskipTests -Dmaven.test.skip=true

# 第二阶段：运行镜像（精简）
FROM eclipse-temurin:8-jre
WORKDIR /app
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
COPY --from=builder /build/ruoyi-admin/target/ruoyi-admin.jar app.jar
VOLUME /ruoyi/uploadPath
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

> ⚠️ **注意**：
> - `openjdk` 官方镜像已停用，改用 `eclipse-temurin`
> - `maven:3.8.6-openjdk-8` 同理改为 `maven:3.8.6-eclipse-temurin-8`
> - pom.xml 中所有子模块都需要在 Dockerfile 中体现（否则报 `Child module does not exist`）

---

### 2. 前端 Dockerfile

```dockerfile
# 第一阶段：Node 打包
FROM node:14-alpine AS builder
WORKDIR /app
COPY package.json .
RUN npm install --registry=https://registry.npmmirror.com
COPY . .
RUN npm run build:prod

# 第二阶段：Nginx 托管
FROM nginx:1.24-alpine
RUN rm /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
```

---

### 3. 前端 nginx.conf

```nginx
server {
    listen       80;
    server_name  localhost;
    charset utf-8;

    location / {
        root   /usr/share/nginx/html;
        index  index.html index.htm;
        # 解决 Vue Router history 模式刷新 404
        try_files $uri $uri/ /index.html;
    }

    # 代理后端接口（生产环境前缀是 /prod-api）
    location /prod-api/ {
        proxy_pass         http://ruoyi-backend:8080/;
        proxy_set_header   Host             $host;
        proxy_set_header   X-Real-IP        $remote_addr;
        proxy_set_header   X-Forwarded-For  $proxy_add_x_forwarded_for;
    }
}
```

> ⚠️ `proxy_pass` 中的服务名 `ruoyi-backend` 必须与 docker-compose.yml 中的服务名一致

---

### 4. docker-compose.yml

```yaml
version: '3.8'

services:

  mysql:
    image: mysql:5.7
    container_name: ruoyi-mysql
    environment:
      MYSQL_ROOT_PASSWORD: 你的密码
      MYSQL_DATABASE: ry-vue
      TZ: Asia/Shanghai
    ports:
      - "3307:3306"   # 宿主机3306被占用时改为3307
    volumes:
      - mysql_data:/var/lib/mysql
      - ./sql/ry_20250522.sql:/tmp/sql/01_ry.sql
      - ./sql/quartz.sql:/tmp/sql/02_quartz.sql
      - ./docker/mysql/init.sh:/docker-entrypoint-initdb.d/init.sh
      - ./docker/mysql/my.cnf:/etc/mysql/conf.d/my.cnf
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
    networks:
      - ruoyi-net
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost", "-p你的密码"]
      interval: 10s
      timeout: 5s
      retries: 10

  redis:
    image: redis:6-alpine
    container_name: ruoyi-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - ruoyi-net
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 5s
      timeout: 3s
      retries: 5

  ruoyi-backend:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: ruoyi-backend
    environment:
      TZ: Asia/Shanghai
      # 容器内用服务名代替 localhost
      SPRING_DATASOURCE_DRUID_MASTER_URL: jdbc:mysql://mysql:3306/ry-vue?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8
      SPRING_DATASOURCE_DRUID_MASTER_USERNAME: root
      SPRING_DATASOURCE_DRUID_MASTER_PASSWORD: 你的密码
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PORT: 6379
    ports:
      - "8080:8080"
    volumes:
      - upload_data:/ruoyi/uploadPath
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - ruoyi-net

  ruoyi-frontend:
    build:
      context: ./ruoyi-ui
      dockerfile: Dockerfile
    container_name: ruoyi-frontend
    ports:
      - "80:80"
    depends_on:
      - ruoyi-backend
    networks:
      - ruoyi-net

networks:
  ruoyi-net:
    driver: bridge

volumes:
  mysql_data:
  redis_data:
  upload_data:
```

---

### 5. MySQL 字符集配置 `docker/mysql/my.cnf`

```ini
[client]
default-character-set=utf8mb4

[mysql]
default-character-set=utf8mb4

[mysqld]
character-set-client-handshake=FALSE
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
init_connect='SET NAMES utf8mb4'
```

---

### 6. SQL 初始化脚本 `docker/mysql/init.sh`

```bash
#!/bin/bash
echo "开始导入数据库，使用 utf8mb4 字符集..."
mysql -u root -p"${MYSQL_ROOT_PASSWORD}" --default-character-set=utf8mb4 "${MYSQL_DATABASE}" < /tmp/sql/01_ry.sql
mysql -u root -p"${MYSQL_ROOT_PASSWORD}" --default-character-set=utf8mb4 "${MYSQL_DATABASE}" < /tmp/sql/02_quartz.sql
echo "数据库导入完成"
```

> ⚠️ **为什么需要 init.sh？**
> MySQL 的 `init_connect` 对 root 用户不生效，直接挂 `.sql` 到 `initdb.d` 会用 latin1 导入导致中文乱码。
> 用 shell 脚本手动指定 `--default-character-set=utf8mb4` 才能正确处理中文。

---

### 7. .dockerignore

```
**/target/
**/.idea/
**/.git/
**/node_modules/
**/dist/
*.md
```

---

## 四、启动命令

### 首次启动（构建镜像 + 启动）

```powershell
cd 项目根目录
docker compose up -d --build
```

### 后续启动（镜像已构建）

```powershell
docker compose up -d
```

### 查看日志

```powershell
# 查看所有服务日志
docker compose logs -f

# 查看单个服务
docker compose logs -f ruoyi-backend
docker compose logs -f ruoyi-mysql
```

---

## 五、常用管理命令

```powershell
# 查看容器状态
docker compose ps

# 停止（保留数据）
docker compose down

# 停止并清除数据卷（重置数据库）
docker compose down -v

# 重新构建某个服务
docker compose up -d --build ruoyi-backend

# 进入容器调试
docker exec -it ruoyi-backend bash
docker exec -it ruoyi-mysql mysql -uroot -p密码
```

---

## 六、踩坑记录

| 问题 | 原因 | 解决方案 |
|------|------|---------|
| `openjdk:8-jre-slim: not found` | openjdk 官方镜像已停用 | 改用 `eclipse-temurin:8-jre` |
| `Child module does not exist` | pom.xml 中的子模块未在 Dockerfile 中 COPY | 检查 pom.xml `<modules>` 确保全部模块都有对应 pom.xml |
| `mvn dependency:go-offline` 失败 | 项目内部模块互相依赖，不在远程仓库 | 去掉该步骤，直接 `mvn clean package` |
| 测试代码编译失败 | `-DskipTests` 只跳过运行，不跳过编译 | 加上 `-Dmaven.test.skip=true` |
| 端口 3306 冲突 | 宿主机已有 MySQL 占用 3306 | docker-compose 改为 `3307:3306` |
| 中文菜单乱码 | SQL 初始化时连接编码非 utf8mb4 | 用 init.sh 脚本加 `--default-character-set=utf8mb4` 导入 |
| 页面刷新 404 | Vue Router history 模式需服务端支持 | nginx 加 `try_files $uri $uri/ /index.html` |
| 后端连不上 MySQL/Redis | 容器内不能用 localhost，要用服务名 | 连接地址改为 `mysql:3306`、`redis:6379` |

---

## 七、验证部署成功

1. `docker compose ps` 查看 4 个容器全部 `Up`
2. 浏览器访问 `http://localhost` 出现登录页
3. 后端日志出现 `Started XxxApplication` 字样

```
✔ ruoyi-mysql      Up (healthy)   0.0.0.0:3307->3306/tcp
✔ ruoyi-redis      Up (healthy)   0.0.0.0:6379->6379/tcp
✔ ruoyi-backend    Up             0.0.0.0:8080->8080/tcp
✔ ruoyi-frontend   Up             0.0.0.0:80->80/tcp
```
