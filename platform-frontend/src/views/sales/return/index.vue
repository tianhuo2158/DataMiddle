<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>销售退货管理</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">申请退货</el-button>
        </div>
      </template>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="退货单号">
          <el-input v-model="query.returnNo" clearable placeholder="请输入退货单号" style="width:180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width:130px">
            <el-option label="待审核" :value="0" />
            <el-option label="已审核" :value="1" />
            <el-option label="质检中" :value="2" />
            <el-option label="已入库" :value="3" />
            <el-option label="已退款" :value="4" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="returnNo" label="退货单号" width="180" />
        <el-table-column prop="orderNo" label="销售单号" width="180" />
        <el-table-column prop="customerName" label="客户" show-overflow-tooltip />
        <el-table-column prop="returnReason" label="退货原因" show-overflow-tooltip />
        <el-table-column prop="returnAmount" label="退款金额" width="110">
          <template #default="{ row }">
            <span style="color:#f56c6c">¥{{ row.returnAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="returnStatusType(row.status)">{{ returnStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="doApprove(row)" v-if="row.status === 0">审核通过</el-button>
            <el-button type="danger" link @click="doReject(row)" v-if="row.status === 0">驳回</el-button>
            <el-button type="warning" link @click="openQualityCheck(row)" v-if="row.status === 2">质检</el-button>
            <el-button type="primary" link @click="doInbound(row)" v-if="row.status === 1">退货入库</el-button>
            <el-button type="success" link @click="openRefund(row)" v-if="row.status === 3">退款处理</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @change="loadList"
      />
    </el-card>

    <!-- 新建对话框 -->
    <el-dialog v-model="dialogVisible" title="申请退货" width="560px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="销售订单ID" prop="orderId">
          <el-input-number v-model="form.orderId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="退货原因" prop="returnReason">
          <el-input v-model="form.returnReason" type="textarea" :rows="3" placeholder="请输入退货原因" />
        </el-form-item>
        <el-form-item label="退货类型">
          <el-select v-model="form.returnType" style="width:100%">
            <el-option label="仅退款" value="REFUND_ONLY" />
            <el-option label="退货退款" value="RETURN_REFUND" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="submitting">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 质检对话框 -->
    <el-dialog v-model="qcVisible" title="退货质检" width="480px">
      <el-form :model="qcForm" label-width="100px">
        <el-form-item label="质检结果">
          <el-radio-group v-model="qcForm.qualityCheckResult">
            <el-radio :label="1">合格</el-radio>
            <el-radio :label="2">不合格</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="质检人">
          <el-input v-model="qcForm.qualityCheckBy" placeholder="请输入质检人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="qcVisible = false">取消</el-button>
        <el-button type="primary" @click="submitQC" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 退款对话框 -->
    <el-dialog v-model="refundVisible" title="退款处理" width="420px">
      <el-form :model="refundForm" label-width="90px">
        <el-form-item label="退款金额">
          <el-input-number v-model="refundForm.refundAmount" :min="0.01" :precision="2" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRefund" :loading="submitting">确认退款</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="退货单详情" size="520px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="退货单号">{{ detail.returnNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="returnStatusType(detail.status)">{{ returnStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="客户">{{ detail.customerName }}</el-descriptions-item>
        <el-descriptions-item label="退款金额"><span style="color:#f56c6c">¥{{ detail.returnAmount }}</span></el-descriptions-item>
        <el-descriptions-item label="退货原因" :span="2">{{ detail.returnReason }}</el-descriptions-item>
        <el-descriptions-item label="退货类型">{{ detail.returnType }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detail?.items?.length" style="margin-top:16px">
        <div style="font-weight:600;margin-bottom:8px">退货明细</div>
        <el-table :data="detail.items" border size="small">
          <el-table-column prop="productName" label="商品名称" show-overflow-tooltip />
          <el-table-column prop="returnQty" label="退货数量" width="90" />
          <el-table-column prop="refundAmount" label="退款金额" width="100" />
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/sales/return'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ returnNo: '', status: undefined as any, current: 1, size: 10 })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive<any>({ orderId: undefined, returnReason: '', returnType: 'RETURN_REFUND', remark: '' })
const rules = { orderId: [{ required: true, message: '请输入销售订单ID' }], returnReason: [{ required: true, message: '请输入退货原因' }] }
const qcVisible = ref(false)
const qcForm = reactive({ id: 0 as any, qualityCheckResult: 1, qualityCheckBy: '' })
const refundVisible = ref(false)
const refundForm = reactive({ id: 0 as any, refundAmount: 0 })
const detailVisible = ref(false)
const detail = ref<any>(null)

const returnStatusLabel = (s: number) => ({ 0: '待审核', 1: '已审核', 2: '质检中', 3: '已入库', 4: '已退款', 9: '已取消' }[s] || '未知')
const returnStatusType = (s: number) => ({ 0: 'warning', 1: 'primary', 2: 'warning', 3: 'success', 4: 'success', 9: '' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/page`, { params: { current: query.current, size: query.size, returnNo: query.returnNo || undefined, status: query.status ?? undefined } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function resetQuery() { query.returnNo = ''; query.status = undefined; query.current = 1; loadList() }
function openCreate() { Object.assign(form, { orderId: undefined, returnReason: '', returnType: 'RETURN_REFUND', remark: '' }); dialogVisible.value = true }

async function submitCreate() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await axios.post(BASE, form)
    ElMessage.success('申请成功')
    dialogVisible.value = false
    loadList()
  } catch { ElMessage.error('申请失败') } finally { submitting.value = false }
}

async function viewDetail(row: any) {
  try {
    const { data } = await axios.get(`${BASE}/${row.id}`)
    detail.value = data.data
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

async function doApprove(row: any) {
  try { await axios.post(`${BASE}/${row.id}/approve`); ElMessage.success('审核通过'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doReject(row: any) {
  const { value: reason } = await ElMessageBox.prompt('请输入驳回原因', '驳回', { confirmButtonText: '确定', cancelButtonText: '取消' })
  try { await axios.post(`${BASE}/${row.id}/reject`, null, { params: { rejectReason: reason } }); ElMessage.success('已驳回'); loadList() } catch { ElMessage.error('操作失败') }
}

function openQualityCheck(row: any) { qcForm.id = row.id; qcForm.qualityCheckResult = 1; qcForm.qualityCheckBy = ''; qcVisible.value = true }

async function submitQC() {
  submitting.value = true
  try {
    await axios.post(`${BASE}/${qcForm.id}/quality-check`, null, { params: { qualityCheckResult: qcForm.qualityCheckResult, qualityCheckBy: qcForm.qualityCheckBy || undefined } })
    ElMessage.success('质检完成')
    qcVisible.value = false
    loadList()
  } catch { ElMessage.error('操作失败') } finally { submitting.value = false }
}

async function doInbound(row: any) {
  await ElMessageBox.confirm('确认退货商品入库？', '提示', { type: 'warning' })
  try { await axios.post(`${BASE}/${row.id}/inbound`); ElMessage.success('退货入库成功'); loadList() } catch { ElMessage.error('操作失败') }
}

function openRefund(row: any) { refundForm.id = row.id; refundForm.refundAmount = row.returnAmount || 0; refundVisible.value = true }

async function submitRefund() {
  submitting.value = true
  try {
    await axios.post(`${BASE}/${refundForm.id}/refund`, null, { params: { refundAmount: refundForm.refundAmount } })
    ElMessage.success('退款处理成功')
    refundVisible.value = false
    loadList()
  } catch { ElMessage.error('操作失败') } finally { submitting.value = false }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
