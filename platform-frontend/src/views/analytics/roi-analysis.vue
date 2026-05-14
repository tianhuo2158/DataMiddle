<template>
  <div class="roi-page">
    <!-- 头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">
          <el-icon class="title-icon"><TrendCharts /></el-icon>
          活动 ROI 分析看板
        </h2>
        <el-tag :type="dorisAvailable ? 'success' : 'warning'" size="small">
          {{ dorisAvailable ? 'Doris OLAP' : 'Mock 数据' }}
        </el-tag>
      </div>
      <div class="header-right">
        <el-select v-model="selectedYear" size="small" style="width:100px;margin-right:8px" @change="loadAll">
          <el-option label="2026年" value="2026" />
          <el-option label="2025年" value="2025" />
          <el-option label="2024年" value="2024" />
        </el-select>
        <el-button size="small" :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
      </div>
    </div>

    <!-- KPI 汇总 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :span="5">
        <div class="kpi-card kpi-blue">
          <div class="kpi-icon-wrap"><el-icon :size="22"><DataAnalysis /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">活动总场次</div>
            <div class="kpi-value">{{ summary.activityCount }}</div>
            <div class="kpi-sub">{{ selectedYear }} 年</div>
          </div>
        </div>
      </el-col>
      <el-col :span="5">
        <div class="kpi-card kpi-green">
          <div class="kpi-icon-wrap"><el-icon :size="22"><Money /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">活动总销售额</div>
            <div class="kpi-value">{{ toWan(summary.totalSales) }}万</div>
            <div class="kpi-sub">活动期间累计</div>
          </div>
        </div>
      </el-col>
      <el-col :span="5">
        <div class="kpi-card kpi-orange">
          <div class="kpi-icon-wrap"><el-icon :size="22"><Tickets /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">优惠券总成本</div>
            <div class="kpi-value">{{ toWan(summary.totalCouponCost) }}万</div>
            <div class="kpi-sub">实际核销金额</div>
          </div>
        </div>
      </el-col>
      <el-col :span="5">
        <div class="kpi-card" :class="summary.avgRoi >= 5 ? 'kpi-gold' : 'kpi-red'">
          <div class="kpi-icon-wrap"><el-icon :size="22"><Star /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">平均 ROI</div>
            <div class="kpi-value">{{ summary.avgRoi }}x</div>
            <div class="kpi-sub">销售额 / 券成本</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="kpi-card kpi-purple">
          <div class="kpi-icon-wrap"><el-icon :size="22"><CircleCheck /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">平均核销率</div>
            <div class="kpi-value">{{ summary.avgWriteOffRate }}%</div>
            <div class="kpi-sub">已核销/已发放</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <!-- 各活动销售额/券成本/ROI 水平柱状图 -->
      <el-col :span="14">
        <div class="chart-card">
          <div class="chart-title">各活动销售额 vs 券成本 vs ROI</div>
          <div ref="roiBarRef" class="chart-area" style="height:300px"></div>
        </div>
      </el-col>

      <!-- 核销率漏斗 -->
      <el-col :span="10">
        <div class="chart-card">
          <div class="chart-title">优惠券核销漏斗（全年汇总）</div>
          <div ref="funnelRef" class="chart-area" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <!-- 节日活动效果年度对比折线图 -->
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-title">节日活动 ROI 年度对比趋势</div>
          <div ref="trendRef" class="chart-area" style="height:240px"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 活动明细表 -->
    <div class="chart-card" style="margin-top:16px">
      <div class="chart-title">活动 ROI 明细</div>
      <el-table :data="roiTableData" size="small" stripe border style="width:100%">
        <el-table-column label="活动名称" prop="activityName" min-width="160" show-overflow-tooltip />
        <el-table-column label="类型" prop="activityType" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.activityType)" size="small">{{ row.activityType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="活动期间" prop="period" width="180" />
        <el-table-column label="发券量" prop="issuedCount" width="90" align="right">
          <template #default="{ row }">{{ row.issuedCount.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="核销量" prop="writeOffCount" width="90" align="right">
          <template #default="{ row }">{{ row.writeOffCount.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="核销率" prop="writeOffRate" width="85" align="center">
          <template #default="{ row }">
            <el-progress :percentage="row.writeOffRate" :stroke-width="6"
              :color="row.writeOffRate >= 60 ? '#10b981' : row.writeOffRate >= 30 ? '#f59e0b' : '#ef4444'"
              :show-text="false" style="width:50px;display:inline-block;margin-right:4px" />
            {{ row.writeOffRate }}%
          </template>
        </el-table-column>
        <el-table-column label="销售额(万)" prop="salesWan" width="110" align="right" />
        <el-table-column label="券成本(万)" prop="costWan" width="110" align="right" />
        <el-table-column label="ROI" prop="roi" width="80" align="center">
          <template #default="{ row }">
            <span :style="{ color: row.roi >= 10 ? '#10b981' : row.roi >= 5 ? '#f59e0b' : '#ef4444', fontWeight: 700 }">
              {{ row.roi }}x
            </span>
          </template>
        </el-table-column>
        <el-table-column label="评级" prop="grade" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.grade === 'S' ? 'warning' : row.grade === 'A' ? 'success' : row.grade === 'B' ? '' : 'info'" size="small">
              {{ row.grade }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import {
  Refresh, TrendCharts, DataAnalysis, Money, Tickets, Star, CircleCheck
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import axios from 'axios'

const API_BASE = '/api'
const loading = ref(false)
const dorisAvailable = ref(false)
const selectedYear = ref('2026')

const roiBarRef = ref(null)
const funnelRef = ref(null)
const trendRef = ref(null)
let roiBarChart, funnelChart, trendChart

const roiRawData = ref([])
const funnelRawData = ref([])
const trendRawData = ref([])

// ======================== 汇总 ========================

const summary = computed(() => {
  if (!roiRawData.value.length) return { activityCount: 0, totalSales: 0, totalCouponCost: 0, avgRoi: '—', avgWriteOffRate: '—' }
  const rows = roiRawData.value
  const totalSales = rows.reduce((s, r) => s + (r.sales_amount || 0), 0)
  const totalCost = rows.reduce((s, r) => s + (r.coupon_cost || 0), 0)
  const avgRoi = totalCost > 0 ? (totalSales / totalCost).toFixed(1) : '—'
  const writeOffRates = rows.map(r => r.write_off_rate || 0)
  const avgRate = writeOffRates.length ? (writeOffRates.reduce((a, b) => a + b, 0) / writeOffRates.length).toFixed(1) : '—'
  return {
    activityCount: rows.length,
    totalSales,
    totalCouponCost: totalCost,
    avgRoi,
    avgWriteOffRate: avgRate,
  }
})

const roiTableData = computed(() => {
  return roiRawData.value.map(r => {
    const roi = r.coupon_cost > 0 ? parseFloat((r.sales_amount / r.coupon_cost).toFixed(1)) : 0
    const grade = roi >= 15 ? 'S' : roi >= 8 ? 'A' : roi >= 4 ? 'B' : 'C'
    return {
      activityName: r.activity_name,
      activityType: r.activity_type,
      period: `${r.start_date || ''} ~ ${r.end_date || ''}`,
      issuedCount: r.issued_count || 0,
      writeOffCount: r.write_off_count || 0,
      writeOffRate: r.write_off_rate || 0,
      salesWan: toWan(r.sales_amount),
      costWan: toWan(r.coupon_cost),
      roi,
      grade,
    }
  })
})

function toWan(val) {
  if (!val) return '0'
  return (val / 10000).toFixed(1)
}

function getTypeTag(t) {
  const m = { '春节': 'danger', '中秋': 'warning', '古尔邦': 'success', '藏历新年': '', '火把节': 'info', '满减': '', '预售': 'warning' }
  return m[t] || ''
}

// ======================== API ========================

async function loadAll() {
  loading.value = true
  try {
    const [statusRes, roiRes, funnelRes, trendRes] = await Promise.all([
      axios.get(`${API_BASE}/analytics/status`),
      axios.get(`${API_BASE}/analytics/activity/roi`, { params: { year: selectedYear.value } }),
      axios.get(`${API_BASE}/analytics/activity/coupon-funnel`, { params: { year: selectedYear.value } }),
      axios.get(`${API_BASE}/analytics/activity/roi-trend`),
    ])
    dorisAvailable.value = statusRes.data?.data?.dorisAvailable || false
    roiRawData.value = roiRes.data?.data || []
    funnelRawData.value = funnelRes.data?.data || []
    trendRawData.value = trendRes.data?.data || []

    await nextTick()
    renderRoiBar()
    renderFunnel()
    renderTrend()
  } catch (e) {
    console.error('ROI load error', e)
  } finally {
    loading.value = false
  }
}

// ======================== Charts ========================

function renderRoiBar() {
  if (!roiBarRef.value) return
  if (!roiBarChart) roiBarChart = echarts.init(roiBarRef.value)
  const rows = roiRawData.value
  const names = rows.map(r => r.activity_name)
  const sales = rows.map(r => parseFloat(toWan(r.sales_amount)))
  const costs = rows.map(r => parseFloat(toWan(r.coupon_cost)))
  const rois = rows.map(r => r.coupon_cost > 0 ? parseFloat((r.sales_amount / r.coupon_cost).toFixed(1)) : 0)

  roiBarChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { top: 0, textStyle: { fontSize: 11 } },
    grid: { top: 36, left: 80, right: 60, bottom: 30 },
    xAxis: { type: 'category', data: names, axisLabel: { fontSize: 11, rotate: names.length > 5 ? 15 : 0 } },
    yAxis: [
      { type: 'value', name: '金额(万元)', axisLabel: { fontSize: 10 } },
      { type: 'value', name: 'ROI', axisLabel: { fontSize: 10 }, splitLine: { show: false } },
    ],
    series: [
      { name: '销售额(万)', type: 'bar', yAxisIndex: 0, barWidth: '28%',
        itemStyle: { color: '#6366f1' }, data: sales },
      { name: '券成本(万)', type: 'bar', yAxisIndex: 0, barWidth: '28%',
        itemStyle: { color: '#f97316' }, data: costs },
      { name: 'ROI', type: 'line', yAxisIndex: 1, smooth: true,
        lineStyle: { color: '#10b981', width: 2 }, symbol: 'circle', symbolSize: 6,
        label: { show: true, formatter: '{c}x', fontSize: 11 },
        data: rois },
    ],
  })
}

function renderFunnel() {
  if (!funnelRef.value) return
  if (!funnelChart) funnelChart = echarts.init(funnelRef.value)
  const raw = funnelRawData.value.length ? funnelRawData.value : buildMockFunnel()
  const data = raw.map(r => ({ name: r.stage_name || r.stage, value: r.count || r.value }))

  funnelChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人' },
    legend: { top: 0, textStyle: { fontSize: 11 } },
    series: [{
      type: 'funnel',
      left: '15%', width: '70%', top: 30, bottom: 20,
      label: { position: 'inside', formatter: '{b}\n{c}人', color: '#fff', fontSize: 12 },
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      data,
      color: ['#6366f1', '#8b5cf6', '#a78bfa', '#c4b5fd', '#ddd6fe'],
    }],
  })
}

function renderTrend() {
  if (!trendRef.value) return
  if (!trendChart) trendChart = echarts.init(trendRef.value)
  const raw = trendRawData.value.length ? trendRawData.value : buildMockTrend()

  const years = [...new Set(raw.map(r => r.year))].sort()
  const festivals = [...new Set(raw.map(r => r.festival_name))]
  const colors = ['#6366f1', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4']

  const series = festivals.map((f, i) => ({
    name: f,
    type: 'line', smooth: true, symbol: 'circle', symbolSize: 7,
    lineStyle: { color: colors[i % colors.length], width: 2 },
    itemStyle: { color: colors[i % colors.length] },
    label: { show: true, formatter: '{c}x', fontSize: 10 },
    data: years.map(y => {
      const row = raw.find(r => r.year === y && r.festival_name === f)
      return row ? row.roi : null
    }),
  }))

  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 0, textStyle: { fontSize: 11 } },
    grid: { top: 36, left: 50, right: 20, bottom: 30 },
    xAxis: { type: 'category', data: years, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', name: 'ROI', axisLabel: { fontSize: 11 }, min: 0 },
    series,
  })
}

// ======================== Mock ========================

function buildMockFunnel() {
  return [
    { stage_name: '发放优惠券', count: 12800 },
    { stage_name: '打开查看',   count:  9200 },
    { stage_name: '加入购物车', count:  5600 },
    { stage_name: '提交订单',   count:  4100 },
    { stage_name: '核销成功',   count:  3360 },
  ]
}

function buildMockTrend() {
  const festivals = ['春节', '中秋节', '古尔邦节', '元旦']
  const result = []
  for (const y of ['2024', '2025', '2026']) {
    for (const f of festivals) {
      result.push({ year: y, festival_name: f, roi: (Math.random() * 12 + 4).toFixed(1) })
    }
  }
  return result
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  ;[roiBarChart, funnelChart, trendChart].forEach(c => c?.dispose())
})

function onResize() {
  ;[roiBarChart, funnelChart, trendChart].forEach(c => c?.resize())
}
</script>

<style scoped>
.roi-page { padding: 16px; background: #f5f7fa; min-height: 100%; }

.page-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 16px;
}
.header-left { display: flex; align-items: center; gap: 10px; }
.page-title { margin: 0; font-size: 18px; font-weight: 600; color: #1e293b; display: flex; align-items: center; gap: 6px; }
.title-icon { color: #6366f1; }
.header-right { display: flex; align-items: center; }

.kpi-row { margin-bottom: 16px; }
.kpi-card {
  background: #fff; border-radius: 10px; padding: 14px 16px;
  display: flex; align-items: center; gap: 12px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
  border-left: 4px solid #e2e8f0;
}
.kpi-icon-wrap {
  width: 42px; height: 42px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  background: #f1f5f9; flex-shrink: 0;
}
.kpi-body { flex: 1; min-width: 0; }
.kpi-label { font-size: 12px; color: #64748b; }
.kpi-value { font-size: 22px; font-weight: 700; color: #1e293b; line-height: 1.2; }
.kpi-sub { font-size: 11px; color: #94a3b8; margin-top: 2px; }
.kpi-blue   { border-left-color: #3b82f6; }
.kpi-blue   .kpi-icon-wrap { background: #dbeafe; color: #3b82f6; }
.kpi-green  { border-left-color: #10b981; }
.kpi-green  .kpi-icon-wrap { background: #d1fae5; color: #10b981; }
.kpi-orange { border-left-color: #f97316; }
.kpi-orange .kpi-icon-wrap { background: #ffedd5; color: #f97316; }
.kpi-gold   { border-left-color: #f59e0b; }
.kpi-gold   .kpi-icon-wrap { background: #fef3c7; color: #f59e0b; }
.kpi-red    { border-left-color: #ef4444; }
.kpi-red    .kpi-icon-wrap { background: #fee2e2; color: #ef4444; }
.kpi-purple { border-left-color: #8b5cf6; }
.kpi-purple .kpi-icon-wrap { background: #ede9fe; color: #8b5cf6; }

.chart-row { margin-bottom: 16px; }
.chart-card {
  background: #fff; border-radius: 10px; padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.chart-title { font-size: 14px; font-weight: 600; color: #1e293b; margin-bottom: 12px; }
.chart-area { width: 100%; height: 260px; }
</style>
