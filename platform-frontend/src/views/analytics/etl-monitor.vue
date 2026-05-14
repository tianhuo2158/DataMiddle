<template>
  <div class="etl-monitor">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="summary-row">
      <el-col :span="4">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-num">{{ summary.total }}</div>
          <div class="stat-label">同步任务总数</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card success" shadow="hover">
          <div class="stat-num">{{ summary.success }}</div>
          <div class="stat-label">上次成功</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card danger" shadow="hover">
          <div class="stat-num">{{ summary.failed }}</div>
          <div class="stat-label">失败</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card warning" shadow="hover">
          <div class="stat-num">{{ summary.running }}</div>
          <div class="stat-label">运行中</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card info" shadow="hover">
          <div class="stat-num">{{ summary.successRate }}%</div>
          <div class="stat-label">成功率</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <div class="action-col">
          <el-button type="primary" :icon="Refresh" @click="triggerFullSync" :loading="triggerLoading">
            手动全量同步
          </el-button>
          <el-button :icon="RefreshRight" @click="loadData" :loading="loading" style="margin-top:8px">
            刷新状态
          </el-button>
          <div class="auto-refresh">
            <el-switch v-model="autoRefresh" active-text="自动刷新(10s)" />
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 主内容区：左侧任务列表 + 右侧日志详情 -->
    <el-row :gutter="16" style="margin-top:16px">
      <!-- 左：ODS表同步状态 -->
      <el-col :span="14">
        <el-card>
          <template #header>
            <span class="card-title">
              <el-icon><List /></el-icon> ODS表同步状态
            </span>
          </template>
          <el-table
            :data="syncList"
            stripe
            border
            size="small"
            highlight-current-row
            @row-click="onRowClick"
            style="cursor:pointer"
          >
            <el-table-column prop="tableName" label="ODS表" width="200" />
            <el-table-column prop="syncType" label="类型" width="90">
              <template #default="{row}">
                <el-tag :type="row.syncType === 'FULL' ? 'warning' : 'info'" size="small">
                  {{ row.syncType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{row}">
                <el-tag :type="statusType(row.status)" size="small">
                  <el-icon v-if="row.status === 'RUNNING'" class="spin"><Loading /></el-icon>
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="syncedRows" label="同步行数" width="80" align="right" />
            <el-table-column prop="lastSyncTime" label="上次同步" width="140">
              <template #default="{row}">
                {{ formatTime(row.lastSyncTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{row}">
                <el-button
                  size="small" type="primary" link
                  @click.stop="triggerSingleSync(row.tableName)"
                  :loading="singleLoading === row.tableName"
                >
                  同步
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右：实时步骤日志 -->
      <el-col :span="10">
        <el-card class="log-card">
          <template #header>
            <span class="card-title">
              <el-icon><Document /></el-icon>
              实时日志
              <span v-if="selectedTable" class="log-table-name">— {{ selectedTable }}</span>
            </span>
          </template>
          <div class="log-container" ref="logContainer">
            <div
              v-for="(log, idx) in recentLogs"
              :key="idx"
              :class="['log-line', 'log-' + log.level?.toLowerCase()]"
            >
              <span class="log-time">{{ formatTimeShort(log.createTime) }}</span>
              <span class="log-step" v-if="log.step">[{{ log.step }}]</span>
              <span class="log-table">{{ log.tableName }}</span>
              <span class="log-msg">{{ log.message }}</span>
            </div>
            <div v-if="!recentLogs.length" class="log-empty">暂无日志，触发同步后这里会实时显示处理过程</div>
          </div>
        </el-card>

        <!-- 错误详情 -->
        <el-card style="margin-top:12px" v-if="selectedRow?.errorMsg">
          <template #header>
            <span class="card-title error-title">
              <el-icon><Warning /></el-icon> 错误详情 — {{ selectedRow.tableName }}
            </span>
          </template>
          <el-alert :title="selectedRow.errorMsg" type="error" :closable="false" show-icon />
        </el-card>
      </el-col>
    </el-row>

    <!-- 同步历史弹窗 -->
    <el-dialog v-model="historyVisible" :title="'同步历史 — ' + historyTable" width="800px">
      <el-table :data="historyList" size="small" stripe border>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="syncedRows" label="同步行数" width="90" />
        <el-table-column prop="durationMs" label="耗时(ms)" width="90" />
        <el-table-column prop="triggerType" label="触发方式" width="90" />
        <el-table-column prop="lastSyncTime" label="同步时间" width="160">
          <template #default="{row}">{{ formatTime(row.lastSyncTime) }}</template>
        </el-table-column>
        <el-table-column prop="errorMsg" label="错误" show-overflow-tooltip />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, RefreshRight, List, Document, Warning, Loading } from '@element-plus/icons-vue'
import request from '../../utils/request'

const loading = ref(false)
const triggerLoading = ref(false)
const singleLoading = ref('')
const autoRefresh = ref(true)
const syncList = ref<any[]>([])
const summary = ref({ total: 0, success: 0, failed: 0, running: 0, pending: 0, successRate: 0 })
const recentLogs = ref<any[]>([])
const selectedRow = ref<any>(null)
const selectedTable = ref('')
const historyVisible = ref(false)
const historyTable = ref('')
const historyList = ref<any[]>([])
const logContainer = ref<HTMLElement | null>(null)

let timer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  loadData()
  timer = setInterval(() => {
    if (autoRefresh.value) loadData()
  }, 10000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

async function loadData() {
  loading.value = true
  try {
    const [statusRes, summaryRes, logsRes] = await Promise.all([
      request({ url: '/analytics/etl/status', method: 'get' }),
      request({ url: '/analytics/etl/summary', method: 'get' }),
      request({ url: '/analytics/etl/recent-logs', method: 'get', params: { limit: 80 } })
    ])
    syncList.value = (statusRes as any)?.data || []
    summary.value = (summaryRes as any)?.data || summary.value
    recentLogs.value = ((logsRes as any)?.data || []).reverse()
    // 刷新后滚动日志到底部
    nextTick(() => scrollLogToBottom())
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

async function triggerFullSync() {
  triggerLoading.value = true
  try {
    const res = await request({ url: '/analytics/etl/trigger', method: 'post', data: { tableName: 'all', operator: 'manual' } }) as any
    ElMessage.success(res?.message || '全量同步已启动，请稍后刷新查看结果')
    setTimeout(loadData, 3000)
  } catch (e) {
    ElMessage.error('触发失败，请检查服务状态')
  } finally {
    triggerLoading.value = false
  }
}

async function triggerSingleSync(tableName: string) {
  singleLoading.value = tableName
  try {
    await request({ url: '/analytics/etl/trigger', method: 'post', data: { tableName, operator: 'manual' } })
    ElMessage.success(`${tableName} 同步已启动`)
    setTimeout(loadData, 2000)
  } catch (e) {
    ElMessage.error('触发失败')
  } finally {
    singleLoading.value = ''
  }
}

async function onRowClick(row: any) {
  selectedRow.value = row
  selectedTable.value = row.tableName
  // 加载该表历史
  historyTable.value = row.tableName
  try {
    const res = await request({ url: '/analytics/etl/history', method: 'get', params: { tableName: row.tableName, limit: 15 } }) as any
    historyList.value = res?.data || []
    historyVisible.value = true
  } catch (e) { /* ignore */ }
}

function statusType(status: string) {
  const map: Record<string, string> = {
    SUCCESS: 'success', FAILED: 'danger', RUNNING: 'warning',
    PENDING: 'info', SKIPPED: 'info'
  }
  return map[status] || 'info'
}

function formatTime(t: string | null) {
  if (!t) return '-'
  return t.replace('T', ' ').substring(0, 19)
}

function formatTimeShort(t: string | null) {
  if (!t) return ''
  const s = t.replace('T', ' ')
  return s.substring(11, 19)
}

function scrollLogToBottom() {
  if (logContainer.value) {
    logContainer.value.scrollTop = logContainer.value.scrollHeight
  }
}
</script>

<style scoped>
.etl-monitor { padding: 16px; }

.summary-row .el-card { text-align: center; }
.stat-card { border-radius: 8px; }
.stat-card.success { border-top: 3px solid #67c23a; }
.stat-card.danger  { border-top: 3px solid #f56c6c; }
.stat-card.warning { border-top: 3px solid #e6a23c; }
.stat-card.info    { border-top: 3px solid #409eff; }

.stat-num { font-size: 28px; font-weight: 700; color: #303133; }
.stat-label { font-size: 12px; color: #909399; margin-top: 4px; }

.action-col { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; }
.auto-refresh { margin-top: 12px; }

.card-title { font-size: 14px; font-weight: 600; display: flex; align-items: center; gap: 6px; }
.log-table-name { color: #409eff; font-weight: normal; }
.error-title { color: #f56c6c; }

.log-card .el-card__body { padding: 8px; }
.log-container {
  height: 420px; overflow-y: auto; background: #1a1a2e;
  border-radius: 6px; padding: 10px; font-family: monospace;
}
.log-line {
  display: flex; gap: 8px; font-size: 12px; line-height: 1.8;
  border-bottom: 1px solid rgba(255,255,255,0.05); padding: 1px 0;
}
.log-line.log-error { background: rgba(245,108,108,0.15); }
.log-line.log-warn  { background: rgba(230,162,60,0.15); }
.log-time  { color: #6c8ebf; min-width: 54px; }
.log-step  { color: #c9a226; min-width: 80px; }
.log-table { color: #7ec8e3; min-width: 120px; }
.log-msg   { color: #d4d4d4; flex: 1; word-break: break-all; }
.log-line.log-error .log-msg { color: #ff6b6b; }
.log-line.log-warn  .log-msg { color: #ffa94d; }
.log-empty { color: #555; text-align: center; padding: 40px; }

.spin { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
</style>
