<template>
  <div class="sales-order-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入销售单号" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="客户名称">
          <el-input v-model="searchForm.customerName" placeholder="请输入客户名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width:140px">
            <el-option label="草稿" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="已审核" :value="2" />
            <el-option label="部分出库" :value="3" />
            <el-option label="全部出库" :value="4" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate"><el-icon><Plus /></el-icon>新建销售单</el-button>
      <el-button
        type="success"
        :disabled="selectedRows.length === 0"
        @click="handleBatchApprove"
      >
        <el-icon><CircleCheck /></el-icon>批量审核
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="tableData"
        border stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="orderNo" label="销售单号" width="180" show-overflow-tooltip />
        <el-table-column prop="customerName" label="客户名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="orderDate" label="订单日期" width="120" />
        <el-table-column prop="expectedDeliveryDate" label="预计交货" width="120" />
        <el-table-column prop="totalAmount" label="订单金额" width="120" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ formatAmount(row.totalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getSalesStatusType(row.status)">{{ getSalesStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditStatus" label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 1" type="success">已审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 2" type="danger">已拒绝</el-tag>
            <el-tag v-else type="warning">待审核</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="wdtPushStatus" label="旺店通" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.wdtPushStatus === 1" type="success" size="small">已推送</el-tag>
            <el-tag v-else-if="row.wdtPushStatus === 2" type="danger" size="small">推送失败</el-tag>
            <el-tag v-else type="info" size="small">未推送</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 0" type="warning" link size="small" @click="handleSubmitAudit(row)">提交审核</el-button>
            <el-button v-if="row.status === 1" type="success" link size="small" @click="handleApprove(row)">审核通过</el-button>
            <el-button v-if="row.status === 2 && row.wdtPushStatus !== 1" type="primary" link size="small" @click="handlePushWdt(row)">推旺店通</el-button>
            <el-button v-if="row.status !== 4 && row.status !== 9" type="danger" link size="small" @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 新建/详情弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="720px" @close="resetDialogForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="客户名称" prop="customerName">
              <el-input v-model="formData.customerName" placeholder="请输入客户名称" :readonly="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单日期" prop="orderDate">
              <el-date-picker v-model="formData.orderDate" type="date" value-format="YYYY-MM-DD" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="预计交货日期">
              <el-date-picker v-model="formData.expectedDeliveryDate" type="date" value-format="YYYY-MM-DD" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单金额">
              <el-input-number v-model="formData.totalAmount" :min="0" :precision="2" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" :readonly="isDetail" placeholder="请输入备注" />
        </el-form-item>
        <!-- 详情模式下展示物流信息 -->
        <template v-if="isDetail && formData.trackingNo">
          <el-divider>物流信息</el-divider>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="物流公司"><el-input :value="formData.logisticsName" readonly /></el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="快递单号"><el-input :value="formData.trackingNo" readonly /></el-form-item>
            </el-col>
          </el-row>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ isDetail ? '关闭' : '取消' }}</el-button>
        <el-button v-if="!isDetail" type="primary" :loading="submitLoading" @click="handleConfirmCreate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, CircleCheck } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE_URL = '/api'
const getToken = () => localStorage.getItem('token') || ''
const authHeaders = () => ({ Authorization: `Bearer ${getToken()}` })

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const selectedRows = ref<any[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isDetail = ref(false)
const formRef = ref()

const searchForm = reactive({ orderNo: '', customerName: '', status: null as number | null })
const pagination = reactive({ current: 1, size: 10, total: 0 })

const formData = reactive({
  id: null as number | null,
  customerName: '', customerId: null as number | null,
  orderDate: '', expectedDeliveryDate: '',
  totalAmount: 0, remark: '',
  logisticsName: '', trackingNo: ''
})

const formRules = {
  customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }],
  orderDate: [{ required: true, message: '请选择订单日期', trigger: 'change' }]
}

const salesStatusMap: Record<number, { label: string; type: string }> = {
  0: { label: '草稿', type: 'info' },
  1: { label: '待审核', type: 'warning' },
  2: { label: '已审核', type: 'success' },
  3: { label: '部分出库', type: 'primary' },
  4: { label: '全部出库', type: 'success' },
  9: { label: '已取消', type: 'danger' }
}
const getSalesStatusLabel = (s: number) => salesStatusMap[s]?.label || '未知'
const getSalesStatusType = (s: number) => salesStatusMap[s]?.type || 'info'
const formatAmount = (v: any) => v ? Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 2 }) : '0.00'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: pagination.current, size: pagination.size }
    if (searchForm.orderNo) params.orderNo = searchForm.orderNo
    if (searchForm.status !== null) params.status = searchForm.status
    const res = await axios.get(`${BASE_URL}/sales/order/page`, { params, headers: authHeaders() })
    if (res.data.code === 200) {
      tableData.value = res.data.data?.records || []
      pagination.total = res.data.data?.total || 0
    }
  } catch { ElMessage.error('加载失败') } finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.orderNo = ''; searchForm.customerName = ''; searchForm.status = null; pagination.current = 1; loadData() }
const handleSizeChange = (v: number) => { pagination.size = v; pagination.current = 1; loadData() }
const handlePageChange = (v: number) => { pagination.current = v; loadData() }
const handleSelectionChange = (rows: any[]) => { selectedRows.value = rows }

const resetDialogForm = () => {
  Object.assign(formData, { id: null, customerName: '', customerId: null, orderDate: '', expectedDeliveryDate: '', totalAmount: 0, remark: '', logisticsName: '', trackingNo: '' })
}

const handleCreate = () => { resetDialogForm(); isDetail.value = false; dialogTitle.value = '新建销售订单'; dialogVisible.value = true }

const handleDetail = (row: any) => {
  Object.assign(formData, row); isDetail.value = true; dialogTitle.value = '销售订单详情'; dialogVisible.value = true
}

const handleConfirmCreate = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    await axios.post(`${BASE_URL}/sales/order`, formData, { headers: authHeaders() })
    ElMessage.success('创建成功'); dialogVisible.value = false; loadData()
  } catch { ElMessage.error('创建失败') } finally { submitLoading.value = false }
}

const handleSubmitAudit = async (row: any) => {
  await ElMessageBox.confirm(`确认提交销售单【${row.orderNo}】审核？`, '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE_URL}/sales/order/${row.id}/submit`, {}, { headers: authHeaders() })
    ElMessage.success('提交成功'); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

const handleApprove = async (row: any) => {
  await ElMessageBox.confirm(`确认审核通过销售单【${row.orderNo}】？`, '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE_URL}/sales/order/${row.id}/approve`, {}, { headers: authHeaders() })
    ElMessage.success('审核通过'); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

const handleCancel = async (row: any) => {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消销售单', { confirmButtonText: '确定', cancelButtonText: '返回', inputPlaceholder: '请输入取消原因' })
  try {
    await axios.post(`${BASE_URL}/sales/order/${row.id}/cancel?reason=${encodeURIComponent(reason || '')}`, {}, { headers: authHeaders() })
    ElMessage.success('已取消'); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

const handlePushWdt = async (row: any) => {
  await ElMessageBox.confirm(`确认推送销售单【${row.orderNo}】到旺店通？`, '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE_URL}/sales/order/${row.id}/push-wdt`, {}, { headers: authHeaders() })
    ElMessage.success('推送成功'); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '推送失败') }
}

const handleBatchApprove = async () => {
  await ElMessageBox.confirm(`确认批量审核通过 ${selectedRows.value.length} 条销售单？`, '提示', { type: 'warning' })
  try {
    const ids = selectedRows.value.map(r => r.id)
    const res = await axios.post(`${BASE_URL}/sales/order/batch-audit`, { orderIds: ids, auditStatus: 1, auditRemark: '批量审核通过' }, { headers: authHeaders() })
    ElMessage.success(`成功审核 ${res.data.data} 条`); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.sales-order-container {
  .search-card { margin-bottom: 12px; }
  .toolbar-card { margin-bottom: 12px; :deep(.el-card__body) { padding: 12px 20px; } }
  .table-card { :deep(.el-card__body) { padding: 0; } }
  .pagination-wrapper { padding: 16px 20px; display: flex; justify-content: flex-end; }
  .amount { font-weight: 500; color: #e6a23c; }
}
</style>
