<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
      <div class="bg-circle c3"></div>
    </div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <!-- 头部 -->
      <div class="login-header">
        <div class="login-logo">
          <el-icon class="logo-icon"><Connection /></el-icon>
        </div>
        <h1 class="login-title">供应链平台系统</h1>
        <p class="login-subtitle">智能供应链管理平台 · SCM System</p>
      </div>

      <!-- 表单 -->
      <el-form
        ref="formRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
            autocomplete="username"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
            autocomplete="current-password"
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <div class="login-options">
          <el-checkbox v-model="rememberMe" size="small">记住我</el-checkbox>
          <a class="forgot-link" href="#">忘记密码？</a>
        </div>

        <el-button
          type="primary"
          size="large"
          :loading="loading"
          class="login-btn"
          @click="handleLogin"
        >
          {{ loading ? '登录中...' : '登 录' }}
        </el-button>
      </el-form>

      <!-- 提示 -->
      <div class="login-hint">
        <el-icon><InfoFilled /></el-icon>
        <span>演示账号：admin / admin123</span>
      </div>

      <!-- 快速登录（演示用） -->
      <div class="quick-logins">
        <span class="ql-label">快速登录：</span>
        <el-tag
          v-for="acc in quickAccounts"
          :key="acc.username"
          size="small"
          class="ql-tag"
          @click="quickLogin(acc)"
        >{{ acc.label }}</el-tag>
      </div>
    </div>

    <!-- 底部版权 -->
    <div class="login-footer">
      © 2026 供应链平台系统 · SCM Platform v2.0
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useUserStore } from '@/store/user'
import type { FormInstance, FormRules } from 'element-plus'

const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const rememberMe = ref(true)

const loginForm = reactive({
  username: 'admin',
  password: 'admin123'
})

const loginRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ]
}

const quickAccounts = [
  { label: '管理员', username: 'admin', password: 'admin123' },
  { label: '仓库员', username: 'warehouse', password: '123456' },
  { label: '销售员', username: 'sales', password: '123456' }
]

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await userStore.login(loginForm)
    } finally {
      loading.value = false
    }
  })
}

const quickLogin = (acc: { username: string; password: string }) => {
  loginForm.username = acc.username
  loginForm.password = acc.password
  handleLogin()
}
</script>

<style scoped>
/* ===== 整体页面 ===== */
.login-page {
  min-height: 100vh;
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 40%, #0f3460 100%);
  position: relative;
  overflow: hidden;
  padding: 20px 16px;
}

/* ===== 背景装饰 ===== */
.bg-decoration { position: absolute; inset: 0; pointer-events: none; }
.bg-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.06;
  background: radial-gradient(circle, #667eea, transparent);
  animation: float 8s ease-in-out infinite;
}
.c1 { width: 400px; height: 400px; top: -100px; left: -100px; animation-delay: 0s; }
.c2 { width: 300px; height: 300px; bottom: -80px; right: -80px; animation-delay: 3s; }
.c3 { width: 200px; height: 200px; top: 50%; left: 60%; animation-delay: 5s; }
@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50%       { transform: translateY(-20px) scale(1.05); }
}

/* ===== 登录卡片 ===== */
.login-card {
  width: 100%;
  max-width: 420px;
  background: rgba(255,255,255,0.97);
  border-radius: 20px;
  padding: 36px 36px 28px;
  box-shadow: 0 24px 64px rgba(0,0,0,0.35), 0 0 0 1px rgba(255,255,255,0.05);
  backdrop-filter: blur(20px);
  position: relative;
  z-index: 1;
}

/* ===== 头部 ===== */
.login-header {
  text-align: center;
  margin-bottom: 28px;
}
.login-logo {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #409eff, #667eea);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
  box-shadow: 0 8px 24px rgba(102,126,234,0.4);
}
.logo-icon { font-size: 28px; color: #fff; }
.login-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 4px;
}
.login-subtitle {
  font-size: 13px;
  color: #909399;
}

/* ===== 表单 ===== */
.login-form {
  margin-bottom: 0;
}
:deep(.el-form-item) { margin-bottom: 16px; }
:deep(.el-input__wrapper) {
  border-radius: 10px !important;
  box-shadow: 0 0 0 1px #dcdfe6 inset !important;
}
:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #409eff inset !important;
}
:deep(.el-input__inner) { font-size: 14px !important; }

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  margin-top: -4px;
}
.forgot-link {
  font-size: 13px;
  color: #409eff;
  text-decoration: none;
}
.forgot-link:hover { color: #337ecc; }

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 10px !important;
  background: linear-gradient(135deg, #409eff, #667eea) !important;
  border: none !important;
  box-shadow: 0 4px 16px rgba(64,158,255,0.4) !important;
  transition: transform 0.2s, box-shadow 0.2s !important;
}
.login-btn:active {
  transform: translateY(1px) !important;
  box-shadow: 0 2px 8px rgba(64,158,255,0.4) !important;
}

/* ===== 提示 ===== */
.login-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  margin-top: 16px;
  font-size: 12px;
  color: #c0c4cc;
}
.login-hint .el-icon { font-size: 13px; }

/* ===== 快速登录 ===== */
.quick-logins {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 10px;
  flex-wrap: wrap;
  justify-content: center;
}
.ql-label { font-size: 12px; color: #c0c4cc; }
.ql-tag {
  cursor: pointer;
  border-radius: 6px !important;
  transition: all 0.2s !important;
}
.ql-tag:hover {
  background: #ecf5ff !important;
  border-color: #409eff !important;
  color: #409eff !important;
}

/* ===== 底部版权 ===== */
.login-footer {
  position: relative;
  z-index: 1;
  margin-top: 20px;
  font-size: 12px;
  color: rgba(255,255,255,0.3);
  text-align: center;
}

/* ===== 移动端适配 ===== */
@media (max-width: 480px) {
  .login-card {
    padding: 28px 20px 22px;
    border-radius: 16px;
  }
  .login-logo {
    width: 52px;
    height: 52px;
  }
  .logo-icon { font-size: 24px; }
  .login-title { font-size: 19px; }
}
</style>
