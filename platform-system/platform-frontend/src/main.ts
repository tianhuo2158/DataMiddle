import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import i18n from './locales'
import { setupDirectives } from './directives'

const app = createApp(App)

// Register all Element Plus icons
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// Setup custom directives (lazy load, debounce, throttle, etc.)
setupDirectives(app)

app.use(ElementPlus)
app.use(router)
app.use(createPinia())
app.use(i18n)

app.mount('#app')

// Performance monitoring in development
if (import.meta.env.DEV) {
  console.log('[Performance] App mounted')
  
  // Monitor long tasks
  if ('PerformanceObserver' in window) {
    const observer = new PerformanceObserver((list) => {
      for (const entry of list.getEntries()) {
        if ((entry as any).duration > 50) {
          console.warn('[Performance Warning] Long task detected:', {
            duration: (entry as any).duration,
            name: entry.name
          })
        }
      }
    })
    observer.observe({ entryTypes: ['measure', 'navigation'] })
  }
}
