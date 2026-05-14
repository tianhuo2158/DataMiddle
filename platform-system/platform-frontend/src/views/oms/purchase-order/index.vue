<template>
  <div class="purchase-order-container">
    <!-- 统计看板 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card purple-card">
          <div class="stats-content">
            <div class="stats-icon">📦</div>
            <div class="stats-info">
              <div class="stats-label">订单总数</div>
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
              <div class="stats-label">待审核</div>
              <div class="stats-value">{{ stats.pending }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card green-card">
          <div class="stats-content">
            <div class="stats-icon">✅</div>
            <div class="stats-info">
              <div class="stats-label">已审核</div>
              <div class="stats-value">{{ stats.approved }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card blue-card">
          <div class="stats-content">
            <div class="stats-icon">💰</div>
            <div class="stats-info">
              <div class="stats-label">订单金额</div>
              <div class="stats-value">¥{{ stats.amount.toLocaleString() }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索与操作 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="订单号">
          <el-input v-model="queryForm.orderNo" placeholder="请输入订单号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryForm.status" placeholder="请选择" clearable style="width: 150px">
            <el-option label="草稿" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="已审核" :value="2" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleCreate">新建</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="orderList" stripe border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="orderNo" label="订单号" width="150" />
        <el-table-column prop="supplierName" label="供应商" width="150" />
        <el-table-column prop="orderDate" label="订单日期" width="120" />
        <el-table-column prop="finalAmount" label="订单金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.finalAmount?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="buyer" label="采购员" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 0" type="warning" size="small" @click="handleSubmit(row)">提交</el-button>
            <el-button v-if="row.status === 1" type="success" size="small" @click="handleApprove(row)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.page"
        v-model:page-size="queryForm.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="70%">
      <el-descriptions v-if="currentOrder" :column="2" border>
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="供应商">{{ currentOrder.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder.finalAmount?.toLocaleString() }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getPurchaseOrderList,
  getPurchaseOrderDetail,
  submitPurchaseOrder,
  approvePurchaseOrder
} from '@/api/oms/order'
import type { PurchaseOrder } from '@/types'

const loading = ref(false)
const orderList = ref<PurchaseOrder[]>([])
const total = ref(0)
const detailVisible = ref(false)
const currentOrder = ref<PurchaseOrder>()

const stats = reactive({
  total: 0,
  pending: 0,
  approved: 0,
  amount: 0
})

const queryForm = reactive({
  page: 1,
  pageSize: 10,
  orderNo: '',
  status: undefined as number | undefined
})

const getStatusType = (status: number) => {
  const map: Record<number, any> = {
    0: 'info',
    1: 'warning',
    2: 'success',
    4: 'success',
    9: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '草稿',
    1: '待审核',
    2: '已审核',
    3: '部分入库',
    4: '已完成',
    9: '已取消'
  }
  return map[status] || '未知'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getPurchaseOrderList(queryForm)
    orderList.value = res.records
    total.value = res.total
    
    // 计算统计
    stats.total = res.total
    stats.pending = res.records.filter(o => o.status === 1).length
    stats.approved = res.records.filter(o => o.status === 2).length
    stats.amount = res.records.reduce((sum, o) => sum + (o.finalAmount || 0), 0)
  } catch (error) {
    ElMessage.error('加载订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryForm.page = 1
  fetchList()
}

const handleReset = () => {
  queryForm.orderNo = ''
  queryForm.status = undefined
  handleQuery()
}

const handleCreate = () => {
  ElMessage.info('新建订单功能即将推出')
}

const handleView = async (row: PurchaseOrder) => {
  try {
    const detail = await getPurchaseOrderDetail(row.id!)
    currentOrder.value = detail
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('加载详情失败')
  }
}

const handleSubmit = async (row: PurchaseOrder) => {
  try {
    await ElMessageBox.confirm('确认提交审核？', '确认')
    await submitPurchaseOrder(row.id!)
    ElMessage.success('提交成功')
    fetchList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('提交失败')
    }
  }
}

const handleApprove = async (row: PurchaseOrder) => {
  try {
    await ElMessageBox.confirm('确认审核通过？', '确认')
    await approvePurchaseOrder({
      orderId: row.id!,
      approver: 'Admin',
      approvalRemark: 'Approved'
    })
    ElMessage.success('审核成功')
    fetchList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('审核失败')
    }
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.purchase-order-container {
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
.green-card { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: #fff; }
.blue-card { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: #fff; }

.search-card, .table-card {
  margin-bottom: 20px;
}
</style>
