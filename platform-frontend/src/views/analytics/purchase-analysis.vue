<template>
  <div class="analytics-page">
    <!-- 头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">
          <el-icon class="title-icon"><ShoppingCart /></el-icon>
          采购分析
        </h2>
        <el-tag :type="dorisAvailable ? 'success' : 'warning'" size="small">
          {{ dorisAvailable ? 'Doris OLAP' : 'Mock 数据' }}
        </el-tag>
      </div>
      <div class="header-right">
        <template v-if="activeTab === 'supplier'">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            size="small"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width:230px"
            @change="loadSupplierData"
          />
        </template>
        <template v-if="activeTab === 'forecast'">
          <el-select v-model="forecastCatCode" placeholder="全部品类" clearable size="small" style="width:140px" @change="loadForecastData">
            <el-option v-for="c in forecastCatList" :key="c.value" :label="c.label" :value="c.value" />
          </el-select>
        </template>
        <el-button size="small" :icon="Refresh" :loading="loading" @click="handleRefresh">刷新</el-button>
      </div>
    </div>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="main-tabs" @tab-change="onTabChange">
      <el-tab-pane label="供应商分析" name="supplier" />
      <el-tab-pane label="2026采购量预测" name="forecast" />
    </el-tabs>

    <!-- ============================== 供应商分析 ============================== -->
    <template v-if="activeTab === 'supplier'">
      <el-row :gutter="16" class="kpi-row">
        <el-col :span="6" v-for="kpi in kpiList" :key="kpi.key">
          <div class="kpi-card" :class="kpi.cls">
            <div class="kpi-label">{{ kpi.label }}</div>
            <div class="kpi-value">{{ kpi.value }}</div>
            <div class="kpi-sub">{{ kpi.sub }}</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :span="14">
          <div class="chart-card">
            <div class="chart-title">供应商采购金额 TOP 10</div>
            <div ref="supplierBarRef" class="chart-area"></div>
          </div>
        </el-col>
        <el-col :span="10">
          <div class="chart-card">
            <div class="chart-title">采购商品类型分布</div>
            <div ref="categoryPieRef" class="chart-area"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :span="16">
          <div class="chart-card table-card">
            <div class="chart-title">供应商综合评估</div>
            <el-table :data="supplierTableData" size="small" stripe class="data-table" height="200">
              <el-table-column label="排名" type="index" width="50" align="center" />
              <el-table-column label="供应商" prop="supplierName" show-overflow-tooltip />
              <el-table-column label="采购金额" prop="purchaseAmountStr" align="right" width="110" />
              <el-table-column label="订单数" prop="orderCount" align="right" width="80" />
              <el-table-column label="采购占比" align="right" width="90">
                <template #default="{ row }">
                  <span class="ratio-text">{{ row.ratio }}%</span>
                </template>
              </el-table-column>
              <el-table-column label="评级" width="70" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.grade === 'S' ? 'danger' : row.grade === 'A' ? 'warning' : 'info'" size="small">{{ row.grade }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-title">月度采购趋势</div>
            <div ref="monthTrendRef" class="chart-area"></div>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- ============================== 2026采购量预测 ============================== -->
    <template v-if="activeTab === 'forecast'">
      <!-- KPI 年度汇总 -->
      <el-row :gutter="16" class="kpi-row">
        <el-col :span="6" v-for="kpi in forecastKpiList" :key="kpi.key">
          <div class="kpi-card" :class="kpi.cls">
            <div class="kpi-label">{{ kpi.label }}</div>
            <div class="kpi-value">{{ kpi.value }}</div>
            <div class="kpi-sub">{{ kpi.sub }}</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <!-- 月度折线图 -->
        <el-col :span="16">
          <div class="chart-card" style="height:320px">
            <div class="chart-title">2026年月度采购量预测（吨/件）</div>
            <div ref="forecastLineRef" class="chart-area"></div>
          </div>
        </el-col>
        <!-- 品类占比饼图 -->
        <el-col :span="8">
          <div class="chart-card" style="height:320px">
            <div class="chart-title">2026年品类采购金额占比</div>
            <div ref="forecastPieRef" class="chart-area"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <!-- 年度明细表 -->
        <el-col :span="24">
          <div class="chart-card table-card" style="height:auto;padding-bottom:14px">
            <div class="chart-title" style="margin-bottom:10px">
              2026年品类采购量汇总
              <el-tag size="small" type="info" style="margin-left:8px">BOM展开计算 · 真实预测结果</el-tag>
            </div>
            <el-table :data="forecastSummaryData" size="small" stripe class="data-table" border>
              <el-table-column label="品类" min-width="130">
                <template #default="{ row }">{{ catLabel(row.category) }}</template>
              </el-table-column>
              <el-table-column label="年度销售额" align="right" width="130">
                <template #default="{ row }">¥{{ fmtAmt(row.annual_forecast_amount) }}</template>
              </el-table-column>
              <el-table-column label="原料采购额" align="right" width="130">
                <template #default="{ row }">¥{{ fmtAmt(row.annual_purchase_amount) }}</template>
              </el-table-column>
              <el-table-column label="采购/销售比" align="right" width="110">
                <template #default="{ row }">
                  <span :style="{ color: (row.purchase_ratio || 0) > 85 ? '#e8684a' : '#5ad8a6' }">
                    {{ row.purchase_ratio != null ? row.purchase_ratio + '%' : (row.annual_forecast_amount > 0 ? (row.annual_purchase_amount / row.annual_forecast_amount * 100).toFixed(1) + '%' : '-') }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="参考均价(元/kg)" prop="avg_ref_price" align="right" width="140">
                <template #default="{ row }">{{ Number(row.avg_ref_price || 0).toFixed(1) }}</template>
              </el-table-column>
              <el-table-column label="同比增长" align="right" width="100">
                <template #default="{ row }">
                  <span :style="{ color: (row.yoy_growth_rate || 0) >= 0 ? '#5ad8a6' : '#e8684a' }">
                    {{ row.yoy_growth_rate != null ? '+' + (Number(row.yoy_growth_rate) * 100).toFixed(1) + '%' : '-' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="数据来源" align="center" width="90">
                <template #default="{ row }">
                  <el-tag size="small" :type="row.mock ? 'warning' : 'success'">{{ row.mock ? 'Mock' : 'Doris' }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>

      <!-- 原材料采购明细 -->
      <el-row :gutter="16" class="chart-row">
        <el-col :span="24">
          <div class="chart-card table-card" style="height:auto;padding-bottom:14px">
            <div class="chart-title" style="margin-bottom:10px">
              2026年原材料净采购量明细（完整版）
              <el-tag size="small" type="success" style="margin-left:8px">B1-B5采购计划 · 历史销售融合</el-tag>
              <el-tag size="small" type="info" style="margin-left:6px">共{{ materialDetailData.length }}项</el-tag>
              <span style="font-size:12px;color:#888;margin-left:16px">
                总采购额：¥{{ fmtAmt(materialDetailData.reduce((s, r) => s + (r.purchase_amount || 0), 0)) }}
              </span>
            </div>
            <el-table :data="materialDetailData" size="small" stripe class="data-table" border>
              <el-table-column label="类型" align="center" width="72">
                <template #default="{ row }">
                  <el-tag
                    :type="row.material_type === '肉类原料' ? 'danger' : row.material_type === '辅材' ? 'warning' : 'info'"
                    size="small" style="font-size:10px">
                    {{ row.material_type || '原料' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="原材料名称" min-width="150" prop="material_name" />
              <el-table-column label="用于品类/用途" min-width="150" prop="usage_category" />
              <el-table-column label="净采购量" align="right" width="130">
                <template #default="{ row }">
                  <span v-if="row.material_type === '肉类原料'">
                    {{ Number(row.net_qty_ton || 0).toFixed(1) }} 吨
                    <span style="font-size:10px;color:#888">({{ Number(row.net_qty_kg || 0).toLocaleString() }}kg)</span>
                  </span>
                  <span v-else>
                    {{ Number(row.net_qty_kg || 0).toLocaleString() }}
                    <span style="font-size:10px;color:#888"> {{ row.unit || '个' }}</span>
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="单价" align="right" width="110">
                <template #default="{ row }">
                  {{ Number(row.ref_price || 0).toFixed(2) }}
                  <span style="font-size:10px;color:#888">元/{{ row.material_type === '肉类原料' ? 'kg' : row.unit || '个' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="采购额(万元)" align="right" width="120">
                <template #default="{ row }">
                  <span style="color:#f6bd16;font-weight:600">{{ Number(row.purchase_amount_wan || 0).toFixed(1) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="占比" align="right" width="100">
                <template #default="{ row }">
                  <div style="display:flex;align-items:center;gap:4px">
                    <div style="flex:1;height:6px;background:#1e2d45;border-radius:3px">
                      <div :style="{ width: Math.min(row.pct_of_total, 100) + '%', height: '100%', background: row.material_type === '肉类原料' ? '#d44f4f' : row.material_type === '辅材' ? '#e6a23c' : '#909399', borderRadius: '3px' }"></div>
                    </div>
                    <span style="font-size:11px;color:#aaa;width:34px;text-align:right">{{ row.pct_of_total }}%</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="说明" min-width="160" prop="remark" show-overflow-tooltip />
            </el-table>
            <div style="margin-top:10px;padding:0 4px;font-size:12px;color:#888;line-height:1.8">
              <span style="color:#d44f4f">■ 肉类原料</span>：基于B1月度采购头数计划（3-12月精确头数 + 1-2月春节旺季推算），按出胴体重量折算净采购kg；
              <span style="color:#e6a23c">■ 辅材</span>：来自B4辅材年度采购计划（热缩袋/外箱/标签等），按Q1 60%/Q2 30%/Q4 10%分批采购；
              <span style="color:#909399">■ 调料</span>：来自B5调料年度采购计划（矿盐/孜然/辣子面/红枣/枸杞/姜粉），旺季前提前2倍备货。
            </div>
          </div>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ShoppingCart, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getSupplierRank, getDorisStatus,
  getPurchaseForecast2026, getPurchaseForecastSummary, getPurchaseMaterialDetail
} from '../../api/analytics'

const loading = ref(false)
const dorisAvailable = ref(false)
const activeTab = ref('supplier')

// -------- 供应商 Tab --------
const dateRange = ref<string[]>([])
const supplierData = ref<any[]>([])
const supplierBarRef = ref<HTMLElement>()
const categoryPieRef = ref<HTMLElement>()
const monthTrendRef = ref<HTMLElement>()
let supplierBarChart: echarts.ECharts | null = null
let categoryPieChart: echarts.ECharts | null = null
let monthTrendChart: echarts.ECharts | null = null

// -------- 预测 Tab --------
const forecastCatCode = ref('')
const forecastRaw = ref<any[]>([])
const forecastSummaryData = ref<any[]>([])
const materialDetailData = ref<any[]>([])
const forecastLineRef = ref<HTMLElement>()
const forecastPieRef = ref<HTMLElement>()
let forecastLineChart: echarts.ECharts | null = null
let forecastPieChart: echarts.ECharts | null = null

// 从汇总数据中提取品类列表（category 字段可能是英文 code，转成中文显示）
const forecastCatList = computed(() => {
  return [...new Set(forecastSummaryData.value.map((d: any) => d.category as string))]
    .map(code => ({ value: code, label: catLabel(code) }))
})

// 预测 KPI
const forecastKpiList = computed(() => {
  const summary = forecastSummaryData.value
  const totalAmt = summary.reduce((s: number, d: any) => s + Number(d.annual_purchase_amount || 0), 0)
  const totalQty = summary.reduce((s: number, d: any) => s + Number(d.annual_purchase_qty || 0), 0)
  const catCount = summary.length
  const topCat = summary[0]
  return [
    { key: 'amt', label: '2026全年采购总额', value: '¥' + fmtAmt(totalAmt), sub: '预测值', cls: 'kpi-blue' },
    { key: 'qty', label: '2026全年采购总量', value: totalQty.toLocaleString() + ' 件', sub: '预测值', cls: 'kpi-green' },
    { key: 'cat', label: '涉及品类数', value: catCount + ' 个', sub: 'ADS数据', cls: 'kpi-orange' },
    { key: 'top', label: '最大品类', value: topCat ? catLabel(topCat.category) : '-', sub: '¥' + fmtAmt(topCat?.annual_purchase_amount || 0), cls: 'kpi-purple' }
  ]
})

// 品类代码 → 中文名称映射（兼容英文 code 和中文 category）
const CAT_LABEL: Record<string, string> = {
  fresh_beef:           '冷鲜牛肉',
  fresh_lamb:           '冷鲜羊肉',
  fresh_vegetable:      '生鲜蔬菜',
  giftbox_beef:         '礼盒-牛肉礼盒',
  giftbox_lamb:         '礼盒-羊肉礼盒',
  processed_beef_patty: '调理牛肉饼',
  lamb_skewer:          '调理羊肉串',
  cooked_halal:         '熟食卤味',
  snack:                '小食品',
  other:                '其他',
  // 真实品类名称（Python脚本计算结果）
  '羊肉类礼盒':  '羊肉类礼盒',
  '冷鲜羊肉':   '冷鲜羊肉',
  '冷鲜牛肉':   '冷鲜牛肉',
  '牛肉类礼盒':  '牛肉类礼盒',
  '熟食及其他':  '熟食及其他',
  '鸡肉类礼盒':  '鸡肉类礼盒',
  '果蔬类':     '果蔬类',
}
function catLabel(code: string): string {
  return CAT_LABEL[code] || code
}

function fmtAmt(v: number | string) {
  const n = Number(v || 0)
  return n >= 10000 ? (n / 10000).toFixed(1) + '万' : n.toFixed(0)
}

// ---- 供应商 KPI ----
const kpiList = computed(() => {
  const total = supplierData.value.reduce((s: number, d: any) => s + (d.purchaseAmount || d.total_amount || 0), 0)
  const count = supplierData.value.length
  const top1 = supplierData.value[0]
  const top1Share = total > 0 && top1 ? (((top1.purchaseAmount || top1.total_amount || 0) / total) * 100).toFixed(1) : '0'
  const avgAmount = count > 0 ? total / count : 0
  return [
    { key: 'total', label: '采购总额', value: '¥' + fmtAmt(total), sub: '周期内合计', cls: 'kpi-blue' },
    { key: 'count', label: '有效供应商', value: count + ' 家', sub: '参与采购', cls: 'kpi-green' },
    { key: 'top1', label: 'Top1占比', value: top1Share + '%', sub: top1?.supplierName || top1?.supplier_name || '-', cls: 'kpi-orange' },
    { key: 'avg', label: '户均采购', value: '¥' + fmtAmt(avgAmount), sub: '每供应商均值', cls: 'kpi-purple' }
  ]
})

const supplierTableData = computed(() => {
  const total = supplierData.value.reduce((s: number, d: any) => s + (d.purchaseAmount || d.total_amount || 0), 0)
  return supplierData.value.slice(0, 20).map((d: any, i: number) => {
    const amount = d.purchaseAmount || d.total_amount || 0
    const ratio = total > 0 ? ((amount / total) * 100).toFixed(1) : '0'
    const grade = i === 0 ? 'S' : i < 3 ? 'A' : i < 8 ? 'B' : 'C'
    return {
      ...d,
      supplierName: d.supplierName || d.supplier_name || d.supplier,
      purchaseAmountStr: '¥' + fmtAmt(amount),
      ratio, grade,
      orderCount: d.orderCount || d.order_count || Math.round(amount / 3000)
    }
  })
})

// =================== Tab change ===================
function onTabChange(tab: string) {
  if (tab === 'forecast') {
    if (forecastSummaryData.value.length === 0) {
      loadForecastData()
    } else {
      // 数据已有但图表容器刚变为可见，需要重新渲染
      nextTick(() => {
        renderForecastLine()
        renderForecastPie()
      })
    }
  } else if (tab === 'supplier') {
    nextTick(() => {
      renderSupplierBar()
      renderCategoryPie()
      renderMonthTrend()
    })
  }
}

function handleRefresh() {
  if (activeTab.value === 'supplier') loadSupplierData()
  else loadForecastData()
}

// =================== Supplier ===================
async function loadSupplierData() {
  loading.value = true
  try {
    await loadSupplierRank()
    renderMonthTrend()
    renderCategoryPie()
  } finally { loading.value = false }
}

async function loadSupplierRank() {
  try {
    const [start, end] = dateRange.value || []
    const res: any = await getSupplierRank(start, end)
    supplierData.value = res.data?.length ? res.data : mockSupplierData()
    renderSupplierBar()
  } catch {
    supplierData.value = mockSupplierData()
    renderSupplierBar()
  }
}

// =================== Forecast ===================
async function loadForecastData() {
  loading.value = true
  try {
    const [res1, res2, res3] = await Promise.all([
      getPurchaseForecast2026(forecastCatCode.value || undefined),
      getPurchaseForecastSummary(),
      getPurchaseMaterialDetail()
    ])
    forecastRaw.value = (res1 as any).data || []
    forecastSummaryData.value = (res2 as any).data || []
    materialDetailData.value = (res3 as any).data || []
    // 只有 forecast tab 当前可见时才渲染图表，否则 onTabChange 切换时补渲染
    if (activeTab.value === 'forecast') {
      await nextTick()
      renderForecastLine()
      renderForecastPie()
    }
  } catch (e) {
    console.error('loadForecastData error', e)
  } finally { loading.value = false }
}

function renderForecastLine() {
  if (!forecastLineRef.value) return
  if (!forecastLineChart || forecastLineChart.isDisposed()) forecastLineChart = echarts.init(forecastLineRef.value)

  // 按品类分组，字段：category / ym / net_purchase_qty
  const catMap: Record<string, number[]> = {}
  const months: string[] = []
  for (const row of forecastRaw.value) {
    const m = row.ym as string
    if (!months.includes(m)) months.push(m)
    if (!catMap[row.category]) catMap[row.category] = []
  }
  months.sort()

  for (const cat of Object.keys(catMap)) {
    catMap[cat] = months.map(m => {
      const r = forecastRaw.value.find((x: any) => x.ym === m && x.category === cat)
      return r ? Number(r.net_purchase_qty || r.purchase_qty || 0) : 0
    })
  }

  const colors = ['#9270ca', '#5b8ff9', '#5ad8a6', '#f6bd16', '#e8684a', '#ff9845', '#269a99', '#78d3f8', '#ff6b6b', '#feca57']
  const series = Object.entries(catMap).map(([cat, data], i) => ({
    name: catLabel(cat),
    type: 'line',
    data,
    smooth: true,
    lineStyle: { color: colors[i % colors.length], width: 2 },
    symbol: 'circle', symbolSize: 4,
    itemStyle: { color: colors[i % colors.length] }
  }))

  forecastLineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 0, textStyle: { color: '#ccc', fontSize: 11 } },
    grid: { top: 36, bottom: 0, left: 10, right: 10, containLabel: true },
    xAxis: { type: 'category', data: months.map(m => m.slice(5) + '月'), axisLabel: { color: '#aaa', fontSize: 10 }, axisLine: { lineStyle: { color: '#333' } } },
    yAxis: { type: 'value', axisLabel: { color: '#aaa', fontSize: 10, formatter: (v: number) => v >= 10000 ? (v / 1000) + 'k' : v }, splitLine: { lineStyle: { color: '#222' } } },
    series
  })
}

function renderForecastPie() {
  if (!forecastPieRef.value) return
  if (!forecastPieChart || forecastPieChart.isDisposed()) forecastPieChart = echarts.init(forecastPieRef.value)

  const data = forecastSummaryData.value.map((d: any) => ({
    name: catLabel(d.category),
    value: Number(d.annual_purchase_amount || 0)
  }))

  forecastPieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
    legend: { orient: 'vertical', right: 4, top: 'center', textStyle: { color: '#ccc', fontSize: 11 } },
    series: [{
      type: 'pie', radius: ['42%', '68%'], center: ['38%', '50%'],
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 12, fontWeight: 'bold' } },
      data,
      itemStyle: { borderRadius: 5, borderColor: '#141d30', borderWidth: 2 }
    }],
    color: ['#9270ca', '#5b8ff9', '#5ad8a6', '#f6bd16', '#e8684a', '#ff9845', '#269a99']
  })
}

// =================== Supplier chart renders ===================
function renderSupplierBar() {
  if (!supplierBarRef.value) return
  if (!supplierBarChart || supplierBarChart.isDisposed()) supplierBarChart = echarts.init(supplierBarRef.value)
  const top10 = supplierData.value.slice(0, 10)
  const names = top10.map((d: any) => d.supplierName || d.supplier_name || d.supplier).reverse()
  const values = top10.map((d: any) => +(d.purchaseAmount || d.total_amount || 0).toFixed(0)).reverse()
  supplierBarChart.setOption({
    tooltip: { trigger: 'axis', formatter: (p: any) => `${p[0].name}<br/>采购额：¥${p[0].value.toLocaleString()}` },
    grid: { top: 8, bottom: 0, left: 10, right: 60, containLabel: true },
    xAxis: { type: 'value', axisLabel: { color: '#aaa', formatter: (v: number) => v >= 10000 ? (v / 10000) + '万' : v }, splitLine: { lineStyle: { color: '#222' } } },
    yAxis: { type: 'category', data: names, axisLabel: { color: '#ccc', fontSize: 11 } },
    series: [{
      type: 'bar', data: values, barMaxWidth: 20,
      itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0, colorStops: [{ offset: 0, color: '#9270ca' }, { offset: 1, color: '#5b8ff9' }] }, borderRadius: [0, 4, 4, 0] },
      label: { show: true, position: 'right', color: '#ccc', fontSize: 10, formatter: (p: any) => p.value >= 10000 ? (p.value / 10000).toFixed(1) + '万' : p.value }
    }]
  })
}

function renderCategoryPie() {
  if (!categoryPieRef.value) return
  if (!categoryPieChart || categoryPieChart.isDisposed()) categoryPieChart = echarts.init(categoryPieRef.value)
  const data = mockCategoryData()
  categoryPieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
    legend: { orient: 'vertical', right: 4, top: 'center', textStyle: { color: '#ccc', fontSize: 11 } },
    series: [{
      type: 'pie', radius: ['42%', '68%'], center: ['38%', '50%'],
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 12, fontWeight: 'bold' } },
      data: data.map((item: any) => ({ name: item.name, value: item.value })),
      itemStyle: { borderRadius: 5, borderColor: '#141d30', borderWidth: 2 }
    }],
    color: ['#9270ca', '#5b8ff9', '#5ad8a6', '#f6bd16', '#e8684a']
  })
}

function renderMonthTrend() {
  if (!monthTrendRef.value) return
  if (!monthTrendChart || monthTrendChart.isDisposed()) monthTrendChart = echarts.init(monthTrendRef.value)
  const months = ['10月', '11月', '12月', '1月', '2月', '3月']
  const amounts = [820000, 950000, 1380000, 780000, 620000, 1050000]
  monthTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { top: 12, bottom: 0, left: 10, right: 10, containLabel: true },
    xAxis: { type: 'category', data: months, axisLabel: { color: '#aaa', fontSize: 10 }, axisLine: { lineStyle: { color: '#333' } } },
    yAxis: { type: 'value', axisLabel: { color: '#aaa', fontSize: 10, formatter: (v: number) => v >= 10000 ? (v / 10000) + '万' : v }, splitLine: { lineStyle: { color: '#222' } } },
    series: [{
      type: 'line', data: amounts, smooth: true,
      lineStyle: { color: '#9270ca', width: 2 },
      areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(146,112,202,0.4)' }, { offset: 1, color: 'rgba(146,112,202,0.02)' }] } },
      symbol: 'circle', symbolSize: 5, itemStyle: { color: '#9270ca' }
    }]
  })
}

function mockSupplierData() {
  const suppliers = ['新疆农林牧副集团', '伊犁蜂业有限公司', '阿克苏苹果合作社', '吐鲁番葡萄园', '若羌枣业公司', '库尔勒香梨合作社', '哈密瓜产销联合体', '昆仑雪菊种植园', '博乐干果贸易', '精河枸杞基地', '温宿苹果基地', '巴楚留兰香']
  return suppliers.map((name, i) => ({
    supplierName: name,
    purchaseAmount: Math.round((12 - i) * 85000 + Math.random() * 20000),
    orderCount: Math.round((12 - i) * 8 + Math.random() * 5)
  }))
}

function mockCategoryData() {
  return [
    { name: '干果坚果', value: 385000 }, { name: '水果鲜品', value: 290000 },
    { name: '农产品', value: 178000 }, { name: '蜂产品', value: 142000 }, { name: '畜牧产品', value: 98000 }
  ]
}

async function checkDoris() {
  try {
    const res: any = await getDorisStatus()
    dorisAvailable.value = res.data?.dorisAvailable ?? false
  } catch { dorisAvailable.value = false }
}

onMounted(async () => {
  await checkDoris()
  // 两个 Tab 的数据并行预加载，避免切换时才加载或刷新后无数据
  loadSupplierData()
  loadForecastData()
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  supplierBarChart?.dispose(); categoryPieChart?.dispose(); monthTrendChart?.dispose()
  forecastLineChart?.dispose(); forecastPieChart?.dispose()
})
function handleResize() {
  supplierBarChart?.resize(); categoryPieChart?.resize(); monthTrendChart?.resize()
  forecastLineChart?.resize(); forecastPieChart?.resize()
}
</script>

<style scoped>
.analytics-page { padding: 16px; background: #0d1421; min-height: 100%; color: #e0e0e0; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.header-left { display: flex; align-items: center; gap: 10px; }
.header-right { display: flex; align-items: center; gap: 8px; }
.page-title { font-size: 18px; font-weight: 600; color: #fff; margin: 0; display: flex; align-items: center; gap: 6px; }
.title-icon { color: #9270ca; font-size: 20px; }

.main-tabs { margin-bottom: 12px; }
:deep(.el-tabs__nav-wrap::after) { background-color: #1e2d45; }
:deep(.el-tabs__item) { color: #aaa; }
:deep(.el-tabs__item.is-active) { color: #9270ca; }
:deep(.el-tabs__active-bar) { background-color: #9270ca; }

.kpi-row { margin-bottom: 16px; }
.kpi-card { border-radius: 10px; padding: 16px 20px; }
.kpi-label { font-size: 12px; color: #aaa; margin-bottom: 6px; }
.kpi-value { font-size: 24px; font-weight: 700; color: #fff; margin-bottom: 4px; }
.kpi-sub { font-size: 11px; color: #666; }
.kpi-blue { background: linear-gradient(135deg, #141d30, #1a2b4a); border-left: 3px solid #5b8ff9; }
.kpi-green { background: linear-gradient(135deg, #141d30, #0f2a1e); border-left: 3px solid #5ad8a6; }
.kpi-orange { background: linear-gradient(135deg, #141d30, #2d1f0f); border-left: 3px solid #f6bd16; }
.kpi-purple { background: linear-gradient(135deg, #141d30, #221a3a); border-left: 3px solid #9270ca; }

.chart-row { margin-bottom: 16px; }
.chart-card { background: #141d30; border-radius: 10px; padding: 14px 16px; height: 280px; display: flex; flex-direction: column; }
.table-card { height: 260px; }
.chart-title { font-size: 14px; font-weight: 600; color: #ccc; margin-bottom: 10px; }
.chart-area { flex: 1; min-height: 0; }
.ratio-text { color: #f6bd16; font-weight: 600; }

:deep(.el-table) { background: transparent !important; color: #ccc; }
:deep(.el-table th) { background: #1a2540 !important; color: #aaa; font-size: 12px; }
:deep(.el-table tr) { background: transparent !important; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background: rgba(255,255,255,0.03) !important; }
:deep(.el-table td) { border-bottom: 1px solid #1e2d45 !important; font-size: 12px; }
</style>
