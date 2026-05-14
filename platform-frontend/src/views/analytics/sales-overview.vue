<template>
  <div class="analytics-page">
    <!-- 头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">
          <el-icon class="title-icon"><TrendCharts /></el-icon>
          销售总览分析
        </h2>
        <el-tag :type="dorisAvailable ? 'success' : mysqlAvailable ? 'primary' : 'warning'" size="small" class="data-source-tag">
          {{ dorisAvailable ? 'Doris OLAP' : mysqlAvailable ? 'MySQL 实时' : 'Mock 数据' }}
        </el-tag>
      </div>
      <div class="header-right">
        <el-select v-model="trendDays" size="small" style="width:110px" @change="loadTrend">
          <el-option label="近 7 天" :value="7" />
          <el-option label="近 30 天" :value="30" />
          <el-option label="近 90 天" :value="90" />
        </el-select>
        <el-button size="small" :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
      </div>
    </div>

    <!-- KPI 卡片 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :span="6" v-for="kpi in kpiList" :key="kpi.key">
        <div class="kpi-card" :class="kpi.color">
          <div class="kpi-label">{{ kpi.label }}</div>
          <div class="kpi-value">{{ kpi.value }}</div>
          <div class="kpi-sub">
            <span :class="kpi.trend >= 0 ? 'up' : 'down'">
              {{ kpi.trend >= 0 ? '+' : '' }}{{ kpi.trend }}%
            </span>
            <span class="vs">vs 上月</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16" class="chart-row">
      <!-- 销售趋势折线图 -->
      <el-col :span="16">
        <div class="chart-card">
          <div class="chart-title">销售额 & 订单量趋势</div>
          <div ref="trendChartRef" class="chart-area"></div>
        </div>
      </el-col>
      <!-- 销售额占比饼图 -->
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">商品类型销售占比</div>
          <div ref="pieChartRef" class="chart-area"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <!-- Top 商品柱状图 -->
      <el-col :span="14">
        <div class="chart-card">
          <div class="chart-title-row">
            <span class="chart-title">Top 商品销售排名</span>
            <el-date-picker
              v-model="topDateRange"
              type="daterange"
              size="small"
              value-format="YYYY-MM-DD"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width:230px"
              @change="loadTopProducts"
            />
          </div>
          <div ref="topBarRef" class="chart-area"></div>
        </div>
      </el-col>
      <!-- 环比数据表格 -->
      <el-col :span="10">
        <div class="chart-card">
          <div class="chart-title">月度环比汇总</div>
          <el-table :data="overviewTableData" size="small" class="overview-table" stripe>
            <el-table-column label="指标" prop="metric" width="110" />
            <el-table-column label="本月" prop="current" align="right" />
            <el-table-column label="上月" prop="prev" align="right" />
            <el-table-column label="环比" align="right">
              <template #default="{ row }">
                <span :class="row.rate >= 0 ? 'rate-up' : 'rate-down'">
                  {{ row.rate >= 0 ? '+' : '' }}{{ row.rate }}%
                </span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { TrendCharts, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getSalesTrend, getTopProducts, getSalesOverview, getDorisStatus } from '../../api/analytics'
import axios from 'axios'

// ======================== State ========================
const loading = ref(false)
const trendDays = ref(30)
const dorisAvailable = ref(false)
const mysqlAvailable = ref(false)
const topDateRange = ref<string[]>([])

const trendData = ref<any[]>([])
const topProductsData = ref<any[]>([])
const overviewData = ref<Record<string, any>>({})

// ======================== ECharts refs ========================
const trendChartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()
const topBarRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null
let topBarChart: echarts.ECharts | null = null

// ======================== KPI 计算 ========================
const kpiList = computed(() => {
  const d = overviewData.value
  const fmt = (v: number) => v >= 10000 ? (v / 10000).toFixed(1) + '万' : String(v || 0)
  return [
    {
      key: 'sales', label: '本月销售额', color: 'kpi-blue',
      value: '¥' + fmt(d.currentSales || 0),
      trend: d.salesGrowthRate ?? 0
    },
    {
      key: 'orders', label: '本月订单量', color: 'kpi-green',
      value: fmt(d.currentOrders || 0) + ' 单',
      trend: d.ordersGrowthRate ?? 0
    },
    {
      key: 'avg', label: '平均客单价', color: 'kpi-purple',
      value: '¥' + (d.avgOrderValue || 0).toFixed(0),
      trend: d.avgOrderGrowthRate ?? 0
    },
    {
      key: 'daily', label: '日均销售额', color: 'kpi-orange',
      value: '¥' + fmt(d.dailyAvgSales || 0),
      trend: d.dailyAvgGrowthRate ?? 0
    }
  ]
})

// 月度环比表格数据
const overviewTableData = computed(() => {
  const d = overviewData.value
  const fmt = (v: number) => v >= 10000 ? (v / 10000).toFixed(1) + '万' : String((v || 0).toFixed(0))
  return [
    { metric: '销售额', current: '¥' + fmt(d.currentSales || 0), prev: '¥' + fmt(d.prevSales || 0), rate: d.salesGrowthRate ?? 0 },
    { metric: '订单量', current: fmt(d.currentOrders || 0) + '单', prev: fmt(d.prevOrders || 0) + '单', rate: d.ordersGrowthRate ?? 0 },
    { metric: '平均客单价', current: '¥' + (d.avgOrderValue || 0).toFixed(0), prev: '¥' + (d.prevAvgOrderValue || 0).toFixed(0), rate: d.avgOrderGrowthRate ?? 0 },
    { metric: '新增客户', current: fmt(d.newCustomers || 0) + '人', prev: fmt(d.prevNewCustomers || 0) + '人', rate: d.newCustomersGrowthRate ?? 0 },
  ]
})

// ======================== 数据加载 ========================
async function loadAll() {
  loading.value = true
  try {
    await Promise.all([checkDoris(), loadTrend(), loadTopProducts(), loadOverview()])
  } finally {
    loading.value = false
  }
}

async function checkDoris() {
  try {
    const res: any = await getDorisStatus()
    dorisAvailable.value = res.data?.dorisAvailable ?? false
  } catch {
    dorisAvailable.value = false
  }
}

async function loadTrend() {
  try {
    const res: any = await getSalesTrend(trendDays.value)
    const dorisData = res.data
    if (dorisData && dorisData.length > 0) {
      trendData.value = dorisData
    } else {
      // Doris 无数据，降级到 MySQL report 接口
      const today = new Date()
      const startDate = new Date(today.getTime() - trendDays.value * 86400000).toISOString().slice(0, 10)
      const endDate = today.toISOString().slice(0, 10)
      const r: any = await axios.get('/api/sales/report/trend', { params: { startDate, endDate, granularity: 'day' } })
      const items = r.data?.data?.items || []
      trendData.value = items.length > 0
        ? items.map((d: any) => ({ saleDate: d.period, totalSales: d.amount, orderCount: d.orderCount }))
        : mockTrendData(trendDays.value)
    }
    renderTrend()
  } catch {
    try {
      const today = new Date()
      const startDate = new Date(today.getTime() - trendDays.value * 86400000).toISOString().slice(0, 10)
      const endDate = today.toISOString().slice(0, 10)
      const r: any = await axios.get('/api/sales/report/trend', { params: { startDate, endDate, granularity: 'day' } })
      const items = r.data?.data?.items || []
      trendData.value = items.length > 0
        ? items.map((d: any) => ({ saleDate: d.period, totalSales: d.amount, orderCount: d.orderCount }))
        : mockTrendData(trendDays.value)
    } catch {
      trendData.value = mockTrendData(trendDays.value)
    }
    renderTrend()
  }
}

async function loadTopProducts() {
  try {
    const [start, end] = topDateRange.value || []
    const res: any = await getTopProducts(10, start, end)
    topProductsData.value = res.data || mockTopProducts()
    renderTopBar()
  } catch {
    topProductsData.value = mockTopProducts()
    renderTopBar()
  }
}

async function loadOverview() {
  try {
    const res: any = await getSalesOverview()
    const dorisData = res.data
    if (dorisData && (dorisData.currentSales || dorisData.currentOrders)) {
      overviewData.value = dorisData
    } else {
      // Doris 无数据，降级到 MySQL report 接口
      const today = new Date()
      const startDate = new Date(today.getFullYear(), today.getMonth(), 1).toISOString().slice(0, 10)
      const endDate = today.toISOString().slice(0, 10)
      const prevStart = new Date(today.getFullYear(), today.getMonth() - 1, 1).toISOString().slice(0, 10)
      const prevEnd = new Date(today.getFullYear(), today.getMonth(), 0).toISOString().slice(0, 10)
      const [cur, prev] = await Promise.all([
        axios.get('/api/sales/report/summary', { params: { startDate, endDate } }),
        axios.get('/api/sales/report/summary', { params: { startDate: prevStart, endDate: prevEnd } })
      ])
      const c = cur.data?.data || {}
      const p = prev.data?.data || {}
      const calcGrowth = (cur: number, prev: number) => prev > 0 ? +((cur - prev) / prev * 100).toFixed(1) : 0
      const days = today.getDate()
      overviewData.value = {
        currentSales: c.totalAmount || 0,
        prevSales: p.totalAmount || 0,
        salesGrowthRate: calcGrowth(c.totalAmount || 0, p.totalAmount || 0),
        currentOrders: c.orderCount || 0,
        prevOrders: p.orderCount || 0,
        ordersGrowthRate: calcGrowth(c.orderCount || 0, p.orderCount || 0),
        avgOrderValue: c.avgAmount || 0,
        prevAvgOrderValue: p.avgAmount || 0,
        avgOrderGrowthRate: calcGrowth(c.avgAmount || 0, p.avgAmount || 0),
        dailyAvgSales: days > 0 ? Math.round((c.totalAmount || 0) / days) : 0,
        dailyAvgGrowthRate: calcGrowth(c.totalAmount || 0, p.totalAmount || 0),
        newCustomers: 0, prevNewCustomers: 0, newCustomersGrowthRate: 0,
        categoryBreakdown: mockPieData()
      }
      mysqlAvailable.value = true
    }
    renderPie()
  } catch {
    try {
      const today = new Date()
      const startDate = new Date(today.getFullYear(), today.getMonth(), 1).toISOString().slice(0, 10)
      const endDate = today.toISOString().slice(0, 10)
      const prevStart = new Date(today.getFullYear(), today.getMonth() - 1, 1).toISOString().slice(0, 10)
      const prevEnd = new Date(today.getFullYear(), today.getMonth(), 0).toISOString().slice(0, 10)
      const [cur, prev] = await Promise.all([
        axios.get('/api/sales/report/summary', { params: { startDate, endDate } }),
        axios.get('/api/sales/report/summary', { params: { startDate: prevStart, endDate: prevEnd } })
      ])
      const c = cur.data?.data || {}
      const p = prev.data?.data || {}
      const calcGrowth = (cur: number, prev: number) => prev > 0 ? +((cur - prev) / prev * 100).toFixed(1) : 0
      const days = today.getDate()
      overviewData.value = {
        currentSales: c.totalAmount || 0,
        prevSales: p.totalAmount || 0,
        salesGrowthRate: calcGrowth(c.totalAmount || 0, p.totalAmount || 0),
        currentOrders: c.orderCount || 0,
        prevOrders: p.orderCount || 0,
        ordersGrowthRate: calcGrowth(c.orderCount || 0, p.orderCount || 0),
        avgOrderValue: c.avgAmount || 0,
        prevAvgOrderValue: p.avgAmount || 0,
        avgOrderGrowthRate: calcGrowth(c.avgAmount || 0, p.avgAmount || 0),
        dailyAvgSales: days > 0 ? Math.round((c.totalAmount || 0) / days) : 0,
        dailyAvgGrowthRate: calcGrowth(c.totalAmount || 0, p.totalAmount || 0),
        newCustomers: 0, prevNewCustomers: 0, newCustomersGrowthRate: 0,
        categoryBreakdown: mockPieData()
      }
      mysqlAvailable.value = true
    } catch {
      overviewData.value = mockOverview()
    }
    renderPie()
  }
}

// ======================== 图表渲染 ========================
function renderTrend() {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  const dates = trendData.value.map((d: any) => d.saleDate || d.date)
  const sales = trendData.value.map((d: any) => +(d.totalSales || d.sales || 0).toFixed(2))
  const orders = trendData.value.map((d: any) => +(d.orderCount || d.orders || 0))

  trendChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['销售额（元）', '订单量'], top: 4, textStyle: { color: '#ccc' } },
    grid: { top: 36, bottom: 28, left: 60, right: 60 },
    xAxis: { type: 'category', data: dates, axisLabel: { color: '#aaa', fontSize: 10 }, axisLine: { lineStyle: { color: '#333' } } },
    yAxis: [
      { type: 'value', name: '销售额', nameTextStyle: { color: '#5b8ff9' }, axisLabel: { color: '#aaa', formatter: (v: number) => v >= 10000 ? (v/10000)+'万' : v }, splitLine: { lineStyle: { color: '#222' } } },
      { type: 'value', name: '订单量', nameTextStyle: { color: '#5ad8a6' }, axisLabel: { color: '#aaa' }, splitLine: { show: false } }
    ],
    series: [
      { name: '销售额（元）', type: 'line', data: sales, smooth: true, yAxisIndex: 0,
        lineStyle: { color: '#5b8ff9', width: 2 }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(91,143,249,0.35)' }, { offset: 1, color: 'rgba(91,143,249,0.02)' }] } }, symbol: 'circle', symbolSize: 4 },
      { name: '订单量', type: 'bar', data: orders, yAxisIndex: 1,
        itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#5ad8a6' }, { offset: 1, color: 'rgba(90,216,166,0.2)' }] } }, barMaxWidth: 16 }
    ]
  })
}

function renderPie() {
  if (!pieChartRef.value) return
  if (!pieChart) pieChart = echarts.init(pieChartRef.value)
  const d = overviewData.value
  const pieData = d.categoryBreakdown || mockPieData()
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
    legend: { orient: 'vertical', right: 8, top: 'center', textStyle: { color: '#ccc', fontSize: 11 } },
    series: [{
      type: 'pie', radius: ['42%', '70%'], center: ['40%', '50%'],
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 13, fontWeight: 'bold' } },
      data: pieData.map((item: any) => ({
        name: item.name || item.category,
        value: +(item.value || item.sales || 0).toFixed(0)
      })),
      itemStyle: { borderRadius: 6, borderColor: '#141d30', borderWidth: 2 }
    }],
    color: ['#5b8ff9', '#5ad8a6', '#f6bd16', '#e8684a', '#6dc8ec', '#9270ca']
  })
}

function renderTopBar() {
  if (!topBarRef.value) return
  if (!topBarChart) topBarChart = echarts.init(topBarRef.value)
  const names = topProductsData.value.map((d: any) => d.productName || d.name).slice(0, 10)
  const values = topProductsData.value.map((d: any) => +(d.totalSales || d.sales || 0).toFixed(0)).slice(0, 10)
  topBarChart.setOption({
    tooltip: { trigger: 'axis', formatter: (p: any) => `${p[0].name}<br/>销售额：¥${p[0].value.toLocaleString()}` },
    grid: { top: 16, bottom: 0, left: 120, right: 20, containLabel: true },
    xAxis: { type: 'value', axisLabel: { color: '#aaa', formatter: (v: number) => v >= 10000 ? (v/10000)+'万' : v }, splitLine: { lineStyle: { color: '#222' } } },
    yAxis: { type: 'category', data: names.reverse(), axisLabel: { color: '#ccc', fontSize: 11 } },
    series: [{
      type: 'bar', data: values.reverse(), barMaxWidth: 20,
      itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0, colorStops: [{ offset: 0, color: '#5b8ff9' }, { offset: 1, color: '#36d1dc' }] }, borderRadius: [0, 4, 4, 0] },
      label: { show: true, position: 'right', color: '#ccc', fontSize: 11, formatter: (p: any) => p.value >= 10000 ? (p.value/10000).toFixed(1)+'万' : p.value }
    }]
  })
}

// ======================== Mock 数据（Doris 不可用时） ========================
function mockTrendData(days: number) {
  const data = []
  for (let i = days; i >= 1; i--) {
    const d = new Date(); d.setDate(d.getDate() - i)
    const dateStr = d.toISOString().split('T')[0]
    data.push({ saleDate: dateStr, totalSales: Math.round(Math.random() * 80000 + 20000), orderCount: Math.round(Math.random() * 400 + 100) })
  }
  return data
}

function mockTopProducts() {
  const products = ['新疆大枣礼盒', '优质核桃仁', '有机苹果汁', '牛肉干大礼包', '蜂蜜礼盒装', '干果混合装', '玫瑰花茶', '黑枸杞原浆', '骆驼奶粉', '巴旦木礼包']
  return products.map((name, i) => ({ productName: name, totalSales: Math.round((10 - i) * 12000 + Math.random() * 5000), orderCount: Math.round((10 - i) * 80 + Math.random() * 30) }))
}

function mockOverview() {
  return {
    currentSales: 1285600, prevSales: 1120000, salesGrowthRate: 14.8,
    currentOrders: 3420, prevOrders: 3100, ordersGrowthRate: 10.3,
    avgOrderValue: 375.9, prevAvgOrderValue: 361.3, avgOrderGrowthRate: 4.0,
    dailyAvgSales: 42853, dailyAvgGrowthRate: 12.5,
    newCustomers: 286, prevNewCustomers: 243, newCustomersGrowthRate: 17.7,
    categoryBreakdown: [
      { name: '干果坚果', value: 385680 }, { name: '肉类制品', value: 257120 },
      { name: '饮品', value: 192840 }, { name: '礼盒套装', value: 321400 },
      { name: '有机食品', value: 128560 }
    ]
  }
}

function mockPieData() {
  return [
    { name: '干果坚果', value: 385680 }, { name: '肉类制品', value: 257120 },
    { name: '饮品', value: 192840 }, { name: '礼盒套装', value: 321400 },
    { name: '有机食品', value: 128560 }
  ]
}

// ======================== 生命周期 ========================
onMounted(() => {
  loadAll()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  pieChart?.dispose()
  topBarChart?.dispose()
})

function handleResize() {
  trendChart?.resize()
  pieChart?.resize()
  topBarChart?.resize()
}
</script>

<style scoped>
.analytics-page {
  padding: 16px;
  background: #0d1421;
  min-height: 100%;
  color: #e0e0e0;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.header-left { display: flex; align-items: center; gap: 10px; }
.header-right { display: flex; align-items: center; gap: 8px; }
.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}
.title-icon { color: #5b8ff9; font-size: 20px; }
.data-source-tag { font-size: 11px; }

/* KPI 卡片 */
.kpi-row { margin-bottom: 16px; }
.kpi-card {
  border-radius: 10px;
  padding: 16px 20px;
  position: relative;
  overflow: hidden;
  cursor: default;
}
.kpi-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 3px;
  border-radius: 10px 10px 0 0;
}
.kpi-blue { background: linear-gradient(135deg, #141d30, #1a2b4a); }
.kpi-blue::before { background: #5b8ff9; }
.kpi-green { background: linear-gradient(135deg, #141d30, #0f2a1e); }
.kpi-green::before { background: #5ad8a6; }
.kpi-purple { background: linear-gradient(135deg, #141d30, #221a3a); }
.kpi-purple::before { background: #9270ca; }
.kpi-orange { background: linear-gradient(135deg, #141d30, #2d1f0f); }
.kpi-orange::before { background: #f6bd16; }

.kpi-label { font-size: 12px; color: #aaa; margin-bottom: 6px; }
.kpi-value { font-size: 24px; font-weight: 700; color: #fff; margin-bottom: 6px; }
.kpi-sub { font-size: 12px; }
.up { color: #5ad8a6; }
.down { color: #e8684a; }
.vs { color: #666; margin-left: 4px; }

/* 图表卡片 */
.chart-row { margin-bottom: 16px; }
.chart-card {
  background: #141d30;
  border-radius: 10px;
  padding: 14px 16px;
  height: 280px;
  display: flex;
  flex-direction: column;
}
.chart-title { font-size: 14px; font-weight: 600; color: #ccc; margin-bottom: 8px; }
.chart-title-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.chart-area { flex: 1; min-height: 0; }

/* 表格 */
.overview-table { height: 200px; }
:deep(.el-table) { background: transparent !important; color: #ccc; }
:deep(.el-table th) { background: #1a2540 !important; color: #aaa; font-size: 12px; }
:deep(.el-table tr) { background: transparent !important; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background: rgba(255,255,255,0.03) !important; }
:deep(.el-table td) { border-bottom: 1px solid #1e2d45 !important; font-size: 12px; }
.rate-up { color: #5ad8a6; font-weight: 600; }
.rate-down { color: #e8684a; font-weight: 600; }
</style>
