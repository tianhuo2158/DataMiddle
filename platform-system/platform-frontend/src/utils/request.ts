import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request interceptor
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// Response interceptor
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    
    // If success (code 200)
    if (res.code === 200) {
      // Return the complete response (includes code, message, data)
      return res
    }
    
    // Handle business errors
    const errorMsg = res.message || '操作失败'
    ElMessage.error(errorMsg)
    console.error('业务错误:', res)
    return Promise.reject(new Error(errorMsg))
  },
  (error) => {
    console.error('Response error:', error)
    console.error('Error details:', {
      status: error.response?.status,
      data: error.response?.data,
      message: error.message
    })
    
    if (error.response) {
      const status = error.response.status
      const data = error.response.data
      
      if (status === 401) {
        ElMessage.error('未授权，请重新登录')
        localStorage.removeItem('token')
        router.push('/login')
      } else if (status === 403) {
        ElMessage.error('无权限访问')
      } else if (status === 404) {
        ElMessage.error('请求的资源不存在 (404)')
      } else if (status === 500) {
        ElMessage.error('服务器错误 (500): ' + (data?.message || '请联系管理员'))
      } else {
        ElMessage.error(data?.message || `请求失败 (${status})`)
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      ElMessage.error('网络连接失败，请检查后端服务是否启动')
      console.error('后端服务未响应，请确认：')
      console.error('1. 后端服务是否启动（http://localhost:8080）')
      console.error('2. 端口8080是否被占用')
      console.error('3. 防火墙是否阻止连接')
    } else {
      ElMessage.error('请求配置错误: ' + error.message)
    }
    
    return Promise.reject(error)
  }
)

export default service
