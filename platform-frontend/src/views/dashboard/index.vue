<template>
  <div class="dashboard-page">
    <!-- 顶部标题栏 -->
    <div class="db-header">
      <div class="db-header-left">
        <div class="db-logo-pulse"></div>
        <h1 class="db-title">供应链数据中心 · 实时监控大屏</h1>
      </div>
      <div class="db-header-center">
        <div class="db-time">{{ currentTime }}</div>
        <div class="db-date">{{ currentDate }}</div>
      </div>
      <div class="db-header-right">
        <span class="db-status">
          <span class="pulse-dot"></span>实时数据
        </span>
        <button class="db-finance-btn" @click="openFinanceReport">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
            <path d="M3 3h18v18H3V3z"/><polyline points="9,17 9,10"/><polyline points="12,17 12,7"/><polyline points="15,17 15,13"/>
          </svg>
          财务经营大屏
        </button>
        <button class="db-procurement-btn" @click="openProcurementBudget">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
            <path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/><path d="M16 10a4 4 0 01-8 0"/>
          </svg>
          采购预算
        </button>
        <button class="db-back-btn" @click="$router.push('/home')">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
            <line x1="19" y1="12" x2="5" y2="12"/><polyline points="12,19 5,12 12,5"/>
          </svg>
          返回首页
        </button>
      </div>
    </div>

    <!-- 主内容区：三列布局 -->
    <div class="db-body">
      <!-- 左列 -->
      <div class="db-col db-col-left">
        <!-- 采购概览 -->
        <div class="db-card">
          <div class="db-card-title">
            <span class="db-card-dot" style="background:#ff7043"></span>采购概览
          </div>
          <div class="db-metrics-row">
            <div class="db-metric" v-for="m in purchaseMetrics" :key="m.label">
              <div class="db-metric-val" :style="{color: m.color}">{{ m.value }}</div>
              <div class="db-metric-label">{{ m.label }}</div>
            </div>
          </div>
          <div class="db-bar-list">
            <div class="db-bar-item" v-for="s in supplierBars" :key="s.name">
              <div class="db-bar-name">{{ s.name }}</div>
              <div class="db-bar-track">
                <div class="db-bar-fill" :style="{ width: s.pct + '%', background: s.color }"></div>
              </div>
              <div class="db-bar-val">{{ s.val }}</div>
            </div>
          </div>
        </div>

        <!-- 库存状态 -->
        <div class="db-card">
          <div class="db-card-title">
            <span class="db-card-dot" style="background:#36d1dc"></span>库存状态
          </div>
          <div class="db-ring-row">
            <div class="db-ring-wrap" v-for="r in stockRings" :key="r.label">
              <svg viewBox="0 0 64 64" width="64" height="64">
                <circle cx="32" cy="32" r="26" fill="none" stroke="rgba(255,255,255,0.06)" stroke-width="8"/>
                <circle cx="32" cy="32" r="26" fill="none" :stroke="r.color" stroke-width="8"
                  stroke-linecap="round"
                  :stroke-dasharray="`${r.pct * 1.634} 163.4`"
                  stroke-dashoffset="40.85"
                  transform="rotate(-90 32 32)"
                />
                <text x="32" y="36" text-anchor="middle" font-size="12" font-weight="700" :fill="r.color">{{ r.pct }}%</text>
              </svg>
              <div class="db-ring-label">{{ r.label }}</div>
              <div class="db-ring-val">{{ r.val }}</div>
            </div>
          </div>
        </div>

        <!-- 预警信息 -->
        <div class="db-card db-card-alert">
          <div class="db-card-title">
            <span class="db-card-dot" style="background:#f56c6c"></span>预警信息
            <span class="db-badge">{{ alerts.length }}</span>
          </div>
          <div class="db-alert-list">
            <div class="db-alert-item" v-for="a in alerts" :key="a.id" :class="`alert-${a.level}`">
              <div class="db-alert-bar"></div>
              <div class="db-alert-content">
                <div class="db-alert-title">{{ a.title }}</div>
                <div class="db-alert-time">{{ a.time }}</div>
              </div>
              <div class="db-alert-tag">{{ a.tag }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中列：核心指标 + 趋势图 -->
      <div class="db-col db-col-center">
        <!-- 核心 KPI -->
        <div class="db-kpi-grid">
          <div class="db-kpi-card" v-for="k in kpiCards" :key="k.key" :style="{'--kc': k.color}">
            <div class="db-kpi-icon" :style="{ background: k.color + '22' }">
              <span v-html="k.svg"></span>
            </div>
            <div class="db-kpi-body">
              <div class="db-kpi-val">{{ k.value }}</div>
              <div class="db-kpi-label">{{ k.label }}</div>
            </div>
            <div class="db-kpi-change" :class="k.up ? 'up' : 'down'">{{ k.change }}</div>
            <div class="db-kpi-glow"></div>
          </div>
        </div>

        <!-- 销售趋势 SVG图 -->
        <div class="db-card db-trend-card">
          <div class="db-card-title">
            <span class="db-card-dot" style="background:#5b86e5"></span>近30天销售趋势
            <span class="db-trend-legend">
              <span class="tl-dot" style="background:#36d1dc"></span>销售额
              <span class="tl-dot" style="background:#7b61ff"></span>订单量
            </span>
          </div>
          <div class="db-trend-chart">
            <svg viewBox="0 0 600 140" preserveAspectRatio="none" width="100%" height="140">
              <defs>
                <linearGradient id="grad-sale" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stop-color="#36d1dc" stop-opacity="0.35"/>
                  <stop offset="100%" stop-color="#36d1dc" stop-opacity="0"/>
                </linearGradient>
                <linearGradient id="grad-order" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stop-color="#7b61ff" stop-opacity="0.25"/>
                  <stop offset="100%" stop-color="#7b61ff" stop-opacity="0"/>
                </linearGradient>
              </defs>
              <!-- 网格线 -->
              <line v-for="y in [28,56,84,112]" :key="y" x1="0" :y1="y" x2="600" :y2="y" stroke="rgba(255,255,255,0.04)" stroke-width="1"/>
              <!-- 销售额区域 -->
              <polygon :points="trendSaleArea" fill="url(#grad-sale)"/>
              <polyline :points="trendSaleLine" fill="none" stroke="#36d1dc" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <!-- 订单量区域 -->
              <polygon :points="trendOrderArea" fill="url(#grad-order)"/>
              <polyline :points="trendOrderLine" fill="none" stroke="#7b61ff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <div class="db-trend-labels">
              <span v-for="l in trendLabels" :key="l">{{ l }}</span>
            </div>
          </div>
        </div>

        <!-- 订单来源分布 -->
        <div class="db-card">
          <div class="db-card-title">
            <span class="db-card-dot" style="background:#7b61ff"></span>订单来源分布
          </div>
          <div class="db-source-list">
            <div class="db-source-item" v-for="s in orderSources" :key="s.name">
              <div class="db-source-info">
                <div class="db-source-dot" :style="{ background: s.color }"></div>
                <span>{{ s.name }}</span>
              </div>
              <div class="db-source-bar-wrap">
                <div class="db-source-bar" :style="{ width: s.pct + '%', background: s.color }"></div>
              </div>
              <div class="db-source-nums">
                <span :style="{ color: s.color }">{{ s.pct }}%</span>
                <span>{{ s.count }}单</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右列 -->
      <div class="db-col db-col-right">
        <!-- 生产效率 -->
        <div class="db-card">
          <div class="db-card-title">
            <span class="db-card-dot" style="background:#ffc107"></span>生产效率
          </div>
          <div class="db-metrics-row">
            <div class="db-metric" v-for="m in productionMetrics" :key="m.label">
              <div class="db-metric-val" :style="{color: m.color}">{{ m.value }}</div>
              <div class="db-metric-label">{{ m.label }}</div>
            </div>
          </div>
          <div class="db-progress-list">
            <div class="db-progress-item" v-for="p in productionProgress" :key="p.name">
              <div class="db-progress-header">
                <span>{{ p.name }}</span>
                <span :style="{ color: p.color }">{{ p.pct }}%</span>
              </div>
              <div class="db-progress-track">
                <div class="db-progress-fill" :style="{ width: p.pct + '%', background: p.color }"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- 物流状态 -->
        <div class="db-card">
          <div class="db-card-title">
            <span class="db-card-dot" style="background:#4caf50"></span>物流发货状态
          </div>
          <div class="db-logistics-grid">
            <div class="db-logist-item" v-for="l in logisticsStatus" :key="l.label">
              <div class="db-logist-num" :style="{ color: l.color }">{{ l.num }}</div>
              <div class="db-logist-label">{{ l.label }}</div>
              <div class="db-logist-change" :class="l.up ? 'up' : 'down'">{{ l.change }}</div>
            </div>
          </div>
          <div class="db-carrier-list">
            <div class="db-carrier-item" v-for="c in carriers" :key="c.name">
              <span class="db-carrier-name">{{ c.name }}</span>
              <div class="db-carrier-bar-wrap">
                <div class="db-carrier-bar" :style="{ width: c.pct + '%' }"></div>
              </div>
              <span class="db-carrier-pct">{{ c.pct }}%</span>
            </div>
          </div>
        </div>

        <!-- 质量合格率 -->
        <div class="db-card">
          <div class="db-card-title">
            <span class="db-card-dot" style="background:#e91e63"></span>质量合格率
          </div>
          <div class="db-quality-grid">
            <div class="db-quality-item" v-for="q in qualityItems" :key="q.name">
              <div class="db-quality-circle">
                <svg viewBox="0 0 60 60" width="60" height="60">
                  <circle cx="30" cy="30" r="24" fill="none" stroke="rgba(255,255,255,0.06)" stroke-width="6"/>
                  <circle cx="30" cy="30" r="24" fill="none" :stroke="q.color" stroke-width="6"
                    stroke-linecap="round"
                    :stroke-dasharray="`${q.rate * 1.508} 150.8`"
                    stroke-dashoffset="37.7"
                    transform="rotate(-90 30 30)"
                  />
                  <text x="30" y="34" text-anchor="middle" font-size="11" font-weight="700" :fill="q.color">{{ q.rate }}%</text>
                </svg>
              </div>
              <div class="db-quality-name">{{ q.name }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const currentTime = ref('')
const currentDate = ref('')

let timer: ReturnType<typeof setInterval>
let dataTimer: ReturnType<typeof setInterval>

function updateTime() {
  const now = new Date()
  const h = String(now.getHours()).padStart(2, '0')
  const m = String(now.getMinutes()).padStart(2, '0')
  const s = String(now.getSeconds()).padStart(2, '0')
  currentTime.value = `${h}:${m}:${s}`
  const days = ['周日','周一','周二','周三','周四','周五','周六']
  currentDate.value = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,'0')}-${String(now.getDate()).padStart(2,'0')} ${days[now.getDay()]}`
}

// 后端数据
const dashData = ref<any>(null)

async function loadDashData() {
  try {
    const res = await axios.get('/api/dashboard/overview')
    if (res.data.code === 200) {
      dashData.value = res.data.data
    }
  } catch (e) {
    // 加载失败时使用静态数据
  }
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  loadDashData()
  dataTimer = setInterval(loadDashData, 60000) // 每分钟刷新
})
onUnmounted(() => { clearInterval(timer); clearInterval(dataTimer) })

// ===== KPI卡片（动态 + 静态降级）=====
const kpiCards = computed(() => {
  const s = dashData.value
  const salesAmt = s?.sales?.totalAmountThisMonth || 0
  const mallAmt = s?.mall?.todayOrders || 0
  const stockQty = s?.stock?.totalQuantity || 0
  const pendingShip = s?.mall?.pendingShip || 0
  const monthOrders = (s?.sales?.totalOrdersThisMonth || 0) + (s?.mall?.monthOrders || 0)
  const fmtWan = (v: number) => v > 10000 ? `¥${(v/10000).toFixed(1)}万` : `¥${v.toFixed(0)}`
  return [
    { key: 'revenue', label: '本月销售额', value: fmtWan(Number(salesAmt)), change: '实时数据', up: true, color: '#36d1dc',
      svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6"/></svg>' },
    { key: 'orders', label: '本月订单数', value: monthOrders.toLocaleString(), change: '实时数据', up: true, color: '#7b61ff',
      svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14,2 14,8 20,8"/></svg>' },
    { key: 'stock', label: '库存总量', value: stockQty.toLocaleString(), change: `预警${s?.stock?.alertCount || 0}件`, up: true, color: '#ffc107',
      svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/></svg>' },
    { key: 'pendingShip', label: '商城待发货', value: String(pendingShip), change: '待处理', up: pendingShip === 0, color: pendingShip > 0 ? '#f56c6c' : '#4caf50',
      svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><rect x="1" y="3" width="15" height="13"/><polygon points="16,8 20,8 23,11 23,16 16,16 16,8"/><circle cx="5.5" cy="18.5" r="2.5"/><circle cx="18.5" cy="18.5" r="2.5"/></svg>' },
  ]
})

// ===== 采购指标（动态）=====
const purchaseMetrics = computed(() => {
  const p = dashData.value?.purchase
  const fmtWan = (v: number) => v > 10000 ? `¥${(v/10000).toFixed(1)}万` : `¥${v.toFixed(0)}`
  return [
    { label: '本月采购额', value: p ? fmtWan(Number(p.totalAmountThisMonth)) : '加载中', color: '#ff7043' },
    { label: '待到货', value: p ? `${p.pendingOrders}单` : '加载中', color: '#ffc107' },
    { label: '已完成', value: p ? `${p.completedOrders}单` : '加载中', color: '#4caf50' },
  ]
})

// 供应商条形（动态，来自 supplierBars 接口）
const BAR_COLORS = ['#ff7043', '#e6a23c', '#ffc107', '#36d1dc', '#909399']
const supplierBars = computed(() => {
  const list = dashData.value?.supplierBars
  if (list && list.length > 0) {
    return list.map((item: any, i: number) => ({ ...item, color: BAR_COLORS[i % BAR_COLORS.length] }))
  }
  return [{ name: '加载中...', val: '--', pct: 0, color: '#909399' }]
})

// ===== 库存圆环（动态）=====
const stockRings = computed(() => {
  const s = dashData.value?.stock
  if (!s) return [
    { label: '库位使用率', val: '--', pct: 0, color: '#36d1dc' },
    { label: '商品完整率', val: '--', pct: 0, color: '#4caf50' },
    { label: '预警商品', val: '--', pct: 0, color: '#f56c6c' },
  ]
  const totalP = s.totalProducts || 1
  const alertPct = Math.min(100, Math.round((s.alertCount || 0) / totalP * 100))
  return [
    { label: '在库商品数', val: `${s.totalProducts}种`, pct: Math.min(100, Math.round(s.totalProducts / 100 * 10)), color: '#36d1dc' },
    { label: '可用库存占比', val: s.totalQuantity > 0 ? `${Math.round((s.totalAvailableQuantity || s.totalQuantity) / s.totalQuantity * 100)}%` : '0%', pct: s.totalQuantity > 0 ? Math.round((s.totalAvailableQuantity || s.totalQuantity) / s.totalQuantity * 100) : 0, color: '#4caf50' },
    { label: '预警商品', val: `${s.alertCount || 0} SKU`, pct: alertPct, color: '#f56c6c' },
  ]
})

// ===== 预警（动态：库存预警商品）=====
const alerts = computed(() => {
  const list = dashData.value?.alertStocks || []
  if (list.length === 0) return [
    { id: 1, title: '暂无库存预警', time: '实时监控中', tag: '正常', level: 'low' }
  ]
  return list.slice(0, 4).map((item: any, idx: number) => ({
    id: idx + 1,
    title: `${item.productName || '未知商品'} 库存不足（现有${item.availableQty || 0}，最低${item.minThreshold || 0}）`,
    time: item.warehouseName || '默认仓库',
    tag: '紧急',
    level: 'high'
  }))
})

// ===== 趋势图（动态：近7天）=====
function makeTrend(vals: number[], h: number) {
  if (vals.length < 2) return { line: '', area: '' }
  const w = 600, maxV = Math.max(...vals), minV = Math.min(...vals)
  const range = maxV - minV || 1
  const pts = vals.map((v, i) => {
    const x = (i / (vals.length - 1)) * w
    const y = h - 16 - ((v - minV) / range) * (h - 32)
    return [x, y] as [number, number]
  })
  const line = pts.map(([x,y]) => `${x},${y}`).join(' ')
  const area = `0,${h} ${line} ${w},${h}`
  return { line, area }
}

const trendLabels = computed(() => {
  const trend = dashData.value?.salesTrend
  if (trend && trend.length > 0) return trend.map((t: any) => t.date)
  return ['1日','2日','3日','4日','5日','6日','7日']
})

const trendSaleLine = computed(() => {
  const trend = dashData.value?.salesTrend
  if (trend && trend.length > 0) {
    const vals = trend.map((t: any) => Number(t.amount) || 0)
    return makeTrend(vals, 140).line
  }
  return makeTrend([320,345,398,370,421,456,440], 140).line
})
const trendSaleArea = computed(() => {
  const trend = dashData.value?.salesTrend
  if (trend && trend.length > 0) {
    const vals = trend.map((t: any) => Number(t.amount) || 0)
    return makeTrend(vals, 140).area
  }
  return makeTrend([320,345,398,370,421,456,440], 140).area
})
const trendOrderLine = computed(() => {
  const trend = dashData.value?.mallTrend
  if (trend && trend.length > 0) {
    const vals = trend.map((t: any) => Number(t.count) || 0)
    return makeTrend(vals, 140).line
  }
  return makeTrend([12,18,15,22,19,25,20], 140).line
})
const trendOrderArea = computed(() => {
  const trend = dashData.value?.mallTrend
  if (trend && trend.length > 0) {
    const vals = trend.map((t: any) => Number(t.count) || 0)
    return makeTrend(vals, 140).area
  }
  return makeTrend([12,18,15,22,19,25,20], 140).area
})

// ===== 商城订单来源（动态）=====
const orderSources = computed(() => {
  const m = dashData.value?.mall
  const s = dashData.value?.sales
  if (!m && !s) return [
    { name: '线上商城', count: 0, pct: 0, color: '#36d1dc' },
    { name: '微信小程序', count: 0, pct: 0, color: '#7b61ff' },
    { name: 'B端分销', count: 0, pct: 0, color: '#ff7043' },
  ]
  const mallCount = m?.monthOrders || 0
  const salesCount = s?.totalOrdersThisMonth || 0
  const total = mallCount + salesCount || 1
  return [
    { name: '商城订单', count: mallCount, pct: Math.round(mallCount / total * 100), color: '#36d1dc' },
    { name: '销售订单', count: salesCount, pct: Math.round(salesCount / total * 100), color: '#7b61ff' },
    { name: '采购订单', count: dashData.value?.purchase?.totalOrdersThisMonth || 0, pct: 0, color: '#ff7043' },
  ]
})

// 生产指标（动态）
const productionMetrics = computed(() => {
  const p = dashData.value?.production
  return [
    { label: '在制工单', value: p ? `${p.inProgressOrders}单` : '加载中', color: '#ffc107' },
    { label: '本月完成', value: p ? `${p.completedOrders}单` : '加载中', color: '#4caf50' },
    { label: '本月良品率', value: p ? `${p.qualifiedRate}%` : '加载中', color: '#36d1dc' },
  ]
})

// 生产趋势进度（动态：近7天生产数量）
const productionProgress = computed(() => {
  const trend = dashData.value?.productionTrend
  if (!trend || trend.length === 0) return [
    { name: '暂无数据', pct: 0, color: '#909399' }
  ]
  const maxQty = Math.max(...trend.map((t: any) => Number(t.qty) || 0)) || 1
  const colors = ['#36d1dc', '#7b61ff', '#4caf50', '#ffc107', '#ff7043', '#f56c6c', '#909399']
  return trend.slice(-4).map((t: any, i: number) => ({
    name: t.date,
    pct: Math.round((Number(t.qty) || 0) / maxQty * 100),
    color: colors[i % colors.length]
  }))
})

// ===== 物流状态（动态：商城待发货）=====
const logisticsStatus = computed(() => {
  const m = dashData.value?.mall
  return [
    { label: '待发货', num: String(m?.pendingShip || 0), change: '需处理', up: (m?.pendingShip || 0) === 0, color: '#4caf50' },
    { label: '今日商城订单', num: String(m?.todayOrders || 0), change: '实时', up: true, color: '#36d1dc' },
    { label: '待支付', num: String(m?.pendingPay || 0), change: '待确认', up: true, color: '#ffc107' },
    { label: '本月商城额', num: m ? (Number(m.monthAmount) >= 10000 ? `¥${(Number(m.monthAmount)/10000).toFixed(1)}万` : `¥${Number(m.monthAmount).toFixed(0)}`) : '0', change: '实时', up: true, color: '#7b61ff' },
  ]
})

// 物流商占比（静态）
const carriers = [
  { name: '顺丰速运', pct: 42 },
  { name: '京东快递', pct: 28 },
  { name: '中通快递', pct: 18 },
  { name: '其他', pct: 12 },
]

// 质量合格率（静态）
const qualityItems = [
  { name: '采购质检', rate: 98.5, color: '#36d1dc' },
  { name: '生产质检', rate: 96.8, color: '#7b61ff' },
  { name: '出厂质检', rate: 99.2, color: '#4caf50' },
  { name: '退货检验', rate: 94.1, color: '#ffc107' },
]

// 财务经营大屏
function openFinanceReport() {
  window.open('/caiwureport.html', '_blank')
}

// 采购预算
function openProcurementBudget() {
  window.open('/procurement-budget-2026.html', '_blank')
}
</script>

<style scoped lang="scss">
.dashboard-page {
  width: 100%;
  min-height: 100%;
  background: #060d1f;
  display: flex;
  flex-direction: column;
  font-family: 'Courier New', 'PingFang SC', sans-serif;
  color: #cdd3de;
}

/* ===== Header ===== */
.db-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  height: 56px;
  flex-shrink: 0;
  background: linear-gradient(90deg, #0b1632, #0d1a3a, #0b1632);
  border-bottom: 1px solid rgba(54,209,220,0.15);
  position: relative;

  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 10%;
    right: 10%;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(54,209,220,0.6), transparent);
  }
}

.db-header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.db-logo-pulse {
  width: 10px; height: 10px;
  border-radius: 50%;
  background: #36d1dc;
  box-shadow: 0 0 10px #36d1dc;
  animation: pulse-glow 2s infinite;
}

@keyframes pulse-glow {
  0%, 100% { box-shadow: 0 0 6px #36d1dc; }
  50% { box-shadow: 0 0 16px #36d1dc, 0 0 30px rgba(54,209,220,0.4); }
}

.db-title {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 2px;
  margin: 0;
  background: linear-gradient(90deg, #fff 30%, #36d1dc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.db-header-center {
  text-align: center;
}

.db-time {
  font-size: 22px;
  font-weight: 700;
  color: #36d1dc;
  letter-spacing: 3px;
  font-family: 'Courier New', monospace;
  text-shadow: 0 0 10px rgba(54,209,220,0.6);
}

.db-date {
  font-size: 12px;
  color: rgba(255,255,255,0.4);
  letter-spacing: 1px;
  margin-top: 2px;
}

.db-header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.db-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #4caf50;
}

.pulse-dot {
  width: 7px; height: 7px;
  border-radius: 50%;
  background: #4caf50;
  animation: pulse-glow 1.5s infinite;
  box-shadow: 0 0 6px #4caf50;
}

.db-finance-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: rgba(255, 180, 0, 0.12);
  border: 1px solid rgba(255, 180, 0, 0.4);
  border-radius: 6px;
  color: #ffb400;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
  font-weight: 600;
  letter-spacing: 0.5px;

  &:hover {
    background: rgba(255, 180, 0, 0.22);
    border-color: #ffb400;
    box-shadow: 0 0 12px rgba(255, 180, 0, 0.3);
  }
}

.db-procurement-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: rgba(63, 185, 80, 0.12);
  border: 1px solid rgba(63, 185, 80, 0.4);
  border-radius: 6px;
  color: #3fb950;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
  font-weight: 600;
  letter-spacing: 0.5px;

  &:hover {
    background: rgba(63, 185, 80, 0.22);
    border-color: #3fb950;
    box-shadow: 0 0 12px rgba(63, 185, 80, 0.3);
  }
}

.db-back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: rgba(54,209,220,0.1);
  border: 1px solid rgba(54,209,220,0.3);
  border-radius: 6px;
  color: #36d1dc;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: rgba(54,209,220,0.2);
    border-color: #36d1dc;
  }
}

/* ===== Body ===== */
.db-body {
  display: grid;
  grid-template-columns: 300px 1fr 300px;
  gap: 12px;
  padding: 12px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.db-col {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* ===== Card ===== */
.db-card {
  background: rgba(13,23,50,0.8);
  border: 1px solid rgba(54,209,220,0.1);
  border-radius: 10px;
  padding: 16px;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0; left: 0; right: 0;
    height: 2px;
    background: linear-gradient(90deg, transparent, rgba(54,209,220,0.4), transparent);
  }
}

.db-card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: rgba(255,255,255,0.85);
  margin-bottom: 14px;
  letter-spacing: 0.5px;
}

.db-card-dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.db-badge {
  margin-left: auto;
  background: rgba(245,108,108,0.2);
  color: #f56c6c;
  font-size: 11px;
  padding: 1px 8px;
  border-radius: 10px;
  font-weight: 700;
}

/* ===== Metrics Row ===== */
.db-metrics-row {
  display: flex;
  gap: 4px;
  margin-bottom: 14px;
}

.db-metric {
  flex: 1;
  text-align: center;
  padding: 8px 4px;
  background: rgba(255,255,255,0.03);
  border-radius: 6px;
  border: 1px solid rgba(255,255,255,0.06);
}

.db-metric-val {
  font-size: 15px;
  font-weight: 700;
  font-family: 'Courier New', monospace;
  line-height: 1;
}

.db-metric-label {
  font-size: 10px;
  color: rgba(255,255,255,0.35);
  margin-top: 4px;
}

/* ===== Bar List ===== */
.db-bar-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.db-bar-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.db-bar-name {
  font-size: 11px;
  color: rgba(255,255,255,0.5);
  width: 80px;
  flex-shrink: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.db-bar-track {
  flex: 1;
  height: 5px;
  background: rgba(255,255,255,0.06);
  border-radius: 3px;
  overflow: hidden;
}

.db-bar-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 1s ease;
}

.db-bar-val {
  font-size: 11px;
  color: rgba(255,255,255,0.5);
  width: 42px;
  text-align: right;
  flex-shrink: 0;
}

/* ===== Ring ===== */
.db-ring-row {
  display: flex;
  justify-content: space-around;
}

.db-ring-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.db-ring-label {
  font-size: 10px;
  color: rgba(255,255,255,0.4);
}

.db-ring-val {
  font-size: 11px;
  font-weight: 600;
  color: rgba(255,255,255,0.7);
}

/* ===== Alert List ===== */
.db-alert-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.db-alert-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 6px;
  background: rgba(255,255,255,0.03);
  border: 1px solid rgba(255,255,255,0.06);
  position: relative;

  .db-alert-bar {
    position: absolute;
    left: 0; top: 0; bottom: 0;
    width: 3px;
    border-radius: 3px 0 0 3px;
  }

  &.alert-high { .db-alert-bar { background: #f56c6c; } border-color: rgba(245,108,108,0.2); }
  &.alert-mid  { .db-alert-bar { background: #e6a23c; } border-color: rgba(230,162,60,0.2); }
  &.alert-low  { .db-alert-bar { background: #909399; } }
}

.db-alert-content { flex: 1; min-width: 0; padding-left: 4px; }
.db-alert-title { font-size: 11px; color: rgba(255,255,255,0.75); line-height: 1.4; }
.db-alert-time  { font-size: 10px; color: rgba(255,255,255,0.3); margin-top: 2px; }

.db-alert-tag {
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 4px;
  background: rgba(245,108,108,0.15);
  color: #f56c6c;
  flex-shrink: 0;
  font-weight: 600;

  .alert-mid & { background: rgba(230,162,60,0.15); color: #e6a23c; }
  .alert-low & { background: rgba(144,147,153,0.15); color: #909399; }
}

/* ===== KPI Grid ===== */
.db-kpi-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.db-kpi-card {
  position: relative;
  background: rgba(13,23,50,0.9);
  border: 1px solid rgba(var(--kc), 0.2);
  border-radius: 10px;
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 12px;
  overflow: hidden;
  transition: all 0.2s;

  &:hover { transform: translateY(-2px); box-shadow: 0 4px 20px rgba(0,0,0,0.3); }
}

.db-kpi-glow {
  position: absolute;
  top: -20px; right: -20px;
  width: 80px; height: 80px;
  border-radius: 50%;
  background: var(--kc);
  opacity: 0.04;
}

.db-kpi-icon {
  width: 42px; height: 42px;
  border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
  svg { stroke: var(--kc); }
}

.db-kpi-body { flex: 1; min-width: 0; }

.db-kpi-val {
  font-size: 20px;
  font-weight: 800;
  color: #fff;
  font-family: 'Courier New', monospace;
  line-height: 1;
}

.db-kpi-label {
  font-size: 11px;
  color: rgba(255,255,255,0.4);
  margin-top: 4px;
}

.db-kpi-change {
  font-size: 11px;
  font-weight: 600;
  flex-shrink: 0;
  &.up   { color: #4caf50; }
  &.down { color: #f56c6c; }
}

/* ===== Trend Chart ===== */
.db-trend-card { flex: 0 0 auto; }

.db-trend-legend {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
  font-size: 11px;
  color: rgba(255,255,255,0.4);
}

.tl-dot {
  display: inline-block;
  width: 8px; height: 8px;
  border-radius: 50%;
  margin-right: 4px;
}

.db-trend-chart { position: relative; }

.db-trend-labels {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: rgba(255,255,255,0.25);
  margin-top: 4px;
  padding: 0 4px;
}

/* ===== Source List ===== */
.db-source-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.db-source-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.db-source-info {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 80px;
  flex-shrink: 0;
  font-size: 11px;
  color: rgba(255,255,255,0.6);
}

.db-source-dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.db-source-bar-wrap {
  flex: 1;
  height: 6px;
  background: rgba(255,255,255,0.06);
  border-radius: 3px;
  overflow: hidden;
}

.db-source-bar {
  height: 100%;
  border-radius: 3px;
  opacity: 0.8;
}

.db-source-nums {
  display: flex;
  gap: 8px;
  font-size: 11px;
  width: 75px;
  justify-content: flex-end;
  color: rgba(255,255,255,0.4);
}

/* ===== Progress List ===== */
.db-progress-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.db-progress-item {}

.db-progress-header {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: rgba(255,255,255,0.55);
  margin-bottom: 5px;
}

.db-progress-track {
  height: 6px;
  background: rgba(255,255,255,0.06);
  border-radius: 3px;
  overflow: hidden;
}

.db-progress-fill {
  height: 100%;
  border-radius: 3px;
}

/* ===== Logistics ===== */
.db-logistics-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-bottom: 14px;
}

.db-logist-item {
  background: rgba(255,255,255,0.03);
  border: 1px solid rgba(255,255,255,0.06);
  border-radius: 6px;
  padding: 10px;
  text-align: center;
}

.db-logist-num {
  font-size: 20px;
  font-weight: 700;
  font-family: 'Courier New', monospace;
  line-height: 1;
}

.db-logist-label {
  font-size: 10px;
  color: rgba(255,255,255,0.35);
  margin-top: 4px;
}

.db-logist-change {
  font-size: 11px;
  margin-top: 4px;
  font-weight: 600;
  &.up   { color: #4caf50; }
  &.down { color: #f56c6c; }
}

.db-carrier-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.db-carrier-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.db-carrier-name {
  font-size: 11px;
  color: rgba(255,255,255,0.45);
  width: 64px;
  flex-shrink: 0;
}

.db-carrier-bar-wrap {
  flex: 1;
  height: 5px;
  background: rgba(255,255,255,0.06);
  border-radius: 3px;
  overflow: hidden;
}

.db-carrier-bar {
  height: 100%;
  border-radius: 3px;
  background: linear-gradient(90deg, #36d1dc, #5b86e5);
}

.db-carrier-pct {
  font-size: 11px;
  color: rgba(255,255,255,0.4);
  width: 30px;
  text-align: right;
}

/* ===== Quality ===== */
.db-quality-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.db-quality-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.db-quality-circle {}

.db-quality-name {
  font-size: 11px;
  color: rgba(255,255,255,0.45);
  text-align: center;
}
</style>
