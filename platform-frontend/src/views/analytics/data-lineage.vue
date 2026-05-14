<template>
  <div class="analytics-page">
    <!-- 头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">
          <el-icon class="title-icon"><Share /></el-icon>
          数据血缘 &amp; ETL 监控台
        </h2>
        <el-tag :type="dorisOnline ? 'success' : 'danger'" size="small" effect="dark">
          Doris {{ dorisOnline ? '已连接' : '未连接' }}
        </el-tag>
      </div>
      <div class="header-actions">
        <el-button size="small" type="warning" :icon="VideoPlay" :loading="triggering" @click="handleTriggerFull">
          触发全量同步
        </el-button>
        <el-button size="small" :icon="Refresh" :loading="loading" @click="loadAll">刷新状态</el-button>
      </div>
    </div>

    <!-- Doris 状态横幅 -->
    <el-alert
      v-if="!dorisOnline"
      title="Doris 数据源未连接 — 分析接口将返回 Mock 数据。请检查后端 application.yml 中 doris 数据源配置是否正确。"
      type="warning" :closable="false" show-icon class="doris-alert"
    />
    <el-alert
      v-else
      title="Doris 已连接 (localhost:9030) — ODS 层数据同步正常，所有分析接口返回真实数据。"
      type="success" :closable="false" show-icon class="doris-alert"
    />

    <!-- 概要统计卡片 -->
    <el-row :gutter="12" class="summary-row">
      <el-col :span="4" v-for="s in summaryCards" :key="s.label">
        <div class="summary-card" :class="s.cls">
          <div class="summary-val">{{ s.value }}</div>
          <div class="summary-label">{{ s.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 架构流程图 -->
    <div class="lineage-card">
      <div class="chart-title">数据流向（湖仓一体架构）</div>
      <div class="flow-chart">
        <div class="flow-group">
          <div class="flow-group-label">业务系统</div>
          <div class="flow-node node-source" v-for="src in sourceSystems" :key="src.name">
            <el-icon><component :is="src.icon" /></el-icon>
            <span>{{ src.name }}</span>
          </div>
        </div>
        <div class="flow-arrow"><span class="arrow-label">ETL调度<br/>(定时)</span></div>
        <div class="flow-group">
          <div class="flow-group-label">ODS 接入层</div>
          <div class="flow-node node-ods" v-for="tbl in odsTables" :key="tbl.name"
            :class="{ 'node-ok': tbl.status === 'SUCCESS', 'node-warn': tbl.status === 'RUNNING', 'node-error': tbl.status === 'FAILED' }">
            <span class="node-dot"></span>
            <span>{{ tbl.name }}</span>
          </div>
        </div>
        <div class="flow-arrow"><span class="arrow-label">DWD/DWS<br/>(宽表)</span></div>
        <div class="flow-group">
          <div class="flow-group-label">ADS 应用层</div>
          <div class="flow-node node-ads" v-for="api in adsApis" :key="api.name">
            <el-icon><DataLine /></el-icon>
            <span>{{ api.name }}</span>
          </div>
        </div>
        <div class="flow-arrow"><span class="arrow-label">REST API<br/>(/analytics/*)</span></div>
        <div class="flow-group">
          <div class="flow-group-label">前端大屏</div>
          <div class="flow-node node-frontend" v-for="page in frontendPages" :key="page.name">
            <el-icon><Monitor /></el-icon>
            <span>{{ page.name }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- ETL 同步状态表 -->
    <div class="chart-card table-wrap">
      <div class="chart-title-row">
        <span class="chart-title">ODS 表同步状态</span>
        <span class="sync-time">最后检查: {{ lastCheckTime }}</span>
      </div>
      <el-table :data="etlStatusData" size="small" stripe class="data-table">
        <el-table-column label="ODS 表名" prop="tableName" width="220" />
        <el-table-column label="触发方式" prop="triggerType" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.triggerType === 'MANUAL' ? 'warning' : 'info'">
              {{ row.triggerType || 'SCHEDULER' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="同步行数" prop="syncedRows" align="right" width="90" />
        <el-table-column label="失败行数" prop="failedRows" align="right" width="80">
          <template #default="{ row }">
            <span :class="row.failedRows > 0 ? 'delay-warn' : 'delay-ok'">{{ row.failedRows ?? 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="耗时(ms)" prop="durationMs" align="right" width="90" />
        <el-table-column label="最后同步时间" prop="lastSyncTime" width="165" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="center">
          <template #default="{ row }">
            <el-button size="small" link type="primary" @click="openHistory(row.tableName)">历史</el-button>
            <el-button size="small" link type="warning" :loading="triggeringTable === row.tableName" @click="handleTriggerTable(row.tableName)">同步</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 实时日志 + API 清单 两列 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="14">
        <div class="chart-card log-card">
          <div class="chart-title-row">
            <span class="chart-title">实时步骤日志</span>
            <el-button size="small" link :icon="Refresh" @click="loadRecentLogs">刷新</el-button>
          </div>
          <div class="log-list">
            <div v-for="log in recentLogs" :key="log.id" class="log-item" :class="'log-' + (log.level || 'INFO').toLowerCase()">
              <span class="log-time">{{ formatTime(log.createTime) }}</span>
              <span class="log-table">[{{ log.tableName }}]</span>
              <span class="log-step" v-if="log.step">{{ log.step }} →</span>
              <span class="log-msg">{{ log.message }}</span>
            </div>
            <div v-if="!recentLogs.length" class="log-empty">暂无日志数据</div>
          </div>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="chart-card api-card">
          <div class="chart-title">Analytics API 接口清单</div>
          <div class="api-list">
            <div class="api-item" v-for="api in apiList" :key="api.path">
              <el-tag :type="api.method === 'POST' ? 'warning' : 'info'" size="small" class="method-tag">{{ api.method }}</el-tag>
              <span class="api-path">{{ api.path }}</span>
              <span class="api-desc">{{ api.desc }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 同步历史抽屉 -->
    <el-drawer v-model="historyDrawer" :title="'同步历史 — ' + historyTable" size="600px" direction="rtl">
      <el-table :data="historyData" size="small" stripe>
        <el-table-column label="时间" prop="createTime" width="165" />
        <el-table-column label="类型" prop="syncType" width="80" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="同步行" prop="syncedRows" align="right" width="80" />
        <el-table-column label="耗时" prop="durationMs" align="right" width="70">
          <template #default="{ row }">{{ row.durationMs ? row.durationMs + 'ms' : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="60" align="center">
          <template #default="{ row }">
            <el-button size="small" link type="primary" @click="openDetail(row.id)">明细</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 步骤明细 -->
      <div v-if="detailData.length" class="detail-section">
        <div class="chart-title" style="margin-top:16px">步骤明细</div>
        <div class="log-list">
          <div v-for="d in detailData" :key="d.id" class="log-item" :class="'log-' + (d.level || 'INFO').toLowerCase()">
            <span class="log-time">{{ formatTime(d.createTime) }}</span>
            <span class="log-step" v-if="d.step">{{ d.step }} →</span>
            <span class="log-msg">{{ d.message }}</span>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Share, Refresh, DataLine, Monitor, VideoPlay } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  getDorisStatus,
  getEtlAllStatus,
  getEtlSummary,
  getEtlHistory,
  getEtlDetail,
  getEtlRecentLogs,
  triggerEtlSync
} from '../../api/analytics'

const loading = ref(false)
const triggering = ref(false)
const triggeringTable = ref('')
const dorisOnline = ref(false)
const etlStatusData = ref<any[]>([])
const lastCheckTime = ref('-')
const summary = ref<any>({})
const recentLogs = ref<any[]>([])
const historyDrawer = ref(false)
const historyTable = ref('')
const historyData = ref<any[]>([])
const detailData = ref<any[]>([])

const sourceSystems = [
  { name: '库存模块', icon: 'Box' }, { name: '销售模块', icon: 'ShoppingCart' },
  { name: '采购模块', icon: 'Goods' }, { name: 'Mall模块', icon: 'ShoppingBag' }
]

const odsTables = computed(() => {
  const names = [
    'ods_tb_stock', 'ods_tb_sales_order', 'ods_tb_purchase_order',
    'ods_mall_order', 'ods_tb_presale_order', 'ods_mall_member'
  ]
  return names.map(name => {
    const found = etlStatusData.value.find((d: any) => d.tableName === name)
    return { name, status: found?.status || 'PENDING' }
  })
})

const adsApis = [
  { name: '销售趋势视图' }, { name: '库存ABC视图' },
  { name: '供应商排名视图' }, { name: '会员RFM视图' }
]

const frontendPages = [
  { name: '销售总览大屏' }, { name: '库存分析大屏' },
  { name: '采购分析大屏' }, { name: '数据血缘视图' }
]

const apiList = [
  { path: '/analytics/etl/status', desc: '所有表同步状态', method: 'GET' },
  { path: '/analytics/etl/summary', desc: '概要统计', method: 'GET' },
  { path: '/analytics/etl/history', desc: '表同步历史', method: 'GET' },
  { path: '/analytics/etl/detail', desc: '任务步骤明细', method: 'GET' },
  { path: '/analytics/etl/recent-logs', desc: '实时步骤日志', method: 'GET' },
  { path: '/analytics/etl/trigger', desc: '手动触发同步', method: 'POST' },
  { path: '/analytics/sales/trend', desc: '销售日趋势', method: 'GET' },
  { path: '/analytics/sales/overview', desc: '销售概览环比', method: 'GET' },
  { path: '/analytics/inventory/abc', desc: '库存ABC分类', method: 'GET' },
  { path: '/analytics/purchase/supplier-rank', desc: '供应商排名', method: 'GET' },
]

const summaryCards = computed(() => [
  { label: '总任务数', value: summary.value.total ?? '-', cls: 'card-total' },
  { label: '成功', value: summary.value.success ?? '-', cls: 'card-success' },
  { label: '失败', value: summary.value.failed ?? '-', cls: 'card-fail' },
  { label: '运行中', value: summary.value.running ?? '-', cls: 'card-running' },
  { label: '待执行', value: summary.value.pending ?? '-', cls: 'card-pending' },
  { label: '成功率', value: summary.value.successRate != null ? summary.value.successRate + '%' : '-', cls: 'card-rate' },
])

function statusType(status: string) {
  if (status === 'SUCCESS') return 'success'
  if (status === 'FAILED') return 'danger'
  if (status === 'RUNNING') return 'warning'
  if (status === 'SKIPPED') return 'info'
  return 'info'
}

function statusText(status: string) {
  const map: Record<string, string> = {
    SUCCESS: '成功', FAILED: '失败', RUNNING: '运行中',
    PENDING: '待执行', SKIPPED: '已跳过', DORIS_UNAVAILABLE: 'Doris离线'
  }
  return map[status] || status
}

function formatTime(t: string) {
  if (!t) return '-'
  return t.replace('T', ' ').substring(0, 19)
}

async function loadAll() {
  loading.value = true
  try {
    await Promise.all([checkDoris(), loadEtlStatus(), loadSummary(), loadRecentLogs()])
    lastCheckTime.value = new Date().toLocaleTimeString()
  } finally {
    loading.value = false
  }
}

async function checkDoris() {
  try {
    const res: any = await getDorisStatus()
    dorisOnline.value = res.data?.dorisAvailable ?? false
  } catch { dorisOnline.value = false }
}

async function loadEtlStatus() {
  try {
    const res: any = await getEtlAllStatus()
    etlStatusData.value = res.data || []
  } catch { etlStatusData.value = [] }
}

async function loadSummary() {
  try {
    const res: any = await getEtlSummary()
    summary.value = res.data || {}
  } catch { summary.value = {} }
}

async function loadRecentLogs() {
  try {
    const res: any = await getEtlRecentLogs(30)
    recentLogs.value = res.data || []
  } catch { recentLogs.value = [] }
}

async function openHistory(tableName: string) {
  historyTable.value = tableName
  historyDrawer.value = true
  detailData.value = []
  try {
    const res: any = await getEtlHistory(tableName, 15)
    historyData.value = res.data || []
  } catch { historyData.value = [] }
}

async function openDetail(syncLogId: number) {
  try {
    const res: any = await getEtlDetail(syncLogId)
    detailData.value = res.data || []
  } catch { detailData.value = [] }
}

async function handleTriggerFull() {
  triggering.value = true
  try {
    await triggerEtlSync(undefined, 'admin')
    ElMessage.success('全量同步已触发，请稍后刷新状态')
    setTimeout(loadAll, 2000)
  } catch (e: any) {
    ElMessage.error('触发失败：' + (e.message || '未知错误'))
  } finally {
    triggering.value = false
  }
}

async function handleTriggerTable(tableName: string) {
  triggeringTable.value = tableName
  try {
    await triggerEtlSync(tableName, 'admin')
    ElMessage.success(tableName + ' 同步已触发')
    setTimeout(loadAll, 2000)
  } catch (e: any) {
    ElMessage.error('触发失败：' + (e.message || '未知错误'))
  } finally {
    triggeringTable.value = ''
  }
}

onMounted(loadAll)
</script>

<style scoped>
.analytics-page { padding: 16px; background: #0d1421; min-height: 100%; color: #e0e0e0; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.header-left { display: flex; align-items: center; gap: 10px; }
.header-actions { display: flex; gap: 8px; }
.page-title { font-size: 18px; font-weight: 600; color: #fff; margin: 0; display: flex; align-items: center; gap: 6px; }
.title-icon { color: #6dc8ec; font-size: 20px; }
.doris-alert { margin-bottom: 12px; border-radius: 8px; }

/* 概要统计 */
.summary-row { margin-bottom: 14px; }
.summary-card { background: #141d30; border-radius: 8px; padding: 12px 10px; text-align: center; border: 1px solid #1e2d45; }
.summary-val { font-size: 22px; font-weight: 700; margin-bottom: 4px; }
.summary-label { font-size: 11px; color: #888; }
.card-total .summary-val { color: #8ab4f8; }
.card-success .summary-val { color: #5ad8a6; }
.card-fail .summary-val { color: #e8684a; }
.card-running .summary-val { color: #f6bd16; }
.card-pending .summary-val { color: #aaa; }
.card-rate .summary-val { color: #b37feb; }

/* 数据流向图 */
.lineage-card { background: #141d30; border-radius: 10px; padding: 16px; margin-bottom: 16px; }
.chart-title { font-size: 14px; font-weight: 600; color: #ccc; margin-bottom: 14px; }
.chart-title-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.sync-time { font-size: 12px; color: #666; }
.flow-chart { display: flex; align-items: center; gap: 0; overflow-x: auto; padding-bottom: 4px; }
.flow-group { display: flex; flex-direction: column; gap: 8px; min-width: 130px; }
.flow-group-label { font-size: 11px; color: #5b8ff9; font-weight: 600; text-align: center; margin-bottom: 4px; border-bottom: 1px solid #1e3060; padding-bottom: 4px; }
.flow-node { display: flex; align-items: center; gap: 6px; padding: 6px 10px; border-radius: 6px; font-size: 12px; cursor: default; }
.node-source { background: #1a2540; color: #8ab4f8; border: 1px solid #2a4080; }
.node-ods { background: #1a2d1a; color: #8ee8b0; border: 1px solid #2a5a2a; }
.node-ods.node-ok { border-color: #5ad8a6; }
.node-ods.node-warn { border-color: #f6bd16; color: #f6bd16; }
.node-ods.node-error { border-color: #e8684a; color: #e8684a; }
.node-ads { background: #221a3a; color: #b8a0e8; border: 1px solid #442a6a; }
.node-frontend { background: #1a2a2d; color: #6dc8ec; border: 1px solid #2a4a5a; }
.node-dot { width: 6px; height: 6px; border-radius: 50%; background: currentColor; flex-shrink: 0; }
.flow-arrow { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 0 8px; flex-shrink: 0; }
.flow-arrow::before { content: ''; width: 30px; height: 2px; background: linear-gradient(90deg, #2a4080, #5b8ff9); margin-bottom: 4px; }
.flow-arrow::after { content: '▶'; color: #5b8ff9; font-size: 12px; margin-top: -16px; margin-left: 24px; }
.arrow-label { font-size: 10px; color: #5b8ff9; text-align: center; line-height: 1.3; margin-top: 4px; }

/* ETL 表格 */
.chart-card { background: #141d30; border-radius: 10px; padding: 14px 16px; }
.table-wrap { margin-bottom: 0; }
:deep(.el-table) { background: transparent !important; color: #ccc; }
:deep(.el-table th) { background: #1a2540 !important; color: #aaa; font-size: 12px; }
:deep(.el-table tr) { background: transparent !important; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background: rgba(255,255,255,0.03) !important; }
:deep(.el-table td) { border-bottom: 1px solid #1e2d45 !important; font-size: 12px; }
.delay-ok { color: #5ad8a6; }
.delay-warn { color: #e8684a; }

/* 实时日志 */
.log-card { height: 280px; display: flex; flex-direction: column; }
.log-list { flex: 1; overflow-y: auto; display: flex; flex-direction: column; gap: 4px; font-size: 12px; font-family: monospace; }
.log-item { display: flex; gap: 6px; align-items: baseline; line-height: 1.5; padding: 2px 0; border-bottom: 1px solid #1a2335; }
.log-item.log-error { color: #e8684a; }
.log-item.log-warn { color: #f6bd16; }
.log-item.log-info { color: #ccc; }
.log-time { color: #555; flex-shrink: 0; font-size: 11px; }
.log-table { color: #5b8ff9; flex-shrink: 0; }
.log-step { color: #b8a0e8; flex-shrink: 0; }
.log-msg { flex: 1; word-break: break-all; }
.log-empty { color: #555; text-align: center; padding: 20px 0; }

/* API 清单 */
.api-card { height: 280px; overflow: hidden; }
.api-list { display: flex; flex-direction: column; gap: 6px; overflow-y: auto; max-height: 240px; }
.api-item { display: flex; align-items: center; gap: 6px; font-size: 12px; }
.method-tag { font-size: 10px; flex-shrink: 0; min-width: 38px; text-align: center; }
.api-path { color: #6dc8ec; font-family: monospace; flex: 1; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.api-desc { color: #aaa; width: 90px; flex-shrink: 0; font-size: 11px; }

/* 历史抽屉 */
.detail-section { margin-top: 12px; }
:deep(.el-drawer) { background: #0d1421 !important; color: #ccc; }
:deep(.el-drawer__header) { color: #ccc; background: #141d30; margin-bottom: 12px; }
:deep(.el-drawer .el-table) { background: transparent !important; color: #ccc; }
:deep(.el-drawer .el-table th) { background: #1a2540 !important; color: #aaa; }
:deep(.el-drawer .el-table tr) { background: transparent !important; }
:deep(.el-drawer .el-table td) { border-bottom: 1px solid #1e2d45 !important; font-size: 12px; }
</style>
