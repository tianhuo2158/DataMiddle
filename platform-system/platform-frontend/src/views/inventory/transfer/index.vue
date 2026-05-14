<template>
  <div class="transfer-management">
    <!-- Statistics Dashboard -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-total">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalCount }}</div>
            <div class="stat-label">Total Transfers</div>
          </div>
          <el-icon class="stat-icon"><Van /></el-icon>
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
        <el-card shadow="hover" class="stat-card stat-inprogress">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.inProgressCount }}</div>
            <div class="stat-label">In Progress</div>
          </div>
          <el-icon class="stat-icon"><Loading /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-completed">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.completedCount }}</div>
            <div class="stat-label">Completed</div>
          </div>
          <el-icon class="stat-icon"><CircleCheck /></el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- Search & Filter -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="Transfer No">
          <el-input v-model="searchForm.transferNo" placeholder="Search by transfer no" clearable />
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
            <el-option label="Pending Audit" :value="1" />
            <el-option label="Audited" :value="2" />
            <el-option label="Out Processing" :value="3" />
            <el-option label="Completed" :value="4" />
            <el-option label="Cancelled" :value="5" />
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
      <el-button type="primary" :icon="Plus" @click="handleCreate">Create Transfer</el-button>
      <el-button :icon="Refresh" @click="loadData">Refresh</el-button>
    </el-card>

    <!-- Data Table -->
    <el-card>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="transferNo" label="Transfer No" width="160" fixed="left" />
        <el-table-column prop="outWarehouseName" label="Out Warehouse" width="150" />
        <el-table-column prop="inWarehouseName" label="In Warehouse" width="150" />
        <el-table-column prop="transferType" label="Type" width="120">
          <template #default="{ row }">
            <el-tag :type="row.transferType === 1 ? '' : 'danger'">
              {{ getTransferTypeLabel(row.transferType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalQty" label="Total Qty" width="100" align="right" />
        <el-table-column prop="totalAmount" label="Total Amount" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.totalAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="Status" width="140">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyPerson" label="Apply Person" width="120" />
        <el-table-column prop="applyTime" label="Apply Time" width="160" />
        <el-table-column prop="auditPerson" label="Audit Person" width="120" />
        <el-table-column label="Actions" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">View</el-button>
            <el-button link type="success" size="small" v-if="row.status === 1" @click="handleAudit(row, true)">
              Approve
            </el-button>
            <el-button link type="danger" size="small" v-if="row.status === 1" @click="handleAudit(row, false)">
              Reject
            </el-button>
            <el-button link type="warning" size="small" v-if="row.status === 2" @click="handleExecuteOut(row)">
              Execute Out
            </el-button>
            <el-button link type="info" size="small" v-if="row.status === 3" @click="handleExecuteIn(row)">
              Execute In
            </el-button>
            <el-button link type="danger" size="small" v-if="row.status < 4" @click="handleCancel(row)">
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

    <!-- Create Transfer Dialog -->
    <el-dialog v-model="dialogVisible" title="Create Transfer Order" width="900px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="150px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Out Warehouse" prop="outWarehouseId">
              <el-select v-model="formData.outWarehouseId" placeholder="Select out warehouse" style="width: 100%">
                <el-option label="Main Warehouse" :value="1" />
                <el-option label="Branch Warehouse" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="In Warehouse" prop="inWarehouseId">
              <el-select v-model="formData.inWarehouseId" placeholder="Select in warehouse" style="width: 100%">
                <el-option label="Main Warehouse" :value="1" />
                <el-option label="Branch Warehouse" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Transfer Type" prop="transferType">
              <el-radio-group v-model="formData.transferType">
                <el-radio :label="1">Normal</el-radio>
                <el-radio :label="2">Emergency</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Legal Entity" prop="legalEntityId">
              <el-select v-model="formData.legalEntityId" placeholder="Select legal entity" style="width: 100%">
                <el-option label="Entity A" :value="1" />
                <el-option label="Entity B" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Apply Person" prop="applyPerson">
          <el-input v-model="formData.applyPerson" placeholder="Enter apply person name" />
        </el-form-item>
        <el-form-item label="Remark">
          <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="Enter remark" />
        </el-form-item>
        <el-divider content-position="left">Transfer Details</el-divider>
        <el-button type="primary" size="small" :icon="Plus" @click="addDetail" style="margin-bottom: 10px">
          Add Product
        </el-button>
        <el-table :data="formData.details" border>
          <el-table-column label="Product ID" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.productId" :min="1" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="Product Code" width="150">
            <template #default="{ row }">
              <el-input v-model="row.productCode" placeholder="Product code" />
            </template>
          </el-table-column>
          <el-table-column label="Product Name" width="200">
            <template #default="{ row }">
              <el-input v-model="row.productName" placeholder="Product name" />
            </template>
          </el-table-column>
          <el-table-column label="Quantity" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.transferQty" :min="1" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="Unit Price" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.unitPrice" :min="0" :precision="2" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="Actions" width="80">
            <template #default="{ $index }">
              <el-button link type="danger" size="small" @click="removeDetail($index)">Delete</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">Confirm</el-button>
      </template>
    </el-dialog>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailDialogVisible" title="Transfer Order Detail" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Transfer No">{{ currentRow.transferNo }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusType(currentRow.status)">{{ getStatusLabel(currentRow.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Out Warehouse">{{ currentRow.outWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="In Warehouse">{{ currentRow.inWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Transfer Type">{{ getTransferTypeLabel(currentRow.transferType) }}</el-descriptions-item>
        <el-descriptions-item label="Total Qty">{{ currentRow.totalQty }}</el-descriptions-item>
        <el-descriptions-item label="Total Amount">¥{{ formatNumber(currentRow.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="Apply Person">{{ currentRow.applyPerson }}</el-descriptions-item>
        <el-descriptions-item label="Apply Time">{{ currentRow.applyTime }}</el-descriptions-item>
        <el-descriptions-item label="Audit Person">{{ currentRow.auditPerson }}</el-descriptions-item>
        <el-descriptions-item label="Audit Time">{{ currentRow.auditTime }}</el-descriptions-item>
        <el-descriptions-item label="Out Person">{{ currentRow.outPerson }}</el-descriptions-item>
        <el-descriptions-item label="Out Time">{{ currentRow.outTime }}</el-descriptions-item>
        <el-descriptions-item label="In Person">{{ currentRow.inPerson }}</el-descriptions-item>
        <el-descriptions-item label="In Time">{{ currentRow.inTime }}</el-descriptions-item>
        <el-descriptions-item label="Create Time">{{ currentRow.createTime }}</el-descriptions-item>
        <el-descriptions-item label="Remark" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Van, Clock, Loading, CircleCheck } from '@element-plus/icons-vue'
import type { StockTransfer, TransferRequest, TransferDetail } from '@/types'
import {
  getTransferList,
  getTransferDetail,
  createTransfer,
  auditTransfer,
  executeOut,
  executeIn,
  cancelTransfer
} from '@/api/inventory/transfer'

// Statistics
const statistics = reactive({
  totalCount: 0,
  pendingCount: 0,
  inProgressCount: 0,
  completedCount: 0
})

// Search Form
const searchForm = reactive({
  transferNo: '',
  warehouseId: undefined as number | undefined,
  status: undefined as number | undefined
})

// Pagination
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// Table
const tableData = ref<StockTransfer[]>([])
const loading = ref(false)

// Dialog
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const formRef = ref()
const submitLoading = ref(false)

// Form Data
const formData = reactive<TransferRequest>({
  legalEntityId: 1,
  outWarehouseId: undefined as any,
  inWarehouseId: undefined as any,
  transferType: 1,
  applyPerson: '',
  remark: '',
  details: []
})

const currentRow = ref<StockTransfer>({} as StockTransfer)

// Form Rules
const formRules = {
  outWarehouseId: [{ required: true, message: 'Please select out warehouse', trigger: 'change' }],
  inWarehouseId: [{ required: true, message: 'Please select in warehouse', trigger: 'change' }],
  transferType: [{ required: true, message: 'Please select transfer type', trigger: 'change' }],
  legalEntityId: [{ required: true, message: 'Please select legal entity', trigger: 'change' }],
  applyPerson: [{ required: true, message: 'Please enter apply person', trigger: 'blur' }]
}

// Load Data
const loadData = async () => {
  loading.value = true
  try {
    const res = await getTransferList({
      warehouseId: searchForm.warehouseId,
      status: searchForm.status
    })
    
    // Mock pagination
    const start = (pagination.current - 1) * pagination.size
    const end = start + pagination.size
    tableData.value = res.data.slice(start, end)
    pagination.total = res.data.length

    // Update statistics
    statistics.totalCount = res.data.length
    statistics.pendingCount = res.data.filter(item => item.status === 1).length
    statistics.inProgressCount = res.data.filter(item => item.status === 2 || item.status === 3).length
    statistics.completedCount = res.data.filter(item => item.status === 4).length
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
  searchForm.transferNo = ''
  searchForm.warehouseId = undefined
  searchForm.status = undefined
  handleSearch()
}

// Detail Management
const addDetail = () => {
  formData.details.push({
    productId: undefined as any,
    productCode: '',
    productName: '',
    transferQty: 1,
    unitPrice: 0
  })
}

const removeDetail = (index: number) => {
  formData.details.splice(index, 1)
}

// Create
const handleCreate = () => {
  Object.assign(formData, {
    legalEntityId: 1,
    outWarehouseId: undefined,
    inWarehouseId: undefined,
    transferType: 1,
    applyPerson: '',
    remark: '',
    details: []
  })
  addDetail()
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (formData.details.length === 0) {
    ElMessage.warning('Please add at least one product')
    return
  }
  submitLoading.value = true
  try {
    await createTransfer(formData)
    ElMessage.success('Transfer order created successfully')
    dialogVisible.value = false
    loadData()
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to create transfer order')
  } finally {
    submitLoading.value = false
  }
}

// Audit
const handleAudit = (row: StockTransfer, pass: boolean) => {
  const action = pass ? 'approve' : 'reject'
  ElMessageBox.prompt(`Please enter your name and reason to ${action}`, `${pass ? 'Approve' : 'Reject'} Transfer`, {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Input cannot be empty'
  }).then(async ({ value }) => {
    try {
      await auditTransfer({
        transferNo: row.transferNo,
        auditPerson: value,
        pass,
        reason: pass ? undefined : value
      })
      ElMessage.success(`${pass ? 'Approved' : 'Rejected'} successfully`)
      loadData()
    } catch (error) {
      ElMessage.error(`Failed to ${action}`)
    }
  })
}

// Execute Out
const handleExecuteOut = (row: StockTransfer) => {
  ElMessageBox.prompt('Please enter your name to execute out', 'Execute Out', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Name cannot be empty'
  }).then(async ({ value }) => {
    try {
      await executeOut({ transferNo: row.transferNo, outPerson: value })
      ElMessage.success('Executed out successfully')
      loadData()
    } catch (error) {
      ElMessage.error('Failed to execute out')
    }
  })
}

// Execute In
const handleExecuteIn = (row: StockTransfer) => {
  ElMessageBox.prompt('Please enter your name to execute in', 'Execute In', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Name cannot be empty'
  }).then(async ({ value }) => {
    try {
      await executeIn({ transferNo: row.transferNo, inPerson: value })
      ElMessage.success('Executed in successfully')
      loadData()
    } catch (error) {
      ElMessage.error('Failed to execute in')
    }
  })
}

// Cancel
const handleCancel = (row: StockTransfer) => {
  ElMessageBox.prompt('Please enter cancel reason', 'Cancel Transfer', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Reason cannot be empty'
  }).then(async ({ value }) => {
    try {
      await cancelTransfer({ transferNo: row.transferNo, reason: value })
      ElMessage.success('Cancelled successfully')
      loadData()
    } catch (error) {
      ElMessage.error('Failed to cancel')
    }
  })
}

// View Detail
const handleView = async (row: StockTransfer) => {
  try {
    const res = await getTransferDetail(row.transferNo)
    currentRow.value = res.data
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('Failed to load detail')
  }
}

// Status Helpers
const getStatusType = (status: number) => {
  const map: Record<number, any> = {
    1: 'warning',
    2: 'info',
    3: '',
    4: 'success',
    5: 'danger'
  }
  return map[status] || ''
}

const getStatusLabel = (status: number) => {
  const map: Record<number, string> = {
    1: 'Pending Audit',
    2: 'Audited',
    3: 'Out Processing',
    4: 'Completed',
    5: 'Cancelled'
  }
  return map[status] || 'Unknown'
}

const getTransferTypeLabel = (type: number) => {
  const map: Record<number, string> = {
    1: 'Normal',
    2: 'Emergency'
  }
  return map[type] || 'Unknown'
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
.transfer-management {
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

.stat-inprogress {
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
