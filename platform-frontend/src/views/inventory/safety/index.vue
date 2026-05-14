<template>
  <div class="safety-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card stat-danger" shadow="never">
          <div class="stat-item">
            <div class="stat-value danger">{{ statistics.criticalCount ?? '-' }}</div>
            <div class="stat-label">紧急缺货</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-warning" shadow="never">
          <div class="stat-item">
            <div class="stat-value warning">{{ statistics.lowCount ?? '-' }}</div>
            <div class="stat-label">低于安全库存</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value success">{{ statistics.normalCount ?? '-' }}</div>
            <div class="stat-label">库存正常</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value info">{{ statistics.pendingSuggestCount ?? '-' }}</div>
            <div class="stat-label">待处理补货建议</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" type="border-card" class="main-tabs">
      <!-- 安全库存预警 -->
      <el-tab-pane label="安全库存预警" name="alert">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="alertSearchForm" class="search-form">
            <el-form-item label="仓库">
              <el-select v-model="alertSearchForm.warehouseId" placeholder="全部仓库" clearable style="width:150px">
                <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="预警级别">
              <el-select v-model="alertSearchForm.alertLevel" placeholder="全部级别" clearable style="width:130px">
                <el-option label="紧急" :value="1" />
                <el-option label="警告" :value="2" />
                <el-option label="提示" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadAlertData">
                <el-icon><Search /></el-icon>查询
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" class="table-card">
          <el-table v-loading="alertLoading" :data="alertTableData" border stripe>
            <el-table-column prop="productCode" label="商品编码" min-width="130" show-overflow-tooltip />
            <el-table-column prop="productName" label="商品名称" min-width="160" show-overflow-tooltip />
            <el-table-column prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
            <el-table-column prop="currentQuantity" label="当前库存" width="100" align="center" />
            <el-table-column prop="safetyStock" label="安全库存" width="100" align="center" />
            <el-table-column prop="shortage" label="缺口数量" width="100" align="center">
              <template #default="{ row }">
                <span class="danger-text">{{ row.shortage ?? (row.safetyStock - row.currentQuantity) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="alertLevel" label="预警级别" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="alertLevelTag(row.alertLevel)" size="small">{{ alertLevelLabel(row.alertLevel) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="suggestReplenishQuantity" label="建议补货量" width="110" align="center" />
            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="calcReplenish(row)">计算补货</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 补货建议 -->
      <el-tab-pane label="补货建议" name="suggestion">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="suggestionSearchForm" class="search-form">
            <el-form-item label="仓库">
              <el-select v-model="suggestionSearchForm.warehouseId" placeholder="全部仓库" clearable style="width:150px">
                <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="优先级">
              <el-select v-model="suggestionSearchForm.priority" placeholder="全部" clearable style="width:100px">
                <el-option label="高" :value="1" />
                <el-option label="中" :value="2" />
                <el-option label="低" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadSuggestionData">
                <el-icon><Search /></el-icon>查询
              </el-button>
              <el-button type="warning" @click="generateSuggestions">
                <el-icon><MagicStick /></el-icon>生成建议
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" class="table-card">
          <el-table v-loading="suggestionLoading" :data="suggestionTableData" border stripe>
            <el-table-column prop="productCode" label="商品编码" min-width="130" show-overflow-tooltip />
            <el-table-column prop="productName" label="商品名称" min-width="160" show-overflow-tooltip />
            <el-table-column prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
            <el-table-column prop="currentQuantity" label="当前库存" width="100" align="center" />
            <el-table-column prop="safetyStock" label="安全库存" width="100" align="center" />
            <el-table-column prop="suggestQuantity" label="建议补货量" width="110" align="center" />
            <el-table-column prop="priority" label="优先级" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="priorityTag(row.priority)" size="small">{{ priorityLabel(row.priority) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">
                  {{ row.status === 1 ? '已审批' : '待处理' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="生成时间" width="170" align="center" />
            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status !== 1" size="small" type="success" @click="approveSuggestion(row)">审批通过</el-button>
                <el-tag v-else type="success" size="small">已完成</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 计算补货 Dialog -->
    <el-dialog v-model="calcDialogVisible" title="计算补货量" width="560px">
      <el-form :model="calcForm" :rules="calcRules" ref="calcFormRef" label-width="100px">
        <el-form-item label="商品ID" prop="productId">
          <el-input-number v-model="calcForm.productId" :min="1" style="width:100%" disabled />
        </el-form-item>
        <el-form-item label="仓库" prop="warehouseId">
          <el-select v-model="calcForm.warehouseId" placeholder="请选择仓库" style="width:100%">
            <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="法人主体" prop="legalEntityId">
          <el-input-number v-model="calcForm.legalEntityId" :min="1" style="width:100%" placeholder="法人主体ID" />
        </el-form-item>
      </el-form>
      <div v-if="calcResult" class="calc-result">
        <el-divider>计算结果</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="当前库存">{{ calcResult.currentQuantity }}</el-descriptions-item>
          <el-descriptions-item label="安全库存">{{ calcResult.safetyStock }}</el-descriptions-item>
          <el-descriptions-item label="建议补货量">
            <span class="warning-text">{{ calcResult.replenishQuantity }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="预计天数">{{ calcResult.daysOfStock ?? '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="calcDialogVisible = false">关闭</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCalc">计算</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, MagicStick } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ===================== 统计 =====================
const statistics = reactive({
  criticalCount: undefined as number | undefined,
  lowCount: undefined as number | undefined,
  normalCount: undefined as number | undefined,
  pendingSuggestCount: undefined as number | undefined
})

const loadStatistics = async () => {
  try {
    const res = await request<any>({ url: '/inventory/safety-stock/alerts', method: 'get' })
    if (res?.data) {
      const list: any[] = res.data || []
      statistics.criticalCount = list.filter(i => i.alertLevel === 1).length
      statistics.lowCount = list.filter(i => i.alertLevel === 2).length
      statistics.normalCount = undefined
    }
  } catch {}
  try {
    const res2 = await request<any>({ url: '/inventory/safety-stock/replenish-suggestions', method: 'get' })
    if (res2?.data) {
      statistics.pendingSuggestCount = (res2.data as any[]).filter((i: any) => i.status !== 1).length
    }
  } catch {}
}

// ===================== 仓库 =====================
const warehouseList = ref<any[]>([])
const loadWarehouses = async () => {
  try {
    const res = await request<any>({ url: '/masterdata/warehouse/list', method: 'get' })
    if (res?.data) warehouseList.value = res.data.records || res.data || []
  } catch {}
}

const activeTab = ref('alert')

// ===================== 预警数据 =====================
const alertSearchForm = reactive({
  warehouseId: undefined as number | undefined,
  alertLevel: undefined as number | undefined
})
const alertTableData = ref<any[]>([])
const alertLoading = ref(false)

const loadAlertData = async () => {
  alertLoading.value = true
  try {
    const params: any = {}
    if (alertSearchForm.warehouseId) params.warehouseId = alertSearchForm.warehouseId
    if (alertSearchForm.alertLevel !== undefined) params.alertLevel = alertSearchForm.alertLevel
    const res = await request<any>({ url: '/inventory/safety-stock/alerts', method: 'get', params })
    if (res?.data) alertTableData.value = res.data || []
  } catch { ElMessage.error('加载预警数据失败') } finally { alertLoading.value = false }
}

// ===================== 补货建议 =====================
const suggestionSearchForm = reactive({
  warehouseId: undefined as number | undefined,
  priority: undefined as number | undefined
})
const suggestionTableData = ref<any[]>([])
const suggestionLoading = ref(false)

const loadSuggestionData = async () => {
  suggestionLoading.value = true
  try {
    const params: any = {}
    if (suggestionSearchForm.warehouseId) params.warehouseId = suggestionSearchForm.warehouseId
    if (suggestionSearchForm.priority !== undefined) params.priority = suggestionSearchForm.priority
    const res = await request<any>({ url: '/inventory/safety-stock/replenish-suggestions', method: 'get', params })
    if (res?.data) suggestionTableData.value = res.data || []
  } catch { ElMessage.error('加载补货建议失败') } finally { suggestionLoading.value = false }
}

const generateSuggestions = async () => {
  try {
    await request<any>({ url: '/inventory/replenishment/generate', method: 'post' })
    ElMessage.success('补货建议已生成')
    loadSuggestionData()
    loadStatistics()
  } catch { ElMessage.error('生成失败') }
}

const approveSuggestion = async (row: any) => {
  try {
    await request<any>({ url: `/inventory/replenishment/${row.id}/approve`, method: 'put' })
    ElMessage.success('已审批通过')
    loadSuggestionData()
  } catch { ElMessage.error('审批失败') }
}

// ===================== 计算补货 =====================
const calcDialogVisible = ref(false)
const calcFormRef = ref()
const submitting = ref(false)
const calcForm = reactive({
  productId: 0,
  warehouseId: undefined as number | undefined,
  legalEntityId: 1
})
const calcRules = {
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }],
  legalEntityId: [{ required: true, message: '请输入法人主体ID', trigger: 'blur' }]
}
const calcResult = ref<any>(null)

const calcReplenish = (row: any) => {
  calcForm.productId = row.productId || row.id
  calcForm.warehouseId = row.warehouseId
  calcForm.legalEntityId = 1
  calcResult.value = null
  calcDialogVisible.value = true
}

const submitCalc = async () => {
  await calcFormRef.value?.validate()
  submitting.value = true
  try {
    const res = await request<any>({
      url: '/inventory/safety-stock/calculate-replenish',
      method: 'get',
      params: { productId: calcForm.productId, warehouseId: calcForm.warehouseId, legalEntityId: calcForm.legalEntityId }
    })
    if (res?.data) {
      calcResult.value = res.data
      ElMessage.success('计算完成')
    }
  } catch { ElMessage.error('计算失败') } finally { submitting.value = false }
}

// ===================== 工具 =====================
const alertLevelLabel = (level: number) => ({ 1: '紧急', 2: '警告', 3: '提示' }[level] ?? '-')
const alertLevelTag = (level: number) => ({ 1: 'danger', 2: 'warning', 3: 'info' }[level] ?? 'info') as any
const priorityLabel = (p: number) => ({ 1: '高', 2: '中', 3: '低' }[p] ?? '-')
const priorityTag = (p: number) => ({ 1: 'danger', 2: 'warning', 3: 'info' }[p] ?? 'info') as any

onMounted(() => {
  loadWarehouses()
  loadStatistics()
  loadAlertData()
})
</script>

<style scoped lang="scss">
.safety-container {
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

.calc-result {
  margin-top: 16px;
}

.danger-text {
  color: #f56c6c;
  font-weight: 600;
}

.warning-text {
  color: #e6a23c;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
