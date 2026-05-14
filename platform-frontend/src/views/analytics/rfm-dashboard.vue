<template>
  <div class="rfm-page">
    <!-- 头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">
          <el-icon class="title-icon"><UserFilled /></el-icon>
          会员 RFM 分层看板
        </h2>
        <el-tag :type="dorisAvailable ? 'success' : 'warning'" size="small">
          {{ dorisAvailable ? 'Doris OLAP' : 'Mock 数据' }}
        </el-tag>
        <span class="update-hint">每日 00:30 自动更新</span>
      </div>
      <div class="header-right">
        <el-date-picker
          v-model="statDate"
          type="date"
          placeholder="选择统计日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          size="small"
          style="width:160px;margin-right:8px"
          @change="loadAll"
        />
        <el-button size="small" :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
      </div>
    </div>

    <!-- KPI 汇总卡片 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :span="4" v-for="seg in segments" :key="seg.key">
        <div class="kpi-card" :class="seg.cls">
          <div class="kpi-icon-wrap">
            <el-icon :size="22"><component :is="seg.icon" /></el-icon>
          </div>
          <div class="kpi-body">
            <div class="kpi-label">{{ seg.label }}</div>
            <div class="kpi-value">{{ seg.count.toLocaleString() }}</div>
            <div class="kpi-sub">占比 {{ seg.pct }}%</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="kpi-card kpi-dark">
          <div class="kpi-icon-wrap"><el-icon :size="22"><Coin /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">有效会员总数</div>
            <div class="kpi-value">{{ totalMembers.toLocaleString() }}</div>
            <div class="kpi-sub">统计日期: {{ statDate }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <!-- RFM 分层占比饼图 -->
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">会员分层占比</div>
          <div ref="pieChartRef" class="chart-area" style="height:260px"></div>
        </div>
      </el-col>

      <!-- 近6个月趋势堆叠柱状图 -->
      <el-col :span="16">
        <div class="chart-card">
          <div class="chart-title">近6个月各层级趋势</div>
          <div ref="trendChartRef" class="chart-area" style="height:260px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <!-- 各分层消费指标对比 -->
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">各层级平均消费金额 vs 频次</div>
          <div ref="barChartRef" class="chart-area" style="height:240px"></div>
        </div>
      </el-col>

      <!-- 节日偏好人数 -->
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">节日偏好标签（高意向人数）</div>
          <div ref="festivalChartRef" class="chart-area" style="height:240px"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 分层明细表格 -->
    <div class="chart-card" style="margin-top:16px">
      <div class="chart-title">RFM 分层明细</div>
      <el-table :data="rfmTableData" size="small" stripe border style="width:100%">
        <el-table-column label="层级" prop="segment" width="130">
          <template #default="{ row }">
            <el-tag :type="getTagType(row.segment)" size="small">{{ row.segment }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="描述" prop="description" min-width="160" show-overflow-tooltip />
        <el-table-column label="人数" prop="memberCount" width="100" align="right">
          <template #default="{ row }">{{ row.memberCount.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="占比" prop="pct" width="80" align="center">
          <template #default="{ row }">{{ row.pct }}%</template>
        </el-table-column>
        <el-table-column label="平均消费额(元)" prop="avgAmount" width="130" align="right">
          <template #default="{ row }">{{ row.avgAmount.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="平均消费频次" prop="avgFrequency" width="120" align="right" />
        <el-table-column label="平均距上次消费(天)" prop="avgRecency" width="160" align="right" />
        <el-table-column label="运营建议" prop="suggestion" min-width="200" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, nextTick } from 'vue'
import { Refresh, UserFilled, Coin, Star, TrendCharts, Warning, CircleCheck, Avatar } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import axios from 'axios'

const API_BASE = '/api'
const loading = ref(false)
const dorisAvailable = ref(false)
const statDate = ref(new Date().toISOString().slice(0, 10))

// ECharts refs
const pieChartRef = ref(null)
const trendChartRef = ref(null)
const barChartRef = ref(null)
const festivalChartRef = ref(null)
let pieChart, trendChart, barChart, festivalChart

// RFM 分层定义
const SEGMENT_DEFS = [
  { key: 'HIGH_VALUE',   label: '高价值',   cls: 'kpi-gold',   icon: 'Star',        color: '#f59e0b' },
  { key: 'POTENTIAL',    label: '潜力客户', cls: 'kpi-green',  icon: 'TrendCharts', color: '#10b981' },
  { key: 'LOYAL',        label: '忠诚客户', cls: 'kpi-blue',   icon: 'CircleCheck', color: '#3b82f6' },
  { key: 'AT_RISK',      label: '流失预警', cls: 'kpi-orange', icon: 'Warning',     color: '#f97316' },
  { key: 'LOST',         label: '已流失',   cls: 'kpi-red',    icon: 'Avatar',      color: '#ef4444' },
]

const rfmData = ref([])
const trendData = ref([])
const festivalData = ref([])

const totalMembers = computed(() => rfmData.value.reduce((s, r) => s + (r.member_count || 0), 0))

const segments = computed(() => {
  const total = totalMembers.value || 1
  return SEGMENT_DEFS.map(def => {
    const row = rfmData.value.find(r => r.segment === def.key) || {}
    const count = row.member_count || 0
    return {
      ...def,
      count,
      pct: ((count / total) * 100).toFixed(1),
    }
  })
})

const rfmTableData = computed(() => {
  const total = totalMembers.value || 1
  const desc = {
    HIGH_VALUE:  { description: 'R高+F高+M高，近期消费频繁且金额大', suggestion: '专属礼遇、提前预售资格、VIP回馈券' },
    POTENTIAL:   { description: 'R高+F低+M中，首购或近期首次复购', suggestion: '新人专属券、回购提醒、产品推荐' },
    LOYAL:       { description: 'R中+F高+M中，长期稳定消费', suggestion: '积分加倍活动、会员日专享折扣' },
    AT_RISK:     { description: 'R低+F中+M中，已超60天未消费', suggestion: '流失预警短信、唤醒优惠券' },
    LOST:        { description: 'R极低+F低+M低，超90天未消费', suggestion: '低成本召回活动、节日问候' },
  }
  return SEGMENT_DEFS.map(def => {
    const row = rfmData.value.find(r => r.segment === def.key) || {}
    const count = row.member_count || 0
    return {
      segment: def.label,
      segKey: def.key,
      ...(desc[def.key] || {}),
      memberCount: count,
      pct: ((count / total) * 100).toFixed(1),
      avgAmount: row.avg_amount ? Math.round(row.avg_amount).toLocaleString() : '—',
      avgFrequency: row.avg_frequency ? row.avg_frequency.toFixed(1) : '—',
      avgRecency: row.avg_recency_days ? Math.round(row.avg_recency_days) : '—',
    }
  })
})

function getTagType(segLabel) {
  const map = { '高价值': 'warning', '潜力客户': 'success', '忠诚客户': '', '流失预警': 'danger', '已流失': 'info' }
  return map[segLabel] || ''
}

// ======================== API ========================

async function loadAll() {
  loading.value = true
  try {
    const [statusRes, rfmRes, trendRes, festivalRes] = await Promise.all([
      axios.get(`${API_BASE}/analytics/status`),
      axios.get(`${API_BASE}/analytics/member/rfm-distribution`, { params: { statDate: statDate.value } }),
      axios.get(`${API_BASE}/analytics/member/rfm-trend`, { params: { months: 6 } }),
      axios.get(`${API_BASE}/analytics/member/festival-preference`),
    ])
    dorisAvailable.value = statusRes.data?.data?.dorisAvailable || false
    rfmData.value = rfmRes.data?.data || []
    trendData.value = trendRes.data?.data || []
    festivalData.value = festivalRes.data?.data || []

    await nextTick()
    renderPie()
    renderTrend()
    renderBar()
    renderFestival()
  } catch (e) {
    console.error('RFM load error', e)
  } finally {
    loading.value = false
  }
}

// ======================== Charts ========================

function renderPie() {
  if (!pieChartRef.value) return
  if (!pieChart) pieChart = echarts.init(pieChartRef.value)
  const data = segments.value.map(s => ({ name: s.label, value: s.count, itemStyle: { color: s.color } }))
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    legend: { orient: 'vertical', right: 10, top: 'center', textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie', radius: ['40%', '68%'], center: ['38%', '50%'],
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data,
    }],
  })
}

function renderTrend() {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)

  // 若接口无数据，用默认Mock
  const raw = trendData.value.length ? trendData.value : buildMockTrend()
  const months = [...new Set(raw.map(r => r.stat_month))].sort()
  const colors = { '高价值': '#f59e0b', '潜力客户': '#10b981', '忠诚客户': '#3b82f6', '流失预警': '#f97316', '已流失': '#ef4444' }
  const segLabels = SEGMENT_DEFS.map(d => d.label)
  const segKeys = SEGMENT_DEFS.map(d => d.key)

  const series = segLabels.map((label, idx) => ({
    name: label,
    type: 'bar',
    stack: 'total',
    itemStyle: { color: Object.values(colors)[idx] },
    data: months.map(m => {
      const row = raw.find(r => r.stat_month === m && r.segment === segKeys[idx])
      return row ? (row.member_count || 0) : 0
    }),
  }))

  trendChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { top: 0, textStyle: { fontSize: 11 } },
    grid: { top: 36, left: 50, right: 20, bottom: 30 },
    xAxis: { type: 'category', data: months, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series,
  })
}

function renderBar() {
  if (!barChartRef.value) return
  if (!barChart) barChart = echarts.init(barChartRef.value)
  const labels = segments.value.map(s => s.label)
  const amounts = rfmData.value.map(r => Math.round(r.avg_amount || 0))
  const freqs = rfmData.value.map(r => parseFloat((r.avg_frequency || 0).toFixed(1)))

  barChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 0, textStyle: { fontSize: 11 } },
    grid: { top: 36, left: 60, right: 20, bottom: 30 },
    xAxis: { type: 'category', data: labels, axisLabel: { fontSize: 11 } },
    yAxis: [
      { type: 'value', name: '平均消费(元)', axisLabel: { fontSize: 10 } },
      { type: 'value', name: '频次', axisLabel: { fontSize: 10 }, splitLine: { show: false } },
    ],
    series: [
      { name: '平均消费额', type: 'bar', yAxisIndex: 0, barWidth: '30%',
        itemStyle: { color: '#6366f1' },
        data: amounts.length === 5 ? amounts : labels.map((_, i) => [3200, 1800, 2600, 1100, 400][i]) },
      { name: '平均消费频次', type: 'line', yAxisIndex: 1, smooth: true,
        lineStyle: { color: '#f59e0b', width: 2 }, symbol: 'circle',
        data: freqs.length === 5 ? freqs : [4.8, 1.2, 3.6, 1.8, 0.5] },
    ],
  })
}

function renderFestival() {
  if (!festivalChartRef.value) return
  if (!festivalChart) festivalChart = echarts.init(festivalChartRef.value)

  const raw = festivalData.value.length ? festivalData.value : buildMockFestival()
  const names = raw.map(r => r.festival_name || r.festival_code)
  const counts = raw.map(r => r.high_intent_count || r.member_count || 0)

  festivalChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { top: 16, left: 90, right: 20, bottom: 30 },
    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    yAxis: { type: 'category', data: names, axisLabel: { fontSize: 11 } },
    series: [{
      type: 'bar', barWidth: '55%',
      data: counts,
      itemStyle: {
        color: (params) => {
          const cs = ['#f59e0b', '#10b981', '#3b82f6', '#8b5cf6', '#f97316', '#06b6d4', '#ec4899']
          return cs[params.dataIndex % cs.length]
        },
      },
      label: { show: true, position: 'right', fontSize: 11, formatter: '{c}人' },
    }],
  })
}

// ======================== Mock fallback ========================

function buildMockTrend() {
  const months = []
  const now = new Date()
  for (let i = 5; i >= 0; i--) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
    months.push(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`)
  }
  const base = { HIGH_VALUE: 320, POTENTIAL: 580, LOYAL: 460, AT_RISK: 280, LOST: 160 }
  const result = []
  for (const m of months) {
    for (const [seg, cnt] of Object.entries(base)) {
      result.push({ stat_month: m, segment: seg, member_count: cnt + Math.floor(Math.random() * 60 - 30) })
    }
  }
  return result
}

function buildMockFestival() {
  return [
    { festival_name: '古尔邦节',   high_intent_count: 1240 },
    { festival_name: '藏历新年',   high_intent_count:  860 },
    { festival_name: '火把节',     high_intent_count:  520 },
    { festival_name: '春节',       high_intent_count: 3680 },
    { festival_name: '中秋节',     high_intent_count: 2140 },
    { festival_name: '元旦',       high_intent_count:  980 },
  ]
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  ;[pieChart, trendChart, barChart, festivalChart].forEach(c => c?.dispose())
})

function onResize() {
  ;[pieChart, trendChart, barChart, festivalChart].forEach(c => c?.resize())
}
</script>

<style scoped>
.rfm-page { padding: 16px; background: #f5f7fa; min-height: 100%; }

.page-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 16px;
}
.header-left { display: flex; align-items: center; gap: 10px; }
.page-title { margin: 0; font-size: 18px; font-weight: 600; color: #1e293b; display: flex; align-items: center; gap: 6px; }
.title-icon { color: #6366f1; }
.update-hint { font-size: 12px; color: #94a3b8; }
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
.kpi-gold  { border-left-color: #f59e0b; }
.kpi-gold  .kpi-icon-wrap { background: #fef3c7; color: #f59e0b; }
.kpi-green { border-left-color: #10b981; }
.kpi-green .kpi-icon-wrap { background: #d1fae5; color: #10b981; }
.kpi-blue  { border-left-color: #3b82f6; }
.kpi-blue  .kpi-icon-wrap { background: #dbeafe; color: #3b82f6; }
.kpi-orange{ border-left-color: #f97316; }
.kpi-orange.kpi-icon-wrap { background: #ffedd5; color: #f97316; }
.kpi-red   { border-left-color: #ef4444; }
.kpi-red   .kpi-icon-wrap { background: #fee2e2; color: #ef4444; }
.kpi-dark  { border-left-color: #6366f1; }
.kpi-dark  .kpi-icon-wrap { background: #e0e7ff; color: #6366f1; }

.chart-row { margin-bottom: 16px; }
.chart-card {
  background: #fff; border-radius: 10px; padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.chart-title { font-size: 14px; font-weight: 600; color: #1e293b; margin-bottom: 12px; }
.chart-area { width: 100%; height: 260px; }
</style>
