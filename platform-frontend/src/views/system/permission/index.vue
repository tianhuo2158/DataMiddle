<template>
  <div class="permission-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="权限名称">
          <el-input
            v-model="searchForm.permissionName"
            placeholder="请输入权限名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="权限编码">
          <el-input
            v-model="searchForm.permissionCode"
            placeholder="请输入权限编码"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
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
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新增权限
      </el-button>
      <el-button
        type="danger"
        :disabled="selectedIds.length === 0"
        @click="handleBatchDelete"
      >
        <el-icon><Delete /></el-icon>
        批量删除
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
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column
          prop="permissionName"
          label="权限名称"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column
          prop="permissionCode"
          label="权限编码"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column prop="resourceType" label="资源类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.resourceType === 'menu'" type="primary">菜单</el-tag>
            <el-tag v-else-if="row.resourceType === 'button'" type="success">按钮</el-tag>
            <el-tag v-else-if="row.resourceType === 'api'" type="warning">接口</el-tag>
            <el-tag v-else type="info">{{ row.resourceType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="url"
          label="API路径"
          min-width="180"
          show-overflow-tooltip
        />
        <el-table-column prop="method" label="HTTP方法" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.method === 'GET'" type="success" size="small">GET</el-tag>
            <el-tag v-else-if="row.method === 'POST'" type="primary" size="small">POST</el-tag>
            <el-tag v-else-if="row.method === 'PUT'" type="warning" size="small">PUT</el-tag>
            <el-tag v-else-if="row.method === 'DELETE'" type="danger" size="small">DELETE</el-tag>
            <span v-else>{{ row.method }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="权限名称" prop="permissionName">
          <el-input
            v-model="formData.permissionName"
            placeholder="请输入权限名称"
            clearable
          />
        </el-form-item>
        <el-form-item label="权限编码" prop="permissionCode">
          <el-input
            v-model="formData.permissionCode"
            placeholder="请输入权限编码（如: user:create）"
            clearable
          />
        </el-form-item>
        <el-form-item label="资源类型" prop="resourceType">
          <el-select
            v-model="formData.resourceType"
            placeholder="请选择资源类型"
            style="width: 100%"
          >
            <el-option label="菜单" value="menu" />
            <el-option label="按钮" value="button" />
            <el-option label="接口" value="api" />
          </el-select>
        </el-form-item>
        <el-form-item
          v-if="formData.resourceType === 'api'"
          label="API路径"
          prop="url"
        >
          <el-input
            v-model="formData.url"
            placeholder="请输入API路径（如: /system/user/create）"
            clearable
          />
        </el-form-item>
        <el-form-item
          v-if="formData.resourceType === 'api'"
          label="HTTP方法"
          prop="method"
        >
          <el-select
            v-model="formData.method"
            placeholder="请选择HTTP方法"
            style="width: 100%"
          >
            <el-option label="GET" value="GET" />
            <el-option label="POST" value="POST" />
            <el-option label="PUT" value="PUT" />
            <el-option label="DELETE" value="DELETE" />
          </el-select>
        </el-form-item>
        <el-form-item label="父权限ID" prop="parentId">
          <el-input-number
            v-model="formData.parentId"
            :min="0"
            placeholder="0表示顶级权限"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number
            v-model="formData.sortOrder"
            :min="0"
            placeholder="请输入排序号"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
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
import {
  Search,
  Refresh,
  Plus,
  Edit,
  Delete
} from '@element-plus/icons-vue'
import {
  getPermissionPage,
  createPermission,
  updatePermission,
  deletePermission,
  type PermissionPageParams
} from '@/api/system/permission'
import type { Permission } from '@/types/system'

// 搜索表单
const searchForm = reactive<PermissionPageParams>({
  current: 1,
  size: 10,
  permissionName: '',
  permissionCode: '',
  status: undefined
})

// 表格数据
const tableData = ref<Permission[]>([])
const loading = ref(false)
const selectedIds = ref<number[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增权限')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

// 表单数据
const formData = reactive<Permission>({
  permissionName: '',
  permissionCode: '',
  resourceType: 'menu',
  url: '',
  method: '',
  parentId: 0,
  sortOrder: 0,
  status: 1
})

// 表单验证规则
const formRules: FormRules = {
  permissionName: [
    { required: true, message: '请输入权限名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  permissionCode: [
    { required: true, message: '请输入权限编码', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  resourceType: [
    { required: true, message: '请选择资源类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      permissionName: searchForm.permissionName || undefined,
      permissionCode: searchForm.permissionCode || undefined,
      status: searchForm.status
    }
    const response = await getPermissionPage(params)
    tableData.value = response.data.records
    pagination.total = response.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.permissionName = ''
  searchForm.permissionCode = ''
  searchForm.status = undefined
  pagination.current = 1
  loadData()
}

// 新增
const handleCreate = () => {
  dialogTitle.value = '新增权限'
  Object.assign(formData, {
    id: undefined,
    permissionName: '',
    permissionCode: '',
    resourceType: 'menu',
    url: '',
    method: '',
    parentId: 0,
    sortOrder: 0,
    status: 1
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: Permission) => {
  dialogTitle.value = '编辑权限'
  Object.assign(formData, { ...row })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该权限吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deletePermission(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请至少选择一条数据')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条权限吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    // 批量删除
    for (const id of selectedIds.value) {
      await deletePermission(id)
    }
    ElMessage.success('批量删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
      console.error(error)
    }
  }
}

// 状态切换
const handleStatusChange = async (row: Permission) => {
  try {
    await updatePermission(row)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
    console.error(error)
  }
}

// 表格选择
const handleSelectionChange = (selection: Permission[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(id => id !== undefined)
}

// 分页
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  loadData()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadData()
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitLoading.value = true
    
    if (formData.id) {
      // 更新
      await updatePermission(formData)
      ElMessage.success('更新成功')
    } else {
      // 创建
      await createPermission(formData)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    loadData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
      console.error(error)
    }
  } finally {
    submitLoading.value = false
  }
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 页面加载
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.permission-container {
  padding: 20px;
}

.search-card,
.toolbar-card,
.table-card {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 0;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-card__body) {
  padding: 20px;
}
</style>
