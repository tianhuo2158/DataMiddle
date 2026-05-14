<template>
  <transition name="fade">
    <div v-if="visible" class="loading-overlay">
      <div class="loading-content">
        <el-icon class="loading-icon" :size="48">
          <Loading />
        </el-icon>
        <p class="loading-text">{{ text }}</p>
        <p v-if="subText" class="loading-subtext">{{ subText }}</p>
      </div>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { Loading } from '@element-plus/icons-vue'

interface Props {
  visible: boolean
  text?: string
  subText?: string
}

withDefaults(defineProps<Props>(), {
  text: 'Loading...',
  subText: ''
})
</script>

<style scoped lang="scss">
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(4px);
  
  .loading-content {
    text-align: center;
    color: white;
    
    .loading-icon {
      animation: rotate 1.5s linear infinite;
      margin-bottom: 16px;
    }
    
    .loading-text {
      font-size: 18px;
      font-weight: 500;
      margin: 0 0 8px 0;
    }
    
    .loading-subtext {
      font-size: 14px;
      opacity: 0.8;
      margin: 0;
    }
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
