/**
 * Request Interceptors with Cache & Performance
 * 优化版API请求拦截器（带缓存和性能监控）
 */
import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

// Cache configuration
interface CacheConfig {
  enabled: boolean
  ttl: number // milliseconds
  excludePaths: string[] // Paths to exclude from caching
}

const cacheConfig: CacheConfig = {
  enabled: true,
  ttl: 5 * 60 * 1000, // 5 minutes
  excludePaths: ['/login', '/logout', '/upload', '/import', '/export']
}

interface CacheItem {
  data: any
  timestamp: number
}

const requestCache = new Map<string, CacheItem>()

/**
 * Generate cache key from request config
 */
function getCacheKey(config: AxiosRequestConfig): string {
  const { url, method, params, data } = config
  return `${method}_${url}_${JSON.stringify(params || {})}_${JSON.stringify(data || {})}`
}

/**
 * Check if request should be cached
 */
function shouldCache(config: AxiosRequestConfig): boolean {
  if (!cacheConfig.enabled || config.method?.toUpperCase() !== 'GET') {
    return false
  }
  
  const url = config.url || ''
  return !cacheConfig.excludePaths.some(path => url.includes(path))
}

/**
 * Get cached response
 */
function getCachedResponse(key: string): any | null {
  const cached = requestCache.get(key)
  if (!cached) return null
  
  const isExpired = Date.now() - cached.timestamp > cacheConfig.ttl
  if (isExpired) {
    requestCache.delete(key)
    return null
  }
  
  console.log(`[Cache Hit] ${key}`)
  return cached.data
}

/**
 * Set cache response
 */
function setCacheResponse(key: string, data: any) {
  requestCache.set(key, {
    data,
    timestamp: Date.now()
  })
  console.log(`[Cache Set] ${key}`)
}

/**
 * Clear all cache
 */
export function clearRequestCache() {
  requestCache.clear()
  console.log('[Cache] All request cache cleared')
}

/**
 * Clear cache by pattern
 */
export function clearCacheByPattern(pattern: string | RegExp) {
  const regex = typeof pattern === 'string' ? new RegExp(pattern) : pattern
  let count = 0
  
  for (const key of requestCache.keys()) {
    if (regex.test(key)) {
      requestCache.delete(key)
      count++
    }
  }
  
  console.log(`[Cache] ${count} cache entries cleared by pattern`)
}

// Create axios instance with optimized defaults
const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000, // 30 seconds
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request interceptor
request.interceptors.request.use(
  (config) => {
    // Performance tracking
    config.metadata = { startTime: Date.now() }
    
    // Check cache for GET requests
    if (shouldCache(config)) {
      const cacheKey = getCacheKey(config)
      const cachedData = getCachedResponse(cacheKey)
      
      if (cachedData) {
        // Return cached data directly
        return Promise.reject({
          __CACHED__: true,
          config,
          data: cachedData
        })
      }
    }
    
    // Add token from user store
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    
    return config
  },
  (error) => {
    console.error('[Request Error]', error)
    return Promise.reject(error)
  }
)

// Response interceptor
request.interceptors.response.use(
  (response: AxiosResponse) => {
    // Performance tracking
    const config: any = response.config
    if (config.metadata?.startTime) {
      const duration = Date.now() - config.metadata.startTime
      console.log(`[API] ${config.method?.toUpperCase()} ${config.url} - ${duration}ms`)
      
      // Warn if slow request
      if (duration > 3000) {
        console.warn(`[Performance Warning] Slow request: ${config.url} took ${duration}ms`)
      }
    }
    
    // Cache successful GET responses
    if (shouldCache(config)) {
      const cacheKey = getCacheKey(config)
      setCacheResponse(cacheKey, response.data)
    }
    
    return response.data
  },
  (error) => {
    // Handle cached response
    if (error.__CACHED__) {
      console.log('[Cache] Returning cached response')
      return Promise.resolve(error.data)
    }
    
    // Performance tracking for failed requests
    const config: any = error.config
    if (config?.metadata?.startTime) {
      const duration = Date.now() - config.metadata.startTime
      console.error(`[API Error] ${config.method?.toUpperCase()} ${config.url} - ${duration}ms`)
    }
    
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          ElMessage.error('Authentication failed, please login again')
          // Clear user store and redirect to login
          const userStore = useUserStore()
          userStore.logout()
          window.location.href = '/login'
          break
        case 403:
          ElMessage.error('Access denied')
          break
        case 404:
          ElMessage.error('Resource not found')
          break
        case 500:
          ElMessage.error(data?.message || 'Server error')
          break
        default:
          ElMessage.error(data?.message || 'Request failed')
      }
    } else if (error.request) {
      ElMessage.error('Network error, please check your connection')
    } else {
      ElMessage.error('Request failed: ' + error.message)
    }
    
    return Promise.reject(error)
  }
)

/**
 * Request with retry
 * 带重试机制的请求
 */
export async function requestWithRetry<T = any>(
  config: AxiosRequestConfig,
  maxRetries: number = 3,
  retryDelay: number = 1000
): Promise<T> {
  let lastError: any
  
  for (let i = 0; i <= maxRetries; i++) {
    try {
      return await request(config)
    } catch (error) {
      lastError = error
      
      if (i < maxRetries) {
        console.log(`[Retry] Attempt ${i + 1}/${maxRetries} after ${retryDelay}ms`)
        await new Promise(resolve => setTimeout(resolve, retryDelay * Math.pow(2, i)))
      }
    }
  }
  
  throw lastError
}

/**
 * Concurrent request with limit
 * 限制并发数的批量请求
 */
export async function requestConcurrent<T = any>(
  configs: AxiosRequestConfig[],
  concurrencyLimit: number = 5
): Promise<T[]> {
  const results: T[] = []
  const executing: Promise<any>[] = []
  
  for (const config of configs) {
    const promise = request(config).then((result: T) => {
      results.push(result)
      executing.splice(executing.indexOf(promise), 1)
    })
    
    executing.push(promise)
    
    if (executing.length >= concurrencyLimit) {
      await Promise.race(executing)
    }
  }
  
  await Promise.all(executing)
  return results
}

export default request
