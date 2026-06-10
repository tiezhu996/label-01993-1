# Online Toolbox - 在线工具平台

## How to Run

### 方式一：Docker 一键部署（推荐）

```bash
docker-compose up --build -d
```

启动完成后访问：http://localhost:8081

停止服务：

```bash
docker-compose down
```

清除数据重建（含数据库）：

```bash
docker-compose down -v
docker-compose up --build -d
```

### 方式二：Windows 本地开发环境部署

#### 1. 环境要求

| 软件 | 版本要求 | 下载地址 |
|------|---------|---------|
| JDK | 1.8（JDK 8） | https://adoptium.net/temurin/releases/?version=8 |
| Maven | 3.6+ | https://maven.apache.org/download.cgi |
| MySQL | 8.0 | https://dev.mysql.com/downloads/installer/ |
| Node.js | 14.x 或 16.x 或 18.x | https://nodejs.org/zh-cn/download/ |

#### 2. 安装与配置 JDK 8

1. 下载并安装 JDK 8（推荐 Eclipse Temurin）
2. 配置环境变量：
   - 新建系统变量 `JAVA_HOME`，值为 JDK 安装目录，例如 `C:\Program Files\Eclipse Adoptium\jdk-8.0.xxx-hotspot`
   - 在 `Path` 中添加 `%JAVA_HOME%\bin`
3. 验证：

```cmd
java -version
javac -version
```

#### 3. 安装与配置 Maven

1. 下载 Maven 二进制包并解压到任意目录，例如 `C:\apache-maven-3.9.6`
2. 配置环境变量：
   - 新建系统变量 `MAVEN_HOME`，值为 Maven 目录
   - 在 `Path` 中添加 `%MAVEN_HOME%\bin`
3. （可选）配置阿里云镜像加速，编辑 `%MAVEN_HOME%\conf\settings.xml`，在 `<mirrors>` 中添加：

```xml
<mirror>
  <id>aliyun</id>
  <mirrorOf>central</mirrorOf>
  <url>https://maven.aliyun.com/repository/public</url>
</mirror>
```

4. 验证：

```cmd
mvn -version
```

#### 4. 安装与配置 MySQL 8

1. 下载 MySQL Installer 并安装，安装时选择 Server Only 即可
2. 安装过程中设置 root 密码为 `root123456`（与项目配置一致）
3. 安装完成后，打开 MySQL 命令行或使用 Navicat 等工具，执行以下命令：

```sql
-- 创建数据库（指定 utf8mb4 字符集，防止中文乱码）
CREATE DATABASE IF NOT EXISTS online_toolbox
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE online_toolbox;

-- 导入建表语句和初始数据
SOURCE C:/你的项目路径/backend/src/main/resources/schema.sql;
```

或者使用命令行导入：

```cmd
mysql -u root -proot123456 -e "CREATE DATABASE IF NOT EXISTS online_toolbox DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -proot123456 online_toolbox < backend\src\main\resources\schema.sql
```

> 注意：如果 root 密码不是 `root123456`，需要修改 `backend/src/main/resources/application.yml` 中的 `spring.datasource.password`。

#### 5. 安装 Node.js

1. 下载 Node.js LTS 版本并安装（推荐 18.x）
2. 安装完成后验证：

```cmd
node -v
npm -v
```

3. （可选）设置 npm 国内镜像：

```cmd
npm config set registry https://registry.npmmirror.com
```

#### 6. 启动后端

```cmd
cd backend
mvn spring-boot:run
```

首次启动会自动下载依赖，耐心等待。启动成功后控制台会显示：

```
Started ToolboxApplication in x.xxx seconds
```

后端运行在 http://localhost:8080

#### 7. 启动前端

新开一个命令行窗口：

```cmd
cd frontend-admin
npm install --registry=https://registry.npmmirror.com
npm run serve
```

启动成功后控制台会显示：

```
App running at:
- Local:   http://localhost:8081/
```

前端运行在 http://localhost:8081，已配置代理自动转发 `/api` 请求到后端 8080 端口。

#### 8. 访问系统

浏览器打开 http://localhost:8081 即可使用。

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| frontend-admin | 8081 | 前端页面（Vue 2.7 + Element UI） |
| backend | 8080 | 后端 API（Spring Boot 2.7） |
| mysql | 3306 | MySQL 8.0 数据库 |

基础镜像均为官方多架构镜像，支持 AMD64 和 ARM64（苹果 M 系列芯片）。

## 测试账号

无需登录，所有工具直接可用。

## 题目内容

我想搭建一个在线工具平台，功能比如 英文字符大小写转换、word 文件转PDF 、加解密转换 等等 

# 环境 
- jdk 8 
- springboot 2 
- 系统环境：window 
- 前端使用 VUE2 + Element-ui 根据系统当前版本的node环境创建合适的前端工程

## 项目介绍

在线工具平台，提供常用的开发者工具集合：

- 文本工具：大小写转换（7 种模式）、Base64 编解码、URL 编解码、Hash 生成（MD5/SHA1/SHA256/SHA512）
- 文件转换：Word（.docx）转 PDF
- 加解密工具：AES 加解密、DES 加解密、MD5 摘要
- 管理后台：仪表盘、用户管理、使用日志

技术栈：

- 后端：Spring Boot 2.7 + MyBatis Plus 3.5 + MySQL 8 + JWT 认证
- 前端：Vue 2.7 + Element UI + Vue Router + Vuex + Axios
- 部署：Docker Compose 一键部署

项目结构：

```
├── backend/                # 后端 Spring Boot 项目
│   ├── src/main/java/com/toolbox/
│   │   ├── common/         # 全局异常处理、统一返回
│   │   ├── config/         # JWT、MyBatis、WebMvc 配置
│   │   ├── controller/     # 控制器层
│   │   ├── dto/            # 请求 DTO
│   │   ├── entity/         # 数据库实体
│   │   ├── mapper/         # MyBatis Mapper
│   │   └── service/        # 业务逻辑层
│   └── src/main/resources/
│       ├── application.yml # 应用配置
│       └── schema.sql      # 建表与初始数据
├── frontend-admin/         # 前端 Vue 项目
│   ├── src/
│   │   ├── api/            # API 请求封装
│   │   ├── router/         # 路由配置
│   │   ├── store/          # Vuex 状态管理
│   │   ├── styles/         # 全局样式
│   │   └── views/          # 页面组件
│   └── vue.config.js       # Vue CLI 配置
├── docs/                   # 设计文档
├── docker-compose.yml      # Docker 编排
└── README.md
```
