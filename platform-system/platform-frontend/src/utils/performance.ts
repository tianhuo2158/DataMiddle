/**
 * Performance Optimization Utilities
 * 性能优化工具集
 */

/**
 * Debounce function
 * 防抖函数 - 延迟执行，只执行最后一次
 * @param fn 需要防抖的函数
 * @param delay 延迟时间（毫秒）
 */
export function debounce<T extends (...args: any[]) => any>(
  fn: T,
  delay: number = 300
): (...args: Parameters<T>) => void {
  let timer: ReturnType<typeof setTimeout> | null = null
  
  return function (this: any, ...args: Parameters<T>) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

/**
 * Throttle function
 * 节流函数 - 固定时间内只执行一次
 * @param fn 需要节流的函数
 * @param delay 时间间隔（毫秒）
 */
export function throttle<T extends (...args: any[]) => any>(
  fn: T,
  delay: number = 300
): (...args: Parameters<T>) => void {
  let lastTime = 0
  
  return function (this: any, ...args: Parameters<T>) {
    const now = Date.now()
    if (now - lastTime >= delay) {
      fn.apply(this, args)
      lastTime = now
    }
  }
}

/**
 * Request cache decorator
 * 请求缓存装饰器
 */
interface CacheConfig {
  ttl?: number // 缓存过期时间（毫秒），默认5分钟
  key?: (...args: any[]) => string // 自定义缓存键生成函数
}

interface CacheItem<T> {
  data: T
  timestamp: number
}

const requestCache = new Map<string, CacheItem<any>>()

/**
 * Cache API request results
 * 缓存API请求结果
 */
export function cacheRequest<T extends (...args: any[]) => Promise<any>>(
  fn: T,
  config: CacheConfig = {}
): T {
  const { ttl = 5 * 60 * 1000, key: keyFn } = config
  
  return (async function (this: any, ...args: Parameters<T>) {
    // Generate cache key
    const cacheKey = keyFn 
      ? keyFn(...args) 
      : `${fn.name}_${JSON.stringify(args)}`
    
    // Check cache
    const cached = requestCache.get(cacheKey)
    if (cached && Date.now() - cached.timestamp < ttl) {
      console.log(`[Cache Hit] ${cacheKey}`)
      return cached.data
    }
    
    // Execute request
    console.log(`[Cache Miss] ${cacheKey}`)
    const result = await fn.apply(this, args)
    
    // Store in cache
    requestCache.set(cacheKey, {
      data: result,
      timestamp: Date.now()
    })
    
    return result
  }) as T
}

/**
 * Clear cache by key pattern
 * 清除缓存
 */
export function clearCache(pattern?: string | RegExp) {
  if (!pattern) {
    requestCache.clear()
    console.log('[Cache] All cache cleared')
    return
  }
  
  const regex = typeof pattern === 'string' ? new RegExp(pattern) : pattern
  let count = 0
  
  for (const key of requestCache.keys()) {
    if (regex.test(key)) {
      requestCache.delete(key)
      count++
    }
  }
  
  console.log(`[Cache] ${count} cache entries cleared`)
}

/**
 * Image lazy load directive
 * 图片懒加载指令
 */
export const lazyLoadDirective = {
  mounted(el: HTMLImageElement, binding: any) {
    const imageSrc = binding.value
    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          el.src = imageSrc
          observer.unobserve(el)
        }
      })
    })
    observer.observe(el)
  }
}

/**
 * Component visibility tracker
 * 组件可见性追踪（用于懒加载）
 */
export function useVisibilityTracker(callback: (visible: boolean) => void) {
  let observer: IntersectionObserver | null = null
  
  const observe = (el: Element) => {
    observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        callback(entry.isIntersecting)
      })
    })
    observer.observe(el)
  }
  
  const unobserve = () => {
    if (observer) {
      observer.disconnect()
      observer = null
    }
  }
  
  return { observe, unobserve }
}

/**
 * Performance monitoring
 * 性能监控
 */
export class PerformanceMonitor {
  private marks = new Map<string, number>()
  
  /**
   * Start timing
   * 开始计时
   */
  start(label: string) {
    this.marks.set(label, performance.now())
    console.log(`[Perf] ${label} - Start`)
  }
  
  /**
   * End timing and log duration
   * 结束计时并记录
   */
  end(label: string) {
    const startTime = this.marks.get(label)
    if (!startTime) {
      console.warn(`[Perf] ${label} - No start mark found`)
      return
    }
    
    const duration = performance.now() - startTime
    console.log(`[Perf] ${label} - Duration: ${duration.toFixed(2)}ms`)
    this.marks.delete(label)
    
    return duration
  }
  
  /**
   * Get all performance entries
   * 获取所有性能条目
   */
  getEntries() {
    return performance.getEntriesByType('measure')
  }
  
  /**
   * Clear all marks
   * 清除所有标记
   */
  clear() {
    this.marks.clear()
    performance.clearMarks()
    performance.clearMeasures()
  }
}

/**
 * Download file helper
 * 文件下载助手
 */
export function downloadFile(blob: Blob, filename: string) {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}

/**
 * Format file size
 * 格式化文件大小
 */
export function formatFileSize(bytes: number): string {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${(bytes / Math.pow(k, i)).toFixed(2)} ${sizes[i]}`
}

/**
 * Batch process with progress tracking
 * 批量处理（带进度跟踪）
 */
export async function batchProcess<T, R>(
  items: T[],
  processor: (item: T, index: number) => Promise<R>,
  options: {
    batchSize?: number
    onProgress?: (current: number, total: number) => void
  } = {}
): Promise<R[]> {
  const { batchSize = 10, onProgress } = options
  const results: R[] = []
  const total = items.length
  
  for (let i = 0; i < total; i += batchSize) {
    const batch = items.slice(i, i + batchSize)
    const batchResults = await Promise.all(
      batch.map((item, idx) => processor(item, i + idx))
    )
    results.push(...batchResults)
    
    if (onProgress) {
      onProgress(Math.min(i + batchSize, total), total)
    }
  }
  
  return results
}
