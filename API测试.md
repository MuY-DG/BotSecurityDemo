# Bot Security Demo API 测试指南

## 系统已成功启动! 🎉

- **后端服务**: http://localhost:8080
- **Swagger文档**: http://localhost:8080/swagger-ui.html
- **默认管理员**: admin / admin123
- **默认用户**: user / user123

---

## 快速测试步骤

### 1. 登录获取Token

**请求:**
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**响应示例:**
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
      "email": "admin@example.com",
      "roles": ["ROLE_ADMIN"],
      "permissions": [...]
    }
  },
  "timestamp": 1698480000000
}
```

### 2. 使用Token访问用户列表

**请求:**
```bash
GET http://localhost:8080/api/users?pageNum=1&pageSize=10
Authorization: Bearer {从登录响应中获取的token}
```

### 3. 查看Swagger文档

打开浏览器访问: http://localhost:8080/swagger-ui.html

在Swagger界面中:
1. 点击右上角的 **Authorize** 按钮
2. 输入: `Bearer {你的token}`
3. 点击 **Authorize**
4. 现在可以直接在Swagger中测试所有API

---

## 可用的API接口

### 认证管理 (无需Token)
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出
- `POST /api/auth/refresh` - 刷新Token

### 用户管理 (需要Token)
- `GET /api/users` - 分页查询用户列表
- `GET /api/users/{id}` - 查询用户详情
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户
- `POST /api/users/{id}/roles` - 分配用户角色
- `GET /api/users/{id}/roles` - 获取用户角色
- `GET /api/users/{id}/permissions` - 获取用户权限

### 角色管理 (需要Token)
- `GET /api/roles` - 分页查询角色列表
- `GET /api/roles/all` - 查询所有角色
- `GET /api/roles/{id}` - 查询角色详情
- `POST /api/roles` - 创建角色
- `PUT /api/roles/{id}` - 更新角色
- `DELETE /api/roles/{id}` - 删除角色
- `POST /api/roles/{id}/permissions` - 分配角色权限
- `GET /api/roles/{id}/permissions` - 获取角色权限

### 权限管理 (需要Token)
- `GET /api/permissions` - 分页查询权限列表
- `GET /api/permissions/all` - 查询所有权限
- `GET /api/permissions/tree` - 查询权限树
- `GET /api/permissions/{id}` - 查询权限详情
- `POST /api/permissions` - 创建权限
- `PUT /api/permissions/{id}` - 更新权限
- `DELETE /api/permissions/{id}` - 删除权限

---

## 使用Postman测试

### 1. 导入环境变量

创建一个Postman环境,添加以下变量:
- `base_url`: http://localhost:8080
- `token`: (登录后自动设置)

### 2. 设置自动Token

在登录请求的 **Tests** 标签中添加:
```javascript
var jsonData = pm.response.json();
if (jsonData.code === 200) {
    pm.environment.set("token", jsonData.data.token);
}
```

### 3. 使用Token

在需要认证的请求的 **Authorization** 标签中:
- Type: Bearer Token
- Token: `{{token}}`

---

## 权限说明

### 超级管理员 (admin)
- ✅ 拥有所有权限
- ✅ 可以管理用户、角色、权限
- ✅ 可以执行所有CRUD操作

### 普通用户 (user)
- ✅ 只有查询权限
- ❌ 无法创建、更新、删除数据

---

## 常见问题

### Q: 如何创建新用户?

**A:** 使用管理员账号登录后:
```bash
POST http://localhost:8080/api/users
Authorization: Bearer {admin_token}
Content-Type: application/json

{
  "username": "newuser",
  "password": "password123",
  "nickname": "新用户",
  "email": "newuser@example.com",
  "status": 1,
  "roleIds": [2]
}
```

### Q: 如何分配角色?

**A:** 使用管理员账号:
```bash
POST http://localhost:8080/api/users/2/roles
Authorization: Bearer {admin_token}
Content-Type: application/json

[1, 2]
```

### Q: Token过期怎么办?

**A:** 可以使用刷新接口:
```bash
POST http://localhost:8080/api/auth/refresh
Authorization: Bearer {old_token}
```

或者重新登录获取新Token。

---

## 数据库信息

- **数据库名**: bot_security
- **用户名**: root
- **密码**: 123456
- **端口**: 3306

可以使用MySQL客户端或Navicat等工具连接查看数据。

---

## 项目特点

✅ **JWT认证** - 无状态Token认证
✅ **RBAC权限模型** - 用户-角色-权限三层结构
✅ **MyBatis-Plus** - 高效的ORM框架
✅ **Spring Security** - 企业级安全框架
✅ **Swagger文档** - 完整的API文档
✅ **逻辑删除** - 数据安全可恢复
✅ **全局异常处理** - 统一错误响应
✅ **自动填充** - 创建和更新时间自动管理

---

## 下一步建议

1. 🌐 **开发前端页面** - 使用Vue/React开发管理界面
2. 📝 **添加操作日志** - 记录用户的重要操作
3. 🔐 **数据权限** - 实现部门、组织等数据隔离
4. 📋 **菜单管理** - 动态菜单权限控制
5. 💾 **Redis缓存** - 提升系统性能
6. 📧 **邮件通知** - 用户注册、密码重置等功能

祝您使用愉快! 🎉
