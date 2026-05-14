<template>
  <div class="supplier-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="供应商名称">
          <el-input
            v-model="searchForm.supplierName"
            placeholder="请输入供应商名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="供应商类型">
          <el-select
            v-model="searchForm.supplierType"
            placeholder="请选择类型"
            clearable
            style="width: 140px"
          >
            <el-option label="原料供应商" :value="1" />
            <el-option label="加工厂" :value="2" />
            <el-option label="其他" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="信用等级">
          <el-select
            v-model="searchForm.creditRating"
            placeholder="请选择"
            clearable
            style="width: 120px"
          >
            <el-option label="优秀" :value="1" />
            <el-option label="良好" :value="2" />
            <el-option label="一般" :value="3" />
            <el-option label="差" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 100px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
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

    <!-- 操作按钮 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>新增供应商
      </el-button>
      <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
        <el-icon><Delete /></el-icon>批量删除
      </el-button>
      <el-button type="success" :disabled="selectedIds.length === 0" @click="handleBatchEnable">
        <el-icon><CircleCheck /></el-icon>批量启用
      </el-button>
      <el-button type="warning" :disabled="selectedIds.length === 0" @click="handleBatchDisable">
        <el-icon><CircleClose /></el-icon>批量停用
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="supplierCode" label="供应商编码" width="150" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="供应商名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="supplierType" label="供应商类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.supplierType === 1" type="primary">原料供应商</el-tag>
            <el-tag v-else-if="row.supplierType === 2" type="warning">加工厂</el-tag>
            <el-tag v-else type="info">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="creditRating" label="信用等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.creditRating === 1" type="success">优秀</el-tag>
            <el-tag v-else-if="row.creditRating === 2" type="primary">良好</el-tag>
            <el-tag v-else-if="row.creditRating === 3" type="warning">一般</el-tag>
            <el-tag v-else-if="row.creditRating === 4" type="danger">差</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentTerms" label="付款条款" width="130" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="640px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="供应商名称" prop="supplierName">
              <el-input v-model="formData.supplierName" placeholder="请输入供应商名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商编码">
              <el-input v-model="formData.supplierCode" placeholder="留空则自动生成" :disabled="!!formData.id" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="供应商类型" prop="supplierType">
              <el-select v-model="formData.supplierType" placeholder="请选择" style="width:100%">
                <el-option label="原料供应商" :value="1" />
                <el-option label="加工厂" :value="2" />
                <el-option label="其他" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="信用等级">
              <el-select v-model="formData.creditRating" placeholder="请选择" style="width:100%">
                <el-option label="优秀" :value="1" />
                <el-option label="良好" :value="2" />
                <el-option label="一般" :value="3" />
                <el-option label="差" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系人">
              <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="联系地址">
          <el-input v-model="formData.contactAddress" placeholder="请输入联系地址" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开户行">
              <el-input v-model="formData.bankName" placeholder="请输入开户行" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="银行账号">
              <el-input v-model="formData.bankAccount" placeholder="请输入银行账号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="付款条款">
          <el-input v-model="formData.paymentTerms" placeholder="如：月结30天、货到付款等" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch
                v-model="formData.status"
                :active-value="1"
                :inactive-value="0"
                active-text="启用"
                inactive-text="停用"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Delete, CircleCheck, CircleClose
} from '@element-plus/icons-vue'
import axios from 'axios'

const BASE_URL = '/api'

// ==================== 状态 ====================
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const searchForm = reactive({
  supplierName: '',
  supplierType: null as number | null,
  creditRating: null as number | null,
  status: null as number | null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const formData = reactive({
  id: null as number | null,
  supplierCode: '',
  supplierName: '',
  supplierType: null as number | null,
  contactPerson: '',
  contactPhone: '',
  contactAddress: '',
  bankName: '',
  bankAccount: '',
  paymentTerms: '',
  creditRating: null as number | null,
  status: 1,
  remark: ''
})

const formRules = {
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  supplierType: [{ required: true, message: '请选择供应商类型', trigger: 'change' }]
}

// ==================== API 方法 ====================
const getToken = () => localStorage.getItem('token') || ''
const authHeaders = () => ({ Authorization: `Bearer ${getToken()}` })

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size
    }
    if (searchForm.supplierName) params.supplierName = searchForm.supplierName
    if (searchForm.supplierType !== null) params.supplierType = searchForm.supplierType
    if (searchForm.creditRating !== null) params.creditRating = searchForm.creditRating
    if (searchForm.status !== null) params.status = searchForm.status

    const res = await axios.get(`${BASE_URL}/masterdata/supplier/page`, {
      params,
      headers: authHeaders()
    })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records || []
      pagination.total = res.data.data.total || 0
    }
  } catch (e) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// ==================== 事件处理 ====================
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.supplierName = ''
  searchForm.supplierType = null
  searchForm.creditRating = null
  searchForm.status = null
  pagination.current = 1
  loadData()
}

const handleSelectionChange = (rows: any[]) => {
  selectedIds.value = rows.map(r => r.id)
}

const handleSizeChange = (val: number) => {
  pagination.size = val
  pagination.current = 1
  loadData()
}

const handleCurrentChange = (val: number) => {
  pagination.current = val
  loadData()
}

const resetForm = () => {
  formData.id = null
  formData.supplierCode = ''
  formData.supplierName = ''
  formData.supplierType = null
  formData.contactPerson = ''
  formData.contactPhone = ''
  formData.contactAddress = ''
  formData.bankName = ''
  formData.bankAccount = ''
  formData.paymentTerms = ''
  formData.creditRating = null
  formData.status = 1
  formData.remark = ''
}

const handleCreate = () => {
  resetForm()
  dialogTitle.value = '新增供应商'
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  Object.assign(formData, row)
  dialogTitle.value = '编辑供应商'
  dialogVisible.value = true
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    if (formData.id) {
      await axios.put(`${BASE_URL}/masterdata/supplier`, formData, { headers: authHeaders() })
      ElMessage.success('更新成功')
    } else {
      await axios.post(`${BASE_URL}/masterdata/supplier`, formData, { headers: authHeaders() })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确认删除供应商【${row.supplierName}】？`, '提示', { type: 'warning' })
  try {
    await axios.delete(`${BASE_URL}/masterdata/supplier/${row.id}`, { headers: authHeaders() })
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

const handleBatchDelete = async () => {
  await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条记录？`, '提示', { type: 'warning' })
  try {
    await axios.delete(`${BASE_URL}/masterdata/supplier/batch`, {
      data: selectedIds.value,
      headers: authHeaders()
    })
    ElMessage.success('批量删除成功')
    loadData()
  } catch (e) {
    ElMessage.error('批量删除失败')
  }
}

const handleToggleStatus = async (row: any) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '停用'
  await ElMessageBox.confirm(`确认${action}供应商【${row.supplierName}】？`, '提示', { type: 'warning' })
  try {
    await axios.put(
      `${BASE_URL}/masterdata/supplier/batch/status?status=${newStatus}`,
      [row.id],
      { headers: authHeaders() }
    )
    ElMessage.success(`${action}成功`)
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleBatchEnable = () => batchStatus(1)
const handleBatchDisable = () => batchStatus(0)

const batchStatus = async (status: number) => {
  const action = status === 1 ? '启用' : '停用'
  await ElMessageBox.confirm(`确认批量${action}选中的 ${selectedIds.value.length} 条记录？`, '提示', { type: 'warning' })
  try {
    await axios.put(
      `${BASE_URL}/masterdata/supplier/batch/status?status=${status}`,
      selectedIds.value,
      { headers: authHeaders() }
    )
    ElMessage.success(`批量${action}成功`)
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.supplier-container {
  padding: 0;

  .search-card {
    margin-bottom: 12px;
    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .toolbar-card {
    margin-bottom: 12px;
    :deep(.el-card__body) {
      padding: 12px 20px;
    }
  }

  .table-card {
    :deep(.el-card__body) {
      padding: 0;
    }
  }

  .pagination-wrapper {
    padding: 16px 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
