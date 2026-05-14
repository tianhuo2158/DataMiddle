<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="仓库ID">
          <el-input v-model="searchForm.warehouseId" placeholder="仓库ID" clearable style="width:120px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:130px">
            <el-option label="待决策" :value="1" />
            <el-option label="待处理" :value="2" />
            <el-option label="处理中" :value="3" />
            <el-option label="待审核" :value="4" />
            <el-option label="已完成" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="openCreate">新建不合格品单</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="ncNo" label="不合格品单号" width="180" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="batchNo" label="批次号" width="140" />
        <el-table-column prop="quantity" label="不合格数量" width="110" align="right" />
        <el-table-column prop="ncReason" label="不合格原因" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row.ncNo)">详情</el-button>
            <el-button size="small" type="warning" v-if="row.status === 1" @click="openDecision(row)">决策</el-button>
            <el-button size="small" type="primary" v-if="row.status === 2" @click="openExecute(row)">执行处理</el-button>
            <el-button size="small" type="success" v-if="row.status === 4" @click="openAudit(row)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新建不合格品单 -->
    <el-dialog v-model="createVisible" title="新建不合格品单" width="560px">
      <el-form :model="createForm" label-width="110px">
        <el-form-item label="商品ID"><el-input v-model="createForm.productId" placeholder="商品ID" /></el-form-item>
        <el-form-item label="批次号"><el-input v-model="createForm.batchNo" placeholder="批次号" /></el-form-item>
        <el-form-item label="仓库ID"><el-input v-model="createForm.warehouseId" placeholder="仓库ID" /></el-form-item>
        <el-form-item label="不合格数量"><el-input-number v-model="createForm.quantity" :min="1" style="width:100%" /></el-form-item>
        <el-form-item label="不合格原因"><el-input v-model="createForm.ncReason" type="textarea" :rows="3" placeholder="描述不合格原因" /></el-form-item>
        <el-form-item label="发现人员"><el-input v-model="createForm.discoverer" placeholder="发现人员姓名" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>

    <!-- 处理决策 -->
    <el-dialog v-model="decisionVisible" title="处理决策" width="480px">
      <el-form :model="decisionForm" label-width="110px">
        <el-form-item label="不合格品单号"><el-input :value="decisionForm.ncNo" disabled /></el-form-item>
        <el-form-item label="处理决策">
          <el-select v-model="decisionForm.handleDecision" style="width:100%">
            <el-option label="退货" :value="1" />
            <el-option label="返工" :value="2" />
            <el-option label="报废" :value="3" />
            <el-option label="降价处理" :value="4" />
            <el-option label="让步接收" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理负责人"><el-input v-model="decisionForm.handlePerson" placeholder="负责人姓名" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="decisionVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDecision" :loading="submitting">确认决策</el-button>
      </template>
    </el-dialog>

    <!-- 执行处理 -->
    <el-dialog v-model="executeVisible" title="执行处理" width="480px">
      <el-form :model="executeForm" label-width="110px">
        <el-form-item label="不合格品单号"><el-input :value="executeForm.ncNo" disabled /></el-form-item>
        <el-form-item label="处理结果"><el-input v-model="executeForm.handleResult" type="textarea" :rows="3" placeholder="描述处理结果" /></el-form-item>
        <el-form-item label="处理费用"><el-input-number v-model="executeForm.handleCost" :min="0" :precision="2" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="executeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExecute" :loading="submitting">提交处理</el-button>
      </template>
    </el-dialog>

    <!-- 审核 -->
    <el-dialog v-model="auditVisible" title="审核不合格品单" width="480px">
      <el-form :model="auditForm" label-width="110px">
        <el-form-item label="不合格品单号"><el-input :value="auditForm.ncNo" disabled /></el-form-item>
        <el-form-item label="审核人员"><el-input v-model="auditForm.auditPerson" placeholder="审核人员姓名" /></el-form-item>
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.pass">
            <el-radio :label="true">通过</el-radio>
            <el-radio :label="false">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="驳回原因" v-if="!auditForm.pass">
          <el-input v-model="auditForm.reason" type="textarea" :rows="2" placeholder="驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit" :loading="submitting">提交审核</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog v-model="detailVisible" title="不合格品单详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="单号">{{ detail.ncNo }}</el-descriptions-item>
        <el-descriptions-item label="状态"><el-tag :type="statusTagType(detail.status)">{{ statusLabel(detail.status) }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="商品ID">{{ detail.productId }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detail.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="不合格数量">{{ detail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="仓库ID">{{ detail.warehouseId }}</el-descriptions-item>
        <el-descriptions-item label="不合格原因" :span="2">{{ detail.ncReason }}</el-descriptions-item>
        <el-descriptions-item label="处理决策">{{ decisionLabel(detail.handleDecision) }}</el-descriptions-item>
        <el-descriptions-item label="处理负责人">{{ detail.handlePerson }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ detail.handleResult }}</el-descriptions-item>
        <el-descriptions-item label="处理费用">{{ detail.handleCost }}</el-descriptions-item>
        <el-descriptions-item label="审核人员">{{ detail.auditPerson }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const BASE = '/api/quality/nonconforming'

const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const searchForm = reactive({ warehouseId: '', status: null as number | null })

const createVisible = ref(false)
const decisionVisible = ref(false)
const executeVisible = ref(false)
const auditVisible = ref(false)
const detailVisible = ref(false)

const createForm = reactive({ productId: '', batchNo: '', warehouseId: '', quantity: 1, ncReason: '', discoverer: '' })
const decisionForm = reactive({ ncNo: '', handleDecision: 1, handlePerson: '' })
const executeForm = reactive({ ncNo: '', handleResult: '', handleCost: 0 })
const auditForm = reactive({ ncNo: '', auditPerson: '', pass: true, reason: '' })
const detail = ref<any>({})

const statusLabel = (s: number) => ['', '待决策', '待处理', '处理中', '待审核', '已完成'][s] || '未知'
const statusTagType = (s: number) => ['', 'warning', 'primary', '', 'info', 'success'][s] || ''
const decisionLabel = (d: number) => ['', '退货', '返工', '报废', '降价处理', '让步接收'][d] || '-'

async function loadList() {
  loading.value = true
  try {
    const params: any = {}
    if (searchForm.warehouseId) params.warehouseId = searchForm.warehouseId
    if (searchForm.status !== null) params.status = searchForm.status
    const res = await axios.get(`${BASE}/list`, { params })
    list.value = res.data?.data || []
  } catch { ElMessage.error('加载失败') } finally { loading.value = false }
}

function resetSearch() { searchForm.warehouseId = ''; searchForm.status = null; loadList() }

function openCreate() {
  Object.assign(createForm, { productId: '', batchNo: '', warehouseId: '', quantity: 1, ncReason: '', discoverer: '' })
  createVisible.value = true
}

async function submitCreate() {
  if (!createForm.productId || !createForm.ncReason) return ElMessage.warning('请填写商品ID和不合格原因')
  submitting.value = true
  try {
    await axios.post(`${BASE}/create`, { ...createForm, productId: Number(createForm.productId), warehouseId: Number(createForm.warehouseId) })
    ElMessage.success('创建成功')
    createVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '创建失败') } finally { submitting.value = false }
}

function openDecision(row: any) { Object.assign(decisionForm, { ncNo: row.ncNo, handleDecision: 1, handlePerson: '' }); decisionVisible.value = true }
async function submitDecision() {
  if (!decisionForm.handlePerson) return ElMessage.warning('请填写处理负责人')
  submitting.value = true
  try {
    await axios.post(`${BASE}/make-decision`, null, { params: decisionForm })
    ElMessage.success('决策提交成功')
    decisionVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') } finally { submitting.value = false }
}

function openExecute(row: any) { Object.assign(executeForm, { ncNo: row.ncNo, handleResult: '', handleCost: 0 }); executeVisible.value = true }
async function submitExecute() {
  if (!executeForm.handleResult) return ElMessage.warning('请填写处理结果')
  submitting.value = true
  try {
    await axios.post(`${BASE}/execute-handle`, null, { params: executeForm })
    ElMessage.success('处理提交成功')
    executeVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') } finally { submitting.value = false }
}

function openAudit(row: any) { Object.assign(auditForm, { ncNo: row.ncNo, auditPerson: '', pass: true, reason: '' }); auditVisible.value = true }
async function submitAudit() {
  if (!auditForm.auditPerson) return ElMessage.warning('请填写审核人员')
  submitting.value = true
  try {
    await axios.post(`${BASE}/audit`, null, { params: auditForm })
    ElMessage.success('审核完成')
    auditVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') } finally { submitting.value = false }
}

async function viewDetail(ncNo: string) {
  try {
    const res = await axios.get(`${BASE}/detail`, { params: { ncNo } })
    detail.value = res.data?.data || {}
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 16px; }
.search-card { margin-bottom: 16px; }
.table-card {}
</style>
