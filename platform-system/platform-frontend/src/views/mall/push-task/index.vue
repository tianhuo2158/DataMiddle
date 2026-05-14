<template>
  <div class="push-task-container">
    <!-- Header -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">C4 定向推送任务</h2>
        <span class="page-desc">按会员分群定向发放优惠券 / 积分</span>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreateDialog">新建推送任务</el-button>
    </div>

    <!-- Statistics Cards -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="4" v-for="s in stats" :key="s.label">
        <div class="stat-card" :style="{ borderTopColor: s.color }">
          <div class="stat-value">{{ s.value }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="main-tabs">

      <!-- Tab 1: Task List -->
      <el-tab-pane label="推送任务列表" name="tasks">
        <!-- Filter -->
        <el-form :inline="true" :model="taskFilter" class="filter-form">
          <el-form-item label="任务名称">
            <el-input v-model="taskFilter.taskName" placeholder="请输入任务名称" clearable style="width:180px" />
          </el-form-item>
          <el-form-item label="任务类型">
            <el-select v-model="taskFilter.taskType" placeholder="全部" clearable style="width:120px">
              <el-option label="定向发券" value="COUPON" />
              <el-option label="积分赠送" value="POINTS" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="taskFilter.status" placeholder="全部" clearable style="width:130px">
              <el-option label="草稿" value="DRAFT" />
              <el-option label="待执行" value="PENDING" />
              <el-option label="执行中" value="RUNNING" />
              <el-option label="已完成" value="DONE" />
              <el-option label="失败" value="FAILED" />
              <el-option label="已取消" value="CANCELLED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadTasks">查询</el-button>
            <el-button @click="resetTaskFilter">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="taskList" stripe v-loading="taskLoading" class="data-table">
          <el-table-column prop="taskNo" label="任务编号" width="160" />
          <el-table-column prop="taskName" label="任务名称" min-width="180" show-overflow-tooltip />
          <el-table-column prop="taskType" label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="row.taskType === 'COUPON' ? 'success' : 'warning'" size="small">
                {{ row.taskType === 'COUPON' ? '定向发券' : '积分赠送' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="segmentName" label="目标分群" width="160" show-overflow-tooltip>
            <template #default="{ row }">
              <span>{{ row.segmentName || '全体会员' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="couponName" label="优惠券/积分" width="150" show-overflow-tooltip>
            <template #default="{ row }">
              <span v-if="row.taskType === 'COUPON'">{{ row.couponName || '-' }}</span>
              <span v-else>{{ row.pointsAmount }} 积分</span>
            </template>
          </el-table-column>
          <el-table-column label="发送进度" width="180">
            <template #default="{ row }">
              <div v-if="row.status === 'DONE'">
                <div class="progress-text">
                  <span class="success-num">{{ row.successCount }}</span> /
                  <span>{{ row.targetCount }}</span>
                  <span class="fail-num" v-if="row.failCount > 0"> (失败{{ row.failCount }})</span>
                </div>
                <el-progress :percentage="row.targetCount > 0 ? Math.round(row.successCount / row.targetCount * 100) : 0"
                  :stroke-width="6" :show-text="false" status="success" />
              </div>
              <span v-else class="muted">目标 {{ row.targetCount }} 人</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" text @click="viewDetail(row)">详情</el-button>
              <el-button size="small" type="success" text
                v-if="row.status === 'DRAFT' || row.status === 'PENDING'"
                @click="handleExecute(row)">
                立即执行
              </el-button>
              <el-button size="small" text @click="viewRecords(row)">明细</el-button>
              <el-button size="small" type="danger" text
                v-if="row.status !== 'DONE' && row.status !== 'RUNNING' && row.status !== 'CANCELLED'"
                @click="handleCancel(row)">
                取消
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="taskPage.current"
          v-model:page-size="taskPage.size"
          :total="taskPage.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="loadTasks"
          class="pagination"
        />
      </el-tab-pane>

      <!-- Tab 2: Push Records -->
      <el-tab-pane label="推送明细" name="records">
        <el-form :inline="true" :model="recordFilter" class="filter-form">
          <el-form-item label="任务ID">
            <el-input-number v-model="recordFilter.taskId" :controls="false" placeholder="任务ID" style="width:110px" />
          </el-form-item>
          <el-form-item label="会员ID">
            <el-input-number v-model="recordFilter.memberId" :controls="false" placeholder="会员ID" style="width:110px" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="recordFilter.status" placeholder="全部" clearable style="width:120px">
              <el-option label="成功" value="SUCCESS" />
              <el-option label="失败" value="FAIL" />
              <el-option label="跳过" value="SKIP" />
              <el-option label="待处理" value="PENDING" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadRecords">查询</el-button>
            <el-button @click="resetRecordFilter">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="recordList" stripe v-loading="recordLoading" class="data-table">
          <el-table-column prop="taskNo" label="任务编号" width="160" />
          <el-table-column prop="memberId" label="会员ID" width="90" />
          <el-table-column prop="memberName" label="会员姓名" width="110" />
          <el-table-column prop="memberPhone" label="手机号" width="130" />
          <el-table-column prop="taskType" label="类型" width="90">
            <template #default="{ row }">
              <el-tag :type="row.taskType === 'COUPON' ? 'success' : 'warning'" size="small">
                {{ row.taskType === 'COUPON' ? '发券' : '积分' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="receiveCode" label="领取凭证" width="200" show-overflow-tooltip />
          <el-table-column prop="pointsAmount" label="积分数量" width="90">
            <template #default="{ row }">{{ row.pointsAmount > 0 ? row.pointsAmount : '-' }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="recordStatusType(row.status)" size="small">{{ recordStatusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="failReason" label="失败原因" min-width="150" show-overflow-tooltip />
          <el-table-column prop="processTime" label="处理时间" width="160" />
        </el-table>

        <el-pagination
          v-model:current-page="recordPage.current"
          v-model:page-size="recordPage.size"
          :total="recordPage.total"
          :page-sizes="[20, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @change="loadRecords"
          class="pagination"
        />
      </el-tab-pane>

      <!-- Tab 3: Statistics -->
      <el-tab-pane label="数据统计" name="statistics">
        <el-row :gutter="20" class="stat-detail-row">
          <el-col :span="12">
            <el-card class="stat-detail-card">
              <template #header><span class="card-title">任务执行概览</span></template>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="总任务数">{{ statDetail.totalTasks || 0 }}</el-descriptions-item>
                <el-descriptions-item label="已完成任务">{{ statDetail.doneTasks || 0 }}</el-descriptions-item>
                <el-descriptions-item label="总发送人次">{{ statDetail.totalSent || 0 }}</el-descriptions-item>
                <el-descriptions-item label="成功人次">
                  <span class="success-text">{{ statDetail.successCount || 0 }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="失败人次">
                  <span class="fail-text">{{ statDetail.failCount || 0 }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="成功率">
                  <span class="success-text">{{ statDetail.successRate || '0.0%' }}</span>
                </el-descriptions-item>
              </el-descriptions>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="stat-detail-card">
              <template #header><span class="card-title">使用说明</span></template>
              <div class="guide-content">
                <el-timeline>
                  <el-timeline-item timestamp="Step 1" placement="top">
                    新建推送任务：选择目标分群（或全体会员）
                  </el-timeline-item>
                  <el-timeline-item timestamp="Step 2" placement="top">
                    配置发放内容：选择优惠券模板或设置积分数量
                  </el-timeline-item>
                  <el-timeline-item timestamp="Step 3" placement="top">
                    立即执行或设定定时推送时间
                  </el-timeline-item>
                  <el-timeline-item timestamp="Step 4" placement="top">
                    在推送明细中查看每位会员的发送结果
                  </el-timeline-item>
                </el-timeline>
                <el-alert type="info" :closable="false" style="margin-top:12px">
                  <template #title>
                    已领过相同优惠券的会员会被自动 SKIP，避免重复发放
                  </template>
                </el-alert>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

    </el-tabs>

    <!-- Create Dialog -->
    <el-dialog v-model="createDialogVisible" title="新建推送任务" width="600px">
      <el-form :model="createForm" label-width="110px" ref="createFormRef">
        <el-form-item label="任务名称" required>
          <el-input v-model="createForm.taskName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务类型" required>
          <el-radio-group v-model="createForm.taskType">
            <el-radio value="COUPON">定向发券</el-radio>
            <el-radio value="POINTS">积分赠送</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="目标分群ID">
          <el-input-number v-model="createForm.segmentId" :controls="false" placeholder="留空=全体会员" style="width:160px" />
          <span class="form-hint">留空则发送给全体会员</span>
        </el-form-item>
        <el-form-item label="分群名称">
          <el-input v-model="createForm.segmentName" placeholder="分群名称（选填）" />
        </el-form-item>
        <el-form-item label="优惠券模板ID" v-if="createForm.taskType === 'COUPON'" required>
          <el-input-number v-model="createForm.couponId" :controls="false" placeholder="优惠券模板ID" style="width:160px" />
        </el-form-item>
        <el-form-item label="优惠券名称" v-if="createForm.taskType === 'COUPON'">
          <el-input v-model="createForm.couponName" placeholder="优惠券名称（选填）" />
        </el-form-item>
        <el-form-item label="赠送积分数" v-if="createForm.taskType === 'POINTS'" required>
          <el-input-number v-model="createForm.pointsAmount" :min="1" placeholder="积分数量" style="width:160px" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="createLoading">创建并保存草稿</el-button>
      </template>
    </el-dialog>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailDialogVisible" title="任务详情" width="580px">
      <el-descriptions :column="2" border v-if="currentTask">
        <el-descriptions-item label="任务编号">{{ currentTask.taskNo }}</el-descriptions-item>
        <el-descriptions-item label="任务名称">{{ currentTask.taskName }}</el-descriptions-item>
        <el-descriptions-item label="任务类型">{{ currentTask.taskType === 'COUPON' ? '定向发券' : '积分赠送' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(currentTask.status)" size="small">{{ statusLabel(currentTask.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="目标分群">{{ currentTask.segmentName || '全体会员' }}</el-descriptions-item>
        <el-descriptions-item label="目标人数">{{ currentTask.targetCount }}</el-descriptions-item>
        <el-descriptions-item label="优惠券">{{ currentTask.couponName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="积分数量">{{ currentTask.pointsAmount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="成功人数">{{ currentTask.successCount }}</el-descriptions-item>
        <el-descriptions-item label="失败人数">{{ currentTask.failCount }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentTask.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentTask.endTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentTask.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/api/mall/push-task'
const activeTab = ref('tasks')

// ---- Stats ----
const stats = ref([
  { label: '总任务数', value: '-', color: '#409EFF' },
  { label: '已完成', value: '-', color: '#67C23A' },
  { label: '总发送', value: '-', color: '#E6A23C' },
  { label: '成功人次', value: '-', color: '#67C23A' },
  { label: '失败人次', value: '-', color: '#F56C6C' },
  { label: '成功率', value: '-', color: '#909399' }
])
const statDetail = ref({})

async function loadStatistics() {
  try {
    const res = await axios.get(`${BASE}/statistics`)
    if (res.data.code === 200) {
      const d = res.data.data
      statDetail.value = d
      stats.value[0].value = d.totalTasks
      stats.value[1].value = d.doneTasks
      stats.value[2].value = d.totalSent
      stats.value[3].value = d.successCount
      stats.value[4].value = d.failCount
      stats.value[5].value = d.successRate
    }
  } catch (e) { /* ignore */ }
}

// ---- Task List ----
const taskList = ref([])
const taskLoading = ref(false)
const taskFilter = reactive({ taskName: '', taskType: '', status: '' })
const taskPage = reactive({ current: 1, size: 10, total: 0 })

async function loadTasks() {
  taskLoading.value = true
  try {
    const params = { current: taskPage.current, size: taskPage.size }
    if (taskFilter.taskName) params.taskName = taskFilter.taskName
    if (taskFilter.taskType) params.taskType = taskFilter.taskType
    if (taskFilter.status) params.status = taskFilter.status
    const res = await axios.get(`${BASE}/page`, { params })
    if (res.data.code === 200) {
      taskList.value = res.data.data.records
      taskPage.total = res.data.data.total
    }
  } finally {
    taskLoading.value = false
  }
}

function resetTaskFilter() {
  taskFilter.taskName = ''
  taskFilter.taskType = ''
  taskFilter.status = ''
  taskPage.current = 1
  loadTasks()
}

// ---- Execute ----
async function handleExecute(row) {
  try {
    await ElMessageBox.confirm(
      `确认立即执行任务「${row.taskName}」？将向 ${row.targetCount || '目标'} 位会员发送。`,
      '确认执行', { type: 'warning' }
    )
    const res = await axios.post(`${BASE}/execute/${row.id}`)
    if (res.data.code === 200) {
      const d = res.data.data
      ElMessage.success(`执行完成！成功 ${d.successCount}，跳过 ${d.skipCount}，失败 ${d.failCount}`)
      loadTasks()
      loadStatistics()
    } else {
      ElMessage.error(res.data.message || '执行失败')
    }
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.response?.data?.message || '执行失败')
  }
}

// ---- Cancel ----
async function handleCancel(row) {
  try {
    await ElMessageBox.confirm(`确认取消任务「${row.taskName}」？`, '确认取消', { type: 'warning' })
    const res = await axios.put(`${BASE}/cancel/${row.id}`)
    if (res.data.code === 200) {
      ElMessage.success('已取消')
      loadTasks()
    }
  } catch (e) { /* ignore */ }
}

// ---- Detail ----
const detailDialogVisible = ref(false)
const currentTask = ref(null)

function viewDetail(row) {
  currentTask.value = row
  detailDialogVisible.value = true
}

// ---- View Records by Task ----
function viewRecords(row) {
  recordFilter.taskId = row.id
  activeTab.value = 'records'
  loadRecords()
}

// ---- Push Records ----
const recordList = ref([])
const recordLoading = ref(false)
const recordFilter = reactive({ taskId: null, memberId: null, status: '' })
const recordPage = reactive({ current: 1, size: 20, total: 0 })

async function loadRecords() {
  recordLoading.value = true
  try {
    const params = { current: recordPage.current, size: recordPage.size }
    if (recordFilter.taskId) params.taskId = recordFilter.taskId
    if (recordFilter.memberId) params.memberId = recordFilter.memberId
    if (recordFilter.status) params.status = recordFilter.status
    const res = await axios.get(`${BASE}/record/page`, { params })
    if (res.data.code === 200) {
      recordList.value = res.data.data.records
      recordPage.total = res.data.data.total
    }
  } finally {
    recordLoading.value = false
  }
}

function resetRecordFilter() {
  recordFilter.taskId = null
  recordFilter.memberId = null
  recordFilter.status = ''
  recordPage.current = 1
  loadRecords()
}

// ---- Create ----
const createDialogVisible = ref(false)
const createLoading = ref(false)
const createForm = reactive({
  taskName: '',
  taskType: 'COUPON',
  segmentId: null,
  segmentName: '',
  couponId: null,
  couponName: '',
  pointsAmount: 100,
  remark: ''
})

function openCreateDialog() {
  Object.assign(createForm, {
    taskName: '', taskType: 'COUPON', segmentId: null, segmentName: '',
    couponId: null, couponName: '', pointsAmount: 100, remark: ''
  })
  createDialogVisible.value = true
}

async function submitCreate() {
  if (!createForm.taskName) return ElMessage.warning('请输入任务名称')
  if (createForm.taskType === 'COUPON' && !createForm.couponId) return ElMessage.warning('请输入优惠券模板ID')
  createLoading.value = true
  try {
    const payload = { ...createForm }
    if (!payload.segmentId) payload.segmentId = null
    const res = await axios.post(`${BASE}/create`, payload)
    if (res.data.code === 200) {
      ElMessage.success(`任务创建成功：${res.data.data.taskNo}`)
      createDialogVisible.value = false
      loadTasks()
      loadStatistics()
    } else {
      ElMessage.error(res.data.message || '创建失败')
    }
  } finally {
    createLoading.value = false
  }
}

// ---- Helpers ----
function statusTagType(s) {
  const map = { DRAFT: 'info', PENDING: 'warning', RUNNING: '', DONE: 'success', FAILED: 'danger', CANCELLED: 'info' }
  return map[s] || 'info'
}
function statusLabel(s) {
  const map = { DRAFT: '草稿', PENDING: '待执行', RUNNING: '执行中', DONE: '已完成', FAILED: '失败', CANCELLED: '已取消' }
  return map[s] || s
}
function recordStatusType(s) {
  const map = { SUCCESS: 'success', FAIL: 'danger', SKIP: 'warning', PENDING: 'info' }
  return map[s] || 'info'
}
function recordStatusLabel(s) {
  const map = { SUCCESS: '成功', FAIL: '失败', SKIP: '跳过', PENDING: '待处理' }
  return map[s] || s
}

onMounted(() => {
  loadTasks()
  loadRecords()
  loadStatistics()
})
</script>

<style scoped>
.push-task-container { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-title { margin: 0; font-size: 20px; color: #303133; }
.page-desc { font-size: 13px; color: #909399; margin-left: 10px; }
.stat-row { margin-bottom: 20px; }
.stat-card { background: #fff; border-top: 3px solid #409EFF; border-radius: 8px; padding: 16px 12px; text-align: center; box-shadow: 0 2px 8px rgba(0,0,0,.06); }
.stat-value { font-size: 22px; font-weight: 700; color: #303133; }
.stat-label { font-size: 12px; color: #909399; margin-top: 4px; }
.main-tabs { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,.06); }
.filter-form { margin-bottom: 16px; }
.data-table { width: 100%; }
.pagination { margin-top: 16px; justify-content: flex-end; display: flex; }
.progress-text { font-size: 12px; margin-bottom: 4px; }
.success-num { color: #67C23A; font-weight: 600; }
.fail-num { color: #F56C6C; }
.muted { color: #909399; font-size: 13px; }
.stat-detail-row { margin-top: 16px; }
.stat-detail-card { height: 100%; }
.card-title { font-size: 15px; font-weight: 600; }
.success-text { color: #67C23A; font-weight: 600; }
.fail-text { color: #F56C6C; font-weight: 600; }
.guide-content { padding: 8px 0; }
.form-hint { font-size: 12px; color: #909399; margin-left: 8px; }
</style>
