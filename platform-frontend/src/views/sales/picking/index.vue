<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>拣货单管理</span>
          <div>
            <el-button type="primary" :icon="Plus" @click="openBatchGenerate">批量生成</el-button>
          </div>
        </div>
      </template>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="拣货单号">
          <el-input v-model="query.pickingNo" clearable placeholder="请输入拣货单号" style="width:180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width:130px">
            <el-option label="待拣货" :value="0" />
            <el-option label="拣货中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="pickingNo" label="拣货单号" width="180" />
        <el-table-column prop="orderNo" label="销售单号" width="180" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="totalItems" label="商品种数" width="100" />
        <el-table-column prop="totalQty" label="拣货总数量" width="110" />
        <el-table-column prop="picker" label="拣货员" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="pickingStatusType(row.status)">{{ pickingStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="doStart(row)" v-if="row.status === 0">开始拣货</el-button>
            <el-button type="primary" link @click="doComplete(row)" v-if="row.status === 1">完成拣货</el-button>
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

    <!-- 批量生成对话框 -->
    <el-dialog v-model="batchVisible" title="批量生成拣货单" width="480px">
      <el-form label-width="90px">
        <el-form-item label="订单ID列表">
          <el-input v-model="batchOrderIds" type="textarea" :rows="4" placeholder="每行输入一个订单ID，例如：&#10;1&#10;2&#10;3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBatchGenerate" :loading="submitting">批量生成</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="拣货单详情" size="540px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="拣货单号">{{ detail.pickingNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="pickingStatusType(detail.status)">{{ pickingStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="销售单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="拣货员">{{ detail.picker }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detail?.items?.length" style="margin-top:16px">
        <div style="font-weight:600;margin-bottom:8px">拣货明细</div>
        <el-table :data="detail.items" border size="small">
          <el-table-column prop="productCode" label="商品编码" width="130" />
          <el-table-column prop="productName" label="商品名称" show-overflow-tooltip />
          <el-table-column prop="location" label="货位" width="100" />
          <el-table-column prop="requireQty" label="应拣数量" width="80" />
          <el-table-column prop="actualQty" label="实拣数量" width="80" />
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

const BASE = '/sales/picking'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ pickingNo: '', status: undefined as any, current: 1, size: 10 })
const batchVisible = ref(false)
const batchOrderIds = ref('')
const detailVisible = ref(false)
const detail = ref<any>(null)

const pickingStatusLabel = (s: number) => ({ 0: '待拣货', 1: '拣货中', 2: '已完成', 9: '已取消' }[s] || '未知')
const pickingStatusType = (s: number) => ({ 0: 'info', 1: 'warning', 2: 'success', 9: '' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/page`, { params: { current: query.current, size: query.size, status: query.status ?? undefined, pickingNo: query.pickingNo || undefined } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function resetQuery() { query.pickingNo = ''; query.status = undefined; query.current = 1; loadList() }
function openBatchGenerate() { batchOrderIds.value = ''; batchVisible.value = true }

async function submitBatchGenerate() {
  const ids = batchOrderIds.value.split('\n').map(s => s.trim()).filter(Boolean).map(Number).filter(Boolean)
  if (!ids.length) { ElMessage.warning('请输入至少一个订单ID'); return }
  submitting.value = true
  try {
    const { data } = await axios.post(`${BASE}/batch-generate`, ids)
    ElMessage.success(`批量生成成功，共 ${data.data} 个拣货单`)
    batchVisible.value = false
    loadList()
  } catch { ElMessage.error('批量生成失败') } finally { submitting.value = false }
}

async function viewDetail(row: any) {
  try {
    const { data } = await axios.get(`${BASE}/${row.id}`)
    detail.value = data.data
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

async function doStart(row: any) {
  try { await axios.post(`${BASE}/start/${row.id}`); ElMessage.success('已开始拣货'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doComplete(row: any) {
  await ElMessageBox.confirm('确认完成拣货？完成后订单将进入待出库状态。', '提示', { type: 'warning' })
  try { await axios.post(`${BASE}/complete/${row.id}`); ElMessage.success('拣货完成'); loadList() } catch { ElMessage.error('操作失败') }
}

async function doCancel(row: any) {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消拣货', { confirmButtonText: '确定', cancelButtonText: '取消' })
  try { await axios.post(`${BASE}/cancel/${row.id}`, null, { params: { reason } }); ElMessage.success('已取消'); loadList() } catch { ElMessage.error('操作失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
