<template>
  <div class="entity-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="主体名称">
          <el-input
            v-model="searchForm.entityName"
            placeholder="请输入法人主体名称"
            clearable
            style="width: 220px"
          />
        </el-form-item>
        <el-form-item label="主体类型">
          <el-select
            v-model="searchForm.entityType"
            placeholder="请选择类型"
            clearable
            style="width: 140px"
          >
            <el-option label="生产型" :value="1" />
            <el-option label="贸易型" :value="2" />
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
        <el-icon><Plus /></el-icon>新增法人主体
      </el-button>
      <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
        <el-icon><Delete /></el-icon>批量删除
      </el-button>
      <span class="total-tip" v-if="total > 0">共 {{ total }} 条记录</span>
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
        <el-table-column prop="entityCode" label="主体编码" width="140" show-overflow-tooltip />
        <el-table-column prop="entityName" label="法人主体名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="entityType" label="主体类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.entityType === 1" type="primary">生产型</el-tag>
            <el-tag v-else-if="row.entityType === 2" type="success">贸易型</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="taxNo" label="纳税人识别号" width="180" show-overflow-tooltip />
        <el-table-column prop="legalPerson" label="法定代表人" width="110" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="address" label="注册地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="620px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="110px"
        class="dialog-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="主体编码" prop="entityCode">
              <el-input
                v-model="formData.entityCode"
                placeholder="如：ENTITY001"
                :disabled="isEdit"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主体类型" prop="entityType">
              <el-select v-model="formData.entityType" placeholder="请选择" style="width: 100%">
                <el-option label="生产型" :value="1" />
                <el-option label="贸易型" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="法人主体名称" prop="entityName">
          <el-input v-model="formData.entityName" placeholder="请输入法人主体全称" clearable />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="纳税人识别号">
              <el-input v-model="formData.taxNo" placeholder="18位统一社会信用代码" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="法定代表人">
              <el-input v-model="formData.legalPerson" placeholder="请输入法定代表人" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="注册地址">
          <el-input v-model="formData.address" placeholder="请输入注册地址" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ isEdit ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import {
  Search,
  Refresh,
  Plus,
  Delete,
  Edit
} from '@element-plus/icons-vue'
import axios from 'axios'

const BASE_URL = '/api'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const dialogTitle = ref('新增法人主体')
const formRef = ref<FormInstance>()

const searchForm = reactive({
  entityName: '',
  entityType: null as number | null,
  status: null as number | null
})

const pagination = reactive({
  current: 1,
  size: 10
})

const formData = reactive({
  id: null as number | null,
  entityCode: '',
  entityName: '',
  entityType: null as number | null,
  taxNo: '',
  legalPerson: '',
  contactPhone: '',
  address: '',
  status: 1
})

const formRules = {
  entityCode: [
    { required: true, message: '请输入主体编码', trigger: 'blur' },
    { min: 2, max: 30, message: '长度在2到30个字符', trigger: 'blur' }
  ],
  entityName: [
    { required: true, message: '请输入法人主体名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在2到100个字符', trigger: 'blur' }
  ],
  entityType: [
    { required: true, message: '请选择主体类型', trigger: 'change' }
  ]
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size
    }
    if (searchForm.entityName) params.entityName = searchForm.entityName
    if (searchForm.entityType !== null) params.entityType = searchForm.entityType
    if (searchForm.status !== null) params.status = searchForm.status

    const res = await axios.get(`${BASE_URL}/system/entity/page`, { params })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    } else {
      ElMessage.error(res.data.message || '查询失败')
    }
  } catch (e: any) {
    ElMessage.error('网络请求失败：' + (e.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.entityName = ''
  searchForm.entityType = null
  searchForm.status = null
  pagination.current = 1
  loadData()
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  loadData()
}

const handleCurrentChange = (page: number) => {
  pagination.current = page
  loadData()
}

const handleSelectionChange = (rows: any[]) => {
  selectedIds.value = rows.map(r => r.id)
}

const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新增法人主体'
  resetFormData()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '编辑法人主体'
  Object.assign(formData, {
    id: row.id,
    entityCode: row.entityCode,
    entityName: row.entityName,
    entityType: row.entityType,
    taxNo: row.taxNo || '',
    legalPerson: row.legalPerson || '',
    contactPhone: row.contactPhone || '',
    address: row.address || '',
    status: row.status ?? 1
  })
  dialogVisible.value = true
}

const handleToggleStatus = async (row: any) => {
  const newStatus = row.status === 1 ? 0 : 1
  const label = newStatus === 1 ? '启用' : '停用'
  try {
    await ElMessageBox.confirm(`确定要${label}法人主体【${row.entityName}】吗？`, '提示', {
      type: 'warning'
    })
    const res = await axios.put(`${BASE_URL}/system/entity`, {
      id: row.id,
      entityCode: row.entityCode,
      entityName: row.entityName,
      entityType: row.entityType,
      status: newStatus
    })
    if (res.data.code === 200) {
      ElMessage.success(`${label}成功`)
      loadData()
    } else {
      ElMessage.error(res.data.message || `${label}失败`)
    }
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('操作失败：' + (e.message || ''))
  }
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除法人主体【${row.entityName}】吗？`, '警告', {
      type: 'warning',
      confirmButtonText: '确定删除',
      confirmButtonClass: 'el-button--danger'
    })
    const res = await axios.delete(`${BASE_URL}/system/entity/${row.id}`)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('删除失败：' + (e.message || ''))
  }
}

const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条记录吗？`, '警告', {
      type: 'warning'
    })
    const results = await Promise.all(
      selectedIds.value.map(id => axios.delete(`${BASE_URL}/system/entity/${id}`))
    )
    const successCount = results.filter(r => r.data.code === 200).length
    ElMessage.success(`成功删除 ${successCount} 条记录`)
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('批量删除失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      let res
      if (isEdit.value) {
        res = await axios.put(`${BASE_URL}/system/entity`, { ...formData })
      } else {
        res = await axios.post(`${BASE_URL}/system/entity`, { ...formData })
      }
      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.data.message || (isEdit.value ? '更新失败' : '创建失败'))
      }
    } catch (e: any) {
      ElMessage.error('请求失败：' + (e.message || ''))
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  resetFormData()
}

const resetFormData = () => {
  Object.assign(formData, {
    id: null,
    entityCode: '',
    entityName: '',
    entityType: null,
    taxNo: '',
    legalPerson: '',
    contactPhone: '',
    address: '',
    status: 1
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.entity-container {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.search-card :deep(.el-card__body) {
  padding: 16px 16px 0;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 0;
}

.toolbar-card :deep(.el-card__body) {
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.total-tip {
  margin-left: auto;
  font-size: 13px;
  color: #909399;
}

.table-card :deep(.el-card__body) {
  padding: 16px;
}

.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.dialog-form {
  padding: 0 10px;
}
</style>
