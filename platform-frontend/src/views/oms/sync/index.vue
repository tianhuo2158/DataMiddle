<template>
  <div class="sync-container">
    <!-- OMS 监控统计 -->
    <el-row :gutter="16" class="stat-row" v-if="statistics">
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.totalOrders ?? '-' }}</div>
            <div class="stat-label">总订单数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value warning">{{ statistics.pendingOrders ?? '-' }}</div>
            <div class="stat-label">待处理订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value danger">{{ statistics.exceptionOrders ?? '-' }}</div>
            <div class="stat-label">异常订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value success">{{ statistics.todayOrders ?? '-' }}</div>
            <div class="stat-label">今日订单</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 左侧：手动触发同步 -->
      <el-col :span="12">
        <el-card shadow="never" class="action-card">
          <template #header>
            <span class="card-title">
              <el-icon><Refresh /></el-icon>
              库存同步
            </span>
          </template>

          <!-- 平台连接测试 -->
          <div class="section">
            <div class="section-title">平台连接测试</div>
            <el-row :gutter="10" align="middle">
              <el-col :span="14">
                <el-select v-model="testPlatform" placeholder="选择平台" style="width: 100%">
                  <el-option v-for="p in platforms" :key="p" :label="p" :value="p" />
                </el-select>
              </el-col>
              <el-col :span="10">
                <el-button type="primary" @click="handleTestConnection" :loading="testLoading" style="width: 100%">
                  测试连接
                </el-button>
              </el-col>
            </el-row>
            <div v-if="testResult" class="test-result" :class="testResult.success ? 'success' : 'error'">
              {{ testResult.message }}
            </div>
          </div>

          <el-divider />

          <!-- 推送库存 -->
          <div class="section">
            <div class="section-title">推送库存到平台</div>
            <el-form :model="pushForm" label-width="90px">
              <el-form-item label="目标平台">
                <el-select v-model="pushForm.platformCode" placeholder="选择平台" style="width: 100%">
                  <el-option v-for="p in platforms" :key="p" :label="p" :value="p" />
                </el-select>
              </el-form-item>
              <el-form-item label="同步类型">
                <el-radio-group v-model="pushForm.syncType">
                  <el-radio value="FULL">全量同步</el-radio>
                  <el-radio value="DELTA">增量同步</el-radio>
                  <el-radio value="MANUAL">手动同步</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="强制同步">
                <el-switch v-model="pushForm.force" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handlePushStock" :loading="pushLoading" style="width: 100%">
                  <el-icon><Upload /></el-icon>
                  推送库存
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-divider />

          <!-- 定时同步触发 -->
          <div class="section">
            <div class="section-title">触发定时同步任务</div>
            <el-row :gutter="10">
              <el-col :span="14">
                <el-select v-model="scheduledMode" style="width: 100%">
                  <el-option label="手动触发" value="MANUAL" />
                  <el-option label="全量同步" value="FULL" />
                  <el-option label="增量同步" value="DELTA" />
                </el-select>
              </el-col>
              <el-col :span="10">
                <el-button type="warning" @click="handleScheduledSync" :loading="scheduledLoading" style="width: 100%">
                  <el-icon><Timer /></el-icon>
                  立即执行
                </el-button>
              </el-col>
            </el-row>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：订单处理 -->
      <el-col :span="12">
        <el-card shadow="never" class="action-card">
          <template #header>
            <span class="card-title">
              <el-icon><List /></el-icon>
              订单处理
            </span>
          </template>

          <!-- 批量处理待处理订单 -->
          <div class="section">
            <div class="section-title">批量处理待处理订单</div>
            <el-row :gutter="10" align="middle">
              <el-col :span="14">
                <el-input-number
                  v-model="batchLimit"
                  :min="1"
                  :max="200"
                  controls-position="right"
                  style="width: 100%"
                />
              </el-col>
              <el-col :span="10">
                <el-button type="primary" @click="handleBatchProcess" :loading="batchLoading" style="width: 100%">
                  <el-icon><Check /></el-icon>
                  批量处理
                </el-button>
              </el-col>
            </el-row>
            <div class="tip-text">每次最多处理 200 笔待处理订单</div>
          </div>

          <el-divider />

          <!-- 待处理订单列表 -->
          <div class="section">
            <div class="section-title">
              待处理订单
              <el-button type="primary" link @click="loadPendingOrders">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
            <el-table
              :data="pendingOrders"
              :show-header="true"
              size="small"
              max-height="300"
              style="width: 100%"
            >
              <el-table-column prop="id" label="ID" width="60" />
              <el-table-column prop="omsOrderNo" label="OMS单号" show-overflow-tooltip />
              <el-table-column prop="platformType" label="平台" width="80" />
              <el-table-column label="操作" width="80" align="center">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="handleProcessOrder(row.id)">
                    处理
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="pendingOrders.length === 0" class="empty-tip">暂无待处理订单</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 支持的平台 -->
    <el-card shadow="never" style="margin-top: 16px;" v-if="platforms.length > 0">
      <template #header><span>支持的同步平台</span></template>
      <el-space wrap>
        <el-tag v-for="p in platforms" :key="p" size="large">{{ p }}</el-tag>
      </el-space>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Upload, Timer, List, Check } from '@element-plus/icons-vue'
import request from '@/utils/request'

const statistics = ref<any>(null)
const platforms = ref<string[]>([])

const testPlatform = ref('')
const testLoading = ref(false)
const testResult = ref<{ success: boolean; message: string } | null>(null)

const pushForm = reactive({
  platformCode: '',
  syncType: 'MANUAL' as string,
  force: false,
  batchSize: 100
})
const pushLoading = ref(false)

const scheduledMode = ref('MANUAL')
const scheduledLoading = ref(false)

const batchLimit = ref(50)
const batchLoading = ref(false)

const pendingOrders = ref<any[]>([])

const loadStatistics = async () => {
  try {
    const res = await request<any>({ url: '/oms/monitor/statistics', method: 'get' })
    if (res && res.data) statistics.value = res.data
  } catch {}
}

const loadPlatforms = async () => {
  try {
    const res = await request<string[]>({ url: '/oms/stock/sync/platforms', method: 'get' })
    if (res && Array.isArray(res.data)) platforms.value = res.data
  } catch {}
}

const loadPendingOrders = async () => {
  try {
    const res = await request<any[]>({ url: '/oms/monitor/pending-orders', method: 'get', params: { limit: 20 } })
    if (res && Array.isArray(res.data)) pendingOrders.value = res.data
  } catch {}
}

const handleTestConnection = async () => {
  if (!testPlatform.value) { ElMessage.warning('请选择平台'); return }
  testLoading.value = true
  testResult.value = null
  try {
    const res = await request<any>({ url: '/oms/stock/sync/test', method: 'get', params: { platform: testPlatform.value } })
    testResult.value = { success: true, message: `平台 ${testPlatform.value} 连接成功` }
    if (res?.data?.message) testResult.value.message = res.data.message
  } catch {
    testResult.value = { success: false, message: `平台 ${testPlatform.value} 连接失败，请检查配置` }
  } finally {
    testLoading.value = false
  }
}

const handlePushStock = async () => {
  if (!pushForm.platformCode) { ElMessage.warning('请选择目标平台'); return }
  pushLoading.value = true
  try {
    await request({ url: '/oms/stock/sync/push', method: 'post', data: pushForm })
    ElMessage.success('库存推送任务已提交')
  } catch {
    ElMessage.error('推送失败')
  } finally {
    pushLoading.value = false
  }
}

const handleScheduledSync = async () => {
  scheduledLoading.value = true
  try {
    await request({ url: '/oms/stock/sync/scheduled', method: 'post', params: { syncMode: scheduledMode.value } })
    ElMessage.success('同步任务已触发')
    loadStatistics()
  } catch {
    ElMessage.error('触发失败')
  } finally {
    scheduledLoading.value = false
  }
}

const handleBatchProcess = async () => {
  batchLoading.value = true
  try {
    const res = await request<any>({
      url: '/oms/monitor/batch-process-pending',
      method: 'post',
      params: { limit: batchLimit.value }
    })
    const count = res?.data?.processedCount ?? res?.data ?? '批量'
    ElMessage.success(`成功处理 ${count} 笔订单`)
    loadPendingOrders()
    loadStatistics()
  } catch {
    ElMessage.error('批量处理失败')
  } finally {
    batchLoading.value = false
  }
}

const handleProcessOrder = async (orderId: number) => {
  try {
    await request({ url: `/oms/monitor/process-order/${orderId}`, method: 'post' })
    ElMessage.success('订单处理成功')
    loadPendingOrders()
  } catch {
    ElMessage.error('处理失败')
  }
}

onMounted(() => {
  loadStatistics()
  loadPlatforms()
  loadPendingOrders()
})
</script>

<style scoped lang="scss">
.sync-container {
  padding: 20px;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  .stat-item {
    text-align: center;
    padding: 8px 0;

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #409eff;

      &.warning { color: #e6a23c; }
      &.danger  { color: #f56c6c; }
      &.success { color: #67c23a; }
    }

    .stat-label {
      font-size: 13px;
      color: #909399;
      margin-top: 6px;
    }
  }
}

.action-card {
  .card-title {
    display: flex;
    align-items: center;
    gap: 6px;
    font-weight: 600;
  }

  .section {
    margin-bottom: 8px;

    .section-title {
      font-size: 13px;
      color: #606266;
      font-weight: 600;
      margin-bottom: 12px;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
  }
}

.test-result {
  margin-top: 8px;
  padding: 8px 12px;
  border-radius: 4px;
  font-size: 13px;

  &.success {
    background: #f0f9eb;
    color: #67c23a;
    border: 1px solid #e1f3d8;
  }

  &.error {
    background: #fef0f0;
    color: #f56c6c;
    border: 1px solid #fde2e2;
  }
}

.tip-text {
  margin-top: 6px;
  font-size: 12px;
  color: #c0c4cc;
}

.empty-tip {
  text-align: center;
  color: #c0c4cc;
  font-size: 13px;
  padding: 20px 0;
}
</style>
