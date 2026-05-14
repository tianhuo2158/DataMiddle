<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>销售发货管理</span>
        </div>
      </template>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="订单ID">
          <el-input-number v-model="query.orderId" :min="1" clearable placeholder="输入订单ID" style="width:160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="deliveryNo" label="发货单号" width="180" />
        <el-table-column prop="orderNo" label="销售单号" width="180" />
        <el-table-column prop="logisticsCompany" label="物流公司" width="120" />
        <el-table-column prop="logisticsNo" label="物流单号" width="160" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="deliveryStatusType(row.status)">{{ deliveryStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="openConfirmShipment(row)" v-if="row.status === 0">发货确认</el-button>
            <el-button type="primary" link @click="doConfirmReceive(row)" v-if="row.status === 1">签收确认</el-button>
            <el-button type="danger" link @click="doCancel(row)" v-if="row.status === 0">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @change="loadList"
      />
    </el-card>

    <!-- 发货确认对话框 -->
    <el-dialog v-model="shipmentVisible" title="发货确认 - 录入物流信息" width="520px">
      <el-form :model="shipmentForm" :rules="shipmentRules" ref="shipmentRef" label-width="100px">
        <el-form-item label="物流公司" prop="logisticsCompany">
          <el-input v-model="shipmentForm.logisticsCompany" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="物流单号" prop="logisticsNo">
          <el-input v-model="shipmentForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
        <el-form-item label="物流编码">
          <el-input v-model="shipmentForm.logisticsCode" placeholder="如：SF" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipmentVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShipment" :loading="submitting">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="发货单详情" size="520px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="发货单号">{{ detail.deliveryNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="deliveryStatusType(detail.status)">{{ deliveryStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="物流公司">{{ detail.logisticsCompany }}</el-descriptions-item>
        <el-descriptions-item label="物流单号">{{ detail.logisticsNo }}</el-descriptions-item>
        <el-descriptions-item label="发货时间">{{ detail.shipTime }}</el-descriptions-item>
        <el-descriptions-item label="签收时间">{{ detail.receiveTime }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detail.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="收货地址">{{ detail.receiverAddress }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detail?.items?.length" style="margin-top:16px">
        <div style="font-weight:600;margin-bottom:8px">发货明细</div>
        <el-table :data="detail.items" border size="small">
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="unit" label="单位" width="70" />
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/sales/delivery'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ orderId: undefined as any, pageNum: 1, pageSize: 10 })
const shipmentVisible = ref(false)
const shipmentRef = ref()
const shipmentForm = reactive({ deliveryId: 0 as any, logisticsCompany: '', logisticsNo: '', logisticsCode: '' })
const shipmentRules = { logisticsCompany: [{ required: true, message: '请输入物流公司' }], logisticsNo: [{ required: true, message: '请输入物流单号' }] }
const detailVisible = ref(false)
const detail = ref<any>(null)

const deliveryStatusLabel = (s: number) => ({ 0: '待发货', 1: '已发货', 2: '已签收', 9: '已取消' }[s] || s)
const deliveryStatusType = (s: number) => ({ 0: 'warning', 1: 'primary', 2: 'success', 9: '' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    if (query.orderId) {
      const { data } = await axios.get(`${BASE}/list-by-order`, { params: { orderId: query.orderId } })
      list.value = data.data || []
      total.value = list.value.length
    } else {
      const { data } = await axios.get(`${BASE}/list`)
      list.value = data.data || []
      total.value = list.value.length
    }
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function resetQuery() { query.orderId = undefined; loadList() }

function openConfirmShipment(row: any) {
  shipmentForm.deliveryId = row.id
  shipmentForm.logisticsCompany = ''
  shipmentForm.logisticsNo = ''
  shipmentForm.logisticsCode = ''
  shipmentVisible.value = true
}

async function submitShipment() {
  await shipmentRef.value?.validate()
  submitting.value = true
  try {
    await axios.post(`${BASE}/confirm-shipment`, shipmentForm)
    ElMessage.success('发货确认成功')
    shipmentVisible.value = false
    loadList()
  } catch { ElMessage.error('操作失败') } finally { submitting.value = false }
}

async function doConfirmReceive(row: any) {
  await ElMessageBox.confirm('确认客户已签收？', '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE}/confirm-receive`, { deliveryId: row.id, confirmUser: 'admin' })
    ElMessage.success('签收确认成功')
    loadList()
  } catch { ElMessage.error('操作失败') }
}

async function viewDetail(row: any) {
  try {
    const { data } = await axios.get(`${BASE}/detail/${row.id}`)
    detail.value = data.data
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

async function doCancel(row: any) {
  await ElMessageBox.confirm('确认取消该发货单？', '提示', { type: 'warning' })
  try { await axios.post(`${BASE}/cancel/${row.id}`); ElMessage.success('已取消'); loadList() } catch { ElMessage.error('操作失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
