import request from '@/utils/request'
import type { LoginForm, LoginResponse, UserInfo, ApiResponse } from '@/types'

// Login
export const login = (data: LoginForm): Promise<ApiResponse<LoginResponse>> => {
  return request({
    url: '/system/auth/login',
    method: 'post',
    data
  })
}

// Get user info
export const getUserInfo = (): Promise<ApiResponse<UserInfo>> => {
  return request({
    url: '/system/auth/info',
    method: 'get'
  })
}

// Logout
export const logout = (): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/auth/logout',
    method: 'post'
  })
}
