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
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:110px">
            <el-option label="未收款" :value="1" />
            <el-option label="部分收款" :value="2" />
            <el-option label="已收款" :value="3" />
            <el-option label="逾期" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="到期日">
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

    <!-- Tab页签 -->
    <el-card class="table-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="应收账款" name="receivable">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px">
            <el-button type="danger" size="small" @click="handleRefreshOverdue">刷新逾期状态</el-button>
            <el-button type="success" @click="handleAddPayment">登记收款</el-button>
          </div>

          <el-table :data="tableData" v-loading="loading" border stripe>
            <el-table-column prop="receivableNo" label="应收单号" width="200" />
            <el-table-column prop="distributorName" label="分销商" min-width="140" />
            <el-table-column prop="sourceOrderNo" label="来源订单" width="180" />
            <el-table-column prop="receivableAmount" label="应收金额" width="110" align="right">
              <template #default="{ row }">{{ formatMoney(row.receivableAmount) }}</template>
            </el-table-column>
            <el-table-column prop="receivedAmount" label="已收金额" width="110" align="right">
              <template #default="{ row }">{{ formatMoney(row.receivedAmount) }}</template>
            </el-table-column>
            <el-table-column prop="remainAmount" label="剩余金额" width="110" align="right">
              <template #default="{ row }">
                <span :class="{ 'text-danger': row.remainAmount > 0 }">{{ formatMoney(row.remainAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="receivableDate" label="应收日期" width="110" />
            <el-table-column prop="dueDate" label="到期日" width="110">
              <template #default="{ row }">
                <span :class="{ 'text-danger': isOverdue(row.dueDate) && row.status !== 3 }">{{ row.dueDate }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="statusMap[row.status]?.type" size="small">{{ statusMap[row.status]?.label }}</el-tag>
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
        </el-tab-pane>

        <el-tab-pane label="对账单" name="statement">
          <el-form inline style="margin-bottom:12px">
            <el-form-item label="分销商">
              <el-select v-model="stmtForm.distributorId" placeholder="请选择分销商" filterable style="width:180px">
                <el-option v-for="d in distributorOptions" :key="d.id" :label="d.distributorName" :value="d.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="月份">
              <el-date-picker v-model="stmtForm.yearMonth" type="month"
                format="YYYY-MM" value-format="YYYY-MM" style="width:130px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="fetchStatement">查询对账单</el-button>
            </el-form-item>
          </el-form>

          <div v-if="stmtData">
            <el-descriptions :column="3" border size="small" style="margin-bottom:12px">
              <el-descriptions-item label="月份">{{ stmtData.yearMonth }}</el-descriptions-item>
              <el-descriptions-item label="应收笔数">{{ stmtData.recordCount }}</el-descriptions-item>
              <el-descriptions-item label="应收合计">
                <strong>{{ formatMoney(stmtData.totalReceivable) }}</strong>
              </el-descriptions-item>
              <el-descriptions-item label="已收合计">
                <span class="text-success">{{ formatMoney(stmtData.totalReceived) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="剩余应收">
                <span :class="stmtData.totalRemain > 0 ? 'text-danger' : 'text-success'">
                  {{ formatMoney(stmtData.totalRemain) }}
                </span>
              </el-descriptions-item>
            </el-descriptions>
            <el-table :data="stmtData.records" border size="small">
              <el-table-column prop="receivableNo" label="应收单号" width="200" />
              <el-table-column prop="sourceOrderNo" label="来源订单" width="180" />
              <el-table-column prop="receivableAmount" label="应收金额" width="110" align="right">
                <template #default="{ row }">{{ formatMoney(row.receivableAmount) }}</template>
              </el-table-column>
              <el-table-column prop="receivedAmount" label="已收金额" width="110" align="right">
                <template #default="{ row }">{{ formatMoney(row.receivedAmount) }}</template>
              </el-table-column>
              <el-table-column prop="dueDate" label="到期日" width="110" />
              <el-table-column prop="status" label="状态" width="90" align="center">
                <template #default="{ row }">
                  <el-tag :type="statusMap[row.status]?.type" size="small">{{ statusMap[row.status]?.label }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-empty v-else description="请选择分销商和月份查询对账单" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 登记收款弹窗 -->
    <el-dialog v-model="paymentDialogVisible" title="登记收款" width="550px">
      <el-form :model="paymentForm" label-width="90px">
        <el-form-item label="分销商" required>
          <el-select v-model="paymentForm.distributorId" placeholder="请选择分销商" filterable style="width:100%"
            @change="onPayDistChange">
            <el-option v-for="d in distributorOptions" :key="d.id" :label="d.distributorName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="收款金额" required>
          <el-input-number v-model="paymentForm.paymentAmount" :min="0.01" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="付款方式">
          <el-select v-model="paymentForm.paymentMethod" style="width:100%">
            <el-option label="银行转账" :value="1" />
            <el-option label="现金" :value="2" />
            <el-option label="承兑汇票" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="交易流水号">
          <el-input v-model="paymentForm.transactionNo" placeholder="银行流水号或凭证号" />
        </el-form-item>
        <el-form-item label="核销账款">
          <div style="font-size:12px;color:#888;margin-bottom:6px">选择要核销的应收账款（可多选）</div>
          <el-checkbox-group v-model="paymentForm.receivableIds">
            <div v-for="ar in pendingReceivables" :key="ar.id" style="margin-bottom:4px">
              <el-checkbox :value="ar.id">
                {{ ar.receivableNo }} | 剩余: {{ formatMoney(ar.remainAmount) }} | 到期: {{ ar.dueDate }}
              </el-checkbox>
            </div>
          </el-checkbox-group>
          <el-empty v-if="pendingReceivables.length === 0" description="该分销商暂无未收款账款" :image-size="40" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="paymentForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="paymentDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="confirmPayment">确定登记</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const BASE = '/api/distributor/receivable'
const DIST_BASE = '/api/distributor'

const statusMap: Record<number, { label: string; type: string }> = {
  1: { label: '未收款', type: 'danger' },
  2: { label: '部分收款', type: 'warning' },
  3: { label: '已收款', type: 'success' },
  4: { label: '逾期', type: 'danger' }
}

const loading = ref(false)
const saving = ref(false)
const tableData = ref<any[]>([])
const pagination = reactive({ pageNum: 1, pageSize: 20, total: 0 })
const searchForm = reactive({ distributorId: null, status: null, dateRange: null as any })
const distributorOptions = ref<any[]>([])
const activeTab = ref('receivable')

function formatMoney(val: any) {
  if (val == null) return '0.00'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function isOverdue(dueDate: string) {
  return dueDate && new Date(dueDate) < new Date()
}

async function fetchData() {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.pageNum, pageSize: pagination.pageSize }
    if (searchForm.distributorId) params.distributorId = searchForm.distributorId
    if (searchForm.status) params.status = searchForm.status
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

async function fetchDistributors() {
  const res = await axios.get(DIST_BASE + '/list', { params: { status: 1 } })
  distributorOptions.value = res.data.data || []
}

function handleSearch() { pagination.pageNum = 1; fetchData() }
function handleReset() {
  Object.assign(searchForm, { distributorId: null, status: null, dateRange: null })
  handleSearch()
}

async function handleRefreshOverdue() {
  await ElMessageBox.confirm('确定刷新逾期状态？将自动标记已到期未收款的账款', '提示', { type: 'warning' })
  await axios.post(BASE + '/refresh-overdue')
  ElMessage.success('逾期状态刷新完成')
  fetchData()
}

// 对账单
const stmtForm = reactive({ distributorId: null as any, yearMonth: null as any })
const stmtData = ref<any>(null)

async function fetchStatement() {
  if (!stmtForm.distributorId || !stmtForm.yearMonth) {
    ElMessage.warning('请选择分销商和月份')
    return
  }
  const res = await axios.get(BASE + '/statement', {
    params: { distributorId: stmtForm.distributorId, yearMonth: stmtForm.yearMonth }
  })
  stmtData.value = res.data.data
}

// 登记收款
const paymentDialogVisible = ref(false)
const paymentForm = reactive<any>({
  distributorId: null, distributorCode: '', distributorName: '',
  paymentAmount: 0, paymentMethod: 1, transactionNo: '', remark: '',
  receivableIds: []
})
const pendingReceivables = ref<any[]>([])

function handleAddPayment() {
  Object.assign(paymentForm, {
    distributorId: null, distributorCode: '', distributorName: '',
    paymentAmount: 0, paymentMethod: 1, transactionNo: '', remark: '',
    receivableIds: []
  })
  pendingReceivables.value = []
  paymentDialogVisible.value = true
}

async function onPayDistChange(id: number) {
  const d = distributorOptions.value.find(x => x.id === id)
  if (d) {
    paymentForm.distributorCode = d.distributorCode
    paymentForm.distributorName = d.distributorName
  }
  // 加载该分销商未收款的应收账款
  const res = await axios.get(BASE + '/page', {
    params: { distributorId: id, status: null, pageNum: 1, pageSize: 100 }
  })
  pendingReceivables.value = (res.data.data?.records || []).filter((x: any) => x.status !== 3)
}

async function confirmPayment() {
  if (!paymentForm.distributorId) { ElMessage.warning('请选择分销商'); return }
  if (paymentForm.paymentAmount <= 0) { ElMessage.warning('收款金额必须大于0'); return }
  saving.value = true
  try {
    await axios.post(BASE + '/payment', { ...paymentForm })
    ElMessage.success('收款登记成功')
    paymentDialogVisible.value = false
    fetchData()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchData()
  fetchDistributors()
})
</script>

<style scoped>
.page-container { padding: 16px; }
.search-card { margin-bottom: 12px; }
.mt-16 { margin-top: 16px; }
.text-danger { color: #f56c6c; font-weight: 600; }
.text-success { color: #67c23a; font-weight: 600; }
</style>
