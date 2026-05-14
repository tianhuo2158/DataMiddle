<template>
  <div class="analytics-page">
    <!-- 头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">
          <el-icon class="title-icon"><Box /></el-icon>
          库存分析
        </h2>
        <el-tag :type="dorisAvailable ? 'success' : 'warning'" size="small">
          {{ dorisAvailable ? 'Doris OLAP' : 'Mock 数据' }}
        </el-tag>
      </div>
      <el-button size="small" :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :span="6" v-for="kpi in kpiList" :key="kpi.key">
        <div class="kpi-card" :class="kpi.cls">
          <div class="kpi-icon-wrap"><el-icon :size="22"><component :is="kpi.icon" /></el-icon></div>
          <div class="kpi-right">
            <div class="kpi-label">{{ kpi.label }}</div>
            <div class="kpi-value">{{ kpi.value }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <!-- ABC 分类环形图 -->
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">库存 ABC 分类（近30天出库）</div>
          <div ref="abcChartRef" class="chart-area"></div>
          <div class="abc-legend">
            <div class="abc-item" v-for="item in abcLegend" :key="item.key">
              <span class="abc-dot" :style="{ background: item.color }"></span>
              <span class="abc-name">{{ item.key }}类</span>
              <span class="abc-desc">{{ item.desc }}</span>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 仓库库存分布 -->
      <el-col :span="16">
        <div class="chart-card">
          <div class="chart-title">各仓库库存分布</div>
          <div ref="warehouseChartRef" class="chart-area" style="height:220px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <!-- ABC 详情表格 -->
      <el-col :span="14">
        <div class="chart-card table-card">
          <div class="chart-title">ABC 分类明细</div>
          <el-table :data="abcTableData" size="small" stripe class="data-table" height="200">
            <el-table-column label="商品名称" prop="productName" show-overflow-tooltip />
            <el-table-column label="商品编码" prop="productCode" width="120" />
            <el-table-column label="30天出库量" prop="outbound30Days" width="110" align="right" />
            <el-table-column label="分类" prop="abcClass" width="70" align="center">
              <template #default="{ row }">
                <el-tag :type="row.abcClass === 'A' ? 'danger' : row.abcClass === 'B' ? 'warning' : 'info'" size="small">{{ row.abcClass }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="当前库存" prop="currentStock" width="90" align="right" />
          </el-table>
        </div>
      </el-col>

      <!-- 库存健康度 -->
      <el-col :span="10">
        <div class="chart-card">
          <div class="chart-title">仓库健康指标</div>
          <div class="health-list">
            <div class="health-item" v-for="item in warehouseHealth" :key="item.name">
              <div class="health-header">
                <span class="health-name">{{ item.name }}</span>
                <span class="health-rate" :class="item.rate >= 80 ? 'good' : item.rate >= 60 ? 'warn' : 'bad'">
                  {{ item.rate }}%
                </span>
              </div>
              <el-progress
                :percentage="item.rate"
                :color="item.rate >= 80 ? '#5ad8a6' : item.rate >= 60 ? '#f6bd16' : '#e8684a'"
                :stroke-width="6"
                :show-text="false"
              />
              <div class="health-sub">可用: {{ item.available.toLocaleString() }} / 总计: {{ item.total.toLocaleString() }}</div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Box, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getInventoryABC, getInventoryByWarehouse, getDorisStatus } from '../../api/analytics'
import axios from 'axios'

const loading = ref(false)
const dorisAvailable = ref(false)
const abcData = ref<any[]>([])
const warehouseData = ref<any[]>([])

const abcChartRef = ref<HTMLElement>()
const warehouseChartRef = ref<HTMLElement>()
let abcChart: echarts.ECharts | null = null
let warehouseChart: echarts.ECharts | null = null

const abcLegend = [
  { key: 'A', color: '#e8684a', desc: '高价值（Top 20%，占80%出库）' },
  { key: 'B', color: '#f6bd16', desc: '中价值（次20%，占15%出库）' },
  { key: 'C', color: '#5b8ff9', desc: '低价值（其余60%，占5%出库）' }
]

// KPI 数据
const kpiList = computed(() => {
  const total = abcData.value.length
  const aCount = abcData.value.filter((d: any) => d.abcClass === 'A').length
  const bCount = abcData.value.filter((d: any) => d.abcClass === 'B').length
  const cCount = abcData.value.filter((d: any) => d.abcClass === 'C').length
  const totalStock = warehouseData.value.reduce((s: number, d: any) => s + (d.totalStock || d.totalQty || 0), 0)
  return [
    { key: 'total', label: 'SKU 总数', value: total + ' 个', cls: 'kpi-blue', icon: 'DataLine' },
    { key: 'a', label: 'A类SKU', value: aCount + ' 个', cls: 'kpi-red', icon: 'Warning' },
    { key: 'b', label: 'B类SKU', value: bCount + ' 个', cls: 'kpi-yellow', icon: 'Odometer' },
    { key: 'c', label: '总在库数量', value: totalStock.toLocaleString(), cls: 'kpi-green', icon: 'Box' }
  ]
})

const abcTableData = computed(() => abcData.value.slice(0, 50))

const warehouseHealth = computed(() => {
  return warehouseData.value.map((d: any) => {
    const total = d.totalStock || d.totalQty || 0
    const available = d.availableStock || d.availableQty || 0
    const rate = total > 0 ? Math.round((available / total) * 100) : 0
    return { name: d.warehouseName || d.warehouse, total, available, rate }
  })
})

async function loadAll() {
  loading.value = true
  try {
    await Promise.all([checkDoris(), loadABC(), loadWarehouse()])
  } finally {
    loading.value = false
  }
}

async function checkDoris() {
  try {
    const res: any = await getDorisStatus()
    dorisAvailable.value = res.data?.dorisAvailable ?? false
  } catch { dorisAvailable.value = false }
}

async function loadABC() {
  try {
    const res: any = await getInventoryABC()
    const dorisData = res.data
    if (dorisData && dorisData.length > 0) {
      abcData.value = dorisData
    } else {
      // 降级到 MySQL 库存列表，按可用库存自动分 ABC 类
      const r: any = await axios.get('/api/inventory/stock/page', { params: { pageNum: 1, pageSize: 200 } })
      const records = r.data?.data?.records || r.data?.data?.items || []
      if (records.length > 0) {
        const sorted = [...records].sort((a: any, b: any) => (b.availableQty || b.availableQuantity || 0) - (a.availableQty || a.availableQuantity || 0))
        const total = sorted.length
        abcData.value = sorted.map((d: any, i: number) => ({
          productName: d.productName || d.name || `商品${i + 1}`,
          productCode: d.productCode || d.code || '',
          abcClass: i < Math.ceil(total * 0.2) ? 'A' : i < Math.ceil(total * 0.4) ? 'B' : 'C',
          outbound30Days: Number(d.outboundQty || d.outbound30Days || 0),
          currentStock: Number(d.availableQty || d.availableQuantity || d.currentStock || 0)
        }))
      } else {
        abcData.value = mockABCData()
      }
    }
    renderABC()
  } catch {
    try {
      const r: any = await axios.get('/api/inventory/stock/page', { params: { pageNum: 1, pageSize: 200 } })
      const records = r.data?.data?.records || r.data?.data?.items || []
      if (records.length > 0) {
        const sorted = [...records].sort((a: any, b: any) => (b.availableQty || 0) - (a.availableQty || 0))
        const total = sorted.length
        abcData.value = sorted.map((d: any, i: number) => ({
          productName: d.productName || `商品${i + 1}`,
          productCode: d.productCode || '',
          abcClass: i < Math.ceil(total * 0.2) ? 'A' : i < Math.ceil(total * 0.4) ? 'B' : 'C',
          outbound30Days: 0,
          currentStock: Number(d.availableQty || 0)
        }))
      } else {
        abcData.value = mockABCData()
      }
    } catch {
      abcData.value = mockABCData()
    }
    renderABC()
  }
}

async function loadWarehouse() {
  try {
    const res: any = await getInventoryByWarehouse()
    const dorisData = res.data
    if (dorisData && dorisData.length > 0) {
      warehouseData.value = dorisData
    } else {
      // 降级到 MySQL inventory/report/distribution 接口
      const r: any = await axios.get('/api/inventory/report/distribution', { params: { dimension: 'BY_WAREHOUSE' } })
      const items = r.data?.warehouseDistribution || r.data?.distributions || []
      warehouseData.value = items.length > 0
        ? items.map((d: any) => ({
            warehouseName: d.warehouseName || d.warehouse || d.warehouseCode,
            totalStock: Number(d.totalQuantity || d.totalQty || d.totalStock || 0),
            availableStock: Number(d.availableQuantity || d.availableQty || d.availableStock || 0),
            lockedStock: Number(d.lockedQuantity || d.lockedQty || d.lockedStock || 0)
          }))
        : mockWarehouseData()
    }
    renderWarehouse()
  } catch {
    try {
      const r: any = await axios.get('/api/inventory/report/distribution', { params: { dimension: 'BY_WAREHOUSE' } })
      const items = r.data?.warehouseDistribution || r.data?.distributions || []
      warehouseData.value = items.length > 0
        ? items.map((d: any) => ({
            warehouseName: d.warehouseName || d.warehouse || d.warehouseCode,
            totalStock: Number(d.totalQuantity || d.totalQty || d.totalStock || 0),
            availableStock: Number(d.availableQuantity || d.availableQty || d.availableStock || 0),
            lockedStock: Number(d.lockedQuantity || d.lockedQty || d.lockedStock || 0)
          }))
        : mockWarehouseData()
    } catch {
      warehouseData.value = mockWarehouseData()
    }
    renderWarehouse()
  }
}

function renderABC() {
  if (!abcChartRef.value) return
  if (!abcChart) abcChart = echarts.init(abcChartRef.value)
  const aCount = abcData.value.filter((d: any) => d.abcClass === 'A').length
  const bCount = abcData.value.filter((d: any) => d.abcClass === 'B').length
  const cCount = abcData.value.filter((d: any) => d.abcClass === 'C').length
  abcChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} SKU ({d}%)' },
    series: [{
      type: 'pie', radius: ['50%', '75%'], center: ['50%', '48%'],
      label: { show: true, color: '#ccc', formatter: '{b}\n{d}%', fontSize: 12 },
      labelLine: { lineStyle: { color: '#555' } },
      data: [
        { name: 'A类', value: aCount, itemStyle: { color: '#e8684a' } },
        { name: 'B类', value: bCount, itemStyle: { color: '#f6bd16' } },
        { name: 'C类', value: cCount, itemStyle: { color: '#5b8ff9' } }
      ],
      itemStyle: { borderRadius: 4, borderColor: '#141d30', borderWidth: 2 }
    }]
  })
}

function renderWarehouse() {
  if (!warehouseChartRef.value) return
  if (!warehouseChart) warehouseChart = echarts.init(warehouseChartRef.value)
  const names = warehouseData.value.map((d: any) => d.warehouseName || d.warehouse)
  const total = warehouseData.value.map((d: any) => d.totalStock || d.totalQty || 0)
  const available = warehouseData.value.map((d: any) => d.availableStock || d.availableQty || 0)
  const locked = warehouseData.value.map((d: any) => d.lockedStock || d.lockedQty || 0)
  warehouseChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['可用库存', '锁定库存'], top: 0, textStyle: { color: '#ccc' } },
    grid: { top: 32, bottom: 0, left: 10, right: 20, containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { color: '#ccc', fontSize: 11 } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#222' } }, axisLabel: { color: '#aaa' } },
    series: [
      { name: '可用库存', type: 'bar', stack: 'total', data: available, barMaxWidth: 40, itemStyle: { color: '#5b8ff9', borderRadius: [0, 0, 0, 0] } },
      { name: '锁定库存', type: 'bar', stack: 'total', data: locked, barMaxWidth: 40, itemStyle: { color: '#f6bd16', borderRadius: [4, 4, 0, 0] } }
    ]
  })
}

// Mock 数据
function mockABCData() {
  const names = ['新疆大枣礼盒', '优质核桃仁', '有机苹果汁', '牛肉干大礼包', '蜂蜜礼盒', '干果混合装', '玫瑰花茶', '黑枸杞原浆', '骆驼奶粉', '巴旦木礼包', '葡萄干精品', '枸杞精装', '红枣切片', '开心果', '腰果仁']
  return names.map((name, i) => ({
    productName: name, productCode: `P${String(i + 1).padStart(4, '0')}`,
    abcClass: i < 3 ? 'A' : i < 7 ? 'B' : 'C',
    outbound30Days: Math.round((15 - i) * 200 + Math.random() * 100),
    currentStock: Math.round(Math.random() * 5000 + 200)
  }))
}

function mockWarehouseData() {
  return [
    { warehouseName: '乌鲁木齐总仓', totalStock: 48620, availableStock: 38900, lockedStock: 9720 },
    { warehouseName: '上海前置仓', totalStock: 12350, availableStock: 9800, lockedStock: 2550 },
    { warehouseName: '北京前置仓', totalStock: 9870, availableStock: 7600, lockedStock: 2270 },
    { warehouseName: '广州前置仓', totalStock: 8940, availableStock: 7200, lockedStock: 1740 },
    { warehouseName: '成都虚拟仓', totalStock: 5230, availableStock: 4800, lockedStock: 430 }
  ]
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  abcChart?.dispose()
  warehouseChart?.dispose()
})
function handleResize() {
  abcChart?.resize()
  warehouseChart?.resize()
}
</script>

<style scoped>
.analytics-page { padding: 16px; background: #0d1421; min-height: 100%; color: #e0e0e0; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.header-left { display: flex; align-items: center; gap: 10px; }
.page-title { font-size: 18px; font-weight: 600; color: #fff; margin: 0; display: flex; align-items: center; gap: 6px; }
.title-icon { color: #5ad8a6; font-size: 20px; }

.kpi-row { margin-bottom: 16px; }
.kpi-card { border-radius: 10px; padding: 14px 18px; display: flex; align-items: center; gap: 14px; }
.kpi-icon-wrap { width: 44px; height: 44px; border-radius: 10px; display: flex; align-items: center; justify-content: center; }
.kpi-blue { background: linear-gradient(135deg, #141d30, #1a2b4a); }
.kpi-blue .kpi-icon-wrap { background: rgba(91,143,249,0.15); color: #5b8ff9; }
.kpi-red { background: linear-gradient(135deg, #141d30, #2d1a1a); }
.kpi-red .kpi-icon-wrap { background: rgba(232,104,74,0.15); color: #e8684a; }
.kpi-yellow { background: linear-gradient(135deg, #141d30, #2a2010); }
.kpi-yellow .kpi-icon-wrap { background: rgba(246,189,22,0.15); color: #f6bd16; }
.kpi-green { background: linear-gradient(135deg, #141d30, #0f2a1e); }
.kpi-green .kpi-icon-wrap { background: rgba(90,216,166,0.15); color: #5ad8a6; }
.kpi-label { font-size: 12px; color: #aaa; margin-bottom: 4px; }
.kpi-value { font-size: 22px; font-weight: 700; color: #fff; }

.chart-row { margin-bottom: 16px; }
.chart-card { background: #141d30; border-radius: 10px; padding: 14px 16px; min-height: 300px; display: flex; flex-direction: column; }
.table-card { min-height: 260px; }
.chart-title { font-size: 14px; font-weight: 600; color: #ccc; margin-bottom: 10px; }
.chart-area { flex: 1; min-height: 0; height: 180px; }

.abc-legend { display: flex; flex-direction: column; gap: 6px; margin-top: 8px; }
.abc-item { display: flex; align-items: center; gap: 8px; font-size: 12px; }
.abc-dot { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
.abc-name { color: #fff; font-weight: 600; width: 28px; }
.abc-desc { color: #aaa; }

.health-list { display: flex; flex-direction: column; gap: 14px; padding-top: 4px; }
.health-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
.health-name { font-size: 13px; color: #ccc; }
.health-rate { font-size: 14px; font-weight: 700; }
.good { color: #5ad8a6; }
.warn { color: #f6bd16; }
.bad { color: #e8684a; }
.health-sub { font-size: 11px; color: #666; margin-top: 3px; }

:deep(.el-table) { background: transparent !important; color: #ccc; }
:deep(.el-table th) { background: #1a2540 !important; color: #aaa; font-size: 12px; }
:deep(.el-table tr) { background: transparent !important; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background: rgba(255,255,255,0.03) !important; }
:deep(.el-table td) { border-bottom: 1px solid #1e2d45 !important; font-size: 12px; }
:deep(.el-progress-bar__outer) { background: #1e2d45; }
</style>
