# 智能博客系统 (Smart Blog)

## 技术栈
- **前端**: Vue 3 + Vue Router + Axios + Element Plus
- **后端**: Spring Boot 3 + Spring Security + JWT + MyBatis-Plus
- **数据库**: MySQL 8 + Redis 7
- **部署**: Docker + Docker Compose + Nginx + GitHub Actions

## 系统架构

```
┌─────────────────────────────────────────────────┐
│                    Nginx (80/443)                │
│           反向代理 + SSL + 静态资源              │
└──────┬──────────────────────────┬───────────────┘
       │ /api/*                   │ /*
       ▼                          ▼
┌──────────────┐          ┌──────────────┐
│ Spring Boot  │          │  Vue 前端    │
│   :8080      │          │  Nginx 静态  │
│              │          │  (容器内)    │
└──┬───────┬───┘          └──────────────┘
   │       │
   ▼       ▼
┌──────┐ ┌──────┐
│MySQL │ │Redis │
│:3306 │ │:6379 │
└──────┘ └──────┘
```

## 功能模块

| 模块 | 功能 |
|------|------|
| 用户认证 | 注册、登录、JWT Token 鉴权 |
| 博客管理 | 文章的增删改查、草稿/发布 |
| 内容检索 | 关键字搜索、分类/标签筛选 |
| 评论互动 | 文章评论、回复、审核 |
| 缓存优化 | Redis 缓存热点文章列表、文章详情 |

## 项目结构

```
smart-blog/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/smartblog/
│   │   ├── config/            # 配置类 (Security, Redis, CORS)
│   │   ├── controller/        # REST 控制器
│   │   ├── entity/            # 实体类
│   │   ├── dto/               # 数据传输对象
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── service/           # 业务逻辑层
│   │   │   └── impl/          # 业务逻辑实现
│   │   ├── security/          # JWT 过滤器、工具类
│   │   └── common/            # 统一响应、异常处理
│   ├── src/main/resources/
│   │   ├── application.yml    # 主配置
│   │   └── db/migration/      # 数据库初始化 SQL
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                   # Vue 3 前端
│   ├── src/
│   │   ├── api/               # API 请求封装
│   │   ├── views/             # 页面组件
│   │   ├── router/            # 路由配置
│   │   ├── store/             # Pinia 状态管理
│   │   └── utils/             # 工具函数
│   ├── Dockerfile
│   └── package.json
├── nginx/                      # Nginx 配置
│   └── nginx.conf
├── docker-compose.yml          # 多服务编排
└── .github/workflows/          # CI/CD
    └── deploy.yml
```

## API 设计

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /api/auth/register | 用户注册 | 无 |
| POST | /api/auth/login | 用户登录 | 无 |
| GET | /api/articles | 文章列表(分页) | 无 |
| GET | /api/articles/{id} | 文章详情 | 无 |
| POST | /api/articles | 创建文章 | 是 |
| PUT | /api/articles/{id} | 更新文章 | 是 |
| DELETE | /api/articles/{id} | 删除文章 | 是 |
| GET | /api/articles/search?q= | 文章搜索 | 无 |
| GET | /api/articles/{id}/comments | 获取评论 | 无 |
| POST | /api/articles/{id}/comments | 发表评论 | 是 |

## 数据库表设计

### users
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 用户ID |
| username | VARCHAR(50) UNIQUE | 用户名 |
| password | VARCHAR(255) | BCrypt加密密码 |
| email | VARCHAR(100) | 邮箱 |
| avatar | VARCHAR(255) | 头像URL |
| created_at | DATETIME | 注册时间 |

### articles
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 文章ID |
| title | VARCHAR(200) | 标题 |
| content | LONGTEXT | 内容(Markdown) |
| summary | VARCHAR(500) | 摘要 |
| category | VARCHAR(50) | 分类 |
| tags | VARCHAR(255) | 标签(JSON数组) |
| status | TINYINT | 0草稿 1发布 |
| user_id | BIGINT FK | 作者ID |
| view_count | INT | 浏览量 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### comments
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 评论ID |
| content | TEXT | 评论内容 |
| user_id | BIGINT FK | 评论者ID |
| article_id | BIGINT FK | 文章ID |
| parent_id | BIGINT | 父评论ID(回复) |
| created_at | DATETIME | 评论时间 |
