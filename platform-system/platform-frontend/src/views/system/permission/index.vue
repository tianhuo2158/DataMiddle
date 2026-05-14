<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>权限管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增权限
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="权限名称">
          <el-input 
            v-model="queryParams.permissionName" 
            placeholder="请输入权限名称" 
            clearable 
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="权限代码">
          <el-input 
            v-model="queryParams.permissionCode" 
            placeholder="请输入权限代码" 
            clearable 
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.permissionType" placeholder="请选择类型" clearable>
            <el-option label="菜单" value="menu" />
            <el-option label="按钮" value="button" />
            <el-option label="数据" value="data" />
            <el-option label="接口" value="api" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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

      <!-- 权限表格 -->
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="permissionName" label="权限名称" width="200" />
        <el-table-column prop="permissionCode" label="权限代码" width="200" />
        <el-table-column prop="permissionType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag 
              :type="getPermissionTypeTag(row.permissionType)"
              effect="plain"
            >
              {{ getPermissionTypeLabel(row.permissionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="200" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px"
        @size-change="loadPermissionList"
        @current-change="loadPermissionList"
      />
    </el-card>

    <!-- 新增/编辑权限对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="permissionFormRef"
        :model="permissionForm"
        :rules="permissionRules"
        label-width="140px"
      >
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="permissionForm.permissionName" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item label="权限代码" prop="permissionCode">
          <el-input 
            v-model="permissionForm.permissionCode" 
            placeholder="请输入权限代码（如 user:create）" 
          />
        </el-form-item>
        <el-form-item label="权限类型" prop="permissionType">
          <el-select v-model="permissionForm.permissionType" placeholder="请选择类型" style="width: 100%">
            <el-option label="菜单" value="menu">
              <span style="float: left">菜单</span>
              <span style="float: right; color: var(--el-text-color-secondary); font-size: 13px">
                页面导航权限
              </span>
            </el-option>
            <el-option label="按钮" value="button">
              <span style="float: left">按钮</span>
              <span style="float: right; color: var(--el-text-color-secondary); font-size: 13px">
                按钮操作权限
              </span>
            </el-option>
            <el-option label="数据" value="data">
              <span style="float: left">数据</span>
              <span style="float: right; color: var(--el-text-color-secondary); font-size: 13px">
                数据访问权限
              </span>
            </el-option>
            <el-option label="接口" value="api">
              <span style="float: left">接口</span>
              <span style="float: right; color: var(--el-text-color-secondary); font-size: 13px">
                API访问权限
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="permissionForm.sortOrder" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="permissionForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete } from '@element-plus/icons-vue'
import type { Permission } from '@/types'
import { getPermissionPage, createPermission, updatePermission, deletePermission } from '@/api/system/permission'

// Loading states
const loading = ref(false)
const submitLoading = ref(false)

// Query parameters
const queryParams = reactive({
  current: 1,
  size: 10,
  permissionName: '',
  permissionCode: '',
  permissionType: undefined as string | undefined,
  status: undefined as number | undefined
})

// Table data
const tableData = ref<Permission[]>([])
const total = ref(0)

// Dialog states
const dialogVisible = ref(false)
const dialogTitle = ref('新增权限')

// Form ref
const permissionFormRef = ref<FormInstance>()

// Permission form
const permissionForm = reactive<Permission>({
  id: undefined,
  permissionName: '',
  permissionCode: '',
  permissionType: 'menu',
  sortOrder: 0,
  status: 1,
  createTime: ''
})

// Form validation rules
const permissionRules: FormRules = {
  permissionName: [
    { required: true, message: '请输入权限名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度应为 2-50 个字符', trigger: 'blur' }
  ],
  permissionCode: [
    { required: true, message: '请输入权限代码', trigger: 'blur' },
    { pattern: /^[a-z:_]+$/, message: '权限代码只能包含小写字母、冒号和下划线', trigger: 'blur' }
  ],
  permissionType: [
    { required: true, message: '请选择权限类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// Get permission type tag color
const getPermissionTypeTag = (type: string) => {
  const tagMap: Record<string, string> = {
    menu: 'primary',
    button: 'success',
    data: 'warning',
    api: 'info'
  }
  return tagMap[type] || ''
}

// Get permission type label
const getPermissionTypeLabel = (type: string) => {
  const labelMap: Record<string, string> = {
    menu: '菜单',
    button: '按钮',
    data: '数据',
    api: '接口'
  }
  return labelMap[type] || type
}

// Load permission list
const loadPermissionList = async () => {
  loading.value = true
  try {
    const res = await getPermissionPage(queryParams)
    console.log('Permission API Response:', res)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
      console.log('Loaded permissions:', tableData.value)
    } else {
      ElMessage.error(res.message || '加载权限列表失败')
    }
  } catch (error: any) {
    console.error('Load permissions error:', error)
    ElMessage.error(error.message || '加载权限列表失败')
  } finally {
    loading.value = false
  }
}

// Search
const handleSearch = () => {
  queryParams.current = 1
  loadPermissionList()
}

// Reset search
const handleReset = () => {
  queryParams.permissionName = ''
  queryParams.permissionCode = ''
  queryParams.permissionType = undefined
  queryParams.status = undefined
  queryParams.current = 1
  loadPermissionList()
}

// Add permission
const handleAdd = () => {
  dialogTitle.value = '新增权限'
  resetPermissionForm()
  dialogVisible.value = true
}

// Edit permission
const handleEdit = (row: Permission) => {
  dialogTitle.value = '编辑权限'
  Object.assign(permissionForm, row)
  dialogVisible.value = true
}

// Delete permission
const handleDelete = async (row: Permission) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除权限：${row.permissionName} 吗？`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    loading.value = true
    const res = await deletePermission(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadPermissionList()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  } finally {
    loading.value = false
  }
}

// Submit permission form
const handleSubmit = async () => {
  if (!permissionFormRef.value) return
  
  await permissionFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      const apiFunc = permissionForm.id ? updatePermission : createPermission
      const res = await apiFunc(permissionForm)
      
      if (res.code === 200) {
        ElMessage.success(`${permissionForm.id ? '更新' : '创建'}成功`)
        dialogVisible.value = false
        loadPermissionList()
      } else {
        ElMessage.error(res.message || `${permissionForm.id ? '更新' : '创建'}失败`)
      }
    } catch (error: any) {
      ElMessage.error(error.message || `${permissionForm.id ? '更新' : '创建'}失败`)
    } finally {
      submitLoading.value = false
    }
  })
}

// Dialog close handler
const handleDialogClose = () => {
  permissionFormRef.value?.resetFields()
  resetPermissionForm()
}

// Reset permission form
const resetPermissionForm = () => {
  Object.assign(permissionForm, {
    id: undefined,
    permissionName: '',
    permissionCode: '',
    permissionType: 'menu',
    sortOrder: 0,
    status: 1
  })
}

// Initialize
onMounted(() => {
  loadPermissionList()
})
</script>

<style scoped>
.page-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
