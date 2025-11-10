# 🚀 快速启动指南

## 创建的文件清单

### 1. API 接口文件
- ✅ `src/api/auth.ts` - 认证接口(登录/登出/刷新Token)
- ✅ `src/api/system-manage.ts` - 系统管理接口(用户/角色/权限 CRUD)

### 2. 类型定义文件
- ✅ `src/typings/api.d.ts` - API 类型定义(已更新)

### 3. 用户管理模块
- ✅ `src/views/system/user/user-manage.vue` - 用户管理主页面
- ✅ `src/views/system/user/modules/user-form-dialog.vue` - 用户表单对话框

### 4. 角色管理模块
- ✅ `src/views/system/role/role-manage.vue` - 角色管理主页面
- ✅ `src/views/system/role/modules/role-form-dialog.vue` - 角色表单对话框

### 5. 权限管理模块
- ✅ `src/views/system/menu/permission-manage.vue` - 权限管理主页面
- ✅ `src/views/system/menu/modules/permission-form-dialog.vue` - 权限表单对话框

### 6. 路由配置
- ✅ `src/router/routes/system-manage.ts` - 系统管理路由配置

### 7. 文档
- ✅ `SYSTEM_MANAGE_README.md` - 系统管理模块文档
- ✅ `QUICK_START.md` - 本快速启动指南

## 📋 启动步骤

### 步骤 1: 配置环境变量

在项目根目录创建或修改 `.env` 文件:

```env
# 后端 API 地址
VITE_API_URL=http://localhost:8080

# 是否携带凭证
VITE_WITH_CREDENTIALS=true
```

### 步骤 2: 安装依赖

```bash
pnpm install
```

### 步骤 3: 启动开发服务器

```bash
pnpm dev
```

浏览器会自动打开 `http://localhost:5173`

### 步骤 4: 访问管理页面

登录后,通过以下路径访问:

- **用户管理**: `/system/user/user-manage`
- **角色管理**: `/system/role/role-manage`
- **权限管理**: `/system/menu/permission-manage`

或者在左侧菜单中找到 **系统管理** 菜单。

## 🔧 可能需要的配置调整

### 1. 路由注册

如果路由没有自动注册,请检查 `src/router/index.ts` 文件,确保系统管理路由被正确导入:

```typescript
import systemManageRoute from './routes/system-manage'

// 在路由配置中添加
const routes = [
  // ... 其他路由
  systemManageRoute
]
```

### 2. HTTP 请求配置

如果遇到 CORS 问题,在 `vite.config.ts` 中配置代理:

```typescript
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})
```

### 3. Element Plus 导入问题

如果遇到 `element-plus` 导入错误,请确保已安装并配置了 Element Plus:

```bash
pnpm add element-plus
```

在 `src/main.ts` 中:

```typescript
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

app.use(ElementPlus)
```

## 🐛 常见问题排查

### 问题 1: TypeScript 类型错误

**现象**: 提示 `找不到模块 "element-plus"`

**解决方案**: 这是类型定义问题,不影响运行。如需修复:

```bash
pnpm add -D @types/element-plus
```

或在 `tsconfig.json` 中添加:

```json
{
  "compilerOptions": {
    "skipLibCheck": true
  }
}
```

### 问题 2: API 请求 404

**现象**: 页面加载但数据无法显示

**解决方案**:
1. 检查后端服务是否启动在 `http://localhost:8080`
2. 检查 `.env` 文件中的 `VITE_API_URL` 配置
3. 使用浏览器开发者工具查看实际请求地址

### 问题 3: 路由页面空白

**现象**: 访问路由但页面空白

**解决方案**:
1. 检查浏览器控制台是否有错误
2. 确认组件路径是否正确
3. 检查路由是否正确注册

### 问题 4: Token 未携带

**现象**: 接口返回 401 未授权

**解决方案**:
1. 检查登录接口是否正常返回 Token
2. 查看 localStorage 中是否存储了 Token
3. 检查 `src/utils/http/index.ts` 中的请求拦截器

## 📱 测试数据

### 测试用户数据

```json
{
  "username": "admin",
  "password": "admin123",
  "nickname": "管理员",
  "email": "admin@example.com",
  "phone": "13800138000",
  "status": 1,
  "roleIds": [1]
}
```

### 测试角色数据

```json
{
  "roleName": "超级管理员",
  "roleCode": "SUPER_ADMIN",
  "description": "拥有所有权限",
  "status": 1,
  "permissionIds": [1, 2, 3]
}
```

### 测试权限数据

```json
{
  "permissionName": "用户管理",
  "permissionCode": "system:user:manage",
  "resourceType": "menu",
  "url": "/system/user",
  "parentId": 0,
  "sortOrder": 1,
  "status": 1
}
```

## 🎯 功能测试清单

### 用户管理
- [ ] 查看用户列表
- [ ] 搜索用户
- [ ] 新增用户
- [ ] 编辑用户
- [ ] 删除用户
- [ ] 批量删除用户
- [ ] 分配用户角色

### 角色管理
- [ ] 查看角色列表
- [ ] 搜索角色
- [ ] 新增角色
- [ ] 编辑角色
- [ ] 删除角色
- [ ] 批量删除角色
- [ ] 分配角色权限

### 权限管理
- [ ] 查看权限树
- [ ] 搜索权限
- [ ] 新增权限
- [ ] 编辑权限
- [ ] 删除权限
- [ ] 展开/折叠权限树

## 📊 开发工具推荐

- **VS Code**: 代码编辑器
- **Vue DevTools**: Vue 调试工具
- **Postman**: API 测试工具
- **Chrome DevTools**: 浏览器调试工具

## 🔗 相关资源

- [art-design-pro 官方文档](https://www.artd.pro/)
- [Vue 3 官方文档](https://vuejs.org/)
- [Element Plus 文档](https://element-plus.org/)
- [TypeScript 文档](https://www.typescriptlang.org/)
- [Pinia 文档](https://pinia.vuejs.org/)

## 📞 获取帮助

如果遇到问题:

1. 查看 `SYSTEM_MANAGE_README.md` 详细文档
2. 检查浏览器控制台错误信息
3. 查看 Network 标签页的 API 请求详情
4. 联系技术支持: admin@example.com

## ✅ 验收标准

系统正常运行的标志:

1. ✅ 页面可以正常访问,无白屏
2. ✅ 列表数据可以正常加载
3. ✅ 搜索功能正常工作
4. ✅ 新增/编辑对话框可以正常打开
5. ✅ 表单提交成功后有提示消息
6. ✅ 删除操作有确认对话框
7. ✅ 分页功能正常工作
8. ✅ 权限树可以正常展开/折叠

祝开发顺利! 🎉
