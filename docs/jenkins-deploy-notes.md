# Jenkins 发版与部署架构笔记

> 项目：若依管理系统（ruoyi-service）
> 仓库：https://gitee.com/xie-meifang/ruo-yi-service
> 日期：2026-03-21

---

## 一、四大组件的定位与作用

### 一句话总结

| 工具 | 角色 | 解决的问题 |
|------|------|-----------|
| **Jenkins** | 流水线工厂 | 自动化"把代码变成运行服务"的全过程 |
| **Docker** | 集装箱 | 让应用在任何机器上都能一致运行 |
| **Nacos** | 配置中心 + 注册中心 | 管理配置、让微服务互相找到对方 |
| **Nginx** | 门卫 + 反向代理 | 管理外部流量入口，转发给正确的服务 |

### Jenkins

- 本身**不运行应用**，只是"执行任务的机器人"
- 典型流水线步骤：
  ```
  git pull → mvn package → npm build → docker build → docker push → ssh部署 → 发通知
  ```
- 解决：每次发版手动执行十几步，容易出错、效率低的问题

### Docker

- 把**应用 + 运行环境**打包成镜像，解决"我本地能跑，服务器不行"问题
- 关键概念：
  - **镜像 (Image)**：只读模板，相当于"安装包"
  - **容器 (Container)**：镜像运行后的实例
  - **docker-compose**：同时管理多个容器
- 本项目 docker-compose 包含：mysql / redis / nacos / 后端 / 前端 共5个容器

### Nacos

解决两个核心问题：

**1. 配置管理（本项目主要用途）**
- 配置存在 Nacos 服务器，应用启动时拉取
- 支持热更新（修改配置不需要重启）
- 通过**命名空间**隔离 dev / prod 环境配置

**2. 服务注册与发现**（微服务场景）
- 服务之间不用写死 IP，向 Nacos 查询对方地址
- 自动实现负载均衡、故障剔除

本项目配置（`application.yml`）：
```yaml
spring:
  cloud:
    nacos:
      server-addr: ${NACOS_SERVER:127.0.0.1:8848}
      config:
        namespace: ${NACOS_NAMESPACE:}  # 通过环境变量切换 dev/prod
```

### Nginx

```
用户浏览器
    ↓ 访问 http://your-domain.com
  Nginx（80端口）
    ├── 请求 /api/*  → 转发给后端 Spring Boot（8080端口）
    └── 请求 /*      → 返回前端 Vue 静态文件
```

- **反向代理**：隐藏后端真实地址，解决前端跨域问题
- **静态文件托管**：Vue 打包产物由 Nginx 直接返回
- **负载均衡**：多台后端时分散请求
- **SSL 终止**：HTTPS 证书在 Nginx 层处理

---

## 二、四者协作的完整流程

```
开发者 git push
    ↓
Jenkins 自动触发流水线
    ├── mvn package        → 生成 ruoyi-admin.jar
    ├── npm run build      → 生成 dist/ 静态文件
    ├── docker build       → 打包成镜像
    ├── docker push        → 推送到镜像仓库
    └── SSH 到服务器        → docker-compose up

服务器运行时
    ├── 后端容器启动
    │     ↓ 从 Nacos 拉取配置（数据库地址/密码等）
    │     ↓ 连接 MySQL、Redis
    │     ↓ 监听 8080 端口
    └── 前端容器（Nginx）监听 80 端口
          ↓ 托管 Vue 静态文件
          ↓ /api/* 转发到后端 8080

用户访问
    浏览器 → Nginx(80) → 返回 Vue 页面
    Vue 调用接口 → Nginx → 转发后端(8080) → 查 DB/Redis
```

---

## 三、Jenkins 发版操作（本项目）

### Jenkinsfile 核心结构

```groovy
pipeline {
    agent any
    parameters {
        choice(name: 'ENV', choices: ['dev', 'prod'], description: '部署环境')
        booleanParam(name: 'BUILD_BACKEND', defaultValue: true)
        booleanParam(name: 'BUILD_FRONTEND', defaultValue: true)
    }
    stages {
        stage('Checkout')        { /* git pull */ }
        stage('Build Backend')   { /* mvn package */ }
        stage('Build Frontend')  { /* npm run build:prod / build:staging */ }
        stage('Docker Build')    { /* docker build & push */ }
        stage('Deploy')          { /* ssh → docker-compose up */ }
    }
}
```

### 环境隔离方案

| 环境 | Nacos 命名空间 | 前端构建命令 |
|------|--------------|------------|
| dev  | dev-namespace-id | `npm run build:staging` |
| prod | prod-namespace-id | `npm run build:prod` |

通过 `NACOS_NAMESPACE` 环境变量注入，**无需修改代码**切换环境。

---

## 四、从零搭建需要准备的内容

### 服务器规划（最低方案）

```
Jenkins 服务器（2核4G）
    安装：Jenkins + Maven + Node.js + Docker + Git

Dev 服务器（2核4G）
    安装：Docker + docker-compose

Prod 服务器（4核8G）
    安装：Docker + docker-compose
```

> 省钱方案：1台云服务器同时运行 Jenkins + Dev 环境，按量付费约 0.1元/小时

### 完整准备清单

```
基础设施
  □ Jenkins 服务器（装好 Jenkins + Maven + Node + Docker）
  □ Dev 服务器（装好 Docker + docker-compose）
  □ Prod 服务器（装好 Docker + docker-compose）
  □ Jenkins → Dev/Prod 服务器 SSH 免密打通

代码仓库
  □ 代码已在 Gitee：https://gitee.com/xie-meifang/ruo-yi-service
  □ Jenkins 配置仓库访问凭据（用户名+密码 或 SSH Key）

Nacos 配置
  □ 创建 dev 命名空间，记录 namespace-id
  □ 创建 prod 命名空间，记录 namespace-id
  □ 各命名空间配置 ruoyi-admin.yml（Redis地址等）
  □ 各命名空间配置 ruoyi-admin-druid.yml（MySQL地址+密码）

镜像仓库（可选）
  □ 注册阿里云容器镜像服务（免费）
  □ Jenkins 配置镜像仓库凭据

本项目改造
  □ docker-compose.yml：image 改为从环境变量读取（见下方）
  □ 敏感配置迁移到 Nacos（MySQL密码等不能写死在代码）
  □ 前端 .env.staging / .env.production 填入正确的接口地址
  □ 项目根目录添加 Jenkinsfile

Jenkins 配置
  □ 安装插件：Pipeline、SSH Agent、Docker Pipeline、Git
  □ 创建 Pipeline 任务，Script Path 填 Jenkinsfile
  □ 配置 SSH 凭据（deploy-ssh-key）
  □ 配置镜像仓库凭据
```

### docker-compose.yml 需要修改的地方

```yaml
# 改前（本地构建模式）
ruoyi-backend:
  build:
    context: .
    dockerfile: Dockerfile

# 改后（Jenkins 发版模式）
ruoyi-backend:
  image: ${BACKEND_IMAGE:-ruoyi-backend:latest}   # Jenkins 注入具体版本号
  environment:
    NACOS_NAMESPACE: ${NACOS_NAMESPACE:-}          # dev/prod 命名空间ID
```

---

## 五、类比记忆

| 工具 | 餐厅类比 |
|------|---------|
| Jenkins | 餐厅经理，安排每天开业流程（备货→备餐→开门） |
| Docker | 标准化厨房，不管在哪里设备和食谱完全一样 |
| Nacos | 食材供应商名单 + 内部通讯录 |
| Nginx | 前台接待，引导客人去对应区域 |

---

## 六、缺少某个组件的影响

| 缺少 | 影响 |
|------|------|
| 没有 Jenkins | 每次发版手动操作10+步骤，容易出错 |
| 没有 Docker | 环境差异导致"本地能跑，服务器不行" |
| 没有 Nacos | 配置写死在代码里，改密码要重新打包部署 |
| 没有 Nginx | 后端端口直接暴露，前后端跨域，无法托管前端 |
