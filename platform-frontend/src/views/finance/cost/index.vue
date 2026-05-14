<template>
  <div class="cost-container">
    <!-- 顶部统计 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card c-blue">
          <div class="stat-icon"><el-icon><PriceTag /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(costStats.avgCost) }}</div>
            <div class="stat-label">平均单位成本（元）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card c-green">
          <div class="stat-icon"><el-icon><DataLine /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(costStats.totalInventoryCost) }}</div>
            <div class="stat-label">库存总成本（元）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card c-orange">
          <div class="stat-icon"><el-icon><TrendCharts /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ costStats.varianceCount }}</div>
            <div class="stat-label">本月差异笔数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card c-red">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatAmount(costStats.totalVarianceAmount) }}</div>
            <div class="stat-label">本月差异总额（元）</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-tabs v-model="activeTab" class="main-tabs">
      <!-- Tab1: 成本查询（加权平均） -->
      <el-tab-pane label="库存成本查询" name="query">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="costQueryForm" class="search-form">
            <el-form-item label="商品编码">
              <el-input v-model="costQueryForm.productCode" placeholder="请输入商品编码" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="仓库编码">
              <el-input v-model="costQueryForm.warehouseCode" placeholder="请输入仓库编码" clearable style="width:140px" />
            </el-form-item>
            <el-form-item label="法人主体">
              <el-input v-model="costQueryForm.legalEntityCode" placeholder="法人主体编码" clearable style="width:140px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleQueryCost"><el-icon><Search /></el-icon>查询成本</el-button>
              <el-button @click="resetCostQuery"><el-icon><Refresh /></el-icon>重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 成本结果卡片 -->
        <el-row :gutter="16" v-if="currentCost" class="cost-result-row">
          <el-col :span="8">
            <el-card shadow="never" class="cost-result-card">
              <template #header><span class="card-title">当前库存成本</span></template>
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="商品编码">{{ currentCost.productCode }}</el-descriptions-item>
                <el-descriptions-item label="仓库">{{ currentCost.warehouseCode }}</el-descriptions-item>
                <el-descriptions-item label="当前库存量">{{ currentCost.currentQuantity }}</el-descriptions-item>
                <el-descriptions-item label="加权平均单价">
                  <span class="amount-highlight">{{ formatAmount(currentCost.unitCost) }} 元</span>
                </el-descriptions-item>
                <el-descriptions-item label="库存总成本">
                  <span class="amount-total">{{ formatAmount(currentCost.totalCost) }} 元</span>
                </el-descriptions-item>
                <el-descriptions-item label="最近更新">{{ currentCost.lastUpdateTime }}</el-descriptions-item>
              </el-descriptions>
            </el-card>
          </el-col>
          <el-col :span="16">
            <el-card shadow="never" class="cost-result-card">
              <template #header>
                <div class="card-header-flex">
                  <span class="card-title">成本交易历史</span>
                  <el-button size="small" @click="loadTransactionHistory">刷新</el-button>
                </div>
              </template>
              <el-table :data="transactionHistory" border stripe size="small" max-height="300">
                <el-table-column prop="transactionNo" label="交易单号" width="160" />
                <el-table-column label="交易类型" width="90" align="center">
                  <template #default="{ row }">
                    <el-tag size="small" :type="txTypeMap[row.transactionType]?.type || ''">{{ txTypeMap[row.transactionType]?.label || row.transactionType }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="quantity" label="数量" width="80" align="right" />
                <el-table-column label="单位成本" width="100" align="right">
                  <template #default="{ row }"><span class="amount-highlight">{{ formatAmount(row.unitCost) }}</span></template>
                </el-table-column>
                <el-table-column label="总成本" width="110" align="right">
                  <template #default="{ row }"><span class="amount-total">{{ formatAmount(row.totalCost) }}</span></template>
                </el-table-column>
                <el-table-column prop="createTime" label="时间" min-width="150" />
              </el-table>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-else description="请输入商品编码查询成本信息" :image-size="80" style="margin-top:40px" />
      </el-tab-pane>

      <!-- Tab2: BOM成本卷积 -->
      <el-tab-pane label="BOM成本卷积" name="rollup">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="rollupForm" class="search-form">
            <el-form-item label="商品ID" prop="productId">
              <el-input-number v-model="rollupForm.productId" :min="1" style="width:140px" />
            </el-form-item>
            <el-form-item label="法人主体ID">
              <el-input-number v-model="rollupForm.legalEntityId" :min="1" style="width:140px" />
            </el-form-item>
            <el-form-item label="计算日期">
              <el-date-picker v-model="rollupForm.calculationDate" type="date" value-format="YYYY-MM-DD" style="width:160px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleCalculateRollup" :loading="rollupLoading">
                <el-icon><Operation /></el-icon>计算卷积成本
              </el-button>
              <el-button @click="handleViewRollupDetail" :loading="rollupDetailLoading">
                <el-icon><View /></el-icon>查看详情
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-row :gutter="16" v-if="rollupResult">
          <el-col :span="10">
            <el-card shadow="never" class="cost-result-card">
              <template #header><span class="card-title">成本卷积结果</span></template>
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="商品编码">{{ rollupResult.productCode }}</el-descriptions-item>
                <el-descriptions-item label="BOM层级深度">{{ rollupResult.bomDepth }}</el-descriptions-item>
                <el-descriptions-item label="材料成本">
                  <span class="amount-highlight">{{ formatAmount(rollupResult.totalMaterialCost) }} 元</span>
                </el-descriptions-item>
                <el-descriptions-item label="人工成本">{{ formatAmount(rollupResult.totalLaborCost) }} 元</el-descriptions-item>
                <el-descriptions-item label="制造费用">{{ formatAmount(rollupResult.totalOverheadCost) }} 元</el-descriptions-item>
                <el-descriptions-item label="单位总成本">
                  <span class="amount-total" style="font-size:16px">{{ formatAmount(rollupResult.unitCost) }} 元</span>
                </el-descriptions-item>
                <el-descriptions-item label="是否最新">
                  <el-tag :type="rollupResult.isLatest ? 'success' : 'warning'" size="small">{{ rollupResult.isLatest ? '是' : '否' }}</el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </el-card>
          </el-col>
          <el-col :span="14">
            <el-card shadow="never" class="cost-result-card">
              <template #header><span class="card-title">BOM成本树形结构</span></template>
              <el-tree
                v-if="rollupTree.length"
                :data="rollupTree"
                :props="{ label: 'label', children: 'children' }"
                default-expand-all
                class="rollup-tree"
              >
                <template #default="{ node, data }">
                  <div class="tree-node">
                    <span class="tree-label">{{ data.label }}</span>
                    <span class="tree-cost">{{ formatAmount(data.unitCost) }} 元/件</span>
                    <span class="tree-qty" v-if="data.quantity">× {{ data.quantity }}</span>
                  </div>
                </template>
              </el-tree>
              <el-empty v-else description="暂无BOM结构数据" :image-size="60" />
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-else description="请输入商品ID后点击【计算卷积成本】" :image-size="80" style="margin-top:40px" />
      </el-tab-pane>

      <!-- Tab3: 成本差异分析 -->
      <el-tab-pane label="成本差异分析" name="variance">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="varianceSearchForm" class="search-form">
            <el-form-item label="商品编码">
              <el-input v-model="varianceSearchForm.productCode" placeholder="请输入商品编码" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="差异类型">
              <el-select v-model="varianceSearchForm.varianceType" clearable placeholder="全部" style="width:130px">
                <el-option label="材料差异" value="MATERIAL" />
                <el-option label="人工差异" value="LABOR" />
                <el-option label="价格差异" value="PRICE" />
                <el-option label="数量差异" value="QUANTITY" />
              </el-select>
            </el-form-item>
            <el-form-item label="法人主体">
              <el-input v-model="varianceSearchForm.legalEntityCode" placeholder="法人主体编码" clearable style="width:130px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadVarianceData"><el-icon><Search /></el-icon>查询</el-button>
              <el-button @click="handleCalculateVariance" :loading="varianceCalcLoading">
                <el-icon><Operation /></el-icon>计算差异
              </el-button>
              <el-button @click="resetVarianceSearch"><el-icon><Refresh /></el-icon>重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 差异趋势图区域 -->
        <el-card shadow="never" class="trend-card" v-if="trendData.length">
          <template #header>
            <div class="card-header-flex">
              <span class="card-title">差异趋势（近30天）</span>
            </div>
          </template>
          <div class="trend-chart">
            <div class="trend-bars">
              <div
                v-for="item in trendData"
                :key="item.date"
                class="trend-bar-item"
                :title="`${item.date}: ${formatAmount(item.varianceAmount)}元`"
              >
                <div
                  class="trend-bar-fill"
                  :class="item.varianceAmount >= 0 ? 'bar-positive' : 'bar-negative'"
                  :style="{ height: getBarHeight(item.varianceAmount) + 'px' }"
                ></div>
                <div class="trend-bar-label">{{ item.date?.slice(5) }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 差异列表 -->
        <el-card shadow="never" class="table-card">
          <el-table v-loading="varianceLoading" :data="varianceList" border stripe>
            <el-table-column prop="analysisPeriod" label="分析期间" width="110" align="center" />
            <el-table-column prop="productCode" label="商品编码" width="140" />
            <el-table-column label="标准成本" width="120" align="right">
              <template #default="{ row }"><span>{{ formatAmount(row.standardCost) }}</span></template>
            </el-table-column>
            <el-table-column label="实际成本" width="120" align="right">
              <template #default="{ row }"><span>{{ formatAmount(row.actualCost) }}</span></template>
            </el-table-column>
            <el-table-column label="差异金额" width="120" align="right">
              <template #default="{ row }">
                <span :class="row.varianceAmount > 0 ? 'amount-over' : row.varianceAmount < 0 ? 'amount-save' : ''">
                  {{ row.varianceAmount > 0 ? '+' : '' }}{{ formatAmount(row.varianceAmount) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="差异率" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="Math.abs(row.varianceRate||0) > 10 ? 'danger' : Math.abs(row.varianceRate||0) > 5 ? 'warning' : 'success'" size="small">
                  {{ row.varianceRate?.toFixed(2) }}%
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="材料差异" width="110" align="right">
              <template #default="{ row }"><span class="text-secondary">{{ formatAmount(row.materialVariance) }}</span></template>
            </el-table-column>
            <el-table-column label="人工差异" width="110" align="right">
              <template #default="{ row }"><span class="text-secondary">{{ formatAmount(row.laborVariance) }}</span></template>
            </el-table-column>
            <el-table-column label="价格差异" width="110" align="right">
              <template #default="{ row }"><span class="text-secondary">{{ formatAmount(row.priceVariance) }}</span></template>
            </el-table-column>
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewVarianceDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="variancePagination.pageNum"
              v-model:page-size="variancePagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="variancePagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="loadVarianceData"
              @size-change="loadVarianceData"
            />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 差异详情弹窗 -->
    <el-dialog v-model="varianceDetailVisible" title="成本差异详情" width="620px">
      <el-descriptions v-if="currentVariance" :column="2" border>
        <el-descriptions-item label="分析期间">{{ currentVariance.analysisPeriod }}</el-descriptions-item>
        <el-descriptions-item label="商品编码">{{ currentVariance.productCode }}</el-descriptions-item>
        <el-descriptions-item label="标准成本">{{ formatAmount(currentVariance.standardCost) }} 元</el-descriptions-item>
        <el-descriptions-item label="实际成本">{{ formatAmount(currentVariance.actualCost) }} 元</el-descriptions-item>
        <el-descriptions-item label="差异金额">
          <span :class="currentVariance.varianceAmount > 0 ? 'amount-over' : 'amount-save'">
            {{ currentVariance.varianceAmount > 0 ? '+' : '' }}{{ formatAmount(currentVariance.varianceAmount) }} 元
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="差异率">{{ currentVariance.varianceRate?.toFixed(2) }}%</el-descriptions-item>
        <el-descriptions-item label="材料差异">{{ formatAmount(currentVariance.materialVariance) }} 元</el-descriptions-item>
        <el-descriptions-item label="人工差异">{{ formatAmount(currentVariance.laborVariance) }} 元</el-descriptions-item>
        <el-descriptions-item label="价格差异">{{ formatAmount(currentVariance.priceVariance) }} 元</el-descriptions-item>
        <el-descriptions-item label="数量差异">{{ formatAmount(currentVariance.quantityVariance) }} 元</el-descriptions-item>
        <el-descriptions-item label="分析时间" :span="2">{{ currentVariance.createTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="varianceDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 计算差异参数弹窗 -->
    <el-dialog v-model="calcVarianceVisible" title="计算成本差异" width="480px">
      <el-form :model="calcVarianceForm" label-width="110px">
        <el-form-item label="法人主体编码">
          <el-input v-model="calcVarianceForm.legalEntityCode" placeholder="请输入法人主体编码" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="calcVarianceForm.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="calcVarianceForm.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="calcVarianceVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCalculateVariance" :loading="varianceCalcLoading">开始计算</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const BASE_URL = '/api'
const authHeaders = () => ({ Authorization: `Bearer ${localStorage.getItem('token') || ''}` })

// ===== 常量映射 =====
const txTypeMap: Record<string, { label: string; type: string }> = {
  PURCHASE:   { label: '采购入库', type: '' },
  PRODUCTION: { label: '生产完工', type: 'success' },
  SALES:      { label: '销售出库', type: 'warning' },
  ADJUSTMENT: { label: '成本调整', type: 'info' }
}

// ===== 顶部统计 =====
const costStats = reactive({ avgCost: 0, totalInventoryCost: 0, varianceCount: 0, totalVarianceAmount: 0 })

// ===== Tab =====
const activeTab = ref('query')

// ===== 成本查询 =====
const costQueryForm = reactive({ productCode: '', warehouseCode: '', legalEntityCode: '' })
const currentCost = ref<any>(null)
const transactionHistory = ref<any[]>([])
const queryLoading = ref(false)

// ===== BOM卷积 =====
const rollupForm = reactive({ productId: 1, legalEntityId: 1, calculationDate: '' })
const rollupResult = ref<any>(null)
const rollupTree = ref<any[]>([])
const rollupLoading = ref(false)
const rollupDetailLoading = ref(false)

// ===== 差异分析 =====
const varianceSearchForm = reactive({ productCode: '', varianceType: '', legalEntityCode: '' })
const varianceList = ref<any[]>([])
const varianceLoading = ref(false)
const variancePagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const trendData = ref<any[]>([])
const varianceDetailVisible = ref(false)
const currentVariance = ref<any>(null)
const calcVarianceVisible = ref(false)
const varianceCalcLoading = ref(false)
const calcVarianceForm = reactive({ legalEntityCode: '', startTime: '', endTime: '' })

// ===== 工具函数 =====
const formatAmount = (val: number | null | undefined) => {
  if (val == null) return '0.00'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const getBarHeight = (val: number) => {
  if (!trendData.value.length) return 0
  const max = Math.max(...trendData.value.map(d => Math.abs(d.varianceAmount || 0)))
  return max > 0 ? Math.round(Math.abs(val) / max * 80) : 4
}

// ===== 成本查询 =====
const handleQueryCost = async () => {
  if (!costQueryForm.productCode) { ElMessage.warning('请输入商品编码'); return }
  queryLoading.value = true
  try {
    const [costRes] = await Promise.all([
      axios.get(`${BASE_URL}/cost/calculation/current-cost`, { params: costQueryForm, headers: authHeaders() })
    ])
    if (costRes.data.code === 200) {
      currentCost.value = costRes.data.data
      await loadTransactionHistory()
    } else {
      ElMessage.error(costRes.data.message || '查询失败')
    }
  } catch { ElMessage.error('查询成本失败') } finally { queryLoading.value = false }
}

const loadTransactionHistory = async () => {
  try {
    const res = await axios.get(`${BASE_URL}/cost/calculation/transaction-history`, {
      params: { ...costQueryForm, limit: 20 },
      headers: authHeaders()
    })
    if (res.data.code === 200) transactionHistory.value = res.data.data || []
  } catch { /* 静默 */ }
}

const resetCostQuery = () => {
  Object.assign(costQueryForm, { productCode: '', warehouseCode: '', legalEntityCode: '' })
  currentCost.value = null
  transactionHistory.value = []
}

// ===== BOM卷积 =====
const handleCalculateRollup = async () => {
  rollupLoading.value = true
  try {
    const res = await axios.post(`${BASE_URL}/cost/rollup/calculate`, null, {
      params: rollupForm,
      headers: authHeaders()
    })
    if (res.data.code === 200) {
      rollupResult.value = res.data.data
      ElMessage.success('成本卷积计算完成')
      await handleViewRollupDetail()
    } else {
      ElMessage.error(res.data.message || '计算失败')
    }
  } catch { ElMessage.error('计算失败') } finally { rollupLoading.value = false }
}

const handleViewRollupDetail = async () => {
  rollupDetailLoading.value = true
  try {
    const res = await axios.get(`${BASE_URL}/cost/rollup/detail`, {
      params: { productId: rollupForm.productId, legalEntityId: rollupForm.legalEntityId },
      headers: authHeaders()
    })
    if (res.data.code === 200) {
      rollupResult.value = rollupResult.value || res.data.data
      rollupTree.value = buildRollupTree(res.data.data?.calcDetail)
    }
  } catch { /* 静默 */ } finally { rollupDetailLoading.value = false }
}

const buildRollupTree = (detail: any): any[] => {
  if (!detail) return []
  if (Array.isArray(detail)) {
    return detail.map((item: any) => ({
      label: `${item.productCode || item.materialCode} (${item.materialName || ''})`,
      unitCost: item.unitCost || 0,
      quantity: item.quantity,
      children: item.children ? buildRollupTree(item.children) : []
    }))
  }
  return []
}

// ===== 差异分析 =====
const loadVarianceData = async () => {
  varianceLoading.value = true
  try {
    const params = { pageNum: variancePagination.pageNum, pageSize: variancePagination.pageSize, ...varianceSearchForm }
    const res = await axios.get(`${BASE_URL}/cost/variance/page`, { params, headers: authHeaders() })
    if (res.data.code === 200) {
      varianceList.value = res.data.data?.records || []
      variancePagination.total = res.data.data?.total || 0
    }
  } catch { ElMessage.error('加载差异分析失败') } finally { varianceLoading.value = false }
  // 同时加载趋势
  loadVarianceTrend()
}

const loadVarianceTrend = async () => {
  try {
    const res = await axios.get(`${BASE_URL}/cost/variance/trend`, {
      params: { productCode: varianceSearchForm.productCode, legalEntityCode: varianceSearchForm.legalEntityCode, days: 30 },
      headers: authHeaders()
    })
    if (res.data.code === 200) trendData.value = res.data.data || []
  } catch { /* 静默 */ }
}

const resetVarianceSearch = () => {
  Object.assign(varianceSearchForm, { productCode: '', varianceType: '', legalEntityCode: '' })
  variancePagination.pageNum = 1
  loadVarianceData()
}

const handleCalculateVariance = () => { calcVarianceVisible.value = true }

const submitCalculateVariance = async () => {
  varianceCalcLoading.value = true
  try {
    const res = await axios.post(`${BASE_URL}/cost/variance/batch-calculate`, null, {
      params: calcVarianceForm,
      headers: authHeaders()
    })
    if (res.data.code === 200) {
      ElMessage.success('差异计算完成')
      calcVarianceVisible.value = false
      loadVarianceData()
    } else {
      ElMessage.error(res.data.message || '计算失败')
    }
  } catch { ElMessage.error('计算失败') } finally { varianceCalcLoading.value = false }
}

const handleViewVarianceDetail = async (row: any) => {
  try {
    const res = await axios.get(`${BASE_URL}/cost/variance/detail/${row.id}`, { headers: authHeaders() })
    if (res.data.code === 200) {
      currentVariance.value = res.data.data
      varianceDetailVisible.value = true
    }
  } catch { ElMessage.error('加载详情失败') }
}

onMounted(() => {
  loadVarianceData()
})
</script>

<style scoped lang="scss">
.cost-container { padding: 0; }

.stat-row { margin-bottom: 16px; }
.stat-card {
  display: flex; align-items: center; gap: 14px;
  padding: 18px 20px; border-radius: 10px; background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  .stat-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center;
    .el-icon { font-size: 22px; color: #fff; } }
  .stat-value { font-size: 20px; font-weight: 700; line-height: 1.2; }
  .stat-label { font-size: 12px; color: #909399; margin-top: 4px; }
}
.c-blue .stat-icon { background: linear-gradient(135deg,#5b86e5,#36d1dc); }
.c-blue .stat-value { color: #409eff; }
.c-green .stat-icon { background: linear-gradient(135deg,#56ab2f,#a8e063); }
.c-green .stat-value { color: #67c23a; }
.c-orange .stat-icon { background: linear-gradient(135deg,#f7971e,#ffd200); }
.c-orange .stat-value { color: #e6a23c; }
.c-red .stat-icon { background: linear-gradient(135deg,#f85032,#e73827); }
.c-red .stat-value { color: #f56c6c; }

.main-tabs { :deep(.el-tabs__header) { margin-bottom: 0; } }
.search-card { margin-bottom: 12px; }
.table-card { }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }

.cost-result-row { margin-top: 0; }
.cost-result-card { height: 100%; }
.card-title { font-size: 14px; font-weight: 600; color: #303133; }
.card-header-flex { display: flex; align-items: center; justify-content: space-between; }

.amount-highlight { color: #409eff; font-weight: 600; }
.amount-total { color: #e6a23c; font-weight: 700; font-size: 15px; }
.amount-over { color: #f56c6c; font-weight: 600; }
.amount-save { color: #67c23a; font-weight: 600; }
.text-secondary { color: #909399; }

/* 树形结构 */
.rollup-tree {
  :deep(.el-tree-node__content) { height: 36px; }
}
.tree-node { display: flex; align-items: center; gap: 12px; width: 100%; }
.tree-label { flex: 1; font-size: 13px; color: #303133; }
.tree-cost { font-size: 12px; color: #409eff; font-weight: 600; }
.tree-qty { font-size: 12px; color: #909399; }

/* 趋势图 */
.trend-card { margin-bottom: 12px; }
.trend-chart { padding: 8px 0; overflow-x: auto; }
.trend-bars {
  display: flex; align-items: flex-end; gap: 4px;
  min-height: 100px; padding: 8px 0;
}
.trend-bar-item {
  display: flex; flex-direction: column; align-items: center; gap: 4px;
  flex: 1; min-width: 28px;
}
.trend-bar-fill {
  width: 100%; border-radius: 3px 3px 0 0; min-height: 4px;
  transition: height 0.4s;
}
.bar-positive { background: linear-gradient(180deg, #f56c6c, #f78989); }
.bar-negative { background: linear-gradient(180deg, #67c23a, #95d475); }
.trend-bar-label { font-size: 10px; color: #909399; white-space: nowrap; }
</style>
