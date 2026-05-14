<template>
  <div class="menu-container">
    <!-- 操作按钮 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新增菜单
      </el-button>
      <el-button @click="toggleExpandAll">
        <el-icon><Fold v-if="isExpandAll" /><Expand v-else /></el-icon>
        {{ isExpandAll ? '折叠全部' : '展开全部' }}
      </el-button>
    </el-card>

    <!-- 数据表格 (树形结构) -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="tableData"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        border
        :default-expand-all="isExpandAll"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <el-icon v-if="row.icon" style="margin-right: 5px">
              <component :is="row.icon" />
            </el-icon>
            {{ row.menuName }}
          </template>
        </el-table-column>
        <el-table-column prop="menuCode" label="菜单编码" min-width="150" show-overflow-tooltip />
        <el-table-column prop="menuType" label="菜单类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 1" type="warning">目录</el-tag>
            <el-tag v-else-if="row.menuType === 2" type="primary">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 3" type="success">按钮</el-tag>
            <el-tag v-else type="info">{{ row.menuType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="150" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" min-width="180" show-overflow-tooltip />
        <el-table-column prop="icon" label="图标" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon" size="20">
              <component :is="row.icon" />
            </el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="visible" label="可见" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.visible === 1" type="success" size="small">显示</el-tag>
            <el-tag v-else type="info" size="small">隐藏</el-tag>
          </template>
        </el-table-column>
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
        <el-table-column label="操作" width="250" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleCreate(row)">
              <el-icon><Plus /></el-icon>
              新增
            </el-button>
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
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="650px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="父级菜单" prop="parentId">
              <el-tree-select
                v-model="formData.parentId"
                :data="menuTreeOptions"
                :props="{ label: 'menuName', value: 'id', children: 'children' }"
                placeholder="请选择父级菜单（不选则为顶级菜单）"
                clearable
                check-strictly
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单类型" prop="menuType">
              <el-radio-group v-model="formData.menuType">
                <el-radio :value="1">目录</el-radio>
                <el-radio :value="2">菜单</el-radio>
                <el-radio :value="3">按钮</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单名称" prop="menuName">
              <el-input
                v-model="formData.menuName"
                placeholder="请输入菜单名称"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单编码" prop="menuCode">
              <el-input
                v-model="formData.menuCode"
                placeholder="请输入菜单编码"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="显示排序" prop="sortOrder">
              <el-input-number
                v-model="formData.sortOrder"
                :min="0"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="formData.menuType !== 3">
            <el-form-item label="菜单图标" prop="icon">
              <el-input
                v-model="formData.icon"
                placeholder="请输入图标名称"
                clearable
              >
                <template #prefix>
                  <el-icon v-if="formData.icon">
                    <component :is="formData.icon" />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="formData.menuType !== 3">
            <el-form-item label="路由路径" prop="path">
              <el-input
                v-model="formData.path"
                placeholder="请输入路由路径"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="24" v-if="formData.menuType === 2">
            <el-form-item label="组件路径" prop="component">
              <el-input
                v-model="formData.component"
                placeholder="请输入组件路径"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="formData.menuType !== 3">
            <el-form-item label="显示状态" prop="visible">
              <el-radio-group v-model="formData.visible">
                <el-radio :value="1">显示</el-radio>
                <el-radio :value="0">隐藏</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Plus,
  Edit,
  Delete,
  Fold,
  Expand
} from '@element-plus/icons-vue'
import {
  getMenuTree,
  createMenu,
  updateMenu,
  deleteMenu
} from '@/api/system/menu'
import type { Menu } from '@/types/system'

// 表格数据
const tableData = ref<Menu[]>([])
const loading = ref(false)
const isExpandAll = ref(true)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

// 表单数据
const formData = reactive<Menu>({
  menuCode: '',
  menuName: '',
  menuType: 1,
  parentId: 0,
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  visible: 1,
  status: 1
})

// 表单验证规则
const formRules: FormRules = {
  menuName: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  menuCode: [
    { required: true, message: '请输入菜单编码', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  menuType: [
    { required: true, message: '请选择菜单类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 菜单树选项（用于父级菜单选择）
const menuTreeOptions = computed(() => {
  const options: Menu[] = [
    {
      id: 0,
      menuCode: 'root',
      menuName: '顶级菜单',
      menuType: 1,
      parentId: 0,
      status: 1,
      children: tableData.value
    }
  ]
  return options
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const response = await getMenuTree()
    tableData.value = response.data
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 展开/折叠全部
const toggleExpandAll = () => {
  isExpandAll.value = !isExpandAll.value
}

// 新增
const handleCreate = (row?: Menu) => {
  dialogTitle.value = row ? `新增子菜单` : '新增菜单'
  Object.assign(formData, {
    id: undefined,
    menuCode: '',
    menuName: '',
    menuType: 1,
    parentId: row ? row.id : 0,
    path: '',
    component: '',
    icon: '',
    sortOrder: 0,
    visible: 1,
    status: 1
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: Menu) => {
  dialogTitle.value = '编辑菜单'
  Object.assign(formData, { ...row, parentId: row.parentId || 0 })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该菜单吗? 删除后子菜单也会被删除!', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMenu(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }
}

// 状态切换
const handleStatusChange = async (row: Menu) => {
  try {
    await updateMenu(row)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
    console.error(error)
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitLoading.value = true
    
    if (formData.id) {
      // 更新
      await updateMenu(formData)
      ElMessage.success('更新成功')
    } else {
      // 创建
      await createMenu(formData)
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
.menu-container {
  padding: 20px;
}

.toolbar-card,
.table-card {
  margin-bottom: 20px;
}

:deep(.el-card__body) {
  padding: 20px;
}

:deep(.el-table .el-button + .el-button) {
  margin-left: 0;
}
</style>
