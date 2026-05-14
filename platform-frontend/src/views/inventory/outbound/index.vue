<template>
  <div class="outbound-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
            style="width: 130px"
          >
            <el-option label="待审核" value="PENDING" />
            <el-option label="已审核" value="AUDITED" />
            <el-option label="已出库" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计信息 -->
    <el-card class="stat-card" shadow="never" v-if="statistics">
      <el-row :gutter="20">
        <el-col :span="6" v-for="(val, key) in statistics" :key="key">
          <div class="stat-item">
            <span class="stat-value">{{ val }}</span>
            <span class="stat-key">{{ key }}</span>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="outboundNo" label="出库单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="orderId" label="关联订单ID" width="120" align="center" />
        <el-table-column prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="outboundUser" label="出库操作员" width="120" show-overflow-tooltip />
        <el-table-column prop="outboundTime" label="出库时间" width="170" align="center" />
        <el-table-column prop="createTime" label="创建时间" width="170" align="center" />
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="success"
              link
              @click="handleAudit(row, true)"
            >
              <el-icon><Check /></el-icon>
              审核
            </el-button>
            <el-button
              v-if="row.status === 'AUDITED'"
              type="warning"
              link
              @click="handleConfirm(row)"
            >
              <el-icon><Upload /></el-icon>
              确认出库
            </el-button>
            <el-button
              v-if="['PENDING', 'AUDITED'].includes(row.status)"
              type="danger"
              link
              @click="handleCancel(row)"
            >
              <el-icon><Close /></el-icon>
              取消
            </el-button>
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="出库单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentDetail">
        <el-descriptions-item label="出库单号">{{ currentDetail.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(currentDetail.status)" size="small">
            {{ statusLabel(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联订单">{{ currentDetail.orderId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ currentDetail.warehouseName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出库操作员">{{ currentDetail.outboundUser || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出库时间">{{ currentDetail.outboundTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentDetail.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Check, Upload, Close } from '@element-plus/icons-vue'
import request from '@/utils/request'
import type { SalesOutbound } from '@/types/system'

const searchForm = reactive({ status: '' })
const tableData = ref<SalesOutbound[]>([])
const loading = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })
const detailDialogVisible = ref(false)
const currentDetail = ref<SalesOutbound | null>(null)
const statistics = ref<Record<string, any> | null>(null)

const statusLabel = (s: string) => {
  const map: Record<string, string> = {
    PENDING: '待审核', AUDITED: '已审核', COMPLETED: '已出库', CANCELLED: '已取消'
  }
  return map[s] || s
}
const statusType = (s: string): any => {
  const map: Record<string, string> = {
    PENDING: 'warning', AUDITED: 'primary', COMPLETED: 'success', CANCELLED: 'info'
  }
  return map[s] || ''
}

const loadStatistics = async () => {
  try {
    const res = await request<any>({ url: '/sales/outbound/statistics', method: 'get' })
    if (res && res.data) statistics.value = res.data
  } catch {}
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: pagination.current, size: pagination.size }
    if (searchForm.status) params.status = searchForm.status
    const res = await request<any>({ url: '/sales/outbound/page', method: 'get', params })
    if (res && res.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.status = ''; pagination.current = 1; loadData() }
const handleSizeChange = (size: number) => { pagination.size = size; pagination.current = 1; loadData() }
const handleCurrentChange = (cur: number) => { pagination.current = cur; loadData() }

const handleDetail = async (row: SalesOutbound) => {
  try {
    const res = await request<SalesOutbound>({ url: `/sales/outbound/detail/${row.id}`, method: 'get' })
    currentDetail.value = res.data
    detailDialogVisible.value = true
  } catch {
    ElMessage.error('获取详情失败')
  }
}

const handleAudit = async (row: SalesOutbound, approved: boolean) => {
  try {
    await ElMessageBox.confirm('确定审核通过该出库单？', '审核确认', {
      confirmButtonText: '通过', cancelButtonText: '取消', type: 'warning'
    })
    await request({
      url: `/sales/outbound/audit/${row.id}`,
      method: 'post',
      data: { approved, auditUser: '管理员' }
    })
    ElMessage.success('审核成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('审核失败')
  }
}

const handleConfirm = async (row: SalesOutbound) => {
  try {
    await ElMessageBox.confirm('确定执行出库操作？', '确认出库', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await request({
      url: `/sales/outbound/confirm/${row.id}`,
      method: 'post',
      data: { outboundUser: '管理员' }
    })
    ElMessage.success('出库成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

const handleCancel = async (row: SalesOutbound) => {
  try {
    await ElMessageBox.confirm('确定取消该出库单？', '取消确认', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await request({ url: `/sales/outbound/cancel/${row.id}`, method: 'post' })
    ElMessage.success('取消成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('取消失败')
  }
}

onMounted(() => {
  loadStatistics()
  loadData()
})
</script>

<style scoped lang="scss">
.outbound-container {
  padding: 20px;
}

.search-card,
.stat-card,
.table-card {
  margin-bottom: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px;

  .stat-value {
    font-size: 22px;
    font-weight: 700;
    color: #409eff;
  }

  .stat-key {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
