<template>
  <div class="oms-dashboard">
    <!-- 总览统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card gradient-purple">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">Total Orders</div>
              <div class="stats-value">{{ stats.totalOrders }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card gradient-orange">
          <div class="stats-content">
            <div class="stats-icon">⏰</div>
            <div class="stats-info">
              <div class="stats-label">Pending Routing</div>
              <div class="stats-value">{{ stats.pendingRouting }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card gradient-blue">
          <div class="stats-content">
            <div class="stats-icon">🚀</div>
            <div class="stats-info">
              <div class="stats-label">Pushed Today</div>
              <div class="stats-value">{{ stats.pushedToday }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card gradient-green">
          <div class="stats-content">
            <div class="stats-icon">💰</div>
            <div class="stats-info">
              <div class="stats-label">Total Amount</div>
              <div class="stats-value">¥{{ stats.totalAmount.toLocaleString() }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 平台订单统计 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="12">
        <el-card header="Platform Distribution">
          <div class="platform-stats">
            <div v-for="platform in platformStats" :key="platform.type" class="platform-item">
              <div class="platform-name">
                <span :class="`platform-icon ${platform.type.toLowerCase()}`">{{ platform.icon }}</span>
                {{ platform.name }}
              </div>
              <div class="platform-count">{{ platform.count }}</div>
              <div class="platform-amount">¥{{ platform.amount.toLocaleString() }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="Order Status">
          <div class="status-stats">
            <div v-for="status in statusStats" :key="status.value" class="status-item">
              <el-tag :type="status.type" size="large">{{ status.label }}</el-tag>
              <div class="status-count">{{ status.count }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索与筛选 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="Order No">
          <el-input v-model="queryForm.omsOrderNo" placeholder="OMS Order No" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="Platform No">
          <el-input v-model="queryForm.platformOrderNo" placeholder="Platform Order No" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="Platform">
          <el-select v-model="queryForm.platformType" placeholder="Select" clearable style="width: 150px">
            <el-option label="Taobao" value="TAOBAO" />
            <el-option label="JD" value="JD" />
            <el-option label="PDD" value="PDD" />
            <el-option label="Meituan" value="MEITUAN" />
            <el-option label="Youzan" value="YOUZAN" />
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="queryForm.orderStatus" placeholder="Select" clearable style="width: 150px">
            <el-option label="Pending" :value="1" />
            <el-option label="Routed" :value="2" />
            <el-option label="Pushed" :value="3" />
            <el-option label="Completed" :value="4" />
            <el-option label="Exception" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">Search</el-button>
          <el-button @click="handleReset">Reset</el-button>
          <el-button type="success" @click="handleCreate">Create Order</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 订单列表 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="orderList" stripe border style="width: 100%">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="omsOrderNo" label="OMS Order No" width="160" />
        <el-table-column prop="platformOrderNo" label="Platform Order No" width="160" />
        <el-table-column prop="platformType" label="Platform" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.platformType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="buyerNick" label="Buyer" width="120" />
        <el-table-column prop="payAmount" label="Pay Amount" width="120" align="right">
          <template #default="{ row }">¥{{ row.payAmount?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="Status" width="120">
          <template #default="{ row }">
            <el-tag :type="getOrderStatusType(row.orderStatus)">
              {{ getOrderStatusText(row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pushedToPlatform" label="Pushed" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.pushedToPlatform" type="success" size="small">Yes</el-tag>
            <el-tag v-else type="info" size="small">No</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="Create Time" width="160" />
        <el-table-column label="Actions" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">Detail</el-button>
            <el-button v-if="row.orderStatus === 1" type="warning" size="small" @click="handleRoute(row)">
              Route
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="Order Detail" width="70%">
      <el-descriptions v-if="currentOrder" :column="2" border>
        <el-descriptions-item label="OMS Order No">{{ currentOrder.omsOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="Platform Order No">{{ currentOrder.platformOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="Platform">
          <el-tag>{{ currentOrder.platformType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getOrderStatusType(currentOrder.orderStatus)">
            {{ getOrderStatusText(currentOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Buyer">{{ currentOrder.buyerNick }}</el-descriptions-item>
        <el-descriptions-item label="Pay Amount">¥{{ currentOrder.payAmount?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="Receiver">{{ currentOrder.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="Phone">{{ currentOrder.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="Address" :span="2">
          {{ currentOrder.receiverProvince }} {{ currentOrder.receiverCity }} {{ currentOrder.receiverDistrict }} {{ currentOrder.receiverAddress }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOmsOrderList, getOmsOrderById } from '@/api/oms/order'
import type { OmsOrder } from '@/types'

const loading = ref(false)
const orderList = ref<OmsOrder[]>([])
const total = ref(0)
const detailVisible = ref(false)
const currentOrder = ref<OmsOrder>()

const stats = reactive({
  totalOrders: 0,
  pendingRouting: 0,
  pushedToday: 0,
  totalAmount: 0
})

const platformStats = ref([
  { type: 'TAOBAO', name: 'Taobao', icon: '🛒', count: 0, amount: 0 },
  { type: 'JD', name: 'JD', icon: '🐶', count: 0, amount: 0 },
  { type: 'PDD', name: 'PDD', icon: '🍊', count: 0, amount: 0 },
  { type: 'MEITUAN', name: 'Meituan', icon: '🛵', count: 0, amount: 0 },
  { type: 'YOUZAN', name: 'Youzan', icon: '💎', count: 0, amount: 0 }
])

const statusStats = ref([
  { value: 1, label: 'Pending', type: 'warning', count: 0 },
  { value: 2, label: 'Routed', type: 'primary', count: 0 },
  { value: 3, label: 'Pushed', type: 'success', count: 0 },
  { value: 4, label: 'Completed', type: 'success', count: 0 },
  { value: 5, label: 'Exception', type: 'danger', count: 0 }
])

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  omsOrderNo: '',
  platformOrderNo: '',
  platformType: undefined as string | undefined,
  orderStatus: undefined as number | undefined
})

const getOrderStatusType = (status: number) => {
  const map: Record<number, any> = {
    1: 'warning',
    2: 'primary',
    3: 'success',
    4: 'success',
    5: 'danger'
  }
  return map[status] || 'info'
}

const getOrderStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: 'Pending',
    2: 'Routed',
    3: 'Pushed',
    4: 'Completed',
    5: 'Exception'
  }
  return map[status] || 'Unknown'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getOmsOrderList(queryForm)
    orderList.value = res.records
    total.value = res.total
    
    // 统计
    stats.totalOrders = res.total
    stats.pendingRouting = res.records.filter(o => o.orderStatus === 1).length
    stats.pushedToday = res.records.filter(o => o.pushedToPlatform).length
    stats.totalAmount = res.records.reduce((sum, o) => sum + (o.payAmount || 0), 0)
    
    // 平台统计
    platformStats.value.forEach(ps => {
      const orders = res.records.filter(o => o.platformType === ps.type)
      ps.count = orders.length
      ps.amount = orders.reduce((sum, o) => sum + (o.payAmount || 0), 0)
    })
    
    // 状态统计
    statusStats.value.forEach(ss => {
      ss.count = res.records.filter(o => o.orderStatus === ss.value).length
    })
  } catch (error) {
    ElMessage.error('Failed to load orders')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryForm.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryForm.omsOrderNo = ''
  queryForm.platformOrderNo = ''
  queryForm.platformType = undefined
  queryForm.orderStatus = undefined
  handleQuery()
}

const handleCreate = () => {
  ElMessage.info('Create order feature coming soon')
}

const handleView = async (row: OmsOrder) => {
  try {
    const detail = await getOmsOrderById(row.id!)
    currentOrder.value = detail
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('Failed to load detail')
  }
}

const handleRoute = (row: OmsOrder) => {
  ElMessage.info('Order routing feature coming soon')
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.oms-dashboard {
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

.gradient-purple { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
.gradient-orange { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: #fff; }
.gradient-blue { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: #fff; }
.gradient-green { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: #fff; }

.platform-stats {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.platform-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
}

.platform-name {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 500;
}

.platform-icon {
  font-size: 24px;
}

.platform-count {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}

.platform-amount {
  font-size: 16px;
  color: #67c23a;
}

.status-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.status-item {
  text-align: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.status-count {
  margin-top: 10px;
  font-size: 24px;
  font-weight: bold;
}

.search-card, .table-card {
  margin-bottom: 20px;
}
</style>
