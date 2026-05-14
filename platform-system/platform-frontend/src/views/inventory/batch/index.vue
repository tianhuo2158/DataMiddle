<template>
  <div class="batch-container">
    <!-- Quick Filters -->
    <el-row :gutter="16" class="quick-filters">
      <el-col :span="6">
        <el-card class="filter-card" @click="handleFilterExpiring">
          <div class="filter-content">
            <el-icon :size="32" color="#e6a23c"><Timer /></el-icon>
            <div class="filter-text">
              <div class="filter-title">Expiring Soon</div>
              <div class="filter-desc">Within 7 days</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="filter-card" @click="handleFilterExpired">
          <div class="filter-content">
            <el-icon :size="32" color="#f56c6c"><WarningFilled /></el-icon>
            <div class="filter-text">
              <div class="filter-title">Expired</div>
              <div class="filter-desc">Already expired</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="filter-card" @click="handleFilterAging">
          <div class="filter-content">
            <el-icon :size="32" color="#909399"><Clock /></el-icon>
            <div class="filter-text">
              <div class="filter-title">Aging Stock</div>
              <div class="filter-desc">Over 60 days</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="filter-card" @click="handleReset">
          <div class="filter-content">
            <el-icon :size="32" color="#409eff"><List /></el-icon>
            <div class="filter-text">
              <div class="filter-title">All Batches</div>
              <div class="filter-desc">View all</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Search Bar -->
    <el-card class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="Warehouse">
          <el-select
            v-model="queryParams.warehouseId"
            placeholder="Select warehouse"
            clearable
            style="width: 180px"
          >
            <el-option label="Main Warehouse" :value="1" />
            <el-option label="Sub Warehouse" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Product">
          <el-select
            v-model="queryParams.productId"
            placeholder="Select product"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option label="Product 1" :value="1" />
            <el-option label="Product 2" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Batch No">
          <el-input
            v-model="queryParams.batchNo"
            placeholder="Enter batch number"
            clearable
            style="width: 180px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">Search</el-button>
          <el-button :icon="Refresh" @click="handleReset">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Action Buttons -->
    <el-card class="action-card">
      <el-row :gutter="10">
        <el-col :span="1.5">
          <el-button type="success" :icon="Download" @click="handleExport">Export</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button :icon="Refresh" @click="handleRefresh">Refresh</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Data Table -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="batchList"
        border
        stripe
      >
        <el-table-column label="Batch No" prop="batchNo" width="180" fixed="left" />
        <el-table-column label="Warehouse" prop="warehouseName" width="150" />
        <el-table-column label="Product Code" prop="productCode" width="150" />
        <el-table-column label="Product Name" prop="productName" min-width="200" show-overflow-tooltip />
        <el-table-column label="Available" prop="availableQuantity" width="100" align="right">
          <template #default="{ row }">
            <span :class="getQuantityClass(row)">{{ row.availableQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column label="Locked" prop="lockedQuantity" width="90" align="right" />
        <el-table-column label="Inbound Date" prop="inboundDate" width="120" align="center" />
        <el-table-column label="Expiry Date" prop="expiryDate" width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.expiryDate" :class="getExpiryClass(row)">
              {{ row.expiryDate }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="Days to Expiry" width="130" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.daysToExpiry !== undefined" :type="getExpiryTagType(row)" size="small">
              {{ row.daysToExpiry }} days
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="Age" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.ageInDays" :type="getAgeTagType(row)" size="small">
              {{ row.ageInDays }} days
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="Status" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="isExpired(row)" type="danger" size="small">Expired</el-tag>
            <el-tag v-else-if="isExpiring(row)" type="warning" size="small">Expiring</el-tag>
            <el-tag v-else-if="isAging(row)" type="info" size="small">Aging</el-tag>
            <el-tag v-else type="success" size="small">Normal</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Update Time" prop="updateTime" width="180" />
        <el-table-column label="Actions" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handleView(row)">View</el-button>
            <el-button link type="success" :icon="DataLine" @click="handleTrace(row)">Trace</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>

    <!-- View Dialog -->
    <el-dialog v-model="viewDialogVisible" title="Batch Details" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Batch No" :span="2">
          <strong>{{ viewData.batchNo }}</strong>
        </el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ viewData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Product Code">{{ viewData.productCode }}</el-descriptions-item>
        <el-descriptions-item label="Product Name" :span="2">{{ viewData.productName }}</el-descriptions-item>
        <el-descriptions-item label="Available Quantity">
          <span :class="getQuantityClass(viewData)" style="font-size: 18px">
            {{ viewData.availableQuantity }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="Locked Quantity">
          {{ viewData.lockedQuantity }}
        </el-descriptions-item>
        <el-descriptions-item label="Inbound Date">{{ viewData.inboundDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Expiry Date">
          <span v-if="viewData.expiryDate" :class="getExpiryClass(viewData)">
            {{ viewData.expiryDate }}
          </span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="Days to Expiry">
          <el-tag v-if="viewData.daysToExpiry !== undefined" :type="getExpiryTagType(viewData)">
            {{ viewData.daysToExpiry }} days
          </el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="Age in Days">
          <el-tag v-if="viewData.ageInDays" :type="getAgeTagType(viewData)">
            {{ viewData.ageInDays }} days
          </el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="Status" :span="2">
          <el-tag v-if="isExpired(viewData)" type="danger">Expired</el-tag>
          <el-tag v-else-if="isExpiring(viewData)" type="warning">Expiring Soon</el-tag>
          <el-tag v-else-if="isAging(viewData)" type="info">Aging Stock</el-tag>
          <el-tag v-else type="success">Normal</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Update Time" :span="2">{{ viewData.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search,
  Refresh,
  Download,
  View,
  DataLine,
  Timer,
  WarningFilled,
  Clock,
  List
} from '@element-plus/icons-vue'
import type { BatchStock } from '@/types'
import {
  getBatchStockPage,
  getBatchStockDetail,
  getExpiringBatches,
  getExpiredBatches,
  getAgingBatches
} from '@/api/inventory/batch'

// State
const loading = ref(false)
const batchList = ref<BatchStock[]>([])
const total = ref(0)
const filterMode = ref<'all' | 'expiring' | 'expired' | 'aging'>('all')

const queryParams = reactive({
  current: 1,
  size: 10,
  warehouseId: undefined as number | undefined,
  productId: undefined as number | undefined,
  batchNo: ''
})

const viewDialogVisible = ref(false)
const viewData = ref<BatchStock>({} as BatchStock)

// Methods
const handleQuery = () => {
  loading.value = true

  const apiCall = filterMode.value === 'all'
    ? getBatchStockPage(queryParams)
    : Promise.resolve({ data: { records: batchList.value, total: batchList.value.length } })

  apiCall
    .then((res) => {
      batchList.value = res.data.records
      total.value = res.data.total
    })
    .catch(() => {
      ElMessage.error('Failed to load batch stock list')
    })
    .finally(() => {
      loading.value = false
    })
}

const handleReset = () => {
  queryParams.current = 1
  queryParams.size = 10
  queryParams.warehouseId = undefined
  queryParams.productId = undefined
  queryParams.batchNo = ''
  filterMode.value = 'all'
  handleQuery()
}

const handleRefresh = () => {
  handleQuery()
  ElMessage.success('Refreshed successfully')
}

const handleFilterExpiring = () => {
  filterMode.value = 'expiring'
  loading.value = true
  getExpiringBatches(queryParams.warehouseId, undefined, 7)
    .then((res) => {
      batchList.value = res.data
      total.value = res.data.length
    })
    .finally(() => {
      loading.value = false
    })
}

const handleFilterExpired = () => {
  filterMode.value = 'expired'
  loading.value = true
  getExpiredBatches(queryParams.warehouseId)
    .then((res) => {
      batchList.value = res.data
      total.value = res.data.length
    })
    .finally(() => {
      loading.value = false
    })
}

const handleFilterAging = () => {
  filterMode.value = 'aging'
  loading.value = true
  getAgingBatches(queryParams.warehouseId, undefined, 60)
    .then((res) => {
      batchList.value = res.data
      total.value = res.data.length
    })
    .finally(() => {
      loading.value = false
    })
}

const handleView = (row: BatchStock) => {
  getBatchStockDetail(row.batchNo).then((res) => {
    viewData.value = res.data
    viewDialogVisible.value = true
  })
}

const handleTrace = (row: BatchStock) => {
  ElMessage.info(`Trace batch: ${row.batchNo}`)
}

const handleExport = () => {
  ElMessage.info('Export functionality coming soon')
}

// Helper methods
const isExpired = (row: BatchStock) => {
  return row.daysToExpiry !== undefined && row.daysToExpiry < 0
}

const isExpiring = (row: BatchStock) => {
  return row.daysToExpiry !== undefined && row.daysToExpiry >= 0 && row.daysToExpiry <= 7
}

const isAging = (row: BatchStock) => {
  return row.ageInDays !== undefined && row.ageInDays > 60
}

const getQuantityClass = (row: BatchStock) => {
  if (row.availableQuantity === 0) return 'text-danger'
  if (row.availableQuantity < 10) return 'text-warning'
  return ''
}

const getExpiryClass = (row: BatchStock) => {
  if (isExpired(row)) return 'text-danger'
  if (isExpiring(row)) return 'text-warning'
  return ''
}

const getExpiryTagType = (row: BatchStock) => {
  if (isExpired(row)) return 'danger'
  if (isExpiring(row)) return 'warning'
  return 'success'
}

const getAgeTagType = (row: BatchStock) => {
  if (row.ageInDays! > 90) return 'danger'
  if (row.ageInDays! > 60) return 'warning'
  return 'info'
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.batch-container {
  padding: 20px;

  .quick-filters {
    margin-bottom: 20px;
  }

  .filter-card {
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-3px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .filter-content {
      display: flex;
      align-items: center;
      gap: 12px;

      .filter-text {
        .filter-title {
          font-size: 16px;
          font-weight: bold;
          color: #303133;
        }

        .filter-desc {
          font-size: 12px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }

  .search-card,
  .action-card,
  .table-card {
    margin-bottom: 20px;
  }

  .el-pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }

  .text-warning {
    color: #e6a23c;
    font-weight: bold;
  }

  .text-danger {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>
