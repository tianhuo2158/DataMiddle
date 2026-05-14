<template>
  <div class="purchase-redirect">
    <el-result icon="info" title="Page Redirect" sub-title="This page has been moved to a new location">
      <template #extra>
        <div class="redirect-info">
          <p class="message">The <strong>Purchase Order Management</strong> page is now available at:</p>
          <el-card class="redirect-card">
            <div class="path-info">
              <span class="path-icon">📍</span>
              <code class="path-text">/oms/purchase-order/index</code>
            </div>
          </el-card>
          
          <div class="action-buttons">
            <el-button type="primary" size="large" @click="handleRedirect">
              Go to Purchase Orders
              <el-icon class="el-icon--right"><Right /></el-icon>
            </el-button>
            <el-button size="large" @click="handleBack">
              <el-icon class="el-icon--left"><Back /></el-icon>
              Go Back
            </el-button>
          </div>

          <div class="countdown">
            <p>Auto redirecting in {{ countdown }} seconds...</p>
            <el-progress :percentage="progressPercentage" :show-text="false" />
          </div>
        </div>
      </template>
    </el-result>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Right, Back } from '@element-plus/icons-vue'

const router = useRouter()
const countdown = ref(5)
const progressPercentage = ref(0)
let timer: any = null

const handleRedirect = () => {
  router.push('/oms/purchase-order')
}

const handleBack = () => {
  router.back()
}

onMounted(() => {
  timer = setInterval(() => {
    countdown.value--
    progressPercentage.value = ((5 - countdown.value) / 5) * 100
    
    if (countdown.value <= 0) {
      clearInterval(timer)
      handleRedirect()
    }
  }, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.purchase-redirect {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 200px);
  padding: 40px 20px;
}

.redirect-info {
  text-align: center;
  max-width: 600px;
  margin: 0 auto;
}

.message {
  font-size: 16px;
  color: #606266;
  margin-bottom: 20px;
}

.message strong {
  color: #409EFF;
  font-weight: bold;
}

.redirect-card {
  margin: 20px 0;
  background: linear-gradient(135deg, #F093FB 0%, #F5576C 100%);
  color: #fff;
  border: none;
}

.path-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 10px;
}

.path-icon {
  font-size: 24px;
}

.path-text {
  font-size: 18px;
  font-weight: bold;
  font-family: 'Courier New', monospace;
  background: rgba(255, 255, 255, 0.2);
  padding: 8px 16px;
  border-radius: 4px;
  color: #fff;
}

.action-buttons {
  margin: 30px 0;
  display: flex;
  gap: 15px;
  justify-content: center;
}

.countdown {
  margin-top: 40px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.countdown p {
  margin-bottom: 10px;
  color: #909399;
  font-size: 14px;
}
</style>

