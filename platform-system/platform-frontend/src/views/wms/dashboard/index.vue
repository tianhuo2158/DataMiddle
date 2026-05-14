<template>
  <div class="wms-dashboard">
    <!-- 统计看板 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card gradient-purple">
          <div class="stats-content">
            <div class="stats-icon">🏢</div>
            <div class="stats-info">
              <div class="stats-label">Total Warehouses</div>
              <div class="stats-value">{{ stats.totalWarehouses }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card gradient-orange">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">Total Locations</div>
              <div class="stats-value">{{ stats.totalLocations }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card gradient-blue">
          <div class="stats-content">
            <div class="stats-icon">📊</div>
            <div class="stats-info">
              <div class="stats-label">Occupancy Rate</div>
              <div class="stats-value">{{ stats.occupancyRate }}%</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card gradient-green">
          <div class="stats-content">
            <div class="stats-icon">✅</div>
            <div class="stats-info">
              <div class="stats-label">Active Tasks</div>
              <div class="stats-value">{{ stats.activeTasks }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 功能模块 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="8">
        <el-card shadow="hover" class="function-card" @click="goToPage('/wms/warehouse')">
          <div class="function-content">
            <div class="function-icon">🏢</div>
            <div class="function-info">
              <div class="function-title">Warehouse Management</div>
              <div class="function-desc">Manage warehouse information</div>
              <div class="function-stats">
                <span>Total: {{ stats.totalWarehouses }}</span>
                <span>Active: {{ stats.activeWarehouses }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="function-card" @click="goToPage('/wms/location')">
          <div class="function-content">
            <div class="function-icon">📍</div>
            <div class="function-info">
              <div class="function-title">Location Management</div>
              <div class="function-desc">Manage warehouse locations</div>
              <div class="function-stats">
                <span>Total: {{ stats.totalLocations }}</span>
                <span>Available: {{ stats.availableLocations }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="function-card" @click="goToPage('/wms/picking')">
          <div class="function-content">
            <div class="function-icon">📦</div>
            <div class="function-info">
              <div class="function-title">Picking Management</div>
              <div class="function-desc">Manage picking tasks</div>
              <div class="function-stats">
                <span>Pending: {{ stats.pendingPicking }}</span>
                <span>In Progress: {{ stats.pickingInProgress }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="8">
        <el-card shadow="hover" class="function-card" @click="goToPage('/wms/wave')">
          <div class="function-content">
            <div class="function-icon">🌊</div>
            <div class="function-info">
              <div class="function-title">Wave Management</div>
              <div class="function-desc">Manage picking waves</div>
              <div class="function-stats">
                <span>Today: {{ stats.todayWaves }}</span>
                <span>Active: {{ stats.activeWaves }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="function-card" @click="goToPage('/wms/putaway')">
          <div class="function-content">
            <div class="function-icon">📤</div>
            <div class="function-info">
              <div class="function-title">Putaway Management</div>
              <div class="function-desc">Manage putaway tasks</div>
              <div class="function-stats">
                <span>Pending: {{ stats.pendingPutaway }}</span>
                <span>In Progress: {{ stats.putawayInProgress }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="function-card" @click="goToPage('/wms/count')">
          <div class="function-content">
            <div class="function-icon">📋</div>
            <div class="function-info">
              <div class="function-title">Inventory Count</div>
              <div class="function-desc">Manage inventory counting</div>
              <div class="function-stats">
                <span>Active: {{ stats.activeCount }}</span>
                <span>Completed: {{ stats.completedCount }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 仓库列表 -->
    <el-card header="Warehouse List">
      <el-table v-loading="loading" :data="warehouseList" stripe border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="warehouseCode" label="Code" width="120" />
        <el-table-column prop="warehouseName" label="Name" width="150" />
        <el-table-column prop="warehouseType" label="Type" width="100">
          <template #default="{ row }">
            <el-tag :type="getWarehouseTypeColor(row.warehouseType)">
              {{ getWarehouseTypeText(row.warehouseType) }}
            </el-tag>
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
        <el-table-column label="Actions" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">View</el-button>
            <el-button type="warning" size="small" @click="handleEdit(row)">Edit</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.current"
        v-model:page-size="queryForm.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchWarehouses"
        @current-change="fetchWarehouses"
        style="margin-top: 20px"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getWarehouseList } from '@/api/wms/warehouse'
import type { Warehouse } from '@/types'

const router = useRouter()
const loading = ref(false)
const warehouseList = ref<Warehouse[]>([])
const total = ref(0)

const stats = reactive({
  totalWarehouses: 0,
  activeWarehouses: 0,
  totalLocations: 0,
  availableLocations: 0,
  occupancyRate: 0,
  activeTasks: 0,
  pendingPicking: 0,
  pickingInProgress: 0,
  todayWaves: 0,
  activeWaves: 0,
  pendingPutaway: 0,
  putawayInProgress: 0,
  activeCount: 0,
  completedCount: 0
})

const queryForm = reactive({
  current: 1,
  size: 10
})

const getWarehouseTypeColor = (type: number) => {
  const map: Record<number, string> = {
    1: 'success',
    2: 'warning',
    3: 'info'
  }
  return map[type] || 'info'
}

const getWarehouseTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: 'Finished',
    2: 'Material',
    3: 'Transit'
  }
  return map[type] || 'Unknown'
}

const fetchWarehouses = async () => {
  loading.value = true
  try {
    const res = await getWarehouseList(queryForm)
    warehouseList.value = res.records
    total.value = res.total
    
    stats.totalWarehouses = res.total
    stats.activeWarehouses = res.records.filter(w => w.status === 1).length
    
    // 模拟其他统计数据
    stats.totalLocations = stats.totalWarehouses * 100
    stats.availableLocations = Math.floor(stats.totalLocations * 0.7)
    stats.occupancyRate = 65
    stats.activeTasks = 23
    stats.pendingPicking = 15
    stats.pickingInProgress = 8
    stats.todayWaves = 5
    stats.activeWaves = 2
    stats.pendingPutaway = 10
    stats.putawayInProgress = 5
    stats.activeCount = 1
    stats.completedCount = 3
  } catch (error) {
    ElMessage.error('Failed to load warehouses')
  } finally {
    loading.value = false
  }
}

const goToPage = (path: string) => {
  router.push(path)
}

const handleView = (row: Warehouse) => {
  router.push(`/wms/warehouse/${row.id}`)
}

const handleEdit = (row: Warehouse) => {
  ElMessage.info('Edit feature coming soon')
}

onMounted(() => {
  fetchWarehouses()
})
</script>

<style scoped>
.wms-dashboard {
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
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 5px;
}

.stats-value {
  font-size: 28px;
  font-weight: bold;
  color: #fff;
}

.gradient-purple { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.gradient-orange { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.gradient-blue { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.gradient-green { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

.function-card {
  cursor: pointer;
  transition: all 0.3s;
  height: 140px;
}

.function-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}

.function-content {
  display: flex;
  align-items: center;
  gap: 20px;
  height: 100%;
}

.function-icon {
  font-size: 48px;
}

.function-info {
  flex: 1;
}

.function-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.function-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.function-stats {
  display: flex;
  gap: 15px;
  font-size: 13px;
  color: #606266;
}
</style>
