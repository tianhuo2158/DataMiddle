<template>
  <div class="inventory-check-manage">
    <!-- 统计看板 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card purple-card">
          <div class="stats-content">
            <div class="stats-icon">📋</div>
            <div class="stats-info">
              <div class="stats-label">Total Checks</div>
              <div class="stats-value">{{ stats.totalChecks }}</div>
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
              <div class="stats-label">In Progress</div>
              <div class="stats-value">{{ stats.inProgress }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card orange-card">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">Differences Found</div>
              <div class="stats-value">{{ stats.differences }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="Check No">
          <el-input v-model="queryForm.checkNo" placeholder="Enter check number" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="Warehouse">
          <el-select v-model="queryForm.warehouseId" placeholder="Select" clearable style="width: 150px">
            <el-option v-for="wh in warehouseOptions" :key="wh.value" :label="wh.label" :value="wh.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="queryForm.status" placeholder="Select" clearable style="width: 150px">
            <el-option label="In Progress" value="IN_PROGRESS" />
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
          <el-button type="success" @click="handleCreate">Create Check</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 盘点记录表格 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="checkList" stripe border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="checkNo" label="Check No" width="150" />
        <el-table-column prop="warehouseName" label="Warehouse" width="150" />
        <el-table-column prop="checkType" label="Type" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.checkType)">{{ formatType(row.checkType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalProducts" label="Total Products" width="120" align="right" />
        <el-table-column prop="checkedProducts" label="Checked" width="100" align="right" />
        <el-table-column prop="differenceCount" label="Differences" width="100" align="right">
          <template #default="{ row }">
            <span :style="{ color: row.differenceCount > 0 ? 'red' : '' }">{{ row.differenceCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="Status" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="Creator" width="100" />
        <el-table-column prop="startTime" label="Start Time" width="160" />
        <el-table-column prop="endTime" label="End Time" width="160" />
        <el-table-column label="Actions" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">Detail</el-button>
            <el-button v-if="row.status === 'IN_PROGRESS'" type="success" size="small" @click="handleComplete(row)">
              Complete
            </el-button>
            <el-button v-if="row.status === 'IN_PROGRESS'" type="danger" size="small" @click="handleCancel(row)">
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

    <!-- 创建盘点对话框 -->
    <el-dialog v-model="createDialogVisible" title="Create Inventory Check" width="600px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="120px">
        <el-form-item label="Warehouse" prop="warehouseId">
          <el-select v-model="createForm.warehouseId" placeholder="Select" style="width: 100%">
            <el-option v-for="wh in warehouseOptions" :key="wh.value" :label="wh.label" :value="wh.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="Check Type" prop="checkType">
          <el-select v-model="createForm.checkType" placeholder="Select" style="width: 100%">
            <el-option label="Full Inventory" value="FULL" />
            <el-option label="Spot Check" value="SPOT" />
            <el-option label="Cycle Count" value="CYCLE" />
          </el-select>
        </el-form-item>
        <el-form-item label="Start Date" prop="startDate">
          <el-date-picker v-model="createForm.startDate" type="datetime" placeholder="Select" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Expected End" prop="expectedEndDate">
          <el-date-picker v-model="createForm.expectedEndDate" type="datetime" placeholder="Select" style="width: 100%" />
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="Check Detail" width="900px">
      <el-descriptions v-if="currentCheck" :column="3" border>
        <el-descriptions-item label="Check No" :span="2">{{ currentCheck.checkNo }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusColor(currentCheck.status)">{{ formatStatus(currentCheck.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ currentCheck.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Check Type">
          <el-tag :type="getTypeColor(currentCheck.checkType)">{{ formatType(currentCheck.checkType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Legal Entity">{{ currentCheck.legalEntityName }}</el-descriptions-item>
        <el-descriptions-item label="Total Products">{{ currentCheck.totalProducts }}</el-descriptions-item>
        <el-descriptions-item label="Checked">{{ currentCheck.checkedProducts }}</el-descriptions-item>
        <el-descriptions-item label="Differences">
          <span style="color: red; font-weight: bold">{{ currentCheck.differenceCount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="Creator">{{ currentCheck.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="Start Time">{{ currentCheck.startTime }}</el-descriptions-item>
        <el-descriptions-item label="End Time">{{ currentCheck.endTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Remark" :span="3">{{ currentCheck.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 盘点明细 -->
      <div style="margin-top: 20px">
        <h4>Check Details</h4>
        <el-table :data="currentCheck.items" border stripe max-height="400">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="productCode" label="Product Code" width="120" />
          <el-table-column prop="productName" label="Product Name" width="200" />
          <el-table-column prop="bookQty" label="Book Qty" width="100" align="right" />
          <el-table-column prop="actualQty" label="Actual Qty" width="100" align="right" />
          <el-table-column prop="differenceQty" label="Difference" width="100" align="right">
            <template #default="{ row }">
              <span :style="{ color: row.differenceQty !== 0 ? 'red' : '' }">{{ row.differenceQty }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="checkTime" label="Check Time" width="160" />
          <el-table-column prop="checkerName" label="Checker" width="100" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

interface InventoryCheck {
  id?: number
  checkNo: string
  warehouseId: number
  warehouseName: string
  legalEntityId: number
  legalEntityName: string
  checkType: string
  totalProducts: number
  checkedProducts: number
  differenceCount: number
  status: string
  creatorName: string
  startTime: string
  endTime?: string
  remark?: string
  items?: any[]
}

const loading = ref(false)
const submitLoading = ref(false)
const checkList = ref<InventoryCheck[]>([])
const total = ref(0)
const createDialogVisible = ref(false)
const detailVisible = ref(false)
const currentCheck = ref<InventoryCheck>()
const createFormRef = ref<FormInstance>()

const stats = reactive({
  totalChecks: 0,
  completed: 0,
  inProgress: 0,
  differences: 0
})

const queryForm = reactive({
  current: 1,
  size: 10,
  checkNo: '',
  warehouseId: undefined as number | undefined,
  status: '',
  dateRange: null as any
})

const createForm = reactive({
  warehouseId: undefined as number | undefined,
  checkType: '',
  startDate: '',
  expectedEndDate: '',
  legalEntityId: 1,
  remark: ''
})

const createRules: FormRules = {
  warehouseId: [{ required: true, message: 'Please select warehouse', trigger: 'change' }],
  checkType: [{ required: true, message: 'Please select check type', trigger: 'change' }],
  startDate: [{ required: true, message: 'Please select start date', trigger: 'change' }]
}

const warehouseOptions = ref([
  { label: 'Warehouse A', value: 1 },
  { label: 'Warehouse B', value: 2 }
])

const getTypeColor = (type: string) => {
  const map: Record<string, string> = {
    'FULL': 'success',
    'SPOT': 'warning',
    'CYCLE': 'info'
  }
  return map[type] || ''
}

const formatType = (type: string) => {
  const map: Record<string, string> = {
    'FULL': 'Full',
    'SPOT': 'Spot',
    'CYCLE': 'Cycle'
  }
  return map[type] || type
}

const getStatusColor = (status: string) => {
  const map: Record<string, string> = {
    'IN_PROGRESS': 'warning',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return map[status] || ''
}

const formatStatus = (status: string) => {
  const map: Record<string, string> = {
    'IN_PROGRESS': 'In Progress',
    'COMPLETED': 'Completed',
    'CANCELLED': 'Cancelled'
  }
  return map[status] || status
}

const fetchList = () => {
  loading.value = true
  setTimeout(() => {
    const mockData: InventoryCheck[] = [
      {
        id: 1,
        checkNo: 'CHK202602150001',
        warehouseId: 1,
        warehouseName: 'Warehouse A',
        legalEntityId: 1,
        legalEntityName: 'Entity A',
        checkType: 'FULL',
        totalProducts: 100,
        checkedProducts: 100,
        differenceCount: 5,
        status: 'COMPLETED',
        creatorName: 'Admin',
        startTime: '2026-02-15 08:00:00',
        endTime: '2026-02-15 12:00:00',
        remark: 'Monthly check',
        items: [
          { productCode: 'P001', productName: 'Product A', bookQty: 500, actualQty: 498, differenceQty: -2, checkTime: '2026-02-15 10:00:00', checkerName: 'Staff A' },
          { productCode: 'P002', productName: 'Product B', bookQty: 300, actualQty: 305, differenceQty: 5, checkTime: '2026-02-15 10:30:00', checkerName: 'Staff B' }
        ]
      },
      {
        id: 2,
        checkNo: 'CHK202602150002',
        warehouseId: 2,
        warehouseName: 'Warehouse B',
        legalEntityId: 1,
        legalEntityName: 'Entity A',
        checkType: 'SPOT',
        totalProducts: 30,
        checkedProducts: 15,
        differenceCount: 0,
        status: 'IN_PROGRESS',
        creatorName: 'Manager',
        startTime: '2026-02-15 14:00:00',
        remark: 'Random spot check'
      }
    ]
    
    checkList.value = mockData
    total.value = mockData.length
    
    stats.totalChecks = mockData.length
    stats.completed = mockData.filter(c => c.status === 'COMPLETED').length
    stats.inProgress = mockData.filter(c => c.status === 'IN_PROGRESS').length
    stats.differences = mockData.reduce((sum, c) => sum + c.differenceCount, 0)
    
    loading.value = false
  }, 500)
}

const handleQuery = () => {
  queryForm.current = 1
  fetchList()
}

const handleReset = () => {
  queryForm.checkNo = ''
  queryForm.warehouseId = undefined
  queryForm.status = ''
  queryForm.dateRange = null
  handleQuery()
}

const handleCreate = () => {
  createDialogVisible.value = true
  Object.assign(createForm, {
    warehouseId: undefined,
    checkType: '',
    startDate: '',
    expectedEndDate: '',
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
        ElMessage.success('Inventory check created successfully')
        createDialogVisible.value = false
        submitLoading.value = false
        fetchList()
      }, 1000)
    }
  })
}

const handleComplete = (row: InventoryCheck) => {
  ElMessageBox.confirm('Complete this inventory check?', 'Confirm', {
    type: 'warning',
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel'
  }).then(() => {
    ElMessage.success('Check completed successfully')
    fetchList()
  }).catch(() => {})
}

const handleCancel = (row: InventoryCheck) => {
  ElMessageBox.prompt('Enter cancellation reason', 'Cancel Check', {
    confirmButtonText: 'Confirm',
    cancelButtonText: 'Cancel',
    inputPattern: /.+/,
    inputErrorMessage: 'Please enter reason'
  }).then(() => {
    ElMessage.success('Check cancelled')
    fetchList()
  }).catch(() => {})
}

const handleView = (row: InventoryCheck) => {
  currentCheck.value = row
  detailVisible.value = true
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.inventory-check-manage {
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
