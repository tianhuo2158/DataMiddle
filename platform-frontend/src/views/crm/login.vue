<template>
  <div class="crm-login-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="crm-login-card">
      <!-- Logo区域 -->
      <div class="crm-logo">
        <div class="crm-logo-icon">
          <svg viewBox="0 0 48 48" fill="none" width="48" height="48">
            <circle cx="24" cy="24" r="22" fill="url(#crmGrad)" opacity="0.15"/>
            <circle cx="18" cy="18" r="6" fill="url(#crmGrad)"/>
            <circle cx="32" cy="14" r="4" fill="url(#crmGrad)" opacity="0.7"/>
            <circle cx="28" cy="30" r="5" fill="url(#crmGrad)" opacity="0.85"/>
            <line x1="18" y1="18" x2="32" y2="14" stroke="url(#crmGrad)" stroke-width="1.5" opacity="0.5"/>
            <line x1="18" y1="18" x2="28" y2="30" stroke="url(#crmGrad)" stroke-width="1.5" opacity="0.5"/>
            <line x1="32" y1="14" x2="28" y2="30" stroke="url(#crmGrad)" stroke-width="1.5" opacity="0.5"/>
            <defs>
              <linearGradient id="crmGrad" x1="0" y1="0" x2="48" y2="48" gradientUnits="userSpaceOnUse">
                <stop offset="0%" stop-color="#36d1dc"/>
                <stop offset="100%" stop-color="#5b86e5"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <div class="crm-logo-text">
          <h1>CRM 客户关系管理系统</h1>
          <p>Customer Relationship Management</p>
        </div>
      </div>

      <!-- 来源标识 -->
      <div v-if="fromPlatform" class="from-platform-badge">
        <el-icon><Connection /></el-icon>
        <span>来自供应链数据中心的授权跳转</span>
      </div>

      <!-- 权限说明 -->
      <div class="auth-info-card">
        <div class="auth-info-title">
          <el-icon><InfoFilled /></el-icon>
          <span>账号与权限说明</span>
        </div>
        <ul class="auth-info-list">
          <li>CRM系统账号由<strong>供应链数据中心</strong>统一分配</li>
          <li>登录权限通过数据中心下发，无需单独注册</li>
          <li>所有CRM数据经过数据中心清洗、加工、治理后推送</li>
          <li>如需申请账号，请联系系统管理员在数据中心配置</li>
        </ul>
      </div>

      <!-- 操作区域 -->
      <div class="action-area">
        <div v-if="tokenReceived" class="sso-section">
          <div class="sso-icon">
            <el-icon size="32" color="#36d1dc"><CircleCheckFilled /></el-icon>
          </div>
          <p class="sso-text">已通过供应链数据中心身份验证</p>
          <p class="sso-user">{{ userDisplayName }}</p>
          <el-button type="primary" size="large" class="enter-btn" @click="enterCrm">
            进入 CRM 系统
          </el-button>
        </div>

        <div v-else class="manual-login-section">
          <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
            <el-form-item label="账号" prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入由数据中心分配的账号"
                prefix-icon="User"
                size="large"
              />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              登录 CRM 系统
            </el-button>
          </el-form>

          <div class="back-link" @click="goBackToPlatform">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回供应链数据中心</span>
          </div>
        </div>
      </div>

      <div class="footer-text">
        数据来源：供应链数据中心 · 版权所有
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = ref({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 判断是否来自供应链数据中心的跳转
const fromPlatform = computed(() => route.query.from === 'platform')
const tokenReceived = ref(false)
const userDisplayName = ref('')

onMounted(() => {
  const token = route.query.token as string
  if (token && token.length > 10) {
    // 来自供应链数据中心的SSO跳转，携带token
    localStorage.setItem('crm_token', token)
    tokenReceived.value = true
    // 从token中解析用户信息（实际应调用验证接口）
    const storedUser = localStorage.getItem('userInfo')
    if (storedUser) {
      try {
        const user = JSON.parse(storedUser)
        userDisplayName.value = user.realName || user.username || '授权用户'
      } catch {
        userDisplayName.value = '授权用户'
      }
    }
  }
})

const enterCrm = () => {
  // 进入CRM首页（客户画像）
  router.push('/crm/profile')
}

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    loading.value = true
    try {
      // 调用供应链数据中心的统一认证接口，获取CRM权限
      const res = await request.post('/api/auth/crm-login', {
        username: form.value.username,
        password: form.value.password,
        system: 'CRM'
      })
      if (res.data?.code === 200) {
        localStorage.setItem('crm_token', res.data.data?.token || '')
        ElMessage.success('登录成功')
        router.push('/crm/memberlist')
      } else {
        ElMessage.error(res.data?.message || '账号或密码错误，请联系管理员在数据中心配置权限')
      }
    } catch {
      ElMessage.error('登录失败，请确认账号由供应链数据中心分配')
    } finally {
      loading.value = false
    }
  })
}

const goBackToPlatform = () => {
  router.push('/home')
}
</script>

<style scoped lang="scss">
.crm-login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f1729 0%, #1a2a4a 50%, #0d1f3c 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;

  .circle {
    position: absolute;
    border-radius: 50%;
    background: linear-gradient(135deg, rgba(54,209,220,0.08), rgba(91,134,229,0.08));
    border: 1px solid rgba(54,209,220,0.06);
  }
  .circle-1 { width: 500px; height: 500px; top: -150px; right: -100px; }
  .circle-2 { width: 300px; height: 300px; bottom: -80px; left: -60px; }
  .circle-3 { width: 200px; height: 200px; top: 40%; left: 15%; }
}

.crm-login-card {
  position: relative;
  z-index: 1;
  width: 480px;
  background: rgba(255,255,255,0.04);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255,255,255,0.1);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.4);
}

.crm-logo {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 28px;

  .crm-logo-icon {
    flex-shrink: 0;
    width: 56px;
    height: 56px;
    background: rgba(54,209,220,0.1);
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1px solid rgba(54,209,220,0.2);
  }

  .crm-logo-text {
    h1 {
      font-size: 20px;
      font-weight: 700;
      color: #fff;
      margin: 0 0 4px;
      line-height: 1.2;
    }
    p {
      font-size: 12px;
      color: rgba(54,209,220,0.7);
      margin: 0;
      letter-spacing: 1px;
    }
  }
}

.from-platform-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(54,209,220,0.1);
  border: 1px solid rgba(54,209,220,0.25);
  border-radius: 8px;
  padding: 8px 12px;
  margin-bottom: 20px;
  font-size: 13px;
  color: #36d1dc;

  .el-icon { font-size: 14px; }
}

.auth-info-card {
  background: rgba(255,255,255,0.04);
  border: 1px solid rgba(255,255,255,0.08);
  border-radius: 10px;
  padding: 16px 20px;
  margin-bottom: 24px;

  .auth-info-title {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: rgba(255,255,255,0.7);
    font-weight: 600;
    margin-bottom: 10px;

    .el-icon { color: #5b86e5; }
  }

  .auth-info-list {
    list-style: none;
    padding: 0;
    margin: 0;

    li {
      font-size: 12px;
      color: rgba(255,255,255,0.45);
      padding: 3px 0;
      padding-left: 14px;
      position: relative;

      &::before {
        content: '·';
        position: absolute;
        left: 4px;
        color: rgba(54,209,220,0.5);
      }

      strong {
        color: rgba(54,209,220,0.9);
        font-weight: 600;
      }
    }
  }
}

/* SSO成功区域 */
.sso-section {
  text-align: center;
  padding: 10px 0;

  .sso-icon { margin-bottom: 12px; }

  .sso-text {
    font-size: 15px;
    color: rgba(255,255,255,0.8);
    margin: 0 0 6px;
  }

  .sso-user {
    font-size: 13px;
    color: #36d1dc;
    margin: 0 0 24px;
    font-weight: 600;
  }

  .enter-btn {
    width: 100%;
    height: 46px;
    font-size: 15px;
    font-weight: 600;
    background: linear-gradient(135deg, #36d1dc, #5b86e5);
    border: none;
    border-radius: 10px;
    letter-spacing: 1px;

    &:hover {
      background: linear-gradient(135deg, #4de0eb, #6d98f0);
      transform: translateY(-1px);
      box-shadow: 0 8px 24px rgba(54,209,220,0.3);
    }
  }
}

/* 手动登录区域 */
.manual-login-section {
  :deep(.el-form-item__label) {
    color: rgba(255,255,255,0.65);
    font-size: 13px;
  }

  :deep(.el-input__wrapper) {
    background: rgba(255,255,255,0.06);
    border: 1px solid rgba(255,255,255,0.12);
    box-shadow: none;

    &:hover { border-color: rgba(54,209,220,0.4); }
    &.is-focus { border-color: #36d1dc; }
  }

  :deep(.el-input__inner) {
    color: #fff;
    &::placeholder { color: rgba(255,255,255,0.3); }
  }

  :deep(.el-input__prefix-icon) { color: rgba(255,255,255,0.35); }
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  font-weight: 600;
  background: linear-gradient(135deg, #36d1dc, #5b86e5);
  border: none;
  border-radius: 10px;
  letter-spacing: 1px;
  margin-top: 8px;

  &:hover {
    background: linear-gradient(135deg, #4de0eb, #6d98f0);
    transform: translateY(-1px);
    box-shadow: 0 8px 24px rgba(54,209,220,0.3);
  }
}

.back-link {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  margin-top: 16px;
  font-size: 13px;
  color: rgba(255,255,255,0.4);
  cursor: pointer;
  transition: color 0.2s;

  &:hover { color: #36d1dc; }
}

.footer-text {
  text-align: center;
  font-size: 11px;
  color: rgba(255,255,255,0.2);
  margin-top: 28px;
  letter-spacing: 0.5px;
}
</style>
