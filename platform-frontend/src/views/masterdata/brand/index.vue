<template>
  <div class="brand-container">
    <!-- 搜索 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="品牌名称">
          <el-input v-model="searchForm.brandName" placeholder="请输入品牌名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 130px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 工具栏 -->
    <el-card class="toolbar-card" shadow="never">
      <div class="toolbar-content">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>新增品牌
        </el-button>
        <el-button
          :disabled="selectedIds.length === 0"
          @click="handleBatchEnable(1)"
        >批量启用</el-button>
        <el-button
          :disabled="selectedIds.length === 0"
          @click="handleBatchEnable(0)"
        >批量禁用</el-button>
      </div>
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
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="brandCode" label="品牌编码" width="130" />
        <el-table-column label="品牌Logo" width="90" align="center">
          <template #default="{ row }">
            <el-avatar
              v-if="row.brandLogo"
              :src="row.brandLogo"
              shape="square"
              :size="40"
            />
            <el-icon v-else size="28" color="#ccc"><Picture /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="brandName" label="品牌名称" min-width="140" />
        <el-table-column prop="website" label="官网" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <a v-if="row.website" :href="row.website" target="_blank" class="link">{{ row.website }}</a>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
        <el-table-column label="操作" width="140" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="品牌编码" prop="brandCode">
          <el-input v-model="form.brandCode" placeholder="请输入品牌编码" />
        </el-form-item>
        <el-form-item label="品牌名称" prop="brandName">
          <el-input v-model="form.brandName" placeholder="请输入品牌名称" />
        </el-form-item>
        <el-form-item label="品牌Logo">
          <el-input v-model="form.brandLogo" placeholder="Logo图片URL" />
          <el-avatar
            v-if="form.brandLogo"
            :src="form.brandLogo"
            shape="square"
            :size="60"
            style="margin-top:8px"
          />
        </el-form-item>
        <el-form-item label="官网">
          <el-input v-model="form.website" placeholder="官网链接（选填）" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" style="width:120px" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="品牌描述（选填）" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Picture } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE_URL = '/api/masterdata/brand'

const loading = ref(false)
const tableData = ref([])
const selectedIds = ref([])
const searchForm = reactive({ brandName: '', status: null })
const pagination = reactive({ current: 1, size: 10, total: 0 })

const dialogVisible = ref(false)
const dialogTitle = ref('新增品牌')
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  brandCode: '',
  brandName: '',
  brandLogo: '',
  website: '',
  sortOrder: 0,
  description: '',
  status: 1
})

const rules = {
  brandCode: [{ required: true, message: '请输入品牌编码', trigger: 'blur' }],
  brandName: [{ required: true, message: '请输入品牌名称', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      brandName: searchForm.brandName || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined
    }
    const res = await axios.get(BASE_URL + '/page', { params })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records || []
      pagination.total = res.data.data.total || 0
    }
  } catch (e) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  fetchData()
}

function handleReset() {
  searchForm.brandName = ''
  searchForm.status = null
  handleSearch()
}

function handleSelectionChange(rows) {
  selectedIds.value = rows.map(r => r.id)
}

function handleCreate() {
  dialogTitle.value = '新增品牌'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑品牌'
  resetForm()
  form.id = row.id
  form.brandCode = row.brandCode
  form.brandName = row.brandName
  form.brandLogo = row.brandLogo || ''
  form.website = row.website || ''
  form.sortOrder = row.sortOrder || 0
  form.description = row.description || ''
  form.status = row.status
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除品牌「${row.brandName}」？`, '提示', { type: 'warning' })
  try {
    const res = await axios.delete(`${BASE_URL}/${row.id}`)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchData()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleStatusChange(row) {
  try {
    const res = await axios.put(BASE_URL + '/batch/status', [row.id], { params: { status: row.status } })
    if (res.data.code === 200) {
      ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
    } else {
      row.status = row.status === 1 ? 0 : 1
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

async function handleBatchEnable(status) {
  const label = status === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确认批量${label}选中的 ${selectedIds.value.length} 个品牌？`, '提示', { type: 'warning' })
  try {
    const res = await axios.put(BASE_URL + '/batch/status', selectedIds.value, { params: { status } })
    if (res.data.code === 200) {
      ElMessage.success('操作成功')
      fetchData()
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...form }
    let res
    if (form.id) {
      res = await axios.put(BASE_URL, payload)
    } else {
      res = await axios.post(BASE_URL, payload)
    }
    if (res.data.code === 200) {
      ElMessage.success(form.id ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

function resetForm() {
  form.id = null
  form.brandCode = ''
  form.brandName = ''
  form.brandLogo = ''
  form.website = ''
  form.sortOrder = 0
  form.description = ''
  form.status = 1
  formRef.value?.clearValidate()
}

onMounted(fetchData)
</script>

<style scoped>
.brand-container { padding: 0; }
.search-card { margin-bottom: 12px; }
.toolbar-card { margin-bottom: 12px; }
.toolbar-content { display: flex; gap: 8px; align-items: center; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
.link { color: #409eff; text-decoration: none; }
.link:hover { text-decoration: underline; }
</style>
