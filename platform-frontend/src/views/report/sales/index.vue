<template>
  <div class="page-container">
    <!-- 查询条件 -->
    <el-card class="search-card">
      <el-form inline :model="query">
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width:260px"
          />
        </el-form-item>
        <el-form-item label="统计粒度">
          <el-select v-model="query.granularity" style="width:100px">
            <el-option label="按天" value="day" />
            <el-option label="按月" value="month" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadAll" :loading="loading">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 汇总卡片 -->
    <el-row :gutter="16" class="summary-row" v-loading="loading">
      <el-col :span="6">
        <el-card class="summary-card blue">
          <div class="summary-value">{{ summary.orderCount || 0 }}</div>
          <div class="summary-label">订单总数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="summary-card green">
          <div class="summary-value">¥{{ formatNum(summary.totalAmount) }}</div>
          <div class="summary-label">销售总金额</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="summary-card orange">
          <div class="summary-value">¥{{ formatNum(summary.avgAmount) }}</div>
          <div class="summary-label">平均订单金额</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="summary-card purple">
          <div class="summary-value">{{ summary.completedCount || 0 }}</div>
          <div class="summary-label">已完成订单</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势图 + 状态饼图 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="16">
        <el-card>
          <template #header><span class="card-title">销售趋势（金额 &amp; 订单量）</span></template>
          <div ref="trendChartRef" class="echart-area" v-loading="loading"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span class="card-title">订单状态分布</span></template>
          <div v-if="statusData.length === 0" class="empty-tip">暂无数据</div>
          <div v-else ref="statusPieRef" class="echart-area"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 客户销售排行 + 客户占比饼图 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="14">
        <el-card class="table-card">
          <template #header><span class="card-title">客户销售排行 TOP10</span></template>
          <el-table :data="customerData" border stripe size="small">
            <el-table-column type="index" label="排名" width="60" align="center" />
            <el-table-column prop="customerName" label="客户名称" min-width="160" />
            <el-table-column prop="orderCount" label="订单数" width="90" align="center" />
            <el-table-column prop="totalAmount" label="销售金额" width="130" align="right">
              <template #default="{ row }">
                <span class="amount">¥{{ formatNum(row.totalAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="占比" min-width="120">
              <template #default="{ row }">
                <el-progress :percentage="getCustomerPct(row.totalAmount)" :stroke-width="8" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card>
          <template #header><span class="card-title">TOP10 客户销售占比</span></template>
          <div v-if="customerData.length === 0" class="empty-tip">暂无数据</div>
          <div v-else ref="customerPieRef" class="echart-area"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'

const loading = ref(false)
const dateRange = ref<string[]>([])
const query = reactive({ granularity: 'day' })

const summary = ref<any>({})
const trendData = ref<any[]>([])
const statusData = ref<any[]>([])
const customerData = ref<any[]>([])

// ECharts refs
const trendChartRef = ref<HTMLElement>()
const statusPieRef = ref<HTMLElement>()
const customerPieRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null
let statusPieChart: echarts.ECharts | null = null
let customerPieChart: echarts.ECharts | null = null

const statusNames: Record<number, string> = {
  0: '草稿', 1: '待审核', 2: '审核中', 3: '已确认', 4: '已完成', 9: '已取消'
}
const statusColors: Record<number, string> = {
  0: '#909399', 1: '#E6A23C', 2: '#67C23A',
  3: '#409EFF', 4: '#36d1dc', 9: '#F56C6C'
}

const totalCustomerAmount = computed(() => {
  if (!customerData.value.length) return 1
  return customerData.value[0]?.totalAmount || 1
})

const getCustomerPct = (amount: any) => {
  const val = Number(amount) || 0
  return Math.min(Math.round((val / totalCustomerAmount.value) * 100), 100)
}

const formatNum = (v: any) => {
  const n = Number(v) || 0
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 渲染趋势图（折线 + 柱状双轴）
function renderTrend() {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  const periods = trendData.value.map((d: any) => d.period)
  const amounts = trendData.value.map((d: any) => +(Number(d.amount) || 0).toFixed(2))
  const orders = trendData.value.map((d: any) => Number(d.orderCount) || 0)

  if (trendData.value.length === 0) {
    trendChart.clear()
    trendChart.setOption({ graphic: [{ type: 'text', left: 'center', top: 'middle', style: { text: '暂无数据', fontSize: 14, fill: '#909399' } }] })
    return
  }

  trendChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['销售金额', '订单数'], top: 4 },
    grid: { top: 40, bottom: 30, left: 60, right: 60 },
    xAxis: { type: 'category', data: periods, axisLabel: { rotate: periods.length > 20 ? 45 : 0, fontSize: 11 } },
    yAxis: [
      { type: 'value', name: '金额(元)', axisLabel: { formatter: (v: number) => v >= 10000 ? (v / 10000).toFixed(0) + 'w' : String(v) } },
      { type: 'value', name: '订单数', splitLine: { show: false } }
    ],
    series: [
      {
        name: '销售金额', type: 'bar', data: amounts, yAxisIndex: 0, barMaxWidth: 30,
        itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#36d1dc' }, { offset: 1, color: 'rgba(91,134,229,0.3)' }] }, borderRadius: [3, 3, 0, 0] }
      },
      {
        name: '订单数', type: 'line', data: orders, yAxisIndex: 1, smooth: true,
        lineStyle: { color: '#f6bd16', width: 2 }, symbol: 'circle', symbolSize: 5,
        itemStyle: { color: '#f6bd16' },
        areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(246,189,22,0.25)' }, { offset: 1, color: 'rgba(246,189,22,0.02)' }] } }
      }
    ]
  })
}

// 渲染状态饼图
function renderStatusPie() {
  if (!statusPieRef.value || statusData.value.length === 0) return
  if (!statusPieChart) statusPieChart = echarts.init(statusPieRef.value)
  const data = statusData.value.map((d: any) => ({
    name: d.statusName || statusNames[d.status] || `状态${d.status}`,
    value: d.count,
    itemStyle: { color: statusColors[d.status] || '#409EFF' }
  }))
  statusPieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: 8, top: 'center', textStyle: { fontSize: 11 } },
    series: [{
      type: 'pie', radius: ['40%', '68%'], center: ['38%', '50%'],
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 13, fontWeight: 'bold' } },
      data,
      itemStyle: { borderRadius: 5, borderColor: '#fff', borderWidth: 2 }
    }]
  })
}

// 渲染客户占比饼图
function renderCustomerPie() {
  if (!customerPieRef.value || customerData.value.length === 0) return
  if (!customerPieChart) customerPieChart = echarts.init(customerPieRef.value)
  const pieColors = ['#5b8ff9', '#5ad8a6', '#f6bd16', '#e8684a', '#6dc8ec', '#9270ca', '#269a99', '#ff9845', '#a5e7f0', '#bec2de']
  const data = customerData.value.slice(0, 10).map((d: any, i: number) => ({
    name: d.customerName || `客户${i + 1}`,
    value: +(Number(d.totalAmount) || 0).toFixed(2),
    itemStyle: { color: pieColors[i % pieColors.length] }
  }))
  customerPieChart.setOption({
    tooltip: { trigger: 'item', formatter: (p: any) => `${p.name}<br/>¥${p.value.toLocaleString()}<br/>${p.percent}%` },
    legend: { orient: 'vertical', right: 4, top: 'center', textStyle: { fontSize: 10 }, formatter: (name: string) => name.length > 8 ? name.slice(0, 8) + '…' : name },
    series: [{
      type: 'pie', radius: ['35%', '62%'], center: ['36%', '50%'],
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 12, fontWeight: 'bold' } },
      data,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 1 }
    }]
  })
}

const getDateRange = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    return { startDate: dateRange.value[0], endDate: dateRange.value[1] }
  }
  const today = new Date()
  const firstDay = new Date(today.getFullYear(), today.getMonth(), 1)
  return {
    startDate: firstDay.toISOString().slice(0, 10),
    endDate: today.toISOString().slice(0, 10)
  }
}

const loadAll = async () => {
  loading.value = true
  const { startDate, endDate } = getDateRange()
  const base = '/api/sales/report'
  try {
    const [s, t, st, c] = await Promise.all([
      axios.get(`${base}/summary`, { params: { startDate, endDate } }),
      axios.get(`${base}/trend`, { params: { startDate, endDate, granularity: query.granularity } }),
      axios.get(`${base}/by-status`, { params: { startDate, endDate } }),
      axios.get(`${base}/by-customer`, { params: { startDate, endDate, top: 10 } })
    ])
    summary.value = s.data?.data || {}
    trendData.value = t.data?.data?.items || []
    statusData.value = st.data?.data || []
    customerData.value = c.data?.data || []
  } catch (e) {
    console.error('加载报表失败', e)
  } finally {
    loading.value = false
    await nextTick()
    renderTrend()
    renderStatusPie()
    renderCustomerPie()
  }
}

const resetQuery = () => {
  dateRange.value = []
  query.granularity = 'day'
  loadAll()
}

function handleResize() {
  trendChart?.resize()
  statusPieChart?.resize()
  customerPieChart?.resize()
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  statusPieChart?.dispose()
  customerPieChart?.dispose()
})
</script>

<style scoped lang="scss">
.page-container { padding: 16px; }
.search-card { margin-bottom: 16px; }
.summary-row { margin-bottom: 16px; }
.summary-card {
  text-align: center; padding: 8px 0;
  &.blue { border-top: 3px solid #409EFF; }
  &.green { border-top: 3px solid #67C23A; }
  &.orange { border-top: 3px solid #E6A23C; }
  &.purple { border-top: 3px solid #9c27b0; }
  .summary-value { font-size: 24px; font-weight: bold; color: #303133; }
  .summary-label { font-size: 13px; color: #909399; margin-top: 4px; }
}
.chart-row { margin-bottom: 16px; }
.card-title { font-weight: 600; font-size: 14px; }
.empty-tip { text-align: center; color: #909399; padding: 40px 0; }
.echart-area { height: 260px; width: 100%; }
.table-card .amount { font-weight: 600; color: #67C23A; }
</style>
