<template>
  <div class="turnover-analysis">
    <el-card class="header-card">
      <h2>🔄 Inventory Turnover Analysis</h2>
      <p>Analyze inventory turnover rate and efficiency</p>
    </el-card>

    <!-- Query Form -->
    <el-card class="query-card">
      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="Warehouse">
          <el-input v-model="queryForm.warehouseId" placeholder="Warehouse ID" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="ABC Category">
          <el-select v-model="queryForm.category" placeholder="Select Category" clearable style="width: 150px">
            <el-option label="Category A" value="A" />
            <el-option label="Category B" value="B" />
            <el-option label="Category C" value="C" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">Query</el-button>
          <el-button @click="handleReset">Reset</el-button>
          <el-button type="success" @click="handleAnalyze">Execute Analysis</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Low Turnover Alert -->
    <el-alert
      v-if="lowTurnoverCount > 0"
      :title="`Warning: ${lowTurnoverCount} products with low turnover rate detected!`"
      type="warning"
      show-icon
      :closable="false"
      class="alert-box"
    >
      <el-button type="text" @click="showLowTurnover">View Details</el-button>
    </el-alert>

    <!-- Data Table -->
    <el-card class="table-card">
      <el-table :data="tableData" border v-loading="loading">
        <el-table-column prop="productCode" label="Product Code" width="150" />
        <el-table-column prop="productName" label="Product Name" min-width="180" />
        <el-table-column prop="warehouseName" label="Warehouse" width="120" />
        <el-table-column prop="analysisPeriod" label="Period" width="100" />
        <el-table-column prop="avgInventory" label="Avg Inventory" width="120" align="right">
          <template #default="{ row }">
            {{ row.avgInventory?.toLocaleString() || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="salesQuantity" label="Sales Quantity" width="130" align="right">
          <template #default="{ row }">
            {{ row.salesQuantity?.toLocaleString() || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="turnoverRate" label="Turnover Rate" width="130" align="right">
          <template #default="{ row }">
            {{ row.turnoverRate?.toFixed(2) || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="turnoverDays" label="Turnover Days" width="130" align="center" />
        <el-table-column prop="abcCategory" label="ABC Category" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.abcCategory)">{{ row.abcCategory }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rating" label="Rating" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getRatingType(row.rating)">{{ row.rating }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="showDetail(row)">Detail</el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row.id)">Delete</el-button>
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
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailVisible" title="Turnover Analysis Detail" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="Product Code">{{ currentRow?.productCode }}</el-descriptions-item>
        <el-descriptions-item label="Product Name">{{ currentRow?.productName }}</el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ currentRow?.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Analysis Period">{{ currentRow?.analysisPeriod }}</el-descriptions-item>
        <el-descriptions-item label="Period Start">{{ currentRow?.periodStartDate }}</el-descriptions-item>
        <el-descriptions-item label="Period End">{{ currentRow?.periodEndDate }}</el-descriptions-item>
        <el-descriptions-item label="Avg Inventory">{{ currentRow?.avgInventory?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="Sales Quantity">{{ currentRow?.salesQuantity?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="Turnover Rate">{{ currentRow?.turnoverRate?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="Turnover Days">{{ currentRow?.turnoverDays }} days</el-descriptions-item>
        <el-descriptions-item label="ABC Category">
          <el-tag :type="getCategoryType(currentRow?.abcCategory)">{{ currentRow?.abcCategory }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Rating">
          <el-tag :type="getRatingType(currentRow?.rating)">{{ currentRow?.rating }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Suggestion">{{ currentRow?.suggestion || 'No suggestion' }}</el-descriptions-item>
        <el-descriptions-item label="Created Time">{{ currentRow?.createdTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import {
  getTurnoverAnalysisList,
  getLowTurnoverProducts,
  executeTurnoverAnalysis,
  deleteTurnoverAnalysis
} from '@/api/report'
import type { InventoryTurnoverAnalysis } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const detailVisible = ref(false)
const lowTurnoverCount = ref(0)
const currentRow = ref<InventoryTurnoverAnalysis | null>(null)

const queryForm = reactive({
  warehouseId: '',
  category: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref<InventoryTurnoverAnalysis[]>([])

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getTurnoverAnalysisList({
      pageNum: pagination.current,
      pageSize: pagination.size
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('Query failed')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryForm.warehouseId = ''
  queryForm.category = ''
  pagination.current = 1
  handleQuery()
}

const handleAnalyze = async () => {
  try {
    await executeTurnoverAnalysis({})
    ElMessage.success('Analysis executed successfully')
    handleQuery()
  } catch (error) {
    ElMessage.error('Analysis execution failed')
  }
}

const showLowTurnover = async () => {
  try {
    const res = await getLowTurnoverProducts({ pageNum: 1, pageSize: 100 })
    tableData.value = res.data.records
    pagination.total = res.data.total
    pagination.current = 1
  } catch (error) {
    ElMessage.error('Failed to load low turnover products')
  }
}

const showDetail = (row: InventoryTurnoverAnalysis) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleDelete = async (id?: number) => {
  if (!id) return
  
  try {
    await ElMessageBox.confirm('Are you sure to delete this record?', 'Warning', {
      confirmButtonText: 'Confirm',
      cancelButtonText: 'Cancel',
      type: 'warning'
    })
    
    await deleteTurnoverAnalysis(id)
    ElMessage.success('Deleted successfully')
    handleQuery()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('Delete failed')
    }
  }
}

const getCategoryType = (category?: string) => {
  const map: Record<string, any> = {
    A: 'success',
    B: 'warning',
    C: 'danger'
  }
  return map[category || ''] || 'info'
}

const getRatingType = (rating?: string) => {
  const map: Record<string, any> = {
    HIGH: 'success',
    MEDIUM: 'warning',
    LOW: 'danger'
  }
  return map[rating || ''] || 'info'
}

const loadLowTurnoverCount = async () => {
  try {
    const res = await getLowTurnoverProducts({ pageNum: 1, pageSize: 1 })
    lowTurnoverCount.value = res.data.total
  } catch (error) {
    console.error('Failed to load low turnover count:', error)
  }
}

onMounted(() => {
  handleQuery()
  loadLowTurnoverCount()
})
</script>

<style scoped>
.turnover-analysis {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;
  text-align: center;
}

.header-card h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #303133;
}

.header-card p {
  margin: 0;
  color: #909399;
}

.query-card {
  margin-bottom: 20px;
}

.alert-box {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}
</style>
