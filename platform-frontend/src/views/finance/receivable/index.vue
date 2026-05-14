<template>
  <div class="receivable-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card stat-unpaid">
          <div class="stat-icon"><el-icon><Tickets /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(stats.totalOutstanding) }}</div>
            <div class="stat-label">待收账款（元）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-overdue">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(stats.overdueAmount) }}</div>
            <div class="stat-label">逾期账款（元）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-due">
          <div class="stat-icon"><el-icon><Clock /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.dueSoonCount }}</div>
            <div class="stat-label">7天内到期（笔）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-paid">
          <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(stats.monthReceived) }}</div>
            <div class="stat-label">本月已收（元）</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="main-tabs" @tab-change="handleTabChange">

      <!-- Tab1: 应收账款台账 -->
      <el-tab-pane label="应收账款台账" name="receivable">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="账款单号">
              <el-input v-model="searchForm.arNo" placeholder="请输入账款单号" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="客户名称">
              <el-input v-model="searchForm.customerName" placeholder="请输入客户名称" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="账款状态">
              <el-select v-model="searchForm.status" clearable placeholder="全部" style="width:120px">
                <el-option label="未收款" value="UNPAID" />
                <el-option label="部分收款" value="PARTIAL" />
                <el-option label="已全收" value="PAID" />
                <el-option label="逾期" value="OVERDUE" />
                <el-option label="已核销" value="WRITTEN_OFF" />
              </el-select>
            </el-form-item>
            <el-form-item label="账款类型">
              <el-select v-model="searchForm.arType" clearable placeholder="全部" style="width:120px">
                <el-option label="货款" value="GOODS" />
                <el-option label="运费" value="FREIGHT" />
                <el-option label="服务费" value="SERVICE" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
            <el-form-item label="是否逾期">
              <el-select v-model="searchForm.isOverdue" clearable placeholder="全部" style="width:100px">
                <el-option label="是" :value="1" />
                <el-option label="否" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadReceivableData"><el-icon><Search /></el-icon>查询</el-button>
              <el-button @click="resetSearch"><el-icon><Refresh /></el-icon>重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" class="toolbar-card">
          <div class="toolbar">
            <div class="toolbar-left">
              <el-button @click="handleRefreshOverdue">
                <el-icon><Refresh /></el-icon>刷新逾期状态
              </el-button>
            </div>
          </div>
        </el-card>

        <el-card shadow="never" class="table-card">
          <el-table :data="receivableList" v-loading="tableLoading" border stripe size="small"
                    @selection-change="handleSelectionChange" row-key="id">
            <el-table-column type="selection" width="40" />
            <el-table-column label="账款单号" prop="arNo" width="150" fixed="left" />
            <el-table-column label="客户名称" prop="customerName" min-width="120" />
            <el-table-column label="来源单据" prop="sourceNo" width="140" />
            <el-table-column label="来源类型" prop="sourceType" width="110">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ formatSourceType(row.sourceType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="账款类型" prop="arType" width="90">
              <template #default="{ row }">
                <span>{{ formatArType(row.arType) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="开票金额" prop="invoiceAmount" width="110" align="right">
              <template #default="{ row }">{{ formatAmount(row.invoiceAmount) }}</template>
            </el-table-column>
            <el-table-column label="已收金额" prop="receivedAmount" width="110" align="right">
              <template #default="{ row }">
                <span class="text-success">{{ formatAmount(row.receivedAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="待收余额" prop="outstanding" width="110" align="right">
              <template #default="{ row }">
                <span :class="row.isOverdue ? 'text-danger' : 'text-warning'">
                  {{ formatAmount(row.outstanding) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="到期日" prop="dueDate" width="100" />
            <el-table-column label="状态" prop="status" width="90">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ formatStatus(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="逾期天数" prop="overdueDays" width="80" align="center">
              <template #default="{ row }">
                <span v-if="row.isOverdue" class="text-danger">{{ row.overdueDays }}天</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="170" fixed="right">
              <template #default="{ row }">
                <el-button size="small" link type="primary" @click="viewDetail(row)">详情</el-button>
                <el-button size="small" link type="success"
                  v-if="['UNPAID','PARTIAL','OVERDUE'].includes(row.status)"
                  @click="openCollectionDialog(row)">登记收款</el-button>
                <el-button size="small" link type="warning"
                  v-if="['UNPAID','PARTIAL','OVERDUE'].includes(row.status)"
                  @click="handleWriteOff(row)">核销</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            class="pagination"
            v-model:current-page="pagination.pageNum"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="pagination.total"
            @change="loadReceivableData"
          />
        </el-card>
      </el-tab-pane>

      <!-- Tab2: 账龄分析 -->
      <el-tab-pane label="账龄分析" name="aging">
        <el-card shadow="never" class="aging-card">
          <template #header>
            <span class="card-title">应收账款账龄分析</span>
            <el-button style="float:right" size="small" @click="loadAgingData">
              <el-icon><Refresh /></el-icon>刷新
            </el-button>
          </template>
          <el-row :gutter="16" class="aging-stats">
            <el-col :span="6">
              <div class="aging-segment seg-0to30">
                <div class="seg-label">0-30天</div>
                <div class="seg-amount">{{ formatAmount(agingData.amount0to30) }}</div>
                <div class="seg-count">{{ agingData.count0to30 }} 笔</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="aging-segment seg-31to60">
                <div class="seg-label">31-60天</div>
                <div class="seg-amount">{{ formatAmount(agingData.amount31to60) }}</div>
                <div class="seg-count">{{ agingData.count31to60 }} 笔</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="aging-segment seg-61to90">
                <div class="seg-label">61-90天</div>
                <div class="seg-amount">{{ formatAmount(agingData.amount61to90) }}</div>
                <div class="seg-count">{{ agingData.count61to90 }} 笔</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="aging-segment seg-over90">
                <div class="seg-label">90天以上</div>
                <div class="seg-amount text-danger">{{ formatAmount(agingData.amountOver90) }}</div>
                <div class="seg-count">{{ agingData.countOver90 }} 笔</div>
              </div>
            </el-col>
          </el-row>

          <!-- 客户账龄明细 -->
          <div class="aging-detail-title">客户账龄明细</div>
          <el-table :data="agingData.details || []" border stripe size="small" v-loading="agingLoading">
            <el-table-column label="客户名称" prop="customerName" min-width="120" />
            <el-table-column label="0-30天" prop="amount0to30" width="120" align="right">
              <template #default="{ row }">{{ formatAmount(row.amount0to30) }}</template>
            </el-table-column>
            <el-table-column label="31-60天" prop="amount31to60" width="120" align="right">
              <template #default="{ row }">{{ formatAmount(row.amount31to60) }}</template>
            </el-table-column>
            <el-table-column label="61-90天" prop="amount61to90" width="120" align="right">
              <template #default="{ row }">
                <span :class="row.amount61to90 > 0 ? 'text-warning' : ''">
                  {{ formatAmount(row.amount61to90) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="90天以上" prop="amountOver90" width="120" align="right">
              <template #default="{ row }">
                <span :class="row.amountOver90 > 0 ? 'text-danger' : ''">
                  {{ formatAmount(row.amountOver90) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="合计" prop="total" width="130" align="right">
              <template #default="{ row }">
                <strong>{{ formatAmount(row.total) }}</strong>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button size="small" link type="primary"
                  @click="queryCustomerReconcile(row.customerId, row.customerName)">对账</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

    </el-tabs>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailDrawer" title="应收账款详情" size="680px">
      <div v-if="currentDetail" class="detail-content">
        <el-descriptions :column="2" border size="small" class="detail-desc">
          <el-descriptions-item label="账款单号">{{ currentDetail.arNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentDetail.status)" size="small">
              {{ formatStatus(currentDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="客户名称">{{ currentDetail.customerName }}</el-descriptions-item>
          <el-descriptions-item label="来源单据">{{ currentDetail.sourceNo }}</el-descriptions-item>
          <el-descriptions-item label="账款类型">{{ formatArType(currentDetail.arType) }}</el-descriptions-item>
          <el-descriptions-item label="币种">{{ currentDetail.currency }}</el-descriptions-item>
          <el-descriptions-item label="开票金额">{{ formatAmount(currentDetail.invoiceAmount) }} 元</el-descriptions-item>
          <el-descriptions-item label="已收金额">
            <span class="text-success">{{ formatAmount(currentDetail.receivedAmount) }} 元</span>
          </el-descriptions-item>
          <el-descriptions-item label="待收余额">
            <span class="text-warning">{{ formatAmount(currentDetail.outstanding) }} 元</span>
          </el-descriptions-item>
          <el-descriptions-item label="逾期天数">
            <span v-if="currentDetail.isOverdue" class="text-danger">{{ currentDetail.overdueDays }}天</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="开票日期">{{ currentDetail.invoiceDate }}</el-descriptions-item>
          <el-descriptions-item label="到期日">{{ currentDetail.dueDate }}</el-descriptions-item>
          <el-descriptions-item label="账期" :span="2">{{ currentDetail.paymentTerm }} 天</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="collection-history">
          <div class="section-title">收款记录</div>
          <el-table :data="currentDetail.collectionRecords || []" border size="small">
            <el-table-column label="流水号" prop="collectionNo" width="150" />
            <el-table-column label="收款金额" prop="collectionAmount" width="110" align="right">
              <template #default="{ row }">
                <span class="text-success">{{ formatAmount(row.collectionAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="收款日期" prop="collectionDate" width="100" />
            <el-table-column label="收款方式" prop="paymentMethod" width="110">
              <template #default="{ row }">{{ formatPayMethod(row.paymentMethod) }}</template>
            </el-table-column>
            <el-table-column label="流水号" prop="transactionNo" min-width="140" />
            <el-table-column label="操作人" prop="createBy" width="80" />
          </el-table>
        </div>
      </div>
    </el-drawer>

    <!-- 登记收款对话框 -->
    <el-dialog v-model="collectionDialogVisible" title="登记收款" width="520px">
      <el-form :model="collectionForm" :rules="collectionRules" ref="collectionFormRef" label-width="100px">
        <el-form-item label="应收账款">
          <span>{{ currentAR?.arNo }} — 待收：
            <strong class="text-warning">{{ formatAmount(currentAR?.outstanding) }} 元</strong>
          </span>
        </el-form-item>
        <el-form-item label="收款金额" prop="collectionAmount">
          <el-input-number v-model="collectionForm.collectionAmount"
            :min="0.01" :max="currentAR?.outstanding || 999999"
            :precision="2" style="width:200px" />
        </el-form-item>
        <el-form-item label="收款日期" prop="collectionDate">
          <el-date-picker v-model="collectionForm.collectionDate" type="date"
            value-format="YYYY-MM-DD" placeholder="选择收款日期" style="width:200px" />
        </el-form-item>
        <el-form-item label="收款方式" prop="paymentMethod">
          <el-select v-model="collectionForm.paymentMethod" style="width:200px">
            <el-option label="银行转账" value="BANK_TRANSFER" />
            <el-option label="支付宝" value="ALIPAY" />
            <el-option label="微信支付" value="WECHAT" />
            <el-option label="现金" value="CASH" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="开户银行">
          <el-input v-model="collectionForm.bankName" placeholder="可选" style="width:200px" />
        </el-form-item>
        <el-form-item label="流水号">
          <el-input v-model="collectionForm.transactionNo" placeholder="银行/支付流水号" style="width:300px" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="collectionForm.remark" type="textarea" :rows="2" style="width:300px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="collectionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCollection">确认收款</el-button>
      </template>
    </el-dialog>

    <!-- 客户对账单抽屉 -->
    <el-drawer v-model="reconcileDrawer" :title="'客户对账单：' + reconcileCustomerName" size="700px">
      <el-table :data="reconcileList" border stripe size="small">
        <el-table-column label="账款单号" prop="arNo" width="150" />
        <el-table-column label="来源单据" prop="sourceNo" width="140" />
        <el-table-column label="开票金额" prop="invoiceAmount" width="110" align="right">
          <template #default="{ row }">{{ formatAmount(row.invoiceAmount) }}</template>
        </el-table-column>
        <el-table-column label="已收金额" prop="receivedAmount" width="110" align="right">
          <template #default="{ row }">{{ formatAmount(row.receivedAmount) }}</template>
        </el-table-column>
        <el-table-column label="待收余额" prop="outstanding" width="110" align="right">
          <template #default="{ row }">
            <span class="text-warning">{{ formatAmount(row.outstanding) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="到期日" prop="dueDate" width="100" />
        <el-table-column label="状态" prop="status" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const BASE_URL = '/api/finance/receivable'

// ==================== 状态变量 ====================
const activeTab = ref('receivable')
const tableLoading = ref(false)
const agingLoading = ref(false)
const submitting = ref(false)
const receivableList = ref([])
const selectedRows = ref([])
const currentDetail = ref(null)
const currentAR = ref(null)
const detailDrawer = ref(false)
const collectionDialogVisible = ref(false)
const reconcileDrawer = ref(false)
const reconcileList = ref([])
const reconcileCustomerName = ref('')
const collectionFormRef = ref(null)

const stats = reactive({
  totalOutstanding: 0,
  overdueAmount: 0,
  dueSoonCount: 0,
  monthReceived: 0
})

const agingData = reactive({
  amount0to30: 0, count0to30: 0,
  amount31to60: 0, count31to60: 0,
  amount61to90: 0, count61to90: 0,
  amountOver90: 0, countOver90: 0,
  totalOutstanding: 0,
  details: []
})

const pagination = reactive({ pageNum: 1, pageSize: 20, total: 0 })

const searchForm = reactive({
  arNo: '', customerName: '', sourceNo: '',
  status: '', arType: '', isOverdue: null
})

const collectionForm = reactive({
  arId: null,
  collectionAmount: 0,
  collectionDate: '',
  paymentMethod: 'BANK_TRANSFER',
  bankName: '',
  transactionNo: '',
  remark: ''
})

const collectionRules = {
  collectionAmount: [{ required: true, message: '请输入收款金额', trigger: 'blur' }],
  collectionDate: [{ required: true, message: '请选择收款日期', trigger: 'change' }],
  paymentMethod: [{ required: true, message: '请选择收款方式', trigger: 'change' }]
}

// ==================== 数据加载 ====================
const loadReceivableData = async () => {
  tableLoading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    // 移除空值
    Object.keys(params).forEach(k => (params[k] === '' || params[k] === null) && delete params[k])
    const res = await axios.get(BASE_URL + '/page', { params })
    if (res.data.code === 200) {
      receivableList.value = res.data.data.records || []
      pagination.total = res.data.data.total || 0
      computeStats()
    }
  } catch (e) {
    ElMessage.error('加载应收账款列表失败')
  } finally {
    tableLoading.value = false
  }
}

const computeStats = () => {
  const today = new Date()
  const sevenDaysLater = new Date(today.getTime() + 7 * 24 * 3600 * 1000)
  let totalOutstanding = 0, overdueAmount = 0, dueSoonCount = 0

  receivableList.value.forEach(ar => {
    const outstanding = parseFloat(ar.outstanding) || 0
    if (['UNPAID', 'PARTIAL', 'OVERDUE'].includes(ar.status)) {
      totalOutstanding += outstanding
      if (ar.isOverdue) overdueAmount += outstanding
      if (ar.dueDate) {
        const due = new Date(ar.dueDate)
        if (due <= sevenDaysLater && !ar.isOverdue) dueSoonCount++
      }
    }
  })
  stats.totalOutstanding = totalOutstanding
  stats.overdueAmount = overdueAmount
  stats.dueSoonCount = dueSoonCount
}

const loadAgingData = async () => {
  agingLoading.value = true
  try {
    const res = await axios.get(BASE_URL + '/aging-analysis')
    if (res.data.code === 200) {
      Object.assign(agingData, res.data.data)
    }
  } catch (e) {
    ElMessage.error('账龄分析加载失败')
  } finally {
    agingLoading.value = false
  }
}

// ==================== 操作 ====================
const handleTabChange = (tab) => {
  if (tab === 'aging') loadAgingData()
}

const resetSearch = () => {
  Object.assign(searchForm, { arNo: '', customerName: '', sourceNo: '', status: '', arType: '', isOverdue: null })
  pagination.pageNum = 1
  loadReceivableData()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const viewDetail = async (row) => {
  try {
    const res = await axios.get(BASE_URL + '/detail/' + row.id)
    if (res.data.code === 200) {
      currentDetail.value = res.data.data
      detailDrawer.value = true
    }
  } catch (e) {
    ElMessage.error('加载详情失败')
  }
}

const openCollectionDialog = (row) => {
  currentAR.value = row
  Object.assign(collectionForm, {
    arId: row.id,
    collectionAmount: parseFloat(row.outstanding) || 0,
    collectionDate: new Date().toISOString().split('T')[0],
    paymentMethod: 'BANK_TRANSFER',
    bankName: '', transactionNo: '', remark: ''
  })
  collectionDialogVisible.value = true
}

const submitCollection = async () => {
  if (!collectionFormRef.value) return
  await collectionFormRef.value.validate()
  submitting.value = true
  try {
    const res = await axios.post(BASE_URL + '/collection', collectionForm)
    if (res.data.code === 200) {
      ElMessage.success('收款登记成功')
      collectionDialogVisible.value = false
      loadReceivableData()
    } else {
      ElMessage.error(res.data.message || '登记失败')
    }
  } catch (e) {
    ElMessage.error('收款登记失败')
  } finally {
    submitting.value = false
  }
}

const handleRefreshOverdue = async () => {
  try {
    const res = await axios.post(BASE_URL + '/refresh-overdue')
    if (res.data.code === 200) {
      ElMessage.success('逾期状态已刷新，共更新 ' + (res.data.data || 0) + ' 条')
      loadReceivableData()
    }
  } catch (e) {
    ElMessage.error('刷新失败')
  }
}

const handleWriteOff = async (row) => {
  try {
    await ElMessageBox.confirm('确认核销该应收账款？核销后不可恢复。', '核销确认', {
      confirmButtonText: '确认核销', cancelButtonText: '取消', type: 'warning'
    })
    const res = await axios.post(BASE_URL + '/write-off/' + row.id)
    if (res.data.code === 200) {
      ElMessage.success('核销成功')
      loadReceivableData()
    } else {
      ElMessage.error(res.data.message || '核销失败')
    }
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

const queryCustomerReconcile = async (customerId, customerName) => {
  try {
    const res = await axios.get(BASE_URL + '/reconcile', { params: { customerId } })
    if (res.data.code === 200) {
      reconcileList.value = res.data.data || []
      reconcileCustomerName.value = customerName
      reconcileDrawer.value = true
    }
  } catch (e) {
    ElMessage.error('客户对账查询失败')
  }
}

// ==================== 格式化 ====================
const formatAmount = (val) => {
  if (val === null || val === undefined) return '0.00'
  return parseFloat(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const formatStatus = (status) => {
  const map = { UNPAID: '未收款', PARTIAL: '部分收款', PAID: '已全收', OVERDUE: '逾期', WRITTEN_OFF: '已核销' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { UNPAID: 'warning', PARTIAL: 'primary', PAID: 'success', OVERDUE: 'danger', WRITTEN_OFF: 'info' }
  return map[status] || 'info'
}

const formatSourceType = (type) => {
  const map = { SALES_ORDER: '销售订单', PRESALE: '预售', OMS_ORDER: 'OMS订单' }
  return map[type] || type
}

const formatArType = (type) => {
  const map = { GOODS: '货款', FREIGHT: '运费', SERVICE: '服务费', OTHER: '其他' }
  return map[type] || type
}

const formatPayMethod = (method) => {
  const map = { BANK_TRANSFER: '银行转账', ALIPAY: '支付宝', WECHAT: '微信', CASH: '现金', OTHER: '其他' }
  return map[method] || method
}

onMounted(() => {
  loadReceivableData()
})
</script>

<style scoped>
.receivable-container { padding: 16px; }

.stat-row { margin-bottom: 16px; }
.stat-card {
  display: flex; align-items: center; padding: 16px 20px;
  border-radius: 8px; background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.1);
}
.stat-icon { font-size: 28px; margin-right: 16px; }
.stat-value { font-size: 22px; font-weight: 700; }
.stat-label { font-size: 12px; color: #909399; margin-top: 2px; }
.stat-unpaid .stat-icon { color: #e6a23c; }
.stat-overdue .stat-icon { color: #f56c6c; }
.stat-due    .stat-icon { color: #409eff; }
.stat-paid   .stat-icon { color: #67c23a; }

.search-card, .toolbar-card { margin-bottom: 8px; }
.search-form .el-form-item { margin-bottom: 0; }
.toolbar { display: flex; justify-content: space-between; align-items: center; }
.table-card { margin-top: 0; }
.pagination { margin-top: 12px; display: flex; justify-content: flex-end; }

.main-tabs { background: #fff; border-radius: 8px; padding: 0 16px 16px; }

.aging-stats { margin-bottom: 24px; }
.aging-segment {
  text-align: center; padding: 20px 0;
  border-radius: 8px; border: 1px solid #ebeef5;
}
.seg-label { font-size: 13px; color: #606266; margin-bottom: 8px; }
.seg-amount { font-size: 20px; font-weight: 700; }
.seg-count { font-size: 12px; color: #909399; margin-top: 4px; }
.seg-0to30 { background: #f0f9eb; }
.seg-31to60 { background: #fdf6ec; }
.seg-61to90 { background: #fef0f0; }
.seg-over90 { background: #fde2e2; }
.aging-detail-title { font-size: 14px; font-weight: 600; margin: 16px 0 8px; color: #303133; }

.detail-content { padding: 8px 0; }
.detail-desc { margin-bottom: 20px; }
.collection-history .section-title {
  font-size: 14px; font-weight: 600; color: #303133;
  margin-bottom: 10px; padding-left: 8px;
  border-left: 3px solid #409eff;
}

.text-success { color: #67c23a; }
.text-warning { color: #e6a23c; }
.text-danger  { color: #f56c6c; }
</style>
