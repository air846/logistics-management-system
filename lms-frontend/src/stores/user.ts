import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, getUserInfo, logout } from '@/api/auth'
import type { LoginForm, UserInfo } from '@/types/user'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  // 登录
  const loginAction = async (loginForm: LoginForm) => {
    try {
      const response = await login(loginForm)
      console.log('登录响应:', response) // 调试日志

      if (response && response.code === 0 && response.data) {
        token.value = response.data.accessToken
        localStorage.setItem('token', token.value)
        localStorage.setItem('refreshToken', response.data.refreshToken)
        userInfo.value = response.data.userInfo
        return response
      } else {
        const errorMessage = response?.message || '登录失败'
        throw new Error(errorMessage)
      }
    } catch (error: any) {
      console.error('登录错误:', error)
      // 如果是网络错误或其他错误，提供更友好的错误信息
      if (error.response) {
        throw new Error(error.response.data?.message || '服务器错误')
      } else if (error.request) {
        throw new Error('网络连接失败，请检查后端服务是否启动')
      } else {
        throw new Error(error.message || '登录失败')
      }
    }
  }

  // 获取用户信息
  const getUserInfoAction = async () => {
    try {
      const response = await getUserInfo()
      console.log('获取用户信息响应:', response) // 调试日志

      if (response && response.code === 0 && response.data) {
        userInfo.value = response.data
        return response.data
      } else {
        throw new Error(response?.message || '获取用户信息失败')
      }
    } catch (error: any) {
      console.error('获取用户信息错误:', error)
      throw new Error(error.message || '获取用户信息失败')
    }
  }

  // 登出
  const logoutAction = async () => {
    try {
      await logout()
    } catch (error) {
      console.error('登出失败:', error)
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
    }
  }

  // 检查登录状态
  const checkLoginStatus = () => {
    const savedToken = localStorage.getItem('token')
    if (savedToken) {
      token.value = savedToken
    }
  }

  return {
    token,
    userInfo,
    login: loginAction,
    getUserInfo: getUserInfoAction,
    logout: logoutAction,
    checkLoginStatus
  }
})
