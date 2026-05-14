import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo } from '../api/auth'
import type { LoginForm, UserInfo } from '../types/user'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  // 登录
  const login = async (loginForm: LoginForm) => {
    try {
      const res = await loginApi(loginForm)
      console.log('登录响应:', res) // 调试日志
      
      // 处理多种可能的响应结构
      if (res.code === 200) {
        // 情况1: accessToken在data中（后端实际格式）
        if (res.data && res.data.accessToken) {
          token.value = res.data.accessToken
          localStorage.setItem('token', res.data.accessToken)
          
          // 保存用户信息
          if (res.data.userId) {
            userInfo.value = {
              id: res.data.userId,
              username: res.data.username || '',
              nickname: res.data.realName || res.data.username || ''
            }
          }
          
          console.log('✅ 登录成功，Token已保存')
          return true
        }
        // 情况2: token在data中
        else if (res.data && res.data.token) {
          token.value = res.data.token
          localStorage.setItem('token', res.data.token)
          
          if (res.data.user) {
            userInfo.value = res.data.user
          }
          return true
        }
        // 情况3: token直接在res中
        else if (res.token) {
          token.value = res.token
          localStorage.setItem('token', res.token)
          
          if (res.user) {
            userInfo.value = res.user
          }
          return true
        }
        // 情况4: data是token字符串
        else if (typeof res.data === 'string') {
          token.value = res.data
          localStorage.setItem('token', res.data)
          return true
        }
      }
      
      console.error('❌ 登录失败: 响应格式不正确', res)
      return false
    } catch (error) {
      console.error('❌ 登录失败:', error)
      return false
    }
  }

  // 退出登录
  const logout = async () => {
    try {
      await logoutApi()
    } catch (error) {
      console.error('退出登录失败:', error)
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
    }
  }

  // 获取用户信息
  const fetchUserInfo = async () => {
    try {
      const res = await getUserInfo()
      if (res.code === 200 && res.data) {
        userInfo.value = res.data
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  return {
    token,
    userInfo,
    login,
    logout,
    fetchUserInfo
  }
})
