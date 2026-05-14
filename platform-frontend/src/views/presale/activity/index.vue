<template>
  <div class="presale-activity-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value">{{ stats.total ?? '-' }}</div>
            <div class="stat-label">活动总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value active">{{ stats.active ?? '-' }}</div>
            <div class="stat-label">进行中</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value warning">{{ stats.balance ?? '-' }}</div>
            <div class="stat-label">尾款期</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value">{{ stats.draft ?? '-' }}</div>
            <div class="stat-label">草稿</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="活动状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 130px">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="进行中" value="ACTIVE" />
            <el-option label="尾款期" value="BALANCE_PHASE" />
            <el-option label="发货中" value="SHIPPING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已关闭" value="CLOSED" />
          </el-select>
        </el-form-item>
        <el-form-item label="节日标签">
          <el-select v-model="searchForm.festivalTag" placeholder="全部节日" clearable style="width: 150px">
            <el-option label="古尔邦节" value="GURBAN" />
            <el-option label="藏历新年" value="TIBETAN_NY" />
            <el-option label="火把节" value="TORCH" />
            <el-option label="那达慕" value="NAADAM" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="活动名称/编号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
          <el-button type="success" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新建活动
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="activityNo" label="活动编号" width="160" show-overflow-tooltip />
        <el-table-column prop="activityName" label="活动名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="activityType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.activityType] || 'info'" size="small">
              {{ typeNameMap[row.activityType] || row.activityType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="festivalTag" label="节日标签" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.festivalTag" type="warning" size="small">{{ row.festivalTag }}</el-tag>
            <span v-else class="text-gray">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagMap[row.status] || 'info'" size="small">
              {{ statusNameMap[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalPresaleQty" label="总配额" width="90" align="center" />
        <el-table-column prop="currentPresaleQty" label="已售" width="90" align="center">
          <template #default="{ row }">
            <span :class="{ 'sold-out': row.currentPresaleQty >= row.totalPresaleQty }">
              {{ row.currentPresaleQty }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="售出率" width="120" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="calcPercent(row.currentPresaleQty, row.totalPresaleQty)"
              :color="progressColor(row.currentPresaleQty, row.totalPresaleQty)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column prop="presaleStartTime" label="预售开始" width="170" align="center" />
        <el-table-column prop="presaleEndTime" label="预售截止" width="170" align="center" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 'DRAFT'"
              size="small" type="success"
              @click="handleActivate(row)"
            >激活</el-button>
            <el-button
              v-if="row.status === 'ACTIVE'"
              size="small" type="warning"
              @click="handleAdvanceBalance(row)"
            >进入尾款期</el-button>
            <el-button
              v-if="['DRAFT','ACTIVE','BALANCE_PHASE'].includes(row.status)"
              size="small" type="danger"
              @click="handleClose(row)"
            >关闭</el-button>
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

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawerVisible" title="活动详情" size="600px" direction="rtl">
      <div v-if="currentDetail" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="活动编号">{{ currentDetail.activityNo }}</el-descriptions-item>
          <el-descriptions-item label="活动名称">{{ currentDetail.activityName }}</el-descriptions-item>
          <el-descriptions-item label="活动类型">{{ typeNameMap[currentDetail.activityType] }}</el-descriptions-item>
          <el-descriptions-item label="节日标签">{{ currentDetail.festivalTag || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagMap[currentDetail.status]">{{ statusNameMap[currentDetail.status] }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="总配额">{{ currentDetail.totalPresaleQty }}</el-descriptions-item>
          <el-descriptions-item label="已售数量">{{ currentDetail.currentPresaleQty }}</el-descriptions-item>
          <el-descriptions-item label="定金金额">¥{{ currentDetail.depositAmount }}</el-descriptions-item>
          <el-descriptions-item label="预售开始">{{ currentDetail.presaleStartTime }}</el-descriptions-item>
          <el-descriptions-item label="预售截止">{{ currentDetail.presaleEndTime }}</el-descriptions-item>
          <el-descriptions-item label="尾款截止">{{ currentDetail.balanceDeadline }}</el-descriptions-item>
          <el-descriptions-item label="预计发货">{{ currentDetail.expectedShipTime }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="activityStats" class="stats-section">
          <div class="stats-title">实时统计</div>
          <el-row :gutter="12">
            <el-col :span="8">
              <el-statistic title="预售订单数" :value="activityStats.orderCount ?? 0" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="已收定金(元)" :value="activityStats.depositAmount ?? 0" :precision="2" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="已收尾款(元)" :value="activityStats.balanceAmount ?? 0" :precision="2" />
            </el-col>
          </el-row>
        </div>
      </div>
    </el-drawer>

    <!-- 关闭原因弹窗 -->
    <el-dialog v-model="closeDialogVisible" title="关闭活动" width="400px">
      <el-form :model="closeForm">
        <el-form-item label="关闭原因">
          <el-input v-model="closeForm.reason" type="textarea" :rows="3" placeholder="请输入关闭原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmClose">确认关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const typeNameMap: Record<string, string> = {
  NORMAL: '普通预售', FESTIVAL: '节日预售', BUNDLE: '捆绑预售'
}
const typeTagMap: Record<string, string> = {
  NORMAL: '', FESTIVAL: 'warning', BUNDLE: 'success'
}
const statusNameMap: Record<string, string> = {
  DRAFT: '草稿', ACTIVE: '进行中', BALANCE_PHASE: '尾款期',
  SHIPPING: '发货中', COMPLETED: '已完成', CLOSED: '已关闭'
}
const statusTagMap: Record<string, string> = {
  DRAFT: 'info', ACTIVE: 'success', BALANCE_PHASE: 'warning',
  SHIPPING: '', COMPLETED: 'success', CLOSED: 'danger'
}

const searchForm = reactive({ status: '', festivalTag: '', keyword: '' })
const tableData = ref<any[]>([])
const loading = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })
const stats = reactive({ total: undefined as any, active: undefined as any, balance: undefined as any, draft: undefined as any })

const drawerVisible = ref(false)
const currentDetail = ref<any>(null)
const activityStats = ref<any>(null)

const closeDialogVisible = ref(false)
const closeForm = reactive({ reason: '', activityId: 0 })

const calcPercent = (sold: number, total: number) => {
  if (!total) return 0
  return Math.min(Math.round((sold / total) * 100), 100)
}
const progressColor = (sold: number, total: number) => {
  const p = calcPercent(sold, total)
  if (p >= 100) return '#f56c6c'
  if (p >= 80) return '#e6a23c'
  return '#409eff'
}

const loadStats = async () => {
  try {
    const res = await request<any>({ url: '/presale/activity/page', method: 'get', params: { pageNum: 1, pageSize: 1 } })
    if (res?.data) {
      stats.total = res.data.total ?? 0
    }
  } catch {}
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.status) params.status = searchForm.status
    if (searchForm.festivalTag) params.festivalTag = searchForm.festivalTag
    if (searchForm.keyword) params.keyword = searchForm.keyword
    const res = await request<any>({ url: '/presale/activity/page', method: 'get', params })
    if (res?.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
      // 统计各状态数量
      const records = res.data.records || []
      stats.active = records.filter((r: any) => r.status === 'ACTIVE').length
      stats.balance = records.filter((r: any) => r.status === 'BALANCE_PHASE').length
      stats.draft = records.filter((r: any) => r.status === 'DRAFT').length
    }
  } catch {
    ElMessage.error('加载活动列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => {
  searchForm.status = ''; searchForm.festivalTag = ''; searchForm.keyword = ''
  pagination.current = 1; loadData()
}
const handleCreate = () => router.push('/presale/activity/create')
const handleSizeChange = (size: number) => { pagination.size = size; pagination.current = 1; loadData() }
const handleCurrentChange = (page: number) => { pagination.current = page; loadData() }

const handleDetail = async (row: any) => {
  drawerVisible.value = true
  activityStats.value = null
  try {
    const [detailRes, statsRes] = await Promise.all([
      request<any>({ url: `/presale/activity/${row.id}`, method: 'get' }),
      request<any>({ url: `/presale/activity/${row.id}/stats`, method: 'get' })
    ])
    currentDetail.value = detailRes?.data || row
    activityStats.value = statsRes?.data
  } catch {
    currentDetail.value = row
  }
}

const handleActivate = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确认激活活动「${row.activityName}」？激活后用户可下预售订单。`, '确认激活', { type: 'warning' })
    await request({ url: `/presale/activity/${row.id}/activate`, method: 'post' })
    ElMessage.success('活动已激活')
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('激活失败')
  }
}

const handleAdvanceBalance = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确认将「${row.activityName}」推进到尾款期？`, '确认操作', { type: 'warning' })
    await request({ url: `/presale/activity/${row.id}/advance-balance`, method: 'post' })
    ElMessage.success('已进入尾款期')
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

const handleClose = (row: any) => {
  closeForm.activityId = row.id
  closeForm.reason = ''
  closeDialogVisible.value = true
}

const confirmClose = async () => {
  try {
    const params = closeForm.reason ? { reason: closeForm.reason } : {}
    await request({ url: `/presale/activity/${closeForm.activityId}/close`, method: 'post', params })
    ElMessage.success('活动已关闭')
    closeDialogVisible.value = false
    loadData()
  } catch {
    ElMessage.error('关闭失败')
  }
}

onMounted(() => { loadStats(); loadData() })
</script>

<style scoped lang="scss">
.presale-activity-container { padding: 20px; }
.stat-row { margin-bottom: 16px; }
.stat-card {
  .stat-item {
    text-align: center; padding: 8px 0;
    .stat-value {
      font-size: 28px; font-weight: 700; color: #409eff; line-height: 1.2;
      &.active { color: #67c23a; }
      &.warning { color: #e6a23c; }
    }
    .stat-label { font-size: 13px; color: #909399; margin-top: 6px; }
  }
}
.search-card, .table-card { margin-bottom: 16px; }
.pagination-container { margin-top: 20px; display: flex; justify-content: flex-end; }
.sold-out { color: #f56c6c; font-weight: 600; }
.text-gray { color: #c0c4cc; }
.detail-content { padding: 0 16px; }
.stats-section { margin-top: 24px; }
.stats-title { font-size: 15px; font-weight: 600; margin-bottom: 16px; color: #303133; }
</style>
