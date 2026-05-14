<template>
  <div class="picking-manage">
    <!-- 统计看板 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card purple-card">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">Total Tasks</div>
              <div class="stats-value">{{ stats.total }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card orange-card">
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
        <el-card shadow="hover" class="stats-card blue-card">
          <div class="stats-content">
            <div class="stats-icon">🔄</div>
            <div class="stats-info">
              <div class="stats-label">In Progress</div>
              <div class="stats-value">{{ stats.inProgress }}</div>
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
    </el-row>

    <!-- 搜索 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="Task No">
          <el-input v-model="queryForm.taskNo" placeholder="Enter task no" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="queryForm.status" placeholder="Select" clearable style="width: 150px">
            <el-option label="Pending" value="PENDING" />
            <el-option label="Picking" value="PICKING" />
            <el-option label="Picked" value="PICKED" />
            <el-option label="Checked" value="CHECKED" />
            <el-option label="Completed" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">Search</el-button>
          <el-button @click="handleReset">Reset</el-button>
          <el-button type="success" @click="handleCreate">Create Task</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-alert
        title="Demo Mode: This page shows simulated data for WMS picking management features"
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      />
      <el-table v-loading="loading" :data="taskList" stripe border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="taskNo" label="Task No" width="150" />
        <el-table-column prop="waveNo" label="Wave No" width="130" />
        <el-table-column prop="orderNo" label="Order No" width="150" />
        <el-table-column prop="taskType" label="Type" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.taskType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="Priority" width="80" align="center" />
        <el-table-column prop="totalQty" label="Total Qty" width="100" align="right" />
        <el-table-column prop="pickedQty" label="Picked" width="90" align="right" />
        <el-table-column prop="status" label="Status" width="110">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="picker" label="Picker" width="100" />
        <el-table-column label="Actions" width="250" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="success" size="small">Start</el-button>
            <el-button v-if="row.status === 'PICKING'" type="primary" size="small">Complete</el-button>
            <el-button v-if="row.status === 'PICKED'" type="warning" size="small">Check</el-button>
            <el-button type="info" size="small">Detail</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const taskList = ref<any[]>([])

const stats = reactive({
  total: 0,
  pending: 0,
  inProgress: 0,
  completed: 0
})

const queryForm = reactive({
  current: 1,
  size: 10,
  taskNo: '',
  status: undefined as string | undefined
})

const getStatusColor = (status: string) => {
  const map: Record<string, string> = {
    PENDING: 'warning',
    PICKING: 'primary',
    PICKED: 'success',
    CHECKED: 'success',
    COMPLETED: 'success'
  }
  return map[status] || 'info'
}

const generateMockData = () => {
  // 模拟数据
  taskList.value = [
    {
      taskNo: 'PK20260215001',
      waveNo: 'WV20260215001',
      orderNo: 'SO20260215001',
      taskType: 'BATCH',
      priority: 1,
      totalQty: 50,
      pickedQty: 0,
      status: 'PENDING',
      picker: ''
    },
    {
      taskNo: 'PK20260215002',
      waveNo: 'WV20260215001',
      orderNo: 'SO20260215002',
      taskType: 'SINGLE',
      priority: 2,
      totalQty: 30,
      pickedQty: 15,
      status: 'PICKING',
      picker: 'John'
    },
    {
      taskNo: 'PK20260215003',
      waveNo: 'WV20260215002',
      orderNo: 'SO20260215003',
      taskType: 'ZONE',
      priority: 3,
      totalQty: 80,
      pickedQty: 80,
      status: 'PICKED',
      picker: 'Mary'
    }
  ]
  
  stats.total = taskList.value.length
  stats.pending = taskList.value.filter(t => t.status === 'PENDING').length
  stats.inProgress = taskList.value.filter(t => t.status === 'PICKING').length
  stats.completed = taskList.value.filter(t => t.status === 'COMPLETED').length
}

const handleQuery = () => {
  generateMockData()
}

const handleReset = () => {
  queryForm.taskNo = ''
  queryForm.status = undefined
  generateMockData()
}

const handleCreate = () => {
  ElMessage.info('Create picking task feature coming soon')
}

onMounted(() => {
  generateMockData()
})
</script>

<style scoped>
.picking-manage {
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
.orange-card { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: #fff; }
.blue-card { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: #fff; }
.green-card { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: #fff; }

.search-card, .table-card {
  margin-bottom: 20px;
}
</style>
