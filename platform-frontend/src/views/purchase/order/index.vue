<template>
  <div class="purchase-order-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单编号" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width:140px">
            <el-option label="草稿" :value="0" />
            <el-option label="待审批" :value="1" />
            <el-option label="审批中" :value="2" />
            <el-option label="已审批" :value="3" />
            <el-option label="已发货" :value="4" />
            <el-option label="已完成" :value="5" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="searchForm.supplierName" placeholder="请输入供应商名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate"><el-icon><Plus /></el-icon>新建采购单</el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="orderNo" label="采购单号" width="180" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="供应商" min-width="160" show-overflow-tooltip />
        <el-table-column prop="orderDate" label="下单日期" width="120" />
        <el-table-column prop="requiredDate" label="要求到货" width="120" />
        <el-table-column prop="finalAmount" label="订单金额" width="120" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ formatAmount(row.finalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="buyer" label="采购员" width="100" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approvalStatus" label="审批状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.approvalStatus === 'APPROVED'" type="success">已审批</el-tag>
            <el-tag v-else-if="row.approvalStatus === 'REJECTED'" type="danger">已拒绝</el-tag>
            <el-tag v-else-if="row.approvalStatus === 'PENDING'" type="warning">待审批</el-tag>
            <el-tag v-else type="info">-</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              type="warning" link size="small"
              @click="handleSubmit(row)"
            >提交审批</el-button>
            <el-button
              v-if="row.status === 1 || row.status === 2"
              type="success" link size="small"
              @click="handleApprove(row)"
            >审批通过</el-button>
            <el-button
              v-if="row.status !== 5 && row.status !== 9"
              type="danger" link size="small"
              @click="handleCancel(row)"
            >取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 新建/详情弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="760px" @close="resetForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="供应商名称" prop="supplierName">
              <el-input v-model="formData.supplierName" placeholder="请输入供应商名称" :readonly="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商联系人">
              <el-input v-model="formData.supplierContact" placeholder="联系人姓名" :readonly="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="下单日期" prop="orderDate">
              <el-date-picker v-model="formData.orderDate" type="date" value-format="YYYY-MM-DD" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="要求到货日期">
              <el-date-picker v-model="formData.requiredDate" type="date" value-format="YYYY-MM-DD" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="采购员">
              <el-input v-model="formData.buyer" placeholder="请输入采购员姓名" :readonly="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="付款方式">
              <el-input v-model="formData.paymentMethod" placeholder="如：月结/现款" :readonly="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="订单总金额">
              <el-input-number v-model="formData.totalAmount" :min="0" :precision="2" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最终金额">
              <el-input-number v-model="formData.finalAmount" :min="0" :precision="2" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="交货地址">
          <el-input v-model="formData.deliveryAddress" placeholder="请输入交货地址" :readonly="isDetail" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" :readonly="isDetail" />
        </el-form-item>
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
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE_URL = '/api'
const getToken = () => localStorage.getItem('token') || ''
const authHeaders = () => ({ Authorization: `Bearer ${getToken()}` })

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isDetail = ref(false)
const formRef = ref()

const searchForm = reactive({ orderNo: '', status: null as number | null, supplierName: '' })
const pagination = reactive({ page: 1, pageSize: 10, total: 0 })

const formData = reactive({
  supplierName: '', supplierContact: '', supplierPhone: '',
  orderDate: '', requiredDate: '', buyer: '', paymentMethod: '',
  totalAmount: 0, finalAmount: 0, deliveryAddress: '', remark: ''
})

const formRules = {
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  orderDate: [{ required: true, message: '请选择下单日期', trigger: 'change' }]
}

const statusMap: Record<number, { label: string; type: string }> = {
  0: { label: '草稿', type: 'info' },
  1: { label: '待审批', type: 'warning' },
  2: { label: '审批中', type: 'warning' },
  3: { label: '已审批', type: 'success' },
  4: { label: '已发货', type: 'primary' },
  5: { label: '已完成', type: 'success' },
  9: { label: '已取消', type: 'danger' }
}

const getStatusLabel = (s: number) => statusMap[s]?.label || '未知'
const getStatusType = (s: number) => statusMap[s]?.type || 'info'
const formatAmount = (v: any) => v ? Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 2 }) : '0.00'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: pagination.page, pageSize: pagination.pageSize }
    if (searchForm.orderNo) params.orderNo = searchForm.orderNo
    if (searchForm.status !== null) params.status = searchForm.status
    const res = await axios.get(`${BASE_URL}/purchase/order/list`, { params, headers: authHeaders() })
    if (res.data.code === 200) {
      tableData.value = res.data.data?.records || []
      pagination.total = res.data.data?.total || 0
    }
  } catch { ElMessage.error('加载失败') } finally { loading.value = false }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { searchForm.orderNo = ''; searchForm.status = null; searchForm.supplierName = ''; pagination.page = 1; loadData() }
const handleSizeChange = (v: number) => { pagination.pageSize = v; pagination.page = 1; loadData() }
const handlePageChange = (v: number) => { pagination.page = v; loadData() }

const resetForm = () => {
  Object.assign(formData, { supplierName: '', supplierContact: '', supplierPhone: '', orderDate: '', requiredDate: '', buyer: '', paymentMethod: '', totalAmount: 0, finalAmount: 0, deliveryAddress: '', remark: '' })
}

const handleCreate = () => {
  resetForm(); isDetail.value = false; dialogTitle.value = '新建采购订单'; dialogVisible.value = true
}

const handleDetail = (row: any) => {
  Object.assign(formData, row); isDetail.value = true; dialogTitle.value = '采购订单详情'; dialogVisible.value = true
}

const handleConfirmCreate = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    await axios.post(`${BASE_URL}/purchase/order/create`, formData, { headers: authHeaders() })
    ElMessage.success('创建成功')
    dialogVisible.value = false
    loadData()
  } catch { ElMessage.error('创建失败') } finally { submitLoading.value = false }
}

const handleSubmit = async (row: any) => {
  await ElMessageBox.confirm(`确认提交采购单【${row.orderNo}】到审批？`, '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE_URL}/purchase/order/submit?orderId=${row.id}`, {}, { headers: authHeaders() })
    ElMessage.success('提交成功')
    loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '提交失败') }
}

const handleApprove = async (row: any) => {
  await ElMessageBox.confirm(`确认审批通过采购单【${row.orderNo}】？`, '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE_URL}/purchase/order/approve`, { orderId: row.id, approvalLevel: 1, approvalResult: 'APPROVED', approvalRemark: '通过' }, { headers: authHeaders() })
    ElMessage.success('审批通过')
    loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '审批失败') }
}

const handleCancel = async (row: any) => {
  const { value: reason } = await ElMessageBox.prompt(`请输入取消原因`, '取消采购单', { confirmButtonText: '确定取消', cancelButtonText: '返回', inputPlaceholder: '请输入取消原因' })
  try {
    await axios.post(`${BASE_URL}/purchase/order/cancel?orderId=${row.id}&reason=${encodeURIComponent(reason || '')}`, {}, { headers: authHeaders() })
    ElMessage.success('已取消')
    loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.purchase-order-container {
  .search-card { margin-bottom: 12px; }
  .toolbar-card { margin-bottom: 12px; :deep(.el-card__body) { padding: 12px 20px; } }
  .table-card { :deep(.el-card__body) { padding: 0; } }
  .pagination-wrapper { padding: 16px 20px; display: flex; justify-content: flex-end; }
  .amount { font-weight: 500; color: #e6a23c; }
}
</style>
