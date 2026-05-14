<template>
  <div class="battle-map-page">

    <!-- 顶部总览条 -->
    <div class="overview-bar">
      <div class="ov-title">渠道作战地图</div>
      <div class="ov-scope">
        <el-radio-group v-model="timeScope" size="small" @change="loadData">
          <el-radio-button value="month">本月</el-radio-button>
          <el-radio-button value="quarter">本季</el-radio-button>
          <el-radio-button value="ytd">年累计</el-radio-button>
        </el-radio-group>
      </div>
      <div class="ov-metrics" v-if="overview">
        <div class="ov-item">
          <span class="ov-label">总目标</span>
          <span class="ov-val">{{ fmtW(overview.totalTarget) }}</span>
        </div>
        <div class="ov-item">
          <span class="ov-label">总实际</span>
          <span class="ov-val" :class="overview.totalRate >= 1 ? 'success' : 'warning'">
            {{ fmtW(overview.totalActual) }}
          </span>
        </div>
        <div class="ov-item">
          <span class="ov-label">综合完成率</span>
          <span class="ov-val bold" :class="rateClass(overview.totalRate)">
            {{ pct(overview.totalRate) }}
          </span>
        </div>
        <div class="ov-item">
          <span class="ov-label">时间进度</span>
          <span class="ov-val">{{ pct(overview.timeProgress) }}</span>
        </div>
      </div>
      <el-button size="small" plain @click="loadData" :loading="loading" style="margin-left:auto">
        <el-icon><Refresh /></el-icon> 刷新
      </el-button>
    </div>

    <!-- 作战地图主体：7个渠道卡片 -->
    <div class="battle-grid" v-loading="loading">
      <div
        v-for="card in channelCards" :key="card.channelCode"
        class="channel-card"
        :class="`status-${card.statusLevel}`"
      >
        <!-- 卡片头部 -->
        <div class="card-header">
          <div class="card-name">{{ card.channelName }}</div>
          <div class="card-badge" :style="`background:${card.statusColor}`">
            {{ card.statusLevel }}
          </div>
        </div>

        <!-- 核心指标 -->
        <div class="card-metrics">
          <div class="metric-row">
            <span class="m-label">目标</span>
            <span class="m-val">{{ fmtW(card.target) }}</span>
          </div>
          <div class="metric-row">
            <span class="m-label">实际</span>
            <span class="m-val" :class="rateClass(card.rate)">{{ fmtW(card.actual) }}</span>
          </div>
          <div class="metric-row">
            <span class="m-label">缺口</span>
            <span class="m-val gap">{{ card.gap > 0 ? '-' + fmtW(card.gap) : '已超额' }}</span>
          </div>
        </div>

        <!-- 进度条区域 -->
        <div class="progress-area">
          <div class="progress-labels">
            <span class="p-rate" :class="rateClass(card.rate)">{{ pct(card.rate) }}</span>
            <span class="p-time">时间 {{ pct(card.timeProgress) }}</span>
          </div>
          <!-- 目标进度条 -->
          <div class="progress-track">
            <div class="progress-time-marker" :style="`left:${(card.timeProgress * 100).toFixed(1)}%`"></div>
            <div class="progress-bar"
              :style="`width:${Math.min(100, card.rate * 100).toFixed(1)}%;background:${card.statusColor}`">
            </div>
          </div>
          <!-- 进度差距提示 -->
          <div class="pace-hint" :class="card.rate >= card.timeProgress ? 'ahead' : 'behind'">
            {{ card.rate >= card.timeProgress
              ? `超前 ${pct(card.rate - card.timeProgress)}`
              : `落后 ${pct(card.timeProgress - card.rate)}` }}
          </div>
        </div>

        <!-- 日均 & 预计达成 -->
        <div class="forecast-row">
          <span class="f-item">
            <i class="f-icon">日均</i>
            <span>{{ fmtW(card.dailyAvg) }}</span>
          </span>
          <span class="f-item" v-if="card.forecastDate">
            <i class="f-icon">预计达成</i>
            <span :class="card.forecastDate === '已达成' ? 'success' : ''">
              {{ card.forecastDate }}
            </span>
          </span>
        </div>

        <!-- 近7天趋势迷你图 -->
        <div class="mini-chart-wrap">
          <div class="mini-title">近7天趋势</div>
          <div :ref="el => setChartRef(el, card.channelCode)" class="mini-chart"></div>
        </div>
      </div>
    </div>

    <!-- 底部汇总表格 -->
    <div class="summary-table-wrap" v-if="channelCards.length > 0">
      <div class="section-title">渠道完成率汇总排行</div>
      <el-table :data="sortedCards" size="small" stripe border>
        <el-table-column label="排名" width="55" align="center">
          <template #default="{ $index }">
            <span :class="`rank rank-${$index + 1}`">{{ $index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="channelName" label="渠道" width="110" />
        <el-table-column label="目标金额" align="right">
          <template #default="{ row }">{{ fmtW(row.target) }}</template>
        </el-table-column>
        <el-table-column label="实际金额" align="right">
          <template #default="{ row }">
            <span :class="rateClass(row.rate)">{{ fmtW(row.actual) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="缺口" align="right">
          <template #default="{ row }">
            <span :class="row.gap > 0 ? 'danger' : 'success'">
              {{ row.gap > 0 ? '-' + fmtW(row.gap) : '+' + fmtW(Math.abs(row.gap)) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="完成率" width="150" align="center">
          <template #default="{ row }">
            <div class="inline-progress">
              <el-progress
                :percentage="Math.min(100, Math.round(row.rate * 100))"
                :color="row.statusColor"
                :stroke-width="10"
                :show-text="false"
                style="width:80px;display:inline-block;vertical-align:middle;margin-right:6px"
              />
              <span :class="rateClass(row.rate)" style="font-weight:600">{{ pct(row.rate) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :color="row.statusColor" style="color:#fff;border:none">{{ row.statusLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="日均销售" align="right">
          <template #default="{ row }">{{ fmtW(row.dailyAvg) }}</template>
        </el-table-column>
        <el-table-column label="预计达成" width="110" align="center">
          <template #default="{ row }">
            <span :class="row.forecastDate === '已达成' ? 'success' : ''">
              {{ row.forecastDate || '-' }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'
import { Refresh } from '@element-plus/icons-vue'

const BASE = '/api/finance/budget-drilldown'

const timeScope = ref('month')
const loading = ref(false)
const overview = ref<any>(null)
const channelCards = ref<any[]>([])

// ECharts 实例 map
const chartRefs = ref<Record<string, HTMLElement | null>>({})
const chartInstances: Record<string, echarts.ECharts> = {}

function setChartRef(el: any, code: string) {
  if (el) chartRefs.value[code] = el
}

const sortedCards = computed(() =>
  [...channelCards.value].sort((a, b) => b.rate - a.rate)
)

async function loadData() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/channel-battle-map`, {
      params: { timeScope: timeScope.value }
    })
    if (data.code === 200) {
      overview.value = data.data
      channelCards.value = data.data.channelCards || []
      await nextTick()
      renderMiniCharts()
    }
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

function renderMiniCharts() {
  for (const card of channelCards.value) {
    const el = chartRefs.value[card.channelCode]
    if (!el) continue
    let inst = chartInstances[card.channelCode]
    if (!inst) {
      inst = echarts.init(el)
      chartInstances[card.channelCode] = inst
    }
    const dates = card.trend7Dates || []
    const trend = card.trend7 || []
    inst.setOption({
      grid: { top: 4, bottom: 14, left: 2, right: 2 },
      xAxis: {
        type: 'category',
        data: dates,
        axisLabel: { fontSize: 9, color: '#999' },
        axisLine: { show: false },
        axisTick: { show: false }
      },
      yAxis: { type: 'value', show: false },
      series: [{
        type: 'bar',
        data: trend,
        barMaxWidth: 14,
        itemStyle: { color: card.statusColor, borderRadius: [2, 2, 0, 0] }
      }],
      tooltip: {
        trigger: 'axis',
        formatter: (params: any) => {
          const v = params[0]
          return `${v.name}<br/>实际: ${fmtW(v.value)}`
        },
        textStyle: { fontSize: 11 }
      }
    })
  }
}

// ── 工具函数 ──────────────────────────────────
function fmtW(v: number | string | null | undefined): string {
  const n = Number(v) || 0
  if (n >= 10000) return (n / 10000).toFixed(2) + '万'
  return n.toFixed(0)
}
function pct(v: number | null | undefined): string {
  return ((Number(v) || 0) * 100).toFixed(1) + '%'
}
function rateClass(rate: number): string {
  if (rate >= 1.05) return 'success'
  if (rate >= 0.90) return 'warning'
  return 'danger'
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.battle-map-page {
  padding: 16px;
  background: #f0f2f5;
  min-height: 100%;
}

/* ─ 顶部总览条 ─ */
.overview-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 8px;
  padding: 12px 20px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
  flex-wrap: wrap;
}
.ov-title {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a2e;
  white-space: nowrap;
}
.ov-metrics {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}
.ov-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.ov-label { font-size: 11px; color: #909399; }
.ov-val {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  &.bold { font-size: 17px; }
}

/* ─ 作战地图网格 ─ */
.battle-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 14px;
  margin-bottom: 20px;
}

/* ─ 渠道卡片 ─ */
.channel-card {
  background: #fff;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,.08);
  border-top: 4px solid #ddd;
  transition: transform .15s, box-shadow .15s;
  &:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,.12); }
  &.status-超额 { border-top-color: #67C23A; }
  &.status-正常 { border-top-color: #E6A23C; }
  &.status-预警 { border-top-color: #e67e22; }
  &.status-严重 { border-top-color: #F56C6C; }
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.card-name {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a2e;
}
.card-badge {
  font-size: 11px;
  color: #fff;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 600;
}

/* ─ 核心指标 ─ */
.card-metrics {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 8px;
  margin-bottom: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  padding: 8px;
}
.metric-row {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.m-label { font-size: 11px; color: #909399; }
.m-val {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  &.gap { color: #F56C6C; }
}

/* ─ 进度条 ─ */
.progress-area { margin-bottom: 10px; }
.progress-labels {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}
.p-rate {
  font-size: 18px;
  font-weight: 700;
}
.p-time { font-size: 11px; color: #909399; align-self: flex-end; }
.progress-track {
  position: relative;
  height: 10px;
  background: #f0f0f0;
  border-radius: 5px;
  overflow: visible;
}
.progress-bar {
  height: 100%;
  border-radius: 5px;
  transition: width .6s ease;
  min-width: 4px;
}
.progress-time-marker {
  position: absolute;
  top: -4px;
  width: 2px;
  height: 18px;
  background: #606266;
  border-radius: 1px;
  z-index: 2;
  transform: translateX(-50%);
  &::after {
    content: '时';
    position: absolute;
    top: -14px;
    left: 50%;
    transform: translateX(-50%);
    font-size: 9px;
    color: #606266;
    white-space: nowrap;
  }
}
.pace-hint {
  font-size: 11px;
  margin-top: 4px;
  text-align: right;
  &.ahead { color: #67C23A; }
  &.behind { color: #F56C6C; }
}

/* ─ 预测行 ─ */
.forecast-row {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #606266;
  margin-bottom: 10px;
  border-top: 1px dashed #eee;
  padding-top: 8px;
}
.f-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
.f-icon {
  font-style: normal;
  font-size: 11px;
  color: #909399;
  background: #f0f2f5;
  padding: 1px 4px;
  border-radius: 3px;
}

/* ─ 迷你图 ─ */
.mini-chart-wrap { }
.mini-title {
  font-size: 11px;
  color: #909399;
  margin-bottom: 4px;
}
.mini-chart { height: 50px; }

/* ─ 汇总表格 ─ */
.summary-table-wrap {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.section-title {
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 12px;
  color: #1a1a2e;
}
.rank {
  display: inline-block;
  width: 20px; height: 20px;
  line-height: 20px;
  border-radius: 50%;
  text-align: center;
  font-size: 11px;
  font-weight: 700;
  background: #f0f2f5;
  color: #606266;
  &.rank-1 { background: #FFD700; color: #fff; }
  &.rank-2 { background: #C0C0C0; color: #fff; }
  &.rank-3 { background: #CD7F32; color: #fff; }
}
.inline-progress { display: flex; align-items: center; }

/* ─ 通用颜色 ─ */
.success { color: #67C23A; }
.warning { color: #E6A23C; }
.danger  { color: #F56C6C; }
</style>
