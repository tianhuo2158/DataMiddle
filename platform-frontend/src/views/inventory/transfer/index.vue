<template>
  <div class="transfer-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.pendingCount ?? '-' }}</div>
            <div class="stat-label">待审核</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-warning" shadow="never">
          <div class="stat-item">
            <div class="stat-value warning">{{ statistics.executingCount ?? '-' }}</div>
            <div class="stat-label">调拨中</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-success" shadow="never">
          <div class="stat-item">
            <div class="stat-value success">{{ statistics.completedTodayCount ?? '-' }}</div>
            <div class="stat-label">今日完成</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value info">{{ statistics.totalCount ?? '-' }}</div>
            <div class="stat-label">调拨总量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 操作栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="出库仓库">
          <el-select v-model="searchForm.warehouseId" placeholder="全部仓库" clearable style="width:150px">
            <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="调拨状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width:130px">
            <el-option label="待审核" :value="0" />
            <el-option label="已审核" :value="1" />
            <el-option label="出库中" :value="2" />
            <el-option label="入库中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="success" @click="openCreateDialog">
            <el-icon><Plus /></el-icon>新建调拨单
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="transferNo" label="调拨单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="fromWarehouseName" label="出库仓库" min-width="130" show-overflow-tooltip />
        <el-table-column prop="toWarehouseName" label="入库仓库" min-width="130" show-overflow-tooltip />
        <el-table-column prop="productName" label="商品" min-width="160" show-overflow-tooltip />
        <el-table-column prop="transferQuantity" label="调拨数量" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" align="center" />
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetail(row)">详情</el-button>
            <template v-if="row.status === 0">
              <el-button size="small" type="success" @click="openAuditDialog(row, true)">审核通过</el-button>
              <el-button size="small" type="danger" @click="openAuditDialog(row, false)">驳回</el-button>
            </template>
            <el-button v-if="row.status === 1" size="small" type="warning" @click="executeOut(row)">执行出库</el-button>
            <el-button v-if="row.status === 2" size="small" type="primary" @click="executeIn(row)">执行入库</el-button>
            <el-button v-if="[0, 1].includes(row.status)" size="small" type="info" @click="cancelTransfer(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="val => { pagination.size = val; pagination.current = 1; loadData() }"
          @current-change="val => { pagination.current = val; loadData() }"
        />
      </div>
    </el-card>

    <!-- 新建调拨单 Dialog -->
    <el-dialog v-model="createDialogVisible" title="新建调拨单" width="600px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="出库仓库" prop="fromWarehouseId">
          <el-select v-model="createForm.fromWarehouseId" placeholder="请选择出库仓库" style="width:100%">
            <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入库仓库" prop="toWarehouseId">
          <el-select v-model="createForm.toWarehouseId" placeholder="请选择入库仓库" style="width:100%">
            <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品ID" prop="productId">
          <el-input-number v-model="createForm.productId" :min="1" placeholder="商品ID" style="width:100%" />
        </el-form-item>
        <el-form-item label="调拨数量" prop="transferQuantity">
          <el-input-number v-model="createForm.transferQuantity" :min="1" placeholder="调拨数量" style="width:100%" />
        </el-form-item>
        <el-form-item label="调拨原因">
          <el-input v-model="createForm.transferReason" type="textarea" :rows="2" placeholder="请输入调拨原因" />
        </el-form-item>
        <el-form-item label="申请人" prop="applicant">
          <el-input v-model="createForm.applicant" placeholder="请输入申请人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">提交</el-button>
      </template>
    </el-dialog>

    <!-- 审核 Dialog -->
    <el-dialog v-model="auditDialogVisible" :title="auditPass ? '审核通过' : '驳回审核'" width="480px">
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="审核人">
          <el-input v-model="auditForm.auditPerson" placeholder="请输入审核人" />
        </el-form-item>
        <el-form-item v-if="!auditPass" label="驳回原因">
          <el-input v-model="auditForm.reason" type="textarea" :rows="3" placeholder="请输入驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button :type="auditPass ? 'success' : 'danger'" :loading="submitting" @click="submitAudit">
          {{ auditPass ? '确认通过' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情 Dialog -->
    <el-dialog v-model="detailDialogVisible" title="调拨单详情" width="680px">
      <el-descriptions :column="2" border v-if="detailData">
        <el-descriptions-item label="调拨单号">{{ detailData.transferNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTag(detailData.status)" size="small">{{ statusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="出库仓库">{{ detailData.fromWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="入库仓库">{{ detailData.toWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ detailData.productName }}</el-descriptions-item>
        <el-descriptions-item label="调拨数量">{{ detailData.transferQuantity }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailData.applicant }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ detailData.auditor }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="调拨原因" :span="2">{{ detailData.transferReason }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ===================== 统计 =====================
const statistics = reactive({
  pendingCount: undefined as number | undefined,
  executingCount: undefined as number | undefined,
  completedTodayCount: undefined as number | undefined,
  totalCount: undefined as number | undefined
})

const loadStatistics = async () => {
  try {
    const res = await request<any>({ url: '/inventory/stock-transfer/list', method: 'get', params: { status: 0 } })
    if (res?.data) statistics.pendingCount = (res.data as any[]).length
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

// ===================== 列表 =====================
const searchForm = reactive({
  warehouseId: undefined as number | undefined,
  status: undefined as number | undefined
})
const tableData = ref<any[]>([])
const loading = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (searchForm.warehouseId) params.warehouseId = searchForm.warehouseId
    if (searchForm.status !== undefined) params.status = searchForm.status
    const res = await request<any>({ url: '/inventory/stock-transfer/list', method: 'get', params })
    if (res?.data) {
      const list: any[] = res.data.records || res.data || []
      pagination.total = res.data.total || list.length
      const start = (pagination.current - 1) * pagination.size
      tableData.value = list.slice(start, start + pagination.size)
    }
  } catch { ElMessage.error('加载调拨数据失败') } finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => {
  searchForm.warehouseId = undefined
  searchForm.status = undefined
  pagination.current = 1
  loadData()
}

// ===================== 新建 =====================
const createDialogVisible = ref(false)
const createFormRef = ref()
const submitting = ref(false)
const createForm = reactive({
  fromWarehouseId: undefined as number | undefined,
  toWarehouseId: undefined as number | undefined,
  productId: undefined as number | undefined,
  transferQuantity: 1,
  transferReason: '',
  applicant: ''
})
const createRules = {
  fromWarehouseId: [{ required: true, message: '请选择出库仓库', trigger: 'change' }],
  toWarehouseId: [{ required: true, message: '请选择入库仓库', trigger: 'change' }],
  productId: [{ required: true, message: '请输入商品ID', trigger: 'blur' }],
  transferQuantity: [{ required: true, message: '请输入调拨数量', trigger: 'blur' }],
  applicant: [{ required: true, message: '请输入申请人', trigger: 'blur' }]
}

const openCreateDialog = () => {
  Object.assign(createForm, { fromWarehouseId: undefined, toWarehouseId: undefined, productId: undefined, transferQuantity: 1, transferReason: '', applicant: '' })
  createDialogVisible.value = true
}

const submitCreate = async () => {
  await createFormRef.value?.validate()
  submitting.value = true
  try {
    await request<any>({ url: '/inventory/stock-transfer/create', method: 'post', data: createForm })
    ElMessage.success('调拨单创建成功')
    createDialogVisible.value = false
    loadData()
  } catch { ElMessage.error('创建失败') } finally { submitting.value = false }
}

// ===================== 审核 =====================
const auditDialogVisible = ref(false)
const auditPass = ref(true)
const auditForm = reactive({ transferNo: '', auditPerson: '', reason: '' })
const openAuditDialog = (row: any, pass: boolean) => {
  auditForm.transferNo = row.transferNo
  auditForm.auditPerson = ''
  auditForm.reason = ''
  auditPass.value = pass
  auditDialogVisible.value = true
}

const submitAudit = async () => {
  submitting.value = true
  try {
    await request<any>({
      url: '/inventory/stock-transfer/audit',
      method: 'post',
      params: {
        transferNo: auditForm.transferNo,
        auditPerson: auditForm.auditPerson,
        pass: auditPass.value,
        reason: auditForm.reason
      }
    })
    ElMessage.success(auditPass.value ? '审核通过' : '已驳回')
    auditDialogVisible.value = false
    loadData()
  } catch { ElMessage.error('操作失败') } finally { submitting.value = false }
}

// ===================== 执行 =====================
const executeOut = async (row: any) => {
  ElMessageBox.prompt('请输入出库操作人', '执行出库', { inputPlaceholder: '操作人姓名' }).then(async ({ value }) => {
    try {
      await request<any>({ url: '/inventory/stock-transfer/execute-out', method: 'post', params: { transferNo: row.transferNo, outPerson: value } })
      ElMessage.success('出库执行成功')
      loadData()
    } catch { ElMessage.error('执行失败') }
  }).catch(() => {})
}

const executeIn = async (row: any) => {
  ElMessageBox.prompt('请输入入库操作人', '执行入库', { inputPlaceholder: '操作人姓名' }).then(async ({ value }) => {
    try {
      await request<any>({ url: '/inventory/stock-transfer/execute-in', method: 'post', params: { transferNo: row.transferNo, inPerson: value } })
      ElMessage.success('入库执行成功')
      loadData()
    } catch { ElMessage.error('执行失败') }
  }).catch(() => {})
}

const cancelTransfer = async (row: any) => {
  ElMessageBox.prompt('请输入取消原因', '取消调拨', { inputPlaceholder: '取消原因' }).then(async ({ value }) => {
    try {
      await request<any>({ url: '/inventory/stock-transfer/cancel', method: 'post', params: { transferNo: row.transferNo, reason: value } })
      ElMessage.success('已取消')
      loadData()
    } catch { ElMessage.error('取消失败') }
  }).catch(() => {})
}

// ===================== 详情 =====================
const detailDialogVisible = ref(false)
const detailData = ref<any>(null)
const viewDetail = async (row: any) => {
  try {
    const res = await request<any>({ url: '/inventory/stock-transfer/detail', method: 'get', params: { transferNo: row.transferNo } })
    if (res?.data) {
      detailData.value = res.data
      detailDialogVisible.value = true
    }
  } catch { ElMessage.error('加载详情失败') }
}

// ===================== 工具 =====================
const statusLabel = (status: number) => {
  const map: Record<number, string> = { 0: '待审核', 1: '已审核', 2: '出库中', 3: '入库中', 4: '已完成', 5: '已取消' }
  return map[status] ?? '-'
}
const statusTag = (status: number) => {
  const map: Record<number, string> = { 0: 'warning', 1: 'primary', 2: 'warning', 3: 'primary', 4: 'success', 5: 'info' }
  return (map[status] ?? 'info') as any
}

onMounted(() => {
  loadWarehouses()
  loadData()
  loadStatistics()
})
</script>

<style scoped lang="scss">
.transfer-container {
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

.search-card,
.table-card {
  margin-bottom: 16px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
