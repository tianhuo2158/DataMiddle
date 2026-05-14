<template>
  <div class="forward-warehouse-page">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 前置仓列表（左侧） + 库存明细（右侧） -->
    <el-row :gutter="16" style="margin-top:16px">
      <!-- 前置仓列表 -->
      <el-col :span="7">
        <el-card>
          <template #header>
            <span style="font-weight:600">前置仓列表</span>
            <el-tag size="small" style="margin-left:8px">{{ forwardWarehouses.length }} 个</el-tag>
          </template>
          <div
            v-for="wh in forwardWarehouses" :key="wh.id"
            class="wh-item"
            :class="{ active: selectedWhId === wh.id }"
            @click="selectWarehouse(wh)"
          >
            <div class="wh-name">{{ wh.warehouseName }}</div>
            <div class="wh-meta">
              <el-tag size="small" :type="wh.availableQty > wh.skuCount * 10 ? 'success' : 'warning'">
                可用 {{ wh.availableQty }}
              </el-tag>
              <span class="wh-city">{{ wh.city }}</span>
            </div>
            <el-progress
              :percentage="getStockHealthPct(wh)"
              :color="getHealthColor(wh)"
              :stroke-width="4"
              style="margin-top:4px"
            />
          </div>
          <el-empty v-if="forwardWarehouses.length === 0" description="暂无前置仓数据" />
        </el-card>
      </el-col>

      <!-- 库存明细 -->
      <el-col :span="17">
        <el-card>
          <template #header>
            <div style="display:flex;align-items:center;gap:12px">
              <span style="font-weight:600">
                {{ selectedWarehouse ? selectedWarehouse.warehouseName + ' - 库存明细' : '请选择前置仓' }}
              </span>
              <el-button size="small" type="primary" @click="triggerRoutingDialog = true"
                :disabled="!selectedWhId">
                寻源补货
              </el-button>
              <el-button size="small" @click="syncStock" :loading="syncing">同步快照</el-button>
            </div>
          </template>

          <!-- 搜索 -->
          <el-form :inline="true" style="margin-bottom:12px">
            <el-form-item label="商品编码">
              <el-input v-model="query.productCode" clearable placeholder="请输入" style="width:140px" />
            </el-form-item>
            <el-form-item label="商品名称">
              <el-input v-model="query.productName" clearable placeholder="请输入" style="width:140px" />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="query.lowStock">仅低库存</el-checkbox>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadStockDetail">查询</el-button>
              <el-button @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="stockList" v-loading="loading" stripe border>
            <el-table-column prop="productCode" label="商品编码" width="120" />
            <el-table-column prop="productName" label="商品名称" min-width="160" />
            <el-table-column prop="availableQty" label="可用库存" width="90">
              <template #default="{ row }">
                <el-tag :type="row.availableQty > row.replenishThreshold ? 'success' : 'danger'">
                  {{ row.availableQty }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="lockedQty" label="锁定库存" width="90" />
            <el-table-column prop="inTransitQty" label="在途库存" width="90">
              <template #default="{ row }">
                <span :style="row.inTransitQty > 0 ? 'color:#409eff;font-weight:600' : ''">
                  {{ row.inTransitQty }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="transferableQty" label="可调拨数量" width="100">
              <template #default="{ row }">
                <el-tag type="info">{{ row.transferableQty }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="totalQty" label="总库存" width="80" />
            <el-table-column prop="replenishThreshold" label="补货阈值" width="90" />
            <el-table-column label="库存状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.availableQty <= row.replenishThreshold ? 'danger' : 'success'" size="small">
                  {{ row.availableQty <= row.replenishThreshold ? '需补货' : '正常' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="warning" @click="triggerSingleRouting(row)">寻源</el-button>
                <el-button size="small" @click="viewDistribution(row)">分布</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            layout="total, prev, pager, next"
            style="margin-top:12px;text-align:right"
            @change="loadStockDetail"
          />
        </el-card>
      </el-col>
    </el-row>

    <!-- 寻源补货弹框 -->
    <el-dialog v-model="triggerRoutingDialog" title="寻源补货" width="480px">
      <el-form :model="routingForm" label-width="100px">
        <el-form-item label="发起仓库">
          <el-input :value="selectedWarehouse?.warehouseName" disabled />
        </el-form-item>
        <el-form-item label="商品ID" required>
          <el-input-number v-model="routingForm.productId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="申请数量" required>
          <el-input-number v-model="routingForm.requestedQty" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="触发来源">
          <el-input v-model="routingForm.triggerSource" placeholder="如: ORDER-2026001" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="triggerRoutingDialog = false">取消</el-button>
        <el-button type="primary" @click="submitRouting" :loading="routingLoading">提交寻源</el-button>
      </template>
    </el-dialog>

    <!-- 全链路分布弹框 -->
    <el-dialog v-model="distributionDialog" :title="'商品库存分布 - ' + distributionProduct" width="700px">
      <el-table :data="distributionData" border>
        <el-table-column prop="warehouseName" label="仓库名称" min-width="140" />
        <el-table-column prop="warehouseCategory" label="仓库类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getCategoryTagType(row.warehouseCategory)" size="small">
              {{ getCategoryLabel(row.warehouseCategory) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="availableQty" label="可用" width="80" />
        <el-table-column prop="lockedQty" label="锁定" width="80" />
        <el-table-column prop="inTransitQty" label="在途" width="80" />
        <el-table-column prop="presaleQty" label="预售占用" width="90" />
        <el-table-column prop="transferableQty" label="可调拨" width="90">
          <template #default="{ row }">
            <el-tag type="info">{{ row.transferableQty }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalQty" label="总计" width="80" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const baseUrl = '/api/inventory/multi-warehouse'

// ---- 状态 ----
const forwardWarehouses = ref([])
const selectedWhId = ref(null)
const selectedWarehouse = ref(null)
const stockList = ref([])
const loading = ref(false)
const syncing = ref(false)
const triggerRoutingDialog = ref(false)
const routingLoading = ref(false)
const distributionDialog = ref(false)
const distributionData = ref([])
const distributionProduct = ref('')

const query = reactive({ productCode: '', productName: '', lowStock: false })
const pagination = reactive({ current: 1, size: 20, total: 0 })
const routingForm = reactive({ productId: null, requestedQty: 100, triggerSource: 'MANUAL' })

// ---- 统计卡片 ----
const statCards = computed(() => {
  const total = forwardWarehouses.value.reduce((s, w) => s + (w.availableQty || 0), 0)
  const inTransit = forwardWarehouses.value.reduce((s, w) => s + (w.inTransitQty || 0), 0)
  const low = forwardWarehouses.value.filter(w => getStockHealthPct(w) < 30).length
  return [
    { label: '前置仓数量', value: forwardWarehouses.value.length, color: '#409eff' },
    { label: '总可用库存', value: total, color: '#67c23a' },
    { label: '在途库存', value: inTransit, color: '#e6a23c' },
    { label: '低库存仓位', value: low, color: low > 0 ? '#f56c6c' : '#67c23a' }
  ]
})

// ---- 方法 ----
function getStockHealthPct(wh) {
  if (!wh.totalQty || wh.totalQty === 0) return 0
  return Math.min(100, Math.round((wh.availableQty / wh.totalQty) * 100))
}
function getHealthColor(wh) {
  const pct = getStockHealthPct(wh)
  if (pct >= 60) return '#67c23a'
  if (pct >= 30) return '#e6a23c'
  return '#f56c6c'
}
function getCategoryTagType(cat) {
  const map = { PHYSICAL: 'info', FORWARD: 'warning', VIRTUAL: 'primary' }
  return map[cat] || ''
}
function getCategoryLabel(cat) {
  const map = { PHYSICAL: '总仓', FORWARD: '前置仓', VIRTUAL: '虚拟仓' }
  return map[cat] || cat
}

async function loadForwardWarehouses() {
  try {
    const res = await axios.get(`${baseUrl}/stock/summary`, { params: { category: 'FORWARD' } })
    forwardWarehouses.value = res.data.data || []
    if (forwardWarehouses.value.length > 0 && !selectedWhId.value) {
      selectWarehouse(forwardWarehouses.value[0])
    }
  } catch (e) {
    ElMessage.error('加载前置仓列表失败')
  }
}

function selectWarehouse(wh) {
  selectedWhId.value = wh.id
  selectedWarehouse.value = wh
  loadStockDetail()
}

async function loadStockDetail() {
  if (!selectedWhId.value) return
  loading.value = true
  try {
    const res = await axios.get(`${baseUrl}/forward/stock`, {
      params: {
        current: pagination.current,
        size: pagination.size,
        warehouseId: selectedWhId.value,
        productCode: query.productCode || undefined,
        productName: query.productName || undefined,
        lowStock: query.lowStock || undefined
      }
    })
    const page = res.data.data || {}
    stockList.value = page.records || []
    pagination.total = page.total || 0
  } catch (e) {
    ElMessage.error('加载库存明细失败')
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.productCode = ''
  query.productName = ''
  query.lowStock = false
  pagination.current = 1
  loadStockDetail()
}

async function syncStock() {
  syncing.value = true
  try {
    await axios.post(`${baseUrl}/stock/sync`)
    ElMessage.success('库存快照同步成功')
    await loadForwardWarehouses()
    await loadStockDetail()
  } catch (e) {
    ElMessage.error('同步失败')
  } finally {
    syncing.value = false
  }
}

function triggerSingleRouting(row) {
  routingForm.productId = row.productId
  routingForm.requestedQty = row.replenishThreshold ? row.replenishThreshold * 3 : 100
  triggerRoutingDialog.value = true
}

async function submitRouting() {
  if (!routingForm.productId || !routingForm.requestedQty) {
    ElMessage.warning('请填写商品ID和申请数量')
    return
  }
  routingLoading.value = true
  try {
    const res = await axios.post(`${baseUrl}/routing/trigger`, {
      sourceWarehouseId: selectedWhId.value,
      productId: routingForm.productId,
      requestedQty: routingForm.requestedQty,
      triggerSource: routingForm.triggerSource || 'MANUAL'
    })
    const result = res.data.data
    if (result.status === 'PENDING') {
      ElMessage.success(`寻源请求已提交 | 日志号: ${result.logNo} | ${result.message}`)
    } else {
      ElMessage.warning(`寻源结果: ${result.status} - ${result.message}`)
    }
    triggerRoutingDialog.value = false
  } catch (e) {
    ElMessage.error('寻源提交失败')
  } finally {
    routingLoading.value = false
  }
}

async function viewDistribution(row) {
  distributionProduct.value = row.productName || row.productCode
  try {
    const res = await axios.get(`${baseUrl}/product/${row.productId}/distribution`)
    distributionData.value = res.data.data || []
    distributionDialog.value = true
  } catch (e) {
    ElMessage.error('查询分布失败')
  }
}

onMounted(loadForwardWarehouses)
</script>

<style scoped>
.forward-warehouse-page { padding: 16px; }
.stat-card { text-align: center; }
.stat-value { font-size: 28px; font-weight: 700; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.wh-item {
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
  margin-bottom: 8px;
  border: 1px solid #e4e7ed;
  transition: all 0.2s;
}
.wh-item:hover { border-color: #409eff; background: #f0f7ff; }
.wh-item.active { border-color: #409eff; background: #ecf5ff; }
.wh-name { font-weight: 600; font-size: 14px; }
.wh-meta { display: flex; align-items: center; justify-content: space-between; margin-top: 4px; }
.wh-city { font-size: 12px; color: #909399; }
</style>
