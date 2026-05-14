import request from '../utils/request'

// 微信登录
export const wxLogin = (code: string) =>
  request({ url: '/mall/auth/wx-login', method: 'POST', data: { code } })

// 刷新Token
export const refreshToken = (refreshToken: string) =>
  request({ url: `/mall/auth/refresh-token?refreshToken=${refreshToken}`, method: 'POST' })

// 退出登录
export const logout = () =>
  request({ url: '/mall/auth/logout', method: 'POST' })

// 测试登录（开发环境）
export const testLogin = (userId: number = 1) =>
  request({ url: `/mall-test/login?userId=${userId}`, method: 'POST', showLoading: false })
