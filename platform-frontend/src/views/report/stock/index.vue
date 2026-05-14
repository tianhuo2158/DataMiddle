<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" type="border-card" class="report-tabs">

      <!-- 库存成本分析 -->
      <el-tab-pane label="成本分析" name="cost">
        <div class="tab-content">
          <el-form :model="costQuery" inline class="query-form">
            <el-form-item label="仓库ID"><el-input v-model="costQuery.warehouseId" placeholder="仓库ID" clearable style="width:120px" /></el-form-item>
            <el-form-item label="法人主体"><el-input v-model="costQuery.legalEntityId" placeholder="法人主体ID" clearable style="width:130px" /></el-form-item>
            <el-form-item label="分组维度">
              <el-select v-model="costQuery.groupBy" style="width:130px">
                <el-option label="按商品" value="product" />
                <el-option label="按分类" value="category" />
                <el-option label="按仓库" value="warehouse" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadCost" :loading="costLoading">查询</el-button>
            </el-form-item>
          </el-form>

          <el-row :gutter="16" class="summary-row" v-if="costData.summary">
            <el-col :span="8">
              <el-card class="summary-card">
                <div class="summary-value">¥{{ formatNum(costData.summary.totalCost) }}</div>
                <div class="summary-label">库存总成本</div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="summary-card">
                <div class="summary-value">{{ formatNum(costData.summary.totalQuantity) }}</div>
                <div class="summary-label">库存总数量</div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="summary-card">
                <div class="summary-value">¥{{ formatNum(costData.summary.avgUnitCost) }}</div>
                <div class="summary-label">平均单价</div>
              </el-card>
            </el-col>
          </el-row>

          <el-table :data="costData.details || []" v-loading="costLoading" border stripe class="report-table">
            <el-table-column prop="groupKey" label="分组" width="200" />
            <el-table-column prop="productName" label="商品名称" min-width="150" />
            <el-table-column prop="quantity" label="数量" width="100" align="right" />
            <el-table-column prop="unitCost" label="单价(¥)" width="110" align="right">
              <template #default="{ row }">{{ formatNum(row.unitCost) }}</template>
            </el-table-column>
            <el-table-column prop="totalCost" label="总成本(¥)" width="130" align="right">
              <template #default="{ row }">{{ formatNum(row.totalCost) }}</template>
            </el-table-column>
            <el-table-column prop="costRatio" label="成本占比" width="110" align="right">
              <template #default="{ row }">
                <el-progress :percentage="+(row.costRatio * 100).toFixed(1)" :stroke-width="8" />
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 库存分布分析 -->
      <el-tab-pane label="分布分析" name="distribution">
        <div class="tab-content">
          <el-form :model="distQuery" inline class="query-form">
            <el-form-item label="仓库ID"><el-input v-model="distQuery.warehouseId" placeholder="仓库ID" clearable style="width:120px" /></el-form-item>
            <el-form-item label="分析维度">
              <el-select v-model="distQuery.dimension" style="width:130px">
                <el-option label="按仓库" value="warehouse" />
                <el-option label="按商品分类" value="category" />
                <el-option label="按品牌" value="brand" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadDist" :loading="distLoading">查询</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="distData.items || []" v-loading="distLoading" border stripe class="report-table">
            <el-table-column prop="dimensionKey" label="维度" width="180" />
            <el-table-column prop="dimensionName" label="名称" min-width="150" />
            <el-table-column prop="productCount" label="商品种类" width="110" align="right" />
            <el-table-column prop="totalQuantity" label="总数量" width="110" align="right" />
            <el-table-column prop="quantityRatio" label="数量占比" width="120" align="right">
              <template #default="{ row }">{{ row.quantityRatio != null ? (row.quantityRatio * 100).toFixed(1) + '%' : '-' }}</template>
            </el-table-column>
            <el-table-column prop="totalValue" label="库存价值(¥)" width="130" align="right">
              <template #default="{ row }">{{ formatNum(row.totalValue) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 滞销分析 -->
      <el-tab-pane label="滞销分析" name="slowMoving">
        <div class="tab-content">
          <el-form :model="slowQuery" inline class="query-form">
            <el-form-item label="仓库ID"><el-input v-model="slowQuery.warehouseId" placeholder="仓库ID" clearable style="width:120px" /></el-form-item>
            <el-form-item label="滞销天数(≥)">
              <el-input-number v-model="slowQuery.slowDays" :min="1" :max="365" style="width:130px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadSlow" :loading="slowLoading">查询</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="slowData || []" v-loading="slowLoading" border stripe class="report-table">
            <el-table-column prop="productCode" label="商品编码" width="150" />
            <el-table-column prop="productName" label="商品名称" min-width="160" />
            <el-table-column prop="currentQty" label="当前库存" width="110" align="right" />
            <el-table-column prop="lastOutDate" label="最后出库日期" width="140" />
            <el-table-column prop="slowDays" label="滞销天数" width="110" align="right" />
            <el-table-column prop="riskLevel" label="风险等级" width="110">
              <template #default="{ row }">
                <el-tag :type="riskTagType(row.riskLevel)">{{ row.riskLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="stockValue" label="库存价值(¥)" width="130" align="right">
              <template #default="{ row }">{{ formatNum(row.stockValue) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 周转率分析 -->
      <el-tab-pane label="周转率" name="turnover">
        <div class="tab-content">
          <el-form :model="turnoverQuery" inline class="query-form">
            <el-form-item label="仓库ID"><el-input v-model="turnoverQuery.warehouseId" placeholder="仓库ID" clearable style="width:120px" /></el-form-item>
            <el-form-item label="开始日期">
              <el-date-picker v-model="turnoverQuery.startDate" type="date" value-format="YYYY-MM-DD" style="width:150px" />
            </el-form-item>
            <el-form-item label="结束日期">
              <el-date-picker v-model="turnoverQuery.endDate" type="date" value-format="YYYY-MM-DD" style="width:150px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadTurnover" :loading="turnoverLoading">查询</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="turnoverData || []" v-loading="turnoverLoading" border stripe class="report-table">
            <el-table-column prop="productCode" label="商品编码" width="150" />
            <el-table-column prop="productName" label="商品名称" min-width="160" />
            <el-table-column prop="avgStock" label="平均库存" width="110" align="right" />
            <el-table-column prop="totalOut" label="总出库量" width="110" align="right" />
            <el-table-column prop="turnoverRate" label="周转率" width="110" align="right">
              <template #default="{ row }">{{ row.turnoverRate?.toFixed(2) }}</template>
            </el-table-column>
            <el-table-column prop="turnoverDays" label="周转天数" width="110" align="right">
              <template #default="{ row }">{{ row.turnoverDays?.toFixed(0) }} 天</template>
            </el-table-column>
            <el-table-column prop="level" label="评级" width="100">
              <template #default="{ row }">
                <el-tag :type="levelTagType(row.level)">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- ABC分类 -->
      <el-tab-pane label="ABC分类" name="abc">
        <div class="tab-content">
          <el-form :model="abcQuery" inline class="query-form">
            <el-form-item label="仓库ID"><el-input v-model="abcQuery.warehouseId" placeholder="仓库ID" clearable style="width:120px" /></el-form-item>
            <el-form-item label="A类阈值(%)"><el-input-number v-model="abcQuery.aThreshold" :min="1" :max="99" style="width:130px" /></el-form-item>
            <el-form-item label="B类阈值(%)"><el-input-number v-model="abcQuery.bThreshold" :min="1" :max="99" style="width:130px" /></el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadAbc" :loading="abcLoading">查询</el-button>
            </el-form-item>
          </el-form>

          <el-row :gutter="16" class="summary-row" v-if="abcData.summary">
            <el-col :span="8" v-for="cls in ['A','B','C']" :key="cls">
              <el-card class="summary-card" :class="cls.toLowerCase()">
                <div class="summary-value">{{ abcData.summary['class' + cls + 'Count'] || 0 }}</div>
                <div class="summary-label">{{ cls }}类商品数</div>
              </el-card>
            </el-col>
          </el-row>

          <el-table :data="abcData.items || []" v-loading="abcLoading" border stripe class="report-table">
            <el-table-column prop="productCode" label="商品编码" width="150" />
            <el-table-column prop="productName" label="商品名称" min-width="160" />
            <el-table-column prop="salesAmount" label="销售额(¥)" width="130" align="right">
              <template #default="{ row }">{{ formatNum(row.salesAmount) }}</template>
            </el-table-column>
            <el-table-column prop="cumulativeRatio" label="累计占比" width="120" align="right">
              <template #default="{ row }">{{ row.cumulativeRatio != null ? (row.cumulativeRatio * 100).toFixed(1) + '%' : '-' }}</template>
            </el-table-column>
            <el-table-column prop="abcClass" label="ABC分类" width="100">
              <template #default="{ row }">
                <el-tag :type="abcTagType(row.abcClass)">{{ row.abcClass }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 库龄分析 -->
      <el-tab-pane label="库龄分析" name="age">
        <div class="tab-content">
          <el-form :model="ageQuery" inline class="query-form">
            <el-form-item label="仓库ID"><el-input v-model="ageQuery.warehouseId" placeholder="仓库ID" clearable style="width:120px" /></el-form-item>
            <el-form-item label="法人主体"><el-input v-model="ageQuery.legalEntityId" placeholder="法人主体ID" clearable style="width:130px" /></el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadAge" :loading="ageLoading">查询</el-button>
            </el-form-item>
          </el-form>

          <el-row :gutter="16" class="summary-row" v-if="ageData.summary">
            <el-col :span="5" v-for="range in ageRanges" :key="range.key">
              <el-card class="summary-card">
                <div class="summary-value">{{ ageData.summary[range.key] || 0 }}</div>
                <div class="summary-label">{{ range.label }}</div>
              </el-card>
            </el-col>
          </el-row>

          <el-table :data="ageData.items || []" v-loading="ageLoading" border stripe class="report-table">
            <el-table-column prop="productCode" label="商品编码" width="150" />
            <el-table-column prop="productName" label="商品名称" min-width="150" />
            <el-table-column prop="batchNo" label="批次号" width="140" />
            <el-table-column prop="inboundDate" label="入库日期" width="130" />
            <el-table-column prop="ageDays" label="库龄(天)" width="110" align="right" />
            <el-table-column prop="ageRange" label="库龄区间" width="120" />
            <el-table-column prop="quantity" label="数量" width="100" align="right" />
            <el-table-column prop="riskLevel" label="风险等级" width="110">
              <template #default="{ row }">
                <el-tag :type="riskTagType(row.riskLevel)">{{ row.riskLevel }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 库存预测 -->
      <el-tab-pane label="库存预测" name="forecast">
        <div class="tab-content">
          <el-form :model="forecastQuery" inline class="query-form">
            <el-form-item label="仓库ID"><el-input v-model="forecastQuery.warehouseId" placeholder="仓库ID" clearable style="width:120px" /></el-form-item>
            <el-form-item label="预测天数">
              <el-input-number v-model="forecastQuery.forecastDays" :min="7" :max="180" style="width:130px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadForecast" :loading="forecastLoading">预测</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="forecastData || []" v-loading="forecastLoading" border stripe class="report-table">
            <el-table-column prop="productCode" label="商品编码" width="150" />
            <el-table-column prop="productName" label="商品名称" min-width="160" />
            <el-table-column prop="currentQty" label="当前库存" width="110" align="right" />
            <el-table-column prop="dailyAvgOut" label="日均出库" width="110" align="right">
              <template #default="{ row }">{{ row.dailyAvgOut?.toFixed(1) }}</template>
            </el-table-column>
            <el-table-column prop="forecastDemand" label="预测需求" width="110" align="right" />
            <el-table-column prop="suggestReplenish" label="建议补货量" width="120" align="right" />
            <el-table-column prop="stockStatus" label="库存状态" width="120">
              <template #default="{ row }">
                <el-tag :type="stockStatusType(row.stockStatus)">{{ row.stockStatus }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="daysUntilStockout" label="预计缺货天数" width="130" align="right">
              <template #default="{ row }">{{ row.daysUntilStockout > 0 ? row.daysUntilStockout + ' 天' : '-' }}</template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const BASE = '/api/inventory/report'
const activeTab = ref('cost')

// 成本分析
const costLoading = ref(false)
const costData = ref<any>({})
const costQuery = reactive({ warehouseId: '', legalEntityId: '', groupBy: 'product' })
async function loadCost() {
  costLoading.value = true
  try {
    const params: any = { groupBy: costQuery.groupBy }
    if (costQuery.warehouseId) params.warehouseId = Number(costQuery.warehouseId)
    if (costQuery.legalEntityId) params.legalEntityId = Number(costQuery.legalEntityId)
    const res = await axios.get(`${BASE}/cost-analysis`, { params })
    costData.value = res.data?.data || {}
  } catch { ElMessage.error('查询失败') } finally { costLoading.value = false }
}

// 分布分析
const distLoading = ref(false)
const distData = ref<any>({})
const distQuery = reactive({ warehouseId: '', dimension: 'warehouse' })
async function loadDist() {
  distLoading.value = true
  try {
    const params: any = { dimension: distQuery.dimension }
    if (distQuery.warehouseId) params.warehouseId = Number(distQuery.warehouseId)
    const res = await axios.get(`${BASE}/distribution`, { params })
    distData.value = res.data?.data || {}
  } catch { ElMessage.error('查询失败') } finally { distLoading.value = false }
}

// 滞销分析
const slowLoading = ref(false)
const slowData = ref<any[]>([])
const slowQuery = reactive({ warehouseId: '', slowDays: 60 })
async function loadSlow() {
  slowLoading.value = true
  try {
    const params: any = { slowDays: slowQuery.slowDays }
    if (slowQuery.warehouseId) params.warehouseId = Number(slowQuery.warehouseId)
    const res = await axios.get(`${BASE}/slow-moving`, { params })
    slowData.value = res.data?.data?.items || res.data?.data || []
  } catch { ElMessage.error('查询失败') } finally { slowLoading.value = false }
}

// 周转率
const turnoverLoading = ref(false)
const turnoverData = ref<any[]>([])
const turnoverQuery = reactive({ warehouseId: '', startDate: '', endDate: '' })
async function loadTurnover() {
  turnoverLoading.value = true
  try {
    const params: any = {}
    if (turnoverQuery.warehouseId) params.warehouseId = Number(turnoverQuery.warehouseId)
    if (turnoverQuery.startDate) params.startDate = turnoverQuery.startDate
    if (turnoverQuery.endDate) params.endDate = turnoverQuery.endDate
    const res = await axios.get(`${BASE}/turnover-analysis`, { params })
    turnoverData.value = res.data?.data?.items || res.data?.data || []
  } catch { ElMessage.error('查询失败') } finally { turnoverLoading.value = false }
}

// ABC分析
const abcLoading = ref(false)
const abcData = ref<any>({})
const abcQuery = reactive({ warehouseId: '', aThreshold: 70, bThreshold: 90 })
async function loadAbc() {
  abcLoading.value = true
  try {
    const params: any = { aThreshold: abcQuery.aThreshold / 100, bThreshold: abcQuery.bThreshold / 100 }
    if (abcQuery.warehouseId) params.warehouseId = Number(abcQuery.warehouseId)
    const res = await axios.get(`${BASE}/abc-analysis`, { params })
    abcData.value = res.data?.data || {}
  } catch { ElMessage.error('查询失败') } finally { abcLoading.value = false }
}

// 库龄分析
const ageLoading = ref(false)
const ageData = ref<any>({})
const ageQuery = reactive({ warehouseId: '', legalEntityId: '' })
const ageRanges = [
  { key: 'range0to30', label: '0-30天' },
  { key: 'range31to60', label: '31-60天' },
  { key: 'range61to90', label: '61-90天' },
  { key: 'range91to180', label: '91-180天' },
  { key: 'rangeOver180', label: '180天以上' }
]
async function loadAge() {
  ageLoading.value = true
  try {
    const params: any = {}
    if (ageQuery.warehouseId) params.warehouseId = Number(ageQuery.warehouseId)
    if (ageQuery.legalEntityId) params.legalEntityId = Number(ageQuery.legalEntityId)
    const res = await axios.get(`${BASE}/age-analysis`, { params })
    ageData.value = res.data?.data || {}
  } catch { ElMessage.error('查询失败') } finally { ageLoading.value = false }
}

// 库存预测
const forecastLoading = ref(false)
const forecastData = ref<any[]>([])
const forecastQuery = reactive({ warehouseId: '', forecastDays: 30 })
async function loadForecast() {
  forecastLoading.value = true
  try {
    const params: any = { forecastDays: forecastQuery.forecastDays }
    if (forecastQuery.warehouseId) params.warehouseId = Number(forecastQuery.warehouseId)
    const res = await axios.get(`${BASE}/forecast`, { params })
    forecastData.value = res.data?.data?.items || res.data?.data || []
  } catch { ElMessage.error('查询失败') } finally { forecastLoading.value = false }
}

// 辅助函数
function formatNum(val: any) { if (val == null) return '-'; return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }
function riskTagType(level: string) { return level === 'HIGH' ? 'danger' : level === 'MEDIUM' ? 'warning' : 'success' }
function levelTagType(level: string) { return level === 'FAST' ? 'success' : level === 'SLOW' ? 'danger' : '' }
function abcTagType(cls: string) { return cls === 'A' ? 'success' : cls === 'B' ? 'warning' : 'info' }
function stockStatusType(s: string) { return s === 'CRITICAL' ? 'danger' : s === 'WARNING' ? 'warning' : 'success' }

onMounted(() => { loadCost() })
</script>

<style scoped>
.page-container { padding: 16px; }
.report-tabs { }
.tab-content { padding: 16px 0; }
.query-form { margin-bottom: 16px; }
.summary-row { margin-bottom: 16px; }
.summary-card { text-align: center; padding: 8px 0; }
.summary-card.a .summary-value { color: #67c23a; }
.summary-card.b .summary-value { color: #e6a23c; }
.summary-card.c .summary-value { color: #909399; }
.summary-value { font-size: 26px; font-weight: bold; color: #303133; }
.summary-label { font-size: 13px; color: #909399; margin-top: 4px; }
.report-table { width: 100%; }
</style>
