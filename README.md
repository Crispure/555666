# 酒店拼房系统

## 项目简介

酒店拼房系统是一个基于Spring Boot和Vue.js的前后端分离应用，旨在帮助用户找到合适的拼房伙伴，共享酒店房间，降低旅行成本。

### 核心功能

- **用户认证**：注册、登录、密码重置
- **酒店搜索**：根据城市、价格等条件搜索酒店
- **拼房广场**：发布拼房信息、浏览他人拼房需求
- **拼房匹配**：智能匹配拼房请求，提高成功率
- **社交认证**：支持社交账号登录，增加用户可信度
- **旅行手记**：分享旅行经验，建立个人信用背书
- **管理员后台**：管理用户、酒店、订单等信息

## 技术栈

### 后端
- **Spring Boot 3.5.11**：Java后端框架
- **MyBatis-Plus**：ORM框架，简化数据库操作
- **SQL Server**：关系型数据库
- **JWT**：无状态用户认证
- **Spring Security**：安全框架

### 前端
- **HTML5/CSS3/JavaScript**：前端基础
- **Bootstrap**：响应式UI框架
- **Axios**：HTTP客户端，用于API调用

### 其他
- **Maven**：项目构建工具
- **Spring Boot DevTools**：热更新功能
- **JUnit 5**：单元测试框架

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.6+
- SQL Server 2019+
- 现代浏览器

### 安装步骤

1. **克隆项目**

```bash
git clone [项目地址]
cd hotel-share-system
```

2. **配置数据库**

- 执行 `database/hotel_share_system.sql` 脚本创建数据库
- 修改 `src/main/resources/application.properties` 中的数据库连接信息

3. **构建项目**

```bash
mvn clean install
```

4. **启动应用**

```bash
mvn spring-boot:run
```

5. **访问应用**

- 前端：`http://localhost:8082/hotel-share`
- API接口：`http://localhost:8082/hotel-share/api`

## 项目结构

```
hotel-share-system/
├── database/              # 数据库相关文件
│   ├── hotel_share_system.sql  # 数据库初始化脚本
│   └── README.md          # 数据库配置指南
├── src/
│   ├── main/
│   │   ├── java/com/hotelshare/  # Java源代码
│   │   │   ├── common/     # 通用组件
│   │   │   ├── config/     # 配置类
│   │   │   ├── controller/ # 控制器
│   │   │   ├── dto/        # 数据传输对象
│   │   │   ├── entity/     # 实体类
│   │   │   ├── interceptor/ # 拦截器
│   │   │   ├── mapper/     # 数据访问层
│   │   │   ├── service/    # 服务层
│   │   │   ├── util/       # 工具类
│   │   │   └── HotelShareSystemApplication.java # 应用入口
│   │   ├── resources/      # 资源文件
│   │   │   ├── static/     # 静态资源
│   │   │   └── application.properties # 应用配置
│   └── test/               # 测试代码
├── pom.xml                 # Maven配置文件
└── README.md               # 项目文档
```

## API文档

### 认证相关

- **POST /api/user/register**：用户注册
- **POST /api/user/login**：用户登录
- **POST /api/user/reset-password**：重置密码
- **GET /api/user/info**：获取用户信息
- **PUT /api/user/info**：更新用户信息
- **PUT /api/user/password**：修改密码

### 酒店相关

- **GET /api/hotel/list**：获取酒店列表
- **GET /api/hotel/{id}**：获取酒店详情
- **GET /api/room/list**：获取房间列表
- **GET /api/room/{id}**：获取房间详情

### 拼房相关

- **GET /api/post/list**：获取拼房广场帖子列表
- **POST /api/post**：发布拼房帖子
- **GET /api/post/{id}**：获取帖子详情
- **POST /api/post/{id}/comments**：发表评论
- **GET /api/request/list**：获取拼房请求列表
- **POST /api/request**：发布拼房请求
- **POST /api/match**：创建拼房匹配

### 社交相关

- **POST /api/social/auth**：社交账号认证
- **GET /api/user/tags**：获取用户标签
- **POST /api/user/tags**：更新用户标签
- **GET /api/note/list**：获取旅行手记列表
- **POST /api/note**：发布旅行手记

### 订单相关

- **POST /api/order**：创建订单
- **GET /api/order/list**：获取订单列表
- **GET /api/order/{id}**：获取订单详情
- **PUT /api/order/{id}/status**：更新订单状态

### 管理员相关

- **GET /api/admin/user/list**：获取用户列表
- **GET /api/admin/hotel/list**：获取酒店列表
- **POST /api/admin/hotel**：添加酒店
- **PUT /api/admin/hotel/{id}**：更新酒店信息
- **DELETE /api/admin/hotel/{id}**：删除酒店

## 安全措施

- **JWT认证**：无状态用户认证，提高系统安全性
- **密码加密**：使用BCrypt算法加密存储密码
- **XSS防护**：前端使用createElement和textContent防止XSS攻击
- **SQL注入防护**：使用MyBatis-Plus的参数化查询防止SQL注入
- **CORS配置**：合理配置跨域资源共享，提高安全性
- **权限控制**：基于角色的访问控制，保护敏感操作

## 测试

项目包含以下测试：

- **JwtUtilTest**：测试JWT工具类的功能
- **UserServiceImplTest**：测试用户服务的核心功能
- **UserControllerTest**：测试用户控制器的API接口

运行测试：

```bash
mvn test
```

## 热更新

项目已配置Spring Boot DevTools，支持热更新功能：

1. 当修改Java代码时，应用会自动重启
2. 当修改静态资源时，浏览器会自动刷新

## 部署

### 生产环境部署

1. **构建生产包**

```bash
mvn clean package -DskipTests
```

2. **运行应用**

```bash
java -jar target/hotel-share-system-1.0-SNAPSHOT.jar
```

### 容器化部署

可以使用Docker容器化部署：

```dockerfile
FROM openjdk:21-jdk
COPY target/hotel-share-system-1.0-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 故障排除

### 常见问题

1. **端口占用**：如果端口8082被占用，修改`application.properties`中的`server.port`配置

2. **数据库连接失败**：检查数据库连接信息是否正确，确保SQL Server服务正在运行

3. **JWT验证失败**：检查JWT密钥是否一致，确保token未过期

4. **前端请求失败**：检查API地址是否正确，确保CORS配置正确

## 开发规范

### 代码规范

- 遵循Java编码规范，使用驼峰命名法
- 方法和变量名应具有描述性
- 类和方法应添加适当的注释
- 代码应简洁明了，避免冗余

### 提交规范

- 提交信息应清晰描述变更内容
- 大的功能变更应拆分为多个小的提交
- 提交前应运行测试，确保代码质量

## 联系方式

如有问题，请联系开发团队。

---

**版本**：1.0.0
**更新日期**：2026-03-12