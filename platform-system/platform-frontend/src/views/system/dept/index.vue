<template>
  <div class="dept-management">
    <!-- 工具栏 -->
    <el-card shadow="never" class="mb-4">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新增部门
      </el-button>
      <el-button @click="expandAll">
        <el-icon><Expand /></el-icon>
        展开全部
      </el-button>
      <el-button @click="collapseAll">
        <el-icon><Fold /></el-icon>
        折叠全部
      </el-button>
    </el-card>

    <!-- 部门树形表格 -->
    <el-card shadow="never">
      <el-table
        ref="tableRef"
        :data="deptList"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="false"
        v-loading="loading"
      >
        <el-table-column prop="deptName" label="部门名称" width="250" />
        
        <el-table-column prop="deptCode" label="部门编码" width="150" />

        <el-table-column prop="leader" label="负责人" width="120" />

        <el-table-column prop="phone" label="电话" width="150" />

        <el-table-column prop="email" label="邮箱" width="200" />

        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />

        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" size="small">启用</el-tag>
            <el-tag v-else type="danger" size="small">禁用</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="180" />

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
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
        label-width="140px"
      >
        <el-form-item label="父级部门" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="deptTreeOptions"
            :props="{ label: 'deptName', value: 'id' }"
            check-strictly
            :render-after-expand="false"
            placeholder="选择父级部门（空为顶级）"
            clearable
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="formData.deptName" placeholder="请输入部门名称" />
        </el-form-item>

        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="formData.deptCode" placeholder="请输入部门编码" />
        </el-form-item>

        <el-form-item label="负责人" prop="leader">
          <el-input v-model="formData.leader" placeholder="请输入负责人姓名" />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入联系电话" />
        </el-form-item>

        <el-form-item label="邮箱地址" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱地址" />
        </el-form-item>

        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="9999" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Edit, Delete, Expand, Fold } from '@element-plus/icons-vue'
import { getDeptTree, createDept, updateDept, deleteDept } from '@/api/system/dept'
import type { Department } from '@/types'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

const tableRef = ref()
const formRef = ref<FormInstance>()

const deptList = ref<Department[]>([])
const deptTreeOptions = ref<Department[]>([])

const formData = reactive<Department>({
  deptName: '',
  deptCode: '',
  leader: '',
  phone: '',
  email: '',
  sortOrder: 0,
  status: 1
})

const formRules: FormRules = {
  deptName: [
    { required: true, message: '请输入部门名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度应为 2-50 个字符', trigger: 'blur' }
  ],
  deptCode: [
    { required: true, message: '请输入部门编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9_]+$/, message: '编码只能包含大写字母、数字和下划线', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 加载部门树
const loadDeptTree = async () => {
  loading.value = true
  try {
    const res = await getDeptTree()
    if (res.code === 200 && res.data) {
      deptList.value = res.data
      // 构建树形选择器选项
      deptTreeOptions.value = [
        { id: 0, deptName: '顶级部门', deptCode: 'ROOT', status: 1, children: res.data }
      ]
    }
  } catch (error) {
    ElMessage.error('加载部门树失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 新增部门
const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新增部门'
  resetForm()
  dialogVisible.value = true
}

// 编辑部门
const handleEdit = (row: Department) => {
  isEdit.value = true
  dialogTitle.value = '编辑部门'
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 删除部门
const handleDelete = async (row: Department) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除部门"${row.deptName}"吗？`,
      '确认删除',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await deleteDept(row.id!)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      await loadDeptTree()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const apiFunc = isEdit.value ? updateDept : createDept
      const res = await apiFunc(formData)

      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
        dialogVisible.value = false
        await loadDeptTree()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
      console.error(error)
    } finally {
      submitting.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    parentId: undefined,
    deptName: '',
    deptCode: '',
    leader: '',
    phone: '',
    email: '',
    sortOrder: 0,
    status: 1
  })
  formRef.value?.clearValidate()
}

// 处理对话框关闭
const handleDialogClose = () => {
  resetForm()
}

// 展开全部
const expandAll = () => {
  expandRows(deptList.value, true)
}

// 折叠全部
const collapseAll = () => {
  expandRows(deptList.value, false)
}

// 递归展开/折叠行
const expandRows = (data: Department[], isExpand: boolean) => {
  data.forEach((item) => {
    if (tableRef.value) {
      tableRef.value.toggleRowExpansion(item, isExpand)
    }
    if (item.children && item.children.length > 0) {
      expandRows(item.children, isExpand)
    }
  })
}

onMounted(() => {
  loadDeptTree()
})
</script>

<style scoped lang="scss">
.dept-management {
  padding: 20px;

  .mb-4 {
    margin-bottom: 16px;
  }
}
</style>
