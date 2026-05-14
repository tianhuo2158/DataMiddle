import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'

// Lazy import ElMessage to avoid circular dependency with element-plus chunk
const showError = (msg: string) => {
  import('element-plus').then(({ ElMessage }) => ElMessage.error(msg))
}

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: '/api', // 后端API基础路径
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    
    // 如果返回的code不是200，则视为错误
    if (res.code !== 200) {
      showError(res.message || '请求失败')
      
      // 401: 未授权，跳转到登录页
      if (res.code === 401) {
        localStorage.removeItem('token')
        window.location.href = '/login'
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  (error) => {
    console.error('响应错误:', error)

    // analytics 接口 404 时静默降级（Mock数据兜底，不弹错误提示）
    const url = error.config?.url || ''
    if (error.response?.status === 404 && url.includes('/analytics/')) {
      return Promise.reject(error)
    }
    
    let message = '网络错误'
    if (error.response) {
      switch (error.response.status) {
        case 401:
          message = '未授权，请重新登录'
          localStorage.removeItem('token')
          window.location.href = '/login'
          break
        case 403:
          message = '没有权限访问'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = '服务器错误'
          break
        default:
          message = error.response.data?.message || '请求失败'
      }
    }
    
    showError(message)
    return Promise.reject(error)
  }
)

export default service
