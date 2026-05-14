<template>
  <div class="main-warehouse-page">
    <!-- 顶部总仓概览 -->
    <el-row :gutter="16" class="overview-row">
      <el-col :span="6" v-for="card in overviewCards" :key="card.label">
        <el-card shadow="never" class="overview-card">
          <div class="ov-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="ov-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <!-- 左：总仓选择 -->
      <el-col :span="6">
        <el-card>
          <template #header><span style="font-weight:600">总仓列表</span></template>
          <div
            v-for="wh in mainWarehouses" :key="wh.id"
            class="main-wh-item"
            :class="{ active: selectedWhId === wh.id }"
            @click="selectWarehouse(wh)"
          >
            <div style="font-weight:600">{{ wh.warehouseName }}</div>
            <div style="font-size:12px;color:#909399;margin-top:2px">{{ wh.city }} | SKU {{ wh.skuCount }}</div>
            <div style="margin-top:6px">
              <span class="qty-badge">总 {{ wh.totalQty }}</span>
              <span class="qty-badge avail">可用 {{ wh.availableQty }}</span>
              <span class="qty-badge lock">锁定 {{ wh.lockedQty }}</span>
            </div>
          </div>
        </el-card>

        <!-- 总仓下属子仓 -->
        <el-card style="margin-top:12px" v-if="selectedWhId">
          <template #header>
            <span style="font-weight:600">下属子仓</span>
            <el-tag size="small" style="margin-left:8px">{{ subWarehouses.length }}</el-tag>
          </template>
          <div v-for="sw in subWarehouses" :key="sw.id" class="sub-wh-item">
            <el-tag size="small" :type="sw.warehouseCategory === 'FORWARD' ? 'warning' : 'primary'">
              {{ sw.warehouseCategory === 'FORWARD' ? '前置仓' : '虚拟仓' }}
            </el-tag>
            <span style="margin-left:6px;font-size:13px">{{ sw.warehouseName }}</span>
            <div style="font-size:12px;color:#909399;margin-top:2px">
              可用: {{ sw.availableQty }} | 可调拨: {{ sw.transferableQty }}
            </div>
          </div>
          <el-empty v-if="subWarehouses.length === 0" description="暂无子仓" :image-size="60" />
        </el-card>
      </el-col>

      <!-- 右：总仓库存明细 -->
      <el-col :span="18">
        <el-card>
          <template #header>
            <div style="display:flex;align-items:center;gap:12px;flex-wrap:wrap">
              <span style="font-weight:600">
                {{ selectedWarehouse ? selectedWarehouse.warehouseName + ' 库存明细' : '请选择总仓' }}
              </span>
              <el-space>
                <el-button size="small" type="primary" @click="syncStock" :loading="syncing">同步快照</el-button>
                <el-button size="small" type="warning" @click="showRoutingLogs">寻源日志</el-button>
              </el-space>
            </div>
          </template>

          <el-form :inline="true" style="margin-bottom:12px">
            <el-form-item label="商品编码">
              <el-input v-model="query.productCode" clearable style="width:130px" />
            </el-form-item>
            <el-form-item label="商品名称">
              <el-input v-model="query.productName" clearable style="width:140px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadDetail">查询</el-button>
              <el-button @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="stockList" v-loading="loading" stripe border>
            <el-table-column prop="productCode" label="商品编码" width="120" />
            <el-table-column prop="productName" label="商品名称" min-width="160" />
            <el-table-column prop="totalQty" label="总库存" width="90">
              <template #default="{ row }">
                <span style="font-weight:600">{{ row.totalQty }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="availableQty" label="可用库存" width="90">
              <template #default="{ row }">
                <el-tag type="success">{{ row.availableQty }}</el-tag>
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
            <el-table-column prop="transferableQty" label="可调拨" width="90">
              <template #default="{ row }">
                <el-tag type="info">{{ row.transferableQty }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="presaleQty" label="预售占用" width="90">
              <template #default="{ row }">
                <span style="color:#e6a23c">{{ row.presaleQty }}</span>
              </template>
            </el-table-column>
            <el-table-column label="分布查看" width="90" fixed="right">
              <template #default="{ row }">
                <el-button size="small" link type="primary" @click="viewDistribution(row)">
                  查分布
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            layout="total, prev, pager, next"
            style="margin-top:12px;text-align:right"
            @change="loadDetail"
          />
        </el-card>

        <!-- 寻源日志表格（折叠区域） -->
        <el-card style="margin-top:16px" v-if="showLogs">
          <template #header>
            <div style="display:flex;align-items:center;justify-content:space-between">
              <span style="font-weight:600">寻源日志（待审批）</span>
              <el-button size="small" @click="showLogs = false">收起</el-button>
            </div>
          </template>
          <el-table :data="routingLogs" v-loading="logsLoading" border size="small">
            <el-table-column prop="logNo" label="日志号" width="170" />
            <el-table-column prop="sourceWarehouseName" label="发起仓" width="130" />
            <el-table-column prop="productName" label="商品" min-width="130" />
            <el-table-column prop="requestedQty" label="申请数量" width="85" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getLogStatusType(row.status)" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button v-if="row.status === 'PENDING'"
                  size="small" type="success" @click="approveLog(row)">
                  审批通过
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 商品分布弹框 -->
    <el-dialog v-model="distDialog" :title="'库存全链路分布 - ' + distProduct" width="720px">
      <el-table :data="distData" border>
        <el-table-column prop="warehouseName" label="仓库" min-width="140" />
        <el-table-column prop="warehouseCategory" label="类型" width="90">
          <template #default="{ row }">
            <el-tag :type="catTagType(row.warehouseCategory)" size="small">
              {{ catLabel(row.warehouseCategory) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="availableQty" label="可用" width="75" />
        <el-table-column prop="presaleQty" label="预售占用" width="90" />
        <el-table-column prop="lockedQty" label="锁定" width="75" />
        <el-table-column prop="inTransitQty" label="在途" width="75" />
        <el-table-column prop="transferableQty" label="可调拨" width="85">
          <template #default="{ row }">
            <el-tag type="info">{{ row.transferableQty }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalQty" label="总计" width="75" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const baseUrl = '/api/inventory/multi-warehouse'

const mainWarehouses = ref([])
const subWarehouses = ref([])
const selectedWhId = ref(null)
const selectedWarehouse = ref(null)
const stockList = ref([])
const loading = ref(false)
const syncing = ref(false)
const showLogs = ref(false)
const logsLoading = ref(false)
const routingLogs = ref([])
const distDialog = ref(false)
const distData = ref([])
const distProduct = ref('')

const query = reactive({ productCode: '', productName: '' })
const pagination = reactive({ current: 1, size: 20, total: 0 })

const overviewCards = computed(() => {
  const totalSkus = mainWarehouses.value.reduce((s, w) => s + (w.skuCount || 0), 0)
  const totalAvail = mainWarehouses.value.reduce((s, w) => s + Number(w.availableQty || 0), 0)
  const totalInTransit = mainWarehouses.value.reduce((s, w) => s + Number(w.inTransitQty || 0), 0)
  const totalTransferable = mainWarehouses.value.reduce((s, w) => s + Number(w.transferableQty || 0), 0)
  return [
    { label: '总仓数量', value: mainWarehouses.value.length, color: '#409eff' },
    { label: '总SKU数', value: totalSkus, color: '#67c23a' },
    { label: '全部可用库存', value: totalAvail, color: '#67c23a' },
    { label: '可调拨总量', value: totalTransferable, color: '#e6a23c' }
  ]
})

function catTagType(c) {
  return { PHYSICAL: 'info', FORWARD: 'warning', VIRTUAL: 'primary' }[c] || ''
}
function catLabel(c) {
  return { PHYSICAL: '总仓', FORWARD: '前置仓', VIRTUAL: '虚拟仓' }[c] || c
}
function getLogStatusType(s) {
  const m = { PENDING: 'warning', APPROVED: 'success', COMPLETED: 'info', REJECTED: 'danger' }
  return m[s] || ''
}

async function loadMainWarehouses() {
  try {
    const res = await axios.get(`${baseUrl}/stock/summary`, { params: { category: 'PHYSICAL' } })
    mainWarehouses.value = res.data.data || []
    if (mainWarehouses.value.length > 0 && !selectedWhId.value) {
      selectWarehouse(mainWarehouses.value[0])
    }
  } catch (e) {
    ElMessage.error('加载总仓列表失败')
  }
}

async function selectWarehouse(wh) {
  selectedWhId.value = wh.id
  selectedWarehouse.value = wh
  loadDetail()
  // 加载下属子仓
  try {
    const res = await axios.get(`${baseUrl}/stock/summary`, { params: { parentId: wh.id } })
    subWarehouses.value = (res.data.data || []).filter(w => w.id !== wh.id)
  } catch (e) {}
}

async function loadDetail() {
  if (!selectedWhId.value) return
  loading.value = true
  try {
    const res = await axios.get(`${baseUrl}/main/stock`, {
      params: {
        current: pagination.current,
        size: pagination.size,
        warehouseId: selectedWhId.value,
        productCode: query.productCode || undefined,
        productName: query.productName || undefined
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
  pagination.current = 1
  loadDetail()
}

async function syncStock() {
  syncing.value = true
  try {
    await axios.post(`${baseUrl}/stock/sync`)
    ElMessage.success('同步成功')
    await loadMainWarehouses()
  } catch (e) {
    ElMessage.error('同步失败')
  } finally {
    syncing.value = false
  }
}

async function showRoutingLogs() {
  showLogs.value = true
  logsLoading.value = true
  try {
    const res = await axios.get(`${baseUrl}/routing/logs`, {
      params: { current: 1, size: 20, status: 'PENDING' }
    })
    routingLogs.value = (res.data.data || {}).records || []
  } catch (e) {
    ElMessage.error('加载寻源日志失败')
  } finally {
    logsLoading.value = false
  }
}

async function approveLog(row) {
  await ElMessageBox.confirm(`确认审批通过 ${row.logNo}，调拨数量 ${row.requestedQty}？`, '确认审批', { type: 'warning' })
  try {
    await axios.put(`${baseUrl}/routing/approve/${row.id}`, null, {
      params: { approvedQty: row.requestedQty, operator: 'admin' }
    })
    ElMessage.success('审批成功')
    showRoutingLogs()
  } catch (e) {
    ElMessage.error('审批失败')
  }
}

async function viewDistribution(row) {
  distProduct.value = row.productName || row.productCode
  try {
    const res = await axios.get(`${baseUrl}/product/${row.productId}/distribution`)
    distData.value = res.data.data || []
    distDialog.value = true
  } catch (e) { ElMessage.error('查询失败') }
}

onMounted(loadMainWarehouses)
</script>

<style scoped>
.main-warehouse-page { padding: 16px; }
.overview-card { text-align: center; }
.ov-value { font-size: 26px; font-weight: 700; }
.ov-label { font-size: 13px; color: #909399; margin-top: 4px; }
.main-wh-item {
  padding: 10px 12px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.main-wh-item:hover { border-color: #409eff; background: #f0f7ff; }
.main-wh-item.active { border-color: #409eff; background: #ecf5ff; }
.qty-badge {
  display: inline-block;
  background: #f4f4f5;
  color: #606266;
  border-radius: 4px;
  padding: 1px 6px;
  font-size: 11px;
  margin-right: 4px;
}
.qty-badge.avail { background: #f0f9eb; color: #67c23a; }
.qty-badge.lock { background: #fdf6ec; color: #e6a23c; }
.sub-wh-item {
  padding: 8px;
  border-bottom: 1px solid #f0f0f0;
}
.sub-wh-item:last-child { border-bottom: none; }
</style>
