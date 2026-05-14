<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增角色
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="角色名称">
          <el-input 
            v-model="queryParams.roleName" 
            placeholder="请输入角色名称" 
            clearable 
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="角色代码">
          <el-input 
            v-model="queryParams.roleCode" 
            placeholder="请输入角色代码" 
            clearable 
            @keyup.enter="handleSearch"
          />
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

      <!-- 角色表格 -->
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleCode" label="角色代码" width="150" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="260" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="warning" size="small" @click="handleAssignPermissions(row)">
              <el-icon><Lock /></el-icon>
              权限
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
        @size-change="loadRoleList"
        @current-change="loadRoleList"
      />
    </el-card>

    <!-- 新增/编辑角色对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="roleFormRef"
        :model="roleForm"
        :rules="roleRules"
        label-width="120px"
      >
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色代码" prop="roleCode">
          <el-input v-model="roleForm.roleCode" placeholder="请输入角色代码（如 ROLE_ADMIN）" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="roleForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="roleForm.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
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

    <!-- 分配权限对话框 -->
    <el-dialog
      v-model="permissionDialogVisible"
      title="分配权限"
      width="500px"
    >
      <el-tree
        ref="permissionTreeRef"
        :data="permissionTreeData"
        show-checkbox
        node-key="id"
        :props="{ children: 'children', label: 'permissionName' }"
        default-expand-all
      />
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePermissionSubmit" :loading="permissionSubmitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, Lock } from '@element-plus/icons-vue'
import type { Role, Permission } from '@/types'
import { getRolePage, createRole, updateRole, deleteRole, getRolePermissionIds, assignPermissions } from '@/api/system/role'
import { getAllPermissions } from '@/api/system/permission'

// Loading states
const loading = ref(false)
const submitLoading = ref(false)
const permissionSubmitLoading = ref(false)

// Query parameters
const queryParams = reactive({
  current: 1,
  size: 10,
  roleName: '',
  roleCode: '',
  status: undefined as number | undefined
})

// Table data
const tableData = ref<Role[]>([])
const total = ref(0)

// Dialog states
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const permissionDialogVisible = ref(false)
const currentRoleId = ref<number>()

// Form ref
const roleFormRef = ref<FormInstance>()
const permissionTreeRef = ref()

// Role form
const roleForm = reactive<Role>({
  roleName: '',
  roleCode: '',
  description: '',
  sortOrder: 0,
  status: 1
})

// Form validation rules
const roleRules: FormRules = {
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度应为 2-50 个字符', trigger: 'blur' }
  ],
  roleCode: [
    { required: true, message: '请输入角色代码', trigger: 'blur' },
    { pattern: /^[A-Z_]+$/, message: '角色代码只能包含大写字母和下划线', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// Permission tree data
const permissionTreeData = ref<Permission[]>([])

// Load permission tree data
const loadPermissions = async () => {
  try {
    const res = await getAllPermissions()
    if (res.code === 200) {
      permissionTreeData.value = res.data
      console.log('Loaded permissions:', res.data)
    } else {
      ElMessage.error(res.message || '加载权限列表失败')
    }
  } catch (error: any) {
    console.error('Load permissions error:', error)
    ElMessage.error(error.message || '加载权限列表失败')
  }
}

// Load role list
const loadRoleList = async () => {
  loading.value = true
  try {
    const res = await getRolePage(queryParams)
    console.log('Role API Response:', res)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
      console.log('Loaded roles:', tableData.value)
    } else {
      ElMessage.error(res.message || '加载角色列表失败')
    }
  } catch (error: any) {
    console.error('Load roles error:', error)
    ElMessage.error(error.message || '加载角色列表失败')
  } finally {
    loading.value = false
  }
}

// Search
const handleSearch = () => {
  queryParams.current = 1
  loadRoleList()
}

// Reset search
const handleReset = () => {
  queryParams.roleName = ''
  queryParams.roleCode = ''
  queryParams.status = undefined
  queryParams.current = 1
  loadRoleList()
}

// Add role
const handleAdd = () => {
  dialogTitle.value = '新增角色'
  resetRoleForm()
  dialogVisible.value = true
}

// Edit role
const handleEdit = (row: Role) => {
  dialogTitle.value = '编辑角色'
  Object.assign(roleForm, row)
  dialogVisible.value = true
}

// Delete role
const handleDelete = async (row: Role) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除角色：${row.roleName} 吗？`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    loading.value = true
    const res = await deleteRole(row.id!)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadRoleList()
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

// Submit role form
const handleSubmit = async () => {
  if (!roleFormRef.value) return
  
  await roleFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      const apiFunc = roleForm.id ? updateRole : createRole
      const res = await apiFunc(roleForm)
      
      if (res.code === 200) {
        ElMessage.success(`${roleForm.id ? '更新' : '创建'}成功`)
        dialogVisible.value = false
        loadRoleList()
      } else {
        ElMessage.error(res.message || `${roleForm.id ? '更新' : '创建'}失败`)
      }
    } catch (error: any) {
      ElMessage.error(error.message || `${roleForm.id ? '更新' : '创建'}失败`)
    } finally {
      submitLoading.value = false
    }
  })
}

// Dialog close handler
const handleDialogClose = () => {
  roleFormRef.value?.resetFields()
  resetRoleForm()
}

// Reset role form
const resetRoleForm = () => {
  Object.assign(roleForm, {
    id: undefined,
    roleName: '',
    roleCode: '',
    description: '',
    sortOrder: 0,
    status: 1
  })
}

// Assign permissions
const handleAssignPermissions = async (row: Role) => {
  currentRoleId.value = row.id
  permissionDialogVisible.value = true
  
  // Load permissions if not loaded
  if (permissionTreeData.value.length === 0) {
    await loadPermissions()
  }
  
  try {
    const res = await getRolePermissionIds(row.id!)
    if (res.code === 200) {
      // Set checked permission IDs
      permissionTreeRef.value?.setCheckedKeys(res.data)
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载角色权限失败')
  }
}

// Submit permissions
const handlePermissionSubmit = async () => {
  if (!currentRoleId.value) return
  
  permissionSubmitLoading.value = true
  try {
    const checkedKeys = permissionTreeRef.value?.getCheckedKeys() || []
    const halfCheckedKeys = permissionTreeRef.value?.getHalfCheckedKeys() || []
    const permissionIds = [...checkedKeys, ...halfCheckedKeys]
    
    const res = await assignPermissions({
      roleId: currentRoleId.value,
      permissionIds
    })
    
    if (res.code === 200) {
      ElMessage.success('分配权限成功')
      permissionDialogVisible.value = false
    } else {
      ElMessage.error(res.message || '分配权限失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '分配权限失败')
  } finally {
    permissionSubmitLoading.value = false
  }
}

// Initialize
onMounted(() => {
  loadRoleList()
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
