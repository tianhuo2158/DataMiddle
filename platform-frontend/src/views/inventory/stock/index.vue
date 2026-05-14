<template>
  <div class="stock-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.totalProducts ?? '-' }}</div>
            <div class="stat-label">商品种数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.totalAvailable ?? '-' }}</div>
            <div class="stat-label">可用总库存</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-warning" shadow="never">
          <div class="stat-item">
            <div class="stat-value warning">{{ statistics.lowStockCount ?? '-' }}</div>
            <div class="stat-label">低库存预警</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.totalWarehouses ?? '-' }}</div>
            <div class="stat-label">仓库数量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="商品编码">
          <el-input
            v-model="searchForm.productCode"
            placeholder="请输入商品编码"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item label="商品名称">
          <el-input
            v-model="searchForm.productName"
            placeholder="请输入商品名称"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="商品类型">
          <el-select
            v-model="searchForm.productType"
            placeholder="全部类型"
            clearable
            style="width: 130px"
          >
            <el-option label="原料" :value="1" />
            <el-option label="半成品" :value="2" />
            <el-option label="成品" :value="3" />
            <el-option label="耗材" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="预警状态">
          <el-select
            v-model="searchForm.alertType"
            placeholder="全部状态"
            clearable
            style="width: 130px"
          >
            <el-option label="正常" :value="0" />
            <el-option label="低库存" :value="1" />
            <el-option label="超库存" :value="2" />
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

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
      >
        <el-table-column prop="productCode" label="商品编码" min-width="130" show-overflow-tooltip />
        <el-table-column prop="productName" label="商品名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="productTypeName" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="productTypeTag(row.productType)">
              {{ row.productTypeName || row.productType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
        <el-table-column prop="unit" label="单位" width="70" align="center" />
        <el-table-column prop="availableQuantity" label="可用库存" width="100" align="center">
          <template #default="{ row }">
            <span :class="{ 'warning-text': row.alertStatus === 1, 'danger-text': row.alertStatus === 2 }">
              {{ row.availableQuantity ?? 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="lockedQuantity" label="锁定库存" width="100" align="center" />
        <el-table-column prop="inTransitQuantity" label="在途库存" width="100" align="center" />
        <el-table-column prop="totalQuantity" label="总库存" width="90" align="center" />
        <el-table-column prop="minStock" label="最小库存" width="100" align="center" />
        <el-table-column prop="maxStock" label="最大库存" width="100" align="center" />
        <el-table-column prop="alertStatus" label="预警状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag
              v-if="row.alertStatus === 0"
              type="success"
              size="small"
            >正常</el-tag>
            <el-tag
              v-else-if="row.alertStatus === 1"
              type="warning"
              size="small"
            >低库存</el-tag>
            <el-tag
              v-else-if="row.alertStatus === 2"
              type="danger"
              size="small"
            >超库存</el-tag>
            <el-tag v-else type="info" size="small">-</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="170" align="center" />
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'
import type { StockVO } from '@/types/system'

const searchForm = reactive({
  productCode: '',
  productName: '',
  productType: undefined as number | undefined,
  alertType: undefined as number | undefined
})

const tableData = ref<StockVO[]>([])
const loading = ref(false)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const statistics = reactive({
  totalProducts: undefined as number | undefined,
  totalAvailable: undefined as number | undefined,
  lowStockCount: undefined as number | undefined,
  totalWarehouses: undefined as number | undefined
})

const productTypeTag = (type: string | number) => {
  const map: Record<string, string> = { '1': 'success', '2': 'warning', '3': '', '4': 'info' }
  return (map[String(type)] ?? 'info') as any
}

const loadStatistics = async () => {
  try {
    const res = await request<any>({ url: '/inventory/stock/statistics', method: 'get', params: {} })
    if (res && res.data) {
      const d = res.data
      statistics.totalProducts = d.totalProducts ?? d.productCount
      statistics.totalAvailable = d.totalAvailableQuantity ?? d.totalAvailable
      statistics.lowStockCount = d.lowStockCount ?? d.alertCount
      statistics.totalWarehouses = d.warehouseCount ?? d.totalWarehouses
    }
  } catch {}
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size
    }
    if (searchForm.productCode) params.productCode = searchForm.productCode
    if (searchForm.productName) params.productName = searchForm.productName
    if (searchForm.productType !== undefined) params.productType = searchForm.productType
    if (searchForm.alertType !== undefined) params.alertType = searchForm.alertType

    const res = await request<any>({ url: '/inventory/stock/page', method: 'get', params })
    if (res && res.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载库存数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.productCode = ''
  searchForm.productName = ''
  searchForm.productType = undefined
  searchForm.alertType = undefined
  pagination.current = 1
  loadData()
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  loadData()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadData()
}

onMounted(() => {
  loadStatistics()
  loadData()
})
</script>

<style scoped lang="scss">
.stock-container {
  padding: 20px;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  .stat-item {
    text-align: center;
    padding: 8px 0;

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #409eff;
      line-height: 1.2;

      &.warning {
        color: #e6a23c;
      }
    }

    .stat-label {
      font-size: 13px;
      color: #909399;
      margin-top: 6px;
    }
  }
}

.search-card,
.table-card {
  margin-bottom: 16px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.warning-text {
  color: #e6a23c;
  font-weight: 600;
}

.danger-text {
  color: #f56c6c;
  font-weight: 600;
}
</style>
