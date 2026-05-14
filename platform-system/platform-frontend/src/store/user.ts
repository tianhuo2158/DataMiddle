import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi } from '@/api/auth'
import type { LoginForm, UserInfo } from '@/types'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  const login = async (loginForm: LoginForm) => {
    try {
      const res = await loginApi(loginForm)
      console.log('Login response:', res)
      
      if (res.code === 200 && res.data) {
        // Check for accessToken (actual backend format)
        if (res.data.accessToken) {
          token.value = res.data.accessToken
          localStorage.setItem('token', res.data.accessToken)
          
          // Save user info
          if (res.data.userId) {
            userInfo.value = {
              id: res.data.userId,
              username: res.data.username,
              nickname: res.data.realName || res.data.username
            }
          }
          
          console.log('✅ Login successful, token saved')
          ElMessage.success('Login successful')
          
          // Navigate to dashboard
          await router.push('/dashboard')
          return true
        }
        // Backward compatibility: also support data.token
        else if ((res.data as any).token) {
          token.value = (res.data as any).token
          localStorage.setItem('token', (res.data as any).token)
          
          ElMessage.success('Login successful')
          await router.push('/dashboard')
          return true
        }
      }
      
      console.error('❌ Login failed: invalid response format', res)
      ElMessage.error('Login failed')
      return false
    } catch (error) {
      console.error('❌ Login error:', error)
      ElMessage.error('Login error')
      return false
    }
  }

  const logout = async () => {
    try {
      await logoutApi()
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
      router.push('/login')
    }
  }

  return {
    token,
    userInfo,
    login,
    logout
  }
})
