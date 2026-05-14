<template>
  <div class="warehouse-manage">
    <!-- 统计看板 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card purple-card">
          <div class="stats-content">
            <div class="stats-icon">🏢</div>
            <div class="stats-info">
              <div class="stats-label">Total</div>
              <div class="stats-value">{{ stats.total }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card green-card">
          <div class="stats-content">
            <div class="stats-icon">✅</div>
            <div class="stats-info">
              <div class="stats-label">Active</div>
              <div class="stats-value">{{ stats.active }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card blue-card">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">Finished</div>
              <div class="stats-value">{{ stats.finished }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card orange-card">
          <div class="stats-content">
            <div class="stats-icon">📍</div>
            <div class="stats-info">
              <div class="stats-label">Locations</div>
              <div class="stats-value">{{ stats.locations }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="Warehouse Name">
          <el-input v-model="queryForm.warehouseName" placeholder="Enter name" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="Type">
          <el-select v-model="queryForm.warehouseType" placeholder="Select" clearable style="width: 150px">
            <el-option label="Finished" :value="1" />
            <el-option label="Material" :value="2" />
            <el-option label="Transit" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="queryForm.status" placeholder="Select" clearable style="width: 120px">
            <el-option label="Active" :value="1" />
            <el-option label="Inactive" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">Search</el-button>
          <el-button @click="handleReset">Reset</el-button>
          <el-button type="success" @click="handleCreate">Create</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="warehouseList" stripe border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="warehouseCode" label="Code" width="120" />
        <el-table-column prop="warehouseName" label="Name" width="150" />
        <el-table-column prop="warehouseType" label="Type" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.warehouseType)">{{ getTypeText(row.warehouseType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="legalEntityName" label="Legal Entity" width="150" />
        <el-table-column prop="manager" label="Manager" width="100" />
        <el-table-column prop="contactPhone" label="Phone" width="120" />
        <el-table-column prop="address" label="Address" min-width="200" show-overflow-tooltip />
        <el-table-column prop="priority" label="Priority" width="80" align="center" />
        <el-table-column prop="status" label="Status" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? 'Active' : 'Inactive' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">View</el-button>
            <el-button type="warning" size="small" @click="handleEdit(row)">Edit</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">Delete</el-button>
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="Warehouse Detail" width="60%">
      <el-descriptions v-if="currentWarehouse" :column="2" border>
        <el-descriptions-item label="Code">{{ currentWarehouse.warehouseCode }}</el-descriptions-item>
        <el-descriptions-item label="Name">{{ currentWarehouse.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="Type">
          <el-tag :type="getTypeColor(currentWarehouse.warehouseType)">
            {{ getTypeText(currentWarehouse.warehouseType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="currentWarehouse.status === 1 ? 'success' : 'danger'">
            {{ currentWarehouse.status === 1 ? 'Active' : 'Inactive' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Legal Entity">{{ currentWarehouse.legalEntityName }}</el-descriptions-item>
        <el-descriptions-item label="Manager">{{ currentWarehouse.manager }}</el-descriptions-item>
        <el-descriptions-item label="Phone">{{ currentWarehouse.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="Priority">{{ currentWarehouse.priority }}</el-descriptions-item>
        <el-descriptions-item label="Address" :span="2">{{ currentWarehouse.address }}</el-descriptions-item>
        <el-descriptions-item label="Remark" :span="2">{{ currentWarehouse.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getWarehouseList, getWarehouseDetail, deleteWarehouse } from '@/api/wms/warehouse'
import type { Warehouse } from '@/types'

const loading = ref(false)
const warehouseList = ref<Warehouse[]>([])
const total = ref(0)
const detailVisible = ref(false)
const currentWarehouse = ref<Warehouse>()

const stats = reactive({
  total: 0,
  active: 0,
  finished: 0,
  locations: 0
})

const queryForm = reactive({
  current: 1,
  size: 10,
  warehouseName: '',
  warehouseType: undefined as number | undefined,
  status: undefined as number | undefined
})

const getTypeColor = (type: number) => {
  const map: Record<number, string> = {
    1: 'success',
    2: 'warning',
    3: 'info'
  }
  return map[type] || 'info'
}

const getTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: 'Finished',
    2: 'Material',
    3: 'Transit'
  }
  return map[type] || 'Unknown'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getWarehouseList(queryForm)
    warehouseList.value = res.records
    total.value = res.total
    
    stats.total = res.total
    stats.active = res.records.filter(w => w.status === 1).length
    stats.finished = res.records.filter(w => w.warehouseType === 1).length
    stats.locations = stats.total * 100
  } catch (error) {
    ElMessage.error('Failed to load warehouses')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryForm.current = 1
  fetchList()
}

const handleReset = () => {
  queryForm.warehouseName = ''
  queryForm.warehouseType = undefined
  queryForm.status = undefined
  handleQuery()
}

const handleCreate = () => {
  ElMessage.info('Create feature coming soon')
}

const handleView = async (row: Warehouse) => {
  try {
    const detail = await getWarehouseDetail(row.id!)
    currentWarehouse.value = detail
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('Failed to load detail')
  }
}

const handleEdit = (row: Warehouse) => {
  ElMessage.info('Edit feature coming soon')
}

const handleDelete = async (row: Warehouse) => {
  try {
    await ElMessageBox.confirm('Delete this warehouse?', 'Confirm', { type: 'warning' })
    await deleteWarehouse(row.id!)
    ElMessage.success('Deleted successfully')
    fetchList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('Delete failed')
    }
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.warehouse-manage {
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
