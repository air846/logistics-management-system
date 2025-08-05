// 登录表单
export interface LoginForm {
  username: string
  password: string
  rememberMe?: boolean
}

// 用户信息
export interface UserInfo {
  id: number
  username: string
  realName: string
  phone: string
  email: string
  avatar?: string
}

// 登录响应
export interface LoginResponse {
  code: number
  message: string
  data: {
    accessToken: string
    refreshToken: string
    tokenType: string
    expiresIn: number
    userInfo: UserInfo
  }
}
