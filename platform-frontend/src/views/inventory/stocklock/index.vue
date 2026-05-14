<template>
  <div class="stocklock-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon blue"><el-icon><Lock /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalLocked }}</div>
            <div class="stat-label">当前锁定记录</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon orange"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.expiringSoon }}</div>
            <div class="stat-label">即将过期（2小时内）</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon green"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.lockedQty }}</div>
            <div class="stat-label">锁定总数量</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon red"><el-icon><Remove /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.oversellBlocked }}</div>
            <div class="stat-label">超卖拦截次数</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 搜索区域 -->
    <div class="search-card">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="单据类型">
          <el-select v-model="searchForm.docType" placeholder="全部" clearable style="width:130px">
            <el-option label="销售订单" value="SALES_ORDER" />
            <el-option label="预售订单" value="PRESALE_ORDER" />
            <el-option label="调拨单" value="TRANSFER" />
          </el-select>
        </el-form-item>
        <el-form-item label="锁定状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:120px">
            <el-option label="锁定中" value="LOCKED" />
            <el-option label="已释放" value="UNLOCKED" />
            <el-option label="已消耗" value="CONSUMED" />
            <el-option label="已过期" value="EXPIRED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格 -->
    <div class="table-card">
      <div class="table-header">
        <span class="table-title">库存锁定记录</span>
        <el-tag type="info" size="small">超卖防控 · 实时锁定</el-tag>
      </div>
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        size="small"
        style="width:100%"
      >
        <el-table-column prop="lockNo" label="锁定单号" width="180" />
        <el-table-column prop="docType" label="单据类型" width="110">
          <template #default="{ row }">
            <el-tag :type="docTypeTagMap[row.docType] || 'info'" size="small">
              {{ docTypeLabelMap[row.docType] || row.docType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="docNo" label="业务单号" width="180" />
        <el-table-column prop="productId" label="商品ID" width="90" />
        <el-table-column prop="warehouseId" label="仓库ID" width="90" />
        <el-table-column prop="lockQty" label="锁定数量" width="100" align="right">
          <template #default="{ row }">
            <span class="qty-value">{{ row.lockQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagMap[row.status]" size="small">
              {{ statusLabelMap[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="过期时间" width="160">
          <template #default="{ row }">
            <span :class="{ 'expire-warn': isExpiringSoon(row.expireTime) }">
              {{ row.expireTime || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="锁定时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'LOCKED'"
              type="warning"
              size="small"
              text
              @click="handleUnlock(row)"
            >释放</el-button>
            <el-button
              v-if="row.status === 'LOCKED'"
              type="danger"
              size="small"
              text
              @click="handleConsume(row)"
            >消耗</el-button>
            <el-button
              type="primary"
              size="small"
              text
              @click="handleViewDetail(row)"
            >详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 详情抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      title="锁定记录详情"
      size="480px"
      direction="rtl"
    >
      <div v-if="currentRow" class="detail-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="锁定单号">{{ currentRow.lockNo }}</el-descriptions-item>
          <el-descriptions-item label="单据类型">
            <el-tag :type="docTypeTagMap[currentRow.docType]" size="small">
              {{ docTypeLabelMap[currentRow.docType] || currentRow.docType }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="业务单号">{{ currentRow.docNo }}</el-descriptions-item>
          <el-descriptions-item label="商品ID">{{ currentRow.productId }}</el-descriptions-item>
          <el-descriptions-item label="仓库ID">{{ currentRow.warehouseId }}</el-descriptions-item>
          <el-descriptions-item label="法人主体ID">{{ currentRow.legalEntityId }}</el-descriptions-item>
          <el-descriptions-item label="锁定数量">
            <span class="qty-value">{{ currentRow.lockQty }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagMap[currentRow.status]" size="small">
              {{ statusLabelMap[currentRow.status] || currentRow.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="过期时间">{{ currentRow.expireTime || '无限制' }}</el-descriptions-item>
          <el-descriptions-item label="锁定时间">{{ currentRow.createTime }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentRow.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Lock, Warning, CircleCheck, Remove, Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ========== 枚举映射 ==========
const docTypeLabelMap: Record<string, string> = {
  SALES_ORDER: '销售订单',
  PRESALE_ORDER: '预售订单',
  TRANSFER: '调拨单'
}
const docTypeTagMap: Record<string, string> = {
  SALES_ORDER: 'primary',
  PRESALE_ORDER: 'warning',
  TRANSFER: 'info'
}
const statusLabelMap: Record<string, string> = {
  LOCKED: '锁定中',
  UNLOCKED: '已释放',
  CONSUMED: '已消耗',
  EXPIRED: '已过期'
}
const statusTagMap: Record<string, string> = {
  LOCKED: 'warning',
  UNLOCKED: 'info',
  CONSUMED: 'success',
  EXPIRED: 'danger'
}

// ========== 统计数据 ==========
const stats = reactive({
  totalLocked: 0,
  expiringSoon: 0,
  lockedQty: 0,
  oversellBlocked: 0
})

// ========== 搜索 ==========
const searchForm = reactive({
  orderNo: '',
  docType: '',
  status: ''
})

// ========== 表格 ==========
const loading = ref(false)
const tableData = ref<any[]>([])
const pagination = reactive({ current: 1, size: 20, total: 0 })

// ========== 详情 ==========
const drawerVisible = ref(false)
const currentRow = ref<any>(null)

// ========== 方法 ==========
const isExpiringSoon = (expireTime: string) => {
  if (!expireTime) return false
  const diff = new Date(expireTime).getTime() - Date.now()
  return diff > 0 && diff < 2 * 60 * 60 * 1000
}

const loadStats = async () => {
  try {
    const res = await request<any>({ url: '/inventory/stock-lock/expiring-soon', method: 'get', params: { hours: 2 } })
    const expiring = res.data || []
    stats.expiringSoon = expiring.length
    stats.lockedQty = expiring.reduce((s: number, r: any) => s + (r.lockQty || 0), 0)
  } catch {}
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.current,
      size: pagination.size
    }
    if (searchForm.docType) {
      const res = await request<any>({
        url: '/inventory/stock-lock/by-doc',
        method: 'get',
        params: { docType: searchForm.docType, docNo: searchForm.orderNo || '' }
      })
      const data = res.data
      if (Array.isArray(data)) {
        tableData.value = data
        pagination.total = data.length
        stats.totalLocked = data.filter((r: any) => r.status === 'LOCKED').length
      }
    } else if (searchForm.orderNo) {
      const res = await request<any>({
        url: `/inventory/stock-lock/order/${searchForm.orderNo}`,
        method: 'get'
      })
      if (res.data) {
        tableData.value = [res.data]
        pagination.total = 1
      } else {
        tableData.value = []
        pagination.total = 0
      }
    } else {
      // 默认查即将过期+锁定中的记录
      const res = await request<any>({
        url: '/inventory/stock-lock/expiring-soon',
        method: 'get',
        params: { hours: 720 }
      })
      const data = res.data || []
      const start = (pagination.current - 1) * pagination.size
      tableData.value = data.slice(start, start + pagination.size)
      pagination.total = data.length
      stats.totalLocked = data.filter((r: any) => r.status === 'LOCKED').length
      const lockedData = data.filter((r: any) => r.status === 'LOCKED')
      stats.lockedQty = lockedData.reduce((s: number, r: any) => s + (r.lockQty || 0), 0)
    }
  } catch (e: any) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.orderNo = ''
  searchForm.docType = ''
  searchForm.status = ''
  pagination.current = 1
  loadData()
}

const handleUnlock = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定释放锁定单号 ${row.lockNo} 的库存吗？`, '释放确认', {
      confirmButtonText: '确定释放',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({
      url: '/inventory/stock-lock/unlock',
      method: 'post',
      data: { lockNo: row.lockNo }
    })
    ElMessage.success('释放成功')
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(e?.message || '释放失败')
  }
}

const handleConsume = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定消耗锁定单号 ${row.lockNo} 的库存吗？此操作将减少实际库存。`, '消耗确认', {
      confirmButtonText: '确定消耗',
      cancelButtonText: '取消',
      type: 'danger'
    })
    await request({
      url: '/inventory/stock-lock/consume',
      method: 'post',
      data: { lockNo: row.lockNo }
    })
    ElMessage.success('消耗成功')
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(e?.message || '消耗失败')
  }
}

const handleViewDetail = (row: any) => {
  currentRow.value = row
  drawerVisible.value = true
}

onMounted(() => {
  loadStats()
  loadData()
})
</script>

<style scoped lang="scss">
.stocklock-container {
  padding: 0;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);

  .stat-icon {
    width: 44px;
    height: 44px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    flex-shrink: 0;

    &.blue   { background: rgba(64,158,255,0.12); color: #409eff; }
    &.orange { background: rgba(230,162,60,0.12); color: #e6a23c; }
    &.green  { background: rgba(103,194,58,0.12); color: #67c23a; }
    &.red    { background: rgba(245,108,108,0.12); color: #f56c6c; }
  }

  .stat-info {
    .stat-value {
      font-size: 22px;
      font-weight: 700;
      color: #1a2a4a;
      line-height: 1;
    }
    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.search-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.table-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);

  .table-header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 14px;

    .table-title {
      font-size: 15px;
      font-weight: 600;
      color: #1a2a4a;
    }
  }
}

.pagination {
  margin-top: 14px;
  justify-content: flex-end;
}

.qty-value {
  font-weight: 600;
  color: #e6a23c;
}

.expire-warn {
  color: #f56c6c;
  font-weight: 600;
}

.detail-content {
  padding: 10px 0;
}
</style>
