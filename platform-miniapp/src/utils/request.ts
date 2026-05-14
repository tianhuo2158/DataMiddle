// HTTP请求封装
// 开发调试配置：
//   模拟器调试使用 localhost，真机调试使用局域网IP（如 192.168.x.x）
const BASE_URL = 'http://8.145.45.40:8080/api'
// const BASE_URL = 'http://localhost:8080/api'  // 本地开发时切换此行

interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: Record<string, string>
  showLoading?: boolean
}

const request = <T = any>(options: RequestOptions): Promise<T> => {
  return new Promise((resolve, reject) => {
    if (options.showLoading !== false) {
      uni.showLoading({ title: '加载中...', mask: true })
    }

    const token = uni.getStorageSync('mall_token') || ''
    const userId = uni.getStorageSync('mall_userId') || ''

    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : '',
        'X-User-Id': userId ? String(userId) : '',
        ...options.header
      },
      success: (res: any) => {
        uni.hideLoading()
        const data = res.data
        if (data.code === 200) {
          resolve(data as T)
        } else if (data.code === 401) {
          uni.removeStorageSync('mall_token')
          uni.removeStorageSync('mall_userId')
          uni.navigateTo({ url: '/pages/login/login' })
          reject(data)
        } else {
          uni.showToast({ title: data.message || '请求失败', icon: 'none', duration: 2000 })
          reject(data)
        }
      },
      fail: (err) => {
        uni.hideLoading()
        uni.showToast({ title: '网络连接失败，请检查网络', icon: 'none', duration: 2000 })
        reject(err)
      }
    })
  })
}

export default request
