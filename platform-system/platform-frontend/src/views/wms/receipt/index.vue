<template>
  <div class="receipt-manage">
    <!-- 统计看板 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card purple-card">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">Total Receipts</div>
              <div class="stats-value">{{ stats.totalReceipts }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card green-card">
          <div class="stats-content">
            <div class="stats-icon">✅</div>
            <div class="stats-info">
              <div class="stats-label">Completed</div>
              <div class="stats-value">{{ stats.completed }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card blue-card">
          <div class="stats-content">
            <div class="stats-icon">⏰</div>
            <div class="stats-info">
              <div class="stats-label">Pending</div>
              <div class="stats-value">{{ stats.pending }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card orange-card">
          <div class="stats-content">
            <div class="stats-icon">💰</div>
            <div class="stats-info">
              <div class="stats-label">Total Amount</div>
              <div class="stats-value">{{ formatMoney(stats.totalAmount) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="Inbound No">
          <el-input v-model="queryForm.inboundNo" placeholder="Enter inbound number" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="Supplier">
          <el-input v-model="queryForm.supplierName" placeholder="Supplier name" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="queryForm.status" placeholder="Select" clearable style="width: 150px">
            <el-option label="Pending" value="PENDING" />
            <el-option label="Approved" value="APPROVED" />
            <el-option label="Completed" value="COMPLETED" />
            <el-option label="Cancelled" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="Date Range">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="Start"
            end-placeholder="End"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">Search</el-button>
          <el-button @click="handleReset">Reset</el-button>
          <el-button type="success" @click="handleCreate">Create</el-button>
          <el-button type="info" @click="handleViewPending">View Pending</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 入库单表格 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="receiptList" stripe border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="inboundNo" label="Inbound No" width="150" />
        <el-table-column prop="purchaseOrderNo" label="PO No" width="140" />
        <el-table-column prop="supplierName" label="Supplier" width="150" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="Warehouse" width="120" />
        <el-table-column prop="totalQuantity" label="Total Qty" width="100" align="right" />
        <el-table-column prop="receivedQuantity" label="Received Qty" width="110" align="right" />
        <el-table-column prop="totalAmount" label="Amount" width="120" align="right">
          <template #default="{ row }">
            {{ formatMoney(row.totalAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="Status" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditorName" label="Auditor" width="100" />
        <el-table-column prop="auditTime" label="Audit Time" width="160" />
        <el-table-column prop="inboundTime" label="Inbound Time" width="160" />
        <el-table-column label="Actions" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">Detail</el-button>
            <el-button v-if="row.status === 'PENDING'" type="success" size="small" @click="handleApprove(row)">
              Approve
            </el-button>
            <el-button v-if="row.status === 'APPROVED'" type="warning" size="small" @click="handleExecute(row)">
              Execute
            </el-button>
            <el-button v-if="row.status === 'PENDING'" type="danger" size="small" @click="handleCancel(row)">
              Cancel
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

    <!-- 创建入库单对话框 -->
    <el-dialog v-model="createDialogVisible" title="Create Inbound Receipt" width="800px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="140px">
        <el-form-item label="Purchase Order" prop="purchaseOrderId">
          <el-select v-model="createForm.purchaseOrderId" placeholder="Select PO" style="width: 100%" filterable>
            <el-option v-for="po in poOptions" :key="po.value" :label="po.label" :value="po.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="Warehouse" prop="warehouseId">
          <el-select v-model="createForm.warehouseId" placeholder="Select" style="width: 100%">
            <el-option v-for="wh in warehouseOptions" :key="wh.value" :label="wh.label" :value="wh.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="Supplier" prop="supplierId">
          <el-select v-model="createForm.supplierId" placeholder="Select" style="width: 100%" filterable>
            <el-option v-for="s in supplierOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="Expected Date" prop="expectedDate">
          <el-date-picker v-model="createForm.expectedDate" type="date" placeholder="Select date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Total Quantity" prop="totalQuantity">
          <el-input-number v-model="createForm.totalQuantity" :min="1" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Total Amount" prop="totalAmount">
          <el-input-number v-model="createForm.totalAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Remark">
          <el-input v-model="createForm.remark" type="textarea" :rows="3" placeholder="Enter remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmitCreate" :loading="submitLoading">Create</el-button>
      </template>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog v-model="approveDialogVisible" title="Approve Inbound" width="500px">
      <el-form :model="approveForm" ref="approveFormRef" label-width="120px">
        <el-form-item label="Auditor">
          <el-input v-model="approveForm.auditorName" placeholder="Enter auditor name" />
        </el-form-item>
        <el-form-item label="Remark">
          <el-input v-model="approveForm.remark" type="textarea" :rows="4" placeholder="Enter audit remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmitApprove" :loading="submitLoading">Approve</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="Inbound Detail" width="900px">
      <el-descriptions v-if="currentReceipt" :column="3" border>
        <el-descriptions-item label="Inbound No" :span="2">{{ currentReceipt.inboundNo }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusColor(currentReceipt.status)">{{ formatStatus(currentReceipt.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="PO No">{{ currentReceipt.purchaseOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="Supplier">{{ currentReceipt.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ currentReceipt.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Total Qty">{{ currentReceipt.totalQuantity }}</el-descriptions-item>
        <el-descriptions-item label="Received Qty">{{ currentReceipt.receivedQuantity }}</el-descriptions-item>
        <el-descriptions-item label="Total Amount">{{ formatMoney(currentReceipt.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="Auditor">{{ currentReceipt.auditorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Audit Time">{{ currentReceipt.auditTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Inbound Time">{{ currentReceipt.inboundTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Remark" :span="3">{{ currentReceipt.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 入库明细 -->
      <div style="margin-top: 20px">
        <h4>Inbound Details</h4>
        <el-table :data="currentReceipt.items" border stripe>
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="productCode" label="Product Code" width="120" />
          <el-table-column prop="productName" label="Product Name" width="200" />
          <el-table-column prop="quantity" label="Quantity" width="100" align="right" />
          <el-table-column prop="receivedQty" label="Received" width="100" align="right" />
          <el-table-column prop="unitPrice" label="Unit Price" width="120" align="right" />
          <el-table-column prop="totalPrice" label="Total" width="120" align="right" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

interface InboundReceipt {
  id?: number
  inboundNo: string
  purchaseOrderId: number
  purchaseOrderNo: string
  supplierId: number
  supplierName: string
  warehouseId: number
  warehouseName: string
  totalQuantity: number
  receivedQuantity: number
  totalAmount: number
  status: string
  auditorName?: string
  auditTime?: string
  inboundTime?: string
  remark?: string
  items?: any[]
}

const loading = ref(false)
const submitLoading = ref(false)
const receiptList = ref<InboundReceipt[]>([])
const total = ref(0)
const createDialogVisible = ref(false)
const approveDialogVisible = ref(false)
const detailVisible = ref(false)
const currentReceipt = ref<InboundReceipt>()
const createFormRef = ref<FormInstance>()
const approveFormRef = ref<FormInstance>()
const currentApproveId = ref<number>()

const stats = reactive({
  totalReceipts: 0,
  completed: 0,
  pending: 0,
  totalAmount: 0
})

const queryForm = reactive({
  current: 1,
  size: 10,
  inboundNo: '',
  supplierName: '',
  status: '',
  dateRange: null as any
})

const createForm = reactive({
  purchaseOrderId: undefined as number | undefined,
  warehouseId: undefined as number | undefined,
  supplierId: undefined as number | undefined,
  expectedDate: '',
  totalQuantity: 1,
  totalAmount: 0,
  legalEntityId: 1,
  remark: ''
})

const approveForm = reactive({
  auditorName: 'Admin',
  remark: ''
})

const createRules: FormRules = {
  purchaseOrderId: [{ required: true, message: 'Please select purchase order', trigger: 'change' }],
  warehouseId: [{ required: true, message: 'Please select warehouse', trigger: 'change' }],
  supplierId: [{ required: true, message: 'Please select supplier', trigger: 'change' }],
  totalQuantity: [{ required: true, message: 'Please enter quantity', trigger: 'blur' }],
  totalAmount: [{ required: true, message: 'Please enter amount', trigger: 'blur' }]
}

const poOptions = ref([
  { label: 'PO202602150001 - Supplier A', value: 1 },
  { label: 'PO202602150002 - Supplier B', value: 2 }
])

const warehouseOptions = ref([
  { label: 'Warehouse A', value: 1 },
  { label: 'Warehouse B', value: 2 }
])

const supplierOptions = ref([
  { label: 'Supplier A', value: 1 },
  { label: 'Supplier B', value: 2 }
])

const getStatusColor = (status: string) => {
  const map: Record<string, string> = {
    'PENDING': 'warning',
    'APPROVED': 'info',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return map[status] || ''
}

const formatStatus = (status: string) => {
  const map: Record<string, string> = {
    'PENDING': 'Pending',
    'APPROVED': 'Approved',
    'COMPLETED': 'Completed',
    'CANCELLED': 'Cancelled'
  }
  return map[status] || status
}

const formatMoney = (amount: number) => {
  return `¥${amount.toLocaleString()}`
}

const fetchList = () => {
  loading.value = true
  setTimeout(() => {
    const mockData: InboundReceipt[] = [
      {
        id: 1,
        inboundNo: 'IB202602150001',
        purchaseOrderId: 1,
        purchaseOrderNo: 'PO202602150001',
        supplierId: 1,
        supplierName: 'Supplier A',
        warehouseId: 1,
        warehouseName: 'Warehouse A',
        totalQuantity: 1000,
        receivedQuantity: 1000,
        totalAmount: 150000,
        status: 'COMPLETED',
        auditorName: 'Admin',
        auditTime: '2026-02-15 09:00:00',
        inboundTime: '2026-02-15 10:30:00',
        remark: 'Normal inbound',
        items: [
          { productCode: 'P001', productName: 'Product A', quantity: 500, receivedQty: 500, unitPrice: 100, totalPrice: 50000 },
          { productCode: 'P002', productName: 'Product B', quantity: 500, receivedQty: 500, unitPrice: 200, totalPrice: 100000 }
        ]
      },
      {
        id: 2,
        inboundNo: 'IB202602150002',
        purchaseOrderId: 2,
        purchaseOrderNo: 'PO202602150002',
        supplierId: 2,
        supplierName: 'Supplier B',
        warehouseId: 2,
        warehouseName: 'Warehouse B',
        totalQuantity: 500,
        receivedQuantity: 0,
        totalAmount: 80000,
        status: 'PENDING',
        remark: 'Waiting for approval'
      }
    ]
    
    receiptList.value = mockData
    total.value = mockData.length
    
    stats.totalReceipts = mockData.length
    stats.completed = mockData.filter(r => r.status === 'COMPLETED').length
    stats.pending = mockData.filter(r => r.status === 'PENDING').length
    stats.totalAmount = mockData.reduce((sum, r) => sum + r.totalAmount, 0)
    
    loading.value = false
  }, 500)
}

const handleQuery = () => {
  queryForm.current = 1
  fetchList()
}

const handleReset = () => {
  queryForm.inboundNo = ''
  queryForm.supplierName = ''
  queryForm.status = ''
  queryForm.dateRange = null
  handleQuery()
}

const handleCreate = () => {
  createDialogVisible.value = true
  Object.assign(createForm, {
    purchaseOrderId: undefined,
    warehouseId: undefined,
    supplierId: undefined,
    expectedDate: '',
    totalQuantity: 1,
    totalAmount: 0,
    legalEntityId: 1,
    remark: ''
  })
}

const handleSubmitCreate = async () => {
  if (!createFormRef.value) return
  
  await createFormRef.value.validate((valid) => {
    if (valid) {
      submitLoading.value = true
      setTimeout(() => {
        ElMessage.success('Inbound receipt created successfully')
        createDialogVisible.value = false
        submitLoading.value = false
        fetchList()
      }, 1000)
    }
  })
}

const handleApprove = (row: InboundReceipt) => {
  currentApproveId.value = row.id
  approveDialogVisible.value = true
  approveForm.auditorName = 'Admin'
  approveForm.remark = ''
}

const handleSubmitApprove = () => {
  submitLoading.value = true
  setTimeout(() => {
    ElMessage.success('Approved successfully')
    approveDialogVisible.value = false
    submitLoading.value = false
    fetchList()
  }, 1000)
}

const handleExecute = (row: InboundReceipt) => {
  ElMessageBox.confirm('Execute inbound operation?', 'Confirm', {
    type: 'warning',
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel'
  }).then(() => {
    ElMessage.success('Inbound executed successfully')
    fetchList()
  }).catch(() => {})
}

const handleCancel = (row: InboundReceipt) => {
  ElMessageBox.prompt('Enter cancellation reason', 'Cancel Inbound', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Please enter reason'
  }).then(() => {
    ElMessage.success('Cancelled successfully')
    fetchList()
  }).catch(() => {})
}

const handleView = (row: InboundReceipt) => {
  currentReceipt.value = row
  detailVisible.value = true
}

const handleViewPending = () => {
  queryForm.status = 'PENDING'
  handleQuery()
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.receipt-manage {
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
</style>
