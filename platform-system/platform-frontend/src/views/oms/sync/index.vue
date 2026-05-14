<template>
  <div class="stock-sync-manage">
    <!-- 统计看板 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card purple-card">
          <div class="stats-content">
            <div class="stats-icon">🔄</div>
            <div class="stats-info">
              <div class="stats-label">Today's Syncs</div>
              <div class="stats-value">{{ stats.todaySync }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card green-card">
          <div class="stats-content">
            <div class="stats-icon">✅</div>
            <div class="stats-info">
              <div class="stats-label">Success Rate</div>
              <div class="stats-value">{{ stats.successRate }}%</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card blue-card">
          <div class="stats-content">
            <div class="stats-icon">❌</div>
            <div class="stats-info">
              <div class="stats-label">Failed</div>
              <div class="stats-value">{{ stats.failed }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card orange-card">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">Total Products</div>
              <div class="stats-value">{{ stats.totalProducts }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 平台选择和同步操作 -->
    <el-card class="sync-card">
      <el-row :gutter="16">
        <el-col :span="18">
          <el-space wrap>
            <el-button 
              v-for="platform in platforms" 
              :key="platform.code"
              :type="activePlatform === platform.code ? 'primary' : ''"
              @click="handleSelectPlatform(platform.code)"
            >
              {{ platform.icon }} {{ platform.name }}
            </el-button>
          </el-space>
        </el-col>
        <el-col :span="6" style="text-align: right">
          <el-button type="success" :loading="syncing" @click="handleSyncAll">Sync All</el-button>
          <el-button type="primary" :loading="syncing" @click="handleSyncSelected">Sync Selected</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 同步记录表格 -->
    <el-card class="table-card">
      <el-table 
        v-loading="loading" 
        :data="syncList" 
        stripe 
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="syncNo" label="Sync No" width="150" />
        <el-table-column prop="platformName" label="Platform" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.platformName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="productCode" label="Product Code" width="120" />
        <el-table-column prop="productName" label="Product Name" width="200" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="Warehouse" width="120" />
        <el-table-column prop="beforeQty" label="Before Qty" width="100" align="right" />
        <el-table-column prop="afterQty" label="After Qty" width="100" align="right" />
        <el-table-column prop="status" label="Status" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="syncTime" label="Sync Time" width="160" />
        <el-table-column prop="duration" label="Duration" width="100" />
        <el-table-column label="Actions" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">Detail</el-button>
            <el-button v-if="row.status === 'FAILED'" type="warning" size="small" @click="handleRetry(row)">
              Retry
            </el-button>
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="Sync Detail" width="700px">
      <el-descriptions v-if="currentSync" :column="2" border>
        <el-descriptions-item label="Sync No" :span="2">{{ currentSync.syncNo }}</el-descriptions-item>
        <el-descriptions-item label="Platform">{{ currentSync.platformName }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusColor(currentSync.status)">{{ formatStatus(currentSync.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Product Code">{{ currentSync.productCode }}</el-descriptions-item>
        <el-descriptions-item label="Product Name">{{ currentSync.productName }}</el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ currentSync.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Legal Entity">{{ currentSync.legalEntityName }}</el-descriptions-item>
        <el-descriptions-item label="Before Qty">{{ currentSync.beforeQty }}</el-descriptions-item>
        <el-descriptions-item label="After Qty">{{ currentSync.afterQty }}</el-descriptions-item>
        <el-descriptions-item label="Sync Time">{{ currentSync.syncTime }}</el-descriptions-item>
        <el-descriptions-item label="Duration">{{ currentSync.duration }}</el-descriptions-item>
        <el-descriptions-item label="Error Message" :span="2" v-if="currentSync.errorMsg">
          <span style="color: red">{{ currentSync.errorMsg }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="Remark" :span="2">{{ currentSync.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

interface SyncRecord {
  id?: number
  syncNo: string
  platformCode: string
  platformName: string
  productId: number
  productCode: string
  productName: string
  warehouseId: number
  warehouseName: string
  legalEntityId: number
  legalEntityName: string
  beforeQty: number
  afterQty: number
  status: string
  syncTime: string
  duration: string
  errorMsg?: string
  remark?: string
}

const loading = ref(false)
const syncing = ref(false)
const syncList = ref<SyncRecord[]>([])
const total = ref(0)
const detailVisible = ref(false)
const currentSync = ref<SyncRecord>()
const activePlatform = ref('ALL')
const selectedRecords = ref<SyncRecord[]>([])

const stats = reactive({
  todaySync: 0,
  successRate: 0,
  failed: 0,
  totalProducts: 0
})

const queryForm = reactive({
  current: 1,
  size: 10
})

const platforms = [
  { code: 'ALL', name: 'All Platforms', icon: '🌐' },
  { code: 'TAOBAO', name: 'Taobao', icon: '🛒' },
  { code: 'TMALL', name: 'Tmall', icon: '🐱' },
  { code: 'JD', name: 'JD', icon: '🐶' },
  { code: 'PINDUODUO', name: 'Pinduoduo', icon: '🍊' },
  { code: 'DOUYIN', name: 'Douyin', icon: '🎵' }
]

const getStatusColor = (status: string) => {
  const map: Record<string, string> = {
    'SUCCESS': 'success',
    'FAILED': 'danger',
    'SYNCING': 'warning'
  }
  return map[status] || ''
}

const formatStatus = (status: string) => {
  const map: Record<string, string> = {
    'SUCCESS': 'Success',
    'FAILED': 'Failed',
    'SYNCING': 'Syncing'
  }
  return map[status] || status
}

const fetchList = () => {
  loading.value = true
  setTimeout(() => {
    const mockData: SyncRecord[] = [
      {
        id: 1,
        syncNo: 'SYNC202602150001',
        platformCode: 'TAOBAO',
        platformName: 'Taobao',
        productId: 3,
        productCode: 'P001',
        productName: 'Product A',
        warehouseId: 1,
        warehouseName: 'Warehouse A',
        legalEntityId: 1,
        legalEntityName: 'Entity A',
        beforeQty: 500,
        afterQty: 480,
        status: 'SUCCESS',
        syncTime: '2026-02-15 10:30:00',
        duration: '2.5s',
        remark: 'Auto sync'
      },
      {
        id: 2,
        syncNo: 'SYNC202602150002',
        platformCode: 'JD',
        platformName: 'JD',
        productId: 4,
        productCode: 'P002',
        productName: 'Product B',
        warehouseId: 2,
        warehouseName: 'Warehouse B',
        legalEntityId: 1,
        legalEntityName: 'Entity A',
        beforeQty: 300,
        afterQty: 300,
        status: 'FAILED',
        syncTime: '2026-02-15 10:35:00',
        duration: '5.2s',
        errorMsg: 'Network timeout',
        remark: 'Auto sync'
      }
    ]
    
    syncList.value = mockData
    total.value = mockData.length
    
    stats.todaySync = mockData.length
    stats.successRate = Math.round((mockData.filter(s => s.status === 'SUCCESS').length / mockData.length) * 100)
    stats.failed = mockData.filter(s => s.status === 'FAILED').length
    stats.totalProducts = 50
    
    loading.value = false
  }, 500)
}

const handleQuery = () => {
  queryForm.current = 1
  fetchList()
}

const handleSelectPlatform = (code: string) => {
  activePlatform.value = code
  ElMessage.info(`Filtering by: ${code}`)
  fetchList()
}

const handleSyncAll = () => {
  syncing.value = true
  setTimeout(() => {
    ElMessage.success('All platforms synced successfully')
    syncing.value = false
    fetchList()
  }, 2000)
}

const handleSyncSelected = () => {
  if (selectedRecords.value.length === 0) {
    ElMessage.warning('Please select records to sync')
    return
  }
  
  syncing.value = true
  setTimeout(() => {
    ElMessage.success(`${selectedRecords.value.length} records synced successfully`)
    syncing.value = false
    fetchList()
  }, 1500)
}

const handleSelectionChange = (selection: SyncRecord[]) => {
  selectedRecords.value = selection
}

const handleView = (row: SyncRecord) => {
  currentSync.value = row
  detailVisible.value = true
}

const handleRetry = (row: SyncRecord) => {
  ElMessage.info('Retrying sync...')
  setTimeout(() => {
    ElMessage.success('Sync completed successfully')
    fetchList()
  }, 1000)
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.stock-sync-manage {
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

.sync-card, .table-card {
  margin-bottom: 20px;
}
</style>
