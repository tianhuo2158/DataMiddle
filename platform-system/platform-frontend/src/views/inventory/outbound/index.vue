<template>
  <div class="outbound-management">
    <!-- Statistics Dashboard -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-total">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalCount }}</div>
            <div class="stat-label">Total Outbound Orders</div>
          </div>
          <el-icon class="stat-icon"><ShoppingCart /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-pending">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.pendingCount }}</div>
            <div class="stat-label">Pending Audit</div>
          </div>
          <el-icon class="stat-icon"><Clock /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-audited">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.auditedCount }}</div>
            <div class="stat-label">Audited</div>
          </div>
          <el-icon class="stat-icon"><CircleCheck /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-completed">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.completedCount }}</div>
            <div class="stat-label">Completed</div>
          </div>
          <el-icon class="stat-icon"><Finished /></el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- Search & Filter -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="Outbound No">
          <el-input v-model="searchForm.outboundNo" placeholder="Search by outbound no" clearable />
        </el-form-item>
        <el-form-item label="Order No">
          <el-input v-model="searchForm.orderNo" placeholder="Search by order no" clearable />
        </el-form-item>
        <el-form-item label="Warehouse">
          <el-select v-model="searchForm.warehouseId" placeholder="Select warehouse" clearable>
            <el-option label="All Warehouses" :value="undefined" />
            <el-option label="Main Warehouse" :value="1" />
            <el-option label="Branch Warehouse" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="searchForm.status" placeholder="Select status" clearable>
            <el-option label="All Status" :value="undefined" />
            <el-option label="Pending" value="PENDING" />
            <el-option label="Audited" value="AUDITED" />
            <el-option label="Completed" value="COMPLETED" />
            <el-option label="Cancelled" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">Search</el-button>
          <el-button :icon="Refresh" @click="handleReset">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Action Buttons -->
    <el-card class="action-card">
      <el-button type="primary" :icon="Plus" @click="handleCreate">Create Outbound</el-button>
      <el-button :icon="Refresh" @click="loadData">Refresh</el-button>
    </el-card>

    <!-- Data Table -->
    <el-card>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="outboundNo" label="Outbound No" width="160" fixed="left" />
        <el-table-column prop="orderNo" label="Order No" width="160" />
        <el-table-column prop="warehouseName" label="Warehouse" width="150" />
        <el-table-column prop="totalQuantity" label="Total Qty" width="100" align="right" />
        <el-table-column prop="status" label="Status" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditUser" label="Audit User" width="120" />
        <el-table-column prop="auditTime" label="Audit Time" width="160" />
        <el-table-column prop="outboundUser" label="Outbound User" width="120" />
        <el-table-column prop="outboundTime" label="Outbound Time" width="160" />
        <el-table-column prop="createTime" label="Create Time" width="160" />
        <el-table-column label="Actions" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">View</el-button>
            <el-button link type="success" size="small" v-if="row.status === 'PENDING'" @click="handleAudit(row, true)">
              Approve
            </el-button>
            <el-button link type="danger" size="small" v-if="row.status === 'PENDING'" @click="handleAudit(row, false)">
              Reject
            </el-button>
            <el-button link type="warning" size="small" v-if="row.status === 'AUDITED'" @click="handleConfirm(row)">
              Confirm
            </el-button>
            <el-button link type="info" size="small" v-if="row.status !== 'COMPLETED' && row.status !== 'CANCELLED'" @click="handleCancel(row)">
              Cancel
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <!-- Create Outbound Dialog -->
    <el-dialog v-model="dialogVisible" title="Create Outbound Order" width="600px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="120px">
        <el-form-item label="Order ID" prop="orderId">
          <el-input-number v-model="formData.orderId" :min="1" style="width: 100%" placeholder="Enter order ID" />
        </el-form-item>
        <el-form-item label="Remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="Enter remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">Confirm</el-button>
      </template>
    </el-dialog>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailDialogVisible" title="Outbound Order Detail" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Outbound No">{{ currentRow.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="Order No">{{ currentRow.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ currentRow.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Total Quantity">{{ currentRow.totalQuantity }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusType(currentRow.status)">{{ getStatusLabel(currentRow.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Outbound Type">{{ getOutboundTypeLabel(currentRow.outboundType) }}</el-descriptions-item>
        <el-descriptions-item label="Audit User">{{ currentRow.auditUser }}</el-descriptions-item>
        <el-descriptions-item label="Audit Time">{{ currentRow.auditTime }}</el-descriptions-item>
        <el-descriptions-item label="Outbound User">{{ currentRow.outboundUser }}</el-descriptions-item>
        <el-descriptions-item label="Outbound Time">{{ currentRow.outboundTime }}</el-descriptions-item>
        <el-descriptions-item label="Create By">{{ currentRow.createBy }}</el-descriptions-item>
        <el-descriptions-item label="Create Time">{{ currentRow.createTime }}</el-descriptions-item>
        <el-descriptions-item label="Remark" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, ShoppingCart, Clock, CircleCheck, Finished } from '@element-plus/icons-vue'
import type { SalesOutbound } from '@/types'
import {
  getOutboundPage,
  getOutboundDetail,
  createOutbound,
  auditOutbound,
  confirmOutbound,
  cancelOutbound,
  getOutboundStatistics
} from '@/api/inventory/outbound'

// Statistics
const statistics = reactive({
  totalCount: 0,
  pendingCount: 0,
  auditedCount: 0,
  completedCount: 0
})

// Search Form
const searchForm = reactive({
  outboundNo: '',
  orderNo: '',
  warehouseId: undefined as number | undefined,
  status: undefined as string | undefined
})

// Pagination
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// Table
const tableData = ref<SalesOutbound[]>([])
const loading = ref(false)

// Dialog
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const formRef = ref()
const submitLoading = ref(false)

// Form Data
const formData = reactive({
  orderId: undefined as number | undefined,
  remark: ''
})

const currentRow = ref<SalesOutbound>({} as SalesOutbound)

// Form Rules
const formRules = {
  orderId: [{ required: true, message: 'Please enter order ID', trigger: 'blur' }]
}

// Load Data
const loadData = async () => {
  loading.value = true
  try {
    const res = await getOutboundPage({
      current: pagination.current,
      size: pagination.size,
      status: searchForm.status
    })
    tableData.value = res.data.records
    pagination.total = res.data.total

    // Load statistics
    const statsRes = await getOutboundStatistics()
    statistics.totalCount = Object.values(statsRes.data).reduce((a, b) => a + b, 0)
    statistics.pendingCount = statsRes.data.PENDING || 0
    statistics.auditedCount = statsRes.data.AUDITED || 0
    statistics.completedCount = statsRes.data.COMPLETED || 0
  } catch (error) {
    ElMessage.error('Failed to load data')
  } finally {
    loading.value = false
  }
}

// Search & Reset
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.outboundNo = ''
  searchForm.orderNo = ''
  searchForm.warehouseId = undefined
  searchForm.status = undefined
  handleSearch()
}

// Create
const handleCreate = () => {
  formData.orderId = undefined
  formData.remark = ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    await createOutbound(formData.orderId!)
    ElMessage.success('Outbound order created successfully')
    dialogVisible.value = false
    loadData()
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to create outbound order')
  } finally {
    submitLoading.value = false
  }
}

// Audit
const handleAudit = (row: SalesOutbound, approved: boolean) => {
  const action = approved ? 'approve' : 'reject'
  ElMessageBox.prompt(`Please enter your name to ${action}`, `${approved ? 'Approve' : 'Reject'} Outbound`, {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Name cannot be empty'
  }).then(async ({ value }) => {
    try {
      await auditOutbound(row.id!, { approved, auditUser: value })
      ElMessage.success(`${approved ? 'Approved' : 'Rejected'} successfully`)
      loadData()
    } catch (error) {
      ElMessage.error(`Failed to ${action}`)
    }
  })
}

// Confirm Outbound
const handleConfirm = (row: SalesOutbound) => {
  ElMessageBox.prompt('Please enter your name to confirm outbound', 'Confirm Outbound', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Name cannot be empty'
  }).then(async ({ value }) => {
    try {
      await confirmOutbound(row.id!, value)
      ElMessage.success('Outbound confirmed successfully')
      loadData()
    } catch (error) {
      ElMessage.error('Failed to confirm outbound')
    }
  })
}

// Cancel
const handleCancel = (row: SalesOutbound) => {
  ElMessageBox.confirm('Are you sure to cancel this outbound order?', 'Confirm Cancel', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelOutbound(row.id!)
      ElMessage.success('Cancelled successfully')
      loadData()
    } catch (error) {
      ElMessage.error('Failed to cancel')
    }
  })
}

// View Detail
const handleView = async (row: SalesOutbound) => {
  try {
    const res = await getOutboundDetail(row.id!)
    currentRow.value = res.data.order
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('Failed to load detail')
  }
}

// Status Helpers
const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    PENDING: 'warning',
    AUDITED: 'info',
    COMPLETED: 'success',
    CANCELLED: 'danger'
  }
  return map[status] || ''
}

const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    PENDING: 'Pending',
    AUDITED: 'Audited',
    COMPLETED: 'Completed',
    CANCELLED: 'Cancelled'
  }
  return map[status] || status
}

const getOutboundTypeLabel = (type: number) => {
  const map: Record<number, string> = {
    1: 'Sales Outbound'
  }
  return map[type] || 'Unknown'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.outbound-management {
  padding: 20px;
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

.stat-icon {
  position: absolute;
  right: 20px;
  bottom: 20px;
  font-size: 60px;
  opacity: 0.2;
}

.stat-total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-pending {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.stat-audited {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-completed {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.search-card,
.action-card {
  margin-bottom: 20px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
