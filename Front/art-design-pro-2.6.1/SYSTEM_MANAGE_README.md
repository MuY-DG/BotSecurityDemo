# Bot Security Demo 前端系统管理模块

本项目基于 **art-design-pro** 开源框架,实现了完整的权限后台管理系统。

## 📁 项目结构

```
src/
├── api/
│   ├── auth.ts                      # 认证相关接口
│   └── system-manage.ts             # 系统管理接口(用户/角色/权限)
├── typings/
│   └── api.d.ts                     # API 类型定义
├── views/
│   └── system/
│       ├── user/
│       │   ├── user-manage.vue      # 用户管理页面
│       │   └── modules/
│       │       └── user-form-dialog.vue  # 用户表单对话框
│       ├── role/
│       │   ├── role-manage.vue      # 角色管理页面
│       │   └── modules/
│       │       └── role-form-dialog.vue  # 角色表单对话框
│       └── menu/
│           ├── permission-manage.vue     # 权限管理页面
│           └── modules/
│               └── permission-form-dialog.vue # 权限表单对话框
```

## 🚀 功能特性

### 1. 用户管理 (`/system/user/user-manage`)

- ✅ 用户列表展示(支持分页)
- ✅ 关键字搜索(用户名/昵称/邮箱/手机号)
- ✅ 新增用户
- ✅ 编辑用户信息
- ✅ 删除用户(单个/批量)
- ✅ 分配用户角色
- ✅ 用户状态管理(启用/禁用)
- ✅ 查看用户权限

### 2. 角色管理 (`/system/role/role-manage`)

- ✅ 角色列表展示(支持分页)
- ✅ 关键字搜索(角色名称/角色编码)
- ✅ 新增角色
- ✅ 编辑角色信息
- ✅ 删除角色(单个/批量)
- ✅ 分配角色权限(树形选择)
- ✅ 角色状态管理(启用/禁用)

### 3. 权限管理 (`/system/menu/permission-manage`)

- ✅ 权限树形展示
- ✅ 关键字搜索(权限名称/权限编码)
- ✅ 新增权限
- ✅ 编辑权限信息
- ✅ 删除权限
- ✅ 权限类型管理(菜单/按钮/接口)
- ✅ 权限层级管理(父子关系)
- ✅ 权限状态管理(启用/禁用)
- ✅ 展开/折叠树形结构

## 📝 API 接口映射

### 认证相关

| 接口路径 | 方法 | 功能 | 前端函数 |
|---------|------|------|---------|
| `/api/auth/login` | POST | 用户登录 | `fetchLogin` |
| `/api/auth/logout` | POST | 用户登出 | `fetchLogout` |
| `/api/auth/refresh` | POST | 刷新Token | `fetchRefreshToken` |

### 用户管理

| 接口路径 | 方法 | 功能 | 前端函数 |
|---------|------|------|---------|
| `/api/users` | GET | 分页查询用户 | `fetchGetUserPage` |
| `/api/users` | POST | 创建用户 | `fetchCreateUser` |
| `/api/users/{id}` | GET | 查询用户详情 | `fetchGetUserDetail` |
| `/api/users/{id}` | PUT | 更新用户 | `fetchUpdateUser` |
| `/api/users/{id}` | DELETE | 删除用户 | `fetchDeleteUser` |
| `/api/users/{id}/roles` | GET | 获取用户角色 | `fetchGetUserRoles` |
| `/api/users/{id}/roles` | POST | 分配用户角色 | `fetchAssignUserRoles` |
| `/api/users/{id}/permissions` | GET | 获取用户权限 | `fetchGetUserPermissions` |

### 角色管理

| 接口路径 | 方法 | 功能 | 前端函数 |
|---------|------|------|---------|
| `/api/roles` | GET | 分页查询角色 | `fetchGetRolePage` |
| `/api/roles/all` | GET | 查询所有角色 | `fetchGetAllRoles` |
| `/api/roles` | POST | 创建角色 | `fetchCreateRole` |
| `/api/roles/{id}` | GET | 查询角色详情 | `fetchGetRoleDetail` |
| `/api/roles/{id}` | PUT | 更新角色 | `fetchUpdateRole` |
| `/api/roles/{id}` | DELETE | 删除角色 | `fetchDeleteRole` |
| `/api/roles/{id}/permissions` | GET | 获取角色权限 | `fetchGetRolePermissions` |
| `/api/roles/{id}/permissions` | POST | 分配角色权限 | `fetchAssignRolePermissions` |

### 权限管理

| 接口路径 | 方法 | 功能 | 前端函数 |
|---------|------|------|---------|
| `/api/permissions` | GET | 分页查询权限 | `fetchGetPermissionPage` |
| `/api/permissions/all` | GET | 查询所有权限 | `fetchGetAllPermissions` |
| `/api/permissions/tree` | GET | 查询权限树 | `fetchGetPermissionTree` |
| `/api/permissions` | POST | 创建权限 | `fetchCreatePermission` |
| `/api/permissions/{id}` | GET | 查询权限详情 | `fetchGetPermissionDetail` |
| `/api/permissions/{id}` | PUT | 更新权限 | `fetchUpdatePermission` |
| `/api/permissions/{id}` | DELETE | 删除权限 | `fetchDeletePermission` |

## 🔧 使用说明

### 1. 环境配置

确保 `.env` 文件中配置了正确的后端 API 地址:

```env
VITE_API_URL=http://localhost:8080
VITE_WITH_CREDENTIALS=true
```

### 2. 安装依赖

```bash
pnpm install
```

### 3. 启动开发服务器

```bash
pnpm dev
```

### 4. 访问页面

- 用户管理: `http://localhost:5173/system/user/user-manage`
- 角色管理: `http://localhost:5173/system/role/role-manage`
- 权限管理: `http://localhost:5173/system/menu/permission-manage`

## 📊 数据结构

### UserVO (用户视图对象)

```typescript
interface UserVO {
  id: number
  username: string
  nickname?: string
  email?: string
  phone?: string
  avatar?: string
  status: number  // 0=禁用, 1=正常
  roles?: RoleVO[]
  permissions?: string[]
  createTime?: string
  updateTime?: string
}
```

### RoleVO (角色视图对象)

```typescript
interface RoleVO {
  id: number
  roleName: string
  roleCode: string
  description?: string
  status: number  // 0=禁用, 1=正常
  createTime?: string
  updateTime?: string
}
```

### PermissionVO (权限视图对象)

```typescript
interface PermissionVO {
  id: number
  permissionName: string
  permissionCode: string
  resourceType?: string  // menu=菜单, button=按钮, api=接口
  url?: string
  method?: string  // GET, POST, PUT, DELETE
  parentId?: number
  sortOrder?: number
  icon?: string
  description?: string
  status: number  // 0=禁用, 1=正常
  createTime?: string
  updateTime?: string
  children?: PermissionVO[]
}
```

## 🎨 UI 组件

项目使用了以下主要 UI 组件:

- **Element Plus**: Vue 3 UI 组件库
- **ArtTable**: 自定义高级表格组件
- **ArtTableHeader**: 表格头部组件
- **ArtButtonTable**: 表格操作按钮组件

## 🔐 权限控制

系统支持三种权限资源类型:

1. **菜单 (menu)**: 页面级权限
2. **按钮 (button)**: 页面内按钮权限
3. **接口 (api)**: API 接口权限

## 📦 状态管理

使用 Pinia 进行状态管理:

- 用户信息存储
- Token 管理
- 权限数据缓存

## ⚠️ 注意事项

1. **TypeScript 编译警告**: 当前 `element-plus` 的导入可能会有类型检查警告,这是由于类型定义文件的问题,不影响实际运行。

2. **分页参数**: 后端使用 `pageNum` 和 `pageSize`,前端使用 `current` 和 `size`,已在配置中进行映射。

3. **Token 存储**: Token 存储在 localStorage 中,并在每个请求的 Header 中自动添加。

4. **错误处理**: 所有 API 调用都包含了错误处理,会自动显示错误消息。

5. **表单验证**: 所有表单都包含了客户端验证规则。

## 🛠️ 自定义配置

### 修改分页默认值

在 `user-manage.vue` / `role-manage.vue` 中修改:

```typescript
const searchParams = ref({
  keyword: '',
  pageNum: 1,
  pageSize: 20  // 修改每页显示数量
})
```

### 添加自定义表格列

在 `columnsFactory` 中添加新列:

```typescript
{
  prop: 'yourField',
  label: '你的字段',
  minWidth: 120,
  formatter: (row) => {
    // 自定义渲染逻辑
    return row.yourField
  }
}
```

## 📞 技术支持

如有问题,请联系:
- Email: admin@example.com
- 项目: art-design-pro

## 📄 许可证

本项目基于 art-design-pro 框架开发,遵循其开源协议。
