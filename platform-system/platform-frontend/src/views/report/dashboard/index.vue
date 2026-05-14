<template>
  <div class="report-dashboard">
    <el-card class="header-card">
      <h2>📊 Report & Analysis Dashboard</h2>
      <p>Comprehensive data insights and business analytics</p>
    </el-card>

    <!-- Quick Stats -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <el-icon :size="32"><TrendCharts /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(stats.totalValue) }}</div>
            <div class="stat-label">Total Inventory Value</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
            <el-icon :size="32"><Refresh /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.turnoverRate.toFixed(2) }}</div>
            <div class="stat-label">Avg Turnover Rate</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
            <el-icon :size="32"><Timer /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.turnoverDays }}</div>
            <div class="stat-label">Avg Turnover Days</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
            <el-icon :size="32"><Warning /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.slowMovingCount }}</div>
            <div class="stat-label">Slow Moving Products</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Analysis Modules -->
    <el-row :gutter="20" class="modules-row">
      <el-col :span="12">
        <el-card shadow="hover" class="module-card">
          <template #header>
            <div class="card-header">
              <span>📈 Stock Cost Analysis</span>
              <el-button type="primary" size="small" @click="showCostAnalysis">View Details</el-button>
            </div>
          </template>
          <div class="chart-placeholder">
            <el-empty v-if="!costAnalysis" description="Click 'View Details' to load analysis" />
            <div v-else>
              <div class="analysis-summary">
                <div class="summary-item">
                  <span class="label">Total Cost:</span>
                  <span class="value">¥{{ formatNumber(costAnalysis.totalCost) }}</span>
                </div>
                <div class="summary-item">
                  <span class="label">Total Quantity:</span>
                  <span class="value">{{ formatNumber(costAnalysis.totalQuantity) }}</span>
                </div>
                <div class="summary-item">
                  <span class="label">Avg Unit Cost:</span>
                  <span class="value">¥{{ costAnalysis.averageUnitCost.toFixed(2) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover" class="module-card">
          <template #header>
            <div class="card-header">
              <span>🔄 Turnover Rate Analysis</span>
              <el-button type="primary" size="small" @click="showTurnoverAnalysis">View Details</el-button>
            </div>
          </template>
          <div class="chart-placeholder">
            <el-empty v-if="!turnoverAnalysis" description="Click 'View Details' to load analysis" />
            <div v-else>
              <div class="analysis-summary">
                <div class="summary-item">
                  <span class="label">Turnover Rate:</span>
                  <span class="value">{{ turnoverAnalysis.overallTurnoverRate.toFixed(2) }}</span>
                </div>
                <div class="summary-item">
                  <span class="label">Avg Days:</span>
                  <span class="value">{{ turnoverAnalysis.averageDays }} days</span>
                </div>
                <div class="summary-item">
                  <span class="label">Total Sales:</span>
                  <span class="value">{{ formatNumber(turnoverAnalysis.totalSales) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="modules-row">
      <el-col :span="12">
        <el-card shadow="hover" class="module-card">
          <template #header>
            <div class="card-header">
              <span>🏷️ ABC Classification</span>
              <el-button type="primary" size="small" @click="showAbcAnalysis">View Details</el-button>
            </div>
          </template>
          <div class="chart-placeholder">
            <el-empty v-if="!abcAnalysis" description="Click 'View Details' to load analysis" />
            <div v-else>
              <div class="abc-summary">
                <div class="abc-item">
                  <div class="abc-label">Category A</div>
                  <el-progress :percentage="abcAnalysis.categoryA.valuePercentage" color="#67C23A" />
                  <span>{{ abcAnalysis.categoryA.count }} products</span>
                </div>
                <div class="abc-item">
                  <div class="abc-label">Category B</div>
                  <el-progress :percentage="abcAnalysis.categoryB.valuePercentage" color="#E6A23C" />
                  <span>{{ abcAnalysis.categoryB.count }} products</span>
                </div>
                <div class="abc-item">
                  <div class="abc-label">Category C</div>
                  <el-progress :percentage="abcAnalysis.categoryC.valuePercentage" color="#F56C6C" />
                  <span>{{ abcAnalysis.categoryC.count }} products</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover" class="module-card">
          <template #header>
            <div class="card-header">
              <span>⏰ Stock Age Analysis</span>
              <el-button type="primary" size="small" @click="showStockAgeAnalysis">View Details</el-button>
            </div>
          </template>
          <div class="chart-placeholder">
            <el-empty v-if="!ageAnalysis" description="Click 'View Details' to load analysis" />
            <div v-else>
              <div class="age-summary">
                <div v-for="range in ageAnalysis.ageRanges" :key="range.ageRange" class="age-item">
                  <div class="age-label">{{ range.ageRange }}</div>
                  <el-progress :percentage="range.percentage" :color="getAgeColor(range.ageRange)" />
                  <span>{{ range.products }} products, {{ formatNumber(range.quantity) }} units</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Detailed Analysis Dialogs -->
    <el-dialog v-model="dialogs.costAnalysis" title="Stock Cost Analysis" width="80%">
      <el-table :data="costAnalysis?.items || []" border>
        <el-table-column prop="groupName" label="Group" />
        <el-table-column prop="totalQuantity" label="Quantity" :formatter="formatTableNumber" />
        <el-table-column prop="averageUnitCost" label="Avg Unit Cost" :formatter="formatCurrency" />
        <el-table-column prop="totalCost" label="Total Cost" :formatter="formatCurrency" />
        <el-table-column prop="percentage" label="Percentage" :formatter="formatPercentage" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="dialogs.turnoverAnalysis" title="Turnover Rate Analysis" width="80%">
      <el-table :data="turnoverAnalysis?.items || []" border>
        <el-table-column prop="groupName" label="Group" />
        <el-table-column prop="turnoverRate" label="Turnover Rate" :formatter="formatDecimal" />
        <el-table-column prop="averageDays" label="Avg Days" />
        <el-table-column prop="sales" label="Sales" :formatter="formatTableNumber" />
        <el-table-column prop="avgInventory" label="Avg Inventory" :formatter="formatTableNumber" />
        <el-table-column prop="rating" label="Rating">
          <template #default="{ row }">
            <el-tag :type="getRatingType(row.rating)">{{ row.rating }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="dialogs.abcAnalysis" title="ABC Classification Analysis" width="80%">
      <el-table :data="abcAnalysis?.items || []" border>
        <el-table-column prop="productCode" label="Product Code" />
        <el-table-column prop="productName" label="Product Name" />
        <el-table-column prop="quantity" label="Quantity" :formatter="formatTableNumber" />
        <el-table-column prop="totalValue" label="Total Value" :formatter="formatCurrency" />
        <el-table-column prop="valuePercentage" label="Value %" :formatter="formatPercentage" />
        <el-table-column prop="category" label="Category">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.category)">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="dialogs.ageAnalysis" title="Stock Age Analysis" width="80%">
      <el-table :data="ageAnalysis?.items || []" border>
        <el-table-column prop="productCode" label="Product Code" />
        <el-table-column prop="productName" label="Product Name" />
        <el-table-column prop="quantity" label="Quantity" :formatter="formatTableNumber" />
        <el-table-column prop="ageDays" label="Age (Days)" />
        <el-table-column prop="ageRange" label="Age Range" />
        <el-table-column prop="cost" label="Cost" :formatter="formatCurrency" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import {
  getStockCostAnalysis,
  getStockTurnoverAnalysis,
  getAbcAnalysis,
  getStockAgeAnalysis,
  getSlowMovingAnalysis
} from '@/api/report'
import type {
  StockCostAnalysisVO,
  StockTurnoverAnalysisVO,
  AbcAnalysisVO,
  StockAgeAnalysisVO
} from '@/types'
import { ElMessage } from 'element-plus'

const stats = reactive({
  totalValue: 0,
  turnoverRate: 0,
  turnoverDays: 0,
  slowMovingCount: 0
})

const costAnalysis = ref<StockCostAnalysisVO | null>(null)
const turnoverAnalysis = ref<StockTurnoverAnalysisVO | null>(null)
const abcAnalysis = ref<AbcAnalysisVO | null>(null)
const ageAnalysis = ref<StockAgeAnalysisVO | null>(null)

const dialogs = reactive({
  costAnalysis: false,
  turnoverAnalysis: false,
  abcAnalysis: false,
  ageAnalysis: false
})

const loadSummaryStats = async () => {
  try {
    const [cost, turnover, slowMoving] = await Promise.all([
      getStockCostAnalysis(),
      getStockTurnoverAnalysis(),
      getSlowMovingAnalysis({ daysThreshold: 90 })
    ])

    stats.totalValue = cost.data.totalCost || 0
    stats.turnoverRate = turnover.data.overallTurnoverRate || 0
    stats.turnoverDays = turnover.data.averageDays || 0
    stats.slowMovingCount = slowMoving.data.totalProducts || 0
  } catch (error) {
    console.error('Failed to load summary stats:', error)
  }
}

const showCostAnalysis = async () => {
  try {
    const res = await getStockCostAnalysis({ groupBy: 'WAREHOUSE' })
    costAnalysis.value = res.data
    dialogs.costAnalysis = true
  } catch (error) {
    ElMessage.error('Failed to load cost analysis')
  }
}

const showTurnoverAnalysis = async () => {
  try {
    const res = await getStockTurnoverAnalysis({ groupBy: 'WAREHOUSE' })
    turnoverAnalysis.value = res.data
    dialogs.turnoverAnalysis = true
  } catch (error) {
    ElMessage.error('Failed to load turnover analysis')
  }
}

const showAbcAnalysis = async () => {
  try {
    const res = await getAbcAnalysis({ dimension: 'VALUE' })
    abcAnalysis.value = res.data
    dialogs.abcAnalysis = true
  } catch (error) {
    ElMessage.error('Failed to load ABC analysis')
  }
}

const showStockAgeAnalysis = async () => {
  try {
    const res = await getStockAgeAnalysis({ groupBy: 'AGE_RANGE' })
    ageAnalysis.value = res.data
    dialogs.ageAnalysis = true
  } catch (error) {
    ElMessage.error('Failed to load stock age analysis')
  }
}

const formatNumber = (num: number) => {
  return num.toLocaleString()
}

const formatCurrency = (row: any, column: any, value: number) => {
  return `¥${value.toLocaleString()}`
}

const formatTableNumber = (row: any, column: any, value: number) => {
  return value.toLocaleString()
}

const formatPercentage = (row: any, column: any, value: number) => {
  return `${value.toFixed(2)}%`
}

const formatDecimal = (row: any, column: any, value: number) => {
  return value.toFixed(2)
}

const getRatingType = (rating: string) => {
  const map: Record<string, any> = {
    HIGH: 'success',
    MEDIUM: 'warning',
    LOW: 'danger'
  }
  return map[rating] || 'info'
}

const getCategoryType = (category: string) => {
  const map: Record<string, any> = {
    A: 'success',
    B: 'warning',
    C: 'danger'
  }
  return map[category] || 'info'
}

const getAgeColor = (ageRange: string) => {
  if (ageRange.includes('0-30')) return '#67C23A'
  if (ageRange.includes('31-60')) return '#E6A23C'
  if (ageRange.includes('61-90')) return '#F56C6C'
  return '#909399'
}

onMounted(() => {
  loadSummaryStats()
})
</script>

<style scoped>
.report-dashboard {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;
  text-align: center;
}

.header-card h2 {
  margin: 0 0 8px 0;
  font-size: 28px;
  color: #303133;
}

.header-card p {
  margin: 0;
  color: #909399;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-right: 16px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.modules-row {
  margin-bottom: 20px;
}

.module-card {
  height: 320px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-placeholder {
  height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.analysis-summary,
.abc-summary,
.age-summary {
  padding: 20px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #EBEEF5;
}

.summary-item .label {
  color: #909399;
}

.summary-item .value {
  font-weight: bold;
  color: #303133;
}

.abc-item,
.age-item {
  margin-bottom: 16px;
}

.abc-label,
.age-label {
  margin-bottom: 8px;
  font-weight: bold;
  color: #303133;
}

.abc-item span,
.age-item span {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
