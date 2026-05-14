<template>
  <div class="page-container">
    <!-- 查询方式切换 -->
    <el-card class="search-card">
      <el-tabs v-model="queryMode" @tab-change="handleTabChange">
        <el-tab-pane label="按批次号查询" name="batch" />
        <el-tab-pane label="按商品查询" name="product" />
        <el-tab-pane label="按单据查询" name="doc" />
        <el-tab-pane label="质量统计" name="statistics" />
      </el-tabs>

      <!-- 按批次号 -->
      <el-form v-if="queryMode === 'batch'" inline>
        <el-form-item label="批次号">
          <el-input v-model="batchQuery.batchNo" placeholder="请输入批次号" clearable style="width:220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="queryByBatch" :loading="loading">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 按商品 -->
      <el-form v-if="queryMode === 'product'" inline>
        <el-form-item label="商品ID">
          <el-input-number v-model="productQuery.productId" :min="1" style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="queryByProduct" :loading="loading">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 按单据 -->
      <el-form v-if="queryMode === 'doc'" inline>
        <el-form-item label="单据类型">
          <el-input v-model="docQuery.docType" placeholder="如：PURCHASE_ORDER" style="width:180px" />
        </el-form-item>
        <el-form-item label="单据号">
          <el-input v-model="docQuery.docNo" placeholder="单据号" clearable style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="queryByDoc" :loading="loading">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 质量统计 -->
      <el-form v-if="queryMode === 'statistics'" inline>
        <el-form-item label="开始日期">
          <el-date-picker v-model="statQuery.startDate" type="date" value-format="YYYY-MM-DD" style="width:160px" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="statQuery.endDate" type="date" value-format="YYYY-MM-DD" style="width:160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="queryStatistics" :loading="loading">统计</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计数据卡片 -->
    <template v-if="queryMode === 'statistics' && statisticsData">
      <el-row :gutter="16" style="margin-bottom:16px">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="总质检次数" :value="statisticsData.totalCount || 0" />
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="合格次数" :value="statisticsData.qualifiedCount || 0">
              <template #suffix><span style="color:#67c23a;font-size:12px"> 次</span></template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="不合格次数" :value="statisticsData.unqualifiedCount || 0">
              <template #suffix><span style="color:#f56c6c;font-size:12px"> 次</span></template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="合格率" :value="statisticsData.qualifyRate || 0" :precision="1" suffix="%" />
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- 追溯结果列表 -->
    <el-card v-if="queryMode !== 'statistics'" class="table-card">
      <template #header>
        <span>追溯记录（{{ traceList.length }} 条）</span>
      </template>

      <el-empty v-if="!traceList.length && !loading" description="暂无数据，请输入条件查询" />

      <el-table v-else :data="traceList" v-loading="loading" border stripe>
        <el-table-column prop="traceNo" label="追溯编号" width="170" />
        <el-table-column prop="productCode" label="商品编码" width="120" />
        <el-table-column prop="productName" label="商品名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="batchNo" label="批次号" width="130" />
        <el-table-column prop="traceType" label="追溯类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="traceTypeTag(row.traceType)">
              {{ { 1:'质检记录', 2:'不合格', 3:'返工记录', 4:'报废记录' }[row.traceType] || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="relatedDocType" label="关联单据类型" width="130" />
        <el-table-column prop="relatedDocNo" label="关联单据号" width="150" />
        <el-table-column prop="quantity" label="数量" width="90" align="right" />
        <el-table-column prop="result" label="结果" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.result === '合格' || row.result === 'PASS' ? 'success' : row.result ? 'danger' : 'info'">
              {{ row.result || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="90" />
        <el-table-column prop="operationTime" label="操作时间" width="155">
          <template #default="{ row }">{{ formatTime(row.operationTime) }}</template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
      </el-table>
    </el-card>

    <!-- 统计详情表格 -->
    <el-card v-if="queryMode === 'statistics' && statisticsData && statisticsData.details" class="table-card">
      <template #header><span>分类统计明细</span></template>
      <el-table :data="statisticsData.details" border stripe>
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="totalCount" label="质检次数" width="90" align="right" />
        <el-table-column prop="qualifiedCount" label="合格次数" width="90" align="right">
          <template #default="{ row }"><span style="color:#67c23a">{{ row.qualifiedCount }}</span></template>
        </el-table-column>
        <el-table-column prop="unqualifiedCount" label="不合格" width="80" align="right">
          <template #default="{ row }"><span style="color:#f56c6c">{{ row.unqualifiedCount }}</span></template>
        </el-table-column>
        <el-table-column label="合格率" width="100" align="right">
          <template #default="{ row }">
            <el-progress :percentage="row.qualifyRate || 0" :stroke-width="6" />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const queryMode = ref('batch')
const traceList = ref<any[]>([])
const statisticsData = ref<any>(null)

const batchQuery = reactive({ batchNo: '' })
const productQuery = reactive({ productId: null as number | null })
const docQuery = reactive({ docType: '', docNo: '' })
const statQuery = reactive({ startDate: '', endDate: '' })

const traceTypeTag = (t: number) => ({ 1: 'primary', 2: 'danger', 3: 'warning', 4: 'info' }[t] || 'info') as any
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const handleTabChange = () => {
  traceList.value = []
  statisticsData.value = null
}

const queryByBatch = async () => {
  if (!batchQuery.batchNo) { ElMessage.warning('请输入批次号'); return }
  loading.value = true
  try {
    const res = await axios.get('/api/quality/trace/by-batch', { params: { batchNo: batchQuery.batchNo } })
    if (res.data.code === 200) traceList.value = res.data.data || []
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('查询失败') }
  finally { loading.value = false }
}

const queryByProduct = async () => {
  if (!productQuery.productId) { ElMessage.warning('请输入商品ID'); return }
  loading.value = true
  try {
    const res = await axios.get('/api/quality/trace/by-product', { params: { productId: productQuery.productId } })
    if (res.data.code === 200) traceList.value = res.data.data || []
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('查询失败') }
  finally { loading.value = false }
}

const queryByDoc = async () => {
  if (!docQuery.docType || !docQuery.docNo) { ElMessage.warning('请输入单据类型和单据号'); return }
  loading.value = true
  try {
    const res = await axios.get('/api/quality/trace/by-doc', { params: { docType: docQuery.docType, docNo: docQuery.docNo } })
    if (res.data.code === 200) traceList.value = res.data.data || []
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('查询失败') }
  finally { loading.value = false }
}

const queryStatistics = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (statQuery.startDate) params.startDate = statQuery.startDate
    if (statQuery.endDate) params.endDate = statQuery.endDate
    const res = await axios.get('/api/quality/trace/statistics', { params })
    if (res.data.code === 200) statisticsData.value = res.data.data
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('查询失败') }
  finally { loading.value = false }
}
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.table-card { margin-bottom: 16px; }
.stat-card { text-align: center; }
</style>
