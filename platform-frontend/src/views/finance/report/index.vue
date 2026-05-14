<template>
  <div class="finance-report-container">
    <!-- 工具栏：报表导出 -->
    <el-card shadow="never" class="toolbar-card" style="margin-bottom:16px">
      <div style="display:flex;align-items:center;justify-content:space-between">
        <span style="font-size:16px;font-weight:700;color:#303133">
          <el-icon style="vertical-align:middle;margin-right:6px"><DataAnalysis /></el-icon>财务报表中心
        </span>
        <div style="display:flex;gap:10px">
          <el-radio-group v-model="reportPeriod" size="small" @change="loadAllData">
            <el-radio-button label="month">本月</el-radio-button>
            <el-radio-button label="quarter">本季</el-radio-button>
            <el-radio-button label="year">本年</el-radio-button>
          </el-radio-group>
          <el-dropdown @command="handleExport">
            <el-button type="primary" size="small">
              <el-icon><Download /></el-icon>&nbsp;导出报表&nbsp;<el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="payable">导出应付账款汇总</el-dropdown-item>
                <el-dropdown-item command="receivable">导出应收账款汇总</el-dropdown-item>
                <el-dropdown-item command="variance">导出成本差异分析</el-dropdown-item>
                <el-dropdown-item command="transaction">导出交易流水汇总</el-dropdown-item>
                <el-dropdown-item divided command="all">导出全部（CSV）</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-card>

    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card c-blue">
          <div class="stat-icon"><el-icon><Money /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(summary.totalPayable) }}</div>
            <div class="stat-label">应付账款总额（元）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card c-green">
          <div class="stat-icon"><el-icon><Coin /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(summary.totalReceivable) }}</div>
            <div class="stat-label">应收账款总额（元）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card c-orange">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(summary.overduePayable) }}</div>
            <div class="stat-label">逾期应付金额（元）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card c-red">
          <div class="stat-icon"><el-icon><TrendCharts /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(summary.overdueReceivable) }}</div>
            <div class="stat-label">逾期应收金额（元）</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16" style="margin-top:16px">
      <!-- 应付账款账龄分布 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title"><el-icon><PieChart /></el-icon> 应付账款账龄分布</span>
          </template>
          <div class="aging-bars">
            <div v-for="item in payableAging" :key="item.label" class="aging-row">
              <span class="aging-label">{{ item.label }}</span>
              <el-progress
                :percentage="item.pct"
                :color="item.color"
                :stroke-width="18"
                style="flex:1;margin:0 12px"
              />
              <span class="aging-amount">{{ formatAmount(item.amount) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 应收账款账龄分布 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title"><el-icon><PieChart /></el-icon> 应收账款账龄分布</span>
          </template>
          <div class="aging-bars">
            <div v-for="item in receivableAging" :key="item.label" class="aging-row">
              <span class="aging-label">{{ item.label }}</span>
              <el-progress
                :percentage="item.pct"
                :color="item.color"
                :stroke-width="18"
                style="flex:1;margin:0 12px"
              />
              <span class="aging-amount">{{ formatAmount(item.amount) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 交易流水趋势 + 成本差异 -->
    <el-row :gutter="16" style="margin-top:16px">
      <!-- 交易流水汇总 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title"><el-icon><List /></el-icon> 交易流水汇总（{{ reportPeriod === 'month' ? '本月' : reportPeriod === 'quarter' ? '本季' : '本年' }}）</span>
          </template>
          <el-table :data="txSummary" size="small" stripe>
            <el-table-column prop="transactionType" label="交易类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTxTagType(row.transactionType)" size="small">{{ row.transactionType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="transactionCount" label="笔数" align="right" width="80" />
            <el-table-column prop="totalAmount" label="总金额" align="right">
              <template #default="{ row }">{{ formatAmount(row.totalAmount) }}</template>
            </el-table-column>
            <el-table-column prop="avgAmount" label="平均金额" align="right">
              <template #default="{ row }">{{ formatAmount(row.avgAmount) }}</template>
            </el-table-column>
          </el-table>
          <div v-if="txSummary.length === 0" class="empty-tip">暂无交易数据</div>
        </el-card>
      </el-col>

      <!-- 成本差异分析 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title"><el-icon><DataLine /></el-icon> 成本差异分析</span>
          </template>
          <el-table :data="varianceList" size="small" stripe>
            <el-table-column prop="productName" label="商品名称" show-overflow-tooltip />
            <el-table-column prop="standardCost" label="标准成本" align="right">
              <template #default="{ row }">{{ formatAmount(row.standardCost) }}</template>
            </el-table-column>
            <el-table-column prop="actualCost" label="实际成本" align="right">
              <template #default="{ row }">{{ formatAmount(row.actualCost) }}</template>
            </el-table-column>
            <el-table-column prop="varianceAmount" label="差异金额" align="right">
              <template #default="{ row }">
                <span :class="row.varianceAmount > 0 ? 'text-red' : 'text-green'">
                  {{ formatAmount(row.varianceAmount) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="varianceRate" label="差异率" align="right" width="90">
              <template #default="{ row }">
                <span :class="row.varianceRate > 0 ? 'text-red' : 'text-green'">
                  {{ row.varianceRate != null ? (row.varianceRate * 100).toFixed(2) + '%' : '-' }}
                </span>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="varianceList.length === 0" class="empty-tip">暂无差异数据</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 付款/收款进度 -->
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="24">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title"><el-icon><DataAnalysis /></el-icon> 收付款执行进度（TOP 供应商/客户）</span>
          </template>
          <el-row :gutter="16">
            <el-col :span="12">
              <div class="section-title">应付账款 — 供应商付款进度</div>
              <el-table :data="payableTop" size="small" stripe>
                <el-table-column prop="supplierName" label="供应商" show-overflow-tooltip />
                <el-table-column prop="totalAmount" label="总金额" align="right">
                  <template #default="{ row }">{{ formatAmount(row.totalAmount) }}</template>
                </el-table-column>
                <el-table-column prop="paidAmount" label="已付" align="right">
                  <template #default="{ row }">{{ formatAmount(row.paidAmount) }}</template>
                </el-table-column>
                <el-table-column label="付款进度" width="160">
                  <template #default="{ row }">
                    <el-progress
                      :percentage="calcPct(row.paidAmount, row.totalAmount)"
                      :color="calcPct(row.paidAmount, row.totalAmount) >= 100 ? '#67c23a' : '#409eff'"
                      :stroke-width="10"
                    />
                  </template>
                </el-table-column>
              </el-table>
            </el-col>
            <el-col :span="12">
              <div class="section-title">应收账款 — 客户收款进度</div>
              <el-table :data="receivableTop" size="small" stripe>
                <el-table-column prop="customerName" label="客户" show-overflow-tooltip />
                <el-table-column prop="totalAmount" label="总金额" align="right">
                  <template #default="{ row }">{{ formatAmount(row.totalAmount) }}</template>
                </el-table-column>
                <el-table-column prop="receivedAmount" label="已收" align="right">
                  <template #default="{ row }">{{ formatAmount(row.receivedAmount) }}</template>
                </el-table-column>
                <el-table-column label="收款进度" width="160">
                  <template #default="{ row }">
                    <el-progress
                      :percentage="calcPct(row.receivedAmount, row.totalAmount)"
                      :color="calcPct(row.receivedAmount, row.totalAmount) >= 100 ? '#67c23a' : '#409eff'"
                      :stroke-width="10"
                    />
                  </template>
                </el-table-column>
              </el-table>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Money, Coin, Warning, TrendCharts, PieChart,
  List, DataLine, DataAnalysis, Download, ArrowDown
} from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/api'

// 报表周期
const reportPeriod = ref('month')

// 汇总数据
const summary = ref({ totalPayable: 0, totalReceivable: 0, overduePayable: 0, overdueReceivable: 0 })

// 账龄
const payableAging = ref<any[]>([])
const receivableAging = ref<any[]>([])

// 交易流水
const txPeriod = ref('month')
const txSummary = ref<any[]>([])

// 成本差异
const varianceList = ref<any[]>([])

// 付款/收款进度
const payableTop = ref<any[]>([])
const receivableTop = ref<any[]>([])

const formatAmount = (val: any) => {
  if (val == null) return '0.00'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const calcPct = (a: any, b: any) => {
  if (!b || Number(b) === 0) return 0
  return Math.min(100, Math.round((Number(a) / Number(b)) * 100))
}

const getTxTagType = (type: string) => {
  const map: Record<string, string> = { PAYMENT: 'danger', COLLECTION: 'success', PURCHASE: 'warning', SALE: '' }
  return map[type] || 'info'
}

// 加载应付账龄
const loadPayableAging = async () => {
  try {
    const res = await axios.get(`${BASE}/finance/payable/aging-analysis`)
    if (res.data.code === 200) {
      const d = res.data.data
      summary.value.totalPayable = (d.days0to30Amount || 0) + (d.days31to60Amount || 0) + (d.days61to90Amount || 0) + (d.days90plusAmount || 0)
      summary.value.overduePayable = d.overdueAmount || 0
      const total = summary.value.totalPayable || 1
      payableAging.value = [
        { label: '0-30天', amount: d.days0to30Amount || 0, pct: Math.round((d.days0to30Amount || 0) / total * 100), color: '#67c23a' },
        { label: '31-60天', amount: d.days31to60Amount || 0, pct: Math.round((d.days31to60Amount || 0) / total * 100), color: '#409eff' },
        { label: '61-90天', amount: d.days61to90Amount || 0, pct: Math.round((d.days61to90Amount || 0) / total * 100), color: '#e6a23c' },
        { label: '90天以上', amount: d.days90plusAmount || 0, pct: Math.round((d.days90plusAmount || 0) / total * 100), color: '#f56c6c' }
      ]
      payableTop.value = (d.supplierDetails || []).slice(0, 5).map((s: any) => ({
        supplierName: s.supplierName,
        totalAmount: s.totalAmount,
        paidAmount: s.paidAmount
      }))
    }
  } catch (e) { /* ignore */ }
}

// 加载应收账龄
const loadReceivableAging = async () => {
  try {
    const res = await axios.get(`${BASE}/finance/receivable/aging-analysis`)
    if (res.data.code === 200) {
      const d = res.data.data
      summary.value.totalReceivable = d.totalOutstanding || 0
      summary.value.overdueReceivable = d.overdueAmount || 0
      const aging = d.agingDetails || {}
      const total = summary.value.totalReceivable || 1
      receivableAging.value = [
        { label: '0-30天', amount: aging.amount0to30 || 0, pct: Math.round((aging.amount0to30 || 0) / total * 100), color: '#67c23a' },
        { label: '31-60天', amount: aging.amount31to60 || 0, pct: Math.round((aging.amount31to60 || 0) / total * 100), color: '#409eff' },
        { label: '61-90天', amount: aging.amount61to90 || 0, pct: Math.round((aging.amount61to90 || 0) / total * 100), color: '#e6a23c' },
        { label: '90天以上', amount: aging.amountOver90 || 0, pct: Math.round((aging.amountOver90 || 0) / total * 100), color: '#f56c6c' }
      ]
      receivableTop.value = (aging.customerDetails || []).slice(0, 5).map((c: any) => ({
        customerName: c.customerName || c.supplierName,
        totalAmount: c.totalAmount,
        receivedAmount: c.receivedAmount || c.paidAmount || 0
      }))
    }
  } catch (e) { /* ignore */ }
}

// 加载交易流水汇总
const loadTransactionSummary = async () => {
  txPeriod.value = reportPeriod.value
  try {
    const url = `${BASE}/finance/transaction/summary?period=${reportPeriod.value}`
    const res = await axios.get(url)
    if (res.data.code === 200) {
      const d = res.data.data
      txSummary.value = d.byType || []
    }
  } catch (e) { txSummary.value = [] }
}

// 加载成本差异
const loadVariance = async () => {
  try {
    const url = `${BASE}/cost/variance/page?pageNum=1&pageSize=5`
    const res = await axios.get(url)
    if (res.data.code === 200) {
      varianceList.value = res.data.data.records || []
    }
  } catch (e) { varianceList.value = [] }
}

// 加载所有数据（切换周期时调用）
const loadAllData = async () => {
  await Promise.all([
    loadPayableAging(),
    loadReceivableAging(),
    loadTransactionSummary(),
    loadVariance()
  ])
}

// ==================== 导出功能 ====================
const exportToCsv = (filename: string, headers: string[], rows: any[][]) => {
  const BOM = '\uFEFF'
  const csvContent = BOM + [headers.join(','), ...rows.map(r => r.map(v => `"${v ?? ''}"`).join(','))].join('\n')
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}

const handleExport = async (command: string) => {
  const now = new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')

  if (command === 'payable') {
    if (!payableAging.value.length) {
      ElMessage.warning('暂无应付账款数据')
      return
    }
    exportToCsv(
      `应付账款汇总_${now}.csv`,
      ['账龄区间', '金额（元）', '占比%'],
      payableAging.value.map(r => [r.label, r.amount, r.pct + '%'])
    )
    ElMessage.success('应付账款汇总已导出')
  } else if (command === 'receivable') {
    if (!receivableAging.value.length) {
      ElMessage.warning('暂无应收账款数据')
      return
    }
    exportToCsv(
      `应收账款汇总_${now}.csv`,
      ['账龄区间', '金额（元）', '占比%'],
      receivableAging.value.map(r => [r.label, r.amount, r.pct + '%'])
    )
    ElMessage.success('应收账款汇总已导出')
  } else if (command === 'variance') {
    if (!varianceList.value.length) {
      ElMessage.warning('暂无成本差异数据')
      return
    }
    exportToCsv(
      `成本差异分析_${now}.csv`,
      ['商品名称', '标准成本', '实际成本', '差异金额', '差异率%'],
      varianceList.value.map(r => [
        r.productName, r.standardCost, r.actualCost, r.varianceAmount,
        r.varianceRate != null ? (r.varianceRate * 100).toFixed(2) : '-'
      ])
    )
    ElMessage.success('成本差异分析已导出')
  } else if (command === 'transaction') {
    if (!txSummary.value.length) {
      ElMessage.warning('暂无交易流水数据')
      return
    }
    exportToCsv(
      `交易流水汇总_${now}.csv`,
      ['交易类型', '笔数', '总金额（元）', '平均金额（元）'],
      txSummary.value.map(r => [r.transactionType, r.transactionCount, r.totalAmount, r.avgAmount])
    )
    ElMessage.success('交易流水汇总已导出')
  } else if (command === 'all') {
    // 合并导出全部数据
    const allRows: any[][] = []
    allRows.push(['--- 应付账款账龄 ---', '', '', '', ''])
    allRows.push(['账龄区间', '金额（元）', '占比%', '', ''])
    payableAging.value.forEach(r => allRows.push([r.label, r.amount, r.pct + '%', '', '']))
    allRows.push(['', '', '', '', ''])
    allRows.push(['--- 应收账款账龄 ---', '', '', '', ''])
    allRows.push(['账龄区间', '金额（元）', '占比%', '', ''])
    receivableAging.value.forEach(r => allRows.push([r.label, r.amount, r.pct + '%', '', '']))
    allRows.push(['', '', '', '', ''])
    allRows.push(['--- 交易流水汇总 ---', '', '', '', ''])
    allRows.push(['交易类型', '笔数', '总金额（元）', '平均金额（元）', ''])
    txSummary.value.forEach(r => allRows.push([r.transactionType, r.transactionCount, r.totalAmount, r.avgAmount, '']))
    allRows.push(['', '', '', '', ''])
    allRows.push(['--- 成本差异分析 ---', '', '', '', ''])
    allRows.push(['商品名称', '标准成本', '实际成本', '差异金额', '差异率%'])
    varianceList.value.forEach(r => allRows.push([
      r.productName, r.standardCost, r.actualCost, r.varianceAmount,
      r.varianceRate != null ? (r.varianceRate * 100).toFixed(2) : '-'
    ]))
    exportToCsv(`财务报表全量导出_${now}.csv`, ['项目', '数据1', '数据2', '数据3', '数据4'], allRows)
    ElMessage.success('财务报表已全量导出')
  }
}

onMounted(async () => {
  await loadAllData()
})
</script>

<style scoped>
.finance-report-container { padding: 16px; background: #f5f7fa; min-height: 100vh; }

.stat-row .stat-card {
  display: flex; align-items: center; padding: 20px 16px;
  border-radius: 8px; color: #fff; gap: 16px;
}
.c-blue { background: linear-gradient(135deg, #409eff, #66b1ff); }
.c-green { background: linear-gradient(135deg, #67c23a, #95d475); }
.c-orange { background: linear-gradient(135deg, #e6a23c, #f0c070); }
.c-red { background: linear-gradient(135deg, #f56c6c, #f89898); }
.stat-icon { font-size: 36px; opacity: 0.9; }
.stat-value { font-size: 22px; font-weight: 700; }
.stat-label { font-size: 12px; opacity: 0.85; margin-top: 4px; }

.chart-card { border-radius: 8px; }
.card-title { font-size: 14px; font-weight: 600; display: flex; align-items: center; gap: 6px; }

.aging-bars { padding: 8px 0; }
.aging-row { display: flex; align-items: center; margin-bottom: 14px; }
.aging-label { width: 70px; font-size: 13px; color: #606266; flex-shrink: 0; }
.aging-amount { width: 100px; text-align: right; font-size: 13px; font-weight: 600; color: #303133; flex-shrink: 0; }

.section-title { font-size: 13px; font-weight: 600; color: #606266; margin-bottom: 8px; padding: 0 4px; }
.empty-tip { text-align: center; color: #909399; padding: 20px; font-size: 13px; }
.text-red { color: #f56c6c; font-weight: 600; }
.text-green { color: #67c23a; font-weight: 600; }
</style>
