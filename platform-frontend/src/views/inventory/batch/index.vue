<template>
  <div class="batch-container">
    <!-- Tabs -->
    <el-tabs v-model="activeTab" type="border-card" class="main-tabs">
      <!-- 批次列表 -->
      <el-tab-pane label="批次管理" name="list">
        <!-- 过期预警卡片 -->
        <el-alert
          v-if="expiringCount > 0"
          :title="`有 ${expiringCount} 个批次即将过期（7天内），请及时处理！`"
          type="warning"
          show-icon
          :closable="false"
          style="margin-bottom:16px"
        />

        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="批次号">
              <el-input v-model="searchForm.batchNo" placeholder="请输入批次号" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="商品名称">
              <el-input v-model="searchForm.productName" placeholder="请输入商品名称" clearable style="width:160px" />
            </el-form-item>
            <el-form-item label="批次状态">
              <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width:120px">
                <el-option label="正常" value="NORMAL" />
                <el-option label="已锁定" value="LOCKED" />
                <el-option label="已耗尽" value="EXHAUSTED" />
                <el-option label="即将过期" value="EXPIRING" />
                <el-option label="已过期" value="EXPIRED" />
              </el-select>
            </el-form-item>
            <el-form-item label="即将过期">
              <el-checkbox v-model="searchForm.expiringSoon" label="只看即将过期" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>查询
              </el-button>
              <el-button @click="handleReset">
                <el-icon><Refresh /></el-icon>重置
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" class="table-card">
          <el-table v-loading="loading" :data="tableData" border stripe>
            <el-table-column prop="batchNo" label="批次号" min-width="160" show-overflow-tooltip />
            <el-table-column prop="productCode" label="商品编码" min-width="130" show-overflow-tooltip />
            <el-table-column prop="productName" label="商品名称" min-width="160" show-overflow-tooltip />
            <el-table-column prop="warehouseName" label="仓库" width="120" show-overflow-tooltip />
            <el-table-column prop="inboundQty" label="入库数量" width="100" align="center" />
            <el-table-column prop="availableQty" label="可用数量" width="100" align="center">
              <template #default="{ row }">
                <span :class="row.availableQty <= 0 ? 'danger-text' : ''">{{ row.availableQty }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="productionDate" label="生产日期" width="120" align="center" />
            <el-table-column prop="expiryDate" label="过期日期" width="120" align="center">
              <template #default="{ row }">
                <span :class="isExpiring(row.expiryDate)">{{ row.expiryDate ?? '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="batchStatusTag(row.status)" size="small">{{ batchStatusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" align="center" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="viewDetail(row)">详情</el-button>
                <el-button size="small" type="info" @click="viewTrace(row)">追溯</el-button>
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
              @size-change="val => { pagination.size = val; pagination.current = 1; loadData() }"
              @current-change="val => { pagination.current = val; loadData() }"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 批次追溯 -->
      <el-tab-pane label="批次追溯" name="trace">
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" class="search-form">
            <el-form-item label="批次号">
              <el-input v-model="traceSearchBatchNo" placeholder="请输入批次号" clearable style="width:220px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="doTrace" :loading="traceLoading">
                <el-icon><Search /></el-icon>开始追溯
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <div v-if="traceResult" v-loading="traceLoading">
          <!-- 批次基本信息 -->
          <el-card shadow="never" style="margin-bottom:16px">
            <template #header><span class="card-title">批次基本信息</span></template>
            <el-descriptions :column="4" border>
              <el-descriptions-item label="批次号">{{ traceResult.batchNo }}</el-descriptions-item>
              <el-descriptions-item label="商品名称">{{ traceResult.productName }}</el-descriptions-item>
              <el-descriptions-item label="仓库">{{ traceResult.warehouseName }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="batchStatusTag(traceResult.status)" size="small">{{ batchStatusLabel(traceResult.status) }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="入库数量">{{ traceResult.inboundQty }}</el-descriptions-item>
              <el-descriptions-item label="可用数量">{{ traceResult.availableQty }}</el-descriptions-item>
              <el-descriptions-item label="生产日期">{{ traceResult.productionDate ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="过期日期">{{ traceResult.expiryDate ?? '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-card>

          <!-- 来源追溯 -->
          <el-row :gutter="16">
            <el-col :span="12">
              <el-card shadow="never">
                <template #header><span class="card-title">来源追溯（向上）</span></template>
                <el-timeline v-if="sourceRecords.length">
                  <el-timeline-item
                    v-for="(rec, idx) in sourceRecords"
                    :key="idx"
                    :timestamp="rec.operationTime || rec.createTime"
                    placement="top"
                    :type="timelineType(rec.operationType)"
                  >
                    <el-card shadow="never" class="trace-card">
                      <div class="trace-type">{{ rec.operationType }}</div>
                      <div class="trace-detail">数量: {{ rec.quantity }}  单号: {{ rec.referenceNo || '-' }}</div>
                      <div class="trace-detail">操作人: {{ rec.operator || '-' }}</div>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
                <div v-else class="empty-tip">暂无来源记录</div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card shadow="never">
                <template #header><span class="card-title">去向追溯（向下）</span></template>
                <el-timeline v-if="destRecords.length">
                  <el-timeline-item
                    v-for="(rec, idx) in destRecords"
                    :key="idx"
                    :timestamp="rec.operationTime || rec.createTime"
                    placement="top"
                    :type="timelineType(rec.operationType)"
                  >
                    <el-card shadow="never" class="trace-card">
                      <div class="trace-type">{{ rec.operationType }}</div>
                      <div class="trace-detail">数量: {{ rec.quantity }}  单号: {{ rec.referenceNo || '-' }}</div>
                      <div class="trace-detail">操作人: {{ rec.operator || '-' }}</div>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
                <div v-else class="empty-tip">暂无去向记录</div>
              </el-card>
            </el-col>
          </el-row>

          <div style="margin-top:12px;display:flex;gap:8px">
            <el-button type="info" @click="downloadReport">下载追溯报告（PDF）</el-button>
            <el-button type="success" @click="exportExcel">导出追溯记录（Excel）</el-button>
          </div>
        </div>
        <div v-else class="empty-placeholder">
          <el-empty description="请输入批次号进行追溯查询" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 批次详情 Dialog -->
    <el-dialog v-model="detailDialogVisible" title="批次详情" width="700px">
      <el-descriptions :column="2" border v-if="detailData">
        <el-descriptions-item label="批次号">{{ detailData.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="商品编码">{{ detailData.productCode }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ detailData.productName }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detailData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="入库数量">{{ detailData.inboundQty }}</el-descriptions-item>
        <el-descriptions-item label="出库数量">{{ detailData.outboundQty }}</el-descriptions-item>
        <el-descriptions-item label="锁定数量">{{ detailData.lockedQty }}</el-descriptions-item>
        <el-descriptions-item label="可用数量">{{ detailData.availableQty }}</el-descriptions-item>
        <el-descriptions-item label="生产日期">{{ detailData.productionDate ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="过期日期">{{ detailData.expiryDate ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="采购单号">{{ detailData.purchaseOrderNo ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="batchStatusTag(detailData.status)" size="small">{{ batchStatusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark ?? '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="info" @click="jumpToTrace(detailData?.batchNo)">查看追溯</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ==================== 批次列表 ====================
const activeTab = ref('list')
const expiringCount = ref(0)

const searchForm = reactive({
  batchNo: '',
  productName: '',
  status: '',
  expiringSoon: false
})
const tableData = ref<any[]>([])
const loading = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      pageNum: pagination.current,
      pageSize: pagination.size
    }
    if (searchForm.batchNo) params.batchNo = searchForm.batchNo
    if (searchForm.productName) params.productName = searchForm.productName
    if (searchForm.status) params.status = searchForm.status
    if (searchForm.expiringSoon) params.expiringSoon = true
    const res = await request<any>({ url: '/inventory/batch/page', method: 'get', params })
    if (res?.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch { ElMessage.error('加载批次数据失败') } finally { loading.value = false }
}

const loadExpiringCount = async () => {
  try {
    const res = await request<any>({ url: '/inventory/batch/expiring', method: 'get' })
    if (res?.data) expiringCount.value = (res.data as any[]).length || 0
  } catch {}
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => {
  searchForm.batchNo = ''
  searchForm.productName = ''
  searchForm.status = ''
  searchForm.expiringSoon = false
  pagination.current = 1
  loadData()
}

// ==================== 批次详情 ====================
const detailDialogVisible = ref(false)
const detailData = ref<any>(null)

const viewDetail = async (row: any) => {
  try {
    const res = await request<any>({ url: `/inventory/batch/${row.batchNo}`, method: 'get' })
    if (res?.data) {
      detailData.value = res.data
      detailDialogVisible.value = true
    }
  } catch { ElMessage.error('加载详情失败') }
}

// ==================== 批次追溯 ====================
const traceSearchBatchNo = ref('')
const traceLoading = ref(false)
const traceResult = ref<any>(null)
const sourceRecords = ref<any[]>([])
const destRecords = ref<any[]>([])

const doTrace = async () => {
  if (!traceSearchBatchNo.value) { ElMessage.warning('请输入批次号'); return }
  traceLoading.value = true
  try {
    const [detailRes, sourceRes, destRes] = await Promise.all([
      request<any>({ url: `/inventory/batch/${traceSearchBatchNo.value}`, method: 'get' }),
      request<any>({ url: `/inventory/batch-trace/source/${traceSearchBatchNo.value}`, method: 'get' }),
      request<any>({ url: `/inventory/batch-trace/destination/${traceSearchBatchNo.value}`, method: 'get' })
    ])
    if (detailRes?.data) traceResult.value = detailRes.data
    sourceRecords.value = sourceRes?.data || []
    destRecords.value = destRes?.data || []
  } catch { ElMessage.error('追溯查询失败') } finally { traceLoading.value = false }
}

const viewTrace = (row: any) => {
  traceSearchBatchNo.value = row.batchNo
  activeTab.value = 'trace'
  doTrace()
}

const jumpToTrace = (batchNo: string) => {
  detailDialogVisible.value = false
  traceSearchBatchNo.value = batchNo
  activeTab.value = 'trace'
  doTrace()
}

const downloadReport = async () => {
  if (!traceSearchBatchNo.value) return
  try {
    window.open(`/api/inventory/batch-trace/report/${traceSearchBatchNo.value}`, '_blank')
  } catch { ElMessage.error('下载失败') }
}

const exportExcel = async () => {
  if (!traceSearchBatchNo.value) return
  try {
    window.open(`/api/inventory/batch-trace/export/${traceSearchBatchNo.value}`, '_blank')
  } catch { ElMessage.error('导出失败') }
}

// ==================== 工具函数 ====================
const batchStatusLabel = (status: string) => {
  const map: Record<string, string> = { NORMAL: '正常', LOCKED: '已锁定', EXHAUSTED: '已耗尽', EXPIRING: '即将过期', EXPIRED: '已过期' }
  return map[status] ?? status
}
const batchStatusTag = (status: string) => {
  const map: Record<string, string> = { NORMAL: 'success', LOCKED: 'warning', EXHAUSTED: 'info', EXPIRING: 'warning', EXPIRED: 'danger' }
  return (map[status] ?? 'info') as any
}
const isExpiring = (expiryDate: string) => {
  if (!expiryDate) return ''
  const diff = new Date(expiryDate).getTime() - Date.now()
  if (diff < 0) return 'danger-text'
  if (diff < 7 * 24 * 3600 * 1000) return 'warning-text'
  return ''
}
const timelineType = (type: string) => {
  const map: Record<string, string> = { INBOUND: 'success', OUTBOUND: 'warning', LOCK: 'primary', UNLOCK: 'info' }
  return (map[type] ?? 'info') as any
}

onMounted(() => {
  loadData()
  loadExpiringCount()
})
</script>

<style scoped lang="scss">
.batch-container {
  padding: 20px;
}

.main-tabs {
  background: #fff;
}

.search-card {
  margin-bottom: 16px;
  border: none;
  box-shadow: none;
}

.table-card {
  border: none;
  box-shadow: none;
}

.card-title {
  font-weight: 600;
  font-size: 14px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.trace-card {
  padding: 4px 0;

  .trace-type {
    font-size: 13px;
    font-weight: 600;
    color: #303133;
  }

  .trace-detail {
    font-size: 12px;
    color: #606266;
    margin-top: 2px;
  }
}

.empty-tip {
  text-align: center;
  color: #c0c4cc;
  padding: 20px 0;
}

.empty-placeholder {
  padding: 60px 0;
  text-align: center;
}

.danger-text {
  color: #f56c6c;
  font-weight: 600;
}

.warning-text {
  color: #e6a23c;
  font-weight: 600;
}
</style>
