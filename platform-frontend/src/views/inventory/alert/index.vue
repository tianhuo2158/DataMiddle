<template>
  <div class="alert-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card stat-danger" shadow="never">
          <div class="stat-item">
            <div class="stat-value danger">{{ statistics.unhandledCount ?? '-' }}</div>
            <div class="stat-label">待处理预警</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-warning" shadow="never">
          <div class="stat-item">
            <div class="stat-value warning">{{ statistics.lowStockCount ?? '-' }}</div>
            <div class="stat-label">低库存预警</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value info">{{ statistics.overStockCount ?? '-' }}</div>
            <div class="stat-label">超库存预警</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-success" shadow="never">
          <div class="stat-item">
            <div class="stat-value success">{{ statistics.handledTodayCount ?? '-' }}</div>
            <div class="stat-label">今日已处理</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tabs：预警记录 / 预警规则 -->
    <el-tabs v-model="activeTab" type="border-card" class="main-tabs">
      <!-- 预警记录 Tab -->
      <el-tab-pane label="预警记录" name="record">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="alertSearchForm" class="search-form">
            <el-form-item label="仓库">
              <el-select v-model="alertSearchForm.warehouseId" placeholder="全部仓库" clearable style="width:150px">
                <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="预警类型">
              <el-select v-model="alertSearchForm.alertType" placeholder="全部类型" clearable style="width:130px">
                <el-option label="低库存" value="LOW_STOCK" />
                <el-option label="超库存" value="OVER_STOCK" />
                <el-option label="缺货" value="OUT_OF_STOCK" />
              </el-select>
            </el-form-item>
            <el-form-item label="处理状态">
              <el-select v-model="alertSearchForm.handleStatus" placeholder="全部状态" clearable style="width:130px">
                <el-option label="待处理" :value="0" />
                <el-option label="已处理" :value="1" />
                <el-option label="已忽略" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleAlertSearch">
                <el-icon><Search /></el-icon>查询
              </el-button>
              <el-button @click="handleAlertReset">
                <el-icon><Refresh /></el-icon>重置
              </el-button>
              <el-button type="warning" @click="handleScan">
                <el-icon><View /></el-icon>扫描预警
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" class="table-card">
          <div class="table-toolbar">
            <el-button
              type="success"
              :disabled="selectedAlertIds.length === 0"
              @click="handleBatchHandle"
            >
              <el-icon><Check /></el-icon>批量处理
            </el-button>
            <el-button
              type="info"
              :disabled="selectedAlertIds.length === 0"
              @click="handleBatchNotify"
            >
              <el-icon><Bell /></el-icon>批量通知
            </el-button>
          </div>
          <el-table
            v-loading="alertLoading"
            :data="alertTableData"
            border
            stripe
            @selection-change="handleAlertSelection"
          >
            <el-table-column type="selection" width="50" align="center" />
            <el-table-column prop="productCode" label="商品编码" min-width="130" show-overflow-tooltip />
            <el-table-column prop="productName" label="商品名称" min-width="160" show-overflow-tooltip />
            <el-table-column prop="warehouseName" label="仓库" width="120" show-overflow-tooltip />
            <el-table-column prop="alertType" label="预警类型" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="alertTypeTag(row.alertType)" size="small">
                  {{ alertTypeLabel(row.alertType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentQuantity" label="当前库存" width="100" align="center" />
            <el-table-column prop="thresholdValue" label="阈值" width="90" align="center" />
            <el-table-column prop="handleStatus" label="处理状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="handleStatusTag(row.handleStatus)" size="small">
                  {{ handleStatusLabel(row.handleStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="alertTime" label="预警时间" width="170" align="center" />
            <el-table-column label="操作" width="200" align="center" fixed="right">
              <template #default="{ row }">
                <template v-if="row.handleStatus === 0">
                  <el-button size="small" type="success" @click="openHandleDialog(row)">处理</el-button>
                  <el-button size="small" type="warning" @click="openIgnoreDialog(row)">忽略</el-button>
                  <el-button size="small" type="info" @click="notifySingle(row)">通知</el-button>
                </template>
                <el-tag v-else type="info" size="small">已完成</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="alertPagination.current"
              v-model:page-size="alertPagination.size"
              :total="alertPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="val => { alertPagination.size = val; alertPagination.current = 1; loadAlertData() }"
              @current-change="val => { alertPagination.current = val; loadAlertData() }"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 预警规则 Tab -->
      <el-tab-pane label="预警规则" name="rule">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="ruleSearchForm" class="search-form">
            <el-form-item label="规则类型">
              <el-select v-model="ruleSearchForm.ruleType" placeholder="全部类型" clearable style="width:130px">
                <el-option label="全局规则" value="GLOBAL" />
                <el-option label="商品规则" value="PRODUCT" />
                <el-option label="仓库规则" value="WAREHOUSE" />
              </el-select>
            </el-form-item>
            <el-form-item label="启用状态">
              <el-select v-model="ruleSearchForm.enabled" placeholder="全部" clearable style="width:100px">
                <el-option label="启用" :value="1" />
                <el-option label="禁用" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadRuleData">
                <el-icon><Search /></el-icon>查询
              </el-button>
              <el-button type="success" @click="openRuleDialog(null)">
                <el-icon><Plus /></el-icon>新增规则
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" class="table-card">
          <el-table v-loading="ruleLoading" :data="ruleTableData" border stripe>
            <el-table-column prop="ruleName" label="规则名称" min-width="160" show-overflow-tooltip />
            <el-table-column prop="ruleType" label="规则类型" width="110" align="center">
              <template #default="{ row }">
                <el-tag type="info" size="small">{{ ruleTypeLabel(row.ruleType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="minThreshold" label="最小阈值" width="100" align="center" />
            <el-table-column prop="maxThreshold" label="最大阈值" width="100" align="center" />
            <el-table-column prop="alertLevel" label="预警级别" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="alertLevelTag(row.alertLevel)" size="small">{{ row.alertLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="enabled" label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-switch
                  v-model="row.enabled"
                  :active-value="1"
                  :inactive-value="0"
                  @change="toggleRuleStatus(row)"
                />
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170" align="center" />
            <el-table-column label="操作" width="150" align="center" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="openRuleDialog(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteRule(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="rulePagination.current"
              v-model:page-size="rulePagination.size"
              :total="rulePagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="val => { rulePagination.size = val; rulePagination.current = 1; loadRuleData() }"
              @current-change="val => { rulePagination.current = val; loadRuleData() }"
            />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 处理预警 Dialog -->
    <el-dialog v-model="handleDialogVisible" title="处理预警" width="480px">
      <el-form :model="handleForm" label-width="80px">
        <el-form-item label="处理人">
          <el-input v-model="handleForm.handler" placeholder="请输入处理人" />
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input v-model="handleForm.handleRemark" type="textarea" :rows="3" placeholder="请输入处理备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandle">确认处理</el-button>
      </template>
    </el-dialog>

    <!-- 忽略预警 Dialog -->
    <el-dialog v-model="ignoreDialogVisible" title="忽略预警" width="480px">
      <el-form :model="ignoreForm" label-width="80px">
        <el-form-item label="操作人">
          <el-input v-model="ignoreForm.handler" placeholder="请输入操作人" />
        </el-form-item>
        <el-form-item label="忽略原因">
          <el-input v-model="ignoreForm.reason" type="textarea" :rows="3" placeholder="请输入忽略原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ignoreDialogVisible = false">取消</el-button>
        <el-button type="warning" :loading="submitting" @click="submitIgnore">确认忽略</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑规则 Dialog -->
    <el-dialog v-model="ruleDialogVisible" :title="ruleForm.id ? '编辑规则' : '新增规则'" width="560px">
      <el-form :model="ruleForm" :rules="ruleRules" ref="ruleFormRef" label-width="100px">
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="ruleForm.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="规则类型" prop="ruleType">
          <el-select v-model="ruleForm.ruleType" placeholder="请选择" style="width:100%">
            <el-option label="全局规则" value="GLOBAL" />
            <el-option label="商品规则" value="PRODUCT" />
            <el-option label="仓库规则" value="WAREHOUSE" />
          </el-select>
        </el-form-item>
        <el-form-item label="最小阈值" prop="minThreshold">
          <el-input-number v-model="ruleForm.minThreshold" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="最大阈值" prop="maxThreshold">
          <el-input-number v-model="ruleForm.maxThreshold" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="预警级别" prop="alertLevel">
          <el-select v-model="ruleForm.alertLevel" placeholder="请选择" style="width:100%">
            <el-option label="低" value="LOW" />
            <el-option label="中" value="MEDIUM" />
            <el-option label="高" value="HIGH" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="ruleForm.enabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ruleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitRule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, View, Check, Bell } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ===================== 统计 =====================
const statistics = reactive({
  unhandledCount: undefined as number | undefined,
  lowStockCount: undefined as number | undefined,
  overStockCount: undefined as number | undefined,
  handledTodayCount: undefined as number | undefined
})

const loadStatistics = async () => {
  try {
    const res = await request<any>({ url: '/inventory/alert/statistics', method: 'get' })
    if (res?.data) {
      const d = res.data
      statistics.unhandledCount = d.unhandledCount ?? d.totalUnhandled
      statistics.lowStockCount = d.lowStockCount
      statistics.overStockCount = d.overStockCount
      statistics.handledTodayCount = d.handledTodayCount ?? d.todayHandled
    }
  } catch {}
}

// ===================== 仓库列表 =====================
const warehouseList = ref<any[]>([])
const loadWarehouses = async () => {
  try {
    const res = await request<any>({ url: '/masterdata/warehouse/list', method: 'get' })
    if (res?.data) warehouseList.value = res.data.records || res.data || []
  } catch {}
}

// ===================== Tab =====================
const activeTab = ref('record')

// ===================== 预警记录 =====================
const alertSearchForm = reactive({
  warehouseId: undefined as number | undefined,
  alertType: '',
  handleStatus: undefined as number | undefined
})
const alertTableData = ref<any[]>([])
const alertLoading = ref(false)
const selectedAlertIds = ref<number[]>([])
const alertPagination = reactive({ current: 1, size: 10, total: 0 })

const loadAlertData = async () => {
  alertLoading.value = true
  try {
    const params: any = {
      pageNum: alertPagination.current,
      pageSize: alertPagination.size
    }
    if (alertSearchForm.warehouseId) params.warehouseId = alertSearchForm.warehouseId
    if (alertSearchForm.alertType) params.alertType = alertSearchForm.alertType
    if (alertSearchForm.handleStatus !== undefined) params.handleStatus = alertSearchForm.handleStatus
    const res = await request<any>({ url: '/inventory/alert/page', method: 'get', params })
    if (res?.data) {
      alertTableData.value = res.data.records || []
      alertPagination.total = res.data.total || 0
    }
  } catch {
    ElMessage.error('加载预警记录失败')
  } finally {
    alertLoading.value = false
  }
}

const handleAlertSearch = () => { alertPagination.current = 1; loadAlertData() }
const handleAlertReset = () => {
  alertSearchForm.warehouseId = undefined
  alertSearchForm.alertType = ''
  alertSearchForm.handleStatus = undefined
  alertPagination.current = 1
  loadAlertData()
}
const handleAlertSelection = (rows: any[]) => { selectedAlertIds.value = rows.map(r => r.alertId || r.id) }

const handleScan = async () => {
  try {
    await request<any>({ url: '/inventory/alert/scan', method: 'post' })
    ElMessage.success('扫描完成，已更新预警记录')
    loadAlertData()
    loadStatistics()
  } catch { ElMessage.error('扫描失败') }
}

// ---- 处理预警 ----
const handleDialogVisible = ref(false)
const handleForm = reactive({ alertId: 0, handler: '', handleRemark: '' })
const openHandleDialog = (row: any) => {
  handleForm.alertId = row.alertId || row.id
  handleForm.handler = ''
  handleForm.handleRemark = ''
  handleDialogVisible.value = true
}
const submitHandle = async () => {
  submitting.value = true
  try {
    await request<any>({
      url: `/inventory/alert/handle/${handleForm.alertId}`,
      method: 'post',
      params: { handler: handleForm.handler, handleRemark: handleForm.handleRemark }
    })
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    loadAlertData()
    loadStatistics()
  } catch { ElMessage.error('处理失败') } finally { submitting.value = false }
}

const handleBatchHandle = async () => {
  if (!selectedAlertIds.value.length) return
  ElMessageBox.prompt('请输入处理人', '批量处理', { inputPlaceholder: '处理人姓名' }).then(async ({ value }) => {
    try {
      await request<any>({
        url: '/inventory/alert/batch-handle',
        method: 'post',
        data: selectedAlertIds.value,
        params: { handler: value }
      })
      ElMessage.success('批量处理成功')
      loadAlertData(); loadStatistics()
    } catch { ElMessage.error('批量处理失败') }
  }).catch(() => {})
}

// ---- 忽略预警 ----
const ignoreDialogVisible = ref(false)
const ignoreForm = reactive({ alertId: 0, handler: '', reason: '' })
const openIgnoreDialog = (row: any) => {
  ignoreForm.alertId = row.alertId || row.id
  ignoreForm.handler = ''
  ignoreForm.reason = ''
  ignoreDialogVisible.value = true
}
const submitIgnore = async () => {
  submitting.value = true
  try {
    await request<any>({
      url: `/inventory/alert/ignore/${ignoreForm.alertId}`,
      method: 'post',
      params: { handler: ignoreForm.handler, reason: ignoreForm.reason }
    })
    ElMessage.success('已忽略')
    ignoreDialogVisible.value = false
    loadAlertData()
  } catch { ElMessage.error('操作失败') } finally { submitting.value = false }
}

// ---- 通知 ----
const notifySingle = async (row: any) => {
  try {
    await request<any>({
      url: `/inventory/alert/notify/${row.alertId || row.id}`,
      method: 'post',
      params: { notifyType: 'EMAIL' }
    })
    ElMessage.success('通知已发送')
  } catch { ElMessage.error('通知失败') }
}
const handleBatchNotify = async () => {
  if (!selectedAlertIds.value.length) return
  try {
    await request<any>({
      url: '/inventory/alert/batch-notify',
      method: 'post',
      data: selectedAlertIds.value,
      params: { notifyType: 'EMAIL' }
    })
    ElMessage.success('批量通知发送成功')
  } catch { ElMessage.error('批量通知失败') }
}

// ===================== 预警规则 =====================
const ruleSearchForm = reactive({ ruleType: '', enabled: undefined as number | undefined })
const ruleTableData = ref<any[]>([])
const ruleLoading = ref(false)
const rulePagination = reactive({ current: 1, size: 10, total: 0 })

const loadRuleData = async () => {
  ruleLoading.value = true
  try {
    const params: any = { pageNum: rulePagination.current, pageSize: rulePagination.size }
    if (ruleSearchForm.ruleType) params.ruleType = ruleSearchForm.ruleType
    if (ruleSearchForm.enabled !== undefined) params.enabled = ruleSearchForm.enabled
    const res = await request<any>({ url: '/inventory/alert-rule/list', method: 'get', params })
    if (res?.data) {
      ruleTableData.value = res.data.records || res.data || []
      rulePagination.total = res.data.total || ruleTableData.value.length
    }
  } catch { ElMessage.error('加载规则失败') } finally { ruleLoading.value = false }
}

const ruleDialogVisible = ref(false)
const ruleFormRef = ref()
const submitting = ref(false)
const ruleForm = reactive({
  id: 0,
  ruleName: '',
  ruleType: '',
  minThreshold: 0,
  maxThreshold: 0,
  alertLevel: '',
  enabled: 1
})
const ruleRules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  ruleType: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  minThreshold: [{ required: true, message: '请输入最小阈值', trigger: 'blur' }],
  alertLevel: [{ required: true, message: '请选择预警级别', trigger: 'change' }]
}

const openRuleDialog = (row: any) => {
  if (row) {
    Object.assign(ruleForm, row)
  } else {
    Object.assign(ruleForm, { id: 0, ruleName: '', ruleType: '', minThreshold: 0, maxThreshold: 0, alertLevel: '', enabled: 1 })
  }
  ruleDialogVisible.value = true
}

const submitRule = async () => {
  await ruleFormRef.value?.validate()
  submitting.value = true
  try {
    if (ruleForm.id) {
      await request<any>({ url: `/inventory/alert-rule/${ruleForm.id}`, method: 'put', data: ruleForm })
    } else {
      await request<any>({ url: '/inventory/alert-rule/create', method: 'post', data: ruleForm })
    }
    ElMessage.success('保存成功')
    ruleDialogVisible.value = false
    loadRuleData()
  } catch { ElMessage.error('保存失败') } finally { submitting.value = false }
}

const deleteRule = async (row: any) => {
  await ElMessageBox.confirm('确定删除该规则？', '提示', { type: 'warning' })
  try {
    await request<any>({ url: `/inventory/alert-rule/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    loadRuleData()
  } catch { ElMessage.error('删除失败') }
}

const toggleRuleStatus = async (row: any) => {
  try {
    await request<any>({
      url: `/inventory/alert-rule/${row.id}/toggle`,
      method: 'put',
      params: { enabled: row.enabled }
    })
    ElMessage.success(row.enabled === 1 ? '已启用' : '已禁用')
  } catch {
    row.enabled = row.enabled === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

// ===================== 工具函数 =====================
const alertTypeLabel = (type: string) => {
  const map: Record<string, string> = { LOW_STOCK: '低库存', OVER_STOCK: '超库存', OUT_OF_STOCK: '缺货' }
  return map[type] ?? type
}
const alertTypeTag = (type: string) => {
  const map: Record<string, string> = { LOW_STOCK: 'warning', OVER_STOCK: 'danger', OUT_OF_STOCK: 'danger' }
  return (map[type] ?? 'info') as any
}
const handleStatusLabel = (status: number) => {
  const map: Record<number, string> = { 0: '待处理', 1: '已处理', 2: '已忽略' }
  return map[status] ?? '-'
}
const handleStatusTag = (status: number) => {
  const map: Record<number, string> = { 0: 'danger', 1: 'success', 2: 'info' }
  return (map[status] ?? 'info') as any
}
const ruleTypeLabel = (type: string) => {
  const map: Record<string, string> = { GLOBAL: '全局', PRODUCT: '商品', WAREHOUSE: '仓库' }
  return map[type] ?? type
}
const alertLevelTag = (level: string) => {
  const map: Record<string, string> = { LOW: 'info', MEDIUM: 'warning', HIGH: 'danger' }
  return (map[level] ?? 'info') as any
}

onMounted(() => {
  loadStatistics()
  loadWarehouses()
  loadAlertData()
})
</script>

<style scoped lang="scss">
.alert-container {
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
      line-height: 1.2;

      &.danger { color: #f56c6c; }
      &.warning { color: #e6a23c; }
      &.success { color: #67c23a; }
      &.info { color: #909399; }
    }

    .stat-label {
      font-size: 13px;
      color: #909399;
      margin-top: 6px;
    }
  }
}

.main-tabs {
  background: #fff;
}

.search-card {
  margin-bottom: 16px;
  border: none;
  box-shadow: none;
}

.table-card {
  border: none;
  box-shadow: none;
}

.table-toolbar {
  margin-bottom: 12px;
  display: flex;
  gap: 8px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
