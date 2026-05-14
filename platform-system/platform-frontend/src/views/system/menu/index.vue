<template>
  <div class="menu-management">
    <!-- 工具栏 -->
    <el-card shadow="never" class="mb-4">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新增菜单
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

    <!-- 菜单树形表格 -->
    <el-card shadow="never">
      <el-table
        ref="tableRef"
        :data="menuList"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="false"
        v-loading="loading"
      >
        <el-table-column prop="menuName" label="菜单名称" width="250" />
        
        <el-table-column prop="icon" label="图标" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon">
              <component :is="row.icon" />
            </el-icon>
          </template>
        </el-table-column>

        <el-table-column prop="menuType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 1" type="info" size="small">目录</el-tag>
            <el-tag v-else-if="row.menuType === 2" type="primary" size="small">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 3" type="warning" size="small">按钮</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="path" label="路由路径" width="200" />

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
        label-width="120px"
      >
        <el-form-item label="父级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuTreeOptions"
            :props="{ label: 'menuName', value: 'id' }"
            check-strictly
            :render-after-expand="false"
            placeholder="选择父级菜单（空为顶级）"
            clearable
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="formData.menuType">
            <el-radio :label="1">目录</el-radio>
            <el-radio :label="2">菜单</el-radio>
            <el-radio :label="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>

        <el-form-item label="路由路径" prop="path" v-if="formData.menuType !== 3">
          <el-input v-model="formData.path" placeholder="例如：/system/user" />
        </el-form-item>

        <el-form-item label="菜单图标" prop="icon" v-if="formData.menuType !== 3">
          <el-input v-model="formData.icon" placeholder="例如：User, Setting, Menu">
            <template #prepend>
              <el-icon v-if="formData.icon">
                <component :is="formData.icon" />
              </el-icon>
            </template>
          </el-input>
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
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '@/api/system/menu'
import type { Menu } from '@/types'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

const tableRef = ref()
const formRef = ref<FormInstance>()

const menuList = ref<Menu[]>([])
const menuTreeOptions = ref<Menu[]>([])

const formData = reactive<Menu>({
  menuName: '',
  menuType: 2,
  path: '',
  icon: '',
  sortOrder: 0,
  visible: 1,
  status: 1
})

const formRules: FormRules = {
  menuName: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度应为 2-50 个字符', trigger: 'blur' }
  ],
  menuType: [
    { required: true, message: '请选择菜单类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 加载菜单树
const loadMenuTree = async () => {
  loading.value = true
  try {
    const res = await getMenuTree()
    if (res.code === 200 && res.data) {
      menuList.value = res.data
      // 构建树形选择器选项
      menuTreeOptions.value = [
        { id: 0, menuName: '顶级菜单', children: res.data }
      ]
    }
  } catch (error) {
    ElMessage.error('加载菜单树失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 新增菜单
const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新增菜单'
  resetForm()
  dialogVisible.value = true
}

// 编辑菜单
const handleEdit = (row: Menu) => {
  isEdit.value = true
  dialogTitle.value = '编辑菜单'
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 删除菜单
const handleDelete = async (row: Menu) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除菜单"${row.menuName}"吗？`,
      '确认删除',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await deleteMenu(row.id!)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      await loadMenuTree()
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
      const apiFunc = isEdit.value ? updateMenu : createMenu
      const res = await apiFunc(formData)

      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
        dialogVisible.value = false
        await loadMenuTree()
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
    menuName: '',
    menuType: 2,
    path: '',
    icon: '',
    sortOrder: 0,
    visible: 1,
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
  expandRows(menuList.value, true)
}

// 折叠全部
const collapseAll = () => {
  expandRows(menuList.value, false)
}

// 递归展开/折叠行
const expandRows = (data: Menu[], isExpand: boolean) => {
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
  loadMenuTree()
})
</script>

<style scoped lang="scss">
.menu-management {
  padding: 20px;

  .mb-4 {
    margin-bottom: 16px;
  }
}
</style>
