<template>
  <div class="stock-lock-manage">
    <!-- 统计看板 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card purple-card">
          <div class="stats-content">
            <div class="stats-icon">🔒</div>
            <div class="stats-info">
              <div class="stats-label">Total Locks</div>
              <div class="stats-value">{{ stats.totalLocks }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card green-card">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">Locked Qty</div>
              <div class="stats-value">{{ stats.lockedQty }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card blue-card">
          <div class="stats-content">
            <div class="stats-icon">⏰</div>
            <div class="stats-info">
              <div class="stats-label">Expiring Soon</div>
              <div class="stats-value">{{ stats.expiringSoon }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card orange-card">
          <div class="stats-content">
            <div class="stats-icon">✅</div>
            <div class="stats-info">
              <div class="stats-label">Released Today</div>
              <div class="stats-value">{{ stats.releasedToday }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="Order No">
          <el-input v-model="queryForm.orderNo" placeholder="Enter order number" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="Doc Type">
          <el-select v-model="queryForm.docType" placeholder="Select" clearable style="width: 150px">
            <el-option label="Sales Order" value="SALES_ORDER" />
            <el-option label="Purchase Order" value="PURCHASE_ORDER" />
            <el-option label="Transfer Order" value="TRANSFER_ORDER" />
          </el-select>
        </el-form-item>
        <el-form-item label="Warehouse">
          <el-select v-model="queryForm.warehouseId" placeholder="Select" clearable style="width: 150px">
            <el-option v-for="wh in warehouseOptions" :key="wh.value" :label="wh.label" :value="wh.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="Product">
          <el-input v-model="queryForm.productName" placeholder="Product name" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">Search</el-button>
          <el-button @click="handleReset">Reset</el-button>
          <el-button type="success" @click="handleLock">Lock Stock</el-button>
          <el-button type="warning" @click="handleViewExpiring">Expiring Soon</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 锁定记录表格 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="lockList" stripe border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="lockNo" label="Lock No" width="150" />
        <el-table-column prop="docType" label="Doc Type" width="120">
          <template #default="{ row }">
            <el-tag :type="getDocTypeColor(row.docType)">{{ formatDocType(row.docType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="docNo" label="Doc No" width="150" />
        <el-table-column prop="productCode" label="Product Code" width="120" />
        <el-table-column prop="productName" label="Product Name" width="180" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="Warehouse" width="120" />
        <el-table-column prop="lockedQty" label="Locked Qty" width="100" align="right" />
        <el-table-column prop="availableQty" label="Available Qty" width="100" align="right" />
        <el-table-column prop="lockStatus" label="Status" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.lockStatus)">{{ formatStatus(row.lockStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lockTime" label="Lock Time" width="160" />
        <el-table-column prop="expireTime" label="Expire Time" width="160">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isExpiringSoon(row.expireTime) }">
              {{ row.expireTime }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="240" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.lockStatus === 'LOCKED'" type="primary" size="small" @click="handleConsume(row)">
              Consume
            </el-button>
            <el-button v-if="row.lockStatus === 'LOCKED'" type="warning" size="small" @click="handleUnlock(row)">
              Unlock
            </el-button>
            <el-button type="info" size="small" @click="handleView(row)">Detail</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.current"
        v-model:page-size="queryForm.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 锁定库存对话框 -->
    <el-dialog v-model="lockDialogVisible" title="Lock Stock" width="600px">
      <el-form :model="lockForm" :rules="lockRules" ref="lockFormRef" label-width="120px">
        <el-form-item label="Doc Type" prop="docType">
          <el-select v-model="lockForm.docType" placeholder="Select" style="width: 100%">
            <el-option label="Sales Order" value="SALES_ORDER" />
            <el-option label="Purchase Order" value="PURCHASE_ORDER" />
            <el-option label="Transfer Order" value="TRANSFER_ORDER" />
          </el-select>
        </el-form-item>
        <el-form-item label="Doc No" prop="docNo">
          <el-input v-model="lockForm.docNo" placeholder="Enter document number" />
        </el-form-item>
        <el-form-item label="Product" prop="productId">
          <el-select v-model="lockForm.productId" placeholder="Select" style="width: 100%" filterable>
            <el-option v-for="p in productOptions" :key="p.value" :label="p.label" :value="p.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="Warehouse" prop="warehouseId">
          <el-select v-model="lockForm.warehouseId" placeholder="Select" style="width: 100%">
            <el-option v-for="wh in warehouseOptions" :key="wh.value" :label="wh.label" :value="wh.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="Lock Qty" prop="lockedQty">
          <el-input-number v-model="lockForm.lockedQty" :min="1" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Expire Hours" prop="expireHours">
          <el-input-number v-model="lockForm.expireHours" :min="1" :max="72" :precision="0" style="width: 100%" />
          <span style="color: #999; font-size: 12px; margin-left: 10px">Default: 2 hours</span>
        </el-form-item>
        <el-form-item label="Remark">
          <el-input v-model="lockForm.remark" type="textarea" :rows="3" placeholder="Enter remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="lockDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmitLock" :loading="submitLoading">Lock</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="Lock Detail" width="700px">
      <el-descriptions v-if="currentLock" :column="2" border>
        <el-descriptions-item label="Lock No" :span="2">{{ currentLock.lockNo }}</el-descriptions-item>
        <el-descriptions-item label="Doc Type">
          <el-tag :type="getDocTypeColor(currentLock.docType)">{{ formatDocType(currentLock.docType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Doc No">{{ currentLock.docNo }}</el-descriptions-item>
        <el-descriptions-item label="Product Code">{{ currentLock.productCode }}</el-descriptions-item>
        <el-descriptions-item label="Product Name">{{ currentLock.productName }}</el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ currentLock.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Legal Entity">{{ currentLock.legalEntityName }}</el-descriptions-item>
        <el-descriptions-item label="Locked Qty">{{ currentLock.lockedQty }}</el-descriptions-item>
        <el-descriptions-item label="Available Qty">{{ currentLock.availableQty }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusColor(currentLock.lockStatus)">{{ formatStatus(currentLock.lockStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Lock Time">{{ currentLock.lockTime }}</el-descriptions-item>
        <el-descriptions-item label="Expire Time">{{ currentLock.expireTime }}</el-descriptions-item>
        <el-descriptions-item label="Unlock Time">{{ currentLock.unlockTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Remark" :span="2">{{ currentLock.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

interface StockLock {
  id?: number
  lockNo: string
  docType: string
  docNo: string
  productId: number
  productCode: string
  productName: string
  warehouseId: number
  warehouseName: string
  legalEntityId: number
  legalEntityName: string
  lockedQty: number
  availableQty: number
  lockStatus: string
  lockTime: string
  expireTime: string
  unlockTime?: string
  remark?: string
}

const loading = ref(false)
const submitLoading = ref(false)
const lockList = ref<StockLock[]>([])
const total = ref(0)
const lockDialogVisible = ref(false)
const detailVisible = ref(false)
const currentLock = ref<StockLock>()
const lockFormRef = ref<FormInstance>()

const stats = reactive({
  totalLocks: 0,
  lockedQty: 0,
  expiringSoon: 0,
  releasedToday: 0
})

const queryForm = reactive({
  current: 1,
  size: 10,
  orderNo: '',
  docType: '',
  warehouseId: undefined as number | undefined,
  productName: ''
})

const lockForm = reactive({
  docType: '',
  docNo: '',
  productId: undefined as number | undefined,
  warehouseId: undefined as number | undefined,
  lockedQty: 1,
  expireHours: 2,
  legalEntityId: 1,
  remark: ''
})

const lockRules: FormRules = {
  docType: [{ required: true, message: 'Please select doc type', trigger: 'change' }],
  docNo: [{ required: true, message: 'Please enter doc number', trigger: 'blur' }],
  productId: [{ required: true, message: 'Please select product', trigger: 'change' }],
  warehouseId: [{ required: true, message: 'Please select warehouse', trigger: 'change' }],
  lockedQty: [{ required: true, message: 'Please enter lock quantity', trigger: 'blur' }]
}

const warehouseOptions = ref([
  { label: 'Warehouse A', value: 1 },
  { label: 'Warehouse B', value: 2 },
  { label: 'Warehouse C', value: 3 }
])

const productOptions = ref([
  { label: 'Product A (P001)', value: 3 },
  { label: 'Product B (P002)', value: 4 },
  { label: 'Product C (P003)', value: 5 }
])

const getDocTypeColor = (type: string) => {
  const map: Record<string, string> = {
    'SALES_ORDER': 'success',
    'PURCHASE_ORDER': 'warning',
    'TRANSFER_ORDER': 'info'
  }
  return map[type] || ''
}

const formatDocType = (type: string) => {
  const map: Record<string, string> = {
    'SALES_ORDER': 'Sales',
    'PURCHASE_ORDER': 'Purchase',
    'TRANSFER_ORDER': 'Transfer'
  }
  return map[type] || type
}

const getStatusColor = (status: string) => {
  const map: Record<string, string> = {
    'LOCKED': 'warning',
    'CONSUMED': 'success',
    'RELEASED': 'info',
    'EXPIRED': 'danger'
  }
  return map[status] || ''
}

const formatStatus = (status: string) => {
  const map: Record<string, string> = {
    'LOCKED': 'Locked',
    'CONSUMED': 'Consumed',
    'RELEASED': 'Released',
    'EXPIRED': 'Expired'
  }
  return map[status] || status
}

const isExpiringSoon = (expireTime: string) => {
  if (!expireTime) return false
  const expire = new Date(expireTime).getTime()
  const now = new Date().getTime()
  const diff = expire - now
  return diff > 0 && diff < 2 * 60 * 60 * 1000 // 2 hours
}

const fetchList = () => {
  loading.value = true
  // Simulate API call
  setTimeout(() => {
    const mockData: StockLock[] = [
      {
        id: 1,
        lockNo: 'LOCK202602150001',
        docType: 'SALES_ORDER',
        docNo: 'SO202602150001',
        productId: 3,
        productCode: 'P001',
        productName: 'Product A',
        warehouseId: 1,
        warehouseName: 'Warehouse A',
        legalEntityId: 1,
        legalEntityName: 'Entity A',
        lockedQty: 100,
        availableQty: 500,
        lockStatus: 'LOCKED',
        lockTime: '2026-02-15 10:30:00',
        expireTime: '2026-02-15 12:30:00',
        remark: 'Order lock'
      },
      {
        id: 2,
        lockNo: 'LOCK202602150002',
        docType: 'TRANSFER_ORDER',
        docNo: 'TR202602150001',
        productId: 4,
        productCode: 'P002',
        productName: 'Product B',
        warehouseId: 2,
        warehouseName: 'Warehouse B',
        legalEntityId: 1,
        legalEntityName: 'Entity A',
        lockedQty: 50,
        availableQty: 300,
        lockStatus: 'CONSUMED',
        lockTime: '2026-02-15 09:00:00',
        expireTime: '2026-02-15 11:00:00',
        unlockTime: '2026-02-15 10:45:00',
        remark: 'Transfer lock'
      }
    ]
    
    lockList.value = mockData
    total.value = mockData.length
    
    stats.totalLocks = mockData.length
    stats.lockedQty = mockData.filter(l => l.lockStatus === 'LOCKED').reduce((sum, l) => sum + l.lockedQty, 0)
    stats.expiringSoon = mockData.filter(l => l.lockStatus === 'LOCKED' && isExpiringSoon(l.expireTime)).length
    stats.releasedToday = mockData.filter(l => l.lockStatus === 'RELEASED').length
    
    loading.value = false
  }, 500)
}

const handleQuery = () => {
  queryForm.current = 1
  fetchList()
}

const handleReset = () => {
  queryForm.orderNo = ''
  queryForm.docType = ''
  queryForm.warehouseId = undefined
  queryForm.productName = ''
  handleQuery()
}

const handleLock = () => {
  lockDialogVisible.value = true
  Object.assign(lockForm, {
    docType: '',
    docNo: '',
    productId: undefined,
    warehouseId: undefined,
    lockedQty: 1,
    expireHours: 2,
    legalEntityId: 1,
    remark: ''
  })
}

const handleSubmitLock = async () => {
  if (!lockFormRef.value) return
  
  await lockFormRef.value.validate((valid) => {
    if (valid) {
      submitLoading.value = true
      setTimeout(() => {
        ElMessage.success('Stock locked successfully')
        lockDialogVisible.value = false
        submitLoading.value = false
        fetchList()
      }, 1000)
    }
  })
}

const handleConsume = (row: StockLock) => {
  ElMessageBox.confirm('Consume this locked stock?', 'Confirm', {
    type: 'warning',
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel'
  }).then(() => {
    ElMessage.success('Stock consumed successfully')
    fetchList()
  }).catch(() => {})
}

const handleUnlock = (row: StockLock) => {
  ElMessageBox.confirm('Release this locked stock?', 'Confirm', {
    type: 'warning',
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel'
  }).then(() => {
    ElMessage.success('Stock released successfully')
    fetchList()
  }).catch(() => {})
}

const handleView = (row: StockLock) => {
  currentLock.value = row
  detailVisible.value = true
}

const handleViewExpiring = () => {
  ElMessage.info('Showing expiring locks in the next 2 hours')
  // Filter logic here
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.stock-lock-manage {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.stats-card:hover {
  transform: translateY(-5px);
}

.stats-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stats-icon {
  font-size: 40px;
}

.stats-info {
  flex: 1;
}

.stats-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 5px;
}

.stats-value {
  font-size: 24px;
  font-weight: bold;
  color: #fff;
}

.purple-card { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
.green-card { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: #fff; }
.blue-card { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: #fff; }
.orange-card { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: #fff; }

.search-card, .table-card {
  margin-bottom: 20px;
}

.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
</style>
