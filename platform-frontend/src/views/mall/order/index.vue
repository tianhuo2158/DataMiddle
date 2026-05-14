<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:130px">
            <el-option label="待支付" value="PENDING" />
            <el-option label="已支付" value="PAID" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header><span>商城订单列表</span></template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="userId" label="用户ID" width="90" align="center" />
        <el-table-column prop="totalAmount" label="订单金额" width="100" align="right">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠金额" width="100" align="right">
          <template #default="{ row }">¥{{ row.discountAmount || '0.00' }}</template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付金额" width="100" align="right">
          <template #default="{ row }">
            <span style="color:#f56c6c;font-weight:600">¥{{ row.payAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="logisticsCompany" label="物流公司" width="100" />
        <el-table-column prop="logisticsNo" label="快递单号" width="140" />
        <el-table-column prop="createTime" label="下单时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" type="success" link @click="handleConfirmPay(row)">确认支付</el-button>
            <el-button v-if="row.status === 'PAID'" type="warning" link @click="handleShip(row)">发货</el-button>
            <el-button v-if="row.status === 'SHIPPED'" type="primary" link @click="handleComplete(row)">完成</el-button>
            <el-button v-if="['PENDING','PAID'].includes(row.status)" type="danger" link @click="handleCancel(row)">取消</el-button>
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

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="800px">
      <template v-if="currentOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号" :span="2">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ currentOrder.userId }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusLabel(currentOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="商品总额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="优惠金额">¥{{ currentOrder.discountAmount || '0.00' }}</el-descriptions-item>
          <el-descriptions-item label="实付金额"><span style="color:#f56c6c;font-weight:600">¥{{ currentOrder.payAmount }}</span></el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ currentOrder.payType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.receiverAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="物流公司">{{ currentOrder.logisticsCompany || '-' }}</el-descriptions-item>
          <el-descriptions-item label="快递单号">{{ currentOrder.logisticsNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ formatTime(currentOrder.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ formatTime(currentOrder.payTime) }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="currentOrder.items && currentOrder.items.length" style="margin-top:16px">
          <div style="font-weight:600;margin-bottom:8px">订单商品</div>
          <el-table :data="currentOrder.items" border size="small">
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column prop="productPrice" label="单价" width="100" align="right">
              <template #default="{ row }">¥{{ row.productPrice }}</template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" align="center" />
            <el-table-column label="小计" width="100" align="right">
              <template #default="{ row }">¥{{ (row.productPrice * row.quantity).toFixed(2) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipVisible" title="订单发货" width="480px">
      <el-form :model="shipForm" label-width="100px">
        <el-form-item label="物流公司">
          <el-input v-model="shipForm.logisticsCompany" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="shipForm.logisticsNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmShip" :loading="actionLoading">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const actionLoading = ref(false)
const tableData = ref<any[]>([])
const detailVisible = ref(false)
const shipVisible = ref(false)
const currentOrder = ref<any>(null)
const shipOrderNo = ref('')

const searchForm = reactive({ status: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const shipForm = reactive({ logisticsCompany: '', logisticsNo: '' })

const getStatusType = (s: string) => ({ PENDING: 'warning', PAID: 'primary', SHIPPED: 'info', COMPLETED: 'success', CANCELLED: 'danger' }[s] || 'info')
const getStatusLabel = (s: string) => ({ PENDING: '待支付', PAID: '已支付', SHIPPED: '已发货', COMPLETED: '已完成', CANCELLED: '已取消' }[s] || s)
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.status) params.status = searchForm.status
    const res = await axios.get('/api/mall/order/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.status = ''; pagination.current = 1; loadData() }

const handleDetail = async (row: any) => {
  try {
    const res = await axios.get(`/api/mall/order/detail/${row.orderNo}`)
    if (res.data.code === 200) {
      const data = res.data.data
      currentOrder.value = data.order || data
      if (data.items) currentOrder.value.items = data.items
      detailVisible.value = true
    }
  } catch {
    ElMessage.error('查询失败')
  }
}

const handleConfirmPay = async (row: any) => {
  await ElMessageBox.confirm(`确认订单 ${row.orderNo} 已支付？`, '确认支付', { type: 'warning' })
  try {
    const res = await axios.put(`/api/mall/order/confirm-pay/${row.orderNo}`)
    if (res.data.code === 200) { ElMessage.success('操作成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

const handleShip = (row: any) => {
  shipOrderNo.value = row.orderNo
  shipForm.logisticsCompany = ''
  shipForm.logisticsNo = ''
  shipVisible.value = true
}

const confirmShip = async () => {
  actionLoading.value = true
  try {
    const res = await axios.put(`/api/mall/order/ship/${shipOrderNo.value}`, null, {
      params: { logisticsCompany: shipForm.logisticsCompany, logisticsNo: shipForm.logisticsNo }
    })
    if (res.data.code === 200) { ElMessage.success('发货成功'); shipVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { actionLoading.value = false }
}

const handleComplete = async (row: any) => {
  await ElMessageBox.confirm(`确认完成订单 ${row.orderNo}？`, '完成订单', { type: 'warning' })
  try {
    const res = await axios.put(`/api/mall/order/complete/${row.orderNo}`)
    if (res.data.code === 200) { ElMessage.success('操作成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

const handleCancel = async (row: any) => {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消订单', { confirmButtonText: '确定', cancelButtonText: '取消' }).catch(() => ({ value: null }))
  if (reason === null) return
  try {
    const res = await axios.put(`/api/mall/order/cancel/${row.orderNo}`, null, { params: { cancelReason: reason } })
    if (res.data.code === 200) { ElMessage.success('取消成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
