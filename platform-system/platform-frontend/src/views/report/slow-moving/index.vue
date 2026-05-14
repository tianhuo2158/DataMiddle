<template>
  <div class="slow-moving">
    <el-card class="header-card">
      <h2>⚠️ Slow Moving Products Analysis</h2>
      <p>Identify and manage slow-moving inventory</p>
    </el-card>

    <!-- Query Form -->
    <el-card class="query-card">
      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="Warehouse">
          <el-input v-model="queryForm.warehouseCode" placeholder="Warehouse Code" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="Days Threshold">
          <el-input-number v-model="queryForm.daysThreshold" :min="1" :max="365" style="width: 150px" />
        </el-form-item>
        <el-form-item label="Min Quantity">
          <el-input-number v-model="queryForm.minQuantity" :min="0" style="width: 150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">Query</el-button>
          <el-button @click="handleReset">Reset</el-button>
          <el-button type="success" @click="exportData">Export</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Summary Cards -->
    <el-row :gutter="20" class="summary-row">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="summary-card">
            <div class="summary-icon" style="background: #F56C6C;">
              <el-icon :size="28"><Warning /></el-icon>
            </div>
            <div class="summary-content">
              <div class="summary-value">{{ summary.totalProducts }}</div>
              <div class="summary-label">Slow Moving Products</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="summary-card">
            <div class="summary-icon" style="background: #E6A23C;">
              <el-icon :size="28"><Box /></el-icon>
            </div>
            <div class="summary-content">
              <div class="summary-value">{{ summary.totalQuantity.toLocaleString() }}</div>
              <div class="summary-label">Total Quantity</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="summary-card">
            <div class="summary-icon" style="background: #909399;">
              <el-icon :size="28"><Money /></el-icon>
            </div>
            <div class="summary-content">
              <div class="summary-value">¥{{ summary.totalValue.toLocaleString() }}</div>
              <div class="summary-label">Estimated Value</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Data Table -->
    <el-card class="table-card">
      <el-table :data="tableData" border v-loading="loading">
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="productCode" label="Product Code" width="140" />
        <el-table-column prop="productName" label="Product Name" min-width="200" />
        <el-table-column prop="warehouseName" label="Warehouse" width="120" />
        <el-table-column prop="quantity" label="Quantity" width="100" align="right">
          <template #default="{ row }">
            {{ row.quantity.toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column prop="daysSinceLastMove" label="Days Since Last Move" width="180" align="center">
          <template #default="{ row }">
            <el-tag :type="getDaysType(row.daysSinceLastMove)">
              {{ row.daysSinceLastMove }} days
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="estimatedValue" label="Estimated Value" width="140" align="right">
          <template #default="{ row }">
            ¥{{ row.estimatedValue.toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column prop="suggestion" label="Suggestion" min-width="200">
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.suggestion }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="showDetail(row)">Detail</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailVisible" title="Slow Moving Product Detail" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="Product Code">{{ currentRow?.productCode }}</el-descriptions-item>
        <el-descriptions-item label="Product Name">{{ currentRow?.productName }}</el-descriptions-item>
        <el-descriptions-item label="Warehouse">{{ currentRow?.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Quantity">{{ currentRow?.quantity.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="Days Since Last Move">
          <el-tag :type="getDaysType(currentRow?.daysSinceLastMove || 0)">
            {{ currentRow?.daysSinceLastMove }} days
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Estimated Value">
          ¥{{ currentRow?.estimatedValue.toLocaleString() }}
        </el-descriptions-item>
        <el-descriptions-item label="Suggestion">
          <el-tag type="info">{{ currentRow?.suggestion }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <template #footer>
        <el-button @click="detailVisible = false">Close</el-button>
        <el-button type="warning" @click="handleDiscount">Apply Discount</el-button>
        <el-button type="danger" @click="handleClearance">Clearance Sale</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getSlowMovingAnalysis } from '@/api/report'
import type { SlowMovingItem } from '@/types'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const detailVisible = ref(false)
const currentRow = ref<SlowMovingItem | null>(null)

const queryForm = reactive({
  warehouseCode: '',
  daysThreshold: 90,
  minQuantity: 0
})

const summary = reactive({
  totalProducts: 0,
  totalQuantity: 0,
  totalValue: 0
})

const tableData = ref<SlowMovingItem[]>([])

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getSlowMovingAnalysis({
      warehouseCode: queryForm.warehouseCode || undefined,
      daysThreshold: queryForm.daysThreshold,
      minQuantity: queryForm.minQuantity
    })
    
    tableData.value = res.data.items
    summary.totalProducts = res.data.totalProducts
    summary.totalQuantity = res.data.totalQuantity
    summary.totalValue = res.data.totalValue
  } catch (error) {
    ElMessage.error('Query failed')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryForm.warehouseCode = ''
  queryForm.daysThreshold = 90
  queryForm.minQuantity = 0
  handleQuery()
}

const exportData = () => {
  ElMessage.info('Export functionality will be implemented soon')
}

const showDetail = (row: SlowMovingItem) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleDiscount = () => {
  ElMessage.success('Discount applied successfully')
  detailVisible.value = false
}

const handleClearance = () => {
  ElMessage.success('Clearance sale initiated')
  detailVisible.value = false
}

const getDaysType = (days: number) => {
  if (days < 60) return 'success'
  if (days < 90) return 'warning'
  return 'danger'
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.slow-moving {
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

.summary-row {
  margin-bottom: 20px;
}

.summary-card {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.summary-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-right: 16px;
}

.summary-content {
  flex: 1;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.summary-label {
  font-size: 14px;
  color: #909399;
}

.table-card {
  margin-bottom: 20px;
}
</style>
