<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="售后状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:130px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="审核通过" value="APPROVED" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="售后类型">
          <el-select v-model="searchForm.afterSaleType" placeholder="全部" clearable style="width:120px">
            <el-option label="仅退款" value="REFUND_ONLY" />
            <el-option label="退货退款" value="RETURN_REFUND" />
            <el-option label="换货" value="EXCHANGE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header><span>售后申请列表</span></template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="afterSaleNo" label="售后单号" width="180" />
        <el-table-column prop="orderNo" label="关联订单" width="180" />
        <el-table-column prop="userId" label="用户ID" width="80" align="center" />
        <el-table-column prop="afterSaleType" label="售后类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.afterSaleType)" size="small">{{ getTypeLabel(row.afterSaleType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="refundAmount" label="退款金额" width="100" align="right">
          <template #default="{ row }">¥{{ row.refundAmount || '0.00' }}</template>
        </el-table-column>
        <el-table-column prop="reason" label="申请原因" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" type="success" link @click="handleAudit(row, true)">通过</el-button>
            <el-button v-if="row.status === 'PENDING'" type="danger" link @click="handleAudit(row, false)">拒绝</el-button>
            <el-button v-if="row.status === 'APPROVED'" type="warning" link @click="handleProcess(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="售后详情" width="700px">
      <template v-if="currentItem">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="售后单号" :span="2">{{ currentItem.afterSaleNo }}</el-descriptions-item>
          <el-descriptions-item label="关联订单">{{ currentItem.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ currentItem.userId }}</el-descriptions-item>
          <el-descriptions-item label="售后类型">
            <el-tag :type="getTypeTag(currentItem.afterSaleType)">{{ getTypeLabel(currentItem.afterSaleType) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentItem.status)">{{ getStatusLabel(currentItem.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="退款金额">¥{{ currentItem.refundAmount || '0.00' }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ formatTime(currentItem.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="申请原因" :span="2">{{ currentItem.reason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="描述说明" :span="2">{{ currentItem.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核备注" :span="2">{{ currentItem.auditRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理结果" :span="2">{{ currentItem.processResult || '-' }}</el-descriptions-item>
        </el-descriptions>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" :title="auditApprove ? '通过审核' : '拒绝申请'" width="480px">
      <el-form :model="auditForm" label-width="90px">
        <el-form-item label="审核备注">
          <el-input v-model="auditForm.auditRemark" type="textarea" :rows="3" :placeholder="auditApprove ? '请填写通过原因（选填）' : '请填写拒绝原因（必填）'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button :type="auditApprove ? 'success' : 'danger'" @click="confirmAudit" :loading="actionLoading">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const actionLoading = ref(false)
const tableData = ref<any[]>([])
const detailVisible = ref(false)
const auditVisible = ref(false)
const auditApprove = ref(true)
const currentItem = ref<any>(null)
const currentId = ref<number>(0)

const searchForm = reactive({ status: '', afterSaleType: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const auditForm = reactive({ auditRemark: '' })

const getStatusType = (s: string) => ({ PENDING: 'warning', APPROVED: 'success', PROCESSING: 'primary', COMPLETED: 'info', REJECTED: 'danger', CANCELLED: '' }[s] || 'info')
const getStatusLabel = (s: string) => ({ PENDING: '待审核', APPROVED: '审核通过', PROCESSING: '处理中', COMPLETED: '已完成', REJECTED: '已拒绝', CANCELLED: '已取消' }[s] || s)
const getTypeTag = (t: string) => ({ REFUND_ONLY: 'warning', RETURN_REFUND: 'danger', EXCHANGE: 'primary' }[t] || '')
const getTypeLabel = (t: string) => ({ REFUND_ONLY: '仅退款', RETURN_REFUND: '退货退款', EXCHANGE: '换货' }[t] || t)
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.status) params.status = searchForm.status
    if (searchForm.afterSaleType) params.afterSaleType = searchForm.afterSaleType
    const res = await axios.get('/api/mall/after-sale/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.status = ''; searchForm.afterSaleType = ''; pagination.current = 1; loadData() }

const handleDetail = async (row: any) => {
  try {
    const res = await axios.get(`/api/mall/after-sale/detail/${row.afterSaleId || row.id}`)
    if (res.data.code === 200) { currentItem.value = res.data.data; detailVisible.value = true }
  } catch { ElMessage.error('查询失败') }
}

const handleAudit = (row: any, approve: boolean) => {
  currentId.value = row.afterSaleId || row.id
  auditApprove.value = approve
  auditForm.auditRemark = ''
  auditVisible.value = true
}

const confirmAudit = async () => {
  if (!auditApprove.value && !auditForm.auditRemark) {
    ElMessage.warning('拒绝时必须填写原因')
    return
  }
  actionLoading.value = true
  try {
    const res = await axios.post('/api/mall/after-sale/audit', {
      afterSaleId: currentId.value,
      approved: auditApprove.value,
      auditRemark: auditForm.auditRemark
    })
    if (res.data.code === 200) { ElMessage.success('审核成功'); auditVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { actionLoading.value = false }
}

const handleProcess = async (row: any) => {
  await ElMessageBox.confirm(`确认处理售后单 ${row.afterSaleNo}？`, '处理确认', { type: 'warning' })
  try {
    const res = await axios.post(`/api/mall/after-sale/process/${row.afterSaleId || row.id}`)
    if (res.data.code === 200) { ElMessage.success('处理成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
