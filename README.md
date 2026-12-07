# 智慧农业管理系统

基于 Spring Boot 3 + Vue 3 的前后端分离智慧农业管理系统，提供库存管理、种植管理、系统权限和日志等业务功能。

## 项目简介

本项目采用 Spring Boot 3 与 Vue 3 构建，后端使用 MyBatis-Plus、Spring Security、JWT、MySQL 和 Redis，前端使用 TypeScript、Element Plus、Pinia 和 Vite。

系统主要用于学习全栈项目开发，也可作为课程设计参考。

## 功能模块

### 库存管理

- 库存数量、库存详情和库存流水查询
- 仓库与库区管理
- 物料分类、规格和品牌管理
- 往来单位管理
- 入库、出库、移库和盘库管理

### 种植管理

- 种植批次管理
- 种植任务管理
- 任务负责人及参与雇员管理
- 人工工时、机械工时和农资用量管理
- 种质资源、地块、雇员、农资和机械管理

### 系统管理

- 用户登录与验证码
- JWT 身份认证
- 用户、角色和权限管理
- 数据字典管理
- 操作日志和登录日志
- 个人中心及密码修改

## 技术栈

| 类型 | 技术 |
| --- | --- |
| 后端语言 | Java 17 |
| 后端框架 | Spring Boot 3.5、Spring Security |
| 持久层 | MyBatis-Plus 3.5 |
| 数据库 | MySQL 8 |
| 缓存 | Redis |
| 身份认证 | JWT |
| 前端框架 | Vue 3、TypeScript |
| 构建工具 | Vite 5 |
| UI 组件 | Element Plus |
| 状态管理 | Pinia |
| HTTP 请求 | Axios |
| 图表 | ECharts |

## 项目结构

```text
farm/
├── farm_common/          公共实体、工具和统一响应结果
├── farm_system/          用户、角色、权限、日志和个人中心
├── farm_warehousing/     仓库、库存、入库、出库和移库
├── farm_plant/           种植任务、批次、种质、地块和农资机械
├── farm_main/            后端启动模块及配置文件
├── farm-ui/
│   └── farm-ui/          Vue 3 前端项目
└── pom.xml               Maven 聚合工程配置
```

## 环境要求

- JDK 17
- Maven 3.9+
- Node.js 18+
- npm 9+
- MySQL 8
- Redis

## 快速启动

### 1. 准备数据库

创建 MySQL 数据库 `baizhanfarm`，并导入项目所需的数据表和数据。

检查后端配置文件：

```text
farm_main/src/main/resources/application.yml
```

确认 MySQL 地址、用户名和密码，以及 Redis 地址配置正确。

### 2. 启动后端

在 PowerShell 中执行：

```powershell
cd D:\farm\farm_main

$env:JAVA_HOME="C:\Users\Lenovo\.jdks\ms-17.0.20.1"
$env:Path="$env:JAVA_HOME\bin;$env:Path"

.\mvnw.cmd -f ..\pom.xml -DskipTests install
.\mvnw.cmd spring-boot:run
```

后端默认地址：

```text
http://localhost:8080
```

### 3. 启动前端

```powershell
cd D:\farm\farm-ui\farm-ui

npm install
npm run dev
```

前端默认地址：

```text
http://localhost:3000
```

### 4. 登录系统

```text
用户名：admin
密码：123456
```

## 构建项目

后端构建：

```powershell
cd D:\farm\farm_main
.\mvnw.cmd -f ..\pom.xml -DskipTests package
```

前端构建：

```powershell
cd D:\farm\farm-ui\farm-ui
npm run build
```

## 系统架构

```text
浏览器
  │
  ▼
Vue 3 前端（3000）
  │  /api 代理
  ▼
Spring Boot 后端（8080）
  ├── MySQL（3306）
  └── Redis（6379）
```

## 开发说明

- 前端开发服务器通过 `/api` 将请求代理到 `http://localhost:8080`
- 前端依赖统一使用 npm 管理，安装命令为 `npm install`
- Maven 聚合工程包含公共、系统、库存、种植和启动五个后端模块
- `node_modules/`、`target/`、`dist/` 和本地 IDE 配置不会提交到 Git

## 安全提示

示例配置中的数据库密码和 JWT 密钥仅用于本地开发。正式部署前应修改密码和密钥，并通过环境变量或外部配置进行管理。

## 页面预览

添加截图后可使用以下写法：

```markdown
![登录页面](docs/images/login.png)
![种植管理](docs/images/plant.png)
![库存管理](docs/images/inventory.png)
```

## 开源说明

如需公开项目，请根据实际需求补充 `LICENSE` 文件。
