<template>
  <div class="settings-container">
    <div class="settings-header">
      <h2><el-icon><Setting /></el-icon> 系统设置</h2>
      <p>自定义您的工作台外观与行为偏好</p>
    </div>

    <el-row :gutter="20">
      <!-- 左侧导航 -->
      <el-col :span="5">
        <el-card shadow="never" class="nav-card">
          <div
            v-for="nav in navItems"
            :key="nav.id"
            :class="['nav-item', { active: activeNav === nav.id }]"
            @click="activeNav = nav.id"
          >
            <el-icon><component :is="nav.icon" /></el-icon>
            <span>{{ nav.label }}</span>
            <el-badge v-if="nav.badge" :value="nav.badge" class="nav-badge" />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧内容 -->
      <el-col :span="19">
        <!-- 主题外观 -->
        <el-card v-show="activeNav === 'theme'" shadow="never" class="settings-card">
          <template #header>
            <div class="card-header"><el-icon><Brush /></el-icon> 主题外观</div>
          </template>

          <div class="settings-section">
            <h4>主题色彩</h4>
            <div class="theme-colors">
              <div
                v-for="color in themeColors"
                :key="color.value"
                :class="['color-block', { selected: selectedColor === color.value }]"
                :style="{ background: color.gradient }"
                @click="selectColor(color.value)"
              >
                <el-icon v-if="selectedColor === color.value"><Check /></el-icon>
                <span class="color-name">{{ color.label }}</span>
              </div>
            </div>
          </div>

          <el-divider />

          <div class="settings-section">
            <h4>界面模式</h4>
            <div class="mode-cards">
              <div
                v-for="mode in displayModes"
                :key="mode.value"
                :class="['mode-card', { selected: selectedMode === mode.value }]"
                @click="selectedMode = mode.value"
              >
                <div class="mode-preview" :class="mode.value">
                  <div class="preview-sidebar"></div>
                  <div class="preview-content">
                    <div class="preview-header"></div>
                    <div class="preview-body">
                      <div class="preview-block"></div>
                      <div class="preview-block"></div>
                    </div>
                  </div>
                </div>
                <p>{{ mode.label }}</p>
                <el-icon v-if="selectedMode === mode.value" class="mode-check"><Check /></el-icon>
              </div>
            </div>
          </div>

          <el-divider />

          <div class="settings-section">
            <h4>布局设置</h4>
            <div class="layout-settings">
              <div class="setting-row">
                <span>侧边栏宽度</span>
                <el-slider v-model="layout.sidebarWidth" :min="180" :max="280" :step="10" style="width:240px" />
                <span class="setting-val">{{ layout.sidebarWidth }}px</span>
              </div>
              <div class="setting-row">
                <span>内容区圆角</span>
                <el-slider v-model="layout.borderRadius" :min="0" :max="16" :step="2" style="width:240px" />
                <span class="setting-val">{{ layout.borderRadius }}px</span>
              </div>
              <div class="setting-row">
                <span>页面动画</span>
                <el-switch v-model="layout.animation" active-color="#409EFF" />
              </div>
              <div class="setting-row">
                <span>侧边栏折叠</span>
                <el-switch v-model="layout.collapse" />
              </div>
            </div>
          </div>

          <div class="save-btn-row">
            <el-button type="primary" @click="saveTheme">保存外观设置</el-button>
            <el-button @click="resetTheme">恢复默认</el-button>
          </div>
        </el-card>

        <!-- 通知设置 -->
        <el-card v-show="activeNav === 'notify'" shadow="never" class="settings-card">
          <template #header>
            <div class="card-header"><el-icon><Bell /></el-icon> 通知设置</div>
          </template>

          <div class="notify-groups">
            <div v-for="group in notifyGroups" :key="group.title" class="notify-group">
              <h4>{{ group.title }}</h4>
              <div class="notify-items">
                <div v-for="item in group.items" :key="item.key" class="notify-item">
                  <div class="notify-info">
                    <span class="notify-label">{{ item.label }}</span>
                    <span class="notify-desc">{{ item.desc }}</span>
                  </div>
                  <div class="notify-channels">
                    <el-checkbox v-model="item.web" label="站内" border size="small" />
                    <el-checkbox v-model="item.email" label="邮件" border size="small" />
                    <el-checkbox v-model="item.sms" label="短信" border size="small" />
                  </div>
                </div>
              </div>
              <el-divider />
            </div>
          </div>

          <div class="save-btn-row">
            <el-button type="primary" @click="saveNotify">保存通知设置</el-button>
          </div>
        </el-card>

        <!-- 安全设置 -->
        <el-card v-show="activeNav === 'security'" shadow="never" class="settings-card">
          <template #header>
            <div class="card-header"><el-icon><Lock /></el-icon> 安全设置</div>
          </template>

          <div class="security-sections">
            <div class="sec-row">
              <div class="sec-info">
                <span class="sec-title">双因素认证（2FA）</span>
                <span class="sec-desc">使用 Google Authenticator 或短信验证增强账号安全</span>
              </div>
              <el-switch v-model="security.twoFactor" active-color="#67C23A" @change="toggle2FA" />
            </div>
            <el-divider />

            <div class="sec-row">
              <div class="sec-info">
                <span class="sec-title">登录设备管理</span>
                <span class="sec-desc">已授信的设备列表，可以移除可疑设备</span>
              </div>
              <el-button size="small" @click="showDevices = true">管理设备</el-button>
            </div>
            <el-divider />

            <div class="sec-row">
              <div class="sec-info">
                <span class="sec-title">自动锁屏时间</span>
                <span class="sec-desc">无操作超过设定时间后自动跳转到登录页</span>
              </div>
              <el-select v-model="security.lockTime" style="width:120px">
                <el-option label="不启用" :value="0" />
                <el-option label="15 分钟" :value="15" />
                <el-option label="30 分钟" :value="30" />
                <el-option label="1 小时" :value="60" />
              </el-select>
            </div>
            <el-divider />

            <div class="sec-row">
              <div class="sec-info">
                <span class="sec-title">IP 白名单</span>
                <span class="sec-desc">只允许白名单内的 IP 地址登录</span>
              </div>
              <el-switch v-model="security.ipWhitelist" />
            </div>
            <el-divider />

            <div class="sec-row">
              <div class="sec-info">
                <span class="sec-title">登录失败锁定</span>
                <span class="sec-desc">连续登录失败次数超限后锁定账号</span>
              </div>
              <el-select v-model="security.maxFailTimes" style="width:120px">
                <el-option label="3 次" :value="3" />
                <el-option label="5 次" :value="5" />
                <el-option label="10 次" :value="10" />
              </el-select>
            </div>
          </div>

          <div class="save-btn-row">
            <el-button type="primary" @click="saveSecurity">保存安全设置</el-button>
          </div>
        </el-card>

        <!-- 系统信息 -->
        <el-card v-show="activeNav === 'system'" shadow="never" class="settings-card">
          <template #header>
            <div class="card-header"><el-icon><Monitor /></el-icon> 系统信息</div>
          </template>

          <div class="sysinfo-grid">
            <div v-for="info in sysInfoItems" :key="info.label" class="sysinfo-item">
              <div class="sysinfo-icon" :style="{ background: info.color }">
                <el-icon><component :is="info.icon" /></el-icon>
              </div>
              <div class="sysinfo-content">
                <span class="sysinfo-label">{{ info.label }}</span>
                <span class="sysinfo-value">{{ info.value }}</span>
              </div>
            </div>
          </div>

          <el-divider />

          <div class="env-info">
            <h4>运行环境</h4>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="后端版本">v2.6.0</el-descriptions-item>
              <el-descriptions-item label="前端版本">v2.6.0</el-descriptions-item>
              <el-descriptions-item label="Java版本">JDK 17.0.9</el-descriptions-item>
              <el-descriptions-item label="Spring Boot">3.2.0</el-descriptions-item>
              <el-descriptions-item label="数据库">MySQL 8.0.35</el-descriptions-item>
              <el-descriptions-item label="MyBatis-Plus">3.5.5</el-descriptions-item>
              <el-descriptions-item label="部署方式">单机部署</el-descriptions-item>
              <el-descriptions-item label="最后更新">2026-02-26</el-descriptions-item>
            </el-descriptions>
          </div>

          <el-divider />

          <div class="sys-ops">
            <el-button type="warning" plain @click="clearCache">
              <el-icon><Delete /></el-icon> 清除缓存
            </el-button>
            <el-button type="info" plain @click="checkUpdate">
              <el-icon><Refresh /></el-icon> 检查更新
            </el-button>
            <el-button type="danger" plain @click="showBackup">
              <el-icon><Download /></el-icon> 备份数据
            </el-button>
          </div>
        </el-card>

        <!-- 数据与隐私 -->
        <el-card v-show="activeNav === 'data'" shadow="never" class="settings-card">
          <template #header>
            <div class="card-header"><el-icon><DataLine /></el-icon> 数据与隐私</div>
          </template>
          <div class="data-items">
            <div class="data-row">
              <div>
                <span class="data-title">操作日志保留时长</span>
                <p class="data-desc">超过设定时长的操作日志将被自动清除</p>
              </div>
              <el-select v-model="dataPrivacy.logRetain" style="width:120px">
                <el-option label="30 天" :value="30" />
                <el-option label="60 天" :value="60" />
                <el-option label="90 天" :value="90" />
                <el-option label="180 天" :value="180" />
              </el-select>
            </div>
            <el-divider />
            <div class="data-row">
              <div>
                <span class="data-title">数据导出格式</span>
                <p class="data-desc">默认的数据导出文件格式</p>
              </div>
              <el-radio-group v-model="dataPrivacy.exportFormat">
                <el-radio label="xlsx">Excel (.xlsx)</el-radio>
                <el-radio label="csv">CSV (.csv)</el-radio>
                <el-radio label="pdf">PDF</el-radio>
              </el-radio-group>
            </div>
            <el-divider />
            <div class="data-row">
              <div>
                <span class="data-title">允许数据统计</span>
                <p class="data-desc">允许收集匿名使用统计数据以改进产品</p>
              </div>
              <el-switch v-model="dataPrivacy.analytics" />
            </div>
          </div>
          <div class="save-btn-row">
            <el-button type="primary" @click="saveData">保存数据设置</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 设备管理弹窗 -->
    <el-dialog v-model="showDevices" title="已登录设备" width="500px">
      <div class="device-list">
        <div v-for="(dev, idx) in devices" :key="idx" class="device-item">
          <el-icon :size="28" :color="dev.current ? '#409EFF' : '#909399'">
            <Monitor v-if="dev.type==='desktop'" />
            <Phone v-else />
          </el-icon>
          <div class="device-info">
            <span class="device-name">{{ dev.name }}</span>
            <span class="device-meta">{{ dev.location }} · {{ dev.time }}</span>
          </div>
          <el-tag v-if="dev.current" type="success" size="small">当前设备</el-tag>
          <el-button v-else type="danger" size="small" plain @click="removeDevice(idx)">移除</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Setting, Brush, Bell, Lock, Monitor, DataLine,
  Check, Delete, Refresh, Download, Phone
} from '@element-plus/icons-vue'

const activeNav = ref('theme')

const navItems = [
  { id: 'theme', label: '主题外观', icon: 'Brush' },
  { id: 'notify', label: '通知设置', icon: 'Bell', badge: 3 },
  { id: 'security', label: '安全设置', icon: 'Lock' },
  { id: 'system', label: '系统信息', icon: 'Monitor' },
  { id: 'data', label: '数据与隐私', icon: 'DataLine' }
]

// ===== 主题 =====
const themeColors = [
  { value: 'blue', label: '科技蓝', gradient: 'linear-gradient(135deg, #0d6efd, #0096c7)' },
  { value: 'purple', label: '优雅紫', gradient: 'linear-gradient(135deg, #6610f2, #a855f7)' },
  { value: 'green', label: '清新绿', gradient: 'linear-gradient(135deg, #198754, #20c997)' },
  { value: 'orange', label: '活力橙', gradient: 'linear-gradient(135deg, #fd7e14, #ffc107)' },
  { value: 'red', label: '热情红', gradient: 'linear-gradient(135deg, #dc3545, #e83e8c)' },
  { value: 'dark', label: '暗黑模式', gradient: 'linear-gradient(135deg, #212529, #495057)' }
]

const displayModes = [
  { value: 'light', label: '浅色模式' },
  { value: 'dark', label: '深色模式' },
  { value: 'auto', label: '跟随系统' }
]

const selectedColor = ref('blue')
const selectedMode = ref('light')

const layout = reactive({
  sidebarWidth: 250,
  borderRadius: 8,
  animation: true,
  collapse: false
})

const selectColor = (val: string) => {
  selectedColor.value = val
}

const saveTheme = () => {
  ElMessage.success('外观设置已保存，刷新页面后生效')
}

const resetTheme = () => {
  selectedColor.value = 'blue'
  selectedMode.value = 'light'
  layout.sidebarWidth = 250
  layout.borderRadius = 8
  layout.animation = true
  layout.collapse = false
  ElMessage.info('已恢复默认设置')
}

// ===== 通知 =====
const notifyGroups = reactive([
  {
    title: '库存预警',
    items: [
      { key: 'stock_low', label: '库存不足预警', desc: '当库存低于安全库存时通知', web: true, email: true, sms: false },
      { key: 'stock_expire', label: '临期品预警', desc: '商品临近到期日时通知', web: true, email: false, sms: false }
    ]
  },
  {
    title: '订单提醒',
    items: [
      { key: 'order_new', label: '新订单通知', desc: '收到新销售/采购订单时通知', web: true, email: true, sms: true },
      { key: 'order_delay', label: '订单延迟预警', desc: '订单未按时完成时通知', web: true, email: true, sms: false }
    ]
  },
  {
    title: '系统通知',
    items: [
      { key: 'sys_update', label: '系统升级通知', desc: '有新版本可用时通知', web: true, email: false, sms: false },
      { key: 'sys_error', label: '系统异常告警', desc: '系统发生异常时紧急通知', web: true, email: true, sms: true }
    ]
  }
])

const saveNotify = () => ElMessage.success('通知设置已保存')

// ===== 安全 =====
const security = reactive({
  twoFactor: false,
  lockTime: 30,
  ipWhitelist: false,
  maxFailTimes: 5
})

const toggle2FA = (val: boolean) => {
  if (val) {
    ElMessage.success('已开启双因素认证，请绑定 Google Authenticator')
  }
}

const saveSecurity = () => ElMessage.success('安全设置已保存')

// ===== 系统信息 =====
const sysInfoItems = [
  { label: 'CPU 使用率', value: '23%', icon: 'Cpu', color: 'linear-gradient(135deg,#667eea,#764ba2)' },
  { label: '内存使用', value: '2.4 GB / 8 GB', icon: 'Histogram', color: 'linear-gradient(135deg,#f093fb,#f5576c)' },
  { label: '磁盘使用', value: '45.6 GB / 200 GB', icon: 'PieChart', color: 'linear-gradient(135deg,#4facfe,#00f2fe)' },
  { label: '系统运行时长', value: '15天 6小时', icon: 'Timer', color: 'linear-gradient(135deg,#43e97b,#38f9d7)' },
  { label: '今日接口调用', value: '12,847 次', icon: 'Connection', color: 'linear-gradient(135deg,#fa709a,#fee140)' },
  { label: '在线用户', value: '3 人', icon: 'User', color: 'linear-gradient(135deg,#a18cd1,#fbc2eb)' }
]

const clearCache = () => {
  ElMessageBox.confirm('确定要清除系统缓存吗？', '提示', { type: 'warning' }).then(() => {
    ElMessage.success('缓存已清除')
  })
}

const checkUpdate = () => {
  ElMessage.info('当前已是最新版本 v2.6.0')
}

const showBackup = () => {
  ElMessage.success('备份任务已创建，完成后将发送邮件通知')
}

// ===== 设备管理 =====
const showDevices = ref(false)
const devices = reactive([
  { type: 'desktop', name: 'Windows 11 · Chrome 121', location: '北京市', time: '当前在线', current: true },
  { type: 'desktop', name: 'macOS 14 · Safari 17', location: '上海市', time: '2026-02-25 09:00', current: false },
  { type: 'mobile', name: 'iPhone 15 · Safari', location: '北京市', time: '2026-02-23 20:30', current: false }
])

const removeDevice = (idx: number) => {
  devices.splice(idx, 1)
  ElMessage.success('已移除设备')
}

// ===== 数据隐私 =====
const dataPrivacy = reactive({
  logRetain: 90,
  exportFormat: 'xlsx',
  analytics: true
})

const saveData = () => ElMessage.success('数据设置已保存')
</script>

<style scoped>
.settings-container {
  padding: 0;
}

.settings-header {
  background: linear-gradient(135deg, #1a2f5e, #0d6efd);
  padding: 24px 28px 20px;
  border-radius: 8px 8px 0 0;
  margin-bottom: 20px;
}

.settings-header h2 {
  margin: 0 0 6px;
  color: #fff;
  font-size: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.settings-header p {
  margin: 0;
  color: rgba(255,255,255,0.7);
  font-size: 13px;
}

/* 左侧导航 */
.nav-card {
  border-radius: 8px;
  overflow: hidden;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px 16px;
  cursor: pointer;
  border-radius: 6px;
  margin-bottom: 2px;
  font-size: 14px;
  color: #606266;
  position: relative;
  transition: all 0.2s;
}

.nav-item:hover {
  background: #f0f2f5;
  color: #409EFF;
}

.nav-item.active {
  background: #ecf5ff;
  color: #409EFF;
  font-weight: 600;
}

.nav-item.active::left {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 60%;
  background: #409EFF;
  border-radius: 0 2px 2px 0;
}

.nav-badge {
  margin-left: auto;
}

/* 右侧卡片 */
.settings-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 15px;
}

/* 主题色 */
.settings-section h4 {
  margin: 0 0 14px;
  color: #303133;
  font-size: 14px;
}

.theme-colors {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.color-block {
  width: 80px;
  height: 60px;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  position: relative;
  transition: transform 0.15s;
  color: #fff;
  font-size: 12px;
}

.color-block:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
}

.color-block.selected {
  outline: 3px solid #fff;
  box-shadow: 0 0 0 5px rgba(64,158,255,0.5);
}

.color-name {
  font-size: 11px;
}

/* 显示模式 */
.mode-cards {
  display: flex;
  gap: 16px;
}

.mode-card {
  width: 120px;
  text-align: center;
  cursor: pointer;
  padding: 10px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  position: relative;
  transition: all 0.2s;
}

.mode-card:hover {
  border-color: #409EFF;
}

.mode-card.selected {
  border-color: #409EFF;
  background: #ecf5ff;
}

.mode-card p {
  margin: 8px 0 0;
  font-size: 12px;
  color: #606266;
}

.mode-check {
  position: absolute;
  top: 6px;
  right: 6px;
  color: #409EFF;
}

.mode-preview {
  height: 64px;
  border-radius: 4px;
  display: flex;
  overflow: hidden;
}

.mode-preview.light {
  background: #f5f7fa;
}

.mode-preview.dark {
  background: #1a1a2e;
}

.mode-preview.auto {
  background: linear-gradient(90deg, #1a1a2e 50%, #f5f7fa 50%);
}

.preview-sidebar {
  width: 24px;
  background: rgba(0,0,0,0.15);
}

.preview-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 4px;
}

.preview-header {
  height: 10px;
  background: rgba(0,0,0,0.1);
  border-radius: 2px;
}

.preview-body {
  flex: 1;
  display: flex;
  gap: 3px;
}

.preview-block {
  flex: 1;
  background: rgba(0,0,0,0.08);
  border-radius: 2px;
}

/* 布局设置 */
.layout-settings {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.setting-row {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 14px;
  color: #606266;
}

.setting-val {
  color: #409EFF;
  font-weight: 600;
  min-width: 50px;
}

.save-btn-row {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 12px;
}

/* 通知 */
.notify-group h4 {
  margin: 0 0 12px;
  font-size: 14px;
  color: #303133;
}

.notify-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px dashed #f0f0f0;
}

.notify-item:last-child {
  border-bottom: none;
}

.notify-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.notify-label {
  font-size: 14px;
  color: #303133;
}

.notify-desc {
  font-size: 12px;
  color: #909399;
}

.notify-channels {
  display: flex;
  gap: 8px;
}

/* 安全 */
.security-sections {
  display: flex;
  flex-direction: column;
}

.sec-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0;
}

.sec-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.sec-title {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.sec-desc {
  font-size: 12px;
  color: #909399;
}

/* 系统信息 */
.sysinfo-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.sysinfo-item {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #f8f9fa;
  padding: 14px;
  border-radius: 8px;
}

.sysinfo-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  flex-shrink: 0;
}

.sysinfo-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.sysinfo-label {
  font-size: 12px;
  color: #909399;
}

.sysinfo-value {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.sys-ops {
  display: flex;
  gap: 12px;
}

.env-info h4 {
  margin: 0 0 12px;
  font-size: 14px;
}

/* 数据隐私 */
.data-items {
  display: flex;
  flex-direction: column;
}

.data-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0;
}

.data-title {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.data-desc {
  margin: 4px 0 0;
  font-size: 12px;
  color: #909399;
}

/* 设备管理 */
.device-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.device-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.device-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.device-name {
  font-size: 14px;
  color: #303133;
}

.device-meta {
  font-size: 12px;
  color: #909399;
}
</style>
