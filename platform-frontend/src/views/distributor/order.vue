<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="分销商">
          <el-select v-model="searchForm.distributorId" placeholder="全部" clearable filterable style="width:180px">
            <el-option v-for="d in distributorOptions" :key="d.id" :label="d.distributorName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.orderStatus" placeholder="全部" clearable style="width:120px">
            <el-option label="待审核" :value="1" />
            <el-option label="已审核" :value="2" />
            <el-option label="已发货" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="付款状态">
          <el-select v-model="searchForm.paymentStatus" placeholder="全部" clearable style="width:110px">
            <el-option label="未付款" :value="1" />
            <el-option label="部分付款" :value="2" />
            <el-option label="已付款" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="searchForm.dateRange" type="daterange"
            start-placeholder="开始" end-placeholder="结束" format="YYYY-MM-DD" value-format="YYYY-MM-DD"
            style="width:220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :span="6" v-for="s in stats" :key="s.key">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-value">{{ statData[s.key] || 0 }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>分销订单列表</span>
          <el-button type="primary" @click="handleAdd">新增订单</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="distributorName" label="分销商" min-width="150" />
        <el-table-column prop="orderDate" label="订单日期" width="110" />
        <el-table-column prop="totalQty" label="数量" width="70" align="center" />
        <el-table-column prop="totalAmount" label="总金额" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column prop="payAmount" label="应付金额" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.payAmount) }}</template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="订单状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="orderStatusMap[row.orderStatus]?.type" size="small">
              {{ orderStatusMap[row.orderStatus]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentStatus" label="付款状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="payStatusMap[row.paymentStatus]?.type" size="small">
              {{ payStatusMap[row.paymentStatus]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentDueDate" label="应付款日" width="110" />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">详情</el-button>
            <el-button v-if="row.orderStatus === 1" type="success" link size="small" @click="handleAudit(row, 2)">通过</el-button>
            <el-button v-if="row.orderStatus === 1" type="danger" link size="small" @click="handleAudit(row, 3)">拒绝</el-button>
            <el-button v-if="row.orderStatus <= 2" type="warning" link size="small" @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="mt-16"
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @change="fetchData" />
    </el-card>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="800px">
      <div v-if="currentOrder">
        <el-descriptions :column="3" border size="small">
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="分销商">{{ currentOrder.distributorName }}</el-descriptions-item>
          <el-descriptions-item label="订单日期">{{ currentOrder.orderDate }}</el-descriptions-item>
          <el-descriptions-item label="总金额">{{ formatMoney(currentOrder.totalAmount) }}</el-descriptions-item>
          <el-descriptions-item label="应付金额">{{ formatMoney(currentOrder.payAmount) }}</el-descriptions-item>
          <el-descriptions-item label="应付款日">{{ currentOrder.paymentDueDate }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="收货电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item label="买家留言" :span="3">{{ currentOrder.buyerMessage || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:12px;font-weight:600;margin-bottom:8px">订单明细</div>
        <el-table :data="orderDetails" border size="small">
          <el-table-column prop="lineNo" label="行号" width="60" align="center" />
          <el-table-column prop="productCode" label="商品编码" width="120" />
          <el-table-column prop="productName" label="商品名称" min-width="150" />
          <el-table-column prop="specification" label="规格" width="100" />
          <el-table-column prop="unit" label="单位" width="60" align="center" />
          <el-table-column prop="orderQty" label="数量" width="70" align="center" />
          <el-table-column prop="unitPrice" label="单价" width="90" align="right" />
          <el-table-column prop="amount" label="金额" width="100" align="right">
            <template #default="{ row }">{{ formatMoney(row.amount) }}</template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 新增订单弹窗 -->
    <el-dialog v-model="addDialogVisible" title="新增分销订单" width="750px">
      <el-form ref="addFormRef" :model="addForm" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分销商" required>
              <el-select v-model="addForm.order.distributorId" placeholder="请选择分销商"
                filterable @change="onDistributorChange" style="width:100%">
                <el-option v-for="d in distributorOptions" :key="d.id" :label="d.distributorName" :value="d.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望送货日">
              <el-date-picker v-model="addForm.order.expectedDeliveryDate" type="date"
                format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收货人">
              <el-input v-model="addForm.order.receiverName" placeholder="收货人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收货电话">
              <el-input v-model="addForm.order.receiverPhone" placeholder="联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="收货地址">
              <el-input v-model="addForm.order.receiverAddress" placeholder="详细收货地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <div style="margin-bottom:8px;display:flex;justify-content:space-between;align-items:center">
          <span style="font-weight:600">订单明细</span>
          <el-button size="small" @click="addDetailLine">添加商品行</el-button>
        </div>
        <el-table :data="addForm.details" border size="small">
          <el-table-column label="商品编码" width="130">
            <template #default="{ row }">
              <el-input v-model="row.productCode" size="small" placeholder="商品编码" />
            </template>
          </el-table-column>
          <el-table-column label="商品名称" min-width="130">
            <template #default="{ row }">
              <el-input v-model="row.productName" size="small" placeholder="商品名称" />
            </template>
          </el-table-column>
          <el-table-column label="规格" width="100">
            <template #default="{ row }">
              <el-input v-model="row.specification" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="单位" width="70">
            <template #default="{ row }">
              <el-input v-model="row.unit" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="数量" width="80">
            <template #default="{ row }">
              <el-input-number v-model="row.orderQty" :min="1" size="small" style="width:70px" />
            </template>
          </el-table-column>
          <el-table-column label="单价" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.unitPrice" :min="0" :precision="2" size="small" style="width:90px" />
            </template>
          </el-table-column>
          <el-table-column label="金额" width="100" align="right">
            <template #default="{ row }">{{ formatMoney(row.orderQty * row.unitPrice) }}</template>
          </el-table-column>
          <el-table-column label="" width="50" align="center">
            <template #default="{ $index }">
              <el-button type="danger" link size="small" @click="removeDetailLine($index)">删</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="margin-top:8px;text-align:right;font-size:14px">
          合计：<strong>{{ formatMoney(calcTotal()) }}</strong>
        </div>
        <el-form-item label="买家留言" style="margin-top:12px">
          <el-input v-model="addForm.order.buyerMessage" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmitOrder">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const BASE = '/api/distributor/order'
const DIST_BASE = '/api/distributor'

const orderStatusMap: Record<number, { label: string; type: string }> = {
  1: { label: '待审核', type: 'warning' },
  2: { label: '已审核', type: 'primary' },
  3: { label: '已发货', type: 'success' },
  4: { label: '已完成', type: 'info' },
  5: { label: '已取消', type: 'danger' }
}
const payStatusMap: Record<number, { label: string; type: string }> = {
  1: { label: '未付款', type: 'danger' },
  2: { label: '部分付款', type: 'warning' },
  3: { label: '已付款', type: 'success' }
}
const stats = [
  { key: 'total', label: '总订单' },
  { key: 'pending', label: '待审核' },
  { key: 'approved', label: '已审核' },
  { key: 'shipped', label: '已发货' }
]

const loading = ref(false)
const saving = ref(false)
const tableData = ref<any[]>([])
const pagination = reactive({ pageNum: 1, pageSize: 20, total: 0 })
const searchForm = reactive({ distributorId: null, orderStatus: null, paymentStatus: null, dateRange: null as any })
const distributorOptions = ref<any[]>([])
const statData = ref<any>({})

function formatMoney(val: any) {
  if (val == null) return '0.00'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

async function fetchData() {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.pageNum, pageSize: pagination.pageSize }
    if (searchForm.distributorId) params.distributorId = searchForm.distributorId
    if (searchForm.orderStatus) params.orderStatus = searchForm.orderStatus
    if (searchForm.paymentStatus) params.paymentStatus = searchForm.paymentStatus
    if (searchForm.dateRange) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    const res = await axios.get(BASE + '/page', { params })
    tableData.value = res.data.data?.records || []
    pagination.total = res.data.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function fetchStats() {
  const res = await axios.get(BASE + '/statistics')
  statData.value = res.data.data || {}
}

async function fetchDistributors() {
  const res = await axios.get(DIST_BASE + '/list', { params: { status: 1 } })
  distributorOptions.value = res.data.data || []
}

function handleSearch() { pagination.pageNum = 1; fetchData() }
function handleReset() {
  Object.assign(searchForm, { distributorId: null, orderStatus: null, paymentStatus: null, dateRange: null })
  handleSearch()
}

// 详情
const detailDialogVisible = ref(false)
const currentOrder = ref<any>(null)
const orderDetails = ref<any[]>([])

async function handleViewDetail(row: any) {
  currentOrder.value = row
  const res = await axios.get(`${BASE}/${row.id}/details`)
  orderDetails.value = res.data.data || []
  detailDialogVisible.value = true
}

// 审核
async function handleAudit(row: any, auditStatus: number) {
  const label = auditStatus === 2 ? '通过' : '拒绝'
  let auditReason = ''
  if (auditStatus === 3) {
    const result = await ElMessageBox.prompt('请输入拒绝原因', '审核拒绝', { inputPlaceholder: '拒绝原因' })
    auditReason = result.value
  } else {
    await ElMessageBox.confirm(`确定审核通过订单「${row.orderNo}」？`, '提示', { type: 'warning' })
  }
  await axios.put(`${BASE}/${row.id}/audit`, { auditStatus, auditReason, auditBy: 'admin' })
  ElMessage.success(`审核${label}`)
  fetchData(); fetchStats()
}

// 取消
async function handleCancel(row: any) {
  const result = await ElMessageBox.prompt('请输入取消原因', '取消订单', { inputPlaceholder: '取消原因' })
  await axios.put(`${BASE}/${row.id}/cancel`, { reason: result.value })
  ElMessage.success('订单已取消')
  fetchData(); fetchStats()
}

// 新增订单
const addDialogVisible = ref(false)
const addForm = reactive<any>({ order: {}, details: [] })

function handleAdd() {
  addForm.order = { distributorId: null, distributorCode: '', distributorName: '', receiverName: '', receiverPhone: '', receiverAddress: '', buyerMessage: '' }
  addForm.details = [{ productCode: '', productName: '', specification: '', unit: 'kg', orderQty: 1, unitPrice: 0 }]
  addDialogVisible.value = true
}

function onDistributorChange(id: number) {
  const d = distributorOptions.value.find(x => x.id === id)
  if (d) {
    addForm.order.distributorCode = d.distributorCode
    addForm.order.distributorName = d.distributorName
    addForm.order.paymentTerm = d.paymentTerm
    addForm.order.paymentTermDays = d.paymentTermDays
  }
}

function addDetailLine() {
  addForm.details.push({ productCode: '', productName: '', specification: '', unit: 'kg', orderQty: 1, unitPrice: 0 })
}

function removeDetailLine(index: number) {
  addForm.details.splice(index, 1)
}

function calcTotal() {
  return addForm.details.reduce((sum: number, d: any) => sum + (d.orderQty || 0) * (d.unitPrice || 0), 0)
}

async function handleSubmitOrder() {
  if (!addForm.order.distributorId) { ElMessage.warning('请选择分销商'); return }
  if (addForm.details.length === 0) { ElMessage.warning('请添加订单明细'); return }
  saving.value = true
  try {
    await axios.post(BASE + '/submit', { order: addForm.order, details: addForm.details })
    ElMessage.success('订单提交成功')
    addDialogVisible.value = false
    fetchData(); fetchStats()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '提交失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchData()
  fetchStats()
  fetchDistributors()
})
</script>

<style scoped>
.page-container { padding: 16px; }
.search-card { margin-bottom: 12px; }
.stat-row { margin-bottom: 12px; }
.stat-card { text-align: center; padding: 8px 0; }
.stat-value { font-size: 28px; font-weight: 700; color: #409eff; }
.stat-label { font-size: 12px; color: #888; margin-top: 4px; }
.mt-16 { margin-top: 16px; }
</style>
