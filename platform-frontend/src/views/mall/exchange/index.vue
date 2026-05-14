<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.productName" placeholder="请输入" clearable style="width:160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <span>积分兑换商品管理</span>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="productId" label="商品ID" width="90" align="center" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="requiredPoints" label="所需积分" width="110" align="right">
          <template #default="{ row }">
            <span style="color:#FF6B35;font-weight:600">{{ row.requiredPoints }} 积分</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="兑换库存" width="90" align="center" />
        <el-table-column prop="exchangedCount" label="已兑换" width="80" align="center" />
        <el-table-column prop="limitPerUser" label="每人限兑" width="90" align="center" />
        <el-table-column prop="description" label="商品描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDeliver(row)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 兑换订单列表 -->
    <el-card class="table-card" style="margin-top:16px">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>兑换订单管理</span>
          <el-select v-model="exchangeStatusFilter" placeholder="全部状态" clearable style="width:140px" @change="loadExchangeOrders">
            <el-option label="待发货" value="PENDING" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </div>
      </template>
      <el-table :data="exchangeOrders" v-loading="exchangeLoading" border stripe>
        <el-table-column prop="exchangeNo" label="兑换单号" width="180" />
        <el-table-column prop="userId" label="用户ID" width="80" align="center" />
        <el-table-column prop="productName" label="商品名称" min-width="140" />
        <el-table-column prop="quantity" label="数量" width="70" align="center" />
        <el-table-column prop="pointsCost" label="消耗积分" width="100" align="right">
          <template #default="{ row }">{{ row.pointsCost }} 积分</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getExchangeStatusType(row.status)" size="small">{{ getExchangeStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="兑换时间" width="155">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="warning" link @click="handleDeliverOrder(row)">发货</el-button>
            <el-button v-if="row.status === 'SHIPPED'" type="success" link @click="handleConfirmOrder(row)">确认完成</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 发货弹窗 -->
    <el-dialog v-model="deliverVisible" title="填写物流信息" width="480px">
      <el-form :model="deliverForm" label-width="100px">
        <el-form-item label="物流公司">
          <el-input v-model="deliverForm.logisticsCompany" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="deliverForm.logisticsNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliverVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDeliver" :loading="actionLoading">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const exchangeLoading = ref(false)
const actionLoading = ref(false)
const tableData = ref<any[]>([])
const exchangeOrders = ref<any[]>([])
const deliverVisible = ref(false)
const currentExchangeId = ref<number>(0)
const exchangeStatusFilter = ref('')

const searchForm = reactive({ productName: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const deliverForm = reactive({ logisticsCompany: '', logisticsNo: '' })

const getExchangeStatusType = (s: string) => ({ PENDING: 'warning', SHIPPED: 'primary', COMPLETED: 'success', CANCELLED: 'danger' }[s] || 'info')
const getExchangeStatusLabel = (s: string) => ({ PENDING: '待发货', SHIPPED: '已发货', COMPLETED: '已完成', CANCELLED: '已取消' }[s] || s)
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/mall/points/exchange/products')
    if (res.data.code === 200) { tableData.value = res.data.data || [] }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const loadExchangeOrders = async () => {
  exchangeLoading.value = true
  try {
    const params: any = { pageNum: 1, pageSize: 20 }
    if (exchangeStatusFilter.value) params.status = exchangeStatusFilter.value
    const res = await axios.get('/api/mall/points/exchange/my', { params })
    if (res.data.code === 200) { exchangeOrders.value = res.data.data?.records || res.data.data || [] }
  } catch { ElMessage.error('加载失败') }
  finally { exchangeLoading.value = false }
}

const handleSearch = () => { loadData() }
const handleReset = () => { searchForm.productName = ''; loadData() }

const handleDeliver = (row: any) => { /* product-level action placeholder */ }

const handleDeliverOrder = (row: any) => {
  currentExchangeId.value = row.exchangeId || row.id
  deliverForm.logisticsCompany = ''
  deliverForm.logisticsNo = ''
  deliverVisible.value = true
}

const confirmDeliver = async () => {
  actionLoading.value = true
  try {
    const res = await axios.post(`/api/mall/points/exchange/${currentExchangeId.value}/deliver`, deliverForm)
    if (res.data.code === 200) { ElMessage.success('发货成功'); deliverVisible.value = false; loadExchangeOrders() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { actionLoading.value = false }
}

const handleConfirmOrder = async (row: any) => {
  try {
    const res = await axios.post(`/api/mall/points/exchange/${row.exchangeId || row.id}/confirm`)
    if (res.data.code === 200) { ElMessage.success('已确认完成'); loadExchangeOrders() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

onMounted(() => { loadData(); loadExchangeOrders() })
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
