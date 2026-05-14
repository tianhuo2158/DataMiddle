import { ref, computed, onMounted, onUnmounted } from 'vue'

// 断点定义（同 Bootstrap / Ant Design 规范）
export const BREAKPOINTS = {
  xs: 0,     // < 576px  手机竖屏
  sm: 576,   // ≥ 576px  手机横屏
  md: 768,   // ≥ 768px  平板
  lg: 992,   // ≥ 992px  小桌面
  xl: 1200,  // ≥ 1200px 桌面
  xxl: 1600  // ≥ 1600px 大屏
}

const width = ref(typeof window !== 'undefined' ? window.innerWidth : 1200)
const height = ref(typeof window !== 'undefined' ? window.innerHeight : 800)

let resizeObserver: ResizeObserver | null = null

const updateSize = () => {
  width.value = window.innerWidth
  height.value = window.innerHeight
}

// 全局单例——避免多个组件重复注册监听
let listenerCount = 0
const setupListener = () => {
  if (listenerCount === 0) window.addEventListener('resize', updateSize, { passive: true })
  listenerCount++
}
const teardownListener = () => {
  listenerCount--
  if (listenerCount === 0) window.removeEventListener('resize', updateSize)
}

export function useBreakpoint() {
  onMounted(setupListener)
  onUnmounted(teardownListener)

  const breakpoint = computed<keyof typeof BREAKPOINTS>(() => {
    const w = width.value
    if (w >= BREAKPOINTS.xxl) return 'xxl'
    if (w >= BREAKPOINTS.xl)  return 'xl'
    if (w >= BREAKPOINTS.lg)  return 'lg'
    if (w >= BREAKPOINTS.md)  return 'md'
    if (w >= BREAKPOINTS.sm)  return 'sm'
    return 'xs'
  })

  /** 手机（< 768px） */
  const isMobile  = computed(() => width.value < BREAKPOINTS.md)
  /** 平板（768px ~ 991px） */
  const isTablet  = computed(() => width.value >= BREAKPOINTS.md && width.value < BREAKPOINTS.lg)
  /** 桌面（≥ 992px） */
  const isDesktop = computed(() => width.value >= BREAKPOINTS.lg)
  /** 触摸设备 */
  const isTouch = computed(() =>
    typeof navigator !== 'undefined' && ('ontouchstart' in window || navigator.maxTouchPoints > 0)
  )
  /** 竖屏 */
  const isPortrait = computed(() => height.value > width.value)

  /** 小于等于指定断点 */
  const lte = (bp: keyof typeof BREAKPOINTS) => computed(() => width.value < BREAKPOINTS[bp] + 1)
  /** 大于等于指定断点 */
  const gte = (bp: keyof typeof BREAKPOINTS) => computed(() => width.value >= BREAKPOINTS[bp])

  return {
    width, height,
    breakpoint,
    isMobile, isTablet, isDesktop,
    isTouch, isPortrait,
    lte, gte
  }
}
