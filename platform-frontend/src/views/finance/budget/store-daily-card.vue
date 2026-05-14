<template>
  <div class="store-daily-page">

    <!-- 顶部控制栏 -->
    <div class="ctrl-bar">
      <div class="ctrl-title">
        门店日度执行卡
        <el-tag v-if="overview?.isHoliday" type="danger" size="small" style="margin-left:8px">
          {{ overview.festivalHint || '节假日' }}
        </el-tag>
      </div>
      <div class="ctrl-date">
        <el-date-picker
          v-model="queryDate"
          type="date"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          size="small"
          :clearable="false"
          @change="loadData"
          style="width:140px"
        />
      </div>
      <div class="ctrl-summary" v-if="overview">
        <span class="cs-item">
          <span class="cs-label">今日总目标</span>
          <span class="cs-val">{{ fmtW(overview.totalTarget) }}</span>
        </span>
        <span class="cs-sep">|</span>
        <span class="cs-item">
          <span class="cs-label">今日总实际</span>
          <span class="cs-val" :class="overview.totalRate >= overview.timeProgress ? 'success' : 'danger'">
            {{ fmtW(overview.totalActual) }}
          </span>
        </span>
        <span class="cs-sep">|</span>
        <span class="cs-item">
          <span class="cs-label">综合完成率</span>
          <span class="cs-val bold" :class="rateClass(overview.totalRate)">
            {{ pct(overview.totalRate) }}
          </span>
        </span>
        <span class="cs-item time-hint">
          当前时段完成进度 {{ pct(overview.timeProgress) }}
        </span>
      </div>
      <el-button size="small" plain @click="loadData" :loading="loading" style="margin-left:auto">
        <el-icon><Refresh /></el-icon>
      </el-button>
    </div>

    <!-- 红绿灯总图 -->
    <div class="traffic-overview" v-if="storeCards.length > 0">
      <div
        v-for="card in storeCards" :key="card.channelCode"
        class="traffic-item"
        :class="`light-${card.light}`"
        @click="scrollToCard(card.channelCode)"
      >
        <div class="traffic-light">
          <div class="light-dot" :class="`dot-${card.light}`"></div>
        </div>
        <div class="traffic-store">{{ card.storeName }}</div>
        <div class="traffic-rate">{{ pct(card.todayRate) }}</div>
      </div>
    </div>

    <!-- 执行卡网格 -->
    <div class="cards-grid" v-loading="loading">
      <div
        v-for="card in storeCards" :key="card.channelCode"
        :id="`card-${card.channelCode}`"
        class="exec-card"
        :class="`light-${card.light}`"
      >
        <!-- 卡片头 -->
        <div class="ec-header">
          <div class="ec-left">
            <div class="ec-store">{{ card.storeName }}</div>
            <div class="ec-area">{{ card.storeArea }}</div>
          </div>
          <div class="ec-right">
            <div class="traffic-signal" :class="`signal-${card.light}`">
              <span class="sig-dot"></span>
              <span class="sig-text">{{ lightLabel(card.light) }}</span>
            </div>
            <div class="ec-daytype" v-if="card.dayType !== 'workday'">
              {{ card.festivalName || card.dayType }}
            </div>
          </div>
        </div>

        <!-- 今日核心指标 -->
        <div class="today-metrics">
          <div class="tm-col">
            <div class="tm-label">今日目标</div>
            <div class="tm-val primary">{{ fmtW(card.todayTarget) }}</div>
          </div>
          <div class="tm-col">
            <div class="tm-label">今日实际</div>
            <div class="tm-val" :class="rateClass(card.todayRate)">{{ fmtW(card.todayActual) }}</div>
          </div>
          <div class="tm-col">
            <div class="tm-label">今日完成率</div>
            <div class="tm-val big" :class="rateClass(card.todayRate)">{{ pct(card.todayRate) }}</div>
          </div>
          <div class="tm-col">
            <div class="tm-label">节奏完成率</div>
            <div class="tm-val" :class="card.paceRate >= 1 ? 'success' : 'danger'">{{ pct(card.paceRate) }}</div>
          </div>
        </div>

        <!-- 今日进度条 -->
        <div class="today-progress">
          <div class="tp-labels">
            <span>0%</span>
            <span class="tp-time-label">时段 {{ pct(card.timeProgress) }}</span>
            <span>100%</span>
          </div>
          <div class="tp-track">
            <div class="tp-time-line" :style="`left:${(card.timeProgress * 100).toFixed(1)}%`"></div>
            <div class="tp-actual"
              :style="`width:${Math.min(100, card.todayRate * 100).toFixed(1)}%;background:${lightColor(card.light)}`">
            </div>
          </div>
        </div>

        <!-- 环比 & MTD -->
        <div class="compare-row">
          <div class="cmp-item">
            <span class="cmp-label">环比昨日</span>
            <span :class="card.yoy >= 0 ? 'success' : 'danger'" class="cmp-val">
              {{ card.yoy >= 0 ? '+' : '' }}{{ pct(card.yoy) }}
            </span>
          </div>
          <div class="cmp-divider"></div>
          <div class="cmp-item">
            <span class="cmp-label">本月累计</span>
            <span class="cmp-val">{{ fmtW(card.mtdActual) }} / {{ fmtW(card.mtdTarget) }}</span>
          </div>
          <div class="cmp-divider"></div>
          <div class="cmp-item">
            <span class="cmp-label">月完成率</span>
            <span :class="rateClass(card.mtdRate)" class="cmp-val">{{ pct(card.mtdRate) }}</span>
          </div>
        </div>

        <!-- 时段进度柱图 -->
        <div class="hour-chart-wrap" v-if="card.hourProgress && card.hourProgress.length > 0">
          <div class="hc-title">今日时段进度</div>
          <div :ref="el => setHourChartRef(el, card.channelCode)" class="hour-chart"></div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'
import { Refresh } from '@element-plus/icons-vue'

const BASE = '/api/finance/budget-drilldown'

const today = new Date().toISOString().slice(0, 10)
const queryDate = ref(today)
const loading = ref(false)
const overview = ref<any>(null)
const storeCards = ref<any[]>([])

const hourChartRefs = ref<Record<string, HTMLElement | null>>({})
const hourChartInstances: Record<string, echarts.ECharts> = {}

function setHourChartRef(el: any, code: string) {
  if (el) hourChartRefs.value[code] = el
}

async function loadData() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/store-daily-card`, {
      params: { date: queryDate.value }
    })
    if (data.code === 200) {
      overview.value = data.data
      storeCards.value = data.data.storeCards || []
      await nextTick()
      renderHourCharts()
    }
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

function renderHourCharts() {
  for (const card of storeCards.value) {
    if (!card.hourProgress || card.hourProgress.length === 0) continue
    const el = hourChartRefs.value[card.channelCode]
    if (!el) continue
    let inst = hourChartInstances[card.channelCode]
    if (!inst) {
      inst = echarts.init(el)
      hourChartInstances[card.channelCode] = inst
    }
    const hours = card.hourProgress.map((h: any) => h.hour)
    const targets = card.hourProgress.map((h: any) => Number(h.target) || 0)
    const actuals = card.hourProgress.map((h: any) => Number(h.actual) || 0)
    const color = lightColor(card.light)
    inst.setOption({
      grid: { top: 6, bottom: 18, left: 6, right: 6, containLabel: true },
      xAxis: {
        type: 'category', data: hours,
        axisLabel: { fontSize: 9, color: '#999', interval: 1 },
        axisLine: { show: false }, axisTick: { show: false }
      },
      yAxis: { type: 'value', show: false },
      tooltip: {
        trigger: 'axis',
        formatter: (params: any) => {
          const t = params.find((p: any) => p.seriesName === '目标')
          const a = params.find((p: any) => p.seriesName === '实际')
          return `${params[0]?.name || ''}<br/>目标: ${fmtW(t?.value)}<br/>实际: ${fmtW(a?.value)}`
        },
        textStyle: { fontSize: 11 }
      },
      series: [
        {
          name: '目标',
          type: 'bar', data: targets, barMaxWidth: 10,
          itemStyle: { color: '#e9ecef', borderRadius: [2,2,0,0] },
          barGap: '-100%'
        },
        {
          name: '实际',
          type: 'bar', data: actuals, barMaxWidth: 10,
          itemStyle: { color: color, borderRadius: [2,2,0,0], opacity: 0.85 }
        }
      ]
    })
  }
}

function scrollToCard(code: string) {
  const el = document.getElementById(`card-${code}`)
  el?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// ── 工具 ──────────────────────────────────────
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
function lightLabel(light: string): string {
  const map: Record<string, string> = {
    GREEN_PLUS: '超额完成', GREEN: '正常推进', YELLOW: '轻微落后',
    ORANGE: '需要关注', RED: '严重落后'
  }
  return map[light] || light
}
function lightColor(light: string): string {
  const map: Record<string, string> = {
    GREEN_PLUS: '#52c41a', GREEN: '#67C23A', YELLOW: '#E6A23C',
    ORANGE: '#e67e22', RED: '#F56C6C'
  }
  return map[light] || '#909399'
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.store-daily-page {
  padding: 16px;
  background: #f0f2f5;
  min-height: 100%;
}

/* ─ 顶部控制栏 ─ */
.ctrl-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 8px;
  padding: 12px 20px;
  margin-bottom: 14px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
  flex-wrap: wrap;
}
.ctrl-title {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a2e;
  display: flex;
  align-items: center;
  white-space: nowrap;
}
.ctrl-summary {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.cs-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
.cs-label { font-size: 12px; color: #909399; }
.cs-val {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  &.bold { font-size: 16px; }
}
.cs-sep { color: #ddd; font-size: 16px; }
.time-hint {
  font-size: 12px;
  color: #909399;
  background: #f0f2f5;
  padding: 2px 8px;
  border-radius: 4px;
}

/* ─ 红绿灯总图 ─ */
.traffic-overview {
  display: flex;
  gap: 10px;
  background: #fff;
  border-radius: 8px;
  padding: 12px 20px;
  margin-bottom: 14px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
  flex-wrap: wrap;
}
.traffic-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  border-radius: 20px;
  cursor: pointer;
  background: #f8f9fa;
  border: 1px solid #eee;
  transition: all .15s;
  &:hover { transform: translateY(-1px); box-shadow: 0 2px 8px rgba(0,0,0,.1); }
}
.traffic-light { display: flex; align-items: center; }
.light-dot {
  width: 12px; height: 12px;
  border-radius: 50%;
  &.dot-GREEN_PLUS { background: #52c41a; box-shadow: 0 0 6px #52c41a; }
  &.dot-GREEN      { background: #67C23A; box-shadow: 0 0 6px #67C23A; }
  &.dot-YELLOW     { background: #E6A23C; }
  &.dot-ORANGE     { background: #e67e22; }
  &.dot-RED        { background: #F56C6C; animation: blink 1s infinite; }
}
@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}
.traffic-store { font-size: 13px; font-weight: 600; color: #303133; }
.traffic-rate  { font-size: 12px; color: #606266; }

/* ─ 执行卡网格 ─ */
.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 14px;
}

/* ─ 执行卡 ─ */
.exec-card {
  background: #fff;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,.08);
  border-left: 5px solid #ddd;
  &.light-GREEN_PLUS { border-left-color: #52c41a; }
  &.light-GREEN      { border-left-color: #67C23A; }
  &.light-YELLOW     { border-left-color: #E6A23C; }
  &.light-ORANGE     { border-left-color: #e67e22; }
  &.light-RED        { border-left-color: #F56C6C; }
}

/* ─ 卡片头 ─ */
.ec-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}
.ec-store { font-size: 15px; font-weight: 700; color: #1a1a2e; }
.ec-area  { font-size: 11px; color: #909399; margin-top: 2px; }
.ec-right { display: flex; flex-direction: column; align-items: flex-end; gap: 4px; }
.traffic-signal {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  &.signal-GREEN_PLUS { background: #f0f9eb; color: #52c41a; }
  &.signal-GREEN      { background: #f0f9eb; color: #67C23A; }
  &.signal-YELLOW     { background: #FDF6EC; color: #E6A23C; }
  &.signal-ORANGE     { background: #FFF3E0; color: #e67e22; }
  &.signal-RED        { background: #FEF0F0; color: #F56C6C; }
}
.sig-dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  background: currentColor;
}
.ec-daytype {
  font-size: 11px;
  background: #FFF3CD;
  color: #856404;
  padding: 1px 6px;
  border-radius: 4px;
}

/* ─ 今日核心指标 ─ */
.today-metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 6px;
  background: #f8f9fa;
  border-radius: 6px;
  padding: 10px 8px;
  margin-bottom: 10px;
  text-align: center;
}
.tm-col { }
.tm-label { font-size: 10px; color: #909399; margin-bottom: 2px; }
.tm-val {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  &.primary { color: #409EFF; }
  &.big { font-size: 16px; }
}

/* ─ 今日进度条 ─ */
.today-progress { margin-bottom: 10px; }
.tp-labels {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: #909399;
  margin-bottom: 3px;
}
.tp-time-label { font-size: 10px; color: #606266; }
.tp-track {
  position: relative;
  height: 12px;
  background: #f0f0f0;
  border-radius: 6px;
  overflow: visible;
}
.tp-actual {
  height: 100%;
  border-radius: 6px;
  transition: width .6s ease;
  min-width: 4px;
}
.tp-time-line {
  position: absolute;
  top: -3px; bottom: -3px;
  width: 2px;
  background: #606266;
  border-radius: 1px;
  z-index: 2;
  transform: translateX(-50%);
}

/* ─ 环比 & MTD ─ */
.compare-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  border-top: 1px dashed #eee;
  border-bottom: 1px dashed #eee;
  margin-bottom: 10px;
}
.cmp-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}
.cmp-label { font-size: 10px; color: #909399; }
.cmp-val   { font-size: 12px; font-weight: 600; color: #303133; }
.cmp-divider { width: 1px; height: 30px; background: #eee; }

/* ─ 时段柱图 ─ */
.hc-title {
  font-size: 11px;
  color: #909399;
  margin-bottom: 4px;
}
.hour-chart { height: 60px; }

/* ─ 通用 ─ */
.success { color: #67C23A; }
.warning { color: #E6A23C; }
.danger  { color: #F56C6C; }
</style>
