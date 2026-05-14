<template>
  <div class="quota-container">
    <!-- 操作区 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="活动ID">
          <el-input-number
            v-model="searchForm.activityId"
            :min="0"
            :controls="false"
            placeholder="筛选活动"
            style="width: 130px"
          />
        </el-form-item>
        <el-form-item label="仓库ID">
          <el-input-number
            v-model="searchForm.warehouseId"
            :min="0"
            :controls="false"
            placeholder="筛选仓库"
            style="width: 130px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
          <el-button @click="handleReconcile" :loading="reconciling">
            <el-icon><Finished /></el-icon> Redis对账
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 配额列表 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>虚拟仓配额列表</span>
          <el-button type="primary" size="small" @click="addDialogVisible = true">
            <el-icon><Plus /></el-icon> 追加配额
          </el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="warehouseId" label="仓库ID" width="90" align="center" />
        <el-table-column prop="productId" label="商品ID" width="90" align="center" />
        <el-table-column prop="activityId" label="活动ID" width="90" align="center" />
        <el-table-column prop="totalQuota" label="总配额" width="100" align="center" />
        <el-table-column prop="usedQuota" label="已使用" width="100" align="center">
          <template #default="{ row }">
            <span :class="{ 'used-high': row.usedQuota / row.totalQuota >= 0.8 }">
              {{ row.usedQuota }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="lockedQuota" label="锁定中" width="100" align="center" />
        <el-table-column label="可用配额" width="100" align="center">
          <template #default="{ row }">
            <span class="available" :class="{ 'low': availableQuota(row) <= 10 }">
              {{ availableQuota(row) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="使用率" width="150" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="calcPercent(row.usedQuota, row.totalQuota)"
              :color="progressColor(row.usedQuota, row.totalQuota)"
              :stroke-width="10"
            />
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="170" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openAddQuota(row)">追加配额</el-button>
            <el-button size="small" @click="openInitQuota(row)">重置配额</el-button>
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

    <!-- 节日模板卡片 -->
    <el-card shadow="never" class="template-card">
      <template #header>
        <span>节日活动模板</span>
        <el-select
          v-model="templateFilter"
          placeholder="全部类型"
          clearable
          size="small"
          style="width: 140px; margin-left: 12px"
          @change="loadFestivalTemplates"
        >
          <el-option label="民族节日" value="ETHNIC" />
          <el-option label="传统节日" value="TRADITIONAL" />
          <el-option label="购物节" value="SHOPPING" />
        </el-select>
      </template>
      <div class="festival-grid" v-if="festivalTemplates.length">
        <el-card
          v-for="t in festivalTemplates"
          :key="t.festivalCode"
          class="festival-item"
          shadow="hover"
        >
          <div class="festival-name">{{ t.festivalName }}</div>
          <div class="festival-code">{{ t.festivalCode }}</div>
          <el-divider style="margin: 8px 0" />
          <div class="festival-meta">
            <span>预售提前 {{ Math.abs(t.presaleStartOffset || 45) }} 天</span>
            <span>发货前 {{ Math.abs(t.shipStartOffset || 7) }} 天</span>
          </div>
          <div class="festival-region" v-if="t.regionTags">
            <el-tag size="small" type="warning">{{ t.regionTags }}</el-tag>
          </div>
        </el-card>
      </div>
      <el-empty v-else description="暂无节日模板数据" :image-size="80" />
    </el-card>

    <!-- 追加配额弹窗 -->
    <el-dialog v-model="addDialogVisible" :title="addForm.isInit ? '重置配额' : '追加配额'" width="480px">
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="仓库ID">
          <el-input-number v-model="addForm.warehouseId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商品ID">
          <el-input-number v-model="addForm.productId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="活动ID">
          <el-input-number v-model="addForm.activityId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="addForm.isInit ? '初始配额' : '追加数量'">
          <el-input-number v-model="addForm.qty" :min="1" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddOrInit" :loading="addSubmitting">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Finished, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const searchForm = reactive({
  activityId: undefined as number | undefined,
  warehouseId: undefined as number | undefined
})
const tableData = ref<any[]>([])
const loading = ref(false)
const reconciling = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })

const festivalTemplates = ref<any[]>([])
const templateFilter = ref('')

const addDialogVisible = ref(false)
const addSubmitting = ref(false)
const addForm = reactive({
  warehouseId: 1,
  productId: 1,
  activityId: 1,
  qty: 100,
  isInit: false
})

const availableQuota = (row: any) =>
  Math.max(0, (row.totalQuota || 0) - (row.usedQuota || 0) - (row.lockedQuota || 0))

const calcPercent = (used: number, total: number) => {
  if (!total) return 0
  return Math.min(Math.round((used / total) * 100), 100)
}
const progressColor = (used: number, total: number) => {
  const p = calcPercent(used, total)
  if (p >= 100) return '#f56c6c'
  if (p >= 80) return '#e6a23c'
  if (p >= 60) return '#409eff'
  return '#67c23a'
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.activityId) params.activityId = searchForm.activityId
    if (searchForm.warehouseId) params.warehouseId = searchForm.warehouseId
    const res = await request<any>({ url: '/presale/quota/page', method: 'get', params })
    if (res?.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch {
    ElMessage.error('加载配额数据失败')
  } finally {
    loading.value = false
  }
}

const loadFestivalTemplates = async () => {
  try {
    const params: any = {}
    if (templateFilter.value) params.festivalType = templateFilter.value
    const res = await request<any>({ url: '/presale/quota/festival/templates', method: 'get', params })
    festivalTemplates.value = res?.data || []
  } catch {}
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => {
  searchForm.activityId = undefined; searchForm.warehouseId = undefined
  pagination.current = 1; loadData()
}
const handleSizeChange = (size: number) => { pagination.size = size; pagination.current = 1; loadData() }
const handleCurrentChange = (page: number) => { pagination.current = page; loadData() }

const handleReconcile = async () => {
  reconciling.value = true
  try {
    await request({ url: '/presale/quota/reconcile', method: 'post' })
    ElMessage.success('Redis-DB对账完成')
    loadData()
  } catch {
    ElMessage.error('对账失败')
  } finally {
    reconciling.value = false
  }
}

const openAddQuota = (row: any) => {
  addForm.warehouseId = row.warehouseId
  addForm.productId = row.productId
  addForm.activityId = row.activityId
  addForm.qty = 100
  addForm.isInit = false
  addDialogVisible.value = true
}

const openInitQuota = (row: any) => {
  addForm.warehouseId = row.warehouseId
  addForm.productId = row.productId
  addForm.activityId = row.activityId
  addForm.qty = row.totalQuota || 100
  addForm.isInit = true
  addDialogVisible.value = true
}

const handleAddOrInit = async () => {
  addSubmitting.value = true
  try {
    const url = addForm.isInit ? '/presale/quota/init' : '/presale/quota/add'
    const params = {
      warehouseId: addForm.warehouseId,
      productId: addForm.productId,
      activityId: addForm.activityId,
      [addForm.isInit ? 'totalQty' : 'addQty']: addForm.qty
    }
    await request({ url, method: 'post', params })
    ElMessage.success(addForm.isInit ? '配额已重置' : '配额追加成功')
    addDialogVisible.value = false
    loadData()
  } catch {
    ElMessage.error('操作失败')
  } finally {
    addSubmitting.value = false
  }
}

onMounted(() => {
  loadData()
  loadFestivalTemplates()
})
</script>

<style scoped lang="scss">
.quota-container { padding: 20px; }
.search-card, .table-card, .template-card { margin-bottom: 16px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.pagination-container { margin-top: 20px; display: flex; justify-content: flex-end; }
.available {
  font-weight: 600; color: #67c23a;
  &.low { color: #f56c6c; }
}
.used-high { color: #e6a23c; font-weight: 600; }
.festival-grid {
  display: flex; flex-wrap: wrap; gap: 12px;
  .festival-item {
    width: 180px;
    .festival-name { font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 4px; }
    .festival-code { font-size: 12px; color: #909399; margin-bottom: 4px; }
    .festival-meta {
      display: flex; justify-content: space-between;
      font-size: 12px; color: #606266;
    }
    .festival-region { margin-top: 8px; }
  }
}
</style>
