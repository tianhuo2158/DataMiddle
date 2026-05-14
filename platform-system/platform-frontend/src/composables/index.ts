/**
 * Composables for Performance Optimization
 * 性能优化组合式函数
 */
import { ref, onMounted, onUnmounted } from 'vue'

/**
 * Use Intersection Observer for lazy loading
 * 使用交叉观察器实现懒加载
 */
export function useIntersectionObserver(
  callback: (isIntersecting: boolean) => void,
  options?: IntersectionObserverInit
) {
  let observer: IntersectionObserver | null = null
  const elementRef = ref<HTMLElement | null>(null)
  
  onMounted(() => {
    if (!elementRef.value) return
    
    observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        callback(entry.isIntersecting)
      })
    }, options)
    
    observer.observe(elementRef.value)
  })
  
  onUnmounted(() => {
    if (observer) {
      observer.disconnect()
      observer = null
    }
  })
  
  return { elementRef }
}

/**
 * Use debounce
 * 防抖Hook
 */
export function useDebounce<T extends (...args: any[]) => any>(
  fn: T,
  delay: number = 300
) {
  let timer: ReturnType<typeof setTimeout> | null = null
  
  return function (this: any, ...args: Parameters<T>) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

/**
 * Use throttle
 * 节流Hook
 */
export function useThrottle<T extends (...args: any[]) => any>(
  fn: T,
  delay: number = 300
) {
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
 * Use virtual scroll
 * 虚拟滚动Hook
 */
export function useVirtualScroll<T = any>(
  items: T[],
  itemHeight: number = 50,
  containerHeight: number = 600
) {
  const visibleStart = ref(0)
  const visibleEnd = ref(Math.ceil(containerHeight / itemHeight))
  const scrollTop = ref(0)
  
  const visibleItems = ref<T[]>([])
  const totalHeight = ref(0)
  const offsetY = ref(0)
  
  const updateVisibleItems = () => {
    totalHeight.value = items.length * itemHeight
    visibleStart.value = Math.floor(scrollTop.value / itemHeight)
    visibleEnd.value = Math.ceil((scrollTop.value + containerHeight) / itemHeight)
    
    visibleItems.value = items.slice(visibleStart.value, visibleEnd.value)
    offsetY.value = visibleStart.value * itemHeight
  }
  
  const handleScroll = (event: Event) => {
    const target = event.target as HTMLElement
    scrollTop.value = target.scrollTop
    updateVisibleItems()
  }
  
  onMounted(() => {
    updateVisibleItems()
  })
  
  return {
    visibleItems,
    totalHeight,
    offsetY,
    handleScroll
  }
}

/**
 * Use loading state
 * 加载状态Hook
 */
export function useLoading(initialState = false) {
  const loading = ref(initialState)
  
  const startLoading = () => {
    loading.value = true
  }
  
  const stopLoading = () => {
    loading.value = false
  }
  
  const withLoading = async <T>(fn: () => Promise<T>): Promise<T> => {
    try {
      startLoading()
      return await fn()
    } finally {
      stopLoading()
    }
  }
  
  return {
    loading,
    startLoading,
    stopLoading,
    withLoading
  }
}

/**
 * Use pagination
 * 分页Hook
 */
export function usePagination(initialPageSize = 10) {
  const currentPage = ref(1)
  const pageSize = ref(initialPageSize)
  const total = ref(0)
  
  const reset = () => {
    currentPage.value = 1
  }
  
  const setTotal = (newTotal: number) => {
    total.value = newTotal
  }
  
  const changePage = (page: number) => {
    currentPage.value = page
  }
  
  const changePageSize = (size: number) => {
    pageSize.value = size
    currentPage.value = 1
  }
  
  return {
    currentPage,
    pageSize,
    total,
    reset,
    setTotal,
    changePage,
    changePageSize
  }
}

/**
 * Use local storage
 * 本地存储Hook
 */
export function useLocalStorage<T>(key: string, defaultValue: T) {
  const storedValue = ref<T>(defaultValue)
  
  // Load from storage
  const load = () => {
    try {
      const item = window.localStorage.getItem(key)
      if (item) {
        storedValue.value = JSON.parse(item)
      }
    } catch (error) {
      console.error(`Error loading ${key} from localStorage:`, error)
    }
  }
  
  // Save to storage
  const save = (value: T) => {
    try {
      storedValue.value = value
      window.localStorage.setItem(key, JSON.stringify(value))
    } catch (error) {
      console.error(`Error saving ${key} to localStorage:`, error)
    }
  }
  
  // Remove from storage
  const remove = () => {
    try {
      window.localStorage.removeItem(key)
      storedValue.value = defaultValue
    } catch (error) {
      console.error(`Error removing ${key} from localStorage:`, error)
    }
  }
  
  onMounted(() => {
    load()
  })
  
  return {
    value: storedValue,
    save,
    remove
  }
}

/**
 * Use clipboard
 * 剪贴板Hook
 */
export function useClipboard() {
  const copy = async (text: string): Promise<boolean> => {
    try {
      await navigator.clipboard.writeText(text)
      return true
    } catch (error) {
      console.error('Failed to copy to clipboard:', error)
      return false
    }
  }
  
  const paste = async (): Promise<string | null> => {
    try {
      return await navigator.clipboard.readText()
    } catch (error) {
      console.error('Failed to read from clipboard:', error)
      return null
    }
  }
  
  return {
    copy,
    paste
  }
}
