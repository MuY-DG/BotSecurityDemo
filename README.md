# Bot Security Demo - 权限后台成员管理系统

## 项目简介

这是一个基于 Spring Boot + Spring Security + JWT + MyBatis-Plus 的权限后台成员管理系统。

### 主要功能

✅ **用户管理** - 用户的增删改查、状态管理
✅ **角色管理** - 角色的增删改查、权限分配
✅ **权限管理** - 权限的增删改查、树形结构
✅ **JWT认证** - 基于Token的无状态认证
✅ **权限控制** - 细粒度的接口权限控制
✅ **Swagger文档** - 完整的API接口文档

### 技术栈

- **Spring Boot 3.5.7** - 基础框架
- **Spring Security** - 安全框架
- **JWT (java-jwt 4.5.0)** - Token认证
- **MyBatis-Plus 3.5.14** - ORM框架
- **MySQL 8.0+** - 数据库
- **SpringDoc (OpenAPI 3.0)** - API文档
- **Lombok** - 简化代码

## 快速开始

### 1. 数据库配置

#### 创建数据库并初始化数据

```bash
# 使用MySQL客户端或工具执行SQL文件
mysql -u root -p123456 < sql/init.sql
```

或者手动执行 `sql/init.sql` 文件中的SQL语句。

### 2. 配置文件

数据库配置在 `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/bot_security
    username: root
    password: 123456
```

### 3. 运行项目

#### 使用Maven命令:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

#### 或使用IDE:

直接运行 `BotSecurityDemoApplication.java`

### 4. 访问系统

- **后端接口**: http://localhost:8080
- **Swagger文档**: http://localhost:8080/swagger-ui.html

## 默认账号

系统初始化了两个测试账号:

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | 超级管理员 | 拥有所有权限 |
| user | user123 | 普通用户 | 只有查询权限 |

## API使用示例

### 1. 登录获取Token

```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

响应:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJ0eXAiOiJKV1QiLCJhbGc...",
    "tokenType": "Bearer",
    "userInfo": {
      "id": 1,
      "username": "admin",
      "nickname": "系统管理员",
      "roles": ["ROLE_ADMIN"],
      "permissions": [...]
    }
  }
}
```

### 2. 使用Token访问受保护的接口

在请求头中添加:
```
Authorization: Bearer {token}
```

示例:
```bash
GET http://localhost:8080/api/users?pageNum=1&pageSize=10
Authorization: Bearer eyJ0eXAiOiJKV1QiLCJhbGc...
```

## 核心接口说明

### 认证接口

- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出
- `POST /api/auth/refresh` - 刷新Token

### 用户管理

- `GET /api/users` - 分页查询用户列表
- `GET /api/users/{id}` - 查询用户详情
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户
- `POST /api/users/{id}/roles` - 分配用户角色
- `GET /api/users/{id}/roles` - 获取用户角色
- `GET /api/users/{id}/permissions` - 获取用户权限

### 角色管理

- `GET /api/roles` - 分页查询角色列表
- `GET /api/roles/all` - 查询所有角色
- `GET /api/roles/{id}` - 查询角色详情
- `POST /api/roles` - 创建角色
- `PUT /api/roles/{id}` - 更新角色
- `DELETE /api/roles/{id}` - 删除角色
- `POST /api/roles/{id}/permissions` - 分配角色权限
- `GET /api/roles/{id}/permissions` - 获取角色权限

### 权限管理

- `GET /api/permissions` - 分页查询权限列表
- `GET /api/permissions/all` - 查询所有权限
- `GET /api/permissions/tree` - 查询权限树
- `GET /api/permissions/{id}` - 查询权限详情
- `POST /api/permissions` - 创建权限
- `PUT /api/permissions/{id}` - 更新权限
- `DELETE /api/permissions/{id}` - 删除权限

## 数据库设计

### 核心表结构

1. **sys_user** - 用户表
2. **sys_role** - 角色表
3. **sys_permission** - 权限表
4. **sys_user_role** - 用户角色关联表
5. **sys_role_permission** - 角色权限关联表

### 权限模型

采用 **RBAC (基于角色的访问控制)** 模型:

```
用户(User) -> 角色(Role) -> 权限(Permission)
```

## 权限控制

### 权限编码规范

权限编码采用三段式命名:

```
模块:资源:操作
```

示例:
- `system:user:query` - 用户查询
- `system:user:add` - 用户新增
- `system:role:edit` - 角色编辑
- `system:permission:delete` - 权限删除

### 接口权限控制

使用 `@PreAuthorize` 注解进行权限控制:

```java
@PreAuthorize("hasAuthority('system:user:query')")
public Result<UserVO> getUserDetail(@PathVariable Long id) {
    // ...
}
```

## 项目结构

```
src/main/java/com/muybaby/botsecuritydemo/
├── config/              # 配置类
│   ├── MybatisPlusConfig.java
│   └── SecurityConfig.java
├── controller/          # 控制器层
│   ├── AuthController.java
│   ├── UserController.java
│   ├── RoleController.java
│   └── PermissionController.java
├── dto/                 # 数据传输对象
├── entity/              # 实体类
├── mapper/              # Mapper接口
├── security/            # 安全相关
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   ├── JwtAuthenticationEntryPoint.java
│   └── JwtAccessDeniedHandler.java
├── service/             # 服务层
│   └── impl/           # 服务实现
├── util/               # 工具类
│   └── JwtUtil.java
├── vo/                 # 视图对象
├── common/             # 通用类
│   └── Result.java
└── exception/          # 异常处理
    └── GlobalExceptionHandler.java
```

## 开发建议

1. **密码加密**: 使用 BCrypt 算法加密存储
2. **Token管理**: JWT默认有效期24小时,可通过配置调整
3. **权限粒度**: 建议按功能模块划分权限,保持合理粒度
4. **日志记录**: 重要操作建议添加审计日志
5. **参数校验**: 建议添加 `@Valid` 注解进行参数校验

## 待扩展功能

- [ ] 用户头像上传
- [ ] 操作日志记录
- [ ] 数据权限控制
- [ ] 菜单管理功能
- [ ] 部门组织架构
- [ ] 在线用户管理
- [ ] Redis缓存集成
- [ ] 验证码功能

## 联系方式

- 作者: MuyBaby
- 邮箱: admin@example.com

## 许可证

MIT License
