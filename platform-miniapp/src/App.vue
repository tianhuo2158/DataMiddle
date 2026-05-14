<script setup lang="ts">
import { onLaunch, onShow } from '@dcloudio/uni-app'
import { useUserStore } from './store/user'
import { getCartCount } from './api/cart'

onLaunch(async () => {
  const userStore = useUserStore()
  // 开发环境自动登录（测试用）
  if (!userStore.isLoggedIn) {
    try {
      await userStore.devLogin(1)
    } catch (e) {
      // 登录失败不影响浏览
    }
  }
  // 加载会员信息
  if (userStore.isLoggedIn) {
    userStore.loadMemberInfo()
    // 加载购物车数量
    try {
      const res: any = await getCartCount()
      userStore.setCartCount(res.data || 0)
    } catch (e) {}
  }
})

onShow(() => {})
</script>

<template>
  <page />
</template>

<style>
page {
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', sans-serif;
}




.text-primary { color: #FF6B35; }
.text-secondary { color: #999; }
.text-price { color: #FF4444; font-weight: bold; }

.card {
  background: #fff;
  border-radius: 12rpx;
  margin: 20rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}

.btn-primary {
  background: linear-gradient(135deg, #FF6B35, #FF4444);
  color: #fff;
  border-radius: 44rpx;
  padding: 0 40rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: 32rpx;
  border: none;
}

.btn-outline {
  border: 2rpx solid #FF6B35;
  color: #FF6B35;
  border-radius: 44rpx;
  padding: 0 40rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: 32rpx;
  background: transparent;
}
</style>
