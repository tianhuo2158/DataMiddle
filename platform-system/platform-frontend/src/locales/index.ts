import { ref, computed } from 'vue'
import zhCN from './zh-CN'
import enUS from './en-US'

// 从 localStorage 获取保存的语言，默认中文
const getDefaultLanguage = () => {
  return localStorage.getItem('language') || 'zh-CN'
}

// 当前语言
export const currentLocale = ref(getDefaultLanguage())

// 语言包映射
const messages: Record<string, any> = {
  'zh-CN': zhCN,
  'en-US': enUS
}

// 翻译函数
export function t(key: string): string {
  const keys = key.split('.')
  let value: any = messages[currentLocale.value]
  
  for (const k of keys) {
    if (value && typeof value === 'object') {
      value = value[k]
    } else {
      return key
    }
  }
  
  return typeof value === 'string' ? value : key
}

// 切换语言
export function setLocale(locale: string) {
  currentLocale.value = locale
  localStorage.setItem('language', locale)
}

// 创建响应式翻译函数
export function useI18n() {
  return {
    t: (key: string) => computed(() => t(key)).value,
    locale: currentLocale,
    setLocale
  }
}

export default {
  install(app: any) {
    app.config.globalProperties.$t = t
    app.provide('i18n', { t, locale: currentLocale, setLocale })
  }
}

