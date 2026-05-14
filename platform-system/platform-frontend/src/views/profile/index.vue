<template>
  <div class="profile-container">
    <!-- 顶部横幅 -->
    <div class="profile-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <div class="avatar-section">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :before-upload="beforeAvatarUpload"
            :on-success="handleAvatarSuccess"
            action="#"
            :http-request="uploadAvatar"
          >
            <div class="avatar-wrapper">
              <img v-if="avatarUrl" :src="avatarUrl" class="avatar-img" />
              <div v-else class="avatar-placeholder">
                <span>{{ userInitials }}</span>
              </div>
              <div class="avatar-overlay">
                <el-icon><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </div>
          </el-upload>
          <div class="user-meta">
            <h2>{{ form.nickname || form.username }}</h2>
            <p class="user-role">
              <el-tag type="success" effect="dark" round>{{ userRole }}</el-tag>
            </p>
            <p class="user-dept">
              <el-icon><OfficeBuilding /></el-icon> {{ form.dept || '研发部' }}
            </p>
          </div>
        </div>
        <div class="banner-stats">
          <div class="stat-item">
            <span class="stat-num">{{ stats.loginDays }}</span>
            <span class="stat-label">登录天数</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ stats.operations }}</span>
            <span class="stat-label">操作次数</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ stats.lastLogin }}</span>
            <span class="stat-label">上次登录</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="profile-body">
      <el-row :gutter="20">
        <!-- 左侧：基本信息 + 密码修改 -->
        <el-col :span="16">
          <el-card class="info-card" shadow="never">
            <template #header>
              <div class="card-header">
                <el-icon color="#409EFF"><User /></el-icon>
                <span>基本信息</span>
                <el-tag v-if="infoSaved" type="success" size="small" style="margin-left: 8px">已保存</el-tag>
              </div>
            </template>
            <el-form
              ref="infoFormRef"
              :model="form"
              :rules="infoRules"
              label-width="90px"
              class="info-form"
            >
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="用户名" prop="username">
                    <el-input v-model="form.username" disabled prefix-icon="User">
                      <template #prefix><el-icon><User /></el-icon></template>
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="昵称" prop="nickname">
                    <el-input v-model="form.nickname" placeholder="请输入昵称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="邮箱" prop="email">
                    <el-input v-model="form.email" placeholder="请输入邮箱">
                      <template #prefix><el-icon><Message /></el-icon></template>
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="手机号" prop="phone">
                    <el-input v-model="form.phone" placeholder="请输入手机号">
                      <template #prefix><el-icon><Phone /></el-icon></template>
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="部门" prop="dept">
                    <el-select v-model="form.dept" placeholder="请选择部门" style="width:100%">
                      <el-option v-for="d in depts" :key="d" :label="d" :value="d" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="职位" prop="position">
                    <el-input v-model="form.position" placeholder="请输入职位" />
                  </el-form-item>
                </el-col>
                <el-col :span="24">
                  <el-form-item label="个人简介">
                    <el-input
                      v-model="form.bio"
                      type="textarea"
                      :rows="3"
                      placeholder="介绍一下自己..."
                      maxlength="200"
                      show-word-limit
                    />
                  </el-form-item>
                </el-col>
              </el-row>
              <div class="form-actions">
                <el-button type="primary" @click="saveInfo" :loading="saving">
                  <el-icon><Check /></el-icon> 保存修改
                </el-button>
                <el-button @click="resetInfo">重置</el-button>
              </div>
            </el-form>
          </el-card>

          <!-- 密码修改 -->
          <el-card class="info-card" shadow="never" style="margin-top:16px">
            <template #header>
              <div class="card-header">
                <el-icon color="#E6A23C"><Lock /></el-icon>
                <span>修改密码</span>
              </div>
            </template>
            <el-form
              ref="pwdFormRef"
              :model="pwdForm"
              :rules="pwdRules"
              label-width="90px"
            >
              <el-row :gutter="16">
                <el-col :span="16">
                  <el-form-item label="当前密码" prop="oldPwd">
                    <el-input
                      v-model="pwdForm.oldPwd"
                      type="password"
                      placeholder="请输入当前密码"
                      show-password
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="16">
                  <el-form-item label="新密码" prop="newPwd">
                    <el-input
                      v-model="pwdForm.newPwd"
                      type="password"
                      placeholder="8-20位，含字母和数字"
                      show-password
                    />
                    <div class="pwd-strength">
                      <span>密码强度：</span>
                      <el-progress
                        :percentage="pwdStrength.percent"
                        :color="pwdStrength.color"
                        :stroke-width="6"
                        style="width:200px;display:inline-block"
                      />
                      <span :style="{color: pwdStrength.color, marginLeft:'8px'}">{{ pwdStrength.label }}</span>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :span="16">
                  <el-form-item label="确认密码" prop="confirmPwd">
                    <el-input
                      v-model="pwdForm.confirmPwd"
                      type="password"
                      placeholder="再次输入新密码"
                      show-password
                    />
                  </el-form-item>
                </el-col>
              </el-row>
              <div class="form-actions">
                <el-button type="warning" @click="changePwd" :loading="pwdSaving">
                  <el-icon><Key /></el-icon> 修改密码
                </el-button>
              </div>
            </el-form>
          </el-card>
        </el-col>

        <!-- 右侧：活动日志 + 安全信息 -->
        <el-col :span="8">
          <!-- 安全状态 -->
          <el-card class="security-card" shadow="never">
            <template #header>
              <div class="card-header">
                <el-icon color="#67C23A"><Lock /></el-icon>
                <span>安全状态</span>
              </div>
            </template>
            <div class="security-items">
              <div class="security-item" v-for="item in securityItems" :key="item.label">
                <div class="security-left">
                  <el-icon :color="item.done ? '#67C23A' : '#F56C6C'">
                    <component :is="item.done ? 'CircleCheck' : 'CircleClose'" />
                  </el-icon>
                  <span>{{ item.label }}</span>
                </div>
                <el-tag :type="item.done ? 'success' : 'danger'" size="small" effect="light">
                  {{ item.done ? '已设置' : '未设置' }}
                </el-tag>
              </div>
            </div>
            <div class="security-score">
              <el-progress
                type="dashboard"
                :percentage="securityScore"
                :color="securityScoreColor"
                :width="100"
              >
                <template #default="{ percentage }">
                  <div class="score-label">
                    <span class="score-num">{{ percentage }}</span>
                    <span class="score-unit">分</span>
                  </div>
                </template>
              </el-progress>
              <p>安全评分</p>
            </div>
          </el-card>

          <!-- 登录日志 -->
          <el-card class="log-card" shadow="never" style="margin-top:16px">
            <template #header>
              <div class="card-header">
                <el-icon color="#909399"><Clock /></el-icon>
                <span>最近登录</span>
              </div>
            </template>
            <div class="log-list">
              <div class="log-item" v-for="(log, idx) in loginLogs" :key="idx">
                <div class="log-dot" :class="idx === 0 ? 'active' : ''"></div>
                <div class="log-content">
                  <p class="log-time">{{ log.time }}</p>
                  <p class="log-detail">
                    <el-icon><Location /></el-icon> {{ log.location }}
                    <span class="log-device">{{ log.device }}</span>
                  </p>
                  <p class="log-status">
                    <el-tag :type="log.success ? 'success' : 'danger'" size="small">
                      {{ log.success ? '成功' : '失败' }}
                    </el-tag>
                  </p>
                </div>
              </div>
            </div>
          </el-card>

          <!-- 偏好设置 -->
          <el-card shadow="never" style="margin-top:16px">
            <template #header>
              <div class="card-header">
                <el-icon color="#909399"><Star /></el-icon>
                <span>个人偏好</span>
              </div>
            </template>
            <div class="pref-items">
              <div class="pref-item">
                <span>消息通知</span>
                <el-switch v-model="prefs.notify" active-color="#409EFF" />
              </div>
              <div class="pref-item">
                <span>邮件提醒</span>
                <el-switch v-model="prefs.email" active-color="#409EFF" />
              </div>
              <div class="pref-item">
                <span>操作声音</span>
                <el-switch v-model="prefs.sound" />
              </div>
              <div class="pref-item">
                <span>紧凑模式</span>
                <el-switch v-model="prefs.compact" />
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  User, Message, Phone, OfficeBuilding, Camera,
  Check, Lock, Key, CircleCheck, CircleClose,
  Clock, Location, Star
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// ===== 头像 =====
const avatarUrl = ref<string>('')
const userInitials = computed(() => {
  const name = form.nickname || form.username || 'U'
  return name.slice(0, 2).toUpperCase()
})

const beforeAvatarUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) ElMessage.error('只能上传图片文件')
  if (!isLt2M) ElMessage.error('图片大小不能超过 2MB')
  return isImage && isLt2M
}

const handleAvatarSuccess = (res: any) => {
  avatarUrl.value = res.data?.url || ''
}

const uploadAvatar = async (options: any) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    avatarUrl.value = e.target?.result as string
    ElMessage.success('头像更新成功')
  }
  reader.readAsDataURL(options.file)
}

// ===== 用户信息表单 =====
const depts = ['研发部', '运营部', '销售部', '采购部', '仓储部', '物流部', '财务部', '人事部']
const userRole = ref('系统管理员')

const form = reactive({
  username: userStore.userInfo?.username || 'admin',
  nickname: userStore.userInfo?.nickname || '管理员',
  email: 'admin@platform.com',
  phone: '138****8888',
  dept: '研发部',
  position: '系统管理员',
  bio: '负责供应链平台系统的管理与维护工作'
})

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const infoFormRef = ref()
const saving = ref(false)
const infoSaved = ref(false)

const saveInfo = async () => {
  await infoFormRef.value?.validate()
  saving.value = true
  setTimeout(() => {
    saving.value = false
    infoSaved.value = true
    ElMessage.success('个人信息已保存')
    setTimeout(() => { infoSaved.value = false }, 3000)
  }, 800)
}

const resetInfo = () => {
  form.nickname = userStore.userInfo?.nickname || '管理员'
  form.email = 'admin@platform.com'
  form.phone = '138****8888'
  form.dept = '研发部'
  form.position = '系统管理员'
  form.bio = '负责供应链平台系统的管理与维护工作'
}

// ===== 密码修改 =====
const pwdFormRef = ref()
const pwdSaving = ref(false)

const pwdForm = reactive({
  oldPwd: '',
  newPwd: '',
  confirmPwd: ''
})

const validateConfirm = (_: any, value: string, callback: Function) => {
  if (value !== pwdForm.newPwd) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPwd: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPwd: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, max: 20, message: '密码长度8-20位', trigger: 'blur' }
  ],
  confirmPwd: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const pwdStrength = computed(() => {
  const pwd = pwdForm.newPwd
  if (!pwd) return { percent: 0, color: '#eee', label: '' }
  let score = 0
  if (pwd.length >= 8) score += 25
  if (pwd.length >= 12) score += 25
  if (/[a-z]/.test(pwd) && /[A-Z]/.test(pwd)) score += 25
  if (/\d/.test(pwd) && /[^a-zA-Z0-9]/.test(pwd)) score += 25
  if (score <= 25) return { percent: score, color: '#F56C6C', label: '弱' }
  if (score <= 50) return { percent: score, color: '#E6A23C', label: '中' }
  if (score <= 75) return { percent: score, color: '#409EFF', label: '强' }
  return { percent: 100, color: '#67C23A', label: '极强' }
})

const changePwd = async () => {
  await pwdFormRef.value?.validate()
  pwdSaving.value = true
  setTimeout(() => {
    pwdSaving.value = false
    pwdForm.oldPwd = ''
    pwdForm.newPwd = ''
    pwdForm.confirmPwd = ''
    ElMessage.success('密码修改成功，下次登录生效')
  }, 800)
}

// ===== 统计 =====
const stats = reactive({
  loginDays: 128,
  operations: 3647,
  lastLogin: '今天'
})

// ===== 安全评分 =====
const securityItems = reactive([
  { label: '绑定手机号', done: true },
  { label: '绑定邮箱', done: true },
  { label: '开启双因素认证', done: false },
  { label: '定期修改密码', done: true }
])

const securityScore = computed(() => {
  const done = securityItems.filter(i => i.done).length
  return Math.round((done / securityItems.length) * 100)
})

const securityScoreColor = computed(() => {
  if (securityScore.value >= 80) return '#67C23A'
  if (securityScore.value >= 60) return '#E6A23C'
  return '#F56C6C'
})

// ===== 登录日志 =====
const loginLogs = reactive([
  { time: '2026-02-26 17:50:46', location: '北京市', device: 'Chrome/Windows', success: true },
  { time: '2026-02-25 09:23:11', location: '北京市', device: 'Chrome/Windows', success: true },
  { time: '2026-02-24 14:05:33', location: '上海市', device: 'Safari/macOS', success: true },
  { time: '2026-02-23 08:11:09', location: '未知位置', device: 'Unknown', success: false },
  { time: '2026-02-22 18:40:22', location: '北京市', device: 'Chrome/Windows', success: true }
])

// ===== 偏好设置 =====
const prefs = reactive({
  notify: true,
  email: true,
  sound: false,
  compact: false
})
</script>

<style scoped>
.profile-container {
  min-height: 100%;
  background: #f5f7fa;
}

/* 顶部横幅 */
.profile-banner {
  position: relative;
  height: 180px;
  overflow: hidden;
  border-radius: 0 0 16px 16px;
}

.banner-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #1a2f5e 0%, #0d6efd 50%, #6610f2 100%);
}

.banner-bg::before {
  content: '';
  position: absolute;
  inset: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
}

.banner-content {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-wrapper {
  position: relative;
  width: 90px;
  height: 90px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid rgba(255,255,255,0.5);
  cursor: pointer;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  color: #fff;
}

.avatar-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.user-meta h2 {
  margin: 0 0 8px;
  color: #fff;
  font-size: 22px;
  font-weight: 700;
}

.user-dept {
  margin: 6px 0 0;
  color: rgba(255,255,255,0.75);
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.banner-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  text-align: center;
  color: #fff;
}

.stat-num {
  display: block;
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.stat-label {
  display: block;
  font-size: 12px;
  opacity: 0.75;
  margin-top: 4px;
}

/* 内容区 */
.profile-body {
  padding: 20px;
}

.info-card, .security-card, .log-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.info-form {
  padding-top: 8px;
}

.form-actions {
  margin-top: 8px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 12px;
}

.pwd-strength {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
  font-size: 12px;
  color: #666;
}

/* 安全状态 */
.security-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.security-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.security-score {
  text-align: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.security-score p {
  margin: 8px 0 0;
  color: #909399;
  font-size: 13px;
}

.score-label {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 2px;
}

.score-num {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.score-unit {
  font-size: 12px;
  color: #909399;
}

/* 登录日志 */
.log-list {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.log-item {
  display: flex;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px dashed #f0f0f0;
  position: relative;
}

.log-item:last-child {
  border-bottom: none;
}

.log-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #dcdfe6;
  flex-shrink: 0;
  margin-top: 5px;
}

.log-dot.active {
  background: #409EFF;
  box-shadow: 0 0 0 3px rgba(64,158,255,0.2);
}

.log-content p {
  margin: 0 0 3px;
  font-size: 12px;
}

.log-time {
  color: #303133;
  font-weight: 500;
}

.log-detail {
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}

.log-device {
  margin-left: 8px;
  color: #c0c4cc;
}

/* 偏好设置 */
.pref-items {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.pref-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #606266;
}
</style>
