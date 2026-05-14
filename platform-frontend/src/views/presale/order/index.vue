<template>
  <div class="presale-order-container">

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="活动ID">
          <el-input-number v-model="searchForm.activityId" :min="0" :controls="false"
            placeholder="输入活动ID" style="width: 130px" />
        </el-form-item>
        <el-form-item label="会员ID">
          <el-input-number v-model="searchForm.userId" :min="0" :controls="false"
            placeholder="输入会员ID" style="width: 130px" />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 170px">
            <el-option label="定金已付" value="DEPOSIT_PAID" />
            <el-option label="待付尾款" value="BALANCE_PENDING" />
            <el-option label="尾款已付" value="BALANCE_PAID" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="退款审核中" value="REFUND_PENDING" />
            <el-option label="退款完成" value="REFUND_DONE" />
            <el-option label="退款拒绝" value="REFUND_REJECTED" />
            <el-option label="用户取消" value="USER_CANCELLED" />
            <el-option label="超时取消" value="TIMEOUT_CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon> 重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <div v-if="stats" class="stats-row">
      <el-card class="stat-card" shadow="never">
        <div class="stat-label">订单总数</div>
        <div class="stat-value">{{ stats.totalOrders }}</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-label">已完成</div>
        <div class="stat-value success">{{ stats.completedCount || 0 }}</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-label">退款审核中</div>
        <div class="stat-value warning">{{ stats.refundPendingCount || 0 }}</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-label">已收定金</div>
        <div class="stat-value amount">¥{{ stats.totalDepositCollected }}</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-label">已收尾款</div>
        <div class="stat-value amount">¥{{ stats.totalBalanceCollected }}</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-label">总收入</div>
        <div class="stat-value primary">¥{{ stats.totalRevenue }}</div>
      </el-card>
    </div>

    <!-- 批量操作栏 -->
    <el-card class="action-bar" shadow="never" v-if="searchForm.activityId">
      <el-space>
        <span class="bar-tip">活动 #{{ searchForm.activityId }}  共 {{ pagination.total }} 个订单</span>
        <el-button type="primary" :loading="batchShipping" @click="handleBatchShip">
          <el-icon><Van /></el-icon> 批量发货
        </el-button>
        <el-button @click="loadStats">
          <el-icon><DataAnalysis /></el-icon> 刷新统计
        </el-button>
      </el-space>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe row-key="id">
        <el-table-column prop="presaleOrderNo" label="预售订单号" width="190" show-overflow-tooltip />
        <el-table-column prop="presaleActivityId" label="活动ID" width="80" align="center" />
        <el-table-column prop="userId" label="会员ID" width="80" align="center" />
        <el-table-column prop="productName" label="商品" width="130" show-overflow-tooltip />
        <el-table-column prop="quantity" label="数量" width="65" align="center" />
        <el-table-column prop="totalAmount" label="总金额" width="105" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="130" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small" effect="plain">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="165" align="center" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <!-- 支付尾款 -->
            <el-button v-if="row.status === 'DEPOSIT_PAID' || row.status === 'BALANCE_PENDING'"
              size="small" type="success" @click="handlePayBalance(row)">支付尾款</el-button>
            <!-- 单品发货 -->
            <el-button v-if="row.status === 'BALANCE_PAID'"
              size="small" type="primary" @click="handleShip(row)">发货</el-button>
            <!-- 确认收货 -->
            <el-button v-if="row.status === 'SHIPPED'"
              size="small" type="success" @click="handleConfirmReceipt(row)">确认收货</el-button>
            <!-- 申请退款 -->
            <el-button v-if="['BALANCE_PAID','SHIPPED','REFUND_REJECTED'].includes(row.status)"
              size="small" type="warning" @click="handleApplyRefund(row)">申请退款</el-button>
            <!-- 退款审核 -->
            <template v-if="row.status === 'REFUND_PENDING'">
              <el-button size="small" type="success" @click="handleApproveRefund(row)">批准退款</el-button>
              <el-button size="small" type="danger" @click="handleRejectRefund(row)">拒绝退款</el-button>
            </template>
            <!-- 取消 -->
            <el-button v-if="['DEPOSIT_PAID','BALANCE_PENDING'].includes(row.status)"
              size="small" type="danger" @click="handleCancel(row)">取消</el-button>
            <!-- 查看日志 -->
            <el-button size="small" link type="info" @click="handleViewLogs(row)">日志</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 状态日志抽屉 -->
    <el-drawer v-model="logDrawer.visible" :title="`订单状态日志 — ${logDrawer.orderNo}`"
      size="520px" direction="rtl">
      <div v-if="logDrawer.loading" class="log-loading">
        <el-skeleton :rows="6" animated />
      </div>
      <el-timeline v-else>
        <el-timeline-item
          v-for="log in logDrawer.logs"
          :key="log.id"
          :timestamp="log.createTime"
          placement="top"
          :type="timelineType(log.toStatus)"
          :color="timelineColor(log.toStatus)"
        >
          <el-card shadow="never" class="log-card">
            <div class="log-action">
              <el-tag size="small" type="info">{{ actionLabel(log.action) }}</el-tag>
              <el-tag size="small" :type="statusTagType(log.toStatus)">{{ statusLabel(log.toStatus) }}</el-tag>
            </div>
            <div class="log-from">
              <span class="log-from-text">{{ statusLabel(log.fromStatus) }}</span>
              <el-icon class="arrow-icon"><ArrowRight /></el-icon>
              <span class="log-to-text">{{ statusLabel(log.toStatus) }}</span>
            </div>
            <div v-if="log.remark" class="log-remark">{{ log.remark }}</div>
            <div class="log-operator">
              <span class="op-badge" :class="log.operatorType?.toLowerCase()">{{ log.operatorType }}</span>
              <span class="op-id">ID: {{ log.operatorId }}</span>
            </div>
          </el-card>
        </el-timeline-item>
        <el-empty v-if="logDrawer.logs.length === 0" description="暂无状态日志" />
      </el-timeline>
    </el-drawer>

    <!-- 退款原因对话框 -->
    <el-dialog v-model="refundDialog.visible" :title="refundDialog.title" width="420px">
      <el-form>
        <el-form-item label="原因/备注">
          <el-input v-model="refundDialog.remark" type="textarea" :rows="3"
            placeholder="请输入操作原因..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundDialog.visible = false">取消</el-button>
        <el-button :type="refundDialog.btnType" :loading="refundDialog.loading"
          @click="refundDialog.confirm()">确认</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Van, DataAnalysis, ArrowRight } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ─── 状态映射 ───────────────────────────────────────

const STATUS_LABEL: Record<string, string> = {
  DEPOSIT_PAID: '定金已付', BALANCE_PENDING: '待付尾款', BALANCE_PAID: '尾款已付',
  SHIPPED: '已发货', COMPLETED: '已完成',
  REFUND_PENDING: '退款审核中', REFUND_DONE: '退款完成', REFUND_REJECTED: '退款拒绝',
  USER_CANCELLED: '用户取消', TIMEOUT_CANCELLED: '超时取消'
}
const STATUS_TAG: Record<string, string> = {
  DEPOSIT_PAID: 'warning', BALANCE_PENDING: '', BALANCE_PAID: 'success',
  SHIPPED: 'primary', COMPLETED: 'success',
  REFUND_PENDING: 'warning', REFUND_DONE: 'info', REFUND_REJECTED: 'danger',
  USER_CANCELLED: 'danger', TIMEOUT_CANCELLED: 'danger'
}
const ACTION_LABEL: Record<string, string> = {
  PAY_DEPOSIT: '支付定金', PAY_BALANCE: '支付尾款', SHIP: '发货',
  CONFIRM_RECEIPT: '确认收货', APPLY_REFUND: '申请退款',
  APPROVE_REFUND: '退款通过', REJECT_REFUND: '退款拒绝',
  CANCEL: '用户取消', TIMEOUT: '超时取消'
}
const TIMELINE_COLOR: Record<string, string> = {
  COMPLETED: '#67c23a', REFUND_DONE: '#909399',
  USER_CANCELLED: '#f56c6c', TIMEOUT_CANCELLED: '#f56c6c',
  REFUND_PENDING: '#e6a23c', SHIPPED: '#409eff', BALANCE_PAID: '#67c23a',
}

const statusLabel = (s: string) => STATUS_LABEL[s] || s
const statusTagType = (s: string) => STATUS_TAG[s] || 'info'
const actionLabel = (a: string) => ACTION_LABEL[a] || a
const timelineType = (s: string): any => STATUS_TAG[s] || 'primary'
const timelineColor = (s: string) => TIMELINE_COLOR[s] || '#409eff'

// ─── 状态 ──────────────────────────────────────────

const searchForm = reactive({ activityId: undefined as number | undefined, userId: undefined as number | undefined, status: '' })
const tableData = ref<any[]>([])
const loading = ref(false)
const batchShipping = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })
const stats = ref<any>(null)

const logDrawer = reactive({ visible: false, orderNo: '', orderId: 0, logs: [] as any[], loading: false })
const refundDialog = reactive({
  visible: false, title: '', remark: '', btnType: 'primary' as string,
  loading: false, confirm: () => {}
})

// ─── 数据加载 ──────────────────────────────────────

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.activityId) params.activityId = searchForm.activityId
    if (searchForm.userId) params.userId = searchForm.userId
    if (searchForm.status) params.status = searchForm.status
    const res = await request<any>({ url: '/presale/order/page', method: 'get', params })
    if (res?.data) { tableData.value = res.data.records || []; pagination.total = res.data.total || 0 }
  } catch { ElMessage.error('加载订单列表失败') }
  finally { loading.value = false }
}

const loadStats = async () => {
  if (!searchForm.activityId) return
  try {
    const res = await request<any>({ url: `/presale/order/stats/${searchForm.activityId}`, method: 'get' })
    if (res?.data) stats.value = res.data
  } catch { /* ignore */ }
}

const handleSearch = () => { pagination.current = 1; loadData(); loadStats() }
const handleReset = () => {
  searchForm.activityId = undefined; searchForm.userId = undefined; searchForm.status = ''
  stats.value = null; pagination.current = 1; loadData()
}
const handleSizeChange = (size: number) => { pagination.size = size; pagination.current = 1; loadData() }
const handleCurrentChange = (page: number) => { pagination.current = page; loadData() }

// ─── 操作 ───────────────────────────────────────────

const handlePayBalance = async (row: any) => {
  await ElMessageBox.confirm(`确认为订单「${row.presaleOrderNo}」支付尾款？`, '支付尾款', { type: 'info' })
  await request({ url: `/presale/order/${row.id}/pay-balance`, method: 'post' })
  ElMessage.success('尾款支付成功'); loadData()
}

const handleShip = async (row: any) => {
  await ElMessageBox.confirm(`确认对订单「${row.presaleOrderNo}」发货？`, '单品发货', { type: 'info' })
  await request({ url: `/presale/order/${row.id}/ship`, method: 'post', params: { operatorId: 0 } })
  ElMessage.success('发货成功'); loadData()
}

const handleConfirmReceipt = async (row: any) => {
  await ElMessageBox.confirm(`确认订单「${row.presaleOrderNo}」已收货？`, '确认收货', { type: 'success' })
  await request({ url: `/presale/order/${row.id}/confirm-receipt`, method: 'post', params: { userId: row.userId } })
  ElMessage.success('收货确认成功'); loadData()
}

const handleApplyRefund = (row: any) => {
  refundDialog.title = '申请退款'
  refundDialog.remark = ''
  refundDialog.btnType = 'warning'
  refundDialog.confirm = async () => {
    refundDialog.loading = true
    try {
      await request({ url: `/presale/order/${row.id}/apply-refund`, method: 'post',
        params: { reason: refundDialog.remark, operatorId: 0, operatorType: 'OPERATOR' } })
      ElMessage.success('退款申请已提交'); refundDialog.visible = false; loadData()
    } catch (e: any) { ElMessage.error('操作失败: ' + e.message) }
    finally { refundDialog.loading = false }
  }
  refundDialog.visible = true
}

const handleApproveRefund = (row: any) => {
  refundDialog.title = '审核退款 — 批准'
  refundDialog.remark = ''
  refundDialog.btnType = 'success'
  refundDialog.confirm = async () => {
    refundDialog.loading = true
    try {
      await request({ url: `/presale/order/${row.id}/approve-refund`, method: 'post',
        params: { operatorId: 0, remark: refundDialog.remark } })
      ElMessage.success('退款已批准'); refundDialog.visible = false; loadData()
    } catch (e: any) { ElMessage.error('操作失败: ' + e.message) }
    finally { refundDialog.loading = false }
  }
  refundDialog.visible = true
}

const handleRejectRefund = (row: any) => {
  refundDialog.title = '审核退款 — 拒绝'
  refundDialog.remark = ''
  refundDialog.btnType = 'danger'
  refundDialog.confirm = async () => {
    refundDialog.loading = true
    try {
      await request({ url: `/presale/order/${row.id}/reject-refund`, method: 'post',
        params: { operatorId: 0, remark: refundDialog.remark } })
      ElMessage.success('退款已拒绝'); refundDialog.visible = false; loadData()
    } catch (e: any) { ElMessage.error('操作失败: ' + e.message) }
    finally { refundDialog.loading = false }
  }
  refundDialog.visible = true
}

const handleCancel = async (row: any) => {
  await ElMessageBox.confirm(`确认取消订单「${row.presaleOrderNo}」？`, '取消订单', { type: 'warning' })
  await request({ url: `/presale/order/${row.id}/cancel`, method: 'post', params: { reason: '运营手动取消' } })
  ElMessage.success('订单已取消'); loadData()
}

const handleBatchShip = async () => {
  if (!searchForm.activityId) return
  await ElMessageBox.confirm(
    `确认对活动 #${searchForm.activityId} 全部"尾款已付"订单执行批量发货？`,
    '批量发货', { type: 'warning' })
  batchShipping.value = true
  try {
    await request({ url: `/presale/order/batch-ship/${searchForm.activityId}`, method: 'post' })
    ElMessage.success('批量发货完成'); loadData()
  } finally { batchShipping.value = false }
}

const handleViewLogs = async (row: any) => {
  logDrawer.orderNo = row.presaleOrderNo
  logDrawer.orderId = row.id
  logDrawer.logs = []
  logDrawer.visible = true
  logDrawer.loading = true
  try {
    const res = await request<any>({ url: `/presale/order/${row.id}/state-logs`, method: 'get' })
    logDrawer.logs = res?.data || []
  } catch { ElMessage.error('加载日志失败') }
  finally { logDrawer.loading = false }
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.presale-order-container { padding: 20px; }
.search-card, .table-card, .action-bar { margin-bottom: 14px; }

.stats-row {
  display: flex; gap: 12px; margin-bottom: 14px; flex-wrap: wrap;
  .stat-card { flex: 1; min-width: 110px; text-align: center;
    .stat-label { font-size: 12px; color: #909399; margin-bottom: 6px; }
    .stat-value { font-size: 22px; font-weight: 700; color: #303133;
      &.success { color: #67c23a; } &.warning { color: #e6a23c; }
      &.amount { color: #e6a23c; font-size: 18px; } &.primary { color: #409eff; }
    }
  }
}

.action-bar { :deep(.el-card__body) { padding: 10px 16px; } }
.bar-tip { font-size: 13px; color: #606266; }

.pagination-container { margin-top: 16px; display: flex; justify-content: flex-end; }
.amount { font-weight: 600; color: #e6a23c; }

.log-card { margin-bottom: 0;
  .log-action { display: flex; gap: 6px; margin-bottom: 6px; }
  .log-from { display: flex; align-items: center; gap: 8px; margin: 4px 0; font-size: 13px;
    .log-from-text { color: #909399; } .log-to-text { color: #303133; font-weight: 600; }
    .arrow-icon { color: #c0c4cc; }
  }
  .log-remark { font-size: 12px; color: #606266; background: #f5f7fa; padding: 4px 8px;
    border-radius: 4px; margin: 4px 0; }
  .log-operator { display: flex; align-items: center; gap: 6px; margin-top: 4px; font-size: 12px;
    .op-badge { padding: 1px 6px; border-radius: 3px; background: #e9ecef; color: #6c757d;
      &.user { background: #ecf5ff; color: #409eff; }
      &.operator { background: #f0f9eb; color: #67c23a; }
      &.system { background: #fdf6ec; color: #e6a23c; }
    }
    .op-id { color: #c0c4cc; }
  }
}
.log-loading { padding: 20px; }
</style>
