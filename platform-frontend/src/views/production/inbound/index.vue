<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>完工入库管理</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">创建入库单</el-button>
        </div>
      </template>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="工单编号">
          <el-input v-model="query.orderNo" clearable placeholder="请输入工单编号" style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="inboundNo" label="入库单号" width="180" />
        <el-table-column prop="orderNo" label="工单编号" width="160" />
        <el-table-column prop="productName" label="成品名称" show-overflow-tooltip />
        <el-table-column prop="inboundQty" label="入库数量" width="100" />
        <el-table-column prop="warehouseName" label="入库仓库" width="120" />
        <el-table-column prop="batchNo" label="批次号" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="doAudit(row)" v-if="row.status === 0">审核入库</el-button>
            <el-button type="danger" link @click="doCancel(row)" v-if="row.status === 0">取消</el-button>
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

    <!-- 创建入库单 -->
    <el-dialog v-model="dialogVisible" title="创建完工入库单" width="560px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="工单编号" prop="orderNo">
          <el-input v-model="form.orderNo" placeholder="关联生产工单编号" />
        </el-form-item>
        <el-form-item label="入库仓库ID" prop="warehouseId">
          <el-input-number v-model="form.warehouseId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="入库数量" prop="inboundQty">
          <el-input-number v-model="form.inboundQty" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="合格数量">
          <el-input-number v-model="form.qualifiedQty" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="不合格数量">
          <el-input-number v-model="form.defectQty" :min="0" style="width:100%" />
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
    <el-drawer v-model="detailVisible" title="入库单详情" size="480px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="入库单号">{{ detail.inboundNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(detail.status)">{{ statusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="成品名称">{{ detail.productName }}</el-descriptions-item>
        <el-descriptions-item label="入库数量">{{ detail.inboundQty }}</el-descriptions-item>
        <el-descriptions-item label="合格数量">{{ detail.qualifiedQty }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detail.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ detail.auditor }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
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

const BASE = '/api/production/inbound'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ orderNo: '', current: 1, size: 10 })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive<any>({ orderNo: '', warehouseId: undefined, inboundQty: 1, qualifiedQty: 1, defectQty: 0, remark: '' })
const rules = { orderNo: [{ required: true, message: '请输入工单编号' }], warehouseId: [{ required: true, message: '请输入仓库ID' }], inboundQty: [{ required: true, message: '请输入入库数量' }] }
const detailVisible = ref(false)
const detail = ref<any>(null)

const statusLabel = (s: number) => ({ 0: '待审核', 1: '已入库', 9: '已取消' }[s] || '未知')
const statusType = (s: number) => ({ 0: 'warning', 1: 'success', 9: '' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/list`, { params: { current: query.current, size: query.size, orderNo: query.orderNo || undefined } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function resetQuery() { query.orderNo = ''; query.current = 1; loadList() }
function openCreate() { Object.assign(form, { orderNo: '', warehouseId: undefined, inboundQty: 1, qualifiedQty: 1, defectQty: 0, remark: '' }); dialogVisible.value = true }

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
    const { data } = await axios.get(`${BASE}/${row.id}`)
    detail.value = data.data
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

async function doAudit(row: any) {
  const { value: auditor } = await ElMessageBox.prompt('请输入审核人姓名', '审核并入库', { confirmButtonText: '确定', cancelButtonText: '取消', inputPlaceholder: '审核人姓名' })
  try { await axios.post(`${BASE}/audit/${row.id}`, null, { params: { auditor } }); ElMessage.success('审核入库成功'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doCancel(row: any) {
  await ElMessageBox.confirm('确认取消该入库单？', '提示', { type: 'warning' })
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
