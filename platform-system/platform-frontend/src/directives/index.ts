/**
 * Custom Directives
 * 自定义指令集合
 */
import type { App, DirectiveBinding } from 'vue'

/**
 * Image lazy load directive
 * 图片懒加载指令
 * 
 * Usage:
 * <img v-lazy="imageUrl" alt="image" />
 */
const lazyLoad = {
  mounted(el: HTMLImageElement, binding: DirectiveBinding) {
    const imageUrl = binding.value
    
    // Add placeholder
    el.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 200"%3E%3Crect fill="%23f0f0f0" width="200" height="200"/%3E%3Ctext x="50%25" y="50%25" dominant-baseline="middle" text-anchor="middle" fill="%23ccc" font-family="sans-serif" font-size="14"%3ELoading...%3C/text%3E%3C/svg%3E'
    el.classList.add('lazy-loading')
    
    // Create IntersectionObserver
    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const img = entry.target as HTMLImageElement
          
          // Load real image
          const tempImg = new Image()
          tempImg.onload = () => {
            img.src = imageUrl
            img.classList.remove('lazy-loading')
            img.classList.add('lazy-loaded')
          }
          tempImg.onerror = () => {
            img.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 200"%3E%3Crect fill="%23f5f5f5" width="200" height="200"/%3E%3Ctext x="50%25" y="50%25" dominant-baseline="middle" text-anchor="middle" fill="%23999" font-family="sans-serif" font-size="14"%3ELoad Failed%3C/text%3E%3C/svg%3E'
            img.classList.remove('lazy-loading')
            img.classList.add('lazy-error')
          }
          tempImg.src = imageUrl
          
          observer.unobserve(img)
        }
      })
    }, {
      rootMargin: '50px' // Start loading 50px before visible
    })
    
    observer.observe(el)
    
    // Store observer for cleanup
    ;(el as any).__lazyLoadObserver__ = observer
  },
  
  unmounted(el: HTMLImageElement) {
    const observer = (el as any).__lazyLoadObserver__
    if (observer) {
      observer.disconnect()
      delete (el as any).__lazyLoadObserver__
    }
  }
}

/**
 * Loading directive
 * 加载状态指令
 * 
 * Usage:
 * <div v-loading="isLoading">Content</div>
 */
const loading = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    if (binding.value) {
      showLoading(el)
    }
  },
  
  updated(el: HTMLElement, binding: DirectiveBinding) {
    if (binding.value) {
      showLoading(el)
    } else {
      hideLoading(el)
    }
  },
  
  unmounted(el: HTMLElement) {
    hideLoading(el)
  }
}

function showLoading(el: HTMLElement) {
  if ((el as any).__loadingInstance__) return
  
  const loadingEl = document.createElement('div')
  loadingEl.className = 'custom-loading-overlay'
  loadingEl.innerHTML = `
    <div class="custom-loading-spinner">
      <svg class="circular" viewBox="0 0 50 50">
        <circle class="path" cx="25" cy="25" r="20" fill="none"></circle>
      </svg>
    </div>
  `
  
  el.style.position = 'relative'
  el.appendChild(loadingEl)
  ;(el as any).__loadingInstance__ = loadingEl
}

function hideLoading(el: HTMLElement) {
  const loadingEl = (el as any).__loadingInstance__
  if (loadingEl) {
    el.removeChild(loadingEl)
    delete (el as any).__loadingInstance__
  }
}

/**
 * Debounce directive
 * 防抖指令
 * 
 * Usage:
 * <button v-debounce:500="handleClick">Click</button>
 */
const debounce = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const delay = parseInt(binding.arg || '300')
    let timer: ReturnType<typeof setTimeout> | null = null
    
    el.addEventListener('click', () => {
      if (timer) clearTimeout(timer)
      timer = setTimeout(() => {
        binding.value()
      }, delay)
    })
  }
}

/**
 * Throttle directive
 * 节流指令
 * 
 * Usage:
 * <button v-throttle:1000="handleClick">Click</button>
 */
const throttle = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const delay = parseInt(binding.arg || '300')
    let lastTime = 0
    
    el.addEventListener('click', () => {
      const now = Date.now()
      if (now - lastTime >= delay) {
        binding.value()
        lastTime = now
      }
    })
  }
}

/**
 * Auto focus directive
 * 自动聚焦指令
 * 
 * Usage:
 * <input v-focus />
 */
const focus = {
  mounted(el: HTMLElement) {
    const input = el.tagName === 'INPUT' || el.tagName === 'TEXTAREA' 
      ? el 
      : el.querySelector('input, textarea')
    
    if (input) {
      (input as HTMLInputElement).focus()
    }
  }
}

/**
 * Copy to clipboard directive
 * 复制到剪贴板指令
 * 
 * Usage:
 * <div v-copy="textToCopy">Click to copy</div>
 */
const copy = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    el.style.cursor = 'pointer'
    el.addEventListener('click', async () => {
      const text = binding.value
      try {
        await navigator.clipboard.writeText(text)
        console.log('Copied to clipboard:', text)
        // You can add a toast notification here
      } catch (err) {
        console.error('Failed to copy:', err)
      }
    })
  }
}

/**
 * Register all directives
 * 注册所有指令
 */
export function setupDirectives(app: App) {
  app.directive('lazy', lazyLoad)
  app.directive('loading', loading)
  app.directive('debounce', debounce)
  app.directive('throttle', throttle)
  app.directive('focus', focus)
  app.directive('copy', copy)
}

// Lazy load styles
const styles = `
.lazy-loading {
  filter: blur(5px);
  transition: filter 0.3s ease;
}

.lazy-loaded {
  filter: blur(0);
  animation: fadeIn 0.3s ease;
}

.lazy-error {
  opacity: 0.5;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.custom-loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.custom-loading-spinner .circular {
  width: 42px;
  height: 42px;
  animation: loading-rotate 2s linear infinite;
}

.custom-loading-spinner .path {
  stroke: #409EFF;
  stroke-width: 2;
  stroke-linecap: round;
  animation: loading-dash 1.5s ease-in-out infinite;
}

@keyframes loading-rotate {
  100% { transform: rotate(360deg); }
}

@keyframes loading-dash {
  0% {
    stroke-dasharray: 1, 200;
    stroke-dashoffset: 0;
  }
  50% {
    stroke-dasharray: 90, 150;
    stroke-dashoffset: -40;
  }
  100% {
    stroke-dasharray: 90, 150;
    stroke-dashoffset: -120;
  }
}
`

// Inject styles
if (typeof document !== 'undefined') {
  const styleEl = document.createElement('style')
  styleEl.textContent = styles
  document.head.appendChild(styleEl)
}
