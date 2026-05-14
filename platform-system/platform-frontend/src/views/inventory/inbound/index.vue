<template>
  <div class="inbound-management">
    <!-- Statistics Dashboard -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-total">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalCount }}</div>
            <div class="stat-label">Total Inbound Orders</div>
          </div>
          <el-icon class="stat-icon"><Box /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-pending">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.pendingCount }}</div>
            <div class="stat-label">Pending Approval</div>
          </div>
          <el-icon class="stat-icon"><Clock /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-amount">
          <div class="stat-content">
            <div class="stat-value">¥{{ formatNumber(statistics.totalAmount) }}</div>
            <div class="stat-label">Total Amount</div>
          </div>
          <el-icon class="stat-icon"><Money /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-completed">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.completedCount }}</div>
            <div class="stat-label">Completed Today</div>
          </div>
          <el-icon class="stat-icon"><CircleCheck /></el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- Search & Filter Bar -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="Inbound No">
          <el-input v-model="searchForm.inboundNo" placeholder="Search by inbound no" clearable />
        </el-form-item>
        <el-form-item label="Supplier">
          <el-select v-model="searchForm.supplierId" placeholder="Select supplier" clearable filterable>
            <el-option label="All Suppliers" :value="undefined" />
            <el-option label="Supplier A" :value="1" />
            <el-option label="Supplier B" :value="2" />
          </el-select>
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
            <el-option label="Approved" value="APPROVED" />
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
      <el-button type="primary" :icon="Plus" @click="handleCreate">Create Inbound</el-button>
      <el-button type="success" :icon="Download" @click="handleExport">Export</el-button>
      <el-button :icon="Refresh" @click="loadData">Refresh</el-button>
    </el-card>

    <!-- Data Table -->
    <el-card>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="inboundNo" label="Inbound No" width="160" />
        <el-table-column prop="supplierName" label="Supplier" width="150" />
        <el-table-column prop="warehouseName" label="Warehouse" width="150" />
        <el-table-column prop="inboundType" label="Type" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.inboundType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="Amount" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.totalAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalCost" label="Total Cost" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.totalCost) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="Status" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inboundDate" label="Inbound Date" width="160" />
        <el-table-column prop="operatorName" label="Operator" width="120" />
        <el-table-column prop="auditorName" label="Auditor" width="120" />
        <el-table-column label="Actions" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">View</el-button>
            <el-button link type="success" size="small" v-if="row.status === 'PENDING'" @click="handleApprove(row)">
              Approve
            </el-button>
            <el-button link type="warning" size="small" v-if="row.status === 'APPROVED'" @click="handleExecute(row)">
              Execute
            </el-button>
            <el-button link type="danger" size="small" v-if="row.status !== 'COMPLETED'" @click="handleCancel(row)">
              Cancel
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <!-- Create Inbound Dialog -->
    <el-dialog v-model="dialogVisible" title="Create Inbound Order" width="800px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="140px">
        <el-form-item label="Supplier" prop="supplierId">
          <el-select v-model="formData.supplierId" placeholder="Select supplier" filterable style="width: 100%">
            <el-option label="Supplier A" :value="1" />
            <el-option label="Supplier B" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Warehouse" prop="warehouseId">
          <el-select v-model="formData.warehouseId" placeholder="Select warehouse" style="width: 100%">
            <el-option label="Main Warehouse" :value="1" />
            <el-option label="Branch Warehouse" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Inbound Type" prop="inboundType">
          <el-select v-model="formData.inboundType" placeholder="Select type" style="width: 100%">
            <el-option label="Purchase" value="PURCHASE" />
            <el-option label="Return" value="RETURN" />
            <el-option label="Transfer" value="TRANSFER" />
          </el-select>
        </el-form-item>
        <el-form-item label="Total Amount" prop="totalAmount">
          <el-input-number v-model="formData.totalAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Freight Amount">
          <el-input-number v-model="formData.freightAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Other Amount">
          <el-input-number v-model="formData.otherAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Legal Entity" prop="legalEntityId">
          <el-select v-model="formData.legalEntityId" placeholder="Select legal entity" style="width: 100%">
            <el-option label="Entity A" :value="1" />
            <el-option label="Entity B" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="Remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="Enter remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit">Confirm</el-button>
      </template>
    </el-dialog>

    <!-- Approve Dialog -->
    <el-dialog v-model="approveDialogVisible" title="Approve Inbound Order" width="500px">
      <el-form :model="approveForm" label-width="120px">
        <el-form-item label="Auditor Name">
          <el-input v-model="approveForm.auditorName" placeholder="Enter your name" />
        </el-form-item>
        <el-form-item label="Remark">
          <el-input v-model="approveForm.remark" type="textarea" :rows="3" placeholder="Enter remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="submitApprove">Confirm Approve</el-button>
      </template>
    </el-dialog>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailDialogVisible" title="Inbound Order Detail" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Inbound No">{{ currentRow.inboundNo }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusType(currentRow.status)">{{ getStatusLabel(currentRow.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Supplier">{{ currentRow.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ currentRow.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Inbound Type">{{ currentRow.inboundType }}</el-descriptions-item>
        <el-descriptions-item label="Inbound Date">{{ currentRow.inboundDate }}</el-descriptions-item>
        <el-descriptions-item label="Total Amount">¥{{ formatNumber(currentRow.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="Freight Amount">¥{{ formatNumber(currentRow.freightAmount) }}</el-descriptions-item>
        <el-descriptions-item label="Other Amount">¥{{ formatNumber(currentRow.otherAmount) }}</el-descriptions-item>
        <el-descriptions-item label="Total Cost">¥{{ formatNumber(currentRow.totalCost) }}</el-descriptions-item>
        <el-descriptions-item label="Operator">{{ currentRow.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="Auditor">{{ currentRow.auditorName }}</el-descriptions-item>
        <el-descriptions-item label="Audit Time">{{ currentRow.auditTime }}</el-descriptions-item>
        <el-descriptions-item label="Created Time">{{ currentRow.createdTime }}</el-descriptions-item>
        <el-descriptions-item label="Remark" :span="2">{{ currentRow.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, Box, Clock, Money, CircleCheck } from '@element-plus/icons-vue'
import type { PurchaseInbound } from '@/types'
import {
  getInboundList,
  getInboundDetail,
  createInbound,
  approveInbound,
  executeInbound,
  cancelInbound
} from '@/api/inventory/inbound'

// Statistics
const statistics = reactive({
  totalCount: 0,
  pendingCount: 0,
  totalAmount: 0,
  completedCount: 0
})

// Search Form
const searchForm = reactive({
  inboundNo: '',
  supplierId: undefined as number | undefined,
  warehouseId: undefined as number | undefined,
  status: undefined as string | undefined
})

// Pagination
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// Table
const tableData = ref<PurchaseInbound[]>([])
const loading = ref(false)

// Dialog
const dialogVisible = ref(false)
const approveDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const formRef = ref()

// Form Data
const formData = reactive<Partial<PurchaseInbound>>({
  supplierId: undefined,
  warehouseId: undefined,
  inboundType: '',
  totalAmount: 0,
  freightAmount: 0,
  otherAmount: 0,
  legalEntityId: 1,
  remark: ''
})

const approveForm = reactive({
  auditorName: '',
  remark: ''
})

const currentRow = ref<PurchaseInbound>({} as PurchaseInbound)

// Form Rules
const formRules = {
  supplierId: [{ required: true, message: 'Please select supplier', trigger: 'change' }],
  warehouseId: [{ required: true, message: 'Please select warehouse', trigger: 'change' }],
  inboundType: [{ required: true, message: 'Please select inbound type', trigger: 'change' }],
  totalAmount: [{ required: true, message: 'Please enter total amount', trigger: 'blur' }],
  legalEntityId: [{ required: true, message: 'Please select legal entity', trigger: 'change' }]
}

// Load Data
const loadData = async () => {
  loading.value = true
  try {
    const res = await getInboundList({
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    })
    tableData.value = res.data.records
    pagination.total = res.data.total

    // Update statistics
    statistics.totalCount = res.data.total
    statistics.pendingCount = tableData.value.filter(item => item.status === 'PENDING').length
    statistics.totalAmount = tableData.value.reduce((sum, item) => sum + (item.totalAmount || 0), 0)
    statistics.completedCount = tableData.value.filter(item => item.status === 'COMPLETED').length
  } catch (error) {
    ElMessage.error('Failed to load data')
  } finally {
    loading.value = false
  }
}

// Search & Reset
const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.inboundNo = ''
  searchForm.supplierId = undefined
  searchForm.warehouseId = undefined
  searchForm.status = undefined
  handleSearch()
}

// Create
const handleCreate = () => {
  Object.assign(formData, {
    supplierId: undefined,
    warehouseId: undefined,
    inboundType: '',
    totalAmount: 0,
    freightAmount: 0,
    otherAmount: 0,
    legalEntityId: 1,
    remark: ''
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    await createInbound(formData as PurchaseInbound)
    ElMessage.success('Inbound order created successfully')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('Failed to create inbound order')
  }
}

// Approve
const handleApprove = (row: PurchaseInbound) => {
  currentRow.value = row
  approveForm.auditorName = ''
  approveForm.remark = ''
  approveDialogVisible.value = true
}

const submitApprove = async () => {
  if (!approveForm.auditorName) {
    ElMessage.warning('Please enter auditor name')
    return
  }
  try {
    await approveInbound(currentRow.value.id!, approveForm)
    ElMessage.success('Approved successfully')
    approveDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('Failed to approve')
  }
}

// Execute
const handleExecute = (row: PurchaseInbound) => {
  ElMessageBox.confirm('Execute inbound operation?', 'Confirm', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    type: 'warning'
  }).then(async () => {
    try {
      await executeInbound(row.id!)
      ElMessage.success('Executed successfully')
      loadData()
    } catch (error) {
      ElMessage.error('Failed to execute')
    }
  })
}

// Cancel
const handleCancel = (row: PurchaseInbound) => {
  ElMessageBox.prompt('Please enter cancel reason', 'Cancel Inbound Order', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Reason cannot be empty'
  }).then(async ({ value }) => {
    try {
      await cancelInbound(row.id!, value)
      ElMessage.success('Cancelled successfully')
      loadData()
    } catch (error) {
      ElMessage.error('Failed to cancel')
    }
  })
}

// View Detail
const handleView = async (row: PurchaseInbound) => {
  try {
    const res = await getInboundDetail(row.id!)
    currentRow.value = res.data
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('Failed to load detail')
  }
}

// Export
const handleExport = () => {
  ElMessage.info('Export feature coming soon')
}

// Status Helpers
const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    PENDING: 'warning',
    APPROVED: 'info',
    COMPLETED: 'success',
    CANCELLED: 'danger'
  }
  return map[status] || ''
}

const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    PENDING: 'Pending',
    APPROVED: 'Approved',
    COMPLETED: 'Completed',
    CANCELLED: 'Cancelled'
  }
  return map[status] || status
}

// Format Number
const formatNumber = (num: number | undefined) => {
  if (!num) return '0.00'
  return num.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.inbound-management {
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

.stat-amount {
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
