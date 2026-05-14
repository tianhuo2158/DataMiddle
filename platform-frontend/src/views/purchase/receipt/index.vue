<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>采购收货单</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">新建收货单</el-button>
        </div>
      </template>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width:140px">
            <el-option label="待收货" :value="0" />
            <el-option label="部分收货" :value="1" />
            <el-option label="全部收货" :value="2" />
            <el-option label="已质检" :value="3" />
            <el-option label="已入库" :value="4" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="receiptNo" label="收货单号" width="180" />
        <el-table-column prop="orderNo" label="采购单号" width="180" />
        <el-table-column prop="supplierName" label="供应商" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="收货仓库" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="receiptStatusType(row.status)">{{ receiptStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiveTime" label="收货时间" width="160" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="doReceive(row)" v-if="[0,1].includes(row.status)">收货登记</el-button>
            <el-button type="warning" link @click="doSubmitQC(row)" v-if="row.status === 2">提交质检</el-button>
            <el-button type="primary" link @click="doGenerateInbound(row)" v-if="row.status === 3">生成入库单</el-button>
            <el-button type="danger" link @click="doCancel(row)" v-if="[0,1].includes(row.status)">取消</el-button>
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

    <!-- 新建对话框 -->
    <el-dialog v-model="dialogVisible" title="新建收货单" width="560px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="采购订单ID" prop="orderId">
          <el-input-number v-model="form.orderId" :min="1" placeholder="请输入采购订单ID" style="width:100%" />
        </el-form-item>
        <el-form-item label="收货仓库ID" prop="warehouseId">
          <el-input-number v-model="form.warehouseId" :min="1" placeholder="请输入仓库ID" style="width:100%" />
        </el-form-item>
        <el-form-item label="收货人" prop="receiver">
          <el-input v-model="form.receiver" placeholder="请输入收货人" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="submitting">创建</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="收货单详情" size="560px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="收货单号">{{ detail.receiptNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="receiptStatusType(detail.status)">{{ receiptStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="收货仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detail.receiver }}</el-descriptions-item>
        <el-descriptions-item label="收货时间">{{ detail.receiveTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/purchase/receipt'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ status: undefined as any, pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive<any>({ orderId: undefined, warehouseId: undefined, receiver: '', remark: '' })
const rules = { orderId: [{ required: true, message: '请输入采购订单ID' }], warehouseId: [{ required: true, message: '请输入仓库ID' }], receiver: [{ required: true, message: '请输入收货人' }] }
const detailVisible = ref(false)
const detail = ref<any>(null)

const receiptStatusLabel = (s: number) => ({ 0: '待收货', 1: '部分收货', 2: '全部收货', 3: '已质检', 4: '已入库', 9: '已取消' }[s] || '未知')
const receiptStatusType = (s: number) => ({ 0: 'info', 1: 'warning', 2: 'primary', 3: 'success', 4: 'success', 9: '' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/list`, { params: { status: query.status ?? undefined, pageNum: query.pageNum, pageSize: query.pageSize } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function resetQuery() { query.status = undefined; query.pageNum = 1; loadList() }

function openCreate() { Object.assign(form, { orderId: undefined, warehouseId: undefined, receiver: '', remark: '' }); dialogVisible.value = true }

async function submitCreate() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await axios.post(`${BASE}/create`, form)
    ElMessage.success('创建成功')
    dialogVisible.value = false
    loadList()
  } catch { ElMessage.error('创建失败') } finally { submitting.value = false }
}

async function viewDetail(row: any) {
  try {
    const { data } = await axios.get(`${BASE}/detail/${row.id}`)
    detail.value = data.data
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

async function doReceive(row: any) {
  try {
    await axios.post(`${BASE}/receive`, { receiptId: row.id, receiveQty: 1 })
    ElMessage.success('收货登记成功')
    loadList()
  } catch { ElMessage.error('操作失败') }
}

async function doSubmitQC(row: any) {
  try {
    await axios.post(`${BASE}/submit-qc`, { receiptId: row.id })
    ElMessage.success('已提交质检')
    loadList()
  } catch { ElMessage.error('操作失败') }
}

async function doGenerateInbound(row: any) {
  try {
    await axios.post(`${BASE}/generate-inbound`, { receiptId: row.id })
    ElMessage.success('入库单已生成')
    loadList()
  } catch { ElMessage.error('操作失败') }
}

async function doCancel(row: any) {
  await ElMessageBox.confirm('确认取消该收货单？', '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE}/cancel`, { receiptId: row.id })
    ElMessage.success('已取消')
    loadList()
  } catch { ElMessage.error('操作失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
