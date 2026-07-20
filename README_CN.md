# 🛍 B2C 商城

基于 Spring Boot 和 Vue 3 的全栈电商平台。

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.5-blue)](https://vuejs.org)
[![Java](https://img.shields.io/badge/Java-24-orange)](https://openjdk.org/projects/jdk/24/)

## 功能概览

**普通用户**
- 浏览 6 大品类、15 个子分类的商品
- 关键词搜索 + 分类筛选
- 购物车（数量调整、删除、持久化）
- 下单（填写收货信息）
- 注册 / 登录（JWT 认证）
- 个人中心（修改昵称、手机、邮箱、密码）

**管理员**
- 仪表盘：总营收、订单统计、用户数、分类分布图
- 商品管理：增删改查
- 分类管理：父分类 + 子分类的增删改
- 订单管理：全量订单查看、状态筛选、发货操作
- 用户管理：查看所有用户、启用/停用账号

## 技术栈

| 层级 | 技术 |
|---|---|
| 后端框架 | Spring Boot 3.5.16, Java 24, Maven |
| 前端框架 | Vue 3, TypeScript, Element Plus, Vite |
| 数据库 | PostgreSQL 17 |
| 缓存 | Redis |
| 安全认证 | Spring Security + JWT (HS384) |
| ORM | MyBatis-Plus 3.5.16 |
| 状态管理 | Pinia |

## 项目结构

```
shopping mall/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/b2cmall/
│   │   ├── controller/        # REST 接口
│   │   ├── service/           # 业务逻辑层
│   │   ├── mapper/            # MyBatis-Plus 数据访问
│   │   ├── entity/            # 数据库实体
│   │   ├── dto/               # 请求参数对象
│   │   ├── vo/                # 返回视图对象
│   │   ├── config/            # Spring 配置类
│   │   ├── security/          # JWT + Spring Security
│   │   └── common/            # 通用工具（统一响应、分页等）
│   └── src/main/resources/
│       ├── application.yml
│       └── db/schema.sql
└── frontend/                   # Vue 3 前端
    └── src/
        ├── views/             # 页面组件
        │   └── admin/         # 管理后台
        ├── components/        # 公用组件（布局、导航、页脚）
        ├── router/            # 路由配置 + 权限守卫
        ├── stores/            # Pinia 状态管理
        ├── api/               # Axios 接口封装
        ├── types/             # TypeScript 类型定义
        └── utils/             # 工具函数
```

## 快速启动

### 环境要求

- Java 24
- Maven 3.9+
- Node.js 24+
- PostgreSQL 17
- Redis

```bash
# 启动 PostgreSQL 和 Redis（Homebrew）
brew services start postgresql@17
brew services start redis

# 创建数据库和用户
psql -U $(whoami) -d postgres -c "CREATE DATABASE mall_db;"
psql -U $(whoami) -d postgres -c "CREATE USER admin WITH PASSWORD '123456';"
psql -U $(whoami) -d postgres -c "GRANT ALL PRIVILEGES ON DATABASE mall_db TO admin;"

# 导入表结构和初始数据
psql -U admin -d mall_db -f backend/src/main/resources/db/schema.sql
```

### 启动后端

```bash
cd backend
mvn spring-boot:run
# 运行在 http://localhost:8080/api
```

### 启动前端

```bash
cd frontend
npm install
npm run dev
# 运行在 http://localhost:5174
```

浏览器打开 **http://localhost:5174** 即可访问。

## 默认账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | `admin` | `admin123` |
| 普通用户 | 自行注册 | - |

## API 接口

### 公开接口
| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/user/login` | 用户登录 |
| POST | `/user/register` | 用户注册 |
| GET | `/product/list` | 商品列表（分页） |
| GET | `/product/{id}` | 商品详情 |
| GET | `/category/tree` | 分类树 |

### 需登录
| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/user/current` | 当前用户信息 |
| PUT | `/profile` | 修改个人资料 |
| POST | `/order/create` | 创建订单 |
| GET | `/order/list` | 我的订单 |
| POST | `/order/{id}/cancel` | 取消订单 |

### 管理员（需 ROLE_ADMIN）
| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/admin/stats` | 仪表盘统计 |
| GET | `/admin/orders` | 全部订单 |
| POST | `/admin/orders/{id}/ship` | 发货 |
| GET/POST/PUT/DELETE | `/admin/products` | 商品增删改查 |
| GET | `/admin/users` | 用户列表 |
| PUT | `/admin/users/{id}/status` | 启用/停用用户 |
| GET/POST/PUT/DELETE | `/admin/categories` | 分类增删改查 |

## 设计规范

基于 CSS 变量的自定义设计系统：
- **品牌色**：橙系渐变 `#FF6B35 → #F7931E`
- **深色背景**：`#1A1A2E → #2D2D3F`
- **字体**：PingFang SC（中文）+ Inter（英文/数字），价格使用 DIN Alternate
- **间距**：8px 网格体系
- **圆角**：4px ~ 16px 五级圆角
- **动效**：页面切换过渡、卡片入场动画、悬停微交互、按钮按压反馈

## 许可证

MIT
