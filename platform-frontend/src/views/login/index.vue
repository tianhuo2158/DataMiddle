<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <div class="logo-icon">
          <svg viewBox="0 0 48 48" width="48" height="48" fill="none">
            <rect width="48" height="48" rx="12" fill="url(#grad)"/>
            <path d="M12 24 L24 14 L36 24 L36 36 L12 36 Z" fill="white" opacity="0.9"/>
            <path d="M19 36 L19 28 L29 28 L29 36" fill="url(#grad)"/>
            <defs>
              <linearGradient id="grad" x1="0" y1="0" x2="48" y2="48">
                <stop offset="0%" stop-color="#667eea"/>
                <stop offset="100%" stop-color="#764ba2"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1>供应链数据中心</h1>
        <p>Supply Chain Data Platform</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
            clearable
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
          />
        </el-form-item>

        <el-form-item prop="captchaInput">
          <div class="captcha-row">
            <el-input
              v-model="loginForm.captchaInput"
              placeholder="请输入验证码（4位）"
              prefix-icon="Key"
              size="large"
              maxlength="4"
              class="captcha-input"
            />
            <div class="captcha-canvas-wrap" @click="refreshCaptcha" title="点击刷新">
              <canvas ref="captchaCanvas" width="120" height="44"></canvas>
              <span class="captcha-hint">{{ countdownText }}</span>
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-button"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <span class="footer-tip">安全登录 · 数据保护</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '../../store/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const captchaCanvas = ref<HTMLCanvasElement>()
const loading = ref(false)

// 当前验证码字符
let currentCaptcha = ''
// 倒计时
const countdown = ref(15)
const countdownText = ref('15s')
let countdownTimer: ReturnType<typeof setInterval> | null = null

const loginForm = reactive({
  username: '',
  password: '',
  captchaInput: ''
})

const validateCaptcha = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('请输入验证码'))
  } else if (value.toUpperCase() !== currentCaptcha.toUpperCase()) {
    callback(new Error('验证码错误，请重新输入'))
  } else {
    callback()
  }
}

const loginRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  captchaInput: [
    { required: true, validator: validateCaptcha, trigger: 'blur' }
  ]
}

// 生成随机字符（去掉易混淆的字符：0 O o 1 l I i）
function randomChar(): string {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  return chars[Math.floor(Math.random() * chars.length)]
}

// 随机颜色
function randomColor(min: number, max: number): string {
  const r = Math.floor(Math.random() * (max - min) + min)
  const g = Math.floor(Math.random() * (max - min) + min)
  const b = Math.floor(Math.random() * (max - min) + min)
  return `rgb(${r},${g},${b})`
}

// 绘制验证码
function drawCaptcha() {
  const canvas = captchaCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  const w = canvas.width
  const h = canvas.height

  // 背景
  ctx.fillStyle = '#f0f2f8'
  ctx.fillRect(0, 0, w, h)

  // 生成4位验证码
  currentCaptcha = Array.from({ length: 4 }, randomChar).join('')

  // 干扰线（5条）
  for (let i = 0; i < 5; i++) {
    ctx.strokeStyle = randomColor(150, 220)
    ctx.lineWidth = 1
    ctx.beginPath()
    ctx.moveTo(Math.random() * w, Math.random() * h)
    ctx.lineTo(Math.random() * w, Math.random() * h)
    ctx.stroke()
  }

  // 干扰点（30个）
  for (let i = 0; i < 30; i++) {
    ctx.fillStyle = randomColor(150, 220)
    ctx.beginPath()
    ctx.arc(Math.random() * w, Math.random() * h, 1, 0, Math.PI * 2)
    ctx.fill()
  }

  // 绘制字符
  const charWidth = w / 5
  for (let i = 0; i < 4; i++) {
    ctx.font = `bold ${20 + Math.random() * 6}px Arial`
    ctx.fillStyle = randomColor(30, 120)
    ctx.textBaseline = 'middle'
    // 随机旋转
    const angle = (Math.random() - 0.5) * 0.5
    ctx.save()
    ctx.translate(charWidth * (i + 0.8), h / 2)
    ctx.rotate(angle)
    ctx.fillText(currentCaptcha[i], 0, 0)
    ctx.restore()
  }
}

// 刷新验证码并重置倒计时
function refreshCaptcha() {
  drawCaptcha()
  loginForm.captchaInput = ''
  countdown.value = 15
  countdownText.value = '15s'
}

// 启动倒计时
function startCountdown() {
  if (countdownTimer) clearInterval(countdownTimer)
  countdown.value = 15
  countdownText.value = '15s'
  countdownTimer = setInterval(() => {
    countdown.value--
    countdownText.value = `${countdown.value}s`
    if (countdown.value <= 0) {
      refreshCaptcha()
    }
  }, 1000)
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const success = await userStore.login({
        username: loginForm.username,
        password: loginForm.password
      })
      if (success) {
        ElMessage.success('登录成功')
        router.push('/home')
      } else {
        ElMessage.error('用户名或密码错误')
        refreshCaptcha()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '登录失败')
      refreshCaptcha()
    } finally {
      loading.value = false
    }
  })
}

onMounted(async () => {
  await nextTick()
  drawCaptcha()
  startCountdown()
})

onUnmounted(() => {
  if (countdownTimer) clearInterval(countdownTimer)
})
</script>

<style scoped lang="scss">
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: url('/backgroud.png') center center / cover no-repeat;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.25);
  }
}

.login-box {
  width: 440px;
  padding: 44px 40px 36px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.25);
  position: relative;
  z-index: 1;
}

.login-header {
  text-align: center;
  margin-bottom: 36px;

  .logo-icon {
    margin-bottom: 14px;
  }

  h1 {
    font-size: 26px;
    font-weight: 700;
    color: #1a1a2e;
    margin-bottom: 6px;
    letter-spacing: 1px;
  }

  p {
    font-size: 13px;
    color: #aab0c0;
    letter-spacing: 0.5px;
  }
}

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 22px;
  }

  :deep(.el-input__wrapper) {
    border-radius: 8px;
    box-shadow: 0 0 0 1px #dcdfe6;
    transition: box-shadow 0.2s;

    &:hover {
      box-shadow: 0 0 0 1px #c0c4cc;
    }

    &.is-focus {
      box-shadow: 0 0 0 2px #667eea !important;
    }
  }
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;

  .captcha-input {
    flex: 1;
  }

  .captcha-canvas-wrap {
    flex-shrink: 0;
    cursor: pointer;
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid #dcdfe6;
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    transition: border-color 0.2s;

    &:hover {
      border-color: #667eea;
    }

    canvas {
      display: block;
    }

    .captcha-hint {
      font-size: 10px;
      color: #909399;
      background: #f5f7fa;
      width: 100%;
      text-align: center;
      padding: 1px 0;
      line-height: 1.4;
    }
  }
}

.login-button {
  width: 100%;
  height: 46px;
  font-size: 16px;
  letter-spacing: 2px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  margin-top: 4px;
  transition: opacity 0.2s, transform 0.1s;

  &:hover {
    opacity: 0.92;
    transform: translateY(-1px);
  }

  &:active {
    transform: translateY(0);
  }
}

.login-footer {
  text-align: center;
  margin-top: 24px;

  .footer-tip {
    font-size: 12px;
    color: #c0c4cc;

    &::before {
      content: '🔒 ';
    }
  }
}
</style>
