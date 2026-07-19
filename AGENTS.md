# 🤖 AGENTS.md — B2C 商城系统 (PC端)

## 🧬 项目指纹

- **项目名称**: B2C 商城系统（PC 端）
- **架构模式**: 前后端分离
- **后端框架**: Spring Boot 3.5.17
- **开发语言**: Java 24
- **构建工具**: Maven 3.9.x
- **数据库**: PostgreSQL 17
- **缓存**: Redis 8.8.0
- **前端框架**: Vue 3 + TypeScript
- **前端UI库**: Element Plus
- **前端构建工具**: Vite
- **运行环境**: 本地开发（不上云）
- **包结构**: `com.b2cmall`


## 💻 常用命令

### 后端 (Spring Boot)

| 命令 | 说明 |
| :--- | :--- |
| `mvn clean install` | 清理并构建项目 |
| `mvn test` | 运行全部单元测试 |
| `mvn spring-boot:run` | 本地启动后端服务 (端口 8080) |

### 前端 (Vue 3)

| 命令 | 说明 |
| :--- | :--- |
| `npm install` | 安装前端依赖 |
| `npm run dev` | 启动前端开发服务器 (端口 5173) |
| `npm run build` | 构建生产环境静态文件 |
| `npm run lint` | 代码风格检查 |

### 数据库 & 缓存 (本地 Docker)

| 命令 | 说明 |
| :--- | :--- |
| `docker run -d --name postgres17 -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=123456 -e POSTGRES_DB=mall_db -p 5432:5432 postgres:17` | 启动 PostgreSQL 17 |
| `docker run -d --name redis8 -p 6379:6379 redis:8.8.0` | 启动 Redis 8.8.0 |
| `docker stop postgres17 redis8` | 停止所有服务 |
| `docker start postgres17 redis8` | 启动所有服务 |


## 📁 目录边界

### 后端目录结构 (Spring Boot)
src/
├── main/
│ ├── java/com/b2cmall/
│ │ ├── B2cMallApplication.java # 主启动类
│ │ ├── controller/ # 控制器 (REST API)
│ │ │ ├── UserController.java
│ │ │ ├── ProductController.java
│ │ │ ├── OrderController.java
│ │ │ └── CategoryController.java
│ │ ├── service/ # 业务逻辑层
│ │ │ ├── UserService.java
│ │ │ ├── ProductService.java
│ │ │ ├── OrderService.java
│ │ │ └── impl/ # 业务实现类
│ │ │ ├── UserServiceImpl.java
│ │ │ ├── ProductServiceImpl.java
│ │ │ └── OrderServiceImpl.java
│ │ ├── mapper/ # MyBatis-Plus Mapper
│ │ │ ├── UserMapper.java
│ │ │ ├── ProductMapper.java
│ │ │ └── OrderMapper.java
│ │ ├── entity/ # 数据库实体 (DO)
│ │ │ ├── User.java
│ │ │ ├── Product.java
│ │ │ └── Order.java
│ │ ├── dto/ # 数据传输对象
│ │ │ ├── UserLoginDTO.java
│ │ │ ├── OrderCreateDTO.java
│ │ │ └── ProductQueryDTO.java
│ │ ├── vo/ # 视图对象 (返回前端)
│ │ │ ├── UserVO.java
│ │ │ ├── ProductVO.java
│ │ │ └── OrderVO.java
│ │ ├── config/ # 配置类
│ │ │ ├── WebConfig.java
│ │ │ ├── MybatisPlusConfig.java
│ │ │ └── RedisConfig.java
│ │ ├── common/ # 通用工具类、常量
│ │ │ ├── Result.java # 统一响应封装
│ │ │ ├── ResultCode.java # 响应码枚举
│ │ │ └── PageResult.java # 分页结果封装
│ │ └── security/ # Spring Security 认证配置
│ │ ├── SecurityConfig.java
│ │ ├── JwtAuthenticationFilter.java
│ │ └── JwtUtils.java
│ └── resources/
│ ├── application.yml # 主配置文件
│ ├── application-local.yml # 本地开发配置
│ └── db/
│ └── schema.sql # 数据库初始化脚本
└── test/ # 测试代码
└── java/com/b2cmall/
├── controller/
└── service/

text

### 前端目录结构 (Vue 3 + Vite)
src/
├── api/ # API 接口封装 (Axios)
│ ├── user.ts
│ ├── product.ts
│ └── order.ts
├── assets/ # 静态资源 (CSS, 图片)
│ ├── styles/
│ └── images/
├── components/ # 通用组件
│ ├── Layout.vue # 布局组件
│ ├── Header.vue
│ └── Footer.vue
├── views/ # 页面级组件
│ ├── Home.vue # 首页
│ ├── ProductList.vue # 商品列表
│ ├── ProductDetail.vue # 商品详情
│ ├── Cart.vue # 购物车
│ ├── Order.vue # 订单
│ ├── Login.vue # 登录
│ └── Register.vue # 注册
├── router/ # Vue Router 路由配置
│ └── index.ts
├── stores/ # Pinia 状态管理
│ ├── user.ts
│ └── cart.ts
├── utils/ # 工具函数
│ ├── request.ts # Axios 封装
│ └── validate.ts
├── types/ # TypeScript 类型定义
│ └── index.ts
├── App.vue # 根组件
├── main.ts # 入口文件
└── vite.config.ts # Vite 配置

text


## 📦 Maven 核心依赖版本清单

```xml
<properties>
    <java.version>24</java.version>
    <spring-boot.version>3.5.17</spring-boot.version>
    <mybatis-plus.version>3.5.16</mybatis-plus.version>
    <postgresql.version>42.7.13</postgresql.version>
    <lettuce.version>6.8.1.RELEASE</lettuce.version>
    <spring-security.version>7.1.0</spring-security.version>
    <jjwt.version>0.13.0</jjwt.version>
    <knife4j.version>4.5.0</knife4j.version>
    <mapstruct.version>1.6.3</mapstruct.version>
    <hutool.version>5.8.44</hutool.version>
</properties>
完整依赖列表

xml
<dependencies>
    <!-- Spring Boot 核心 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <version>${spring-boot.version}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
        <version>${spring-boot.version}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
        <version>${spring-boot.version}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
        <version>${spring-boot.version}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <version>${spring-boot.version}</version>
        <scope>runtime</scope>
    </dependency>

    <!-- 数据库 -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <version>${postgresql.version}</version>
    </dependency>
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        <version>${mybatis-plus.version}</version>
    </dependency>
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-generator</artifactId>
        <version>${mybatis-plus.version}</version>
        <scope>provided</scope>
    </dependency>

    <!-- Redis 客户端 -->
    <dependency>
        <groupId>io.lettuce</groupId>
        <artifactId>lettuce-core</artifactId>
        <version>${lettuce.version}</version>
    </dependency>

    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>${jjwt.version}</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>${jjwt.version}</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>${jjwt.version}</version>
        <scope>runtime</scope>
    </dependency>

    <!-- API 文档 -->
    <dependency>
        <groupId>com.github.xiaoymin</groupId>
        <artifactId>knife4j-openapi3-spring-boot-starter</artifactId>
        <version>${knife4j.version}</version>
    </dependency>

    <!-- 工具库 -->
    <dependency>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct</artifactId>
        <version>${mapstruct.version}</version>
    </dependency>
    <dependency>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct-processor</artifactId>
        <version>${mapstruct.version}</version>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>cn.hutool</groupId>
        <artifactId>hutool-all</artifactId>
        <version>${hutool.version}</version>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <scope>provided</scope>
    </dependency>

    <!-- 测试 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <version>${spring-boot.version}</version>
        <scope>test</scope>
    </dependency>
</dependencies>
🛠️ 核心配置文件

application.yml (主配置)

yaml
spring:
  profiles:
    active: local
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

server:
  port: 8080
  servlet:
    context-path: /api

# Knife4j API 文档
knife4j:
  enable: true
  setting:
    language: zh_cn

# MyBatis-Plus 全局配置
mybatis-plus:
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  configuration:
    map-underscore-to-camel-case: true
application-local.yml (本地开发配置)

yaml
spring:
  threads:
    virtual:
      enabled: true  # 启用 JDK 24 虚拟线程

  datasource:
    url: jdbc:postgresql://localhost:5432/mall_db
    username: admin
    password: 123456
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000

  data:
    redis:
      host: localhost
      port: 6379
      timeout: 5000ms
      lettuce:
        pool:
          max-active: 8
          max-idle: 4
          min-idle: 2

  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: GMT+8

logging:
  level:
    com.b2cmall: debug
    com.baomidou.mybatisplus: debug
🎨 代码规范

命名规范

类型	规范	示例
类名	UpperCamelCase	UserController, OrderServiceImpl
变量/方法	lowerCamelCase	getUserById, productList
常量	UPPER_SNAKE_CASE	MAX_LOGIN_ATTEMPTS
包名	全小写	com.b2cmall.service
分层职责

层级	包名	职责	注解
Controller	controller	接收请求，参数校验，返回 VO	@RestController, @RequestMapping
Service	service	业务逻辑处理	@Service
ServiceImpl	service.impl	业务逻辑实现	@Service
Mapper	mapper	数据库访问层	继承 BaseMapper<T>
Entity	entity	数据库表映射	@TableName, @TableId
DTO	dto	接收前端请求参数	@Data
VO	vo	返回前端数据	@Data
Controller 规范

java
@RestController
@RequestMapping("/api/user")
@Slf4j
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody UserLoginDTO dto) {
        log.info("用户登录: {}", dto.getUsername());
        UserVO vo = userService.login(dto);
        return Result.success(vo);
    }
}
统一响应格式

java
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;
    private Long timestamp;
    
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("success");
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
    
    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}
响应码定义

code	说明
200	请求成功
400	参数错误
401	未登录/Token 失效
403	无权限
404	资源不存在
500	服务器内部错误
1001	用户名或密码错误
1002	用户已存在
2001	商品库存不足
3001	订单不存在
3002	订单状态不允许操作
数据库操作规范

java
// 使用 MyBatis-Plus 的 LambdaQueryWrapper
LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(User::getUsername, username)
       .eq(User::getStatus, 1);
User user = userMapper.selectOne(wrapper);

// 分页查询
Page<Product> page = new Page<>(pageNum, pageSize);
LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
wrapper.like(StringUtils.isNotBlank(keyword), Product::getName, keyword)
       .orderByDesc(Product::getCreateTime);
Page<Product> result = productMapper.selectPage(page, wrapper);
🛑 安全红线 (硬约束)

1. 禁止修改的目录/文件

src/main/java/com/b2cmall/security/ — 认证鉴权核心代码
src/main/resources/application.yml — 基础配置，仅可读取
src/main/java/com/b2cmall/config/ — 配置类，修改前必须确认
2. 数据库操作约束

绝不允许执行 DROP TABLE、TRUNCATE 或 DROP DATABASE 语句
数据迁移 (Schema 变更) 必须先说明影响范围
所有删除操作必须使用逻辑删除 (deleted 字段)
3. 敏感信息保护

禁止在代码中写入明文密钥、密码或 Token
所有敏感配置必须通过 application-local.yml 或环境变量注入
JWT 密钥长度不少于 256 位
4. 交付前自查

必须执行 mvn test，确保所有测试通过
必须执行 npm run lint，确保前端代码无风格问题
测试失败时，立即回滚变更并报告错误日志
📋 前端 API 接口规范

Axios 封装 (utils/request.ts)

typescript
import axios from 'axios';
import { ElMessage } from 'element-plus';

const request = axios.create({
    baseURL: '/api',
    timeout: 30000,
});

request.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

request.interceptors.response.use(
    (response) => {
        const res = response.data;
        if (res.code !== 200) {
            ElMessage.error(res.msg || '请求失败');
            return Promise.reject(res);
        }
        return res;
    },
    (error) => {
        ElMessage.error(error.message || '网络错误');
        return Promise.reject(error);
    }
);
API 调用示例

typescript
// api/user.ts
import request from '@/utils/request';

export interface LoginParams {
    username: string;
    password: string;
}

export interface UserVO {
    id: number;
    username: string;
    nickname: string;
    avatar: string;
}

export const login = (params: LoginParams) => {
    return request.post<UserVO>('/user/login', params);
};
🚀 启动流程

启动 PostgreSQL: docker start postgres17
启动 Redis: docker start redis8
启动后端: mvn spring-boot:run
启动前端: npm run dev
访问地址:

商城页面: http://localhost:5173
API 文档: http://localhost:8080/api/doc.html
✅ 交付要求 (PR 模板)

每次提交代码时，需附带以下说明：

markdown
## 改动说明
- 改了哪些文件，做了什么

## Codex 参与范围
- 本次任务由 Codex 生成/辅助完成的部分

## 验证结果
- 执行了哪些测试命令，结果如何

## 未验证项与风险
- 哪些场景未覆盖，潜在风险说明