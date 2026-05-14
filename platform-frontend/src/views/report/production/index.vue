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
          <div class="summary-label">生产工单数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="summary-card green">
          <div class="summary-value">{{ summary.actualQty || 0 }}</div>
          <div class="summary-label">实际产量</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="summary-card orange">
          <div class="summary-value">{{ summary.qualifiedQty || 0 }}</div>
          <div class="summary-label">合格品数量</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="summary-card" :class="qualifiedRateClass">
          <div class="summary-value">{{ summary.qualifiedRate || 0 }}%</div>
          <div class="summary-label">良品率</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 效率指标 -->
    <el-card class="efficiency-card" v-loading="loading">
      <template #header><span class="card-title">生产效率指标</span></template>
      <el-row :gutter="24">
        <el-col :span="8">
          <div class="kpi-item">
            <div class="kpi-label">工单完成率</div>
            <el-progress type="circle" :percentage="efficiency.completionRate || 0"
              :color="getKpiColor(efficiency.completionRate)" :width="100" />
            <div class="kpi-detail">{{ efficiency.completedOrders || 0 }} / {{ efficiency.totalOrders || 0 }} 个工单</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="kpi-item">
            <div class="kpi-label">产量达成率</div>
            <el-progress type="circle" :percentage="Math.min(efficiency.outputRate || 0, 100)"
              :color="getKpiColor(efficiency.outputRate)" :width="100" />
            <div class="kpi-detail">计划 {{ efficiency.totalPlanned || 0 }} → 实际 {{ efficiency.totalActual || 0 }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="kpi-item">
            <div class="kpi-label">按时完成率</div>
            <el-progress type="circle" :percentage="efficiency.onTimeRate || 0"
              :color="getKpiColor(efficiency.onTimeRate)" :width="100" />
            <div class="kpi-detail">{{ efficiency.onTimeCount || 0 }} 个按时完成</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 生产趋势图 + 工单状态饼图 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="16">
        <el-card>
          <template #header><span class="card-title">生产趋势（实际产量 &amp; 合格品）</span></template>
          <div ref="trendChartRef" class="echart-area" v-loading="loading"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span class="card-title">工单状态分布</span></template>
          <div v-if="statusData.length === 0" class="empty-tip">暂无数据</div>
          <div v-else ref="statusPieRef" class="echart-area"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 良品率趋势折线图 -->
    <el-card class="chart-row">
      <template #header><span class="card-title">良品率趋势</span></template>
      <div ref="qualityChartRef" class="echart-area" v-loading="loading"></div>
    </el-card>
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
const efficiency = ref<any>({})
const trendData = ref<any[]>([])
const statusData = ref<any[]>([])

const trendChartRef = ref<HTMLElement>()
const statusPieRef = ref<HTMLElement>()
const qualityChartRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null
let statusPieChart: echarts.ECharts | null = null
let qualityChart: echarts.ECharts | null = null

const statusNames: Record<number, string> = {
  1: '待生产', 2: '生产中', 3: '已暂停', 4: '已完成', 5: '已取消'
}
const statusColors: Record<number, string> = {
  1: '#E6A23C', 2: '#409EFF', 3: '#36d1dc', 4: '#67C23A', 5: '#F56C6C'
}

const qualifiedRateClass = computed(() => {
  const rate = Number(summary.value.qualifiedRate) || 0
  if (rate >= 95) return 'green'
  if (rate >= 85) return 'orange'
  return 'red'
})

const getKpiColor = (rate: any) => {
  const v = Number(rate) || 0
  if (v >= 90) return '#67C23A'
  if (v >= 70) return '#E6A23C'
  return '#F56C6C'
}

function renderTrend() {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  if (trendData.value.length === 0) {
    trendChart.clear()
    trendChart.setOption({ graphic: [{ type: 'text', left: 'center', top: 'middle', style: { text: '暂无数据', fontSize: 14, fill: '#909399' } }] })
    return
  }
  const periods = trendData.value.map((d: any) => d.period)
  const actual = trendData.value.map((d: any) => Number(d.actualQty) || 0)
  const qualified = trendData.value.map((d: any) => Number(d.qualifiedQty) || 0)
  const planned = trendData.value.map((d: any) => Number(d.plannedQty) || 0)
  trendChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['计划产量', '实际产量', '合格品'], top: 4 },
    grid: { top: 40, bottom: 30, left: 60, right: 20 },
    xAxis: { type: 'category', data: periods, axisLabel: { rotate: periods.length > 20 ? 45 : 0, fontSize: 11 } },
    yAxis: { type: 'value', name: '数量', axisLabel: { fontSize: 11 } },
    series: [
      {
        name: '计划产量', type: 'bar', data: planned, barMaxWidth: 20,
        itemStyle: { color: 'rgba(64,158,255,0.3)', borderRadius: [2, 2, 0, 0] }
      },
      {
        name: '实际产量', type: 'bar', data: actual, barMaxWidth: 20,
        itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#67C23A' }, { offset: 1, color: 'rgba(149,212,117,0.3)' }] }, borderRadius: [2, 2, 0, 0] }
      },
      {
        name: '合格品', type: 'line', data: qualified, smooth: true,
        lineStyle: { color: '#5ad8a6', width: 2 }, symbol: 'circle', symbolSize: 5,
        itemStyle: { color: '#5ad8a6' },
        areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(90,216,166,0.25)' }, { offset: 1, color: 'rgba(90,216,166,0.02)' }] } }
      }
    ]
  })
}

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

function renderQualityTrend() {
  if (!qualityChartRef.value || trendData.value.length === 0) return
  if (!qualityChart) qualityChart = echarts.init(qualityChartRef.value)
  const periods = trendData.value.map((d: any) => d.period)
  const rates = trendData.value.map((d: any) => {
    const actualQty = Number(d.actualQty) || 0
    const qualifiedQty = Number(d.qualifiedQty) || 0
    return actualQty > 0 ? +((qualifiedQty / actualQty) * 100).toFixed(1) : 0
  })
  qualityChart.setOption({
    tooltip: { trigger: 'axis', formatter: (p: any) => `${p[0].name}<br/>良品率: ${p[0].value}%` },
    grid: { top: 24, bottom: 30, left: 60, right: 20 },
    xAxis: { type: 'category', data: periods, axisLabel: { rotate: periods.length > 20 ? 45 : 0, fontSize: 11 } },
    yAxis: { type: 'value', min: 0, max: 100, axisLabel: { formatter: '{value}%' }, splitLine: { lineStyle: { type: 'dashed' } } },
    visualMap: { show: false, dimension: 1, pieces: [{ lte: 85, color: '#F56C6C' }, { gt: 85, lte: 95, color: '#E6A23C' }, { gt: 95, color: '#67C23A' }] },
    series: [{
      type: 'line', data: rates, smooth: true,
      lineStyle: { width: 2 }, symbol: 'circle', symbolSize: 5,
      areaStyle: { opacity: 0.15 },
      markLine: {
        data: [{ yAxis: 95, name: '优秀线', lineStyle: { color: '#67C23A', type: 'dashed' } }, { yAxis: 85, name: '警戒线', lineStyle: { color: '#E6A23C', type: 'dashed' } }],
        label: { formatter: '{b}' }
      }
    }]
  })
}

const getDateRange = () => {
  if (dateRange.value?.length === 2) return { startDate: dateRange.value[0], endDate: dateRange.value[1] }
  const today = new Date()
  const firstDay = new Date(today.getFullYear(), today.getMonth(), 1)
  return { startDate: firstDay.toISOString().slice(0, 10), endDate: today.toISOString().slice(0, 10) }
}

const loadAll = async () => {
  loading.value = true
  const { startDate, endDate } = getDateRange()
  const base = '/api/production/report'
  try {
    const [s, e, t, st] = await Promise.all([
      axios.get(`${base}/summary`, { params: { startDate, endDate } }),
      axios.get(`${base}/efficiency`, { params: { startDate, endDate } }),
      axios.get(`${base}/trend`, { params: { startDate, endDate, granularity: query.granularity } }),
      axios.get(`${base}/by-status`, { params: { startDate, endDate } })
    ])
    summary.value = s.data?.data || {}
    efficiency.value = e.data?.data || {}
    trendData.value = t.data?.data?.items || []
    statusData.value = st.data?.data || []
  } catch (err) {
    console.error('加载报表失败', err)
  } finally {
    loading.value = false
    await nextTick()
    renderTrend()
    renderStatusPie()
    renderQualityTrend()
  }
}

const resetQuery = () => { dateRange.value = []; query.granularity = 'day'; loadAll() }

function handleResize() {
  trendChart?.resize()
  statusPieChart?.resize()
  qualityChart?.resize()
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  statusPieChart?.dispose()
  qualityChart?.dispose()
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
  &.red { border-top: 3px solid #F56C6C; }
  .summary-value { font-size: 24px; font-weight: bold; color: #303133; }
  .summary-label { font-size: 13px; color: #909399; margin-top: 4px; }
}
.efficiency-card { margin-bottom: 16px; }
.kpi-item {
  text-align: center; padding: 16px 0;
  .kpi-label { font-size: 14px; font-weight: 600; color: #606266; margin-bottom: 12px; }
  .kpi-detail { font-size: 12px; color: #909399; margin-top: 8px; }
}
.chart-row { margin-bottom: 16px; }
.card-title { font-weight: 600; font-size: 14px; }
.empty-tip { text-align: center; color: #909399; padding: 40px 0; }
.echart-area { height: 260px; width: 100%; }
</style>
