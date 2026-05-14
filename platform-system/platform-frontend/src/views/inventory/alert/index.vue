<template>
  <div class="alert-container">
    <!-- Statistics Cards -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c">
              <el-icon :size="24"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalAlerts || 0 }}</div>
              <div class="stat-label">Total Alerts</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c">
              <el-icon :size="24"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ unhandledCount }}</div>
              <div class="stat-label">Unhandled</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a">
              <el-icon :size="24"><Select /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.handledToday || 0 }}</div>
              <div class="stat-label">Handled Today</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff">
              <el-icon :size="24"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.criticalCount || 0 }}</div>
              <div class="stat-label">Critical</div>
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
        <el-form-item label="Alert Type">
          <el-select
            v-model="queryParams.alertType"
            placeholder="Select type"
            clearable
            style="width: 150px"
          >
            <el-option label="Below Min Stock" :value="1" />
            <el-option label="Above Max Stock" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select
            v-model="queryParams.status"
            placeholder="Select status"
            clearable
            style="width: 150px"
          >
            <el-option label="Unhandled" :value="0" />
            <el-option label="Handled" :value="1" />
            <el-option label="Ignored" :value="2" />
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
          <el-button
            type="primary"
            :icon="Select"
            :disabled="selectedIds.length === 0"
            @click="handleBatchHandle"
          >
            Batch Handle
          </el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="success"
            :icon="Message"
            :disabled="selectedIds.length === 0"
            @click="handleBatchNotify"
          >
            Batch Notify
          </el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button type="warning" :icon="Refresh" @click="handleScan">Manual Scan</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button type="info" :icon="DataAnalysis" @click="handleViewStats">Statistics</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Data Table -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="alertList"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="Warehouse" prop="warehouseName" width="150" />
        <el-table-column label="Product Code" prop="productCode" width="150" />
        <el-table-column label="Product Name" prop="productName" min-width="180" show-overflow-tooltip />
        <el-table-column label="Alert Type" width="130" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.alertType === 1" type="warning">Below Min</el-tag>
            <el-tag v-else-if="row.alertType === 2" type="danger">Above Max</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Level" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.alertLevel === 'INFO'" type="info" size="small">INFO</el-tag>
            <el-tag v-else-if="row.alertLevel === 'WARNING'" type="warning" size="small">WARNING</el-tag>
            <el-tag v-else-if="row.alertLevel === 'CRITICAL'" type="danger" size="small">CRITICAL</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Current" prop="currentQuantity" width="100" align="right" />
        <el-table-column label="Threshold" prop="thresholdQuantity" width="100" align="right" />
        <el-table-column label="Status" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning" size="small">Unhandled</el-tag>
            <el-tag v-else-if="row.status === 1" type="success" size="small">Handled</el-tag>
            <el-tag v-else type="info" size="small">Ignored</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Create Time" prop="createTime" width="180" />
        <el-table-column label="Actions" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handleView(row)">View</el-button>
            <el-button
              link
              type="success"
              :icon="Select"
              :disabled="row.status !== 0"
              @click="handleHandle(row)"
            >
              Handle
            </el-button>
            <el-button
              link
              type="warning"
              :icon="Message"
              @click="handleNotify(row)"
            >
              Notify
            </el-button>
            <el-button
              link
              type="info"
              :disabled="row.status !== 0"
              @click="handleIgnore(row)"
            >
              Ignore
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>

    <!-- View Dialog -->
    <el-dialog v-model="viewDialogVisible" title="Alert Details" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Alert ID">{{ viewData.id }}</el-descriptions-item>
        <el-descriptions-item label="Alert Type">
          <el-tag v-if="viewData.alertType === 1" type="warning">Below Min Stock</el-tag>
          <el-tag v-else-if="viewData.alertType === 2" type="danger">Above Max Stock</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Alert Level">
          <el-tag v-if="viewData.alertLevel === 'INFO'" type="info">INFO</el-tag>
          <el-tag v-else-if="viewData.alertLevel === 'WARNING'" type="warning">WARNING</el-tag>
          <el-tag v-else-if="viewData.alertLevel === 'CRITICAL'" type="danger">CRITICAL</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag v-if="viewData.status === 0" type="warning">Unhandled</el-tag>
          <el-tag v-else-if="viewData.status === 1" type="success">Handled</el-tag>
          <el-tag v-else type="info">Ignored</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ viewData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Product Code">{{ viewData.productCode }}</el-descriptions-item>
        <el-descriptions-item label="Product Name" :span="2">{{ viewData.productName }}</el-descriptions-item>
        <el-descriptions-item label="Current Quantity">
          <span style="color: #f56c6c; font-weight: bold">{{ viewData.currentQuantity }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="Threshold Quantity">
          <span style="font-weight: bold">{{ viewData.thresholdQuantity }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="Handler">{{ viewData.handler || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Handle Time">{{ viewData.handleTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Handle Remark" :span="2">
          {{ viewData.handleRemark || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="Create Time" :span="2">{{ viewData.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- Handle Dialog -->
    <el-dialog v-model="handleDialogVisible" title="Handle Alert" width="500px">
      <el-form ref="handleFormRef" :model="handleFormData" :rules="handleFormRules" label-width="120px">
        <el-form-item label="Handler" prop="handler">
          <el-input v-model="handleFormData.handler" placeholder="Enter handler name" />
        </el-form-item>
        <el-form-item label="Remark">
          <el-input
            v-model="handleFormData.handleRemark"
            type="textarea"
            :rows="4"
            placeholder="Enter handle remark"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit">Confirm</el-button>
      </template>
    </el-dialog>

    <!-- Notify Dialog -->
    <el-dialog v-model="notifyDialogVisible" title="Send Notification" width="500px">
      <el-form label-width="120px">
        <el-form-item label="Notify Type">
          <el-radio-group v-model="notifyType">
            <el-radio label="EMAIL">Email</el-radio>
            <el-radio label="SMS">SMS</el-radio>
            <el-radio label="SYSTEM">System</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="Recipients">
          <el-tag v-for="id in notifyAlertIds" :key="id" style="margin-right: 8px">
            Alert #{{ id }}
          </el-tag>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="notifyDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleNotifySubmit">Send</el-button>
      </template>
    </el-dialog>

    <!-- Ignore Dialog -->
    <el-dialog v-model="ignoreDialogVisible" title="Ignore Alert" width="500px">
      <el-form ref="ignoreFormRef" :model="ignoreFormData" :rules="ignoreFormRules" label-width="120px">
        <el-form-item label="Handler" prop="handler">
          <el-input v-model="ignoreFormData.handler" placeholder="Enter handler name" />
        </el-form-item>
        <el-form-item label="Reason" prop="reason">
          <el-input
            v-model="ignoreFormData.reason"
            type="textarea"
            :rows="4"
            placeholder="Enter ignore reason"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ignoreDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleIgnoreSubmit">Confirm</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import {
  Search,
  Refresh,
  Select,
  Message,
  DataAnalysis,
  Warning,
  View,
  Clock,
  TrendCharts
} from '@element-plus/icons-vue'
import type { StockAlert } from '@/types'
import {
  getAlertPage,
  getUnhandledCount,
  getAlertDetail,
  handleAlert,
  batchHandleAlerts,
  ignoreAlert,
  sendNotification,
  batchSendNotifications,
  scanAlerts
} from '@/api/inventory/alert'

// State
const loading = ref(false)
const alertList = ref<StockAlert[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])
const unhandledCount = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  warehouseId: undefined as number | undefined,
  alertType: undefined as number | undefined,
  status: undefined as number | undefined
})

const statistics = ref({
  totalAlerts: 0,
  handledToday: 0,
  criticalCount: 0
})

const viewDialogVisible = ref(false)
const viewData = ref<StockAlert>({} as StockAlert)

const handleDialogVisible = ref(false)
const handleFormRef = ref<FormInstance>()
const handleFormData = reactive({
  alertId: 0,
  handler: '',
  handleRemark: ''
})
const handleFormRules = {
  handler: [{ required: true, message: 'Handler is required', trigger: 'blur' }]
}

const notifyDialogVisible = ref(false)
const notifyType = ref('EMAIL')
const notifyAlertIds = ref<number[]>([])

const ignoreDialogVisible = ref(false)
const ignoreFormRef = ref<FormInstance>()
const ignoreFormData = reactive({
  alertId: 0,
  handler: '',
  reason: ''
})
const ignoreFormRules = {
  handler: [{ required: true, message: 'Handler is required', trigger: 'blur' }],
  reason: [{ required: true, message: 'Reason is required', trigger: 'blur' }]
}

// Methods
const handleQuery = () => {
  loading.value = true
  getAlertPage(queryParams)
    .then((res) => {
      alertList.value = res.data.records
      total.value = res.data.total
    })
    .catch(() => {
      ElMessage.error('Failed to load alert list')
    })
    .finally(() => {
      loading.value = false
    })
}

const loadUnhandledCount = () => {
  getUnhandledCount(queryParams.warehouseId).then((res) => {
    unhandledCount.value = res.data
  })
}

const handleReset = () => {
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.warehouseId = undefined
  queryParams.alertType = undefined
  queryParams.status = undefined
  handleQuery()
}

const handleSelectionChange = (selection: StockAlert[]) => {
  selectedIds.value = selection.map((item) => item.id!)
}

const handleView = (row: StockAlert) => {
  getAlertDetail(row.id!).then((res) => {
    viewData.value = res.data
    viewDialogVisible.value = true
  })
}

const handleHandle = (row: StockAlert) => {
  handleFormData.alertId = row.id!
  handleFormData.handler = ''
  handleFormData.handleRemark = ''
  handleDialogVisible.value = true
}

const handleSubmit = () => {
  handleFormRef.value?.validate((valid) => {
    if (valid) {
      handleAlert(handleFormData.alertId, handleFormData.handler, handleFormData.handleRemark).then(() => {
        ElMessage.success('Alert handled successfully')
        handleDialogVisible.value = false
        handleQuery()
        loadUnhandledCount()
      })
    }
  })
}

const handleBatchHandle = () => {
  ElMessageBox.prompt('Enter handler name', 'Batch Handle Alerts', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Handler name is required'
  }).then(({ value }) => {
    batchHandleAlerts(selectedIds.value, value).then(() => {
      ElMessage.success('Batch handle successful')
      handleQuery()
      loadUnhandledCount()
    })
  })
}

const handleNotify = (row: StockAlert) => {
  notifyAlertIds.value = [row.id!]
  notifyType.value = 'EMAIL'
  notifyDialogVisible.value = true
}

const handleBatchNotify = () => {
  notifyAlertIds.value = selectedIds.value
  notifyType.value = 'EMAIL'
  notifyDialogVisible.value = true
}

const handleNotifySubmit = () => {
  const apiCall = notifyAlertIds.value.length === 1
    ? sendNotification(notifyAlertIds.value[0], notifyType.value)
    : batchSendNotifications(notifyAlertIds.value, notifyType.value)

  apiCall.then(() => {
    ElMessage.success('Notification sent successfully')
    notifyDialogVisible.value = false
  })
}

const handleIgnore = (row: StockAlert) => {
  ignoreFormData.alertId = row.id!
  ignoreFormData.handler = ''
  ignoreFormData.reason = ''
  ignoreDialogVisible.value = true
}

const handleIgnoreSubmit = () => {
  ignoreFormRef.value?.validate((valid) => {
    if (valid) {
      ignoreAlert(ignoreFormData.alertId, ignoreFormData.handler, ignoreFormData.reason).then(() => {
        ElMessage.success('Alert ignored')
        ignoreDialogVisible.value = false
        handleQuery()
        loadUnhandledCount()
      })
    }
  })
}

const handleScan = () => {
  ElMessageBox.confirm('Trigger manual alert scan?', 'Confirm', {
    type: 'warning'
  }).then(() => {
    scanAlerts().then(() => {
      ElMessage.success('Scan completed, refreshing list')
      handleQuery()
      loadUnhandledCount()
    })
  })
}

const handleViewStats = () => {
  ElMessage.info('Statistics feature coming soon')
}

onMounted(() => {
  handleQuery()
  loadUnhandledCount()
})
</script>

<style scoped lang="scss">
.alert-container {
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
      }

      .stat-info {
        flex: 1;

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
    margin-bottom: 20px;
  }

  .el-pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }
}
</style>
