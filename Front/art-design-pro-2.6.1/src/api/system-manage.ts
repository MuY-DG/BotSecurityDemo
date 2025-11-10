import request from '@/utils/http'

// ==================== 用户管理 ====================

/**
 * 分页查询用户列表
 */
export function fetchGetUserPage(params: Api.SystemManage.UserSearchParams) {
  return request.get<Api.SystemManage.UserPageVO>({
    url: '/api/users',
    params
  })
}

/**
 * 根据ID查询用户详情
 */
export function fetchGetUserDetail(id: number) {
  return request.get<Api.SystemManage.UserVO>({
    url: `/api/users/${id}`
  })
}

/**
 * 创建用户
 */
export function fetchCreateUser(data: Api.SystemManage.UserDTO) {
  return request.post<number>({
    url: '/api/users',
    data
  })
}

/**
 * 更新用户
 */
export function fetchUpdateUser(id: number, data: Api.SystemManage.UserDTO) {
  return request.put<void>({
    url: `/api/users/${id}`,
    data
  })
}

/**
 * 删除用户
 */
export function fetchDeleteUser(id: number) {
  return request.del<void>({
    url: `/api/users/${id}`
  })
}

/**
 * 获取用户角色
 */
export function fetchGetUserRoles(id: number) {
  return request.get<string[]>({
    url: `/api/users/${id}/roles`
  })
}

/**
 * 分配用户角色
 */
export function fetchAssignUserRoles(id: number, roleIds: number[]) {
  return request.post<void>({
    url: `/api/users/${id}/roles`,
    data: roleIds
  })
}

/**
 * 获取用户权限
 */
export function fetchGetUserPermissions(id: number) {
  return request.get<string[]>({
    url: `/api/users/${id}/permissions`
  })
}

// ==================== 角色管理 ====================

/**
 * 分页查询角色列表
 */
export function fetchGetRolePage(params: Api.SystemManage.RoleSearchParams) {
  return request.get<Api.SystemManage.RolePageVO>({
    url: '/api/roles',
    params
  })
}

/**
 * 查询所有角色
 */
export function fetchGetAllRoles() {
  return request.get<Api.SystemManage.RoleVO[]>({
    url: '/api/roles/all'
  })
}

/**
 * 根据ID查询角色详情
 */
export function fetchGetRoleDetail(id: number) {
  return request.get<Api.SystemManage.RoleVO>({
    url: `/api/roles/${id}`
  })
}

/**
 * 创建角色
 */
export function fetchCreateRole(data: Api.SystemManage.RoleDTO) {
  return request.post<number>({
    url: '/api/roles',
    data
  })
}

/**
 * 更新角色
 */
export function fetchUpdateRole(id: number, data: Api.SystemManage.RoleDTO) {
  return request.put<void>({
    url: `/api/roles/${id}`,
    data
  })
}

/**
 * 删除角色
 */
export function fetchDeleteRole(id: number) {
  return request.del<void>({
    url: `/api/roles/${id}`
  })
}

/**
 * 获取角色权限
 */
export function fetchGetRolePermissions(id: number) {
  return request.get<number[]>({
    url: `/api/roles/${id}/permissions`
  })
}

/**
 * 分配角色权限
 */
export function fetchAssignRolePermissions(id: number, permissionIds: number[]) {
  return request.post<void>({
    url: `/api/roles/${id}/permissions`,
    data: permissionIds
  })
}

// ==================== 权限管理 ====================

/**
 * 分页查询权限列表
 */
export function fetchGetPermissionPage(params: Api.SystemManage.PermissionSearchParams) {
  return request.get<Api.SystemManage.PermissionPageVO>({
    url: '/api/permissions',
    params
  })
}

/**
 * 查询所有权限
 */
export function fetchGetAllPermissions() {
  return request.get<Api.SystemManage.PermissionVO[]>({
    url: '/api/permissions/all'
  })
}

/**
 * 查询权限树
 */
export function fetchGetPermissionTree() {
  return request.get<Api.SystemManage.PermissionVO[]>({
    url: '/api/permissions/tree'
  })
}

/**
 * 根据ID查询权限详情
 */
export function fetchGetPermissionDetail(id: number) {
  return request.get<Api.SystemManage.PermissionVO>({
    url: `/api/permissions/${id}`
  })
}

/**
 * 创建权限
 */
export function fetchCreatePermission(data: Api.SystemManage.PermissionDTO) {
  return request.post<number>({
    url: '/api/permissions',
    data
  })
}

/**
 * 更新权限
 */
export function fetchUpdatePermission(id: number, data: Api.SystemManage.PermissionDTO) {
  return request.put<void>({
    url: `/api/permissions/${id}`,
    data
  })
}

/**
 * 删除权限
 */
export function fetchDeletePermission(id: number) {
  return request.del<void>({
    url: `/api/permissions/${id}`
  })
}

// ==================== 菜单管理(兼容旧接口) ====================

/**
 * 获取菜单列表(路由使用)
 * 注意: 这个接口可能需要根据实际后端路由调整
 */
export function fetchGetMenuList() {
  return request.get<any[]>({
    url: '/api/system/menus'
  })
}
