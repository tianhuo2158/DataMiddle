<template>
  <div class="transaction-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <el-card class="stat-card stat-today">
          <div class="stat-label">今日实收</div>
          <div class="stat-value">¥{{ formatAmount(summary.todayAmount) }}</div>
          <div class="stat-sub">{{ summary.todayCount || 0 }} 笔</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-month">
          <div class="stat-label">本月实收</div>
          <div class="stat-value">¥{{ formatAmount(summary.monthAmount) }}</div>
          <div class="stat-sub">{{ summary.monthCount || 0 }} 笔</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-pending">
          <div class="stat-label">待支付</div>
          <div class="stat-value">¥{{ formatAmount(summary.pendingAmount) }}</div>
          <div class="stat-sub">{{ summary.pendingCount || 0 }} 笔</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-refund">
          <div class="stat-label">已退款</div>
          <div class="stat-value">¥{{ formatAmount(summary.refundedAmount) }}</div>
          <div class="stat-sub">{{ summary.refundedCount || 0 }} 笔</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主体 Tab -->
    <el-card class="main-card">
      <el-tabs v-model="activeTab" @tab-change="onTabChange">

        <!-- Tab1: 交易流水列表 -->
        <el-tab-pane label="交易流水" name="list">
          <!-- 搜索栏 -->
          <el-form :model="queryForm" inline class="search-form">
            <el-form-item label="流水号">
              <el-input v-model="queryForm.flowNo" placeholder="请输入流水号" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="来源类型">
              <el-select v-model="queryForm.sourceType" placeholder="全部" clearable style="width:120px">
                <el-option label="线上商城" value="MALL" />
                <el-option label="B2B销售" value="SALES" />
                <el-option label="电商平台" value="OMS" />
                <el-option label="预售订单" value="PRESALE" />
                <el-option label="门店POS" value="POS" />
              </el-select>
            </el-form-item>
            <el-form-item label="渠道">
              <el-select v-model="queryForm.channel" placeholder="全部" clearable style="width:110px">
                <el-option label="天猫" value="天猫" />
                <el-option label="京东" value="京东" />
                <el-option label="小程序" value="小程序" />
                <el-option label="拼多多" value="拼多多" />
                <el-option label="B2B" value="B2B" />
                <el-option label="线下" value="线下" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="queryForm.status" placeholder="全部" clearable style="width:110px">
                <el-option label="已支付" value="PAID" />
                <el-option label="待支付" value="PENDING" />
                <el-option label="已退款" value="REFUNDED" />
                <el-option label="已取消" value="CANCELLED" />
              </el-select>
            </el-form-item>
            <el-form-item label="支付方式">
              <el-select v-model="queryForm.paymentMethod" placeholder="全部" clearable style="width:110px">
                <el-option label="支付宝" value="ALIPAY" />
                <el-option label="微信支付" value="WECHAT" />
                <el-option label="银行转账" value="BANK" />
                <el-option label="现金" value="CASH" />
              </el-select>
            </el-form-item>
            <el-form-item label="客户名称">
              <el-input v-model="queryForm.customerName" placeholder="客户/用户名称" clearable style="width:140px" />
            </el-form-item>
            <el-form-item label="交易时间">
              <el-date-picker
                v-model="dateRange"
                type="datetimerange"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width:340px"
                @change="onDateChange"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>

          <!-- 数据表格 -->
          <el-table
            :data="tableData"
            v-loading="loading"
            stripe
            border
            style="width:100%"
            @row-click="showDetail"
            row-class-name="clickable-row"
          >
            <el-table-column prop="flowNo" label="流水号" width="160" fixed="left" />
            <el-table-column prop="sourceTypeName" label="来源类型" width="100">
              <template #default="{ row }">
                <el-tag :type="sourceTagType(row.sourceType)" size="small">{{ row.sourceTypeName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sourceOrderNo" label="来源订单号" width="160" />
            <el-table-column prop="customerName" label="客户/用户" width="120" />
            <el-table-column prop="productName" label="商品/描述" min-width="180" show-overflow-tooltip />
            <el-table-column prop="grossAmount" label="订单总额" width="110" align="right">
              <template #default="{ row }">¥{{ formatAmount(row.grossAmount) }}</template>
            </el-table-column>
            <el-table-column label="优惠合计" width="100" align="right">
              <template #default="{ row }">
                <span class="discount-text">-¥{{ formatAmount((row.discountAmount || 0) + (row.couponAmount || 0)) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="netAmount" label="实收金额" width="110" align="right">
              <template #default="{ row }">
                <span class="amount-text">¥{{ formatAmount(row.netAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="channel" label="渠道" width="90" align="center" />
            <el-table-column prop="statusName" label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)" size="small">{{ row.statusName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethodName" label="支付方式" width="90" align="center" />
            <el-table-column prop="flowTime" label="交易时间" width="160" />
            <el-table-column prop="legalEntityName" label="法人主体" width="160" show-overflow-tooltip />
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click.stop="showDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            v-model:current-page="queryForm.pageNum"
            v-model:page-size="queryForm.pageSize"
            :page-sizes="[20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            class="pagination"
            @size-change="loadData"
            @current-change="loadData"
          />
        </el-tab-pane>

        <!-- Tab2: 渠道分析 -->
        <el-tab-pane label="渠道分析" name="channel">
          <el-row :gutter="16">
            <!-- 渠道分布 -->
            <el-col :span="12">
              <el-card>
                <template #header>
                  <span>渠道交易分布（本月）</span>
                </template>
                <el-table :data="channelData" border stripe size="small">
                  <el-table-column prop="channel" label="渠道" />
                  <el-table-column prop="cnt" label="笔数" align="right" />
                  <el-table-column prop="total_amount" label="实收金额" align="right">
                    <template #default="{ row }">¥{{ formatAmount(row.total_amount) }}</template>
                  </el-table-column>
                  <el-table-column prop="pct" label="占比" align="right">
                    <template #default="{ row }">
                      <div class="pct-bar-wrap">
                        <div class="pct-bar" :style="{ width: row.pct + '%' }"></div>
                        <span>{{ row.pct }}%</span>
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </el-col>

            <!-- 来源类型分布 -->
            <el-col :span="12">
              <el-card>
                <template #header>
                  <span>来源类型分布（本月）</span>
                </template>
                <el-table :data="sourceData" border stripe size="small">
                  <el-table-column prop="source_type_name" label="来源类型" />
                  <el-table-column prop="cnt" label="笔数" align="right" />
                  <el-table-column prop="total_amount" label="实收金额" align="right">
                    <template #default="{ row }">¥{{ formatAmount(row.total_amount) }}</template>
                  </el-table-column>
                  <el-table-column prop="pct" label="占比" align="right">
                    <template #default="{ row }">
                      <div class="pct-bar-wrap">
                        <div class="pct-bar source-bar" :style="{ width: row.pct + '%' }"></div>
                        <span>{{ row.pct }}%</span>
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- Tab3: 趋势分析 -->
        <el-tab-pane label="趋势分析" name="trend">
          <el-card>
            <template #header>
              <div class="trend-header">
                <span>每日交易趋势</span>
                <el-radio-group v-model="trendDays" size="small" @change="loadTrend">
                  <el-radio-button :label="7">近7天</el-radio-button>
                  <el-radio-button :label="14">近14天</el-radio-button>
                  <el-radio-button :label="30">近30天</el-radio-button>
                </el-radio-group>
              </div>
            </template>
            <el-table :data="trendData" border stripe>
              <el-table-column prop="flow_date" label="日期" width="120" />
              <el-table-column prop="cnt" label="交易笔数" align="right" />
              <el-table-column prop="paid_count" label="已支付笔数" align="right" />
              <el-table-column prop="paid_amount" label="已支付金额" align="right">
                <template #default="{ row }">
                  <span class="amount-text">¥{{ formatAmount(row.paid_amount) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="refund_amount" label="退款金额" align="right">
                <template #default="{ row }">
                  <span class="refund-text">¥{{ formatAmount(row.refund_amount) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="净收入" align="right">
                <template #default="{ row }">
                  <span class="amount-text">¥{{ formatAmount((row.paid_amount || 0) - (row.refund_amount || 0)) }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-tab-pane>

      </el-tabs>
    </el-card>

    <!-- 流水详情抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      title="交易流水详情"
      size="480px"
      direction="rtl"
    >
      <div v-if="currentFlow" class="detail-panel">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="流水号">
            <el-tag type="primary">{{ currentFlow.flowNo }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="来源类型">
            <el-tag :type="sourceTagType(currentFlow.sourceType)">{{ sourceTypeName(currentFlow.sourceType) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="来源订单号">{{ currentFlow.sourceOrderNo }}</el-descriptions-item>
          <el-descriptions-item label="客户/用户">{{ currentFlow.customerName }}</el-descriptions-item>
          <el-descriptions-item label="商品/描述">{{ currentFlow.productName }}</el-descriptions-item>
          <el-descriptions-item label="渠道">{{ currentFlow.channel }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ paymentMethodName(currentFlow.paymentMethod) }}</el-descriptions-item>
          <el-descriptions-item label="交易时间">{{ currentFlow.flowTime }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagType(currentFlow.status)">{{ statusName(currentFlow.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="法人主体">{{ currentFlow.legalEntityName }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">金额明细</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单总额">
            <span class="amount-text">¥{{ formatAmount(currentFlow.grossAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="实收金额">
            <span class="amount-text large">¥{{ formatAmount(currentFlow.netAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="折扣优惠">
            <span class="discount-text">-¥{{ formatAmount(currentFlow.discountAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="优惠券抵扣">
            <span class="discount-text">-¥{{ formatAmount(currentFlow.couponAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="运费">
            <span>¥{{ formatAmount(currentFlow.freightAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="币种">{{ currentFlow.currency }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="currentFlow.remark" style="margin-top:12px;">
          <el-alert :title="'备注：' + currentFlow.remark" type="info" :closable="false" />
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const activeTab = ref('list')
const loading = ref(false)
const drawerVisible = ref(false)
const currentFlow = ref<any>(null)
const trendDays = ref(7)

// 汇总数据
const summary = reactive({
  todayAmount: 0, todayCount: 0,
  monthAmount: 0, monthCount: 0,
  pendingAmount: 0, pendingCount: 0,
  refundedAmount: 0, refundedCount: 0
})

// 列表数据
const tableData = ref<any[]>([])
const total = ref(0)
const dateRange = ref<string[]>([])

const queryForm = reactive({
  flowNo: '', sourceType: '', sourceOrderNo: '',
  channel: '', status: '', paymentMethod: '',
  customerName: '', legalEntityId: null,
  startTime: '', endTime: '',
  pageNum: 1, pageSize: 20
})

// 分析数据
const channelData = ref<any[]>([])
const sourceData = ref<any[]>([])
const trendData = ref<any[]>([])

// ==================== 接口调用 ====================
const BASE_URL = '/api/finance/transaction'

async function loadSummary() {
  try {
    const res = await axios.get(`${BASE_URL}/summary`)
    if (res.data.code === 200) {
      Object.assign(summary, res.data.data)
    }
  } catch (e) {
    console.error('加载汇总数据失败', e)
  }
}

async function loadData() {
  loading.value = true
  try {
    const params = { ...queryForm }
    const res = await axios.get(`${BASE_URL}/page`, { params })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    }
  } catch (e) {
    ElMessage.error('加载交易流水失败')
  } finally {
    loading.value = false
  }
}

async function loadChannelAnalysis() {
  try {
    const monthStart = getMonthStart()
    const [c, s] = await Promise.all([
      axios.get(`${BASE_URL}/channel-distribution`, { params: { startTime: monthStart } }),
      axios.get(`${BASE_URL}/source-distribution`, { params: { startTime: monthStart } })
    ])
    if (c.data.code === 200) channelData.value = c.data.data
    if (s.data.code === 200) sourceData.value = s.data.data
  } catch (e) {
    console.error('加载渠道分析失败', e)
  }
}

async function loadTrend() {
  try {
    const res = await axios.get(`${BASE_URL}/daily-trend`, { params: { days: trendDays.value } })
    if (res.data.code === 200) trendData.value = res.data.data
  } catch (e) {
    console.error('加载趋势数据失败', e)
  }
}

async function loadFlowDetail(id: number) {
  try {
    const res = await axios.get(`${BASE_URL}/detail/${id}`)
    if (res.data.code === 200) {
      currentFlow.value = res.data.data
    }
  } catch (e) {
    console.error('加载详情失败', e)
  }
}

// ==================== 事件处理 ====================
function handleSearch() {
  queryForm.pageNum = 1
  loadData()
}

function handleReset() {
  Object.assign(queryForm, {
    flowNo: '', sourceType: '', sourceOrderNo: '',
    channel: '', status: '', paymentMethod: '',
    customerName: '', startTime: '', endTime: '',
    pageNum: 1, pageSize: 20
  })
  dateRange.value = []
  loadData()
}

function onDateChange(val: string[] | null) {
  if (val && val.length === 2) {
    queryForm.startTime = val[0]
    queryForm.endTime = val[1]
  } else {
    queryForm.startTime = ''
    queryForm.endTime = ''
  }
}

function onTabChange(tab: string) {
  if (tab === 'channel') loadChannelAnalysis()
  if (tab === 'trend') loadTrend()
}

function showDetail(row: any) {
  loadFlowDetail(row.id)
  drawerVisible.value = true
}

// ==================== 工具方法 ====================
function formatAmount(val: any): string {
  const num = parseFloat(val) || 0
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function getMonthStart(): string {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-01 00:00:00`
}

function sourceTagType(type: string): string {
  const map: Record<string, string> = {
    MALL: 'primary', SALES: 'success', OMS: 'warning', PRESALE: 'info', POS: 'danger'
  }
  return map[type] || ''
}

function statusTagType(status: string): string {
  const map: Record<string, string> = {
    PAID: 'success', PENDING: 'warning', REFUNDED: 'info', CANCELLED: 'danger'
  }
  return map[status] || ''
}

function sourceTypeName(type: string): string {
  const map: Record<string, string> = {
    MALL: '线上商城', SALES: 'B2B销售', OMS: '电商平台', PRESALE: '预售订单', POS: '门店POS'
  }
  return map[type] || type
}

function statusName(status: string): string {
  const map: Record<string, string> = {
    PAID: '已支付', PENDING: '待支付', REFUNDED: '已退款', CANCELLED: '已取消'
  }
  return map[status] || status
}

function paymentMethodName(method: string): string {
  const map: Record<string, string> = {
    ALIPAY: '支付宝', WECHAT: '微信支付', BANK: '银行转账', CASH: '现金'
  }
  return map[method] || method
}

// ==================== 初始化 ====================
onMounted(() => {
  loadSummary()
  loadData()
})
</script>

<style scoped>
.transaction-container {
  padding: 16px;
}

.stat-cards {
  margin-bottom: 16px;
}

.stat-card {
  text-align: center;
  cursor: default;
}

.stat-today { border-top: 3px solid #409eff; }
.stat-month { border-top: 3px solid #67c23a; }
.stat-pending { border-top: 3px solid #e6a23c; }
.stat-refund { border-top: 3px solid #909399; }

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 22px;
  font-weight: bold;
  color: #303133;
}

.stat-sub {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 4px;
}

.main-card {
  margin-top: 0;
}

.search-form {
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
  display: flex;
}

.amount-text {
  color: #409eff;
  font-weight: 600;
}

.amount-text.large {
  font-size: 16px;
  color: #67c23a;
}

.discount-text {
  color: #f56c6c;
}

.refund-text {
  color: #f56c6c;
}

:deep(.clickable-row) {
  cursor: pointer;
}

:deep(.clickable-row:hover) td {
  background-color: #ecf5ff !important;
}

.pct-bar-wrap {
  display: flex;
  align-items: center;
  gap: 6px;
}

.pct-bar {
  height: 8px;
  background: #409eff;
  border-radius: 4px;
  min-width: 2px;
  max-width: 100px;
}

.source-bar {
  background: #67c23a;
}

.trend-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.detail-panel {
  padding: 0 4px;
}
</style>
