<template>
  <div class="tms-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row" v-if="statistics">
      <el-col :span="4">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.totalCount ?? '-' }}</div>
            <div class="stat-label">配送总单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value info">{{ statistics.pendingCount ?? 0 }}</div>
            <div class="stat-label">待揽收</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value primary">{{ statistics.inTransitTotal ?? 0 }}</div>
            <div class="stat-label">在途数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value warning">{{ statistics.deliveringCount ?? 0 }}</div>
            <div class="stat-label">派送中</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value success">{{ statistics.deliveredCount ?? 0 }}</div>
            <div class="stat-label">已签收</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value danger">{{ statistics.exceptionCount ?? 0 }}</div>
            <div class="stat-label">异常</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="OMS单号">
          <el-input v-model="searchForm.omsOrderNo" placeholder="输入OMS单号" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="运单号">
          <el-input v-model="searchForm.waybillNo" placeholder="输入运单号" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="物流公司">
          <el-select v-model="searchForm.carrierCode" placeholder="全部" clearable style="width: 120px">
            <el-option v-for="c in carriers" :key="c.carrierCode" :label="c.carrierName" :value="c.carrierCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源平台">
          <el-select v-model="searchForm.sourcePlatform" placeholder="全部" clearable style="width: 120px">
            <el-option label="抖音/抖店" value="DOUYIN" />
            <el-option label="美团" value="MEITUAN" />
            <el-option label="京东" value="JD" />
            <el-option label="拼多多" value="PDD" />
            <el-option label="淘宝" value="TAOBAO" />
            <el-option label="手动创建" value="MANUAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="配送状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 110px">
            <el-option label="待揽收" :value="0" />
            <el-option label="已揽收" :value="1" />
            <el-option label="运输中" :value="2" />
            <el-option label="派送中" :value="3" />
            <el-option label="已签收" :value="4" />
            <el-option label="异常" :value="5" />
            <el-option label="已取消" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon>重置</el-button>
          <el-button type="success" @click="createDialogVisible = true">
            <el-icon><Plus /></el-icon>新建配送单
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="deliveryNo" label="配送单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="omsOrderNo" label="OMS单号" min-width="150" show-overflow-tooltip />
        <el-table-column prop="sourcePlatform" label="来源平台" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="platformTag(row.sourcePlatform)">
              {{ platformLabel(row.sourcePlatform) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="carrierName" label="物流公司" width="110" align="center" />
        <el-table-column prop="waybillNo" label="运单号" min-width="150" show-overflow-tooltip />
        <el-table-column prop="receiverName" label="收货人" width="90" />
        <el-table-column prop="receiverPhone" label="收货电话" width="125" />
        <el-table-column label="收货地址" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            {{ [row.receiverProvince, row.receiverCity, row.receiverDistrict, row.receiverAddress].filter(Boolean).join('') }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="95" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">
              <el-icon><View /></el-icon>轨迹
            </el-button>
            <el-button type="warning" link @click="handleSyncTrace(row)">
              <el-icon><Refresh /></el-icon>同步
            </el-button>
            <el-button v-if="row.status < 4 && row.status !== 6" type="success" link @click="handleUpdateStatus(row)">
              <el-icon><Edit /></el-icon>更新
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 轨迹详情对话框 -->
    <el-dialog v-model="traceDialogVisible" :title="`配送轨迹 - ${currentOrder?.deliveryNo || ''}`" width="680px">
      <div v-if="currentOrder" class="order-info">
        <el-descriptions :column="2" size="small" border>
          <el-descriptions-item label="运单号">{{ currentOrder.waybillNo || '待填写' }}</el-descriptions-item>
          <el-descriptions-item label="物流公司">{{ currentOrder.carrierName }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="trace-timeline" v-loading="traceLoading">
        <el-empty v-if="traces.length === 0" description="暂无轨迹信息" />
        <el-timeline v-else>
          <el-timeline-item
            v-for="trace in [...traces].reverse()"
            :key="trace.id"
            :timestamp="formatTime(trace.traceTime)"
            :type="traceStatusType(trace.traceStatus)"
            placement="top"
          >
            <el-card class="trace-card" shadow="never">
              <div class="trace-status">
                <el-tag size="small" :type="traceStatusType(trace.traceStatus)">{{ traceStatusLabel(trace.traceStatus) }}</el-tag>
              </div>
              <div class="trace-desc">{{ trace.traceDesc }}</div>
              <div class="trace-meta" v-if="trace.traceLocation || trace.operator">
                <span v-if="trace.traceLocation"><el-icon><Location /></el-icon>{{ trace.traceLocation }}</span>
                <span v-if="trace.operator" style="margin-left: 12px"><el-icon><User /></el-icon>{{ trace.operator }}</span>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>

      <template #footer>
        <el-button @click="traceDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleSyncTrace(currentOrder!)" :loading="syncLoading">同步最新轨迹</el-button>
      </template>
    </el-dialog>

    <!-- 更新状态对话框 -->
    <el-dialog v-model="statusDialogVisible" title="更新配送状态" width="420px">
      <el-form :model="statusForm" label-width="80px">
        <el-form-item label="配送状态">
          <el-select v-model="statusForm.status" style="width: 100%">
            <el-option label="待揽收" :value="0" />
            <el-option label="已揽收" :value="1" />
            <el-option label="运输中" :value="2" />
            <el-option label="派送中" :value="3" />
            <el-option label="已签收" :value="4" />
            <el-option label="异常" :value="5" />
            <el-option label="已取消" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="运单号">
          <el-input v-model="statusForm.waybillNo" placeholder="填写运单号（可选）" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="statusForm.remark" type="textarea" :rows="2" placeholder="备注信息（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUpdateStatus" :loading="statusSubmitLoading">确认更新</el-button>
      </template>
    </el-dialog>

    <!-- 新建配送单对话框 -->
    <el-dialog v-model="createDialogVisible" title="新建配送单" width="600px">
      <el-form :model="createForm" label-width="90px">
        <el-form-item label="OMS单号">
          <el-input v-model="createForm.omsOrderNo" placeholder="关联OMS订单号" />
        </el-form-item>
        <el-form-item label="来源平台">
          <el-select v-model="createForm.sourcePlatform" style="width: 100%">
            <el-option label="抖音/抖店" value="DOUYIN" />
            <el-option label="美团" value="MEITUAN" />
            <el-option label="京东" value="JD" />
            <el-option label="拼多多" value="PDD" />
            <el-option label="淘宝" value="TAOBAO" />
            <el-option label="手动创建" value="MANUAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流公司">
          <el-select v-model="createForm.carrierCode" style="width: 100%" @change="handleCarrierChange">
            <el-option v-for="c in carriers" :key="c.carrierCode" :label="c.carrierName" :value="c.carrierCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="运单号">
          <el-input v-model="createForm.waybillNo" placeholder="物流运单号" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="收货人">
              <el-input v-model="createForm.receiverName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收货电话">
              <el-input v-model="createForm.receiverPhone" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="收货地址">
          <el-input v-model="createForm.receiverAddress" placeholder="详细地址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="createLoading">创建配送单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, View, Edit, Plus, Location, User } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ==================== 数据定义 ====================
const loading = ref(false)
const traceLoading = ref(false)
const syncLoading = ref(false)
const statusSubmitLoading = ref(false)
const createLoading = ref(false)

const tableData = ref<any[]>([])
const traces = ref<any[]>([])
const statistics = ref<any>(null)
const carriers = ref<any[]>([])

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const searchForm = reactive({
  omsOrderNo: '', waybillNo: '', carrierCode: '', sourcePlatform: '', status: undefined as number | undefined
})

const traceDialogVisible = ref(false)
const statusDialogVisible = ref(false)
const createDialogVisible = ref(false)
const currentOrder = ref<any>(null)

const statusForm = reactive({ status: 0, waybillNo: '', remark: '' })
const createForm = reactive({
  omsOrderNo: '', sourcePlatform: 'MANUAL', carrierCode: 'SF', carrierName: '顺丰速运',
  waybillNo: '', receiverName: '', receiverPhone: '', receiverAddress: '', remark: ''
})

// ==================== 工具函数 ====================
const platformLabel = (t: string) => {
  const map: Record<string, string> = {
    DOUYIN: '抖音', MEITUAN: '美团', JD: '京东', PDD: '拼多多',
    TAOBAO: '淘宝', youzan: '有赞', weixin: '微信', MANUAL: '手动'
  }
  return map[t] || t || '-'
}
const platformTag = (t: string): any => {
  const map: Record<string, string> = {
    DOUYIN: 'danger', MEITUAN: 'warning', JD: 'danger',
    PDD: 'primary', TAOBAO: 'warning', MANUAL: 'info'
  }
  return map[t] || ''
}
const statusLabel = (s: number) => {
  const map: Record<number, string> = {
    0: '待揽收', 1: '已揽收', 2: '运输中', 3: '派送中', 4: '已签收', 5: '异常', 6: '已取消'
  }
  return map[s] ?? '未知'
}
const statusType = (s: number): any => {
  const map: Record<number, string> = {
    0: 'info', 1: '', 2: 'primary', 3: 'warning', 4: 'success', 5: 'danger', 6: 'info'
  }
  return map[s] ?? ''
}
const traceStatusLabel = (s: string) => {
  const map: Record<string, string> = {
    CREATED: '已创建', COLLECTED: '已揽收', IN_TRANSIT: '运输中',
    ARRIVED: '到达网点', OUT_FOR_DELIVERY: '派送中', DELIVERED: '已签收',
    EXCEPTION: '异常', CANCELLED: '已取消', PENDING: '待揽收'
  }
  return map[s] || s
}
const traceStatusType = (s: string): any => {
  const map: Record<string, string> = {
    CREATED: 'info', COLLECTED: '', IN_TRANSIT: 'primary',
    ARRIVED: 'primary', OUT_FOR_DELIVERY: 'warning', DELIVERED: 'success',
    EXCEPTION: 'danger', CANCELLED: 'info'
  }
  return map[s] || ''
}
const formatTime = (t: any) => t ? String(t).replace('T', ' ').substring(0, 19) : '-'

// ==================== 数据加载 ====================
const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.pageNum, pageSize: pagination.pageSize }
    if (searchForm.omsOrderNo) params.omsOrderNo = searchForm.omsOrderNo
    if (searchForm.waybillNo) params.waybillNo = searchForm.waybillNo
    if (searchForm.carrierCode) params.carrierCode = searchForm.carrierCode
    if (searchForm.sourcePlatform) params.sourcePlatform = searchForm.sourcePlatform
    if (searchForm.status !== undefined) params.status = searchForm.status
    const res = await request<any>({ url: '/tms/delivery/page', method: 'get', params })
    if (res?.data) {
      tableData.value = res.data.records || res.data.list || []
      pagination.total = res.data.total || 0
    }
  } catch {
    ElMessage.error('加载配送数据失败')
  } finally {
    loading.value = false
  }
}

const loadStatistics = async () => {
  try {
    const res = await request<any>({ url: '/tms/delivery/statistics', method: 'get' })
    if (res?.data) statistics.value = res.data
  } catch {}
}

const loadCarriers = async () => {
  try {
    const res = await request<any>({ url: '/tms/carrier/list', method: 'get' })
    if (res?.data) carriers.value = res.data
    else carriers.value = defaultCarriers()
  } catch {
    carriers.value = defaultCarriers()
  }
}

const defaultCarriers = () => [
  { carrierCode: 'SF', carrierName: '顺丰速运' },
  { carrierCode: 'YTO', carrierName: '圆通速递' },
  { carrierCode: 'STO', carrierName: '申通快递' },
  { carrierCode: 'ZTO', carrierName: '中通快递' },
  { carrierCode: 'YD', carrierName: '韵达快递' },
  { carrierCode: 'JD', carrierName: '京东物流' },
  { carrierCode: 'EMS', carrierName: 'EMS邮政速递' }
]

// ==================== 事件处理 ====================
const handleSearch = () => { pagination.pageNum = 1; loadData() }
const handleReset = () => {
  Object.assign(searchForm, { omsOrderNo: '', waybillNo: '', carrierCode: '', sourcePlatform: '', status: undefined })
  pagination.pageNum = 1
  loadData()
}
const handleSizeChange = (size: number) => { pagination.pageSize = size; pagination.pageNum = 1; loadData() }
const handleCurrentChange = (page: number) => { pagination.pageNum = page; loadData() }

const handleDetail = async (row: any) => {
  currentOrder.value = row
  traceDialogVisible.value = true
  traceLoading.value = true
  try {
    const res = await request<any[]>({ url: `/tms/delivery/${row.id}/traces`, method: 'get' })
    traces.value = res?.data || []
  } catch {
    ElMessage.error('加载轨迹失败')
  } finally {
    traceLoading.value = false
  }
}

const handleSyncTrace = async (row: any) => {
  if (!row) return
  syncLoading.value = true
  try {
    const res = await request<any>({ url: `/tms/delivery/${row.id}/sync-trace`, method: 'post' })
    ElMessage.success(`轨迹同步成功，共${res?.data?.syncCount || 0}条`)
    if (traceDialogVisible.value && currentOrder.value?.id === row.id) {
      const res2 = await request<any[]>({ url: `/tms/delivery/${row.id}/traces`, method: 'get' })
      traces.value = res2?.data || []
    }
    loadStatistics()
  } catch (e: any) {
    ElMessage.error(e?.message || '同步失败')
  } finally {
    syncLoading.value = false
  }
}

const handleUpdateStatus = (row: any) => {
  currentOrder.value = row
  statusForm.status = row.status
  statusForm.waybillNo = row.waybillNo || ''
  statusForm.remark = ''
  statusDialogVisible.value = true
}

const submitUpdateStatus = async () => {
  if (!currentOrder.value) return
  statusSubmitLoading.value = true
  try {
    const params: any = { status: statusForm.status }
    if (statusForm.remark) params.remark = statusForm.remark
    await request({ url: `/tms/delivery/${currentOrder.value.id}/status`, method: 'put', params })
    // 同步更新运单号
    if (statusForm.waybillNo && statusForm.waybillNo !== currentOrder.value.waybillNo) {
      const updated = { ...currentOrder.value, waybillNo: statusForm.waybillNo }
      await request({ url: `/tms/delivery/${currentOrder.value.id}`, method: 'put', data: updated }).catch(() => {})
    }
    ElMessage.success('状态更新成功')
    statusDialogVisible.value = false
    loadData()
    loadStatistics()
  } catch (e: any) {
    ElMessage.error(e?.message || '更新失败')
  } finally {
    statusSubmitLoading.value = false
  }
}

const handleCarrierChange = (code: string) => {
  const carrier = carriers.value.find(c => c.carrierCode === code)
  if (carrier) createForm.carrierName = carrier.carrierName
}

const submitCreate = async () => {
  createLoading.value = true
  try {
    await request({ url: '/tms/delivery', method: 'post', data: { ...createForm } })
    ElMessage.success('配送单创建成功')
    createDialogVisible.value = false
    Object.assign(createForm, {
      omsOrderNo: '', sourcePlatform: 'MANUAL', carrierCode: 'SF', carrierName: '顺丰速运',
      waybillNo: '', receiverName: '', receiverPhone: '', receiverAddress: '', remark: ''
    })
    loadData()
    loadStatistics()
  } catch (e: any) {
    ElMessage.error(e?.message || '创建失败')
  } finally {
    createLoading.value = false
  }
}

onMounted(() => {
  loadCarriers()
  loadStatistics()
  loadData()
})
</script>

<style scoped lang="scss">
.tms-container {
  padding: 20px;
}
.stat-row {
  margin-bottom: 16px;
}
.stat-card {
  text-align: center;
  cursor: default;
}
.stat-item {
  padding: 8px 0;
  .stat-value {
    font-size: 28px;
    font-weight: 700;
    color: #303133;
    &.primary { color: #409eff; }
    &.success { color: #67c23a; }
    &.warning { color: #e6a23c; }
    &.danger  { color: #f56c6c; }
    &.info    { color: #909399; }
  }
  .stat-label {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
}
.search-card, .table-card {
  margin-bottom: 16px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
.order-info {
  margin-bottom: 16px;
}
.trace-timeline {
  max-height: 480px;
  overflow-y: auto;
  padding: 8px 0;
}
.trace-card {
  padding: 0;
  :deep(.el-card__body) { padding: 10px 14px; }
}
.trace-status { margin-bottom: 6px; }
.trace-desc { font-size: 13px; color: #303133; margin-bottom: 4px; }
.trace-meta { font-size: 12px; color: #909399; display: flex; align-items: center;
  span { display: flex; align-items: center; gap: 3px; }
}
</style>
