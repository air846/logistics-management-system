import request from './request'
import type { LoginForm, LoginResponse, UserInfo } from '@/types/user'

// 用户登录
export const login = (data: LoginForm) => {
  return request.post<any, LoginResponse>('/auth/login', data)
}

// 获取用户信息
export const getUserInfo = () => {
  return request.get<any, { code: number; data: UserInfo; message: string }>('/auth/me')
}

// 用户登出
export const logout = () => {
  return request.post('/auth/logout')
}

// 刷新token
export const refreshToken = (refreshToken: string) => {
  return request.post('/auth/refresh', { refreshToken })
}
