<template>
  <div class="ods-monitor">
    <!-- Header -->
    <div class="page-header">
      <h2>数据中心接入层 (D1/D2)</h2>
      <div class="header-actions">
        <el-tag :type="dorisStatus.dorisAvailable ? 'success' : 'warning'" size="large">
          {{ dorisStatus.dorisAvailable ? 'Doris 已连接' : 'Mock 模式' }}
        </el-tag>
        <el-button type="primary" :loading="refreshing" @click="refreshAll">刷新数据</el-button>
      </div>
    </div>

    <!-- Doris 状态卡片 -->
    <el-row :gutter="16" class="status-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background:#67c23a20"><el-icon style="color:#67c23a" size="28"><Connection /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ dorisStatus.mode }}</div>
            <div class="stat-label">数据源模式</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background:#409eff20"><el-icon style="color:#409eff" size="28"><DataLine /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ etlStatusList.length }}</div>
            <div class="stat-label">ODS 同步任务</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background:#e6a23c20"><el-icon style="color:#e6a23c" size="28"><TrendCharts /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ salesTrend.length }}</div>
            <div class="stat-label">销售趋势数据点</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background:#f56c6c20"><el-icon style="color:#f56c6c" size="28"><Box /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ inventoryABC.length }}</div>
            <div class="stat-label">库存ABC分类SKU</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab 页面 -->
    <el-tabs v-model="activeTab" class="main-tabs">

      <!-- ETL 同步状态 -->
      <el-tab-pane label="ETL 同步状态" name="etl">
        <el-card>
          <template #header>
            <div class="card-head">
              <span>ODS 表同步状态</span>
              <div>
                <el-button size="small" type="success" :loading="etlLoading" @click="triggerFullEtl">全量同步</el-button>
                <el-button size="small" type="primary" :loading="etlLoading" @click="triggerIncrementalEtl">增量同步</el-button>
              </div>
            </div>
          </template>
          <el-table :data="etlStatusList" border stripe>
            <el-table-column prop="tableName" label="ODS 表名" min-width="200" />
            <el-table-column prop="syncType" label="同步策略" width="100">
              <template #default="{ row }">
                <el-tag :type="row.syncType === 'FULL' ? 'warning' : 'success'" size="small">{{ row.syncType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="frequency" label="同步频率" width="120" />
            <el-table-column prop="lastSyncTime" label="最后同步时间" width="180" />
            <el-table-column prop="rowCount" label="行数" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'OK' ? 'success' : 'danger'" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <!-- ETL 操作按钮 -->
          <div class="etl-actions">
            <el-button @click="triggerDwdRefresh">刷新 DWD 宽表</el-button>
            <el-button @click="triggerDwsRefresh">刷新 DWS 汇总</el-button>
            <el-alert v-if="!dorisStatus.dorisAvailable" title="当前为 Mock 模式，ETL 操作仅在 Doris 连接后有效" type="warning" :closable="false" style="margin-top:12px" />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 销售趋势分析 -->
      <el-tab-pane label="销售趋势 (ODS)" name="sales">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-card>
              <template #header>
                <div class="card-head">
                  <span>销售日趋势</span>
                  <div>
                    <el-select v-model="salesDays" size="small" style="width:120px;margin-right:8px" @change="loadSalesTrend">
                      <el-option label="近7天" :value="7" />
                      <el-option label="近30天" :value="30" />
                      <el-option label="近90天" :value="90" />
                    </el-select>
                  </div>
                </div>
              </template>
              <div ref="salesChartRef" style="height:280px"></div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="16" style="margin-top:16px">
          <el-col :span="12">
            <el-card>
              <template #header><span>销售概览（本月 vs 上月）</span></template>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="本月销售额">{{ formatAmount(salesOverview.currentMonth) }}</el-descriptions-item>
                <el-descriptions-item label="上月销售额">{{ formatAmount(salesOverview.lastMonth) }}</el-descriptions-item>
                <el-descriptions-item label="本月订单数">{{ salesOverview.currentOrderCount }}</el-descriptions-item>
                <el-descriptions-item label="环比增长">
                  <el-tag :type="(salesOverview.growthRate || 0) >= 0 ? 'success' : 'danger'">
                    {{ salesOverview.growthRate }}%
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header><span>商品销售 TOP 10</span></template>
              <el-table :data="productTop" size="small" height="200">
                <el-table-column type="index" label="#" width="40" />
                <el-table-column prop="productName" label="商品名称" />
                <el-table-column prop="totalAmount" label="销售额" width="100">
                  <template #default="{ row }">{{ formatAmount(row.totalAmount) }}</template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 库存分析 -->
      <el-tab-pane label="库存分析 (ODS)" name="inventory">
        <el-row :gutter="16">
          <el-col :span="14">
            <el-card>
              <template #header><span>库存 ABC 分类</span></template>
              <el-table :data="inventoryABC" border stripe height="320">
                <el-table-column prop="productName" label="商品名称" />
                <el-table-column prop="abcClass" label="ABC类" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.abcClass === 'A' ? 'danger' : row.abcClass === 'B' ? 'warning' : 'info'">{{ row.abcClass }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="outboundQty" label="近30天出库" width="110" />
                <el-table-column prop="availableQty" label="可用库存" width="100" />
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="10">
            <el-card>
              <template #header><span>按仓库库存分布</span></template>
              <div ref="inventoryChartRef" style="height:320px"></div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 采购分析 -->
      <el-tab-pane label="采购分析 (ODS)" name="purchase">
        <el-card>
          <template #header><span>供应商采购排名 TOP 20</span></template>
          <el-table :data="supplierRank" border stripe>
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="supplierName" label="供应商" />
            <el-table-column prop="totalAmount" label="采购金额" width="130">
              <template #default="{ row }">{{ formatAmount(row.totalAmount) }}</template>
            </el-table-column>
            <el-table-column prop="orderCount" label="订单数" width="100" />
            <el-table-column prop="avgAmount" label="均单金额" width="120">
              <template #default="{ row }">{{ formatAmount(row.avgAmount) }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- DWS 汇总层 -->
      <el-tab-pane label="DWS 汇总层" name="dws">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-card>
              <template #header>
                <div class="card-head">
                  <span>月度销售汇总</span>
                  <el-input v-model="dwsMonth" placeholder="如 2026-04" size="small" style="width:140px" clearable @change="loadDwsSales" />
                </div>
              </template>
              <el-table :data="dwsSalesMonth" border stripe>
                <el-table-column prop="month" label="月份" width="100" />
                <el-table-column prop="legalEntity" label="法人主体" />
                <el-table-column prop="category" label="品类" />
                <el-table-column prop="salesAmount" label="销售额" width="120">
                  <template #default="{ row }">{{ formatAmount(row.salesAmount) }}</template>
                </el-table-column>
                <el-table-column prop="grossMargin" label="毛利率" width="100">
                  <template #default="{ row }">{{ row.grossMargin }}%</template>
                </el-table-column>
                <el-table-column prop="avgOrderAmount" label="客单价" width="100">
                  <template #default="{ row }">{{ formatAmount(row.avgOrderAmount) }}</template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const BASE = '/api'
const activeTab = ref('etl')
const refreshing = ref(false)
const etlLoading = ref(false)
const salesDays = ref(30)
const dwsMonth = ref('')

// State
const dorisStatus = reactive({ dorisAvailable: false, mode: 'Mock', message: '' })
const etlStatusList = ref<any[]>([])
const salesTrend = ref<any[]>([])
const salesOverview = reactive<any>({})
const productTop = ref<any[]>([])
const inventoryABC = ref<any[]>([])
const inventoryByWarehouse = ref<any[]>([])
const supplierRank = ref<any[]>([])
const dwsSalesMonth = ref<any[]>([])

// Chart refs
const salesChartRef = ref<HTMLElement | null>(null)
const inventoryChartRef = ref<HTMLElement | null>(null)

function formatAmount(val: any) {
  if (val == null) return '-'
  return '¥' + Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 0 })
}

async function get(url: string, params?: any) {
  try {
    const res = await axios.get(BASE + url, { params })
    return res.data?.data
  } catch { return null }
}

async function post(url: string) {
  try {
    const res = await axios.post(BASE + url)
    return res.data
  } catch { return null }
}

async function loadDorisStatus() {
  const data = await get('/analytics/status')
  if (data) Object.assign(dorisStatus, data)
}

async function loadEtlStatus() {
  const data = await get('/analytics/etl/status')
  if (data && Array.isArray(data) && data.length > 0) {
    etlStatusList.value = data
  } else {
    etlStatusList.value = buildMockEtlStatus()
  }
}

function buildMockEtlStatus() {
  const tables = [
    { tableName: 'ods_tb_product', syncType: 'FULL', frequency: '每天 01:00', status: 'OK' },
    { tableName: 'ods_tb_warehouse', syncType: 'FULL', frequency: '每天 01:00', status: 'OK' },
    { tableName: 'ods_tb_supplier', syncType: 'FULL', frequency: '每天 01:00', status: 'OK' },
    { tableName: 'ods_tb_stock', syncType: 'FULL', frequency: '每30分钟', status: 'OK' },
    { tableName: 'ods_tb_sales_order', syncType: 'INC', frequency: '每1小时', status: 'OK' },
    { tableName: 'ods_tb_purchase_order', syncType: 'INC', frequency: '每1小时', status: 'OK' },
    { tableName: 'ods_tb_member', syncType: 'INC', frequency: '每10分钟', status: 'OK' },
    { tableName: 'ods_tb_behavior_log', syncType: 'STREAM', frequency: '准实时', status: 'OK' },
  ]
  const now = new Date().toLocaleString('zh-CN')
  return tables.map(t => ({ ...t, lastSyncTime: now, rowCount: Math.floor(Math.random() * 50000 + 1000) }))
}

async function loadSalesTrend() {
  const data = await get('/analytics/sales/trend', { days: salesDays.value })
  if (data) salesTrend.value = data
  await nextTick()
  renderSalesChart()
}

async function loadSalesOverview() {
  const data = await get('/analytics/sales/overview')
  if (data) Object.assign(salesOverview, data)
}

async function loadProductTop() {
  const data = await get('/analytics/sales/top-products', { topN: 10 })
  if (data) productTop.value = data
}

async function loadInventoryABC() {
  const data = await get('/analytics/inventory/abc')
  if (data) inventoryABC.value = data
}

async function loadInventoryByWarehouse() {
  const data = await get('/analytics/inventory/by-warehouse')
  if (data) inventoryByWarehouse.value = data
  await nextTick()
  renderInventoryChart()
}

async function loadSupplierRank() {
  const data = await get('/analytics/purchase/supplier-rank')
  if (data) supplierRank.value = data
}

async function loadDwsSales() {
  const data = await get('/analytics/dws/sales-month', { month: dwsMonth.value || undefined })
  if (data) dwsSalesMonth.value = data
}

async function triggerFullEtl() {
  etlLoading.value = true
  const res = await post('/analytics/etl/trigger/full')
  etlLoading.value = false
  if (res?.data?.status === 'SUCCESS') ElMessage.success('全量同步完成')
  else ElMessage.warning(res?.message || '全量同步（Mock模式无实际效果）')
}

async function triggerIncrementalEtl() {
  etlLoading.value = true
  const res = await post('/analytics/etl/trigger/incremental')
  etlLoading.value = false
  if (res?.data?.status === 'SUCCESS') ElMessage.success('增量同步完成')
  else ElMessage.warning(res?.message || '增量同步（Mock模式无实际效果）')
}

async function triggerDwdRefresh() {
  const res = await post('/analytics/etl/trigger/dwd')
  ElMessage.info(res?.message || 'DWD刷新请求已发送')
}

async function triggerDwsRefresh() {
  const res = await post('/analytics/etl/trigger/dws')
  ElMessage.info(res?.message || 'DWS刷新请求已发送')
}

async function refreshAll() {
  refreshing.value = true
  await Promise.all([
    loadDorisStatus(), loadEtlStatus(), loadSalesTrend(),
    loadSalesOverview(), loadProductTop(),
    loadInventoryABC(), loadInventoryByWarehouse(),
    loadSupplierRank(), loadDwsSales()
  ])
  refreshing.value = false
  ElMessage.success('数据已刷新')
}

// Simple chart rendering with CSS bars (no ECharts dependency)
function renderSalesChart() {
  const el = salesChartRef.value
  if (!el || salesTrend.value.length === 0) return
  const data = [...salesTrend.value].reverse().slice(-30)
  const maxAmt = Math.max(...data.map((d: any) => Number(d.total_amount || d.totalAmount || 0)))
  const html = `<div style="display:flex;align-items:flex-end;gap:4px;height:240px;padding:8px">
    ${data.map((d: any) => {
      const amt = Number(d.total_amount || d.totalAmount || 0)
      const h = maxAmt > 0 ? Math.max(4, Math.round((amt / maxAmt) * 200)) : 4
      const date = String(d.stat_date || d.statDate || '').slice(5)
      return `<div style="flex:1;display:flex;flex-direction:column;align-items:center;gap:2px">
        <div style="font-size:9px;color:#999">¥${(amt/10000).toFixed(0)}w</div>
        <div style="width:100%;height:${h}px;background:linear-gradient(180deg,#409eff,#79bbff);border-radius:2px 2px 0 0"></div>
        <div style="font-size:9px;color:#666;writing-mode:vertical-lr">${date}</div>
      </div>`
    }).join('')}
  </div>`
  el.innerHTML = html
}

function renderInventoryChart() {
  const el = inventoryChartRef.value
  if (!el) return
  const data = inventoryByWarehouse.value.slice(0, 8)
  if (data.length === 0) {
    el.innerHTML = '<div style="text-align:center;padding:40px;color:#999">暂无数据（Doris未连接）</div>'
    return
  }
  const maxQty = Math.max(...data.map((d: any) => Number(d.totalQty || d.total_quantity || 0)))
  const html = `<div style="padding:12px">
    ${data.map((d: any) => {
      const qty = Number(d.totalQty || d.total_quantity || 0)
      const pct = maxQty > 0 ? Math.round((qty / maxQty) * 100) : 0
      return `<div style="margin-bottom:10px">
        <div style="display:flex;justify-content:space-between;font-size:12px;margin-bottom:2px">
          <span>${d.warehouseName || d.warehouse_name || '仓库'}</span><span>${qty}</span>
        </div>
        <div style="background:#eee;border-radius:4px;height:10px">
          <div style="background:#409eff;width:${pct}%;height:100%;border-radius:4px"></div>
        </div>
      </div>`
    }).join('')}
  </div>`
  el.innerHTML = html
}

onMounted(async () => {
  await refreshAll()
})
</script>

<style scoped>
.ods-monitor { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; font-size: 20px; color: #303133; }
.header-actions { display: flex; gap: 12px; align-items: center; }
.status-row { margin-bottom: 20px; }
.stat-card .el-card__body { display: flex; align-items: center; gap: 16px; padding: 16px; }
.stat-icon { width: 52px; height: 52px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-value { font-size: 22px; font-weight: 700; color: #303133; }
.stat-label { font-size: 12px; color: #909399; margin-top: 2px; }
.main-tabs { margin-top: 0; }
.card-head { display: flex; justify-content: space-between; align-items: center; }
.etl-actions { margin-top: 12px; display: flex; gap: 8px; flex-wrap: wrap; align-items: center; }
</style>
