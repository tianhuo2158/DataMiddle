<template>
  <div class="holiday-forecast-page">
    <!-- 头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">
          <el-icon class="title-icon"><Calendar /></el-icon>
          节日需求预测
        </h2>
        <el-tag :type="mockMode ? 'warning' : 'success'" size="small">
          {{ mockMode ? 'Mock 数据' : 'Doris OLAP' }}
        </el-tag>
        <span class="update-hint">基于历史3年同期销售数据</span>
      </div>
      <div class="header-right">
        <el-select v-model="selectedHoliday" size="small" style="width:160px;margin-right:8px" @change="loadAll">
          <el-option v-for="h in holidays" :key="h.value" :label="h.label" :value="h.value" />
        </el-select>
        <el-button size="small" :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
      </div>
    </div>

    <!-- KPI 汇总卡片 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :span="6">
        <div class="kpi-card kpi-blue">
          <div class="kpi-icon-wrap"><el-icon :size="22"><ShoppingCart /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">预测SKU总数</div>
            <div class="kpi-value">{{ adviceData.total_sku_count || 0 }}</div>
            <div class="kpi-sub">有效预测品项</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card kpi-green">
          <div class="kpi-icon-wrap"><el-icon :size="22"><CircleCheck /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">高置信度SKU</div>
            <div class="kpi-value">{{ adviceData.high_confidence_count || 0 }}</div>
            <div class="kpi-sub">置信度 HIGH</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card kpi-orange">
          <div class="kpi-icon-wrap"><el-icon :size="22"><Coin /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">预测备货总值</div>
            <div class="kpi-value">{{ formatAmount(adviceData.total_forecast_value) }}</div>
            <div class="kpi-sub">万元</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="kpi-card kpi-purple">
          <div class="kpi-icon-wrap"><el-icon :size="22"><Warning /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">安全库存缓冲</div>
            <div class="kpi-value">{{ adviceData.recommended_stock_buffer || '15%' }}</div>
            <div class="kpi-sub">建议备货比例</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <!-- 历史节日销售趋势 -->
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">历史节日销售趋势（近3年）</div>
          <div ref="historyChartRef" class="chart-body" style="height:280px"></div>
        </div>
      </el-col>
      <!-- 月度销售峰值对比 -->
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">月度销售峰值对比（近2年）</div>
          <div ref="comparisonChartRef" class="chart-body" style="height:280px"></div>
        </div>
      </el-col>
    </el-row>

    <!-- SKU 预测明细表 -->
    <div class="table-card">
      <div class="table-header">
        <span class="table-title">SKU 需求预测明细</span>
        <el-tag type="info" size="small">{{ selectedHolidayLabel }}</el-tag>
        <span class="table-hint">备货日期: {{ adviceData.forecast_date }}</span>
        <el-button size="small" type="primary" plain style="margin-left:auto" @click="exportForecast">导出预测</el-button>
      </div>
      <el-table
        :data="forecastList"
        :loading="loading"
        size="small"
        stripe
        border
        style="width:100%"
      >
        <el-table-column label="商品编码" prop="product_code" width="100" />
        <el-table-column label="商品名称" prop="product_name" min-width="180" />
        <el-table-column label="去年同期" prop="last_year_qty" width="90" align="right">
          <template #default="{ row }">
            <span>{{ (row.last_year_qty || 0).toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column label="预测需求量" prop="forecast_qty" width="110" align="right">
          <template #default="{ row }">
            <span class="forecast-qty">{{ (row.forecast_qty || 0).toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column label="同比增长" prop="growth_rate" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.growth_rate >= 0 ? 'success' : 'danger'" size="small">
              {{ row.growth_rate >= 0 ? '+' : '' }}{{ (row.growth_rate * 100).toFixed(1) }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="置信度" prop="confidence" width="80" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.confidence === 'HIGH' ? 'success' : row.confidence === 'MEDIUM' ? 'warning' : 'info'"
              size="small"
            >{{ row.confidence }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="参考单价" prop="avg_price" width="90" align="right">
          <template #default="{ row }">
            {{ row.avg_price ? '¥' + Number(row.avg_price).toFixed(2) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="预计货值" width="110" align="right">
          <template #default="{ row }">
            <span class="forecast-value">
              {{ row.avg_price ? '¥' + (row.forecast_qty * row.avg_price).toLocaleString(undefined, {maximumFractionDigits: 0}) : '-' }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 备货建议 -->
    <div class="advice-card" v-if="adviceData.suggest">
      <el-icon style="color:#409eff;margin-right:8px"><InfoFilled /></el-icon>
      <span>{{ adviceData.suggest }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { Refresh, Calendar, ShoppingCart, CircleCheck, Coin, Warning, InfoFilled } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const BASE = '/api/analytics'

const loading = ref(false)
const mockMode = ref(false)

const holidays = [
  { label: '春节', value: 'Spring Festival' },
  { label: '古尔邦节', value: 'Qurban Festival' },
  { label: '中秋节', value: 'Mid-Autumn' },
  { label: '国庆节', value: 'National Day' },
  { label: '元旦', value: "New Year's Day" },
]
const selectedHoliday = ref('Spring Festival')
const selectedHolidayLabel = computed(() => {
  const h = holidays.find(h => h.value === selectedHoliday.value)
  return h ? h.label : selectedHoliday.value
})

const historyList = ref([])
const forecastList = ref([])
const comparisonList = ref([])
const adviceData = ref({})

const historyChartRef = ref(null)
const comparisonChartRef = ref(null)
let historyChart = null
let comparisonChart = null

const formatAmount = (val) => {
  if (!val) return '0'
  return (val / 10000).toFixed(1)
}

async function loadAll() {
  loading.value = true
  try {
    const [histRes, foreRes, compRes, advRes] = await Promise.all([
      axios.get(`${BASE}/forecast/holiday-history`, { params: { holiday: selectedHoliday.value, years: 3 } }),
      axios.get(`${BASE}/forecast/holiday-demand`, { params: { holiday: selectedHoliday.value } }),
      axios.get(`${BASE}/forecast/holiday-comparison`),
      axios.get(`${BASE}/forecast/stock-advice`, { params: { holiday: selectedHoliday.value } }),
    ])
    historyList.value = histRes.data?.data || []
    forecastList.value = foreRes.data?.data || []
    comparisonList.value = compRes.data?.data || []
    adviceData.value = advRes.data?.data || {}
    mockMode.value = !!(histRes.data?.message?.includes('Mock'))
    await nextTick()
    renderHistoryChart()
    renderComparisonChart()
  } catch (e) {
    ElMessage.error('加载失败: ' + (e.message || e))
  } finally {
    loading.value = false
  }
}

function renderHistoryChart() {
  if (!historyChartRef.value) return
  if (!historyChart) historyChart = echarts.init(historyChartRef.value)
  const years = historyList.value.map(r => String(r.year))
  const amounts = historyList.value.map(r => Number(r.total_amount || 0))
  const counts = historyList.value.map(r => Number(r.order_count || 0))
  historyChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['销售金额', '订单数'], top: 4, textStyle: { fontSize: 12 } },
    xAxis: { type: 'category', data: years, axisLabel: { color: '#666' } },
    yAxis: [
      { type: 'value', name: '金额(元)', axisLabel: { formatter: v => (v / 10000).toFixed(0) + 'w' } },
      { type: 'value', name: '订单数', splitLine: { show: false } }
    ],
    series: [
      {
        name: '销售金额', type: 'bar', data: amounts, yAxisIndex: 0,
        itemStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'#409eff'},{offset:1,color:'#79bbff'}]) },
        barMaxWidth: 60, label: { show: true, position: 'top', formatter: p => (p.value/10000).toFixed(1) + 'w', fontSize: 11 }
      },
      {
        name: '订单数', type: 'line', data: counts, yAxisIndex: 1,
        smooth: true, lineStyle: { color: '#67c23a', width: 2 },
        itemStyle: { color: '#67c23a' }, symbol: 'circle', symbolSize: 6
      }
    ],
    grid: { left: 60, right: 60, top: 50, bottom: 30 }
  })
}

function renderComparisonChart() {
  if (!comparisonChartRef.value) return
  if (!comparisonChart) comparisonChart = echarts.init(comparisonChartRef.value)
  const months = comparisonList.value.map(r => r.month)
  const amounts = comparisonList.value.map(r => Number(r.total_amount || 0))
  comparisonChart.setOption({
    tooltip: { trigger: 'axis', formatter: params => {
      const p = params[0]
      return `${p.name}<br/>销售额: ¥${(p.value/10000).toFixed(1)}w`
    }},
    xAxis: { type: 'category', data: months, axisLabel: { rotate: 30, color: '#666', fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { formatter: v => (v/10000).toFixed(0) + 'w' } },
    series: [{
      type: 'bar',
      data: amounts.map((v, i) => ({
        value: v,
        itemStyle: {
          color: v > 1000000 ? '#e6a23c' : v > 700000 ? '#409eff' : '#909399'
        }
      })),
      barMaxWidth: 40,
      markLine: {
        data: [{ type: 'average', name: '均值' }],
        lineStyle: { color: '#f56c6c', type: 'dashed' },
        label: { formatter: p => '均值: ' + (p.value/10000).toFixed(1) + 'w' }
      }
    }],
    grid: { left: 55, right: 20, top: 20, bottom: 60 }
  })
}

function exportForecast() {
  const rows = [['商品编码', '商品名称', '去年同期', '预测需求量', '同比增长', '置信度', '参考单价', '预计货值']]
  forecastList.value.forEach(r => {
    rows.push([
      r.product_code, r.product_name, r.last_year_qty, r.forecast_qty,
      ((r.growth_rate || 0) * 100).toFixed(1) + '%', r.confidence,
      r.avg_price || '', r.avg_price ? (r.forecast_qty * r.avg_price).toFixed(0) : ''
    ])
  })
  const csv = rows.map(r => r.join(',')).join('\n')
  const blob = new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `holiday-forecast-${selectedHoliday.value}-${new Date().toISOString().slice(0,10)}.csv`
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(() => { loadAll() })
</script>

<style scoped>
.holiday-forecast-page { padding: 16px; background: #f0f2f5; min-height: 100vh; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.header-left { display: flex; align-items: center; gap: 10px; }
.page-title { margin: 0; font-size: 18px; font-weight: 600; color: #1a1a2e; display: flex; align-items: center; gap: 6px; }
.title-icon { color: #409eff; }
.update-hint { font-size: 12px; color: #909399; }
.header-right { display: flex; align-items: center; }

.kpi-row { margin-bottom: 16px; }
.kpi-card {
  background: #fff; border-radius: 10px; padding: 16px;
  display: flex; align-items: center; gap: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,.06); transition: transform .2s;
}
.kpi-card:hover { transform: translateY(-2px); }
.kpi-icon-wrap {
  width: 44px; height: 44px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.kpi-blue .kpi-icon-wrap { background: #ecf5ff; color: #409eff; }
.kpi-green .kpi-icon-wrap { background: #f0f9eb; color: #67c23a; }
.kpi-orange .kpi-icon-wrap { background: #fdf6ec; color: #e6a23c; }
.kpi-purple .kpi-icon-wrap { background: #f5f0ff; color: #9c27b0; }
.kpi-label { font-size: 12px; color: #909399; margin-bottom: 4px; }
.kpi-value { font-size: 22px; font-weight: 700; color: #1a1a2e; line-height: 1.2; }
.kpi-sub { font-size: 11px; color: #c0c4cc; margin-top: 2px; }

.chart-row { margin-bottom: 16px; }
.chart-card { background: #fff; border-radius: 10px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,.06); }
.chart-title { font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 8px; }
.chart-body { width: 100%; }

.table-card { background: #fff; border-radius: 10px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,.06); margin-bottom: 16px; }
.table-header { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.table-title { font-size: 14px; font-weight: 600; color: #303133; }
.table-hint { font-size: 12px; color: #909399; }
.forecast-qty { font-weight: 600; color: #409eff; }
.forecast-value { font-weight: 600; color: #e6a23c; }

.advice-card {
  background: #ecf5ff; border: 1px solid #d9ecff; border-radius: 8px;
  padding: 12px 16px; display: flex; align-items: flex-start; font-size: 13px; color: #303133;
}
</style>
