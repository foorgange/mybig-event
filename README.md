# mybig-event

> 基于 Spring Boot 3 的内容管理后端，提供用户、文章、分类和阿里云 OSS 文件上传接口。

[![Version](https://img.shields.io/badge/version-1.0--SNAPSHOT-2563eb?style=flat-square&labelColor=555)](pom.xml)
[![Java](https://img.shields.io/badge/Java-17-007396?style=flat-square&labelColor=555)](pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.3-6DB33F?style=flat-square&labelColor=555)](pom.xml)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=flat-square&labelColor=555)](pom.xml)
[![Redis](https://img.shields.io/badge/Redis-Cache-DC382D?style=flat-square&labelColor=555)](src/main/resources/application.yml)
[![Aliyun OSS](https://img.shields.io/badge/Aliyun-OSS-FF6A00?style=flat-square&labelColor=555)](src/main/java/itheima/utils/AliOssUtil.java)

**快速入口**：[核心功能](#核心功能) · [快速开始](#快速开始) · [配置](#配置) · [API 示例](#api-示例) · [许可证](#许可证)

## 项目简介

mybig-event 是一个基于 Spring Boot 3.1.3 的 Maven 后端项目，集成 MyBatis、MySQL、Redis、JWT 和阿里云 OSS，实现用户、文章、分类及文件上传功能。

当前仓库只包含后端代码。用户登录使用 JWT，并将 Token 写入 Redis；文章和分类通过 MyBatis 访问 MySQL；文件上传工具从环境变量读取 OSS 凭证。

## 核心功能

| 能力 | 说明 |
|---|---|
| 用户管理 | 注册、登录、个人信息查询与修改、头像更新和密码修改 |
| 文章管理 | 发布文章、当前用户文章分页、按分类和状态筛选 |
| 分类管理 | 分类新增、列表、详情、修改和删除，并执行参数校验 |
| 文件上传 | 将文件上传到阿里云 OSS 并返回访问 URL |
| 自动化构建 | GitHub Actions 在 `master` 推送和 Pull Request 时执行 Maven 构建与测试 |

## 技术栈

| 类别 | 技术 |
|---|---|
| 核心框架 | Spring Boot 3.1.3、Spring MVC |
| 数据访问 | MyBatis 3.0.0、PageHelper 1.4.7 |
| 数据库 | MySQL 8，Connector/J 8.0.33 |
| 缓存 | Redis |
| 认证授权 | JWT（java-jwt 4.4.0） |
| 文件存储 | 阿里云 OSS 3.15.1 |
| 参数校验 | Spring Boot Starter Validation |
| 构建工具 | Maven、JDK 17 |

## 快速开始

### 环境要求

| 项目 | 要求 |
|---|---|
| JDK | Java 17 |
| 构建工具 | Maven 3.6+ |
| 数据库 | MySQL 8 |
| 缓存 | Redis |
| 文件存储 | 阿里云 OSS Bucket，仅在上传功能使用时需要 |

### 启动步骤

1. 克隆仓库并进入项目目录。

   ```bash
   git clone https://github.com/foorgange/mybig-event.git
   cd mybig-event
   ```

2. 创建数据库 `big_event`，并根据实体类和 MyBatis Mapper 建立表结构。当前仓库未包含 SQL 初始化脚本。

3. 配置 MySQL、Redis 和 OSS 环境变量，详见[配置](#配置)。

4. 构建并运行项目。

   ```bash
   mvn clean package
   java -jar target/mybig-event-1.0-SNAPSHOT.jar
   ```

   默认服务地址为 `http://localhost:9090`。

## 配置

数据库、Redis 和 OSS 配置通过环境变量注入。`application.yml` 只保留本地默认值，OSS AccessKey 不提供默认值。

| 环境变量 | 说明 | 默认值 |
|---|---|---|
| `MYSQL_URL` | MySQL 连接串 | `jdbc:mysql://localhost:3306/big_event` |
| `MYSQL_USERNAME` | 数据库用户名 | `root` |
| `MYSQL_PASSWORD` | 数据库密码 | 空 |
| `REDIS_HOST` | Redis 主机 | `localhost` |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | Redis 密码 | 空 |
| `OSS_ENDPOINT` | OSS 地域节点 | `https://oss-cn-beijing.aliyuncs.com` |
| `OSS_ACCESS_KEY_ID` | OSS AccessKeyId | 无，上传时必填 |
| `OSS_ACCESS_KEY_SECRET` | OSS AccessKeySecret | 无，上传时必填 |
| `OSS_BUCKET` | OSS Bucket 名称 | `big-event` |

本地启动前可设置变量，例如：

```bash
export MYSQL_PASSWORD='<your-database-password>'
export OSS_ACCESS_KEY_ID='<your-access-key-id>'
export OSS_ACCESS_KEY_SECRET='<your-access-key-secret>'
export OSS_BUCKET='<your-bucket-name>'
```

不要把真实 AccessKey、数据库密码或 Token 提交到仓库。

## API 示例

以下路径相对于服务根地址。

### 注册用户

```http
POST /user/register
Content-Type: application/x-www-form-urlencoded

username=testuser&password=testpass123
```

用户名和密码当前要求为 5 到 16 个非空白字符。

### 用户登录

```http
POST /user/login
Content-Type: application/x-www-form-urlencoded

username=testuser&password=testpass123
```

登录成功后，从返回结果中取得 Token。后续请求在 `Authorization` 请求头中直接携带 Token，不添加 `Bearer` 前缀。

### 发布文章

```http
POST /article
Content-Type: application/json
Authorization: <your-token>

{
  "title": "测试文章",
  "content": "这是一篇测试文章",
  "coverImg": "https://example.com/img.jpg",
  "state": "已发布",
  "categoryId": 1
}
```

文章状态支持“已发布”和“草稿”。列表接口 `GET /article` 支持 `pageNum`、`pageSize`、`categoryId` 和 `state` 参数，当前只返回登录用户自己的文章。

## 开发与安全说明

- GitHub Actions 工作流位于 `.github/workflows/maven.yml`，使用 JDK 17 执行 `mvn package`。
- 当前密码使用 MD5 存储，仅适合学习演示，不应直接用于生产环境。
- JWT 签名密钥目前写在 `JwtUtil` 源码中，公开部署前应改为外部配置并轮换密钥。
- OSS 凭证通过环境变量读取；上传失败时应注意工具类当前会记录异常并返回 URL 字符串，调用方需要结合返回值判断结果。

## 许可证

仓库未附带 LICENSE 文件，开源授权不明确；再分发或商业使用前请确认授权。
