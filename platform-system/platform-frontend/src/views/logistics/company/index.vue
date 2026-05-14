<template>
  <div class="logistics-company">
    <el-card>
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="Company Name">
          <el-input v-model="queryForm.companyName" placeholder="Search by name" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon> Search
          </el-button>
          <el-button @click="handleReset">Reset</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" style="margin-top: 20px;">
        <el-table-column prop="companyCode" label="Code" width="120" />
        <el-table-column prop="companyName" label="Company Name" width="180" />
        <el-table-column prop="apiType" label="API Type" width="120" />
        <el-table-column label="Status" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'info'">
              {{ row.isEnabled ? 'Enabled' : 'Disabled' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="Sort" width="80" />
        <el-table-column prop="remark" label="Remark" min-width="200" show-overflow-tooltip />
        <el-table-column prop="updatedTime" label="Updated Time" width="180" />
        <el-table-column label="Actions" fixed="right" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">
              <el-icon><View /></el-icon> View
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailDialogVisible" title="Company Detail" width="600px">
      <el-descriptions v-if="currentCompany" :column="1" border>
        <el-descriptions-item label="Company Code">{{ currentCompany.companyCode }}</el-descriptions-item>
        <el-descriptions-item label="Company Name">{{ currentCompany.companyName }}</el-descriptions-item>
        <el-descriptions-item label="API Type">{{ currentCompany.apiType }}</el-descriptions-item>
        <el-descriptions-item label="API Key">{{ currentCompany.apiKey || 'N/A' }}</el-descriptions-item>
        <el-descriptions-item label="Tracking URL">
          <el-link :href="currentCompany.trackingUrlTemplate" target="_blank" type="primary">
            {{ currentCompany.trackingUrlTemplate || 'N/A' }}
          </el-link>
        </el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="currentCompany.isEnabled ? 'success' : 'info'">
            {{ currentCompany.isEnabled ? 'Enabled' : 'Disabled' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Sort Order">{{ currentCompany.sortOrder }}</el-descriptions-item>
        <el-descriptions-item label="Remark">{{ currentCompany.remark || 'N/A' }}</el-descriptions-item>
        <el-descriptions-item label="Created Time">{{ currentCompany.createdTime }}</el-descriptions-item>
        <el-descriptions-item label="Updated Time">{{ currentCompany.updatedTime }}</el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="detailDialogVisible = false">Close</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, View } from '@element-plus/icons-vue'
import { getCompanyPage, getCompanyDetail } from '@/api/logistics'
import type { LogisticsCompany } from '@/types'

// Query Form
const queryForm = ref({
  companyName: ''
})

// Pagination
const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

// Table
const loading = ref(false)
const tableData = ref<LogisticsCompany[]>([])

// Detail Dialog
const detailDialogVisible = ref(false)
const currentCompany = ref<LogisticsCompany | null>(null)

// Query
const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getCompanyPage({
      current: pagination.value.current,
      size: pagination.value.size,
      companyName: queryForm.value.companyName
    })
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records
      pagination.value.total = res.data.total
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to load data')
  } finally {
    loading.value = false
  }
}

// Reset
const handleReset = () => {
  queryForm.value.companyName = ''
  pagination.value.current = 1
  handleQuery()
}

// View Detail
const handleView = async (row: LogisticsCompany) => {
  if (!row.id) return
  
  try {
    const res = await getCompanyDetail(row.id)
    if (res.code === 200 && res.data) {
      currentCompany.value = res.data
      detailDialogVisible.value = true
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to load detail')
  }
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.logistics-company {
  padding: 20px;
}
</style>
