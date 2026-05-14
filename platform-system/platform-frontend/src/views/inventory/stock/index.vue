<template>
  <div class="stock-container">
    <!-- Statistics Cards -->
    <el-row :gutter="12" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff">
              <el-icon :size="24"><Box /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalProducts }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a">
              <el-icon :size="24"><DataLine /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalQuantity }}</div>
              <div class="stat-label">库存总量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c">
              <el-icon :size="24"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.lowStockCount }}</div>
              <div class="stat-label">库存不足</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c">
              <el-icon :size="24"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.overStockCount }}</div>
              <div class="stat-label">库存过剩</div>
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
        <el-form-item label="Product Code">
          <el-input
            v-model="queryParams.productCode"
            placeholder="Enter product code"
            clearable
            style="width: 180px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="Product Name">
          <el-input
            v-model="queryParams.productName"
            placeholder="Enter product name"
            clearable
            style="width: 180px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="Alert Type">
          <el-select
            v-model="queryParams.alertType"
            placeholder="Select alert type"
            clearable
            style="width: 150px"
          >
            <el-option label="Below Min" :value="1" />
            <el-option label="Above Max" :value="2" />
          </el-select>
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
          <el-button type="primary" :icon="Plus" @click="handleAdjust">Stock Adjustment</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button type="warning" :icon="Warning" @click="handleViewAlerts">View Alerts</el-button>
        </el-col>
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
        :data="stockList"
        border
        stripe
        :height="tableHeight"
      >
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="Warehouse" prop="warehouseName" width="150" />
        <el-table-column label="Product Code" prop="productCode" width="150" />
        <el-table-column label="Product Name" prop="productName" min-width="200" show-overflow-tooltip />
        <el-table-column label="Type" prop="productTypeName" width="120" align="center" />
        <el-table-column label="Unit" prop="unit" width="80" align="center" />
        <el-table-column label="Available" prop="availableQuantity" width="100" align="right">
          <template #default="{ row }">
            <span :class="getQuantityClass(row)">{{ row.availableQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column label="Locked" prop="lockedQuantity" width="90" align="right" />
        <el-table-column label="In Transit" prop="inTransitQuantity" width="100" align="right" />
        <el-table-column label="Total" prop="totalQuantity" width="90" align="right">
          <template #default="{ row }">
            <strong>{{ row.totalQuantity }}</strong>
          </template>
        </el-table-column>
        <el-table-column label="Min Stock" prop="minStock" width="100" align="right" />
        <el-table-column label="Max Stock" prop="maxStock" width="100" align="right" />
        <el-table-column label="Alert" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.alertStatus === 0" type="success" size="small">Normal</el-tag>
            <el-tag v-else-if="row.alertStatus === 1" type="warning" size="small">Low</el-tag>
            <el-tag v-else-if="row.alertStatus === 2" type="danger" size="small">High</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Update Time" prop="updateTime" width="180" />
        <el-table-column label="Actions" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handleView(row)">View</el-button>
            <el-button link type="warning" :icon="Edit" @click="handleAdjustStock(row)">Adjust</el-button>
            <el-button link type="success" :icon="Lock" @click="handleLock(row)">Lock</el-button>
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
    <el-dialog v-model="viewDialogVisible" title="Stock Details" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Warehouse">{{ viewData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Product Code">{{ viewData.productCode }}</el-descriptions-item>
        <el-descriptions-item label="Product Name" :span="2">{{ viewData.productName }}</el-descriptions-item>
        <el-descriptions-item label="Product Type">{{ viewData.productTypeName }}</el-descriptions-item>
        <el-descriptions-item label="Unit">{{ viewData.unit }}</el-descriptions-item>
        <el-descriptions-item label="Available Quantity">
          <span :class="getQuantityClass(viewData)">{{ viewData.availableQuantity }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="Locked Quantity">{{ viewData.lockedQuantity }}</el-descriptions-item>
        <el-descriptions-item label="In Transit Quantity">{{ viewData.inTransitQuantity }}</el-descriptions-item>
        <el-descriptions-item label="Total Quantity">
          <strong>{{ viewData.totalQuantity }}</strong>
        </el-descriptions-item>
        <el-descriptions-item label="Min Stock">{{ viewData.minStock || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Max Stock">{{ viewData.maxStock || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Alert Status">
          <el-tag v-if="viewData.alertStatus === 0" type="success">Normal</el-tag>
          <el-tag v-else-if="viewData.alertStatus === 1" type="warning">Below Min Stock</el-tag>
          <el-tag v-else-if="viewData.alertStatus === 2" type="danger">Above Max Stock</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Alert Message" :span="2">
          {{ viewData.alertMessage || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="Update Time" :span="2">{{ viewData.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- Adjustment Dialog -->
    <el-dialog
      v-model="adjustDialogVisible"
      title="Stock Adjustment"
      width="600px"
      @close="handleAdjustDialogClose"
    >
      <el-form
        ref="adjustFormRef"
        :model="adjustFormData"
        :rules="adjustFormRules"
        label-width="140px"
      >
        <el-form-item label="Warehouse" prop="warehouseId">
          <el-select v-model="adjustFormData.warehouseId" placeholder="Select warehouse" style="width: 100%">
            <el-option label="Main Warehouse" :value="1" />
            <el-option label="Sub Warehouse" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Product" prop="productId">
          <el-select
            v-model="adjustFormData.productId"
            placeholder="Select product"
            filterable
            style="width: 100%"
          >
            <el-option label="Product 1" :value="1" />
            <el-option label="Product 2" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Adjustment Type" prop="adjustmentType">
          <el-radio-group v-model="adjustFormData.adjustmentType">
            <el-radio label="IN">Increase</el-radio>
            <el-radio label="OUT">Decrease</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="Quantity" prop="quantity">
          <el-input-number
            v-model="adjustFormData.quantity"
            :min="1"
            :max="999999"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="Reason" prop="reasonCode">
          <el-select v-model="adjustFormData.reasonCode" placeholder="Select reason" style="width: 100%">
            <el-option label="Inventory Check - Surplus" :value="1" />
            <el-option label="Inventory Check - Loss" :value="2" />
            <el-option label="Damage Scrapped" :value="3" />
            <el-option label="System Correction" :value="4" />
            <el-option label="Other" :value="99" />
          </el-select>
        </el-form-item>
        <el-form-item label="Remark">
          <el-input
            v-model="adjustFormData.remark"
            type="textarea"
            :rows="3"
            placeholder="Enter remark"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleAdjustSubmit">Confirm</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { Search, Refresh, Plus, Download, Warning, View, Edit, Lock, Box, DataLine } from '@element-plus/icons-vue'
import type { Stock, StockQueryParams, StockStatistics } from '@/types'
import {
  getStockPage,
  getStockStatistics,
  adjustStock
} from '@/api/inventory/stock'

// State
const loading = ref(false)
const stockList = ref<Stock[]>([])
const total = ref(0)
const tableHeight = computed(() => window.innerHeight - 480)

const queryParams = reactive<StockQueryParams>({
  current: 1,
  size: 10,
  warehouseId: undefined,
  productCode: '',
  productName: '',
  alertType: undefined
})

const statistics = ref<StockStatistics>({
  totalProducts: 0,
  totalQuantity: 0,
  totalValue: 0,
  alertCount: 0,
  lowStockCount: 0,
  overStockCount: 0
})

const viewDialogVisible = ref(false)
const viewData = ref<Stock>({} as Stock)

const adjustDialogVisible = ref(false)
const adjustFormRef = ref<FormInstance>()
const adjustFormData = reactive({
  warehouseId: undefined as number | undefined,
  productId: undefined as number | undefined,
  legalEntityId: 1,
  adjustmentType: 'IN',
  quantity: 1,
  reasonCode: undefined as number | undefined,
  remark: ''
})

const adjustFormRules = {
  warehouseId: [{ required: true, message: 'Warehouse is required', trigger: 'change' }],
  productId: [{ required: true, message: 'Product is required', trigger: 'change' }],
  adjustmentType: [{ required: true, message: 'Adjustment type is required', trigger: 'change' }],
  quantity: [{ required: true, message: 'Quantity is required', trigger: 'blur' }],
  reasonCode: [{ required: true, message: 'Reason is required', trigger: 'change' }]
}

// Methods
const handleQuery = () => {
  loading.value = true
  getStockPage(queryParams)
    .then((res) => {
      stockList.value = res.data.records
      total.value = res.data.total
    })
    .catch(() => {
      ElMessage.error('Failed to load stock list')
    })
    .finally(() => {
      loading.value = false
    })
}

const loadStatistics = () => {
  getStockStatistics({
    warehouseId: queryParams.warehouseId,
    legalEntityId: queryParams.legalEntityId,
    productType: queryParams.productType
  }).then((res) => {
    statistics.value = res.data
  })
}

const handleReset = () => {
  queryParams.current = 1
  queryParams.size = 10
  queryParams.warehouseId = undefined
  queryParams.productCode = ''
  queryParams.productName = ''
  queryParams.alertType = undefined
  handleQuery()
}

const handleRefresh = () => {
  handleQuery()
  loadStatistics()
  ElMessage.success('Refreshed successfully')
}

const handleView = (row: Stock) => {
  viewData.value = { ...row }
  viewDialogVisible.value = true
}

const handleAdjust = () => {
  resetAdjustForm()
  adjustDialogVisible.value = true
}

const handleAdjustStock = (row: Stock) => {
  adjustFormData.warehouseId = row.warehouseId
  adjustFormData.productId = row.productId
  adjustFormData.legalEntityId = row.legalEntityId
  adjustDialogVisible.value = true
}

const handleAdjustSubmit = () => {
  adjustFormRef.value?.validate((valid) => {
    if (valid) {
      adjustStock(adjustFormData).then(() => {
        ElMessage.success('Adjustment successful')
        adjustDialogVisible.value = false
        handleQuery()
        loadStatistics()
      })
    }
  })
}

const handleAdjustDialogClose = () => {
  adjustFormRef.value?.resetFields()
  resetAdjustForm()
}

const resetAdjustForm = () => {
  Object.assign(adjustFormData, {
    warehouseId: undefined,
    productId: undefined,
    legalEntityId: 1,
    adjustmentType: 'IN',
    quantity: 1,
    reasonCode: undefined,
    remark: ''
  })
}

const handleViewAlerts = () => {
  ElMessage.info('Navigate to alerts page')
}

const handleLock = (row: Stock) => {
  ElMessage.info(`Lock stock for ${row.productName}`)
}

const handleExport = () => {
  ElMessage.info('Export functionality coming soon')
}

const getQuantityClass = (row: Stock) => {
  if (row.alertStatus === 1) return 'text-warning'
  if (row.alertStatus === 2) return 'text-danger'
  return ''
}

onMounted(() => {
  handleQuery()
  loadStatistics()
})
</script>

<style scoped lang="scss">
.stock-container {
  padding: 20px;

  .stats-row {
    margin-bottom: 20px;
  }

  .stat-card {
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        flex-shrink: 0;
      }

      .stat-info {
        flex: 1;
        min-width: 0;

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #303133;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }

  .search-card,
  .action-card,
  .table-card {
    margin-bottom: 16px;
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

/* 移动端适配 */
@media (max-width: 767px) {
  .stock-container {
    padding: 12px;

    .stats-row {
      margin-bottom: 12px;
    }

    .stat-card .stat-content {
      gap: 10px;

      .stat-icon {
        width: 42px;
        height: 42px;
        border-radius: 10px;
      }

      .stat-value { font-size: 18px; }
      .stat-label { font-size: 12px; }
    }

    /* 表格横向滚动 */
    :deep(.el-table) {
      font-size: 12px;
    }
    :deep(.el-table .el-table__cell) {
      padding: 6px 8px;
    }

    /* 搜索栏纵向 */
    :deep(.el-form--inline .el-form-item) {
      display: block;
      margin-right: 0;
      margin-bottom: 10px;
      width: 100%;
    }
    :deep(.el-form--inline .el-input),
    :deep(.el-form--inline .el-select) {
      width: 100% !important;
    }

    /* 操作按钮 */
    :deep(.el-button) {
      padding: 6px 10px;
      font-size: 12px;
    }
  }
}
</style>
