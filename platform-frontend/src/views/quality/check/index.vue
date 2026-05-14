<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="仓库ID">
          <el-input v-model="searchForm.warehouseId" placeholder="仓库ID" clearable style="width:110px" />
        </el-form-item>
        <el-form-item label="质检类型">
          <el-select v-model="searchForm.checkType" placeholder="全部" clearable style="width:130px">
            <el-option label="采购入库质检" :value="1" />
            <el-option label="生产完工质检" :value="2" />
            <el-option label="退货质检" :value="3" />
            <el-option label="在库抽检" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:120px">
            <el-option label="待质检" :value="1" />
            <el-option label="质检中" :value="2" />
            <el-option label="待审核" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="openCreate">新建质检单</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="checkNo" label="质检单号" width="180" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="checkType" label="质检类型" width="120">
          <template #default="{ row }">{{ checkTypeLabel(row.checkType) }}</template>
        </el-table-column>
        <el-table-column prop="sampleQty" label="抽样数量" width="100" align="right" />
        <el-table-column prop="qualifiedQty" label="合格数量" width="100" align="right" />
        <el-table-column prop="qualifiedRate" label="合格率" width="90" align="right">
          <template #default="{ row }">
            <span v-if="row.qualifiedRate != null">{{ (row.qualifiedRate * 100).toFixed(1) }}%</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row.checkNo)">详情</el-button>
            <el-button size="small" type="primary" v-if="row.status === 1" @click="doStart(row.checkNo)">开始质检</el-button>
            <el-button size="small" type="warning" v-if="row.status === 2" @click="openInputResult(row)">录入结果</el-button>
            <el-button size="small" type="success" v-if="row.status === 2" @click="doFinish(row.checkNo)">完成质检</el-button>
            <el-button size="small" type="info" v-if="row.status === 3" @click="openAudit(row)">审核</el-button>
            <el-button size="small" type="danger" v-if="[1,2].includes(row.status)" @click="openCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新建质检单 -->
    <el-dialog v-model="createVisible" title="新建质检单" width="560px">
      <el-form :model="createForm" label-width="110px">
        <el-form-item label="商品ID"><el-input v-model="createForm.productId" placeholder="商品ID" /></el-form-item>
        <el-form-item label="批次号"><el-input v-model="createForm.batchNo" placeholder="批次号" /></el-form-item>
        <el-form-item label="仓库ID"><el-input v-model="createForm.warehouseId" placeholder="仓库ID" /></el-form-item>
        <el-form-item label="质检类型">
          <el-select v-model="createForm.checkType" style="width:100%">
            <el-option label="采购入库质检" :value="1" />
            <el-option label="生产完工质检" :value="2" />
            <el-option label="退货质检" :value="3" />
            <el-option label="在库抽检" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="抽样数量"><el-input-number v-model="createForm.sampleQty" :min="1" style="width:100%" /></el-form-item>
        <el-form-item label="质检标准"><el-input v-model="createForm.checkStandard" type="textarea" :rows="2" placeholder="质检标准说明" /></el-form-item>
        <el-form-item label="质检员"><el-input v-model="createForm.inspector" placeholder="质检员姓名" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>

    <!-- 录入质检结果 -->
    <el-dialog v-model="resultVisible" title="录入质检结果" width="500px">
      <el-form :model="resultForm" label-width="110px">
        <el-form-item label="质检单号"><el-input :value="resultForm.checkNo" disabled /></el-form-item>
        <el-form-item label="合格数量"><el-input-number v-model="resultForm.qualifiedQty" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="不合格数量"><el-input-number v-model="resultForm.unqualifiedQty" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="质检备注"><el-input v-model="resultForm.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resultVisible = false">取消</el-button>
        <el-button type="primary" @click="submitResult" :loading="submitting">提交结果</el-button>
      </template>
    </el-dialog>

    <!-- 审核 -->
    <el-dialog v-model="auditVisible" title="审核质检单" width="480px">
      <el-form :model="auditForm" label-width="110px">
        <el-form-item label="质检单号"><el-input :value="auditForm.checkNo" disabled /></el-form-item>
        <el-form-item label="审核人员"><el-input v-model="auditForm.auditPerson" placeholder="审核人员" /></el-form-item>
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.pass">
            <el-radio :label="true">通过</el-radio>
            <el-radio :label="false">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="驳回原因" v-if="!auditForm.pass">
          <el-input v-model="auditForm.reason" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit" :loading="submitting">提交审核</el-button>
      </template>
    </el-dialog>

    <!-- 取消 -->
    <el-dialog v-model="cancelVisible" title="取消质检单" width="420px">
      <el-form :model="cancelForm" label-width="100px">
        <el-form-item label="质检单号"><el-input :value="cancelForm.checkNo" disabled /></el-form-item>
        <el-form-item label="取消原因"><el-input v-model="cancelForm.reason" type="textarea" :rows="3" placeholder="请填写取消原因" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelVisible = false">取消</el-button>
        <el-button type="danger" @click="submitCancel" :loading="submitting">确认取消</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog v-model="detailVisible" title="质检单详情" width="620px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="质检单号">{{ detail.checkNo }}</el-descriptions-item>
        <el-descriptions-item label="状态"><el-tag :type="statusTagType(detail.status)">{{ statusLabel(detail.status) }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="商品ID">{{ detail.productId }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detail.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="质检类型">{{ checkTypeLabel(detail.checkType) }}</el-descriptions-item>
        <el-descriptions-item label="抽样数量">{{ detail.sampleQty }}</el-descriptions-item>
        <el-descriptions-item label="合格数量">{{ detail.qualifiedQty }}</el-descriptions-item>
        <el-descriptions-item label="不合格数量">{{ detail.unqualifiedQty }}</el-descriptions-item>
        <el-descriptions-item label="合格率">{{ detail.qualifiedRate != null ? (detail.qualifiedRate * 100).toFixed(1) + '%' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="质检员">{{ detail.inspector }}</el-descriptions-item>
        <el-descriptions-item label="质检标准" :span="2">{{ detail.checkStandard }}</el-descriptions-item>
        <el-descriptions-item label="审核人员">{{ detail.auditPerson }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const BASE = '/api/quality/check'

const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const searchForm = reactive({ warehouseId: '', checkType: null as number | null, status: null as number | null })

const createVisible = ref(false)
const resultVisible = ref(false)
const auditVisible = ref(false)
const cancelVisible = ref(false)
const detailVisible = ref(false)

const createForm = reactive({ productId: '', batchNo: '', warehouseId: '', checkType: 1, sampleQty: 10, checkStandard: '', inspector: '' })
const resultForm = reactive({ checkNo: '', qualifiedQty: 0, unqualifiedQty: 0, remark: '' })
const auditForm = reactive({ checkNo: '', auditPerson: '', pass: true, reason: '' })
const cancelForm = reactive({ checkNo: '', reason: '' })
const detail = ref<any>({})

const statusLabel = (s: number) => ['', '待质检', '质检中', '待审核', '已完成', '已取消'][s] || '未知'
const statusTagType = (s: number) => ['', 'warning', 'primary', 'info', 'success', 'danger'][s] || ''
const checkTypeLabel = (t: number) => ['', '采购入库质检', '生产完工质检', '退货质检', '在库抽检'][t] || '-'

async function loadList() {
  loading.value = true
  try {
    const params: any = {}
    if (searchForm.warehouseId) params.warehouseId = searchForm.warehouseId
    if (searchForm.checkType !== null) params.checkType = searchForm.checkType
    if (searchForm.status !== null) params.status = searchForm.status
    const res = await axios.get(`${BASE}/list`, { params })
    list.value = res.data?.data || []
  } catch { ElMessage.error('加载失败') } finally { loading.value = false }
}

function resetSearch() { searchForm.warehouseId = ''; searchForm.checkType = null; searchForm.status = null; loadList() }

function openCreate() {
  Object.assign(createForm, { productId: '', batchNo: '', warehouseId: '', checkType: 1, sampleQty: 10, checkStandard: '', inspector: '' })
  createVisible.value = true
}

async function submitCreate() {
  if (!createForm.productId) return ElMessage.warning('请填写商品ID')
  submitting.value = true
  try {
    await axios.post(`${BASE}/create`, { ...createForm, productId: Number(createForm.productId), warehouseId: Number(createForm.warehouseId) })
    ElMessage.success('质检单创建成功')
    createVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '创建失败') } finally { submitting.value = false }
}

async function doStart(checkNo: string) {
  try {
    await axios.post(`${BASE}/start`, null, { params: { checkNo } })
    ElMessage.success('质检已开始')
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

function openInputResult(row: any) { Object.assign(resultForm, { checkNo: row.checkNo, qualifiedQty: 0, unqualifiedQty: 0, remark: '' }); resultVisible.value = true }
async function submitResult() {
  submitting.value = true
  try {
    const inputs = [{ checkNo: resultForm.checkNo, qualifiedQty: resultForm.qualifiedQty, unqualifiedQty: resultForm.unqualifiedQty, remark: resultForm.remark }]
    await axios.post(`${BASE}/input-result`, inputs)
    ElMessage.success('结果录入成功')
    resultVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') } finally { submitting.value = false }
}

async function doFinish(checkNo: string) {
  try {
    await axios.post(`${BASE}/finish`, null, { params: { checkNo } })
    ElMessage.success('质检已完成')
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

function openAudit(row: any) { Object.assign(auditForm, { checkNo: row.checkNo, auditPerson: '', pass: true, reason: '' }); auditVisible.value = true }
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

function openCancel(row: any) { Object.assign(cancelForm, { checkNo: row.checkNo, reason: '' }); cancelVisible.value = true }
async function submitCancel() {
  if (!cancelForm.reason) return ElMessage.warning('请填写取消原因')
  submitting.value = true
  try {
    await axios.post(`${BASE}/cancel`, null, { params: cancelForm })
    ElMessage.success('质检单已取消')
    cancelVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') } finally { submitting.value = false }
}

async function viewDetail(checkNo: string) {
  try {
    const res = await axios.get(`${BASE}/detail`, { params: { checkNo } })
    detail.value = res.data?.data || {}
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 16px; }
.search-card { margin-bottom: 16px; }
</style>
