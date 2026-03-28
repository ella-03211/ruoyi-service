# Spring Boot 项目接入 Nacos 配置中心指南

> 适用版本：Spring Boot 2.4+，Spring Cloud 2020.0+，Spring Cloud Alibaba 2021.1+

---

## 一、方案选型

### 两种接入方式对比

| 对比项 | bootstrap.yml 方案 | spring.config.import 方案（推荐） |
|--------|-------------------|----------------------------------|
| Spring Boot 版本 | 2.4 以前 | 2.4+ 原生支持 |
| 额外依赖 | 需要 `spring-cloud-starter-bootstrap` | 不需要 |
| 多环境切换 | 靠多个 `bootstrap-{profile}.yml` 文件 | 靠**环境变量**注入 |
| 适合部署方式 | 本地/传统部署 | Docker / K8s / CI 流水线 |

**结论：Spring Boot 2.4+ 统一使用 `spring.config.import` 方式。**

---

## 二、依赖配置

### 1. 根 pom.xml — 添加 BOM 版本属性

```xml
<properties>
    <spring-cloud.version>2020.0.6</spring-cloud.version>
    <spring-cloud-alibaba.version>2021.1</spring-cloud-alibaba.version>
</properties>
```

### 2. 根 pom.xml — 添加 BOM 依赖管理

```xml
<dependencyManagement>
    <dependencies>
        <!-- Spring Cloud BOM -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>

        <!-- Spring Cloud Alibaba BOM -->
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-alibaba-dependencies</artifactId>
            <version>${spring-cloud-alibaba.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 3. 应用模块 pom.xml — 添加 Nacos Config 依赖

```xml
<!-- Nacos 配置中心 -->
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>
```

> ⚠️ Spring Cloud 2020+ 不需要额外引入 `spring-cloud-starter-bootstrap`，`spring.config.import` 方式不依赖 bootstrap 上下文。

---

## 三、application.yml 配置

```yaml
spring:
  application:
    name: your-service-name          # 决定拉取的 DataID 前缀
  cloud:
    nacos:
      server-addr: ${NACOS_SERVER:127.0.0.1:8848}
      config:
        namespace: ${NACOS_NAMESPACE:}   # 留空 = public 命名空间
        group: DEFAULT_GROUP
        username: ${NACOS_USERNAME:nacos}
        password: ${NACOS_PASSWORD:nacos}
  config:
    import:
      - optional:nacos:your-service-name.yml        # 主配置
      - optional:nacos:your-service-name-druid.yml  # 数据库配置（按需）
```

> `optional:` 前缀表示 Nacos 不可用时不报错，仍可用本地配置启动（开发友好）。
> 去掉 `optional:` 则 Nacos 不可用时直接启动失败（生产推荐）。

---

## 四、Nacos 控制台操作

### 1. 启动 Nacos（本地 Docker）

```bash
docker run -d \
  --name nacos-local \
  -e MODE=standalone \
  -p 8848:8848 \
  nacos/nacos-server:v2.2.3
```

访问：`http://localhost:8848/nacos`
默认账号密码：`nacos / nacos`

> 多个项目共用一个本地 Nacos 实例即可，无需每个项目单独启动。

### 2. 创建命名空间（多环境隔离）

进入「命名空间」菜单，新建：

| 命名空间名 | 命名空间 ID（可自定义） | 用途 |
|-----------|----------------------|------|
| （public） | 留空                 | 本地开发默认 |
| dev        | dev                  | 开发环境 |
| prod       | prod                 | 生产环境 |

### 3. 创建配置文件

切换到对应命名空间 → 配置管理 → 新建配置：

| 字段 | 值 |
|------|----|
| Data ID | `your-service-name.yml` |
| Group | `DEFAULT_GROUP` |
| 配置格式 | `YAML` |
| 配置内容 | 粘贴对应 yml 内容 |

---

## 五、多环境切换

### 环境变量方式（推荐）

不同环境只需注入不同的环境变量，无需修改代码：

```bash
# 本地开发（使用默认值，无需设置）
java -jar app.jar

# dev 环境
export NACOS_SERVER=nacos-dev.company.com:8848
export NACOS_NAMESPACE=dev
java -jar app.jar

# prod 环境
export NACOS_SERVER=nacos-prod.company.com:8848
export NACOS_NAMESPACE=prod
export NACOS_PASSWORD=your-prod-password
java -jar app.jar
```

### Docker / docker-compose 方式

```yaml
services:
  your-service:
    environment:
      NACOS_SERVER: nacos:8848           # 容器内用服务名
      NACOS_NAMESPACE: dev               # 切换命名空间
      NACOS_USERNAME: nacos
      NACOS_PASSWORD: your-password
```

### IDEA 本地开发

Run Configuration → Environment Variables 中添加：
```
NACOS_SERVER=127.0.0.1:8848
NACOS_NAMESPACE=
NACOS_USERNAME=nacos
NACOS_PASSWORD=nacos
```

---

## 六、docker-compose 集成 Nacos

```yaml
services:
  nacos:
    image: nacos/nacos-server:v2.2.3
    container_name: ruoyi-nacos
    environment:
      MODE: standalone
      NACOS_AUTH_ENABLE: "false"
      TZ: Asia/Shanghai
    ports:
      - "8848:8848"
    volumes:
      - nacos_data:/home/nacos/data
    networks:
      - your-net
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8848/nacos/actuator/health"]
      interval: 10s
      timeout: 5s
      retries: 10

  your-service:
    environment:
      NACOS_SERVER: nacos:8848
      NACOS_NAMESPACE: ""
      NACOS_USERNAME: nacos
      NACOS_PASSWORD: nacos
    depends_on:
      nacos:
        condition: service_healthy   # 等 Nacos 健康后再启动

volumes:
  nacos_data:
```

> 如果本地已有独立运行的 Nacos，docker-compose 中不需要再加 Nacos 服务，
> 改用 `host.docker.internal:8848` 访问宿主机的 Nacos：
> ```yaml
> NACOS_SERVER: host.docker.internal:8848
> ```

---

## 七、Nacos 配置内容建议

### 哪些配置放 Nacos

| 配置类型 | 建议 |
|---------|------|
| 数据库地址/账号密码 | ✅ 放 Nacos，按环境区分 |
| Redis 地址/密码 | ✅ 放 Nacos |
| 第三方服务密钥 | ✅ 放 Nacos |
| 日志级别 | ✅ 放 Nacos（可动态调整） |
| Swagger 开关 | ✅ 放 Nacos（prod 关闭） |
| MyBatis/PageHelper 等框架配置 | 🔶 可放本地，变化少 |
| 端口、编码等静态配置 | ❌ 放本地 application.yml 即可 |

### Nacos 中配置文件命名规范

```
{spring.application.name}.yml          # 主配置
{spring.application.name}-druid.yml    # 数据库配置
{spring.application.name}-mq.yml       # 消息队列配置（按需）
```

---

## 八、忘记 Nacos 密码重置

### Nacos 使用 MySQL 存储

```sql
UPDATE users
SET password = '$2a$10$EuWPZHzz32dJN7jexM34MOeYirDdFAZm2kuWj7VEOJhhZkDrxfvUu'
WHERE username = 'nacos';
-- 密码重置为 nacos
```

### Nacos 使用 PostgreSQL 存储

同上 SQL，连接对应 PostgreSQL 执行即可。

> 密码 Hash 说明：`$2a$10$EuWPZHzz32dJN7jexM34MOeYirDdFAZm2kuWj7VEOJhhZkDrxfvUu` 是 `nacos` 的 BCrypt 加密值。

### 查看 Nacos 使用的数据库

查看 `{nacos安装目录}/conf/application.properties`：
```properties
# MySQL
spring.datasource.platform=mysql
db.url.0=jdbc:mysql://...

# PostgreSQL
spring.sql.init.platform=postgresql
db.url.0=jdbc:postgresql://...
```

---

## 九、版本兼容速查

| Spring Boot | Spring Cloud | Spring Cloud Alibaba |
|-------------|-------------|----------------------|
| 2.4.x / 2.5.x | 2020.0.x | 2021.1 |
| 2.6.x | 2021.0.x | 2021.0.4.0 |
| 3.0.x | 2022.0.x | 2022.0.0.0 |
