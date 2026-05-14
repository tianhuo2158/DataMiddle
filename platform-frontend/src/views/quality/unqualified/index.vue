<template>
  <div class="page-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">不合格品总数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card warning">
          <div class="stat-value">{{ stats.pending }}</div>
          <div class="stat-label">待处理</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card primary">
          <div class="stat-value">{{ stats.processing }}</div>
          <div class="stat-label">处理中</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card success">
          <div class="stat-value">{{ stats.done }}</div>
          <div class="stat-label">已处理</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="商品ID">
          <el-input v-model="searchForm.productId" placeholder="商品ID" clearable style="width:120px" />
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="searchForm.handlingStatus" placeholder="全部" clearable style="width:120px">
            <el-option label="待处理" :value="0" />
            <el-option label="已处理" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="openCreate">新建记录</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="batchNo" label="批次号" width="140" />
        <el-table-column prop="unqualifiedQty" label="不合格数量" width="110" align="right" />
        <el-table-column prop="unqualifiedReason" label="不合格原因" min-width="160" show-overflow-tooltip />
        <el-table-column prop="handlingMethod" label="处理方式" width="110">
          <template #default="{ row }">{{ methodLabel(row.handlingMethod) }}</template>
        </el-table-column>
        <el-table-column prop="handlingStatus" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.handlingStatus === 1 ? 'success' : 'warning'">
              {{ row.handlingStatus === 1 ? '已处理' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row.id)">详情</el-button>
            <el-button size="small" type="primary" v-if="row.handlingStatus === 0" @click="openHandle(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="loadList"
        />
      </div>
    </el-card>

    <!-- 新建记录 -->
    <el-dialog v-model="createVisible" title="新建不合格品记录" width="560px">
      <el-form :model="createForm" label-width="120px">
        <el-form-item label="商品ID"><el-input v-model="createForm.productId" placeholder="商品ID" /></el-form-item>
        <el-form-item label="批次号"><el-input v-model="createForm.batchNo" placeholder="批次号" /></el-form-item>
        <el-form-item label="仓库ID"><el-input v-model="createForm.warehouseId" placeholder="仓库ID" /></el-form-item>
        <el-form-item label="不合格数量"><el-input-number v-model="createForm.unqualifiedQty" :min="1" style="width:100%" /></el-form-item>
        <el-form-item label="不合格原因"><el-input v-model="createForm.unqualifiedReason" type="textarea" :rows="3" placeholder="描述不合格原因" /></el-form-item>
        <el-form-item label="关联质检单号"><el-input v-model="createForm.inspectionNo" placeholder="关联质检单号（可选）" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>

    <!-- 处理不合格品 -->
    <el-dialog v-model="handleVisible" title="处理不合格品" width="520px">
      <el-form :model="handleForm" label-width="120px">
        <el-form-item label="记录ID"><el-input :value="String(handleForm.unqualifiedId)" disabled /></el-form-item>
        <el-form-item label="处理方式">
          <el-select v-model="handleForm.handlingMethod" style="width:100%">
            <el-option label="返工" :value="1" />
            <el-option label="报废" :value="2" />
            <el-option label="让步接收" :value="3" />
            <el-option label="退货" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理人员ID"><el-input v-model="handleForm.handlerId" placeholder="处理人员ID" /></el-form-item>
        <el-form-item label="处理人员姓名"><el-input v-model="handleForm.handlerName" placeholder="处理人员姓名" /></el-form-item>
        <el-form-item label="处理结果说明"><el-input v-model="handleForm.handlingResult" type="textarea" :rows="3" placeholder="描述处理结果" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle" :loading="submitting">确认处理</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog v-model="detailVisible" title="不合格品详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="detail.handlingStatus === 1 ? 'success' : 'warning'">{{ detail.handlingStatus === 1 ? '已处理' : '待处理' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商品ID">{{ detail.productId }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detail.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库ID">{{ detail.warehouseId }}</el-descriptions-item>
        <el-descriptions-item label="不合格数量">{{ detail.unqualifiedQty }}</el-descriptions-item>
        <el-descriptions-item label="不合格原因" :span="2">{{ detail.unqualifiedReason }}</el-descriptions-item>
        <el-descriptions-item label="处理方式">{{ methodLabel(detail.handlingMethod) }}</el-descriptions-item>
        <el-descriptions-item label="处理人员">{{ detail.handlerName }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ detail.handlingResult }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ detail.handleTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const BASE = '/api/quality/unqualified'

const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchForm = reactive({ productId: '', handlingStatus: null as number | null })

const createVisible = ref(false)
const handleVisible = ref(false)
const detailVisible = ref(false)

const createForm = reactive({ productId: '', batchNo: '', warehouseId: '', unqualifiedQty: 1, unqualifiedReason: '', inspectionNo: '' })
const handleForm = reactive({ unqualifiedId: 0, handlingMethod: 1, handlerId: '', handlerName: '', handlingResult: '' })
const detail = ref<any>({})

const stats = computed(() => {
  const all = list.value
  return {
    total: total.value,
    pending: all.filter(i => i.handlingStatus === 0).length,
    processing: 0,
    done: all.filter(i => i.handlingStatus === 1).length
  }
})

const methodLabel = (m: number) => ['', '返工', '报废', '让步接收', '退货'][m] || '-'

async function loadList() {
  loading.value = true
  try {
    const params: any = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (searchForm.productId) params.productId = Number(searchForm.productId)
    if (searchForm.handlingStatus !== null) params.handlingStatus = searchForm.handlingStatus
    const res = await axios.get(`${BASE}/page`, { params })
    const data = res.data?.data
    list.value = data?.records || data?.list || []
    total.value = data?.total || 0
  } catch { ElMessage.error('加载失败') } finally { loading.value = false }
}

function resetSearch() { searchForm.productId = ''; searchForm.handlingStatus = null; pageNum.value = 1; loadList() }

function openCreate() {
  Object.assign(createForm, { productId: '', batchNo: '', warehouseId: '', unqualifiedQty: 1, unqualifiedReason: '', inspectionNo: '' })
  createVisible.value = true
}

async function submitCreate() {
  if (!createForm.productId || !createForm.unqualifiedReason) return ElMessage.warning('请填写商品ID和不合格原因')
  submitting.value = true
  try {
    await axios.post(`${BASE}/create`, { ...createForm, productId: Number(createForm.productId), warehouseId: Number(createForm.warehouseId) })
    ElMessage.success('记录创建成功')
    createVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '创建失败') } finally { submitting.value = false }
}

function openHandle(row: any) {
  Object.assign(handleForm, { unqualifiedId: row.id, handlingMethod: 1, handlerId: '', handlerName: '', handlingResult: '' })
  handleVisible.value = true
}

async function submitHandle() {
  if (!handleForm.handlerName || !handleForm.handlingResult) return ElMessage.warning('请填写处理人员和处理结果')
  submitting.value = true
  try {
    await axios.post(`${BASE}/handle/${handleForm.unqualifiedId}`, null, {
      params: { handlingMethod: handleForm.handlingMethod, handlerId: Number(handleForm.handlerId), handlerName: handleForm.handlerName, handlingResult: handleForm.handlingResult }
    })
    ElMessage.success('处理完成')
    handleVisible.value = false
    loadList()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '操作失败') } finally { submitting.value = false }
}

async function viewDetail(id: number) {
  try {
    const res = await axios.get(`${BASE}/${id}`)
    detail.value = res.data?.data || {}
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 16px; }
.stats-row { margin-bottom: 16px; }
.stat-card { text-align: center; padding: 8px 0; }
.stat-card.warning .stat-value { color: #e6a23c; }
.stat-card.primary .stat-value { color: #409eff; }
.stat-card.success .stat-value { color: #67c23a; }
.stat-value { font-size: 28px; font-weight: bold; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.search-card { margin-bottom: 16px; }
.pagination { margin-top: 16px; text-align: right; }
</style>
