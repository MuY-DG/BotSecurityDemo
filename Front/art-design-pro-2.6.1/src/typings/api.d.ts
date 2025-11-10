/**
 * namespace: Api
 *
 * 所有接口相关类型定义
 * 在.vue文件使用会报错,需要在 eslint.config.mjs 中配置 globals: { Api: 'readonly' }
 */

declare namespace Api {
  /** 通用类型 */
  namespace Common {
    /** 分页参数 */
    interface PaginationParams {
      /** 当前页码 */
      current: number
      /** 每页条数 */
      size: number
      /** 总条数 */
      total: number
    }

    /** 通用搜索参数 */
    type CommonSearchParams = Pick<PaginationParams, 'current' | 'size'>

    /** 分页响应基础结构 */
    interface PaginatedResponse<T = any> {
      records: T[]
      current: number
      size: number
      total: number
    }

    /** 启用状态 */
    type EnableStatus = '1' | '2'
  }

  /** 认证类型 */
  namespace Auth {
    /** 登录参数 */
    interface LoginParams {
      username: string
      password: string
    }

    /** 登录响应 */
    interface LoginResponse {
      token: string
      tokenType: string
      userInfo: UserInfo
    }

    /** 用户信息 */
    interface UserInfo {
      id: number
      username: string
      nickname?: string
      email?: string
      phone?: string
      avatar?: string
      status: number
      roles?: RoleVO[]
      permissions?: string[]
      createTime?: string
      updateTime?: string
    }
  }

  /** 系统管理类型 */
  namespace SystemManage {
    /** 用户VO */
    interface UserVO {
      id: number
      username: string
      nickname?: string
      email?: string
      phone?: string
      avatar?: string
      status: number
      roles?: RoleVO[]
      permissions?: string[]
      createTime?: string
      updateTime?: string
    }

    /** 用户DTO */
    interface UserDTO {
      id?: number
      username: string
      password?: string
      nickname?: string
      email?: string
      phone?: string
      avatar?: string
      status?: number
      roleIds?: number[]
    }

    /** 用户列表 */
    interface UserPageVO {
      records: UserVO[]
      total: number
      size: number
      current: number
    }

    /** 用户搜索参数 */
    interface UserSearchParams {
      pageNum?: number
      pageSize?: number
      keyword?: string
    }

    /** 角色VO */
    interface RoleVO {
      id: number
      roleName: string
      roleCode: string
      description?: string
      status: number
      createTime?: string
      updateTime?: string
    }

    /** 角色DTO */
    interface RoleDTO {
      id?: number
      roleName: string
      roleCode: string
      description?: string
      status?: number
      permissionIds?: number[]
    }

    /** 角色列表 */
    interface RolePageVO {
      records: RoleVO[]
      total: number
      size: number
      current: number
    }

    /** 角色搜索参数 */
    interface RoleSearchParams {
      pageNum?: number
      pageSize?: number
      keyword?: string
    }

    /** 权限VO */
    interface PermissionVO {
      id: number
      permissionName: string
      permissionCode: string
      resourceType?: string
      url?: string
      method?: string
      parentId?: number
      sortOrder?: number
      icon?: string
      description?: string
      status: number
      createTime?: string
      updateTime?: string
      children?: PermissionVO[]
    }

    /** 权限DTO */
    interface PermissionDTO {
      id?: number
      permissionName: string
      permissionCode: string
      resourceType?: string
      url?: string
      method?: string
      parentId?: number
      sortOrder?: number
      icon?: string
      description?: string
      status?: number
    }

    /** 权限列表 */
    interface PermissionPageVO {
      records: PermissionVO[]
      total: number
      size: number
      current: number
    }

    /** 权限搜索参数 */
    interface PermissionSearchParams {
      pageNum?: number
      pageSize?: number
      keyword?: string
    }
  }
}
