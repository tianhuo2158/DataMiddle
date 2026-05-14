<template>
  <div class="production-order-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="工单状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width:130px">
            <el-option label="待审核" :value="1" />
            <el-option label="待生产" :value="2" />
            <el-option label="生产中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="工单编号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入工单编号" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.productName" placeholder="请输入商品名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate"><el-icon><Plus /></el-icon>新建工单</el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="orderNo" label="工单编号" width="180" show-overflow-tooltip />
        <el-table-column prop="productName" label="生产商品" min-width="160" show-overflow-tooltip />
        <el-table-column prop="orderType" label="工单类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.orderType === 1" type="primary">成品生产</el-tag>
            <el-tag v-else-if="row.orderType === 2" type="warning">半成品生产</el-tag>
            <el-tag v-else type="info">组装加工</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="planQty" label="计划数量" width="100" align="right">
          <template #default="{ row }">{{ row.planQty }} {{ row.unit }}</template>
        </el-table-column>
        <el-table-column prop="actualQty" label="实际数量" width="100" align="right">
          <template #default="{ row }">{{ row.actualQty || '-' }}</template>
        </el-table-column>
        <el-table-column prop="planStartTime" label="计划开始" width="170" />
        <el-table-column prop="planEndTime" label="计划完成" width="170" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getProdStatusType(row.status)">{{ getProdStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalCost" label="总成本" width="110" align="right">
          <template #default="{ row }">
            <span v-if="row.totalCost" class="amount">¥{{ formatAmount(row.totalCost) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 1" type="success" link size="small" @click="handleAudit(row, true)">审核通过</el-button>
            <el-button v-if="row.status === 1" type="danger" link size="small" @click="handleAudit(row, false)">审核驳回</el-button>
            <el-button v-if="row.status === 2" type="primary" link size="small" @click="handleStart(row)">开始生产</el-button>
            <el-button v-if="row.status === 3" type="success" link size="small" @click="handleFinish(row)">完成生产</el-button>
            <el-button v-if="row.status !== 4 && row.status !== 5" type="danger" link size="small" @click="handleCancel(row)">取消</el-button>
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
          @size-change="(v) => { pagination.pageSize = v; pagination.page = 1; loadData() }"
          @current-change="(v) => { pagination.page = v; loadData() }"
        />
      </div>
    </el-card>

    <!-- 新建/详情弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="720px" @close="resetDialogForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品编码" prop="productCode">
              <el-input v-model="formData.productCode" placeholder="请输入商品编码" :readonly="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="formData.productName" placeholder="请输入商品名称" :readonly="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="工单类型" prop="orderType">
              <el-select v-model="formData.orderType" style="width:100%" :disabled="isDetail">
                <el-option label="成品生产" :value="1" />
                <el-option label="半成品生产" :value="2" />
                <el-option label="组装加工" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计划生产数量" prop="planQty">
              <el-input-number v-model="formData.planQty" :min="0.01" :precision="2" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="单位">
              <el-input v-model="formData.unit" placeholder="如：个/箱/kg" :readonly="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="BOM编码">
              <el-input v-model="formData.bomCode" placeholder="请输入BOM编码" :readonly="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="计划开始时间">
              <el-date-picker v-model="formData.planStartTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计划完成时间">
              <el-date-picker v-model="formData.planEndTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" :disabled="isDetail" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="创建人">
          <el-input v-model="formData.createPerson" placeholder="请输入创建人姓名" :readonly="isDetail" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" :readonly="isDetail" placeholder="请输入备注" />
        </el-form-item>
        <!-- 详情模式成本信息 -->
        <template v-if="isDetail">
          <el-divider>成本信息</el-divider>
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="原料成本"><el-input :value="formData.materialCost ? '¥' + formData.materialCost : '-'" readonly /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="加工费成本"><el-input :value="formData.processingCost ? '¥' + formData.processingCost : '-'" readonly /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="总成本"><el-input :value="formData.totalCost ? '¥' + formData.totalCost : '-'" readonly /></el-form-item>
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

const searchForm = reactive({ status: null as number | null, orderNo: '', productName: '' })
const pagination = reactive({ page: 1, pageSize: 10, total: 0 })

const formData = reactive({
  productCode: '', productName: '', orderType: 1, planQty: 1, unit: '个',
  bomCode: '', planStartTime: '', planEndTime: '', createPerson: '', remark: '',
  materialCost: null as any, processingCost: null as any, totalCost: null as any
})

const formRules = {
  productCode: [{ required: true, message: '请输入商品编码', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  orderType: [{ required: true, message: '请选择工单类型', trigger: 'change' }],
  planQty: [{ required: true, message: '请输入计划数量', trigger: 'blur' }]
}

const prodStatusMap: Record<number, { label: string; type: string }> = {
  1: { label: '待审核', type: 'warning' },
  2: { label: '待生产', type: 'info' },
  3: { label: '生产中', type: 'primary' },
  4: { label: '已完成', type: 'success' },
  5: { label: '已取消', type: 'danger' }
}
const getProdStatusLabel = (s: number) => prodStatusMap[s]?.label || '未知'
const getProdStatusType = (s: number) => prodStatusMap[s]?.type || 'info'
const formatAmount = (v: any) => v ? Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 2 }) : '0.00'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (searchForm.status !== null) params.status = searchForm.status
    const res = await axios.get(`${BASE_URL}/production/order/list`, { params, headers: authHeaders() })
    if (res.data.code === 200) {
      let list = res.data.data || []
      if (searchForm.orderNo) list = list.filter((r: any) => r.orderNo?.includes(searchForm.orderNo))
      if (searchForm.productName) list = list.filter((r: any) => r.productName?.includes(searchForm.productName))
      tableData.value = list
      pagination.total = list.length
    }
  } catch { ElMessage.error('加载失败') } finally { loading.value = false }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { searchForm.status = null; searchForm.orderNo = ''; searchForm.productName = ''; loadData() }

const resetDialogForm = () => {
  Object.assign(formData, { productCode: '', productName: '', orderType: 1, planQty: 1, unit: '个', bomCode: '', planStartTime: '', planEndTime: '', createPerson: '', remark: '', materialCost: null, processingCost: null, totalCost: null })
}

const handleCreate = () => { resetDialogForm(); isDetail.value = false; dialogTitle.value = '新建生产工单'; dialogVisible.value = true }

const handleDetail = (row: any) => {
  Object.assign(formData, row); isDetail.value = true; dialogTitle.value = '生产工单详情'; dialogVisible.value = true
}

const handleConfirmCreate = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    await axios.post(`${BASE_URL}/production/order/create`, formData, { headers: authHeaders() })
    ElMessage.success('创建成功'); dialogVisible.value = false; loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '创建失败') } finally { submitLoading.value = false }
}

const handleAudit = async (row: any, pass: boolean) => {
  const action = pass ? '审核通过' : '审核驳回'
  let reason = ''
  if (!pass) {
    const r = await ElMessageBox.prompt('请输入驳回原因', '审核驳回', { confirmButtonText: '确定', cancelButtonText: '取消' })
    reason = r.value || ''
  } else {
    await ElMessageBox.confirm(`确认审核通过工单【${row.orderNo}】？`, '提示', { type: 'warning' })
  }
  try {
    await axios.post(`${BASE_URL}/production/order/audit?orderNo=${row.orderNo}&auditPerson=admin&pass=${pass}&reason=${encodeURIComponent(reason)}`, {}, { headers: authHeaders() })
    ElMessage.success(`${action}成功`); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

const handleStart = async (row: any) => {
  await ElMessageBox.confirm(`确认开始生产工单【${row.orderNo}】？`, '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE_URL}/production/order/start?orderNo=${row.orderNo}&startPerson=admin`, {}, { headers: authHeaders() })
    ElMessage.success('已开始生产'); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

const handleFinish = async (row: any) => {
  await ElMessageBox.confirm(`确认完成生产工单【${row.orderNo}】？`, '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE_URL}/production/order/finish?orderNo=${row.orderNo}&finishPerson=admin`, {}, { headers: authHeaders() })
    ElMessage.success('生产已完成'); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

const handleCancel = async (row: any) => {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消工单', { confirmButtonText: '确定', cancelButtonText: '返回', inputPlaceholder: '请输入取消原因' })
  try {
    await axios.post(`${BASE_URL}/production/order/cancel?orderNo=${row.orderNo}&reason=${encodeURIComponent(reason || '')}`, {}, { headers: authHeaders() })
    ElMessage.success('已取消'); loadData()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.production-order-container {
  .search-card { margin-bottom: 12px; }
  .toolbar-card { margin-bottom: 12px; :deep(.el-card__body) { padding: 12px 20px; } }
  .table-card { :deep(.el-card__body) { padding: 0; } }
  .pagination-wrapper { padding: 16px 20px; display: flex; justify-content: flex-end; }
  .amount { font-weight: 500; color: #e6a23c; }
}
</style>
