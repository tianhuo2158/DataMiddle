import request from '../utils/request'
import type { LoginForm, UserInfo } from '../types/user'

// 登录
export const login = (data: LoginForm) => {
  return request({
    url: '/system/auth/login',
    method: 'post',
    data
  })
}

// 退出登录
export const logout = () => {
  return request({
    url: '/system/auth/logout',
    method: 'post'
  })
}

// 获取用户信息
export const getUserInfo = () => {
  return request({
    url: '/system/auth/info',
    method: 'get'
  })
}
