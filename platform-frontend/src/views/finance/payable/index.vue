<template>
  <div class="payable-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card stat-unpaid">
          <div class="stat-icon"><el-icon><Money /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(stats.totalUnpaid) }}</div>
            <div class="stat-label">未付账款（元）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-overdue">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(stats.totalOverdue) }}</div>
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
            <div class="stat-value">{{ formatAmount(stats.totalPaid) }}</div>
            <div class="stat-label">本月已付（元）</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="main-tabs" @tab-change="handleTabChange">
      <!-- Tab1: 应付账款台账 -->
      <el-tab-pane label="应付账款台账" name="payable">
        <!-- 搜索栏 -->
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="账款单号">
              <el-input v-model="searchForm.apNo" placeholder="请输入账款单号" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="供应商">
              <el-input v-model="searchForm.supplierName" placeholder="请输入供应商名称" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="账款状态">
              <el-select v-model="searchForm.status" clearable placeholder="全部" style="width:120px">
                <el-option label="未付款" value="UNPAID" />
                <el-option label="部分付款" value="PARTIAL" />
                <el-option label="已付款" value="PAID" />
                <el-option label="逾期" value="OVERDUE" />
                <el-option label="已取消" value="CANCELLED" />
              </el-select>
            </el-form-item>
            <el-form-item label="账款类型">
              <el-select v-model="searchForm.apType" clearable placeholder="全部" style="width:120px">
                <el-option label="货款" value="GOODS" />
                <el-option label="运费" value="FREIGHT" />
                <el-option label="税款" value="TAX" />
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
              <el-button type="primary" @click="loadPayableData"><el-icon><Search /></el-icon>查询</el-button>
              <el-button @click="resetSearch"><el-icon><Refresh /></el-icon>重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 工具栏 -->
        <el-card shadow="never" class="toolbar-card">
          <div class="toolbar">
            <div class="toolbar-left">
              <el-button type="primary" @click="handleCreatePayment" :disabled="selectedRows.length === 0">
                <el-icon><CreditCard /></el-icon>创建付款申请
              </el-button>
              <el-button @click="handleRefreshOverdue">
                <el-icon><Refresh /></el-icon>刷新逾期状态
              </el-button>
            </div>
            <div class="toolbar-right">
              <span class="selected-tip" v-if="selectedRows.length > 0">已选 {{ selectedRows.length }} 条</span>
            </div>
          </div>
        </el-card>

        <!-- 数据表格 -->
        <el-card shadow="never" class="table-card">
          <el-table
            v-loading="loading"
            :data="payableList"
            border
            stripe
            @selection-change="handleSelectionChange"
            row-key="id"
          >
            <el-table-column type="selection" width="50" />
            <el-table-column prop="apNo" label="账款单号" width="180" fixed="left" />
            <el-table-column prop="supplierName" label="供应商" min-width="140" show-overflow-tooltip />
            <el-table-column prop="sourceNo" label="来源单据" width="160" show-overflow-tooltip />
            <el-table-column label="账款类型" width="90" align="center">
              <template #default="{ row }">
                <el-tag size="small" :type="apTypeMap[row.apType]?.type || ''">{{ apTypeMap[row.apType]?.label || row.apType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="币种" prop="currency" width="70" align="center" />
            <el-table-column label="应付金额" width="120" align="right">
              <template #default="{ row }">
                <span class="amount-text">{{ formatAmount(row.totalAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="已付金额" width="120" align="right">
              <template #default="{ row }">
                <span class="amount-paid">{{ formatAmount(row.paidAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="未付金额" width="120" align="right">
              <template #default="{ row }">
                <span class="amount-unpaid">{{ formatAmount(row.unpaidAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="apDate" label="账款日期" width="110" align="center" />
            <el-table-column prop="dueDate" label="到期日期" width="110" align="center">
              <template #default="{ row }">
                <span :class="{ 'date-overdue': row.isOverdue === 1 }">{{ row.dueDate }}</span>
              </template>
            </el-table-column>
            <el-table-column label="逾期天数" width="90" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isOverdue === 1" type="danger" size="small">{{ row.overdueDays }}天</el-tag>
                <span v-else class="text-muted">-</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="statusMap[row.status]?.type || ''" size="small">{{ statusMap[row.status]?.label || row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewDetail(row)">详情</el-button>
                <el-button
                  type="warning" link size="small"
                  v-if="row.status !== 'PAID' && row.status !== 'CANCELLED'"
                  @click="handleSinglePayment(row)"
                >付款</el-button>
                <el-button
                  type="danger" link size="small"
                  v-if="row.status === 'UNPAID'"
                  @click="handleCancel(row)"
                >取消</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="pagination.pageNum"
              v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="pagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="loadPayableData"
              @size-change="loadPayableData"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- Tab2: 付款申请 -->
      <el-tab-pane label="付款申请" name="application">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="appSearchForm" class="search-form">
            <el-form-item label="供应商">
              <el-input v-model="appSearchForm.supplierName" placeholder="供应商名称" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="审批状态">
              <el-select v-model="appSearchForm.approvalStatus" clearable placeholder="全部" style="width:120px">
                <el-option label="待审批" value="PENDING" />
                <el-option label="已通过" value="APPROVED" />
                <el-option label="已拒绝" value="REJECTED" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadApplicationData"><el-icon><Search /></el-icon>查询</el-button>
              <el-button @click="resetAppSearch"><el-icon><Refresh /></el-icon>重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        <el-card shadow="never" class="table-card">
          <el-table v-loading="appLoading" :data="applicationList" border stripe>
            <el-table-column prop="applicationNo" label="申请单号" width="180" />
            <el-table-column prop="supplierName" label="供应商" min-width="140" show-overflow-tooltip />
            <el-table-column label="申请金额" width="130" align="right">
              <template #default="{ row }">
                <span class="amount-text">{{ formatAmount(row.applyAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethod" label="付款方式" width="100" align="center" />
            <el-table-column prop="expectedPayDate" label="预计付款日" width="120" align="center" />
            <el-table-column label="审批状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="approvalStatusMap[row.approvalStatus]?.type || ''" size="small">
                  {{ approvalStatusMap[row.approvalStatus]?.label || row.approvalStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="申请时间" width="165" />
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewApplication(row)">详情</el-button>
                <el-button
                  type="success" link size="small"
                  v-if="row.approvalStatus === 'PENDING'"
                  @click="handleApprove(row, true)"
                >通过</el-button>
                <el-button
                  type="danger" link size="small"
                  v-if="row.approvalStatus === 'PENDING'"
                  @click="handleApprove(row, false)"
                >拒绝</el-button>
                <el-button
                  type="warning" link size="small"
                  v-if="row.approvalStatus === 'APPROVED'"
                  @click="handleExecutePayment(row)"
                >执行付款</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="appPagination.pageNum"
              v-model:page-size="appPagination.pageSize"
              :total="appPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              :page-sizes="[10,20,50]"
              @current-change="loadApplicationData"
              @size-change="loadApplicationData"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- Tab3: 账龄分析 -->
      <el-tab-pane label="账龄分析" name="aging">
        <el-row :gutter="16" class="aging-row">
          <el-col :span="6" v-for="item in agingData" :key="item.range">
            <div class="aging-card" :class="item.cls">
              <div class="aging-range">{{ item.range }}</div>
              <div class="aging-amount">{{ formatAmount(item.amount) }}<span class="aging-unit">元</span></div>
              <div class="aging-count">{{ item.count }} 笔</div>
              <div class="aging-bar">
                <div class="aging-bar-fill" :style="{ width: item.percent + '%' }"></div>
              </div>
              <div class="aging-percent">占比 {{ item.percent }}%</div>
            </div>
          </el-col>
        </el-row>
        <el-card shadow="never" class="aging-table-card" style="margin-top:16px">
          <template #header>
            <span class="card-title">供应商账龄明细</span>
          </template>
          <el-table :data="agingDetail" border stripe v-loading="agingLoading">
            <el-table-column prop="supplierName" label="供应商" min-width="160" />
            <el-table-column label="0-30天" width="120" align="right">
              <template #default="{ row }"><span>{{ formatAmount(row.days0to30) }}</span></template>
            </el-table-column>
            <el-table-column label="31-60天" width="120" align="right">
              <template #default="{ row }"><span class="text-warning">{{ formatAmount(row.days31to60) }}</span></template>
            </el-table-column>
            <el-table-column label="61-90天" width="120" align="right">
              <template #default="{ row }"><span class="text-danger">{{ formatAmount(row.days61to90) }}</span></template>
            </el-table-column>
            <el-table-column label="90天以上" width="120" align="right">
              <template #default="{ row }"><span class="text-overdue">{{ formatAmount(row.days90plus) }}</span></template>
            </el-table-column>
            <el-table-column label="合计" width="130" align="right">
              <template #default="{ row }">
                <span class="amount-text">{{ formatAmount((row.days0to30||0)+(row.days31to60||0)+(row.days61to90||0)+(row.days90plus||0)) }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 账款详情弹窗 -->
    <el-dialog v-model="detailVisible" title="应付账款详情" width="780px" top="5vh">
      <div v-if="currentDetail" class="detail-content">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="账款单号" :span="2">{{ currentDetail.apNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusMap[currentDetail.status]?.type || ''">{{ statusMap[currentDetail.status]?.label }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="供应商">{{ currentDetail.supplierName }}</el-descriptions-item>
          <el-descriptions-item label="来源单据">{{ currentDetail.sourceNo }}</el-descriptions-item>
          <el-descriptions-item label="账款类型">{{ apTypeMap[currentDetail.apType]?.label }}</el-descriptions-item>
          <el-descriptions-item label="币种">{{ currentDetail.currency }}</el-descriptions-item>
          <el-descriptions-item label="汇率">{{ currentDetail.exchangeRate }}</el-descriptions-item>
          <el-descriptions-item label="付款条件">{{ currentDetail.paymentTerm }}天</el-descriptions-item>
          <el-descriptions-item label="应付总额">
            <span class="amount-text">{{ formatAmount(currentDetail.totalAmount) }} 元</span>
          </el-descriptions-item>
          <el-descriptions-item label="已付金额">
            <span class="amount-paid">{{ formatAmount(currentDetail.paidAmount) }} 元</span>
          </el-descriptions-item>
          <el-descriptions-item label="未付金额">
            <span class="amount-unpaid">{{ formatAmount(currentDetail.unpaidAmount) }} 元</span>
          </el-descriptions-item>
          <el-descriptions-item label="账款日期">{{ currentDetail.apDate }}</el-descriptions-item>
          <el-descriptions-item label="到期日期">
            <span :class="{ 'date-overdue': currentDetail.isOverdue === 1 }">{{ currentDetail.dueDate }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="逾期天数">
            <el-tag v-if="currentDetail.isOverdue === 1" type="danger">{{ currentDetail.overdueDays }}天</el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ currentDetail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
        <!-- 付款记录 -->
        <div v-if="currentDetail.paymentRecords?.length" class="payment-records">
          <div class="section-title">付款记录</div>
          <el-table :data="currentDetail.paymentRecords" border size="small">
            <el-table-column prop="paymentNo" label="付款单号" width="180" />
            <el-table-column label="付款金额" width="120" align="right">
              <template #default="{ row }"><span class="amount-paid">{{ formatAmount(row.paymentAmount) }}</span></template>
            </el-table-column>
            <el-table-column prop="paymentDate" label="付款日期" width="120" />
            <el-table-column prop="transactionRef" label="银行流水号" min-width="160" />
          </el-table>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 创建付款申请弹窗 -->
    <el-dialog v-model="paymentAppVisible" title="创建付款申请" width="560px">
      <el-form ref="paymentAppFormRef" :model="paymentAppForm" :rules="paymentAppRules" label-width="110px">
        <el-form-item label="应付账款" prop="apIds">
          <el-tag v-for="id in paymentAppForm.apIds" :key="id" style="margin-right:4px">{{ id }}</el-tag>
        </el-form-item>
        <el-form-item label="申请金额" prop="applyAmount">
          <el-input-number v-model="paymentAppForm.applyAmount" :precision="2" :min="0.01" style="width:100%" />
        </el-form-item>
        <el-form-item label="付款方式" prop="paymentMethod">
          <el-select v-model="paymentAppForm.paymentMethod" style="width:100%">
            <el-option label="银行转账" value="BANK_TRANSFER" />
            <el-option label="支票" value="CHECK" />
            <el-option label="现金" value="CASH" />
            <el-option label="电汇" value="WIRE_TRANSFER" />
          </el-select>
        </el-form-item>
        <el-form-item label="预计付款日" prop="expectedPayDate">
          <el-date-picker v-model="paymentAppForm.expectedPayDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="paymentAppForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="paymentAppVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPaymentApp" :loading="submitting">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 执行付款弹窗 -->
    <el-dialog v-model="executeVisible" title="执行付款" width="500px">
      <el-form ref="executeFormRef" :model="executeForm" :rules="executeRules" label-width="110px">
        <el-form-item label="付款金额" prop="paymentAmount">
          <el-input-number v-model="executeForm.paymentAmount" :precision="2" :min="0.01" style="width:100%" />
        </el-form-item>
        <el-form-item label="付款日期" prop="paymentDate">
          <el-date-picker v-model="executeForm.paymentDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="银行流水号" prop="transactionRef">
          <el-input v-model="executeForm.transactionRef" placeholder="请输入银行流水号" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="executeForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="executeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExecutePayment" :loading="submitting">确认付款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const BASE_URL = '/api'
const authHeaders = () => ({ Authorization: `Bearer ${localStorage.getItem('token') || ''}` })

// ===== 状态映射 =====
const statusMap: Record<string, { label: string; type: string }> = {
  UNPAID:    { label: '未付款', type: 'warning' },
  PARTIAL:   { label: '部分付款', type: '' },
  PAID:      { label: '已付款', type: 'success' },
  OVERDUE:   { label: '逾期', type: 'danger' },
  CANCELLED: { label: '已取消', type: 'info' }
}
const apTypeMap: Record<string, { label: string; type: string }> = {
  GOODS:   { label: '货款', type: '' },
  FREIGHT: { label: '运费', type: 'warning' },
  TAX:     { label: '税款', type: 'danger' },
  OTHER:   { label: '其他', type: 'info' }
}
const approvalStatusMap: Record<string, { label: string; type: string }> = {
  PENDING:  { label: '待审批', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' }
}

// ===== 统计数据 =====
const stats = reactive({ totalUnpaid: 0, totalOverdue: 0, dueSoonCount: 0, totalPaid: 0 })

// ===== Tab 状态 =====
const activeTab = ref('payable')

// ===== 应付账款台账 =====
const loading = ref(false)
const payableList = ref<any[]>([])
const selectedRows = ref<any[]>([])
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const searchForm = reactive({ apNo: '', supplierName: '', status: '', apType: '', isOverdue: null as number | null })

// ===== 付款申请 =====
const appLoading = ref(false)
const applicationList = ref<any[]>([])
const appPagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const appSearchForm = reactive({ supplierName: '', approvalStatus: '' })

// ===== 账龄分析 =====
const agingLoading = ref(false)
const agingData = ref<any[]>([])
const agingDetail = ref<any[]>([])

// ===== 弹窗状态 =====
const detailVisible = ref(false)
const currentDetail = ref<any>(null)
const paymentAppVisible = ref(false)
const paymentAppFormRef = ref()
const submitting = ref(false)
const executeVisible = ref(false)
const executeFormRef = ref()
const currentApplicationId = ref<number | null>(null)

const paymentAppForm = reactive({
  apIds: [] as number[],
  applyAmount: 0,
  paymentMethod: 'BANK_TRANSFER',
  expectedPayDate: '',
  remark: ''
})
const paymentAppRules = {
  applyAmount: [{ required: true, message: '请输入申请金额', trigger: 'blur' }],
  paymentMethod: [{ required: true, message: '请选择付款方式', trigger: 'change' }],
  expectedPayDate: [{ required: true, message: '请选择预计付款日期', trigger: 'change' }]
}

const executeForm = reactive({ paymentAmount: 0, paymentDate: '', transactionRef: '', remark: '' })
const executeRules = {
  paymentAmount: [{ required: true, message: '请输入付款金额', trigger: 'blur' }],
  paymentDate: [{ required: true, message: '请选择付款日期', trigger: 'change' }],
  transactionRef: [{ required: true, message: '请输入银行流水号', trigger: 'blur' }]
}

// ===== 工具函数 =====
const formatAmount = (val: number | null | undefined) => {
  if (val == null) return '0.00'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// ===== 数据加载 =====
const loadPayableData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }
    const res = await axios.get(`${BASE_URL}/finance/payable/page`, { params, headers: authHeaders() })
    if (res.data.code === 200) {
      payableList.value = res.data.data?.records || []
      pagination.total = res.data.data?.total || 0
    }
  } catch { ElMessage.error('加载应付账款失败') } finally { loading.value = false }
}

const loadApplicationData = async () => {
  appLoading.value = true
  try {
    const params = { pageNum: appPagination.pageNum, pageSize: appPagination.pageSize, ...appSearchForm }
    const res = await axios.get(`${BASE_URL}/finance/payable/application/page`, { params, headers: authHeaders() })
    if (res.data.code === 200) {
      applicationList.value = res.data.data?.records || []
      appPagination.total = res.data.data?.total || 0
    }
  } catch { ElMessage.error('加载付款申请失败') } finally { appLoading.value = false }
}

const loadAgingData = async () => {
  agingLoading.value = true
  try {
    const res = await axios.get(`${BASE_URL}/finance/payable/aging-analysis`, { headers: authHeaders() })
    if (res.data.code === 200) {
      const data = res.data.data || {}
      const totalAmt = (data.days0to30Amount || 0) + (data.days31to60Amount || 0) +
                       (data.days61to90Amount || 0) + (data.days90plusAmount || 0)
      const pct = (v: number) => totalAmt > 0 ? Math.round(v / totalAmt * 100) : 0
      agingData.value = [
        { range: '0-30天', amount: data.days0to30Amount || 0, count: data.days0to30Count || 0, percent: pct(data.days0to30Amount || 0), cls: 'aging-normal' },
        { range: '31-60天', amount: data.days31to60Amount || 0, count: data.days31to60Count || 0, percent: pct(data.days31to60Amount || 0), cls: 'aging-warning' },
        { range: '61-90天', amount: data.days61to90Amount || 0, count: data.days61to90Count || 0, percent: pct(data.days61to90Amount || 0), cls: 'aging-danger' },
        { range: '90天以上', amount: data.days90plusAmount || 0, count: data.days90plusCount || 0, percent: pct(data.days90plusAmount || 0), cls: 'aging-overdue' }
      ]
      agingDetail.value = data.supplierDetails || []
    }
  } catch { ElMessage.error('加载账龄分析失败') } finally { agingLoading.value = false }
}

const loadStats = async () => {
  try {
    const res = await axios.get(`${BASE_URL}/finance/payable/aging-analysis`, { headers: authHeaders() })
    if (res.data.code === 200) {
      const d = res.data.data || {}
      stats.totalUnpaid = (d.days0to30Amount || 0) + (d.days31to60Amount || 0) + (d.days61to90Amount || 0) + (d.days90plusAmount || 0)
      stats.totalOverdue = d.overdueAmount || 0
      stats.dueSoonCount = d.dueSoonCount || 0
      stats.totalPaid = d.paidThisMonthAmount || 0
    }
  } catch { /* 静默 */ }
}

// ===== 事件处理 =====
const handleTabChange = (tab: string) => {
  if (tab === 'aging') loadAgingData()
  if (tab === 'application') loadApplicationData()
}

const resetSearch = () => {
  Object.assign(searchForm, { apNo: '', supplierName: '', status: '', apType: '', isOverdue: null })
  pagination.pageNum = 1
  loadPayableData()
}

const resetAppSearch = () => {
  Object.assign(appSearchForm, { supplierName: '', approvalStatus: '' })
  appPagination.pageNum = 1
  loadApplicationData()
}

const handleSelectionChange = (rows: any[]) => { selectedRows.value = rows }

const handleViewDetail = async (row: any) => {
  try {
    const res = await axios.get(`${BASE_URL}/finance/payable/detail/${row.id}`, { headers: authHeaders() })
    if (res.data.code === 200) {
      currentDetail.value = res.data.data
      detailVisible.value = true
    }
  } catch { ElMessage.error('加载详情失败') }
}

const handleCreatePayment = () => {
  paymentAppForm.apIds = selectedRows.value.map(r => r.id)
  paymentAppForm.applyAmount = selectedRows.value.reduce((s, r) => s + (r.unpaidAmount || 0), 0)
  paymentAppVisible.value = true
}

const handleSinglePayment = (row: any) => {
  paymentAppForm.apIds = [row.id]
  paymentAppForm.applyAmount = row.unpaidAmount || 0
  paymentAppVisible.value = true
}

const submitPaymentApp = async () => {
  await paymentAppFormRef.value?.validate()
  submitting.value = true
  try {
    const res = await axios.post(`${BASE_URL}/finance/payable/application/create`, paymentAppForm, { headers: authHeaders() })
    if (res.data.code === 200) {
      ElMessage.success('付款申请创建成功')
      paymentAppVisible.value = false
      loadPayableData()
    } else {
      ElMessage.error(res.data.message || '创建失败')
    }
  } catch { ElMessage.error('操作失败') } finally { submitting.value = false }
}

const handleApprove = async (row: any, approved: boolean) => {
  const action = approved ? '通过' : '拒绝'
  const { value: comment } = await ElMessageBox.prompt(
    `确认${action}该付款申请？${!approved ? '请输入拒绝原因（可选）' : ''}`,
    `审批${action}`, { confirmButtonText: '确认', cancelButtonText: '取消', inputType: 'textarea' }
  ).catch(() => ({ value: null }))
  if (comment === null) return
  try {
    const res = await axios.post(
      `${BASE_URL}/finance/payable/application/approve/${row.id}`,
      { approved, comment },
      { headers: authHeaders() }
    )
    if (res.data.code === 200) {
      ElMessage.success(`审批${action}成功`)
      loadApplicationData()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch { ElMessage.error('操作失败') }
}

const handleExecutePayment = (row: any) => {
  currentApplicationId.value = row.id
  executeForm.paymentAmount = row.applyAmount || 0
  executeForm.paymentDate = ''
  executeForm.transactionRef = ''
  executeForm.remark = ''
  executeVisible.value = true
}

const submitExecutePayment = async () => {
  await executeFormRef.value?.validate()
  submitting.value = true
  try {
    const payload = { applicationId: currentApplicationId.value, ...executeForm }
    const res = await axios.post(`${BASE_URL}/finance/payable/payment/execute`, payload, { headers: authHeaders() })
    if (res.data.code === 200) {
      ElMessage.success('付款执行成功')
      executeVisible.value = false
      loadApplicationData()
    } else {
      ElMessage.error(res.data.message || '付款失败')
    }
  } catch { ElMessage.error('操作失败') } finally { submitting.value = false }
}

const handleRefreshOverdue = async () => {
  try {
    const res = await axios.post(`${BASE_URL}/finance/payable/refresh-overdue`, {}, { headers: authHeaders() })
    if (res.data.code === 200) {
      ElMessage.success('逾期状态已刷新')
      loadPayableData()
      loadStats()
    }
  } catch { ElMessage.error('刷新失败') }
}

const handleCancel = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定取消账款 ${row.apNo}？`, '提示', { type: 'warning' })
    const res = await axios.post(`${BASE_URL}/finance/payable/cancel/${row.id}`, {}, { headers: authHeaders() })
    if (res.data.code === 200) {
      ElMessage.success('已取消')
      loadPayableData()
    } else {
      ElMessage.error(res.data.message || '取消失败')
    }
  } catch { /* 取消操作 */ }
}

const handleViewApplication = async (row: any) => {
  try {
    const res = await axios.get(`${BASE_URL}/finance/payable/application/detail/${row.id}`, { headers: authHeaders() })
    if (res.data.code === 200) {
      currentDetail.value = res.data.data
      detailVisible.value = true
    }
  } catch { ElMessage.error('加载详情失败') }
}

onMounted(() => {
  loadPayableData()
  loadStats()
})
</script>

<style scoped lang="scss">
.payable-container { padding: 0; }

/* 统计卡片 */
.stat-row { margin-bottom: 16px; }
.stat-card {
  display: flex; align-items: center; gap: 14px;
  padding: 18px 20px; border-radius: 10px; cursor: default;
  background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  .stat-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center;
    .el-icon { font-size: 22px; color: #fff; } }
  .stat-value { font-size: 20px; font-weight: 700; line-height: 1.2; }
  .stat-label { font-size: 12px; color: #909399; margin-top: 4px; }
}
.stat-unpaid .stat-icon { background: linear-gradient(135deg,#f7971e,#ffd200); }
.stat-unpaid .stat-value { color: #e6a23c; }
.stat-overdue .stat-icon { background: linear-gradient(135deg,#f85032,#e73827); }
.stat-overdue .stat-value { color: #f56c6c; }
.stat-due .stat-icon { background: linear-gradient(135deg,#5b86e5,#36d1dc); }
.stat-due .stat-value { color: #409eff; }
.stat-paid .stat-icon { background: linear-gradient(135deg,#56ab2f,#a8e063); }
.stat-paid .stat-value { color: #67c23a; }

/* 通用卡片 */
.search-card, .toolbar-card { margin-bottom: 12px; }
.table-card { }
.main-tabs { :deep(.el-tabs__header) { margin-bottom: 0; } }

.toolbar { display: flex; align-items: center; justify-content: space-between; }
.toolbar-left { display: flex; gap: 8px; }
.selected-tip { font-size: 13px; color: #409eff; }

.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }

/* 金额样式 */
.amount-text { color: #e6a23c; font-weight: 600; }
.amount-paid { color: #67c23a; font-weight: 600; }
.amount-unpaid { color: #f56c6c; font-weight: 600; }
.date-overdue { color: #f56c6c; font-weight: 600; }
.text-muted { color: #c0c4cc; }
.text-warning { color: #e6a23c; }
.text-danger { color: #f56c6c; }
.text-overdue { color: #c0392b; font-weight: 600; }

/* 账龄卡片 */
.aging-row { margin-bottom: 8px; }
.aging-card {
  padding: 20px; border-radius: 10px; background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  .aging-range { font-size: 13px; color: #606266; margin-bottom: 8px; }
  .aging-amount { font-size: 22px; font-weight: 700; }
  .aging-unit { font-size: 12px; font-weight: 400; margin-left: 2px; }
  .aging-count { font-size: 12px; color: #909399; margin: 4px 0 8px; }
  .aging-bar { height: 6px; background: #f0f2f5; border-radius: 3px; overflow: hidden;
    .aging-bar-fill { height: 100%; border-radius: 3px; transition: width 0.5s; } }
  .aging-percent { font-size: 11px; color: #909399; margin-top: 4px; }
}
.aging-normal { .aging-amount { color: #67c23a; } .aging-bar-fill { background: #67c23a; } }
.aging-warning { .aging-amount { color: #e6a23c; } .aging-bar-fill { background: #e6a23c; } }
.aging-danger { .aging-amount { color: #f56c6c; } .aging-bar-fill { background: #f56c6c; } }
.aging-overdue { .aging-amount { color: #c0392b; } .aging-bar-fill { background: #c0392b; } }
.aging-table-card .card-title { font-size: 14px; font-weight: 600; }

/* 详情弹窗 */
.detail-content { }
.section-title { font-size: 14px; font-weight: 600; color: #303133; margin: 16px 0 8px; padding-left: 8px; border-left: 3px solid #409eff; }
.payment-records { margin-top: 16px; }
</style>
