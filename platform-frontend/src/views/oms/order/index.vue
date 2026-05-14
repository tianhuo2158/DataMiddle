<template>
  <div class="oms-order-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="平台类型">
          <el-select
            v-model="searchForm.platformType"
            placeholder="全部平台"
            clearable
            style="width: 140px"
          >
            <el-option label="抖音/抖店" value="DOUYIN" />
            <el-option label="美团" value="MEITUAN" />
            <el-option label="淘宝/天猫" value="TAOBAO" />
            <el-option label="京东" value="JD" />
            <el-option label="拼多多" value="PDD" />
            <el-option label="有赞" value="youzan" />
            <el-option label="微信小店" value="weixin" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select
            v-model="searchForm.orderStatus"
            placeholder="全部状态"
            clearable
            style="width: 130px"
          >
            <el-option label="待付款" :value="1" />
            <el-option label="待发货" :value="2" />
            <el-option label="已发货" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 待路由提醒 -->
    <el-alert
      v-if="pendingRoutingCount > 0"
      :title="`有 ${pendingRoutingCount} 笔订单待路由处理`"
      type="warning"
      :closable="false"
      show-icon
      style="margin-bottom: 16px;"
    />

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="omsOrderNo" label="OMS单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="platformOrderNo" label="平台单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="platformType" label="平台" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="platformTag(row.platformType)">
              {{ platformLabel(row.platformType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="buyerNick" label="买家" width="120" show-overflow-tooltip />
        <el-table-column prop="receiverName" label="收货人" width="100" show-overflow-tooltip />
        <el-table-column prop="receiverPhone" label="手机号" width="130" />
        <el-table-column prop="totalAmount" label="订单金额" width="110" align="center">
          <template #default="{ row }">
            <span v-if="row.totalAmount">¥{{ row.totalAmount }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="orderStatusType(row.orderStatus)" size="small">
              {{ orderStatusLabel(row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" width="170" align="center" />
        <el-table-column prop="createTime" label="创建时间" width="170" align="center" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button
              v-if="row.orderStatus === 2"
              type="warning"
              link
              @click="handleUpdateStatus(row, 3)"
            >
              <el-icon><Upload /></el-icon>
              发货
            </el-button>
            <el-button
              v-if="row.orderStatus === 3"
              type="success"
              link
              @click="handleUpdateStatus(row, 4)"
            >
              <el-icon><Check /></el-icon>
              完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="800px">
      <el-descriptions :column="2" border v-if="currentDetail">
        <el-descriptions-item label="OMS单号">{{ currentDetail.omsOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="平台单号">{{ currentDetail.platformOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="平台">{{ platformLabel(currentDetail.platformType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="orderStatusType(currentDetail.orderStatus)" size="small">
            {{ orderStatusLabel(currentDetail.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="买家昵称">{{ currentDetail.buyerNick || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentDetail.receiverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentDetail.receiverPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="1">{{ currentDetail.receiverAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">
          {{ currentDetail.totalAmount ? '¥' + currentDetail.totalAmount : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          {{ currentDetail.payAmount ? '¥' + currentDetail.payAmount : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ currentDetail.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentDetail.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Upload, Check } from '@element-plus/icons-vue'
import request from '@/utils/request'
import type { OmsOrder } from '@/types/system'

const searchForm = reactive({
  platformType: '',
  orderStatus: undefined as number | undefined
})
const tableData = ref<OmsOrder[]>([])
const loading = ref(false)
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const detailDialogVisible = ref(false)
const currentDetail = ref<OmsOrder | null>(null)
const pendingRoutingCount = ref(0)

const platformLabel = (t: string) => {
  const map: Record<string, string> = {
    DOUYIN: '抖音/抖店', MEITUAN: '美团', TAOBAO: '淘宝/天猫',
    JD: '京东', PDD: '拼多多', youzan: '有赞', weixin: '微信小店',
    taobao: '淘宝', jingdong: '京东'
  }
  return map[t] || t || '-'
}
const platformTag = (t: string): any => {
  const map: Record<string, string> = {
    DOUYIN: 'danger', MEITUAN: 'warning', TAOBAO: 'warning',
    JD: 'danger', PDD: 'primary', youzan: 'primary', weixin: 'success',
    taobao: 'warning', jingdong: 'danger'
  }
  return map[t] || ''
}
const orderStatusLabel = (s: number) => {
  const map: Record<number, string> = { 1: '待付款', 2: '待发货', 3: '已发货', 4: '已完成', 5: '已取消' }
  return map[s] || String(s)
}
const orderStatusType = (s: number): any => {
  const map: Record<number, string> = { 1: 'info', 2: 'warning', 3: 'primary', 4: 'success', 5: 'danger' }
  return map[s] || ''
}

const loadPendingRouting = async () => {
  try {
    const res = await request<any[]>({ url: '/oms/order/pending-routing', method: 'get' })
    if (res && Array.isArray(res.data)) pendingRoutingCount.value = res.data.length
  } catch {}
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.pageNum, pageSize: pagination.pageSize }
    if (searchForm.platformType) params.platformType = searchForm.platformType
    if (searchForm.orderStatus !== undefined) params.orderStatus = searchForm.orderStatus
    const res = await request<any>({ url: '/oms/order/page', method: 'get', params })
    if (res && res.data) {
      tableData.value = res.data.records || res.data.list || []
      pagination.total = res.data.total || 0
    }
  } catch {
    ElMessage.error('加载订单数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.pageNum = 1; loadData() }
const handleReset = () => {
  searchForm.platformType = ''
  searchForm.orderStatus = undefined
  pagination.pageNum = 1
  loadData()
}
const handleSizeChange = (size: number) => { pagination.pageSize = size; pagination.pageNum = 1; loadData() }
const handleCurrentChange = (page: number) => { pagination.pageNum = page; loadData() }

const handleDetail = async (row: OmsOrder) => {
  try {
    const res = await request<OmsOrder>({ url: `/oms/order/${row.id}`, method: 'get' })
    currentDetail.value = res.data
    detailDialogVisible.value = true
  } catch {
    ElMessage.error('获取详情失败')
  }
}

const handleUpdateStatus = async (row: OmsOrder, status: number) => {
  const labels: Record<number, string> = { 3: '发货', 4: '完成' }
  try {
    await ElMessageBox.confirm(`确定将订单状态更新为"${orderStatusLabel(status)}"？`, '状态更新', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await request({
      url: `/oms/order/${row.id}/status`,
      method: 'put',
      params: { orderStatus: status }
    })
    ElMessage.success(`${labels[status]}成功`)
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadPendingRouting()
  loadData()
})
</script>

<style scoped lang="scss">
.oms-order-container {
  padding: 20px;
}

.search-card,
.table-card {
  margin-bottom: 16px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
