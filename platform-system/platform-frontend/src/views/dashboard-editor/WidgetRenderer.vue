<template>
  <div class="widget-renderer" :style="containerStyle">
    <!-- KPI 卡片 -->
    <template v-if="widget.type === 'kpi-card'">
      <div class="kpi-card">
        <div class="kpi-header">
          <span class="kpi-title">{{ widget.title }}</span>
          <div class="kpi-icon-wrap" :style="`background:${widget.color || '#667eea'}`">
            <el-icon><TrendCharts /></el-icon>
          </div>
        </div>
        <div class="kpi-value">{{ widget.value || '¥128,450' }}</div>
        <div class="kpi-sub" :class="(widget.subtitle || '').includes('↑') ? 'up' : 'down'">
          {{ widget.subtitle || '较上月 ↑8.3%' }}
        </div>
        <div class="kpi-bar"><div class="kpi-bar-fill" :style="`width:70%;background:${widget.color||'#667eea'}`"></div></div>
      </div>
    </template>

    <!-- 统计卡片 -->
    <template v-else-if="widget.type === 'stat-card'">
      <div class="stat-card-widget">
        <div class="sc-icon" :style="`background:${widget.color || '#4facfe'}`">
          <el-icon><DataAnalysis /></el-icon>
        </div>
        <div class="sc-body">
          <div class="sc-value">{{ widget.value || '3,842' }}</div>
          <div class="sc-title">{{ widget.title }}</div>
          <div class="sc-sub">{{ widget.subtitle || '今日新增 +128' }}</div>
        </div>
      </div>
    </template>

    <!-- 进度卡片 -->
    <template v-else-if="widget.type === 'progress-card'">
      <div class="progress-card-widget">
        <div class="pc-header">
          <span class="pc-title">{{ widget.title }}</span>
          <span class="pc-value">{{ widget.value || '78%' }}</span>
        </div>
        <el-progress
          :percentage="parseInt((widget.value || '78').replace('%','')) || 78"
          :stroke-width="10"
          :color="widget.color || '#43e97b'"
          :show-text="false"
        />
        <div class="pc-sub">{{ widget.subtitle || '目标达成率' }}</div>
      </div>
    </template>

    <!-- 对比卡片 -->
    <template v-else-if="widget.type === 'compare-card'">
      <div class="compare-card-widget">
        <div class="cc-title">{{ widget.title }}</div>
        <div class="cc-value" :class="(widget.value || '').includes('+') ? 'up' : 'down'">
          {{ widget.value || '+12.5%' }}
        </div>
        <div class="cc-bars">
          <div class="cc-bar-item">
            <span>本期</span>
            <div class="cc-bar"><div class="cc-fill" :style="`width:72%;background:${widget.color||'#667eea'}`"></div></div>
            <span>72</span>
          </div>
          <div class="cc-bar-item">
            <span>上期</span>
            <div class="cc-bar"><div class="cc-fill" style="width:55%;background:#e8eaf0"></div></div>
            <span>55</span>
          </div>
        </div>
      </div>
    </template>

    <!-- 柱状图 -->
    <template v-else-if="widget.type === 'bar-chart'">
      <div class="chart-widget">
        <div class="chart-header">
          <span class="chart-title">{{ widget.title }}</span>
          <span v-if="widget.importedData" class="imported-badge">
            <el-icon style="font-size:10px"><Document /></el-icon>
            {{ widget.importedData.fileName }}
          </span>
          <span v-else class="chart-legend"><span class="legend-dot" :style="`background:${widget.color||'#667eea'}`"></span>实际值</span>
        </div>
        <div class="bar-chart-area">
          <div v-for="(item, i) in activeBarData" :key="i" class="bar-col">
            <div class="bar-wrap">
              <div
                class="bar-fill"
                :style="`height:${item.pct}%;background:${widget.color||'#667eea'};opacity:${Math.min(0.6 + i*0.04, 1)}`"
              ></div>
            </div>
            <span class="bar-label">{{ item.label }}</span>
          </div>
        </div>
      </div>
    </template>

    <!-- 折线图 -->
    <template v-else-if="widget.type === 'line-chart'">
      <div class="chart-widget">
        <div class="chart-header">
          <span class="chart-title">{{ widget.title }}</span>
          <span v-if="widget.importedData" class="imported-badge">
            <el-icon style="font-size:10px"><Document /></el-icon>
            {{ widget.importedData.fileName }}
          </span>
        </div>
        <div class="line-chart-area">
          <svg width="100%" height="100%" viewBox="0 0 360 160" preserveAspectRatio="none">
            <defs>
              <linearGradient :id="`lineGrad-${widget.id}`" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" :stop-color="widget.color||'#f093fb'" stop-opacity="0.4"/>
                <stop offset="100%" :stop-color="widget.color||'#f093fb'" stop-opacity="0"/>
              </linearGradient>
            </defs>
            <path :d="activeAreaPath" :fill="`url(#lineGrad-${widget.id})`" />
            <path :d="activeLinePath" :stroke="widget.color||'#f093fb'" stroke-width="2.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
            <circle v-for="(pt, i) in activeLinePoints" :key="i" :cx="pt.x" :cy="pt.y" r="3.5" :fill="widget.color||'#f093fb'" fill-opacity="0.9"/>
          </svg>
        </div>
        <div class="line-labels">
          <span v-for="(l, i) in activeLineLabels" :key="i">{{ l }}</span>
        </div>
      </div>
    </template>

    <!-- 饼图 -->
    <template v-else-if="widget.type === 'pie-chart'">
      <div class="chart-widget">
        <div class="chart-header">
          <span class="chart-title">{{ widget.title }}</span>
          <span v-if="widget.importedData" class="imported-badge">
            <el-icon style="font-size:10px"><Document /></el-icon>
            {{ widget.importedData.fileName }}
          </span>
        </div>
        <div class="pie-chart-area">
          <svg width="130" height="130" viewBox="0 0 130 130">
            <template v-if="widget.importedData">
              <circle
                v-for="(seg, i) in activePieSegments" :key="i"
                cx="65" cy="65" r="50"
                fill="transparent"
                :stroke="seg.color"
                stroke-width="30"
                :stroke-dasharray="`${seg.dashLen} ${314 - seg.dashLen}`"
                :stroke-dashoffset="-seg.offset"
                transform="rotate(-90 65 65)"
              />
            </template>
            <template v-else>
              <circle cx="65" cy="65" r="50" fill="transparent" :stroke="widget.color||'#4facfe'" stroke-width="30" stroke-dasharray="188 126" stroke-dashoffset="0" transform="rotate(-90 65 65)" />
              <circle cx="65" cy="65" r="50" fill="transparent" stroke="#43e97b" stroke-width="30" stroke-dasharray="95 219" stroke-dashoffset="-188" transform="rotate(-90 65 65)" />
              <circle cx="65" cy="65" r="50" fill="transparent" stroke="#fa8231" stroke-width="30" stroke-dasharray="32 282" stroke-dashoffset="-283" transform="rotate(-90 65 65)" />
            </template>
            <text x="65" y="62" text-anchor="middle" fill="#1a1a2e" font-size="14" font-weight="700">
              {{ activePieSegments.length > 0 ? activePieSegments.length + '项' : '60%' }}
            </text>
            <text x="65" y="76" text-anchor="middle" fill="#999" font-size="10">
              {{ widget.importedData ? '导入数据' : '主项' }}
            </text>
          </svg>
          <div class="pie-legend">
            <template v-if="widget.importedData">
              <div v-for="(seg, i) in activePieSegments.slice(0, 6)" :key="i" class="pie-leg-item">
                <span class="pie-dot" :style="`background:${seg.color}`"></span>
                {{ seg.name }}
              </div>
            </template>
            <template v-else>
              <div class="pie-leg-item"><span class="pie-dot" :style="`background:${widget.color||'#4facfe'}`"></span>主类 60%</div>
              <div class="pie-leg-item"><span class="pie-dot" style="background:#43e97b"></span>次类 30%</div>
              <div class="pie-leg-item"><span class="pie-dot" style="background:#fa8231"></span>其他 10%</div>
            </template>
          </div>
        </div>
      </div>
    </template>

    <!-- 数据表格 -->
    <template v-else-if="widget.type === 'data-table'">
      <div class="table-widget">
        <div class="chart-header">
          <span class="chart-title">{{ widget.title }}</span>
          <span v-if="widget.importedData" class="imported-badge">
            <el-icon style="font-size:10px"><Document /></el-icon>
            {{ widget.importedData.rows.length }} 行
          </span>
        </div>
        <table class="mini-table">
          <thead>
            <tr>
              <template v-if="widget.importedData">
                <th v-for="h in widget.importedData.headers.slice(0, 5)" :key="h">{{ h }}</th>
              </template>
              <template v-else>
                <th>名称</th><th>数量</th><th>金额</th><th>状态</th>
              </template>
            </tr>
          </thead>
          <tbody>
            <template v-if="widget.importedData">
              <tr v-for="(row, ri) in widget.importedData.rows.slice(0, 8)" :key="ri">
                <td v-for="(cell, ci) in row.slice(0, 5)" :key="ci">{{ cell }}</td>
              </tr>
            </template>
            <template v-else>
              <tr v-for="row in tableData" :key="row.name">
                <td>{{ row.name }}</td>
                <td>{{ row.qty }}</td>
                <td>{{ row.amount }}</td>
                <td><span class="status-tag" :class="row.status">{{ row.label }}</span></td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>
    </template>

    <!-- 排行榜 -->
    <template v-else-if="widget.type === 'rank-list'">
      <div class="rank-widget">
        <div class="chart-header"><span class="chart-title">{{ widget.title }}</span></div>
        <div class="rank-list">
          <div v-for="(item, i) in rankData" :key="i" class="rank-item">
            <span class="rank-no" :class="i < 3 ? `top${i+1}` : ''">{{ i + 1 }}</span>
            <span class="rank-name">{{ item.name }}</span>
            <div class="rank-bar-wrap">
              <div class="rank-bar-fill" :style="`width:${item.pct}%;background:${widget.color||'#667eea'}`"></div>
            </div>
            <span class="rank-val">{{ item.val }}</span>
          </div>
        </div>
      </div>
    </template>

    <!-- 预警列表 -->
    <template v-else-if="widget.type === 'alert-list'">
      <div class="alert-widget">
        <div class="chart-header"><span class="chart-title">{{ widget.title }}</span></div>
        <div class="alert-items">
          <div v-for="(a, i) in alertData" :key="i" class="alert-row" :class="`alert-${a.level}`">
            <el-icon><Warning /></el-icon>
            <span class="alert-text">{{ a.text }}</span>
            <span class="alert-time">{{ a.time }}</span>
          </div>
        </div>
      </div>
    </template>

    <!-- 标题块 -->
    <template v-else-if="widget.type === 'title-block'">
      <div class="title-block">
        <div class="title-bar" :style="`background:${widget.color||'#667eea'}`"></div>
        <span>{{ widget.title }}</span>
      </div>
    </template>

    <!-- 分隔线 -->
    <template v-else-if="widget.type === 'divider-line'">
      <div class="divider-widget">
        <div class="divider-line" :style="`background:${widget.color||'#e8eaf0'}`"></div>
      </div>
    </template>

    <!-- 时钟 -->
    <template v-else-if="widget.type === 'clock-widget'">
      <div class="clock-widget">
        <div class="clock-time">{{ currentTime }}</div>
        <div class="clock-date">{{ currentDate }}</div>
      </div>
    </template>

    <!-- 默认占位 -->
    <template v-else>
      <div class="default-widget">
        <el-icon style="font-size:28px;opacity:0.3"><Grid /></el-icon>
        <span>{{ widget.title }}</span>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { Document } from '@element-plus/icons-vue'

const props = defineProps<{
  widget: any
  preview: boolean
}>()

const containerStyle = computed(() => ({
  width: '100%',
  height: '100%',
  background: props.widget.gradient || props.widget.bgColor || '#fff',
  borderRadius: props.widget.borderRadius + 'px' || '12px',
  overflow: 'hidden'
}))

const pieColors = ['#667eea', '#f093fb', '#4facfe', '#43e97b', '#fa8231', '#f5576c', '#00f2fe', '#38f9d7']

// ─── Active bar data (imported or default) ───────────────────────────────────
const activeBarData = computed(() => {
  if (props.widget.importedData) {
    const { labels, values } = props.widget.importedData
    const maxV = Math.max(...values, 1)
    return (labels as string[]).slice(0, 12).map((label: string, i: number) => ({
      label: String(label).slice(0, 6),
      pct: Math.round(((values as number[])[i] / maxV) * 100)
    }))
  }
  return [
    { label: '1月', pct: 55 }, { label: '2月', pct: 72 }, { label: '3月', pct: 48 },
    { label: '4月', pct: 90 }, { label: '5月', pct: 63 }, { label: '6月', pct: 78 },
    { label: '7月', pct: 85 }
  ]
})

// ─── Active line data ─────────────────────────────────────────────────────────
const activeLineLabels = computed(() => {
  if (props.widget.importedData) {
    return (props.widget.importedData.labels as string[]).slice(0, 6).map((l: string) => String(l).slice(0, 4))
  }
  return ['1月', '2月', '3月', '4月', '5月', '6月']
})
const activeLineRaw = computed<number[]>(() => {
  if (props.widget.importedData) {
    return (props.widget.importedData.values as number[]).slice(0, 6)
  }
  return [45, 62, 38, 75, 55, 88]
})
const activeLinePoints = computed(() => {
  const vals = activeLineRaw.value
  const maxV = Math.max(...vals, 1)
  const count = vals.length
  return vals.map((v, i) => ({
    x: 10 + i * (340 / Math.max(count - 1, 1)),
    y: 155 - (v / maxV) * 130
  }))
})
const activeLinePath = computed(() =>
  activeLinePoints.value.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ')
)
const activeAreaPath = computed(() => {
  const pts = activeLinePoints.value
  if (pts.length === 0) return ''
  return pts.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ') +
    ` L ${pts[pts.length - 1].x} 160 L ${pts[0].x} 160 Z`
})

// ─── Active pie segments ──────────────────────────────────────────────────────
const activePieSegments = computed(() => {
  const circumference = 314
  if (props.widget.importedData) {
    const series: { name: string; value: number }[] = props.widget.importedData.pieSeries.slice(0, 8)
    const total = series.reduce((s: number, p: { value: number }) => s + p.value, 0) || 1
    let offset = 0
    return series.map((p: { name: string; value: number }, i: number) => {
      const dashLen = (p.value / total) * circumference
      const seg = { dashLen, offset, name: p.name, color: pieColors[i % pieColors.length] }
      offset += dashLen
      return seg
    })
  }
  return []
})

// 表格数据
const tableData = [
  { name: '无线耳机Pro', qty: 128, amount: '¥64,000', status: 'normal', label: '正常' },
  { name: '蓝牙音箱X1', qty: 56, amount: '¥28,000', status: 'warning', label: '预警' },
  { name: '智能手表V3', qty: 200, amount: '¥160,000', status: 'normal', label: '正常' },
  { name: '平板支架Pro', qty: 12, amount: '¥3,600', status: 'danger', label: '紧缺' },
  { name: '充电宝Ultra', qty: 88, amount: '¥35,200', status: 'normal', label: '正常' }
]

// 排行榜数据
const rankData = [
  { name: '华北区', val: '¥128万', pct: 100 },
  { name: '华东区', val: '¥96万', pct: 75 },
  { name: '华南区', val: '¥85万', pct: 66 },
  { name: '西南区', val: '¥72万', pct: 56 },
  { name: '东北区', val: '¥58万', pct: 45 }
]

// 预警数据
const alertData = [
  { level: 'high', text: '无线耳机库存不足(剩12件)', time: '2分钟前' },
  { level: 'mid', text: '批次BATCH-001即将到期', time: '1小时前' },
  { level: 'high', text: '采购单数量异常，差异5件', time: '3小时前' },
  { level: 'low', text: '系统备份将在今晚执行', time: '5小时前' }
]

// 时钟
const currentTime = ref('')
const currentDate = ref('')
let timer: any = null
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toTimeString().slice(0, 8)
  currentDate.value = now.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
}
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
})
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.widget-renderer { width: 100%; height: 100%; box-sizing: border-box; }

/* KPI 卡片 */
.kpi-card { padding: 12px 14px; height: 100%; display: flex; flex-direction: column; justify-content: space-between; }
.kpi-header { display: flex; justify-content: space-between; align-items: flex-start; }
.kpi-title { font-size: 12px; color: #888; font-weight: 500; }
.kpi-icon-wrap { width: 30px; height: 30px; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 14px; }
.kpi-value { font-size: 22px; font-weight: 700; color: #1a1a2e; margin: 4px 0; }
.kpi-sub { font-size: 11px; }
.kpi-sub.up { color: #52c41a; }
.kpi-sub.down { color: #ff4d4f; }
.kpi-bar { height: 3px; background: #f0f0f0; border-radius: 2px; margin-top: 4px; }
.kpi-bar-fill { height: 100%; border-radius: 2px; transition: width 0.3s; }

/* 统计卡片 */
.stat-card-widget { padding: 12px 14px; height: 100%; display: flex; align-items: center; gap: 12px; }
.sc-icon { width: 44px; height: 44px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 20px; color: #fff; flex-shrink: 0; }
.sc-value { font-size: 20px; font-weight: 700; color: #1a1a2e; }
.sc-title { font-size: 11px; color: #888; }
.sc-sub { font-size: 11px; color: #52c41a; margin-top: 2px; }

/* 进度卡片 */
.progress-card-widget { padding: 14px 16px; height: 100%; display: flex; flex-direction: column; justify-content: center; gap: 8px; }
.pc-header { display: flex; justify-content: space-between; }
.pc-title { font-size: 12px; color: #888; }
.pc-value { font-size: 18px; font-weight: 700; color: #1a1a2e; }
.pc-sub { font-size: 11px; color: #aaa; }

/* 对比卡片 */
.compare-card-widget { padding: 12px 14px; height: 100%; }
.cc-title { font-size: 12px; color: #888; }
.cc-value { font-size: 20px; font-weight: 700; margin: 4px 0 8px; }
.cc-value.up { color: #52c41a; }
.cc-value.down { color: #ff4d4f; }
.cc-bar-item { display: flex; align-items: center; gap: 6px; margin-bottom: 4px; font-size: 11px; color: #888; }
.cc-bar { flex: 1; height: 8px; background: #f5f5f5; border-radius: 4px; overflow: hidden; }
.cc-fill { height: 100%; border-radius: 4px; transition: width 0.5s; }

/* 图表公用 */
.chart-widget { padding: 10px 12px; height: 100%; display: flex; flex-direction: column; }
.chart-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.chart-title { font-size: 12px; font-weight: 600; color: #555; }
.chart-legend { font-size: 11px; color: #aaa; display: flex; align-items: center; gap: 4px; }
.legend-dot { width: 8px; height: 8px; border-radius: 50%; }
.imported-badge { font-size: 10px; color: #667eea; display: flex; align-items: center; gap: 2px; background: #f0f4ff; padding: 1px 5px; border-radius: 4px; max-width: 100px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* 柱状图 */
.bar-chart-area { flex: 1; display: flex; align-items: flex-end; gap: 4px; padding-top: 8px; }
.bar-col { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 3px; height: 100%; }
.bar-wrap { flex: 1; width: 100%; display: flex; align-items: flex-end; }
.bar-fill { width: 100%; border-radius: 3px 3px 0 0; transition: height 0.5s; min-height: 4px; }
.bar-label { font-size: 10px; color: #aaa; }

/* 折线图 */
.line-chart-area { flex: 1; }
.line-labels { display: flex; justify-content: space-between; padding: 0 5px; }
.line-labels span { font-size: 10px; color: #aaa; }

/* 饼图 */
.pie-chart-area { flex: 1; display: flex; align-items: center; gap: 12px; }
.pie-legend { display: flex; flex-direction: column; gap: 6px; }
.pie-leg-item { display: flex; align-items: center; gap: 6px; font-size: 11px; color: #555; }
.pie-dot { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }

/* 表格 */
.table-widget { padding: 10px 12px; height: 100%; display: flex; flex-direction: column; }
.mini-table { width: 100%; border-collapse: collapse; font-size: 11px; }
.mini-table th { padding: 5px 6px; background: #f8f9ff; color: #888; font-weight: 600; text-align: left; border-bottom: 1px solid #eee; }
.mini-table td { padding: 5px 6px; color: #555; border-bottom: 1px solid #f5f5f5; }
.status-tag { padding: 1px 6px; border-radius: 4px; font-size: 10px; }
.status-tag.normal { background: #f6ffed; color: #52c41a; }
.status-tag.warning { background: #fff7e6; color: #fa8c16; }
.status-tag.danger { background: #fff1f0; color: #ff4d4f; }

/* 排行榜 */
.rank-widget { padding: 10px 12px; height: 100%; display: flex; flex-direction: column; }
.rank-list { flex: 1; display: flex; flex-direction: column; gap: 6px; overflow: hidden; }
.rank-item { display: flex; align-items: center; gap: 6px; font-size: 11px; }
.rank-no { width: 18px; height: 18px; border-radius: 4px; background: #f0f0f0; color: #888; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 11px; flex-shrink: 0; }
.rank-no.top1 { background: #ffd700; color: #fff; }
.rank-no.top2 { background: #c0c0c0; color: #fff; }
.rank-no.top3 { background: #cd7f32; color: #fff; }
.rank-name { width: 50px; color: #555; }
.rank-bar-wrap { flex: 1; height: 6px; background: #f0f0f0; border-radius: 3px; overflow: hidden; }
.rank-bar-fill { height: 100%; border-radius: 3px; transition: width 0.5s; }
.rank-val { width: 36px; text-align: right; color: #888; }

/* 预警列表 */
.alert-widget { padding: 10px 12px; height: 100%; display: flex; flex-direction: column; }
.alert-items { flex: 1; display: flex; flex-direction: column; gap: 4px; overflow: hidden; }
.alert-row { display: flex; align-items: center; gap: 6px; padding: 5px 8px; border-radius: 6px; font-size: 11px; }
.alert-row.alert-high { background: #fff1f0; color: #ff4d4f; }
.alert-row.alert-mid  { background: #fff7e6; color: #fa8c16; }
.alert-row.alert-low  { background: #e6f4ff; color: #1677ff; }
.alert-text { flex: 1; }
.alert-time { color: #aaa; white-space: nowrap; }

/* 标题块 */
.title-block { height: 100%; display: flex; align-items: center; gap: 10px; padding: 0 12px; font-size: 16px; font-weight: 700; color: #1a1a2e; }
.title-bar { width: 4px; height: 20px; border-radius: 2px; flex-shrink: 0; }

/* 分隔线 */
.divider-widget { height: 100%; display: flex; align-items: center; padding: 0 8px; }
.divider-line { width: 100%; height: 1px; }

/* 时钟 */
.clock-widget { height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.clock-time { font-size: 28px; font-weight: 700; color: #1a1a2e; letter-spacing: 2px; font-variant-numeric: tabular-nums; }
.clock-date { font-size: 11px; color: #888; margin-top: 4px; }

/* 默认 */
.default-widget { height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 6px; color: #aaa; font-size: 12px; }
</style>
