import request from '@/utils/http'

/**
 * 登录
 * @param params 登录参数
 * @returns 登录响应
 */
export function fetchLogin(params: Api.Auth.LoginParams) {
  return request.post<Api.Auth.LoginResponse>({
    url: '/api/auth/login',
    data: params
  })
}

/**
 * 登出
 * @returns 登出响应
 */
export function fetchLogout() {
  return request.post<void>({
    url: '/api/auth/logout'
  })
}

/**
 * 刷新Token
 * @param token 旧Token
 * @returns 新Token
 */
export function fetchRefreshToken(token: string) {
  return request.post<string>({
    url: '/api/auth/refresh',
    headers: {
      Authorization: token
    }
  })
}

/**
 * 获取用户信息
 * @returns 用户信息
 */
export function fetchGetUserInfo() {
  return request.get<Api.Auth.UserInfo>({
    url: '/api/user/info'
  })
}
