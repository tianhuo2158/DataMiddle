import { defineStore } from 'pinia'
import { testLogin } from '../api/auth'
import { getMemberInfo } from '../api/member'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: uni.getStorageSync('mall_token') || '',
    userId: uni.getStorageSync('mall_userId') || 0,
    memberInfo: null as any,
    cartCount: 0
  }),

  getters: {
    isLoggedIn: (state) => !!state.token
  },

  actions: {
    // 开发测试登录
    async devLogin(userId: number = 1) {
      const res: any = await testLogin(userId)
      const token = res.data || res.message || ''
      this.token = token
      this.userId = userId
      uni.setStorageSync('mall_token', token)
      uni.setStorageSync('mall_userId', userId)
    },

    // 设置登录信息
    setLoginInfo(token: string, userId: number) {
      this.token = token
      this.userId = userId
      uni.setStorageSync('mall_token', token)
      uni.setStorageSync('mall_userId', userId)
    },

    // 加载会员信息
    async loadMemberInfo() {
      if (!this.isLoggedIn) return
      try {
        const res: any = await getMemberInfo()
        this.memberInfo = res.data
      } catch (e) {
        // ignore
      }
    },

    // 退出登录
    logout() {
      this.token = ''
      this.userId = 0
      this.memberInfo = null
      this.cartCount = 0
      uni.removeStorageSync('mall_token')
      uni.removeStorageSync('mall_userId')
    },

    setCartCount(count: number) {
      this.cartCount = count
    }
  }
})
