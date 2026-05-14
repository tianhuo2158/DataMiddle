<template>
  <div class="inventory-analysis">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- Tab 1: Turnover Analysis -->
      <el-tab-pane label="Turnover Analysis" name="turnover">
        <div class="analysis-section">
          <!-- Control Panel -->
          <el-card class="control-card">
            <el-form :inline="true">
              <el-form-item label="Warehouse">
                <el-select v-model="turnoverQuery.warehouseId" placeholder="Select warehouse" clearable style="width: 200px">
                  <el-option label="All Warehouses" :value="undefined" />
                  <el-option label="Main Warehouse" :value="1" />
                  <el-option label="Branch Warehouse" :value="2" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :icon="Search" @click="loadTurnoverAnalysis">Analyze</el-button>
                <el-button :icon="Refresh" @click="refreshTurnover">Refresh</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- Statistics Cards -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="8">
              <el-card class="stat-card stat-excellent">
                <div class="stat-content">
                  <div class="stat-value">{{ turnoverStats.excellentCount }}</div>
                  <div class="stat-label">Excellent Turnover</div>
                </div>
                <el-icon class="stat-icon"><TrendCharts /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stat-card stat-normal">
                <div class="stat-content">
                  <div class="stat-value">{{ turnoverStats.normalCount }}</div>
                  <div class="stat-label">Normal Turnover</div>
                </div>
                <el-icon class="stat-icon"><DataLine /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stat-card stat-low">
                <div class="stat-content">
                  <div class="stat-value">{{ turnoverStats.lowCount }}</div>
                  <div class="stat-label">Low Turnover</div>
                </div>
                <el-icon class="stat-icon"><WarningFilled /></el-icon>
              </el-card>
            </el-col>
          </el-row>

          <!-- Turnover Table -->
          <el-card>
            <el-table :data="turnoverList" border stripe v-loading="turnoverLoading">
              <el-table-column prop="productCode" label="Product Code" width="140" />
              <el-table-column prop="productName" label="Product Name" width="200" />
              <el-table-column prop="warehouseName" label="Warehouse" width="150" />
              <el-table-column prop="turnoverRate" label="Turnover Rate" width="120" align="right">
                <template #default="{ row }">
                  <span :style="{ color: getTurnoverRateColor(row.turnoverRate) }">
                    {{ row.turnoverRate?.toFixed(2) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="turnoverDays" label="Turnover Days" width="120" align="right" />
              <el-table-column prop="turnoverRating" label="Rating" width="120">
                <template #default="{ row }">
                  <el-tag :type="getTurnoverRatingType(row.turnoverRating)">
                    {{ row.turnoverRating }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="avgStock" label="Avg Stock" width="100" align="right" />
              <el-table-column prop="outboundQty" label="Outbound Qty" width="120" align="right" />
              <el-table-column prop="suggestion" label="Suggestion" min-width="200" show-overflow-tooltip />
            </el-table>
            <el-pagination
              v-model:current-page="turnoverPagination.pageNum"
              v-model:page-size="turnoverPagination.pageSize"
              :total="turnoverPagination.total"
              layout="total, sizes, prev, pager, next"
              @current-change="loadTurnoverAnalysis"
            />
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Tab 2: ABC Classification -->
      <el-tab-pane label="ABC Classification" name="abc">
        <div class="analysis-section">
          <!-- Control Panel -->
          <el-card class="control-card">
            <el-form :inline="true">
              <el-form-item label="Dimension">
                <el-select v-model="abcQuery.dimension" style="width: 200px">
                  <el-option label="By Value" value="VALUE" />
                  <el-option label="By Quantity" value="QUANTITY" />
                  <el-option label="By Turnover" value="TURNOVER" />
                </el-select>
              </el-form-item>
              <el-form-item label="A Threshold">
                <el-input-number v-model="abcQuery.aPercentage" :min="50" :max="90" style="width: 120px" />
                <span style="margin-left: 5px">%</span>
              </el-form-item>
              <el-form-item label="B Threshold">
                <el-input-number v-model="abcQuery.bPercentage" :min="10" :max="40" style="width: 120px" />
                <span style="margin-left: 5px">%</span>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :icon="Search" @click="loadAbcAnalysis">Analyze</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- ABC Distribution -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="8">
              <el-card class="stat-card stat-category-a">
                <div class="stat-content">
                  <div class="stat-value">{{ abcResult.aCategory?.count || 0 }}</div>
                  <div class="stat-label">Category A Products</div>
                  <div class="stat-detail">{{ ((abcResult.aCategory?.percentage || 0)).toFixed(1) }}% of Value</div>
                </div>
                <el-icon class="stat-icon"><Star /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stat-card stat-category-b">
                <div class="stat-content">
                  <div class="stat-value">{{ abcResult.bCategory?.count || 0 }}</div>
                  <div class="stat-label">Category B Products</div>
                  <div class="stat-detail">{{ ((abcResult.bCategory?.percentage || 0)).toFixed(1) }}% of Value</div>
                </div>
                <el-icon class="stat-icon"><Sunny /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stat-card stat-category-c">
                <div class="stat-content">
                  <div class="stat-value">{{ abcResult.cCategory?.count || 0 }}</div>
                  <div class="stat-label">Category C Products</div>
                  <div class="stat-detail">{{ ((abcResult.cCategory?.percentage || 0)).toFixed(1) }}% of Value</div>
                </div>
                <el-icon class="stat-icon"><Moon /></el-icon>
              </el-card>
            </el-col>
          </el-row>

          <!-- ABC Table -->
          <el-card>
            <el-table :data="abcResult.items" border stripe v-loading="abcLoading">
              <el-table-column prop="productCode" label="Product Code" width="140" />
              <el-table-column prop="productName" label="Product Name" width="200" />
              <el-table-column prop="category" label="Category" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="getCategoryType(row.category)" size="large">
                    {{ row.category }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="quantity" label="Quantity" width="120" align="right" />
              <el-table-column prop="value" label="Value" width="140" align="right">
                <template #default="{ row }">
                  ¥{{ formatNumber(row.value) }}
                </template>
              </el-table-column>
              <el-table-column prop="percentage" label="Percentage" width="120" align="right">
                <template #default="{ row }">
                  {{ row.percentage?.toFixed(2) }}%
                </template>
              </el-table-column>
              <el-table-column prop="cumulativePercentage" label="Cumulative %" width="140" align="right">
                <template #default="{ row }">
                  {{ row.cumulativePercentage?.toFixed(2) }}%
                </template>
              </el-table-column>
              <el-table-column prop="suggestion" label="Suggestion" min-width="250" show-overflow-tooltip />
            </el-table>
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Tab 3: Obsolete Stock Analysis -->
      <el-tab-pane label="Slow-moving Stock" name="obsolete">
        <div class="analysis-section">
          <!-- Control Panel -->
          <el-card class="control-card">
            <el-form :inline="true">
              <el-form-item label="Obsolete Level">
                <el-select v-model="obsoleteQuery.level" placeholder="Select level" clearable style="width: 180px">
                  <el-option label="All Levels" :value="undefined" />
                  <el-option label="Low" value="LOW" />
                  <el-option label="Medium" value="MEDIUM" />
                  <el-option label="High" value="HIGH" />
                  <el-option label="Critical" value="CRITICAL" />
                </el-select>
              </el-form-item>
              <el-form-item label="Min Days">
                <el-input-number v-model="obsoleteQuery.minDays" :min="0" style="width: 140px" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :icon="Search" @click="loadObsoleteStock">Query</el-button>
                <el-button type="success" :icon="DataAnalysis" @click="handleAnalyzeObsolete">Analyze</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- Obsolete Statistics -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stat-card stat-total-obsolete">
                <div class="stat-content">
                  <div class="stat-value">{{ obsoleteStats.totalCount }}</div>
                  <div class="stat-label">Total Slow-moving Items</div>
                </div>
                <el-icon class="stat-icon"><Box /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card stat-critical-obsolete">
                <div class="stat-content">
                  <div class="stat-value">{{ obsoleteStats.criticalCount }}</div>
                  <div class="stat-label">Critical Level</div>
                </div>
                <el-icon class="stat-icon"><Warning /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card stat-obsolete-value">
                <div class="stat-content">
                  <div class="stat-value">¥{{ formatNumber(obsoleteStats.totalValue) }}</div>
                  <div class="stat-label">Total Value</div>
                </div>
                <el-icon class="stat-icon"><Money /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card stat-avg-days">
                <div class="stat-content">
                  <div class="stat-value">{{ obsoleteStats.avgDays }}</div>
                  <div class="stat-label">Avg Days Without Sale</div>
                </div>
                <el-icon class="stat-icon"><Calendar /></el-icon>
              </el-card>
            </el-col>
          </el-row>

          <!-- Obsolete Table -->
          <el-card>
            <el-table :data="obsoleteList" border stripe v-loading="obsoleteLoading">
              <el-table-column prop="productCode" label="Product Code" width="140" />
              <el-table-column prop="productName" label="Product Name" width="200" />
              <el-table-column prop="warehouseName" label="Warehouse" width="150" />
              <el-table-column prop="currentStock" label="Stock" width="100" align="right" />
              <el-table-column prop="stockValue" label="Value" width="140" align="right">
                <template #default="{ row }">
                  ¥{{ formatNumber(row.stockValue) }}
                </template>
              </el-table-column>
              <el-table-column prop="daysWithoutSale" label="Days No Sale" width="120" align="right">
                <template #default="{ row }">
                  <span :style="{ color: getDaysColor(row.daysWithoutSale), fontWeight: 'bold' }">
                    {{ row.daysWithoutSale }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="obsoleteLevel" label="Level" width="120">
                <template #default="{ row }">
                  <el-tag :type="getObsoleteLevelType(row.obsoleteLevel)">
                    {{ row.obsoleteLevel }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="lastOutboundDate" label="Last Outbound" width="120" />
              <el-table-column prop="disposalSuggestion" label="Suggestion" min-width="200" show-overflow-tooltip />
              <el-table-column label="Actions" width="150">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="handleUpdateSuggestion(row)">
                    Update Suggestion
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination
              v-model:current-page="obsoletePagination.page"
              v-model:page-size="obsoletePagination.size"
              :total="obsoletePagination.total"
              layout="total, sizes, prev, pager, next"
              @current-change="loadObsoleteStock"
            />
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Tab 4: Stock Age Analysis -->
      <el-tab-pane label="Stock Age Analysis" name="age">
        <div class="analysis-section">
          <!-- Control Panel -->
          <el-card class="control-card">
            <el-form :inline="true">
              <el-form-item label="Group By">
                <el-select v-model="ageQuery.groupBy" style="width: 180px">
                  <el-option label="By Age Range" value="AGE_RANGE" />
                  <el-option label="By Warehouse" value="WAREHOUSE" />
                  <el-option label="By Product" value="PRODUCT" />
                </el-select>
              </el-form-item>
              <el-form-item label="Include Cost">
                <el-switch v-model="ageQuery.includeCost" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :icon="Search" @click="loadStockAge">Analyze</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- Age Distribution -->
          <el-card>
            <h3>Stock Age Distribution</h3>
            <el-table :data="ageResult.ageDistribution" border stripe v-loading="ageLoading">
              <el-table-column prop="ageRange" label="Age Range (Days)" width="180" />
              <el-table-column prop="productCount" label="Product Count" width="140" align="right" />
              <el-table-column prop="quantity" label="Quantity" width="120" align="right" />
              <el-table-column prop="value" label="Value" width="160" align="right">
                <template #default="{ row }">
                  ¥{{ formatNumber(row.value) }}
                </template>
              </el-table-column>
              <el-table-column prop="percentage" label="Percentage" width="120" align="right">
                <template #default="{ row }">
                  <el-progress :percentage="row.percentage" :color="getAgeProgressColor(row.ageRange)" />
                </template>
              </el-table-column>
            </el-table>
          </el-card>

          <!-- Old Stock Warning -->
          <el-card class="warning-card" v-if="ageResult.oldStockWarning">
            <h3>⚠️ Old Stock Warning</h3>
            <el-descriptions :column="3" border>
              <el-descriptions-item label="Over 90 Days">
                <span class="warning-value">{{ ageResult.oldStockWarning.over90Days }}</span> products
              </el-descriptions-item>
              <el-descriptions-item label="Over 180 Days">
                <span class="danger-value">{{ ageResult.oldStockWarning.over180Days }}</span> products
              </el-descriptions-item>
              <el-descriptions-item label="Over 365 Days">
                <span class="critical-value">{{ ageResult.oldStockWarning.over365Days }}</span> products
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- Update Suggestion Dialog -->
    <el-dialog v-model="suggestionDialogVisible" title="Update Disposal Suggestion" width="600px">
      <el-input
        v-model="currentSuggestion"
        type="textarea"
        :rows="5"
        placeholder="Enter disposal suggestion"
      />
      <template #footer>
        <el-button @click="suggestionDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="submitSuggestion">Confirm</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search,
  Refresh,
  DataAnalysis,
  TrendCharts,
  DataLine,
  WarningFilled,
  Star,
  Sunny,
  Moon,
  Box,
  Warning,
  Money,
  Calendar
} from '@element-plus/icons-vue'
import type { TurnoverAnalysis, AbcAnalysisResult, ObsoleteStock, StockAgeAnalysisResult } from '@/types'
import {
  analyzeTurnover,
  getTurnoverPage,
  getLowTurnover,
  getAbcAnalysis,
  analyzeObsoleteStock,
  getObsoleteStockPage,
  updateDisposalSuggestion,
  getStockAgeAnalysis
} from '@/api/inventory/analysis'

// Active Tab
const activeTab = ref('turnover')

// ========== Turnover Analysis ==========
const turnoverLoading = ref(false)
const turnoverList = ref<TurnoverAnalysis[]>([])
const turnoverQuery = reactive({
  warehouseId: undefined as number | undefined
})
const turnoverPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})
const turnoverStats = reactive({
  excellentCount: 0,
  normalCount: 0,
  lowCount: 0
})

const loadTurnoverAnalysis = async () => {
  turnoverLoading.value = true
  try {
    const res = await getTurnoverPage({
      pageNum: turnoverPagination.pageNum,
      pageSize: turnoverPagination.pageSize
    })
    turnoverList.value = res.data.records
    turnoverPagination.total = res.data.total

    // Calculate statistics
    turnoverStats.excellentCount = turnoverList.value.filter(item =>
      item.turnoverRating === 'EXCELLENT' || item.turnoverRating === 'GOOD'
    ).length
    turnoverStats.normalCount = turnoverList.value.filter(item =>
      item.turnoverRating === 'NORMAL'
    ).length
    turnoverStats.lowCount = turnoverList.value.filter(item =>
      item.turnoverRating === 'LOW' || item.turnoverRating === 'POOR'
    ).length
  } catch (error) {
    ElMessage.error('Failed to load turnover analysis')
  } finally {
    turnoverLoading.value = false
  }
}

const refreshTurnover = async () => {
  try {
    await analyzeTurnover()
    ElMessage.success('Turnover analysis refreshed')
    loadTurnoverAnalysis()
  } catch (error) {
    ElMessage.error('Failed to refresh analysis')
  }
}

const getTurnoverRateColor = (rate: number) => {
  if (rate >= 6) return '#67C23A'
  if (rate >= 3) return '#E6A23C'
  return '#F56C6C'
}

const getTurnoverRatingType = (rating: string) => {
  const map: Record<string, any> = {
    EXCELLENT: 'success',
    GOOD: 'success',
    NORMAL: '',
    LOW: 'warning',
    POOR: 'danger'
  }
  return map[rating] || ''
}

// ========== ABC Analysis ==========
const abcLoading = ref(false)
const abcResult = ref<AbcAnalysisResult>({
  totalProducts: 0,
  totalValue: 0,
  aCategory: { count: 0, value: 0, percentage: 0 },
  bCategory: { count: 0, value: 0, percentage: 0 },
  cCategory: { count: 0, value: 0, percentage: 0 },
  items: []
})
const abcQuery = reactive({
  dimension: 'VALUE',
  aPercentage: 70,
  bPercentage: 20
})

const loadAbcAnalysis = async () => {
  abcLoading.value = true
  try {
    const res = await getAbcAnalysis(abcQuery)
    abcResult.value = res.data
  } catch (error) {
    ElMessage.error('Failed to load ABC analysis')
  } finally {
    abcLoading.value = false
  }
}

const getCategoryType = (category: string) => {
  const map: Record<string, any> = {
    A: 'danger',
    B: 'warning',
    C: 'info'
  }
  return map[category] || ''
}

// ========== Obsolete Stock Analysis ==========
const obsoleteLoading = ref(false)
const obsoleteList = ref<ObsoleteStock[]>([])
const obsoleteQuery = reactive({
  level: undefined as string | undefined,
  minDays: 90
})
const obsoletePagination = reactive({
  page: 1,
  size: 10,
  total: 0
})
const obsoleteStats = reactive({
  totalCount: 0,
  criticalCount: 0,
  totalValue: 0,
  avgDays: 0
})

const loadObsoleteStock = async () => {
  obsoleteLoading.value = true
  try {
    const res = await getObsoleteStockPage({
      page: obsoletePagination.page,
      size: obsoletePagination.size,
      level: obsoleteQuery.level,
      minDays: obsoleteQuery.minDays
    })
    obsoleteList.value = res.data.records
    obsoletePagination.total = res.data.total

    // Calculate statistics
    obsoleteStats.totalCount = res.data.total
    obsoleteStats.criticalCount = obsoleteList.value.filter(item => item.obsoleteLevel === 'CRITICAL').length
    obsoleteStats.totalValue = obsoleteList.value.reduce((sum, item) => sum + (item.stockValue || 0), 0)
    obsoleteStats.avgDays = obsoleteList.value.length > 0
      ? Math.round(obsoleteList.value.reduce((sum, item) => sum + item.daysWithoutSale, 0) / obsoleteList.value.length)
      : 0
  } catch (error) {
    ElMessage.error('Failed to load slow-moving stock')
  } finally {
    obsoleteLoading.value = false
  }
}

const handleAnalyzeObsolete = async () => {
  try {
    await analyzeObsoleteStock()
    ElMessage.success('Analysis completed')
    loadObsoleteStock()
  } catch (error) {
    ElMessage.error('Failed to analyze')
  }
}

const getObsoleteLevelType = (level: string) => {
  const map: Record<string, any> = {
    LOW: 'info',
    MEDIUM: 'warning',
    HIGH: 'danger',
    CRITICAL: 'danger'
  }
  return map[level] || ''
}

const getDaysColor = (days: number) => {
  if (days >= 180) return '#F56C6C'
  if (days >= 90) return '#E6A23C'
  return '#909399'
}

// Update Suggestion
const suggestionDialogVisible = ref(false)
const currentSuggestion = ref('')
const currentObsoleteId = ref<number>()

const handleUpdateSuggestion = (row: ObsoleteStock) => {
  currentObsoleteId.value = row.id
  currentSuggestion.value = row.disposalSuggestion || ''
  suggestionDialogVisible.value = true
}

const submitSuggestion = async () => {
  if (!currentObsoleteId.value) return
  try {
    await updateDisposalSuggestion(currentObsoleteId.value, currentSuggestion.value)
    ElMessage.success('Suggestion updated successfully')
    suggestionDialogVisible.value = false
    loadObsoleteStock()
  } catch (error) {
    ElMessage.error('Failed to update suggestion')
  }
}

// ========== Stock Age Analysis ==========
const ageLoading = ref(false)
const ageResult = ref<StockAgeAnalysisResult>({
  totalQuantity: 0,
  totalValue: 0,
  ageDistribution: [],
  oldStockWarning: {
    over90Days: 0,
    over180Days: 0,
    over365Days: 0
  }
})
const ageQuery = reactive({
  groupBy: 'AGE_RANGE',
  includeCost: true
})

const loadStockAge = async () => {
  ageLoading.value = true
  try {
    const res = await getStockAgeAnalysis(ageQuery)
    ageResult.value = res.data
  } catch (error) {
    ElMessage.error('Failed to load stock age analysis')
  } finally {
    ageLoading.value = false
  }
}

const getAgeProgressColor = (ageRange: string) => {
  if (ageRange.includes('180+') || ageRange.includes('365+')) return '#F56C6C'
  if (ageRange.includes('91-') || ageRange.includes('90-')) return '#E6A23C'
  return '#67C23A'
}

// Format Number
const formatNumber = (num: number | undefined) => {
  if (!num) return '0.00'
  return num.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

onMounted(() => {
  loadTurnoverAnalysis()
  loadAbcAnalysis()
  loadObsoleteStock()
  loadStockAge()
})
</script>

<style scoped>
.inventory-analysis {
  padding: 20px;
}

.analysis-section {
  padding: 10px;
}

.control-card {
  margin-bottom: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-content {
  position: relative;
  z-index: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-detail {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.stat-icon {
  position: absolute;
  right: 20px;
  bottom: 20px;
  font-size: 60px;
  opacity: 0.2;
}

/* Turnover Stats Colors */
.stat-excellent {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.stat-normal {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-low {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

/* ABC Category Colors */
.stat-category-a {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  color: white;
}

.stat-category-b {
  background: linear-gradient(135deg, #30cfd0 0%, #330867 100%);
  color: white;
}

.stat-category-c {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  color: #333;
}

/* Obsolete Stats Colors */
.stat-total-obsolete {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-critical-obsolete {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.stat-obsolete-value {
  background: linear-gradient(135deg, #fbc2eb 0%, #a6c1ee 100%);
  color: white;
}

.stat-avg-days {
  background: linear-gradient(135deg, #fdcbf1 0%, #e6dee9 100%);
  color: #333;
}

.warning-card {
  margin-top: 20px;
}

.warning-value {
  color: #E6A23C;
  font-weight: bold;
  font-size: 16px;
}

.danger-value {
  color: #F56C6C;
  font-weight: bold;
  font-size: 16px;
}

.critical-value {
  color: #F56C6C;
  font-weight: bold;
  font-size: 18px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
