<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>生产领料管理</span>
          <div>
            <el-button type="primary" :icon="Plus" @click="openCreate">手动创建领料单</el-button>
            <el-button type="success" @click="openCreateByOrder">基于工单创建</el-button>
          </div>
        </div>
      </template>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="工单号">
          <el-input v-model="query.orderNo" clearable placeholder="请输入工单号" style="width:180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width:130px">
            <el-option label="待审核" :value="0" />
            <el-option label="已审核" :value="1" />
            <el-option label="已出库" :value="2" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="pickingNo" label="领料单号" width="180" />
        <el-table-column prop="orderNo" label="工单号" width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="picker" label="领料人" width="100" />
        <el-table-column prop="auditor" label="审核人" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="pickingStatusType(row.status)">{{ pickingStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="doAudit(row)" v-if="row.status === 0">审核</el-button>
            <el-button type="primary" link @click="doOutbound(row)" v-if="row.status === 1">执行出库</el-button>
            <el-button type="danger" link @click="doCancel(row)" v-if="[0,1].includes(row.status)">取消</el-button>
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

    <!-- 基于工单创建 -->
    <el-dialog v-model="byOrderVisible" title="基于工单创建领料单" width="480px">
      <el-form :model="byOrderForm" :rules="byOrderRules" ref="byOrderRef" label-width="100px">
        <el-form-item label="工单ID" prop="orderId">
          <el-input-number v-model="byOrderForm.orderId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="仓库ID" prop="warehouseId">
          <el-input-number v-model="byOrderForm.warehouseId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="领料人" prop="picker">
          <el-input v-model="byOrderForm.picker" placeholder="请输入领料人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="byOrderVisible = false">取消</el-button>
        <el-button type="primary" @click="submitByOrder" :loading="submitting">创建</el-button>
      </template>
    </el-dialog>

    <!-- 手动创建 -->
    <el-dialog v-model="dialogVisible" title="手动创建领料单" width="560px">
      <el-form :model="form" :rules="manualRules" ref="formRef" label-width="100px">
        <el-form-item label="工单号" prop="orderNo">
          <el-input v-model="form.orderNo" placeholder="关联生产工单号" />
        </el-form-item>
        <el-form-item label="仓库ID" prop="warehouseId">
          <el-input-number v-model="form.warehouseId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="领料人" prop="picker">
          <el-input v-model="form.picker" placeholder="请输入领料人" />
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
    <el-drawer v-model="detailVisible" title="领料单详情" size="520px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="领料单号">{{ detail.pickingNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="pickingStatusType(detail.status)">{{ pickingStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="领料人">{{ detail.picker }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ detail.auditor }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detail?.items?.length" style="margin-top:16px">
        <div style="font-weight:600;margin-bottom:8px">领料明细</div>
        <el-table :data="detail.items" border size="small">
          <el-table-column prop="productCode" label="物料编码" width="130" />
          <el-table-column prop="productName" label="物料名称" show-overflow-tooltip />
          <el-table-column prop="requireQty" label="需求数量" width="90" />
          <el-table-column prop="actualQty" label="实发数量" width="90" />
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

const BASE = '/production/picking'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ orderNo: '', status: undefined as any, current: 1, size: 10 })
const byOrderVisible = ref(false)
const byOrderRef = ref()
const byOrderForm = reactive({ orderId: undefined as any, warehouseId: undefined as any, picker: '' })
const byOrderRules = { orderId: [{ required: true, message: '请输入工单ID' }], warehouseId: [{ required: true, message: '请输入仓库ID' }], picker: [{ required: true, message: '请输入领料人' }] }
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive<any>({ orderNo: '', warehouseId: undefined, picker: '', remark: '' })
const manualRules = { orderNo: [{ required: true, message: '请输入工单号' }], warehouseId: [{ required: true, message: '请输入仓库ID' }], picker: [{ required: true, message: '请输入领料人' }] }
const detailVisible = ref(false)
const detail = ref<any>(null)

const pickingStatusLabel = (s: number) => ({ 0: '待审核', 1: '已审核', 2: '已出库', 9: '已取消' }[s] || '未知')
const pickingStatusType = (s: number) => ({ 0: 'warning', 1: 'primary', 2: 'success', 9: '' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/list`, { params: { current: query.current, size: query.size, orderNo: query.orderNo || undefined, status: query.status ?? undefined } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function resetQuery() { query.orderNo = ''; query.status = undefined; query.current = 1; loadList() }
function openCreateByOrder() { Object.assign(byOrderForm, { orderId: undefined, warehouseId: undefined, picker: '' }); byOrderVisible.value = true }
function openCreate() { Object.assign(form, { orderNo: '', warehouseId: undefined, picker: '', remark: '' }); dialogVisible.value = true }

async function submitByOrder() {
  await byOrderRef.value?.validate()
  submitting.value = true
  try {
    await axios.post(`${BASE}/create-by-order`, null, { params: byOrderForm })
    ElMessage.success('创建成功')
    byOrderVisible.value = false
    loadList()
  } catch { ElMessage.error('创建失败') } finally { submitting.value = false }
}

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
    const { data } = await axios.get(`${BASE}/detail`, { params: { pickingNo: row.pickingNo } })
    detail.value = data.data
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

async function doAudit(row: any) {
  const { value: auditor } = await ElMessageBox.prompt('请输入审核人姓名', '审核领料单', { confirmButtonText: '确定', cancelButtonText: '取消' })
  try { await axios.post(`${BASE}/audit`, null, { params: { pickingNo: row.pickingNo, auditor } }); ElMessage.success('审核成功'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doOutbound(row: any) {
  const { value: operator } = await ElMessageBox.prompt('请输入操作人姓名', '执行出库', { confirmButtonText: '确定', cancelButtonText: '取消' })
  try { await axios.post(`${BASE}/outbound`, null, { params: { pickingNo: row.pickingNo, operator } }); ElMessage.success('出库成功'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doCancel(row: any) {
  const { value: operator } = await ElMessageBox.prompt('请输入操作人', '取消领料单', { confirmButtonText: '确定', cancelButtonText: '取消' })
  try { await axios.post(`${BASE}/cancel`, null, { params: { pickingNo: row.pickingNo, operator } }); ElMessage.success('已取消'); loadList() } catch { ElMessage.error('操作失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
