<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="公司名称">
          <el-input v-model="searchForm.companyName" placeholder="请输入公司名称" clearable style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表区域 -->
    <el-card class="table-card">
      <template #header>
        <span>物流公司列表</span>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="companyCode" label="公司编码" width="120" />
        <el-table-column prop="companyName" label="公司名称" min-width="150" />
        <el-table-column prop="apiType" label="API类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.apiType === 'KDNIAO' ? 'primary' : row.apiType === 'TAOBAO' ? 'success' : 'info'">
              {{ row.apiType || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="trackingUrlTemplate" label="跟踪URL模板" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="isEnabled" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled === 1 ? 'success' : 'danger'">
              {{ row.isEnabled === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="物流公司详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="公司编码">{{ currentRow.companyCode }}</el-descriptions-item>
        <el-descriptions-item label="公司名称">{{ currentRow.companyName }}</el-descriptions-item>
        <el-descriptions-item label="API类型">{{ currentRow.apiType }}</el-descriptions-item>
        <el-descriptions-item label="排序">{{ currentRow.sortOrder }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentRow.isEnabled === 1 ? 'success' : 'danger'">
            {{ currentRow.isEnabled === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="跟踪URL" :span="2">{{ currentRow.trackingUrlTemplate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const tableData = ref<any[]>([])
const detailVisible = ref(false)
const currentRow = ref<any>({})

const searchForm = reactive({ companyName: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size,
    }
    if (searchForm.companyName) params.companyName = searchForm.companyName
    const res = await axios.get('/api/logistics/company/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || []
      pagination.total = page.total || 0
    }
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.companyName = ''; pagination.current = 1; loadData() }
const handleView = async (row: any) => {
  try {
    const res = await axios.get(`/api/logistics/company/${row.id}`)
    if (res.data.code === 200) {
      currentRow.value = res.data.data
      detailVisible.value = true
    }
  } catch (e) {
    ElMessage.error('查询失败')
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.table-card { }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
