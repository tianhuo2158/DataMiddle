<template>
  <div class="records-container">
    <!-- 搜索区 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="仓库ID">
          <el-input-number
            v-model="searchForm.warehouseId"
            :min="0" :controls="false"
            placeholder="筛选仓库"
            style="width: 130px"
            clearable
          />
        </el-form-item>
        <el-form-item label="商品ID">
          <el-input-number
            v-model="searchForm.productId"
            :min="0" :controls="false"
            placeholder="筛选商品"
            style="width: 130px"
            clearable
          />
        </el-form-item>
        <el-form-item label="活动ID">
          <el-input-number
            v-model="searchForm.activityId"
            :min="0" :controls="false"
            placeholder="筛选活动"
            style="width: 130px"
            clearable
          />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.opType" placeholder="全部" clearable style="width: 130px">
            <el-option label="预售扣减" value="DEDUCT" />
            <el-option label="取消释放" value="RELEASE" />
            <el-option label="尾款确认" value="CONFIRM" />
            <el-option label="追加配额" value="ADD" />
            <el-option label="初始化" value="INIT" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
          <el-button type="success" plain @click="exportRecords">
            <el-icon><Download /></el-icon> 导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item deduct">
            <div class="stat-icon"><el-icon size="28"><ArrowDown /></el-icon></div>
            <div class="stat-info">
              <div class="stat-num">{{ stats.deductCount }}</div>
              <div class="stat-label">扣减次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item release">
            <div class="stat-icon"><el-icon size="28"><ArrowUp /></el-icon></div>
            <div class="stat-info">
              <div class="stat-num">{{ stats.releaseCount }}</div>
              <div class="stat-label">释放次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item confirm">
            <div class="stat-icon"><el-icon size="28"><Check /></el-icon></div>
            <div class="stat-info">
              <div class="stat-num">{{ stats.confirmCount }}</div>
              <div class="stat-label">确认消费</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item add">
            <div class="stat-icon"><el-icon size="28"><Plus /></el-icon></div>
            <div class="stat-info">
              <div class="stat-num">{{ stats.addCount }}</div>
              <div class="stat-label">追加次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 流水列表 -->
    <el-card shadow="never" style="margin-top: 16px">
      <template #header>
        <div class="card-header">
          <span class="title">配额操作流水</span>
          <el-tag type="info" size="small">共 {{ total }} 条记录</el-tag>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        row-class-name="table-row"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="warehouseId" label="仓库ID" width="90" align="center" />
        <el-table-column prop="productId" label="商品ID" width="90" align="center" />
        <el-table-column prop="activityId" label="活动ID" width="90" align="center" />
        <el-table-column label="操作类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="opTypeTag(row.opType)" size="small" effect="light">
              {{ opTypeLabel(row.opType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="变动数量" width="100" align="center">
          <template #default="{ row }">
            <span :class="row.changeQty >= 0 ? 'qty-up' : 'qty-down'">
              {{ row.changeQty >= 0 ? '+' + row.changeQty : row.changeQty }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="变动前" prop="beforeQty" width="90" align="center">
          <template #default="{ row }">
            <span v-if="row.beforeQty != null && row.beforeQty >= 0">{{ row.beforeQty }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="变动后" prop="afterQty" width="90" align="center">
          <template #default="{ row }">
            <span v-if="row.afterQty != null && row.afterQty >= 0">{{ row.afterQty }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="bizOrderNo" label="业务单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="operator" label="操作人" width="100" align="center" />
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column prop="createTime" label="操作时间" width="170" align="center" />
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[20, 50, 100, 200]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search, Refresh, Download,
  ArrowDown, ArrowUp, Check, Plus
} from '@element-plus/icons-vue'
import axios from 'axios'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)

const searchForm = reactive({
  warehouseId: undefined as number | undefined,
  productId: undefined as number | undefined,
  activityId: undefined as number | undefined,
  opType: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 20
})

// 统计数据（当前页汇总）
const stats = computed(() => {
  const all = tableData.value
  return {
    deductCount: all.filter(r => r.opType === 'DEDUCT').length,
    releaseCount: all.filter(r => r.opType === 'RELEASE').length,
    confirmCount: all.filter(r => r.opType === 'CONFIRM').length,
    addCount: all.filter(r => r.opType === 'ADD' || r.opType === 'INIT').length
  }
})

function opTypeLabel(type: string) {
  const map: Record<string, string> = {
    DEDUCT: '预售扣减',
    RELEASE: '取消释放',
    CONFIRM: '尾款确认',
    ADD: '追加配额',
    INIT: '初始化'
  }
  return map[type] || type
}

function opTypeTag(type: string) {
  const map: Record<string, string> = {
    DEDUCT: 'danger',
    RELEASE: 'success',
    CONFIRM: 'warning',
    ADD: 'primary',
    INIT: 'info'
  }
  return map[type] || ''
}

async function loadData() {
  loading.value = true
  try {
    const params: any = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (searchForm.warehouseId) params.warehouseId = searchForm.warehouseId
    if (searchForm.productId) params.productId = searchForm.productId
    if (searchForm.activityId) params.activityId = searchForm.activityId
    if (searchForm.opType) params.opType = searchForm.opType

    const res = await axios.get('/api/presale/quota/logs/page', { params })
    if (res.data?.code === 200) {
      tableData.value = res.data.data?.records || []
      total.value = res.data.data?.total || 0
    } else {
      ElMessage.error(res.data?.message || '查询失败')
    }
  } catch (e: any) {
    ElMessage.error('请求异常：' + (e.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.pageNum = 1
  loadData()
}

function handleReset() {
  searchForm.warehouseId = undefined
  searchForm.productId = undefined
  searchForm.activityId = undefined
  searchForm.opType = ''
  pagination.pageNum = 1
  loadData()
}

function handlePageChange(page: number) {
  pagination.pageNum = page
  loadData()
}

function handleSizeChange(size: number) {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadData()
}

function exportRecords() {
  const params = new URLSearchParams()
  params.append('pageNum', '1')
  params.append('pageSize', '99999')
  if (searchForm.warehouseId) params.append('warehouseId', String(searchForm.warehouseId))
  if (searchForm.productId) params.append('productId', String(searchForm.productId))
  if (searchForm.activityId) params.append('activityId', String(searchForm.activityId))
  if (searchForm.opType) params.append('opType', searchForm.opType)
  // 触发后端导出（简单方案：复用查询接口，由用户自行复制 or 后续完善）
  ElMessage.info('导出功能：当前版本请使用浏览器开发者工具复制数据，后续支持 Excel 导出')
}

onMounted(loadData)
</script>

<style scoped>
.records-container {
  padding: 16px;
}

.search-card {
  margin-bottom: 16px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 8px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 4px 0;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.deduct .stat-icon  { background: linear-gradient(135deg, #f56c6c, #e74c3c); }
.release .stat-icon { background: linear-gradient(135deg, #67c23a, #27ae60); }
.confirm .stat-icon { background: linear-gradient(135deg, #e6a23c, #d68910); }
.add .stat-icon     { background: linear-gradient(135deg, #409eff, #2980b9); }

.stat-num {
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title {
  font-weight: 600;
  font-size: 15px;
}

.qty-up {
  color: #67c23a;
  font-weight: 600;
}

.qty-down {
  color: #f56c6c;
  font-weight: 600;
}

.text-muted {
  color: #c0c4cc;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
