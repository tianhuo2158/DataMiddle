<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>采购入库单</span>
          <div>
            <el-button @click="loadStats" :icon="DataAnalysis">统计分析</el-button>
            <el-button type="primary" :icon="Plus" @click="openCreate">手动创建</el-button>
          </div>
        </div>
      </template>

      <!-- 统计卡片 -->
      <el-row :gutter="16" style="margin-bottom:16px" v-if="stats">
        <el-col :span="6"><el-card shadow="never" class="stat-card"><div class="stat-num">{{ stats.totalCount || 0 }}</div><div class="stat-label">入库单总数</div></el-card></el-col>
        <el-col :span="6"><el-card shadow="never" class="stat-card warning"><div class="stat-num">{{ stats.pendingCount || 0 }}</div><div class="stat-label">待审核</div></el-card></el-col>
        <el-col :span="6"><el-card shadow="never" class="stat-card success"><div class="stat-num">{{ stats.executedCount || 0 }}</div><div class="stat-label">已入库</div></el-card></el-col>
        <el-col :span="6"><el-card shadow="never" class="stat-card info"><div class="stat-num">{{ stats.totalQty || 0 }}</div><div class="stat-label">入库总数量</div></el-card></el-col>
      </el-row>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width:140px">
            <el-option label="待审核" :value="0" />
            <el-option label="已审核" :value="1" />
            <el-option label="已入库" :value="2" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="inboundNo" label="入库单号" width="180" />
        <el-table-column prop="receiptNo" label="收货单号" width="180" />
        <el-table-column prop="supplierName" label="供应商" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="入库仓库" width="120" />
        <el-table-column prop="totalQty" label="入库数量" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="inboundStatusType(row.status)">{{ inboundStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="doApprove(row)" v-if="row.status === 0">审核</el-button>
            <el-button type="primary" link @click="doExecute(row)" v-if="row.status === 1">执行入库</el-button>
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

    <!-- 手动创建对话框 -->
    <el-dialog v-model="dialogVisible" title="手动创建入库单" width="560px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="供应商ID" prop="supplierId">
          <el-input-number v-model="form.supplierId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="仓库ID" prop="warehouseId">
          <el-input-number v-model="form.warehouseId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="入库类型">
          <el-select v-model="form.inboundType" style="width:100%">
            <el-option label="采购入库" value="PURCHASE" />
            <el-option label="退货入库" value="RETURN" />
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

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="入库单详情" size="560px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="入库单号">{{ detail.inboundNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="inboundStatusType(detail.status)">{{ inboundStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="入库仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="入库类型">{{ detail.inboundType }}</el-descriptions-item>
        <el-descriptions-item label="入库数量">{{ detail.totalQty }}</el-descriptions-item>
        <el-descriptions-item label="入库时间">{{ detail.inboundTime }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, DataAnalysis } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/purchase/inbound'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ status: undefined as any, pageNum: 1, pageSize: 10 })
const stats = ref<any>(null)
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive<any>({ supplierId: undefined, warehouseId: undefined, inboundType: 'PURCHASE', remark: '' })
const rules = { supplierId: [{ required: true, message: '请输入供应商ID' }], warehouseId: [{ required: true, message: '请输入仓库ID' }] }
const detailVisible = ref(false)
const detail = ref<any>(null)

const inboundStatusLabel = (s: number) => ({ 0: '待审核', 1: '已审核', 2: '已入库', 9: '已取消' }[s] || '未知')
const inboundStatusType = (s: number) => ({ 0: 'warning', 1: 'primary', 2: 'success', 9: '' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/list`, { params: { status: query.status ?? undefined, pageNum: query.pageNum, pageSize: query.pageSize } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

async function loadStats() {
  try {
    const { data } = await axios.get(`${BASE}/stats`)
    stats.value = data.data
  } catch { ElMessage.error('获取统计失败') }
}

function resetQuery() { query.status = undefined; query.pageNum = 1; loadList() }
function openCreate() { Object.assign(form, { supplierId: undefined, warehouseId: undefined, inboundType: 'PURCHASE', remark: '' }); dialogVisible.value = true }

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

async function doApprove(row: any) {
  await ElMessageBox.confirm('确认审核通过该入库单？', '提示', { type: 'warning' })
  try { await axios.post(`${BASE}/${row.id}/approve`); ElMessage.success('审核成功'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doExecute(row: any) {
  await ElMessageBox.confirm('确认执行入库操作？入库后不可撤销。', '提示', { type: 'warning' })
  try { await axios.post(`${BASE}/${row.id}/execute`); ElMessage.success('入库成功'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doCancel(row: any) {
  await ElMessageBox.confirm('确认取消该入库单？', '提示', { type: 'warning' })
  try { await axios.post(`${BASE}/${row.id}/cancel`); ElMessage.success('已取消'); loadList() } catch { ElMessage.error('操作失败') }
}

onMounted(() => { loadList(); loadStats() })
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
.stat-card { text-align: center; border-left: 4px solid #409eff; }
.stat-card.warning { border-left-color: #e6a23c; }
.stat-card.success { border-left-color: #67c23a; }
.stat-card.info { border-left-color: #909399; }
.stat-num { font-size: 28px; font-weight: 700; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
</style>
