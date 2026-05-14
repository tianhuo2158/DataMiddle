<template>
  <div class="quota-dashboard">
    <!-- 顶部标题栏 -->
    <div class="dashboard-header">
      <div class="header-left">
        <h2 class="dashboard-title">
          <el-icon class="title-icon"><Monitor /></el-icon>
          虚拟仓配额实时监控大屏
        </h2>
        <el-tag :type="wsConnected ? 'success' : 'danger'" size="small" class="ws-tag">
          <el-icon style="margin-right:3px"><Connection /></el-icon>
          {{ wsConnected ? 'WebSocket 已连接' : 'WebSocket 未连接' }}
        </el-tag>
        <span class="update-time" v-if="lastUpdateTime">最后更新: {{ lastUpdateTime }}</span>
      </div>
      <div class="header-right">
        <el-button size="small" :icon="Refresh" :loading="polling" @click="manualRefresh">手动刷新</el-button>
        <el-button size="small" :type="wsConnected ? 'danger' : 'primary'" @click="toggleWs">
          {{ wsConnected ? '断开 WebSocket' : '连接 WebSocket' }}
        </el-button>
      </div>
    </div>

    <!-- 顶部 KPI 卡片 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :span="6">
        <div class="kpi-card kpi-blue">
          <div class="kpi-icon"><el-icon :size="28"><DataAnalysis /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">配额记录总数</div>
            <div class="kpi-value">{{ dashboard.totalRecords || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card kpi-green">
          <div class="kpi-icon"><el-icon :size="28"><CircleCheck /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">总配额数</div>
            <div class="kpi-value">{{ (dashboard.totalQuota || 0).toLocaleString() }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card kpi-orange">
          <div class="kpi-icon"><el-icon :size="28"><Lock /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">已使用配额</div>
            <div class="kpi-value">{{ (dashboard.totalUsed || 0).toLocaleString() }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card" :class="(dashboard.availableRate || 100) < 20 ? 'kpi-red' : 'kpi-teal'">
          <div class="kpi-icon"><el-icon :size="28"><TrendCharts /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">可用率</div>
            <div class="kpi-value">{{ dashboard.availableRate || '100' }}%</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 状态分布 + 预警列表 -->
    <el-row :gutter="16" class="middle-row">
      <!-- 配额健康度分布 -->
      <el-col :span="8">
        <div class="panel-card">
          <div class="panel-title">配额健康度分布</div>
          <div class="health-chart">
            <div class="health-item critical">
              <div class="health-bar-wrap">
                <div class="health-bar" :style="{ width: healthPercent('critical') + '%' }"></div>
              </div>
              <div class="health-info">
                <span class="health-label">危险 (≤5%)</span>
                <span class="health-count">{{ dashboard.criticalCount || 0 }}</span>
              </div>
            </div>
            <div class="health-item warn">
              <div class="health-bar-wrap">
                <div class="health-bar" :style="{ width: healthPercent('warn') + '%' }"></div>
              </div>
              <div class="health-info">
                <span class="health-label">预警 (5-20%)</span>
                <span class="health-count">{{ dashboard.warnCount || 0 }}</span>
              </div>
            </div>
            <div class="health-item healthy">
              <div class="health-bar-wrap">
                <div class="health-bar" :style="{ width: healthPercent('healthy') + '%' }"></div>
              </div>
              <div class="health-info">
                <span class="health-label">健康 (>20%)</span>
                <span class="health-count">{{ dashboard.healthyCount || 0 }}</span>
              </div>
            </div>
          </div>
          <!-- 使用率圆环 -->
          <div class="gauge-wrap">
            <div class="gauge-ring" :style="gaugeStyle">
              <div class="gauge-inner">
                <div class="gauge-pct">{{ dashboard.usageRate || 0 }}%</div>
                <div class="gauge-sub">使用率</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 实时告警列表 -->
      <el-col :span="16">
        <div class="panel-card">
          <div class="panel-title">
            实时预警配额
            <el-badge :value="alertList.length" :max="99" type="danger" v-if="alertList.length > 0" class="alert-badge" />
          </div>
          <el-table :data="alertList" size="small" height="280" stripe
                    :row-class-name="alertRowClass"
                    empty-text="暂无预警配额">
            <el-table-column prop="activityId" label="活动ID" width="80" />
            <el-table-column prop="productId" label="商品ID" width="80" />
            <el-table-column prop="warehouseId" label="仓库ID" width="80" />
            <el-table-column label="可用配额" width="90">
              <template #default="{ row }">
                <el-tag type="danger" size="small">{{ row.availableQuota }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="剩余比例" width="100">
              <template #default="{ row }">
                <div class="progress-cell">
                  <el-progress :percentage="row.remainPercent || 0"
                               :status="row.remainPercent <= 5 ? 'exception' : 'warning'"
                               :stroke-width="6"
                               :show-text="false" style="flex:1" />
                  <span class="pct-text">{{ row.remainPercent }}%</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.remainPercent <= 5 ? 'danger' : 'warning'" size="small">
                  {{ row.remainPercent <= 5 ? '危险' : '预警' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>

    <!-- WebSocket 消息日志 -->
    <el-row :gutter="16" class="log-row">
      <el-col :span="24">
        <div class="panel-card">
          <div class="panel-title" style="display:flex;justify-content:space-between;align-items:center">
            <span>WebSocket 推送日志</span>
            <el-button size="small" text @click="wsLogs = []">清空</el-button>
          </div>
          <div class="ws-log-wrap">
            <div v-for="(log, idx) in wsLogs" :key="idx" class="ws-log-item" :class="log.type">
              <span class="log-time">{{ log.time }}</span>
              <span class="log-msg">{{ log.msg }}</span>
            </div>
            <div class="log-empty" v-if="wsLogs.length === 0">等待 WebSocket 推送数据...</div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Monitor, Connection, DataAnalysis, CircleCheck, Lock, TrendCharts } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE_URL = '/api'
const WS_URL = `${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}/api/ws/websocket`

// ======================== state ========================
const wsConnected = ref(false)
const lastUpdateTime = ref('')
const polling = ref(false)
const dashboard = ref<Record<string, any>>({})
const alertList = ref<any[]>([])
const wsLogs = ref<Array<{ time: string; msg: string; type: string }>>([])

let ws: WebSocket | null = null
let stompClient: any = null
let reconnectTimer: ReturnType<typeof setTimeout> | null = null

// ======================== computed ========================
const gaugeStyle = computed(() => {
  const pct = dashboard.value.usageRate || 0
  const deg = Math.round(pct * 3.6)
  const color = pct >= 90 ? '#f56c6c' : pct >= 70 ? '#e6a23c' : '#67c23a'
  return {
    background: `conic-gradient(${color} ${deg}deg, #2a2f3e ${deg}deg)`
  }
})

function healthPercent(type: 'critical' | 'warn' | 'healthy') {
  const total = dashboard.value.totalRecords || 1
  const map: Record<string, string> = { critical: 'criticalCount', warn: 'warnCount', healthy: 'healthyCount' }
  return Math.round(((dashboard.value[map[type]] || 0) / total) * 100)
}

function alertRowClass({ row }: { row: any }) {
  return row.remainPercent <= 5 ? 'critical-row' : 'warn-row'
}

// ======================== WebSocket (SockJS + STOMP) ========================
function connectWs() {
  if (wsConnected.value) return
  try {
    // 使用原生 WebSocket 连接 SockJS 端点（轮询方式降级）
    // 直接使用 STOMP over WebSocket
    const sockUrl = `${location.protocol}//${location.host}/api/ws`
    appendLog('info', `Connecting to ${sockUrl} ...`)

    // 动态加载 sockjs-client 和 @stomp/stompjs（CDN 或 npm）
    // 这里使用 axios 轮询作为降级方案，同时尝试 native WebSocket
    startPolling()
    tryNativeWs()
  } catch (e) {
    appendLog('error', 'Connect failed: ' + e)
  }
}

function tryNativeWs() {
  try {
    const wsProto = location.protocol === 'https:' ? 'wss' : 'ws'
    const wsEndpoint = `${wsProto}://${location.host}/api/ws/websocket`
    ws = new WebSocket(wsEndpoint)

    ws.onopen = () => {
      wsConnected.value = true
      appendLog('success', 'WebSocket connected')
      // STOMP CONNECT frame
      ws!.send('CONNECT\naccept-version:1.2\nheart-beat:10000,10000\n\n\0')
    }

    ws.onmessage = (evt) => {
      const data = evt.data as string
      if (data.startsWith('CONNECTED')) {
        appendLog('info', 'STOMP CONNECTED, subscribing...')
        // Subscribe to quota-dashboard topic
        ws!.send('SUBSCRIBE\nid:sub-0\ndestination:/topic/quota-dashboard\n\n\0')
        ws!.send('SUBSCRIBE\nid:sub-1\ndestination:/topic/quota-alert\n\n\0')
        return
      }
      if (data.startsWith('MESSAGE')) {
        const bodyStart = data.indexOf('\n\n')
        if (bodyStart !== -1) {
          const body = data.substring(bodyStart + 2).replace('\0', '')
          try {
            const payload = JSON.parse(body)
            handlePush(payload)
          } catch {
            appendLog('info', 'Received: ' + body.substring(0, 80))
          }
        }
      }
    }

    ws.onerror = () => {
      wsConnected.value = false
      appendLog('error', 'WebSocket error, falling back to polling')
    }

    ws.onclose = () => {
      wsConnected.value = false
      appendLog('warn', 'WebSocket disconnected')
      scheduleReconnect()
    }
  } catch (e) {
    appendLog('warn', 'Native WS not available, using polling')
  }
}

function handlePush(payload: any) {
  lastUpdateTime.value = payload.pushTime || new Date().toLocaleTimeString()

  if (payload.type === 'ALERT') {
    alertList.value = payload.alerts || []
    appendLog('warn', `Alert pushed: ${payload.alertCount} items`)
  } else {
    // DASHBOARD or MANUAL
    dashboard.value = payload
    if (payload.criticalItems) {
      alertList.value = payload.criticalItems || []
    }
    appendLog('success', `Dashboard updated: ${payload.totalRecords} records, usage ${payload.usageRate}%`)
  }
}

function scheduleReconnect() {
  if (reconnectTimer) clearTimeout(reconnectTimer)
  reconnectTimer = setTimeout(() => {
    if (!wsConnected.value) tryNativeWs()
  }, 5000)
}

function toggleWs() {
  if (wsConnected.value) {
    disconnectWs()
  } else {
    connectWs()
  }
}

function disconnectWs() {
  if (ws) {
    ws.close()
    ws = null
  }
  wsConnected.value = false
  if (reconnectTimer) { clearTimeout(reconnectTimer); reconnectTimer = null }
  appendLog('info', 'WebSocket disconnected by user')
}

// ======================== HTTP polling fallback ========================
let pollingTimer: ReturnType<typeof setInterval> | null = null

function startPolling() {
  loadDashboard()
  loadAlerts()
  pollingTimer = setInterval(() => {
    loadDashboard()
    loadAlerts()
  }, 6000)
}

function stopPolling() {
  if (pollingTimer) { clearInterval(pollingTimer); pollingTimer = null }
}

async function loadDashboard() {
  try {
    const res = await axios.get(`${BASE_URL}/presale/quota/monitor/dashboard`)
    if (res.data?.code === 200) {
      dashboard.value = res.data.data || {}
      lastUpdateTime.value = new Date().toLocaleTimeString()
    }
  } catch (e) {
    // silent
  }
}

async function loadAlerts() {
  try {
    const res = await axios.get(`${BASE_URL}/presale/quota/alerts?thresholdPercent=10`)
    if (res.data?.code === 200) {
      alertList.value = res.data.data || []
    }
  } catch (e) {
    // silent
  }
}

async function manualRefresh() {
  polling.value = true
  try {
    await Promise.all([loadDashboard(), loadAlerts()])
    // 同时触发后端手动推送
    await axios.post(`${BASE_URL}/presale/quota/dashboard/push`)
    appendLog('success', 'Manual refresh triggered')
  } finally {
    polling.value = false
  }
}

// ======================== log ========================
function appendLog(type: string, msg: string) {
  wsLogs.value.unshift({
    time: new Date().toLocaleTimeString(),
    msg,
    type
  })
  if (wsLogs.value.length > 50) wsLogs.value.pop()
}

// ======================== lifecycle ========================
onMounted(() => {
  loadDashboard()
  loadAlerts()
  connectWs()
})

onUnmounted(() => {
  disconnectWs()
  stopPolling()
})
</script>

<style scoped>
.quota-dashboard {
  padding: 16px;
  background: #0f1117;
  min-height: 100vh;
  color: #e0e6f0;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: #1a1f2e;
  border-radius: 8px;
  border: 1px solid #2a3050;
}

.dashboard-title {
  margin: 0;
  font-size: 18px;
  color: #e0e6f0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon { color: #409eff; }
.ws-tag { margin-left: 12px; }
.update-time { margin-left: 12px; font-size: 12px; color: #7b8aa0; }

.header-right { display: flex; gap: 8px; }

/* KPI 卡片 */
.kpi-row { margin-bottom: 16px; }
.kpi-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border-radius: 8px;
  border: 1px solid #2a3050;
  transition: transform 0.2s;
}
.kpi-card:hover { transform: translateY(-2px); }
.kpi-blue  { background: linear-gradient(135deg, #1a2f5e, #1a1f2e); }
.kpi-green { background: linear-gradient(135deg, #1a3a2e, #1a1f2e); }
.kpi-orange{ background: linear-gradient(135deg, #3a2a1a, #1a1f2e); }
.kpi-teal  { background: linear-gradient(135deg, #1a3a3a, #1a1f2e); }
.kpi-red   { background: linear-gradient(135deg, #3a1a1a, #1a1f2e); }

.kpi-icon { color: #409eff; opacity: 0.85; }
.kpi-blue .kpi-icon  { color: #409eff; }
.kpi-green .kpi-icon { color: #67c23a; }
.kpi-orange .kpi-icon{ color: #e6a23c; }
.kpi-teal .kpi-icon  { color: #00d4aa; }
.kpi-red .kpi-icon   { color: #f56c6c; }

.kpi-label { font-size: 12px; color: #7b8aa0; margin-bottom: 4px; }
.kpi-value { font-size: 24px; font-weight: 700; color: #e0e6f0; }

/* 中间面板 */
.middle-row, .log-row { margin-bottom: 16px; }
.panel-card {
  background: #1a1f2e;
  border: 1px solid #2a3050;
  border-radius: 8px;
  padding: 16px;
  height: 100%;
}
.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #c0cde0;
  margin-bottom: 14px;
  padding-bottom: 8px;
  border-bottom: 1px solid #2a3050;
}

/* 健康度条 */
.health-chart { margin-bottom: 16px; }
.health-item { margin-bottom: 10px; }
.health-bar-wrap {
  background: #2a3050;
  border-radius: 4px;
  height: 10px;
  margin-bottom: 3px;
  overflow: hidden;
}
.health-item.critical .health-bar { background: #f56c6c; height: 100%; border-radius: 4px; transition: width 0.5s; }
.health-item.warn .health-bar     { background: #e6a23c; height: 100%; border-radius: 4px; transition: width 0.5s; }
.health-item.healthy .health-bar  { background: #67c23a; height: 100%; border-radius: 4px; transition: width 0.5s; }
.health-info { display: flex; justify-content: space-between; }
.health-label { font-size: 12px; color: #7b8aa0; }
.health-count { font-size: 12px; font-weight: 600; color: #c0cde0; }

/* 圆环仪表 */
.gauge-wrap { display: flex; justify-content: center; padding: 8px 0; }
.gauge-ring {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.5s;
}
.gauge-inner {
  width: 74px;
  height: 74px;
  border-radius: 50%;
  background: #1a1f2e;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.gauge-pct { font-size: 18px; font-weight: 700; color: #e0e6f0; }
.gauge-sub { font-size: 11px; color: #7b8aa0; }

/* 告警表 */
.alert-badge { margin-left: 8px; }
.progress-cell { display: flex; align-items: center; gap: 6px; }
.pct-text { font-size: 12px; color: #e6a23c; width: 32px; }

:deep(.critical-row) { background: rgba(245,108,108,0.08) !important; }
:deep(.warn-row) { background: rgba(230,162,60,0.06) !important; }
:deep(.el-table) { background: transparent; }
:deep(.el-table th) { background: #1e2438 !important; color: #8a9bb0; }
:deep(.el-table tr) { background: transparent; }
:deep(.el-table td) { color: #c0cde0; border-bottom-color: #2a3050 !important; }
:deep(.el-table--striped .el-table__row--striped td) { background: rgba(42,48,80,0.4) !important; }

/* WS 日志 */
.ws-log-wrap {
  height: 140px;
  overflow-y: auto;
  font-size: 12px;
  font-family: 'Consolas', monospace;
  background: #111520;
  border-radius: 4px;
  padding: 8px;
}
.ws-log-item { display: flex; gap: 10px; padding: 2px 0; border-bottom: 1px solid #1e2438; }
.ws-log-item.success .log-msg { color: #67c23a; }
.ws-log-item.error   .log-msg { color: #f56c6c; }
.ws-log-item.warn    .log-msg { color: #e6a23c; }
.ws-log-item.info    .log-msg { color: #7b8aa0; }
.log-time { color: #4a5a70; white-space: nowrap; }
.log-empty { color: #4a5a70; padding: 16px; text-align: center; }
</style>
