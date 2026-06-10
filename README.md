# 外卖点评平台

基于 Spring Boot 3 + MyBatis-Plus 的全栈点评 Web 应用，支持用户注册登录、评价增删改查、搜索排序分页、Redis 缓存、Docker 一键部署，提供 Thymeleaf 页面和 RESTful API 双通道。

## 技术栈

| 层级 | 技术 |
|------|------|
| 框架 | Spring Boot 3.4、Spring Security 6、Spring Data Redis |
| ORM | MyBatis-Plus 3.5 + 自定义 XML Mapper |
| 模板引擎 | Thymeleaf + thymeleaf-extras-springsecurity6 |
| 数据库 | MySQL 8.0（H2 内存库用于测试） |
| 缓存 | Redis 7（可降级为内存缓存） |
| 前端 | Vue 3 + Vite + Vue Router + Axios |
| 构建 | Maven Wrapper、Docker Compose |
| 测试 | JUnit 5 + H2 |

## 功能

- **用户系统**：注册 / 登录 / 退出，BCrypt 密码加密，Spring Security 认证授权
- **评价 CRUD**：发布、编辑、删除、查看评价，仅作者可编辑删除
- **搜索排序**：按餐厅名模糊搜索，按评分 / 时间排序
- **分页**：每页 5 条，上下页导航，显示总页数
- **缓存**：评价列表 Redis 缓存，5 分钟 TTL，写操作自动清除
- **RESTful API**：JSON 格式，供前端或第三方调用
- **Vue 3 前端**：Vite 构建，axios 请求，Vue Router 路由
- **Docker 一键启动**：MySQL + Redis + App 三服务编排

## 项目结构

```
takeway-web/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── frontend/                        # Vue 3 前端项目
│   ├── vite.config.js
│   └── src/
│       ├── App.vue
│       ├── views/
│       │   ├── HomeView.vue
│       │   └── LoginView.vue
│       ├── router/index.js
│       └── api/index.js
└── src/
    ├── main/
    │   ├── java/com/example/takeway_web/
    │   │   ├── TakewayWebApplication.java
    │   │   ├── model/
    │   │   │   ├── Review.java
    │   │   │   └── User.java
    │   │   ├── mapper/
    │   │   │   ├── ReviewMapper.java
    │   │   │   └── UserMapper.java
    │   │   ├── service/
    │   │   │   ├── ReviewService.java
    │   │   │   └── UserService.java
    │   │   ├── controller/
    │   │   │   ├── ReviewController.java    # Thymeleaf 页面
    │   │   │   ├── UserController.java      # 注册/登录页
    │   │   │   ├── ReviewApiController.java # RESTful JSON API
    │   │   │   └── UserApiController.java   # 用户状态 API
    │   │   └── config/
    │   │       ├── SecurityConfig.java      # Spring Security
    │   │       ├── MybatisPlusConfig.java   # 分页插件
    │   │       └── CacheConfig.java         # Redis 缓存
    │   └── resources/
    │       ├── application.properties
    │       ├── mapper/ReviewMapper.xml
    │       └── templates/
    │           ├── index.html
    │           ├── edit.html
    │           ├── login.html
    │           └── register.html
    └── test/
        ├── java/com/example/takeway_web/
        │   ├── service/ReviewServiceTest.java
        │   └── service/UserServiceTest.java
        └── resources/
            ├── application.properties
            └── schema.sql
```

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0
- Maven（或使用 `./mvnw`）

### 1. 创建数据库

```sql
CREATE DATABASE takeaway DEFAULT CHARSET utf8mb4;

USE takeaway;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'USER'
);

CREATE TABLE reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    restaurant_name VARCHAR(100) NOT NULL,
    score INT NOT NULL,
    content TEXT,
    user_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### 2. 配置数据库连接

编辑 `src/main/resources/application.properties`，或通过环境变量：

```bash
export DB_URL=jdbc:mysql://localhost:3306/takeaway?useSSL=false&serverTimezone=Asia/Shanghai
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

### 3. 启动

```bash
./mvnw spring-boot:run
```

访问 http://localhost:8080

### 4. 启动 Vue 前端（可选）

```bash
cd frontend
npm install
npm run dev
```

访问 http://localhost:5173（开发服务器自动代理 API 到 8080）

## Docker 一键部署

```bash
docker-compose up -d
```

自动启动 MySQL 8.0 + Redis 7 + App 三个容器，无需本地安装数据库。

## RESTful API

### 评价接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/api/reviews?keyword=&orderBy=idDesc&page=1` | 分页查询 | 否 |
| GET | `/api/reviews/{id}` | 查询单条 | 否 |
| POST | `/api/reviews` | 新增评价 | 是 |
| PUT | `/api/reviews/{id}` | 更新评价 | 是 |
| DELETE | `/api/reviews/{id}` | 删除评价 | 是 |

### 用户接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/api/user/current` | 当前登录用户 | 否 |

### 排序参数

| 值 | 说明 |
|------|------|
| `idDesc` | 最新发布（默认） |
| `scoreDesc` | 评分最高 |
| `idAsc` | 最早发布 |

## 运行测试

```bash
./mvnw test
```

14 个测试用例覆盖 Service 层核心业务，使用 H2 内存数据库不依赖 MySQL。

## 数据库表

### users

| 列 | 类型 | 说明 |
|------|------|------|
| id | INT AUTO_INCREMENT | 主键 |
| username | VARCHAR(50) UNIQUE | 用户名 |
| password | VARCHAR(255) | BCrypt 密文 |
| role | VARCHAR(20) | USER / ADMIN |

### reviews

| 列 | 类型 | 说明 |
|------|------|------|
| id | INT AUTO_INCREMENT | 主键 |
| restaurant_name | VARCHAR(100) | 餐厅名 |
| score | INT | 评分 1-5 |
| content | TEXT | 评价内容 |
| user_id | INT | 发布者 ID |
| created_at | TIMESTAMP | 发布时间 |
