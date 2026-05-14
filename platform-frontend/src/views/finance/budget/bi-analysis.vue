<template>
  <div class="dashboard">
    <!-- 顶部栏 -->
    <div class="top-bar">
      <div class="title-section">
        <h1><i class="fas fa-chart-pie" style="margin-right:10px;color:#3f8cff;"></i>全平台运营驾驶舱</h1>
        <div class="subtitle">
          <i class="fas fa-database"></i> 供应链数据中心 · 实时概览
          <span class="badge">{{ lastUpdateTime }}</span>
        </div>
      </div>
      <div class="filter-badge">
        <div class="filter-item">
          <i class="fas fa-calendar-alt"></i>财年
          <select v-model="filterYear" @change="onFilterChange">
            <option v-for="y in dimYears" :key="y" :value="y">FY{{ y }}</option>
          </select>
        </div>
        <div class="filter-item">
          <i class="fas fa-calendar"></i>月份
          <select v-model="filterMonth" @change="onFilterChange">
            <option :value="null">全部</option>
            <option v-for="m in dimMonths" :key="m.value" :value="m.value">{{ m.label }}</option>
          </select>
        </div>
        <div class="filter-item">
          <i class="fas fa-store"></i>渠道
          <select v-model="filterChannel" @change="onFilterChange">
            <option value="">全部</option>
            <option v-for="ch in dimChannels" :key="ch.code" :value="ch.code">{{ ch.name }}</option>
          </select>
        </div>
        <div class="filter-item">
          <i class="fas fa-tag"></i>品类
          <select v-model="filterCategory" @change="onFilterChange">
            <option value="">全部</option>
            <option v-for="cat in dimCategories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
          </select>
        </div>
      </div>
    </div>

    <!-- 加载指示 -->
    <div v-if="loading" class="loading-bar">数据加载中...</div>

    <!-- 第一行核心KPI -->
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label"><i class="fas fa-dollar-sign"></i>年度实际销售</div>
        <div class="kpi-value">{{ formatWan(snapshot.yearActual) }}<span class="kpi-unit">万</span></div>
        <div class="kpi-trend" :class="snapshot.yearRate >= 1 ? '' : 'warning-trend'">
          完成率 {{ formatRate(snapshot.yearRate) }}
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label"><i class="fas fa-bullseye"></i>年度目标</div>
        <div class="kpi-value">{{ formatWan(snapshot.yearTarget) }}<span class="kpi-unit">万</span></div>
        <div class="kpi-trend">财年 {{ snapshot.fiscalYear }}</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label"><i class="fas fa-calendar-check"></i>本月实际</div>
        <div class="kpi-value">{{ formatWan(snapshot.monthActual) }}<span class="kpi-unit">万</span></div>
        <div class="kpi-trend" :class="snapshot.monthRate >= 1 ? '' : 'warning-trend'">
          完成率 {{ formatRate(snapshot.monthRate) }}
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label"><i class="fas fa-calendar"></i>本月目标</div>
        <div class="kpi-value">{{ formatWan(snapshot.monthTarget) }}<span class="kpi-unit">万</span></div>
        <div class="kpi-trend">{{ snapshot.date }}</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label"><i class="fas fa-layer-group"></i>本季实际</div>
        <div class="kpi-value">{{ formatWan(snapshot.quarterActual) }}<span class="kpi-unit">万</span></div>
        <div class="kpi-trend" :class="snapshot.quarterRate >= 1 ? '' : 'warning-trend'">
          Q{{ snapshot.fiscalQuarter }} 完成率 {{ formatRate(snapshot.quarterRate) }}
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label"><i class="fas fa-today"></i>今日实际</div>
        <div class="kpi-value">{{ formatWan(snapshot.todayActual) }}<span class="kpi-unit">万</span></div>
        <div class="kpi-trend" :class="snapshot.todayRate >= 1 ? '' : 'warning-trend'">
          今日完成率 {{ formatRate(snapshot.todayRate) }}
        </div>
      </div>
    </div>

    <!-- KPI 补充指标行 -->
    <div class="sub-kpi-row">
      <div class="sub-card">
        <div class="sub-label"><i class="fas fa-check-circle"></i> 年度完成率</div>
        <div class="sub-number" :class="snapshot.yearRate >= 1 ? 'good' : snapshot.yearRate >= 0.85 ? '' : 'bad'">
          {{ formatRate(snapshot.yearRate) }}
        </div>
      </div>
      <div class="sub-card">
        <div class="sub-label"><i class="fas fa-chart-bar"></i> 年度缺口</div>
        <div class="sub-number">{{ formatWan(yearGap) }}万</div>
      </div>
      <div class="sub-card">
        <div class="sub-label"><i class="fas fa-store"></i> 渠道数</div>
        <div class="sub-number">{{ channelRanking.length }}</div>
      </div>
      <div class="sub-card">
        <div class="sub-label"><i class="fas fa-tag"></i> 品类数</div>
        <div class="sub-number">{{ categoryRanking.length }}</div>
      </div>
      <div class="sub-card">
        <div class="sub-label"><i class="fas fa-boxes"></i> SKU数</div>
        <div class="sub-number">{{ skuList.length }}</div>
      </div>
      <div class="sub-card">
        <div class="sub-label"><i class="fas fa-clipboard-check"></i> 月度完成率</div>
        <div class="sub-number" :class="snapshot.monthRate >= 1 ? 'good' : snapshot.monthRate >= 0.85 ? '' : 'bad'">
          {{ formatRate(snapshot.monthRate) }}
        </div>
      </div>
    </div>

    <!-- 平台销售分析 -->
    <div class="two-columns">
      <div class="chart-card">
        <div class="card-header"><h3>📊 平台订单量趋势 · 月度对比</h3><span>京东 / 天猫 / 有赞 / 抖音</span></div>
        <div ref="chartOrdersEl" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="card-header"><h3>💰 平台销售额趋势 (万元)</h3><span>月度分布</span></div>
        <div ref="chartSalesEl" class="chart-container"></div>
      </div>
    </div>

    <!-- 渠道销售分析 -->
    <div class="chart-card">
      <div class="card-header">
        <h3>📈 渠道销售分析 · 目标 vs 实际</h3>
        <span>{{ channelRanking.map(r => r.channelCode).join(' / ') }}</span>
      </div>
      <div ref="chartChannelEl" class="chart-container mid-chart"></div>
    </div>

    <!-- 各平台折线趋势 -->
    <div class="chart-card">
      <div class="card-header"><h3>📱 各平台销售额走势 (月度)</h3><span>天猫·京东·有赞·抖音</span></div>
      <div ref="chartPlatformLinesEl" class="chart-container mid-chart"></div>
    </div>

    <!-- 品类分析 -->
    <div class="two-columns">
      <div class="chart-card">
        <div class="card-header"><h3>🥩 品类销售占比</h3><span>年度实际销售分布</span></div>
        <div style="display:flex;align-items:center;">
          <div ref="chartPieCategoryEl" style="width:180px;height:180px;flex-shrink:0;"></div>
          <div style="flex:1;padding-left:5px;">
            <div style="display:flex;flex-direction:column;gap:14px;">
              <div v-for="(item, idx) in categoryRanking" :key="item.group">
                <span :style="`background:${pieCategoryColors[idx % pieCategoryColors.length]};display:inline-block;width:12px;height:12px;border-radius:4px;`"></span>
                {{ item.group }} {{ formatRate(item.actual / categoryTotalActual) }}
              </div>
            </div>
          </div>
        </div>
        <div style="margin-top:16px;">
          <div class="table-wrapper">
            <table class="data-table">
              <thead><tr><th>品类</th><th>实际(万)</th><th>完成率</th></tr></thead>
              <tbody>
                <tr v-for="item in categoryRanking" :key="item.group">
                  <td>{{ item.group }}</td>
                  <td>{{ formatWan(item.actual) }}</td>
                  <td :style="item.rate >= 1 ? 'color:#52c41a' : item.rate >= 0.85 ? 'color:#faad14' : 'color:#ff4d4f'">
                    {{ formatRate(item.rate) }}
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
      <div class="chart-card">
        <div class="card-header"><h3>📦 品类订单趋势 (月度)</h3><span>财年月度销售趋势</span></div>
        <div ref="chartCategoryTrendEl" style="height:200px;width:100%;"></div>
        <div style="margin-top:12px;display:flex;gap:10px;align-items:center;font-size:13px;">
          <div v-for="(cat, idx) in categoryRanking" :key="cat.group">
            <span :style="`background:${pieCategoryColors[idx]};width:10px;height:10px;display:inline-block;border-radius:50%;`"></span>
            {{ cat.group }}
          </div>
          <!-- 熟食+其他：如 categoryRanking 中不存在则补充图例 -->
          <template v-if="!categoryRanking.find((r:any) => r.group === '熟食+其他')">
            <div>
              <span :style="`background:#ee6666;width:10px;height:10px;display:inline-block;border-radius:50%;`"></span>
              熟食+其他
            </div>
          </template>
        </div>
        <div class="table-wrapper" style="margin-top:8px;">
          <table class="data-table">
            <thead><tr><th>品类</th><th>目标(万)</th><th>实际(万)</th><th>完成率</th></tr></thead>
            <tbody>
              <tr v-for="item in categoryRanking" :key="item.group">
                <td>{{ item.group }}</td>
                <td>{{ formatWan(item.target) }}</td>
                <td>{{ formatWan(item.actual) }}</td>
                <td :style="item.rate >= 1 ? 'color:#52c41a' : item.rate >= 0.85 ? 'color:#faad14' : 'color:#ff4d4f'">
                  {{ formatRate(item.rate) }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- 商品销售分析 -->
    <div class="two-columns">
      <div class="chart-card">
        <div class="card-header"><h3>🛒 Top SKU 销售额</h3><span>年度完成情况</span></div>
        <div ref="chartSkuTrendEl" style="height:220px;width:100%;"></div>
      </div>
      <div class="chart-card">
        <div class="card-header"><h3>🏷️ SKU完成率分布</h3><span>超额/正常/预警</span></div>
        <div style="display:flex;align-items:center;">
          <div ref="chartSkuPieEl" style="width:160px;height:160px;flex-shrink:0;"></div>
          <div style="margin-left:10px;font-size:13px;">
            <div style="color:#52c41a;">● 超额 (≥105%): {{ skuStatusCount.over }}</div>
            <div style="color:#faad14;margin-top:8px;">● 正常 (≥90%): {{ skuStatusCount.normal }}</div>
            <div style="color:#ff4d4f;margin-top:8px;">● 预警 (&lt;90%): {{ skuStatusCount.warn }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 商品销售明细表 -->
    <div class="chart-card">
      <div class="card-header"><h3>📋 商品销售明细</h3><span>Top SKU ({{ skuList.length }} 条)</span></div>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr><th>SKU编码</th><th>SKU名称</th><th>品类</th><th>年度目标(万)</th><th>实际(万)</th><th>完成率</th><th>状态</th></tr>
          </thead>
          <tbody>
            <tr v-if="skuList.length === 0">
              <td colspan="7" style="text-align:center;color:#666;">暂无数据</td>
            </tr>
            <tr v-for="item in skuList.slice(0, 20)" :key="item.skuCode">
              <td>{{ item.skuCode }}</td>
              <td>{{ item.skuName || '-' }}</td>
              <td>{{ item.budgetGroup || '-' }}</td>
              <td>{{ formatWan(item.targetAmount) }}</td>
              <td>{{ formatWan(item.actualAmount) }}</td>
              <td :style="item.rate >= 1.05 ? 'color:#52c41a' : item.rate >= 0.9 ? 'color:#faad14' : 'color:#ff4d4f'">
                {{ formatRate(item.rate) }}
              </td>
              <td>
                <span :style="item.status === '超额' ? 'color:#52c41a' : item.status === '正常' ? 'color:#faad14' : 'color:#ff4d4f'">
                  {{ item.status }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 脚注 -->
    <div class="footer-note">
      <i class="far fa-question-circle"></i>
      数据来源：供应链数据中心 MySQL · 实时查询 · 财年从3月开始
      <span style="margin:0 20px">|</span>
      今日数据: {{ snapshot.date || '-' }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import axios from 'axios'

// ── DOM refs ──────────────────────────────────────────────────────────────────
const chartOrdersEl = ref<HTMLElement>()
const chartSalesEl = ref<HTMLElement>()
const chartChannelEl = ref<HTMLElement>()
const chartPlatformLinesEl = ref<HTMLElement>()
const chartPieCategoryEl = ref<HTMLElement>()
const chartCategoryTrendEl = ref<HTMLElement>()
const chartSkuTrendEl = ref<HTMLElement>()
const chartSkuPieEl = ref<HTMLElement>()

let chartsInstances: echarts.ECharts[] = []

// ── 状态 ──────────────────────────────────────────────────────────────────────
const loading = ref(false)
const lastUpdateTime = ref('加载中...')

// 筛选器
const filterYear = ref(2026)
const filterMonth = ref<number | null>(null)
const filterChannel = ref('')
const filterCategory = ref('')

// 维度选项
const dimYears = ref<number[]>([2025, 2026, 2027])
const dimMonths = ref<{ value: number; label: string }[]>([])
const dimChannels = ref<{ code: string; name: string }[]>([])
const dimCategories = ref<{ id: string; name: string }[]>([])

// KPI 快照
const snapshot = reactive<Record<string, any>>({
  fiscalYear: '-',
  fiscalQuarter: '-',
  date: '-',
  todayTarget: 0, todayActual: 0, todayRate: 0,
  monthTarget: 0, monthActual: 0, monthRate: 0,
  quarterTarget: 0, quarterActual: 0, quarterRate: 0,
  yearTarget: 0, yearActual: 0, yearRate: 0
})

// 渠道排行
const channelRanking = ref<any[]>([])
// 品类排行
const categoryRanking = ref<any[]>([])
// SKU 明细
const skuList = ref<any[]>([])
// 平台销售数据
const platformSales = ref<Record<string, any>>({})

// 品类颜色
const pieCategoryColors = ['#5470c6', '#fac858', '#ee6666', '#73c0de', '#91cc75', '#fc8452']

// ── 计算属性 ──────────────────────────────────────────────────────────────────
const yearGap = computed(() => {
  const gap = (snapshot.yearActual || 0) - (snapshot.yearTarget || 0)
  return gap
})

const categoryTotalActual = computed(() => {
  return categoryRanking.value.reduce((s: number, r: any) => s + Number(r.actual || 0), 0)
})

const skuStatusCount = computed(() => {
  const list = skuList.value
  return {
    over: list.filter((r: any) => r.status === '超额').length,
    normal: list.filter((r: any) => r.status === '正常').length,
    warn: list.filter((r: any) => r.status === '预警').length
  }
})

// ── 格式化 ────────────────────────────────────────────────────────────────────
function formatWan(val: any): string {
  const v = Number(val || 0)
  if (v === 0) return '0'
  const wan = v / 10000
  if (Math.abs(wan) >= 1000) return (wan / 10000).toFixed(2) + '亿'
  if (Math.abs(wan) >= 1) return wan.toFixed(2)
  return v.toFixed(0)
}

function formatRate(val: any): string {
  const v = Number(val || 0)
  if (v === 0) return '0%'
  return (v * 100).toFixed(1) + '%'
}

// ── API 调用 ──────────────────────────────────────────────────────────────────
async function loadDimensions() {
  try {
    const res = await axios.get('/api/finance/budget-analysis/dimensions')
    const data = res.data?.data || {}
    if (data.channels) {
      dimChannels.value = data.channels.map((c: any) => ({ code: c.code, name: c.name }))
    }
    if (data.categories) {
      dimCategories.value = data.categories.map((c: any) => ({ id: c.id, name: c.name }))
    }
    if (data.years) {
      dimYears.value = data.years
    }
    if (data.months) {
      dimMonths.value = data.months.map((m: any) => ({ value: m.value, label: m.label }))
    }
  } catch (e) {
    console.error('load dimensions failed', e)
  }
}

async function loadSnapshot() {
  try {
    const res = await axios.get('/api/finance/budget-drilldown/today-snapshot')
    const d = res.data?.data || {}
    Object.assign(snapshot, d)
    lastUpdateTime.value = `最后更新: ${d.date || new Date().toLocaleDateString()}`
  } catch (e) {
    console.error('load snapshot failed', e)
  }
}

async function loadChannelRanking() {
  try {
    const res = await axios.get('/api/finance/budget-drilldown/channel-ranking', {
      params: { timeScope: 'ytd' }
    })
    channelRanking.value = res.data?.data || []
  } catch (e) {
    console.error('load channel ranking failed', e)
  }
}

async function loadCategoryRanking() {
  try {
    const res = await axios.get('/api/finance/budget-drilldown/category-ranking', {
      params: { timeScope: 'ytd' }
    })
    categoryRanking.value = res.data?.data || []
  } catch (e) {
    console.error('load category ranking failed', e)
  }
}

async function loadSkuList() {
  try {
    const res = await axios.get('/api/finance/budget-drilldown/sku-drilldown', {
      params: {
        fiscalYear: filterYear.value,
        timeScope: 'ytd',
        channelCode: filterChannel.value || undefined,
        categories: filterCategory.value || undefined
      }
    })
    skuList.value = res.data?.data || []
  } catch (e) {
    console.error('load sku list failed', e)
  }
}

async function loadPlatformSales() {
  try {
    const res = await axios.get('/api/finance/budget-analysis/platform-sales', {
      params: { year: filterYear.value }
    })
    platformSales.value = res.data?.data || {}
  } catch (e) {
    console.error('load platform sales failed', e)
  }
}

// ── 图表初始化 ────────────────────────────────────────────────────────────────
function initCharts() {
  chartsInstances.forEach(c => c.dispose())
  chartsInstances = []

  // 1. 平台订单量柱状图
  const ordersChart = echarts.init(chartOrdersEl.value!)
  const months = platformSales.value.months || ['3月','4月','5月','6月','7月','8月','9月','10月','11月','12月','1月','2月']
  const jdOrders = platformSales.value.jd_orders || []
  const tmOrders = platformSales.value.tm_orders || []
  const yzOrders = platformSales.value.yz_orders || []
  const dyOrders = platformSales.value.dy_orders || []
  ordersChart.setOption({
    tooltip: { trigger: 'axis' },
    backgroundColor: 'transparent',
    grid: { left: '8%', right: '5%', top: 25, bottom: 25, containLabel: true },
    xAxis: { type: 'category', data: months, axisLabel: { color: '#b0c2e0' } },
    yAxis: { type: 'value', name: '订单量', nameTextStyle: { color: '#98a9cc' }, axisLabel: { color: '#b0c2e0' } },
    legend: { textStyle: { color: '#cfdefa' } },
    series: [
      { name: '京东', type: 'bar', data: jdOrders, color: '#5470c6' },
      { name: '天猫', type: 'bar', data: tmOrders, color: '#fac858' },
      { name: '有赞', type: 'bar', data: yzOrders, color: '#91cc75' },
      { name: '抖音', type: 'bar', data: dyOrders, color: '#ee6666' }
    ]
  })
  chartsInstances.push(ordersChart)

  // 2. 平台销售额柱状图
  const salesChart = echarts.init(chartSalesEl.value!)
  const jdSales = platformSales.value.jd_sales || []
  const tmSales = platformSales.value.tm_sales || []
  const yzSales = platformSales.value.yz_sales || []
  const dySales = platformSales.value.dy_sales || []
  salesChart.setOption({
    tooltip: { trigger: 'axis' },
    backgroundColor: 'transparent',
    grid: { left: '8%', right: '5%', top: 25, bottom: 25 },
    xAxis: { type: 'category', data: months, axisLabel: { color: '#b0c2e0' } },
    yAxis: { type: 'value', name: '万元', axisLabel: { color: '#b0c2e0' } },
    legend: { textStyle: { color: '#cfdefa' } },
    series: [
      { name: '京东', type: 'bar', data: jdSales, color: '#5470c6' },
      { name: '天猫', type: 'bar', data: tmSales, color: '#fac858' },
      { name: '有赞', type: 'bar', data: yzSales, color: '#91cc75' },
      { name: '抖音', type: 'bar', data: dySales, color: '#ee6666' }
    ]
  })
  chartsInstances.push(salesChart)

  // 3. 渠道销售分析（目标 vs 实际，过滤加盟门店JM和其他渠道QT）
  const channelChart = echarts.init(chartChannelEl.value!)
  const filteredChannels = channelRanking.value.filter((r: any) => !['JM','QT'].includes(r.channelCode))
  const chCodes = filteredChannels.map((r: any) => r.channelName || r.channelCode)
  const chTargets = filteredChannels.map((r: any) => +(Number(r.target || 0) / 10000).toFixed(2))
  const chActuals = filteredChannels.map((r: any) => +(Number(r.actual || 0) / 10000).toFixed(2))
  channelChart.setOption({
    tooltip: { trigger: 'axis' },
    backgroundColor: 'transparent',
    legend: { data: ['时段目标','实际销售额'], textStyle: { color: '#cfdefa' } },
    grid: { left: '10%', right: '8%', top: 40, bottom: 30 },
    xAxis: { type: 'category', data: chCodes, axisLabel: { color: '#b0c2e0' } },
    yAxis: { type: 'value', name: '金额 (万元)', axisLabel: { color: '#b0c2e0' } },
    series: [
      { name: '时段目标', type: 'bar', data: chTargets, color: '#3b7cff', barWidth: 24 },
      { name: '实际销售额', type: 'line', smooth: true, data: chActuals, color: '#ffa94d', symbol: 'circle', lineStyle: { width: 3 } }
    ]
  })
  chartsInstances.push(channelChart)

  // 4. 各平台折线图（删除拼多多）
  const lineChart = echarts.init(chartPlatformLinesEl.value!)
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    backgroundColor: 'transparent',
    legend: { data: ['天猫','京东','有赞','抖音'], textStyle: { color: '#cfdefa' } },
    grid: { left: '8%', right: '5%', top: 35, bottom: 25 },
    xAxis: { type: 'category', data: months, axisLabel: { color: '#b0c2e0' } },
    yAxis: { type: 'value', name: '万元', axisLabel: { color: '#b0c2e0' } },
    series: [
      { name: '天猫', type: 'line', data: tmSales, color: '#5470c6', smooth: true },
      { name: '京东', type: 'line', data: jdSales, color: '#fac858', smooth: true },
      { name: '有赞', type: 'line', data: yzSales, color: '#91cc75', smooth: true },
      { name: '抖音', type: 'line', data: dySales, color: '#ee6666', smooth: true }
    ]
  })
  chartsInstances.push(lineChart)

  // 5. 品类环形图
  const pieCategory = echarts.init(chartPieCategoryEl.value!)
  const catPieData = categoryRanking.value.map((r: any, i: number) => ({
    value: +(Number(r.actual || 0) / 10000).toFixed(2),
    name: r.group,
    itemStyle: { color: pieCategoryColors[i % pieCategoryColors.length] }
  }))
  pieCategory.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}万 ({d}%)' },
    backgroundColor: 'transparent',
    series: [{
      type: 'pie', radius: ['55%','75%'], avoidLabelOverlap: true,
      label: { show: false }, emphasis: { scale: false },
      data: catPieData.length > 0 ? catPieData : [{ value: 1, name: '无数据', itemStyle: { color: '#444' } }]
    }]
  })
  chartsInstances.push(pieCategory)

  // 6. 品类月度销售趋势（显示全部4个品类，含熟食+其他，无数据留空）
  const catTrend = echarts.init(chartCategoryTrendEl.value!)
  const allCatNames = ['礼盒', '生鲜', '新品', '熟食+其他']
  const allCatColors = ['#5470c6', '#91cc75', '#fac858', '#ee6666']
  const catMap: Record<string, number> = {}
  categoryRanking.value.forEach((r: any) => { catMap[r.group] = +(Number(r.actual || 0) / 10000).toFixed(2) })
  const catSeries = allCatNames.map((name: string, i: number) => ({
    name,
    type: 'bar',
    data: [catMap[name] ?? 0],
    color: allCatColors[i]
  }))
  catTrend.setOption({
    tooltip: { trigger: 'axis' },
    backgroundColor: 'transparent',
    grid: { left: '10%', right: '5%', top: 25, bottom: 20 },
    xAxis: { type: 'category', data: ['YTD累计'], axisLabel: { color: '#b0c2e0' } },
    yAxis: { type: 'value', name: '万元', axisLabel: { color: '#b0c2e0' } },
    legend: { textStyle: { color: '#cfdefa' } },
    series: catSeries.length > 0 ? catSeries : [{ name: '无数据', type: 'bar', data: [0] }]
  })
  chartsInstances.push(catTrend)

  // 7. Top SKU 柱状图
  const skuTrend = echarts.init(chartSkuTrendEl.value!)
  const topSkus = skuList.value.slice(0, 10)
  const skuNames = topSkus.map((r: any) => r.skuName || r.skuCode)
  const skuActuals = topSkus.map((r: any) => +(Number(r.actualAmount || 0) / 10000).toFixed(2))
  const skuTargets = topSkus.map((r: any) => +(Number(r.targetAmount || 0) / 10000).toFixed(2))
  skuTrend.setOption({
    tooltip: { trigger: 'axis' },
    backgroundColor: 'transparent',
    grid: { left: '3%', right: '3%', top: 25, bottom: 60, containLabel: true },
    xAxis: {
      type: 'category',
      data: skuNames,
      axisLabel: { color: '#b0c2e0', rotate: 30, fontSize: 11 }
    },
    yAxis: { type: 'value', name: '万元', axisLabel: { color: '#b0c2e0' } },
    legend: { data: ['年度目标','实际完成'], textStyle: { color: '#cfdefa' } },
    series: [
      { name: '年度目标', type: 'bar', data: skuTargets, color: '#3b7cff', barWidth: 14 },
      { name: '实际完成', type: 'bar', data: skuActuals, color: '#52c41a', barWidth: 14 }
    ]
  })
  chartsInstances.push(skuTrend)

  // 8. SKU 状态分布环形图
  const skuPie = echarts.init(chartSkuPieEl.value!)
  const { over, normal, warn } = skuStatusCount.value
  skuPie.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie', radius: ['50%','70%'], label: { show: false },
      data: [
        { value: over || 0, name: '超额', itemStyle: { color: '#52c41a' } },
        { value: normal || 0, name: '正常', itemStyle: { color: '#faad14' } },
        { value: warn || 0, name: '预警', itemStyle: { color: '#ff4d4f' } }
      ]
    }]
  })
  chartsInstances.push(skuPie)

  window.addEventListener('resize', handleResize)
}

// ── 筛选器变化 ────────────────────────────────────────────────────────────────
async function onFilterChange() {
  loading.value = true
  await Promise.all([
    loadSnapshot(),
    loadChannelRanking(),
    loadCategoryRanking(),
    loadSkuList(),
    loadPlatformSales()
  ])
  await nextTick()
  initCharts()
  loading.value = false
}

// ── 生命周期 ──────────────────────────────────────────────────────────────────
onMounted(async () => {
  loading.value = true
  await loadDimensions()
  await Promise.all([
    loadSnapshot(),
    loadChannelRanking(),
    loadCategoryRanking(),
    loadSkuList(),
    loadPlatformSales()
  ])
  loading.value = false
  await nextTick()
  initCharts()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartsInstances.forEach(c => c.dispose())
})

function handleResize() {
  chartsInstances.forEach(c => c.resize())
}
</script>

<style scoped>
/* ── 整体容器 ── */
.dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #0d1b3e 0%, #0a1628 40%, #0d2030 100%);
  color: #cfdefa;
  padding: 16px;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
  box-sizing: border-box;
}

/* ── 顶部栏 ── */
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}
.title-section h1 {
  margin: 0 0 4px 0;
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(90deg, #3f8cff, #7ecbff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.subtitle {
  font-size: 13px;
  color: #7090bb;
}
.badge {
  background: rgba(63,140,255,0.15);
  border: 1px solid rgba(63,140,255,0.3);
  color: #7ecbff;
  border-radius: 20px;
  padding: 2px 12px;
  font-size: 12px;
  margin-left: 10px;
}

/* ── 筛选器 ── */
.filter-badge {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.filter-item {
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(63,140,255,0.08);
  border: 1px solid rgba(63,140,255,0.2);
  border-radius: 20px;
  padding: 5px 12px;
  font-size: 13px;
  color: #a0b8d8;
}
.filter-item select {
  background: transparent;
  border: none;
  color: #cfdefa;
  font-size: 13px;
  outline: none;
  cursor: pointer;
}
.filter-item select option {
  background: #0d1b3e;
}

/* ── 加载条 ── */
.loading-bar {
  text-align: center;
  padding: 8px;
  background: rgba(63,140,255,0.1);
  border-radius: 8px;
  margin-bottom: 12px;
  font-size: 13px;
  color: #7ecbff;
}

/* ── KPI 格 ── */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  margin-bottom: 12px;
}
@media (max-width: 1200px) { .kpi-grid { grid-template-columns: repeat(3, 1fr); } }
.kpi-card {
  background: linear-gradient(135deg, rgba(63,140,255,0.12), rgba(30,60,100,0.2));
  border: 1px solid rgba(63,140,255,0.2);
  border-radius: 12px;
  padding: 14px 16px;
}
.kpi-label { font-size: 12px; color: #7090bb; margin-bottom: 6px; }
.kpi-label i { margin-right: 4px; }
.kpi-value { font-size: 24px; font-weight: 700; color: #e8f0ff; line-height: 1.2; }
.kpi-unit { font-size: 14px; color: #7090bb; margin-left: 2px; }
.kpi-trend { font-size: 12px; color: #52c41a; margin-top: 4px; }
.warning-trend { color: #faad14 !important; }

/* ── 补充指标行 ── */
.sub-kpi-row {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  margin-bottom: 12px;
}
@media (max-width: 1200px) { .sub-kpi-row { grid-template-columns: repeat(3, 1fr); } }
.sub-card {
  background: rgba(20,40,70,0.5);
  border: 1px solid rgba(63,140,255,0.12);
  border-radius: 10px;
  padding: 10px 14px;
}
.sub-label { font-size: 12px; color: #7090bb; margin-bottom: 4px; }
.sub-number { font-size: 20px; font-weight: 700; color: #cfdefa; }
.sub-number.good { color: #52c41a; }
.sub-number.bad { color: #ff4d4f; }

/* ── 布局：两列 ── */
.two-columns {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 12px;
}
@media (max-width: 900px) { .two-columns { grid-template-columns: 1fr; } }

/* ── 卡片 ── */
.chart-card {
  background: rgba(14,30,60,0.7);
  border: 1px solid rgba(63,140,255,0.15);
  border-radius: 12px;
  padding: 14px 16px;
  margin-bottom: 12px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.card-header h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #cfdefa;
}
.card-header span {
  font-size: 12px;
  color: #7090bb;
}

/* ── 图表容器 ── */
.chart-container { height: 200px; width: 100%; }
.mid-chart { height: 240px !important; }

/* ── 表格 ── */
.table-wrapper { overflow-x: auto; }
.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}
.data-table th {
  background: rgba(63,140,255,0.1);
  color: #7ecbff;
  padding: 8px 10px;
  text-align: left;
  font-weight: 500;
  border-bottom: 1px solid rgba(63,140,255,0.2);
}
.data-table td {
  padding: 7px 10px;
  border-bottom: 1px solid rgba(255,255,255,0.05);
  color: #cfdefa;
}
.data-table tr:hover td { background: rgba(63,140,255,0.06); }

/* ── 脚注 ── */
.footer-note {
  text-align: center;
  color: #546680;
  font-size: 12px;
  padding: 12px 0 4px;
  border-top: 1px solid rgba(255,255,255,0.05);
  margin-top: 8px;
}
</style>
