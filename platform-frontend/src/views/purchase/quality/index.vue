<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>采购质检管理</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">新建质检单</el-button>
        </div>
      </template>

      <!-- 统计栏 -->
      <el-row :gutter="16" style="margin-bottom:16px" v-if="statistics">
        <el-col :span="6"><el-card shadow="never" class="stat-card"><div class="stat-num">{{ statistics.totalCount || 0 }}</div><div class="stat-label">质检总数</div></el-card></el-col>
        <el-col :span="6"><el-card shadow="never" class="stat-card success"><div class="stat-num">{{ statistics.passCount || 0 }}</div><div class="stat-label">质检通过</div></el-card></el-col>
        <el-col :span="6"><el-card shadow="never" class="stat-card danger"><div class="stat-num">{{ statistics.rejectCount || 0 }}</div><div class="stat-label">质检拒绝</div></el-card></el-col>
        <el-col :span="6"><el-card shadow="never" class="stat-card info"><div class="stat-num">{{ statistics.passRate || 0 }}%</div><div class="stat-label">合格率</div></el-card></el-col>
      </el-row>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width:140px">
            <el-option label="待质检" :value="0" />
            <el-option label="质检中" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="inspectionNo" label="质检单号" width="180" />
        <el-table-column prop="receiptNo" label="收货单号" width="180" />
        <el-table-column prop="productName" label="商品名称" show-overflow-tooltip />
        <el-table-column prop="inspectQty" label="质检数量" width="100" />
        <el-table-column prop="passQty" label="合格数量" width="100" />
        <el-table-column prop="rejectQty" label="不合格数量" width="110" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="qcStatusType(row.status)">{{ qcStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="doPass(row)" v-if="[0,1].includes(row.status)">质检通过</el-button>
            <el-button type="danger" link @click="doReject(row)" v-if="[0,1].includes(row.status)">质检拒绝</el-button>
            <el-button type="warning" link @click="openHandleDefective(row)" v-if="row.status === 3">处理不合格品</el-button>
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
    <el-dialog v-model="dialogVisible" title="新建质检单" width="520px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="收货单ID" prop="receiptId">
          <el-input-number v-model="form.receiptId" :min="1" style="width:100%" placeholder="基于收货单创建" />
        </el-form-item>
        <el-form-item label="质检人员" prop="inspector">
          <el-input v-model="form.inspector" placeholder="请输入质检人员" />
        </el-form-item>
        <el-form-item label="质检方式">
          <el-select v-model="form.inspectionMethod" style="width:100%">
            <el-option label="全检" value="FULL" />
            <el-option label="抽检" value="SAMPLE" />
          </el-select>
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

    <!-- 不合格品处理 -->
    <el-dialog v-model="defectiveVisible" title="不合格品处理" width="480px">
      <el-form :model="defectiveForm" label-width="100px">
        <el-form-item label="处理方式">
          <el-radio-group v-model="defectiveForm.handleType">
            <el-radio :label="1">退货</el-radio>
            <el-radio :label="2">降价入库</el-radio>
            <el-radio :label="3">报废</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理数量">
          <el-input-number v-model="defectiveForm.handleQty" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="处理说明">
          <el-input v-model="defectiveForm.handleRemark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="defectiveVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandleDefective" :loading="submitting">确定处理</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="质检单详情" size="520px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="质检单号">{{ detail.inspectionNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="qcStatusType(detail.status)">{{ qcStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ detail.productName }}</el-descriptions-item>
        <el-descriptions-item label="质检数量">{{ detail.inspectQty }}</el-descriptions-item>
        <el-descriptions-item label="合格数量">{{ detail.passQty }}</el-descriptions-item>
        <el-descriptions-item label="不合格数量">{{ detail.rejectQty }}</el-descriptions-item>
        <el-descriptions-item label="质检人员">{{ detail.inspector }}</el-descriptions-item>
        <el-descriptions-item label="质检方式">{{ detail.inspectionMethod }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ detail.createTime }}</el-descriptions-item>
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

const BASE = '/purchase/inspection'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ status: undefined as any, pageNum: 1, pageSize: 10 })
const statistics = ref<any>(null)
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive<any>({ receiptId: undefined, inspector: '', inspectionMethod: 'FULL', remark: '' })
const rules = { receiptId: [{ required: true, message: '请输入收货单ID' }], inspector: [{ required: true, message: '请输入质检人员' }] }
const defectiveVisible = ref(false)
const defectiveForm = reactive({ inspectionId: 0 as any, handleType: 1, handleQty: 1, handleRemark: '' })
const detailVisible = ref(false)
const detail = ref<any>(null)

const qcStatusLabel = (s: number) => ({ 0: '待质检', 1: '质检中', 2: '已通过', 3: '已拒绝' }[s] || '未知')
const qcStatusType = (s: number) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/list`, { params: { status: query.status ?? undefined, pageNum: query.pageNum, pageSize: query.pageSize } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

async function loadStatistics() {
  try {
    const { data } = await axios.get(`${BASE}/statistics`)
    statistics.value = data.data
  } catch { /* ignore */ }
}

function resetQuery() { query.status = undefined; query.pageNum = 1; loadList() }
function openCreate() { Object.assign(form, { receiptId: undefined, inspector: '', inspectionMethod: 'FULL', remark: '' }); dialogVisible.value = true }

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

async function doPass(row: any) {
  await ElMessageBox.confirm('确认该批次质检通过？将自动生成入库单。', '提示', { type: 'warning' })
  try { await axios.post(`${BASE}/${row.id}/pass`); ElMessage.success('质检通过，已生成入库单'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doReject(row: any) {
  const { value: reason } = await ElMessageBox.prompt('请输入拒绝原因', '质检拒绝', { confirmButtonText: '确定', cancelButtonText: '取消', inputPlaceholder: '请输入原因' })
  try { await axios.post(`${BASE}/${row.id}/reject`, { reason }); ElMessage.success('已拒绝'); loadList() } catch { ElMessage.error('操作失败') }
}

function openHandleDefective(row: any) {
  defectiveForm.inspectionId = row.id
  defectiveForm.handleType = 1
  defectiveForm.handleQty = 1
  defectiveForm.handleRemark = ''
  defectiveVisible.value = true
}

async function submitHandleDefective() {
  submitting.value = true
  try {
    await axios.post(`${BASE}/${defectiveForm.inspectionId}/handle-defective`, defectiveForm)
    ElMessage.success('处理成功')
    defectiveVisible.value = false
    loadList()
  } catch { ElMessage.error('处理失败') } finally { submitting.value = false }
}

onMounted(() => { loadList(); loadStatistics() })
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
.stat-card { text-align: center; border-left: 4px solid #409eff; }
.stat-card.success { border-left-color: #67c23a; }
.stat-card.danger { border-left-color: #f56c6c; }
.stat-card.info { border-left-color: #909399; }
.stat-num { font-size: 28px; font-weight: 700; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
</style>
