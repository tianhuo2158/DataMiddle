<template>
  <div class="virtual-warehouse-page">
    <!-- 虚拟仓类型筛选 Tabs -->
    <el-tabs v-model="activeVirtualType" @tab-change="onTypeChange">
      <el-tab-pane label="全部虚拟仓" name="" />
      <el-tab-pane label="大促仓" name="CAMPAIGN" />
      <el-tab-pane label="私域渠道仓" name="CHANNEL" />
      <el-tab-pane label="预售仓" name="PRESALE" />
      <el-tab-pane label="节日仓" name="FESTIVAL" />
    </el-tabs>

    <el-row :gutter="16">
      <!-- 左侧：虚拟仓卡片列表 -->
      <el-col :span="8">
        <el-row :gutter="12">
          <el-col :span="24" v-for="wh in filteredVirtualWarehouses" :key="wh.id" style="margin-bottom:12px">
            <el-card
              shadow="hover"
              class="vwh-card"
              :class="{ selected: selectedWhId === wh.id }"
              @click="selectWarehouse(wh)"
            >
              <div class="vwh-header">
                <span class="vwh-name">{{ wh.warehouseName }}</span>
                <el-tag size="small" :type="getVirtualTypeColor(wh.virtualType)">
                  {{ getVirtualTypeLabel(wh.virtualType) }}
                </el-tag>
              </div>
              <el-row :gutter="8" style="margin-top:10px">
                <el-col :span="8">
                  <div class="metric-block">
                    <div class="metric-val text-success">{{ wh.availableQty }}</div>
                    <div class="metric-name">可用</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="metric-block">
                    <div class="metric-val text-warning">{{ wh.presaleQty }}</div>
                    <div class="metric-name">预售占用</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="metric-block">
                    <div class="metric-val text-info">{{ wh.transferableQty }}</div>
                    <div class="metric-name">可调拨</div>
                  </div>
                </el-col>
              </el-row>
              <!-- 配额使用率 -->
              <div style="margin-top:8px;font-size:12px;color:#909399">
                配额使用率：{{ getQuotaUsagePct(wh) }}%
              </div>
              <el-progress
                :percentage="getQuotaUsagePct(wh)"
                :color="getQuotaColor(wh)"
                :stroke-width="5"
              />
            </el-card>
          </el-col>
        </el-row>
      </el-col>

      <!-- 右侧：商品明细 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <div style="display:flex;align-items:center;gap:12px;flex-wrap:wrap">
              <span style="font-weight:600">
                {{ selectedWarehouse ? selectedWarehouse.warehouseName + ' 配额明细' : '请选择虚拟仓' }}
              </span>
              <el-space>
                <el-button size="small" type="warning" @click="routingDialog = true" :disabled="!selectedWhId">
                  寻源补货
                </el-button>
                <el-button size="small" type="success" @click="syncStock" :loading="syncing">
                  同步快照
                </el-button>
              </el-space>
            </div>
          </template>

          <el-form :inline="true" style="margin-bottom:12px">
            <el-form-item label="商品编码">
              <el-input v-model="query.productCode" clearable style="width:130px" />
            </el-form-item>
            <el-form-item label="商品名称">
              <el-input v-model="query.productName" clearable style="width:130px" />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="query.lowStock">仅低配额</el-checkbox>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadDetail">查询</el-button>
              <el-button @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="stockList" v-loading="loading" stripe border>
            <el-table-column prop="productCode" label="商品编码" width="120" />
            <el-table-column prop="productName" label="商品名称" min-width="150" />
            <el-table-column prop="totalQty" label="总配额" width="80" />
            <el-table-column prop="availableQty" label="可用库存" width="90">
              <template #default="{ row }">
                <el-tag :type="row.availableQty > 0 ? 'success' : 'danger'">
                  {{ row.availableQty }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="presaleQty" label="预售占用" width="90">
              <template #default="{ row }">
                <span style="color:#e6a23c;font-weight:600">{{ row.presaleQty }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="lockedQty" label="锁定" width="75" />
            <el-table-column prop="inTransitQty" label="在途" width="75">
              <template #default="{ row }">
                <span :style="row.inTransitQty > 0 ? 'color:#409eff' : ''">{{ row.inTransitQty }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="transferableQty" label="可调拨" width="85">
              <template #default="{ row }">
                <el-tag type="info">{{ row.transferableQty }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="warning" @click="quickRouting(row)">寻源</el-button>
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
            @change="loadDetail"
          />
        </el-card>
      </el-col>
    </el-row>

    <!-- 寻源弹框 -->
    <el-dialog v-model="routingDialog" title="触发寻源补货" width="460px">
      <el-alert type="info" :closable="false" style="margin-bottom:16px">
        当虚拟仓配额不足时，通过寻源从总仓调货补充配额
      </el-alert>
      <el-form :model="routingForm" label-width="100px">
        <el-form-item label="虚拟仓">
          <el-input :value="selectedWarehouse?.warehouseName" disabled />
        </el-form-item>
        <el-form-item label="商品ID" required>
          <el-input-number v-model="routingForm.productId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="申请数量" required>
          <el-input-number v-model="routingForm.requestedQty" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="触发来源">
          <el-select v-model="routingForm.triggerSource" style="width:100%">
            <el-option label="手动补货" value="MANUAL" />
            <el-option label="大促备货" value="CAMPAIGN" />
            <el-option label="私域渠道" value="CHANNEL" />
            <el-option label="预售活动" value="PRESALE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="routingDialog = false">取消</el-button>
        <el-button type="primary" @click="submitRouting" :loading="routingLoading">提交</el-button>
      </template>
    </el-dialog>

    <!-- 商品全链路分布 -->
    <el-dialog v-model="distDialog" :title="'库存分布 - ' + distProduct" width="700px">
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
import { ElMessage } from 'element-plus'
import axios from 'axios'

const baseUrl = '/api/inventory/multi-warehouse'

const allVirtualWarehouses = ref([])
const activeVirtualType = ref('')
const selectedWhId = ref(null)
const selectedWarehouse = ref(null)
const stockList = ref([])
const loading = ref(false)
const syncing = ref(false)
const routingDialog = ref(false)
const routingLoading = ref(false)
const distDialog = ref(false)
const distData = ref([])
const distProduct = ref('')

const query = reactive({ productCode: '', productName: '', lowStock: false })
const pagination = reactive({ current: 1, size: 20, total: 0 })
const routingForm = reactive({ productId: null, requestedQty: 200, triggerSource: 'MANUAL' })

const filteredVirtualWarehouses = computed(() => {
  if (!activeVirtualType.value) return allVirtualWarehouses.value
  return allVirtualWarehouses.value.filter(w => w.virtualType === activeVirtualType.value)
})

function getVirtualTypeLabel(t) {
  const m = { CAMPAIGN: '大促仓', CHANNEL: '渠道仓', PRESALE: '预售仓', FESTIVAL: '节日仓' }
  return m[t] || t || '通用'
}
function getVirtualTypeColor(t) {
  const m = { CAMPAIGN: 'danger', CHANNEL: 'success', PRESALE: 'warning', FESTIVAL: 'primary' }
  return m[t] || 'info'
}
function getQuotaUsagePct(wh) {
  if (!wh.totalQty || wh.totalQty === 0) return 0
  return Math.min(100, Math.round(((wh.totalQty - wh.availableQty) / wh.totalQty) * 100))
}
function getQuotaColor(wh) {
  const pct = getQuotaUsagePct(wh)
  if (pct < 70) return '#67c23a'
  if (pct < 90) return '#e6a23c'
  return '#f56c6c'
}
function catTagType(c) {
  return { PHYSICAL: 'info', FORWARD: 'warning', VIRTUAL: 'primary' }[c] || ''
}
function catLabel(c) {
  return { PHYSICAL: '总仓', FORWARD: '前置仓', VIRTUAL: '虚拟仓' }[c] || c
}

async function loadVirtualWarehouses() {
  try {
    const res = await axios.get(`${baseUrl}/stock/summary`, { params: { category: 'VIRTUAL' } })
    allVirtualWarehouses.value = res.data.data || []
    if (allVirtualWarehouses.value.length > 0 && !selectedWhId.value) {
      selectWarehouse(allVirtualWarehouses.value[0])
    }
  } catch (e) {
    ElMessage.error('加载虚拟仓失败')
  }
}

function onTypeChange() {
  selectedWhId.value = null
  selectedWarehouse.value = null
  stockList.value = []
}

function selectWarehouse(wh) {
  selectedWhId.value = wh.id
  selectedWarehouse.value = wh
  loadDetail()
}

async function loadDetail() {
  if (!selectedWhId.value) return
  loading.value = true
  try {
    const res = await axios.get(`${baseUrl}/virtual/stock`, {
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
    ElMessage.error('加载配额明细失败')
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.productCode = ''
  query.productName = ''
  query.lowStock = false
  pagination.current = 1
  loadDetail()
}

async function syncStock() {
  syncing.value = true
  try {
    await axios.post(`${baseUrl}/stock/sync`)
    ElMessage.success('同步成功')
    await loadVirtualWarehouses()
    await loadDetail()
  } catch (e) {
    ElMessage.error('同步失败')
  } finally {
    syncing.value = false
  }
}

function quickRouting(row) {
  routingForm.productId = row.productId
  routingForm.requestedQty = 200
  routingDialog.value = true
}

async function submitRouting() {
  if (!routingForm.productId) { ElMessage.warning('请输入商品ID'); return }
  routingLoading.value = true
  try {
    const res = await axios.post(`${baseUrl}/routing/trigger`, {
      sourceWarehouseId: selectedWhId.value,
      productId: routingForm.productId,
      requestedQty: routingForm.requestedQty,
      triggerSource: routingForm.triggerSource
    })
    const r = res.data.data
    ElMessage[r.status === 'PENDING' ? 'success' : 'warning'](`${r.status}: ${r.message}`)
    routingDialog.value = false
  } catch (e) {
    ElMessage.error('提交失败')
  } finally {
    routingLoading.value = false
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

onMounted(loadVirtualWarehouses)
</script>

<style scoped>
.virtual-warehouse-page { padding: 16px; }
.vwh-card { cursor: pointer; transition: all 0.2s; }
.vwh-card:hover { transform: translateY(-2px); }
.vwh-card.selected { border: 2px solid #409eff; }
.vwh-header { display: flex; align-items: center; justify-content: space-between; }
.vwh-name { font-weight: 600; font-size: 14px; }
.metric-block { text-align: center; }
.metric-val { font-size: 20px; font-weight: 700; }
.metric-name { font-size: 11px; color: #909399; }
.text-success { color: #67c23a; }
.text-warning { color: #e6a23c; }
.text-info { color: #409eff; }
</style>
