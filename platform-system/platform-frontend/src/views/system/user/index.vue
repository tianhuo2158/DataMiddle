<template>
  <div class="user-management">
    <!-- Search Form -->
    <el-card shadow="never" class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="Username">
          <el-input
            v-model="searchForm.username"
            placeholder="Enter username"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        
        <el-form-item label="Real Name">
          <el-input
            v-model="searchForm.realName"
            placeholder="Enter real name"
            clearable
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="Department">
          <el-tree-select
            v-model="searchForm.deptId"
            :data="deptTreeOptions"
            :props="{ label: 'deptName', value: 'id' }"
            check-strictly
            clearable
            placeholder="Select department"
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="Status">
          <el-select v-model="searchForm.status" placeholder="Select status" clearable style="width: 150px">
            <el-option label="Active" :value="1" />
            <el-option label="Inactive" :value="0" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            Search
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            Reset
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Toolbar -->
    <el-card shadow="never" class="mb-4">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        Add User
      </el-button>
    </el-card>

    <!-- User Table -->
    <el-card shadow="never">
      <el-table
        :data="tableData"
        v-loading="loading"
        border
        stripe
      >
        <el-table-column prop="username" label="Username" width="150" />
        
        <el-table-column prop="realName" label="Real Name" width="120" />

        <el-table-column prop="nickname" label="Nickname" width="120" />

        <el-table-column prop="gender" label="Gender" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gender === 1" type="primary" size="small">Male</el-tag>
            <el-tag v-else-if="row.gender === 2" type="danger" size="small">Female</el-tag>
            <el-tag v-else type="info" size="small">Unknown</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="phone" label="Phone" width="130" />

        <el-table-column prop="email" label="Email" width="200" />

        <el-table-column prop="deptName" label="Department" width="150" />

        <el-table-column prop="isAdmin" label="Admin" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isAdmin === 1" type="warning" size="small">Yes</el-tag>
            <el-tag v-else type="info" size="small">No</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="Status" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>

        <el-table-column prop="lastLoginTime" label="Last Login" width="180" />

        <el-table-column label="Actions" width="300" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> Edit
            </el-button>
            <el-button type="warning" link size="small" @click="handleAssignRoles(row)">
              <el-icon><User /></el-icon> Roles
            </el-button>
            <el-button type="info" link size="small" @click="handleResetPassword(row)">
              <el-icon><Lock /></el-icon> Reset Pwd
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon> Delete
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="mt-4"
      />
    </el-card>

    <!-- Create/Edit Dialog -->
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
        <el-form-item label="Username" prop="username">
          <el-input v-model="formData.username" placeholder="Enter username" :disabled="isEdit" />
        </el-form-item>

        <el-form-item label="Password" prop="password" v-if="!isEdit">
          <el-input v-model="formData.password" type="password" placeholder="Enter password" show-password />
        </el-form-item>

        <el-form-item label="Real Name" prop="realName">
          <el-input v-model="formData.realName" placeholder="Enter real name" />
        </el-form-item>

        <el-form-item label="Nickname" prop="nickname">
          <el-input v-model="formData.nickname" placeholder="Enter nickname" />
        </el-form-item>

        <el-form-item label="Gender" prop="gender">
          <el-radio-group v-model="formData.gender">
            <el-radio :label="0">Unknown</el-radio>
            <el-radio :label="1">Male</el-radio>
            <el-radio :label="2">Female</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="Phone" prop="phone">
          <el-input v-model="formData.phone" placeholder="Enter phone number" />
        </el-form-item>

        <el-form-item label="Email" prop="email">
          <el-input v-model="formData.email" placeholder="Enter email address" />
        </el-form-item>

        <el-form-item label="Department" prop="deptId">
          <el-tree-select
            v-model="formData.deptId"
            :data="deptTreeOptions"
            :props="{ label: 'deptName', value: 'id' }"
            check-strictly
            clearable
            placeholder="Select department"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="Admin" prop="isAdmin">
          <el-radio-group v-model="formData.isAdmin">
            <el-radio :label="0">No</el-radio>
            <el-radio :label="1">Yes</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="Status" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">Active</el-radio>
            <el-radio :label="0">Inactive</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          Submit
        </el-button>
      </template>
    </el-dialog>

    <!-- Assign Roles Dialog -->
    <el-dialog
      v-model="rolesDialogVisible"
      title="Assign Roles"
      width="500px"
    >
      <el-checkbox-group v-model="selectedRoleIds">
        <el-checkbox
          v-for="role in roleList"
          :key="role.id"
          :label="role.id"
        >
          {{ role.roleName }} ({{ role.roleCode }})
        </el-checkbox>
      </el-checkbox-group>

      <template #footer>
        <el-button @click="rolesDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleRolesSubmit" :loading="rolesSubmitting">
          Submit
        </el-button>
      </template>
    </el-dialog>

    <!-- Reset Password Dialog -->
    <el-dialog
      v-model="passwordDialogVisible"
      title="Reset Password"
      width="400px"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="120px"
      >
        <el-form-item label="New Password" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="Enter new password"
            show-password
          />
        </el-form-item>

        <el-form-item label="Confirm" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="Confirm new password"
            show-password
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="passwordDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handlePasswordSubmit" :loading="passwordSubmitting">
          Submit
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Edit, Delete, Search, Refresh, User, Lock } from '@element-plus/icons-vue'
import { getUserPage, createUser, updateUser, deleteUser, updateUserStatus, resetPassword, assignRoles, getUserRoleIds } from '@/api/system/user'
import { getDeptTree } from '@/api/system/dept'
import { getActiveRoleList } from '@/api/system/role'
import type { User as UserType, Role, Department } from '@/types'

const loading = ref(false)
const submitting = ref(false)
const rolesSubmitting = ref(false)
const passwordSubmitting = ref(false)
const dialogVisible = ref(false)
const rolesDialogVisible = ref(false)
const passwordDialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

const formRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()

const tableData = ref<UserType[]>([])
const deptTreeOptions = ref<Department[]>([])
const roleList = ref<Role[]>([])
const selectedRoleIds = ref<number[]>([])
const currentUserId = ref<number>()

const searchForm = reactive({
  username: '',
  realName: '',
  status: undefined as number | undefined,
  deptId: undefined as number | undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const formData = reactive<UserType>({
  username: '',
  password: '',
  realName: '',
  nickname: '',
  gender: 0,
  phone: '',
  email: '',
  deptId: undefined,
  isAdmin: 0,
  status: 1
})

const passwordForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const formRules: FormRules = {
  username: [
    { required: true, message: 'Please enter username', trigger: 'blur' },
    { min: 3, max: 50, message: 'Length should be 3-50 characters', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: 'Only letters, numbers and underscores allowed', trigger: 'blur' }
  ],
  password: [
    { required: true, message: 'Please enter password', trigger: 'blur' },
    { min: 6, max: 20, message: 'Length should be 6-20 characters', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: 'Please enter real name', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: 'Please enter a valid phone number', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: 'Please enter a valid email address', trigger: 'blur' }
  ],
  status: [
    { required: true, message: 'Please select status', trigger: 'change' }
  ]
}

const passwordRules: FormRules = {
  newPassword: [
    { required: true, message: 'Please enter new password', trigger: 'blur' },
    { min: 6, max: 20, message: 'Length should be 6-20 characters', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: 'Please confirm password', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('Passwords do not match'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// Load user page
const loadUserPage = async () => {
  loading.value = true
  try {
    const res = await getUserPage({
      current: pagination.current,
      size: pagination.size,
      username: searchForm.username || undefined,
      realName: searchForm.realName || undefined,
      status: searchForm.status,
      deptId: searchForm.deptId
    })
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('Failed to load user list')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// Load department tree
const loadDeptTree = async () => {
  try {
    const res = await getDeptTree()
    if (res.code === 200 && res.data) {
      deptTreeOptions.value = res.data
    }
  } catch (error) {
    console.error('Failed to load department tree', error)
  }
}

// Load role list
const loadRoleList = async () => {
  try {
    const res = await getActiveRoleList()
    if (res.code === 200 && res.data) {
      roleList.value = res.data
    }
  } catch (error) {
    console.error('Failed to load role list', error)
  }
}

// Search
const handleSearch = () => {
  pagination.current = 1
  loadUserPage()
}

// Reset search
const handleReset = () => {
  searchForm.username = ''
  searchForm.realName = ''
  searchForm.status = undefined
  searchForm.deptId = undefined
  pagination.current = 1
  loadUserPage()
}

// Create user
const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = 'Create User'
  resetForm()
  dialogVisible.value = true
}

// Edit user
const handleEdit = (row: UserType) => {
  isEdit.value = true
  dialogTitle.value = 'Edit User'
  Object.assign(formData, row)
  dialogVisible.value = true
}

// Delete user
const handleDelete = async (row: UserType) => {
  try {
    await ElMessageBox.confirm(
      `Are you sure to delete user "${row.username}"?`,
      'Confirm Delete',
      {
        confirmButtonText: 'Delete',
        cancelButtonText: 'Cancel',
        type: 'warning'
      }
    )

    const res = await deleteUser(row.id!)
    if (res.code === 200) {
      ElMessage.success('Deleted successfully')
      await loadUserPage()
    } else {
      ElMessage.error(res.message || 'Delete failed')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('Delete failed')
      console.error(error)
    }
  }
}

// Update status
const handleStatusChange = async (row: UserType) => {
  try {
    const res = await updateUserStatus(row.id!, row.status)
    if (res.code === 200) {
      ElMessage.success('Status updated successfully')
    } else {
      ElMessage.error(res.message || 'Update failed')
      row.status = row.status === 1 ? 0 : 1
    }
  } catch (error) {
    ElMessage.error('Update failed')
    row.status = row.status === 1 ? 0 : 1
    console.error(error)
  }
}

// Assign roles
const handleAssignRoles = async (row: UserType) => {
  currentUserId.value = row.id
  try {
    const res = await getUserRoleIds(row.id!)
    if (res.code === 200 && res.data) {
      selectedRoleIds.value = res.data
    }
    rolesDialogVisible.value = true
  } catch (error) {
    ElMessage.error('Failed to load user roles')
    console.error(error)
  }
}

// Submit roles
const handleRolesSubmit = async () => {
  rolesSubmitting.value = true
  try {
    const res = await assignRoles({
      userId: currentUserId.value!,
      roleIds: selectedRoleIds.value
    })

    if (res.code === 200) {
      ElMessage.success('Roles assigned successfully')
      rolesDialogVisible.value = false
    } else {
      ElMessage.error(res.message || 'Assignment failed')
    }
  } catch (error) {
    ElMessage.error('Assignment failed')
    console.error(error)
  } finally {
    rolesSubmitting.value = false
  }
}

// Reset password
const handleResetPassword = (row: UserType) => {
  currentUserId.value = row.id
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialogVisible.value = true
}

// Submit password
const handlePasswordSubmit = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return

    passwordSubmitting.value = true
    try {
      const res = await resetPassword({
        userId: currentUserId.value!,
        newPassword: passwordForm.newPassword
      })

      if (res.code === 200) {
        ElMessage.success('Password reset successfully')
        passwordDialogVisible.value = false
      } else {
        ElMessage.error(res.message || 'Reset failed')
      }
    } catch (error) {
      ElMessage.error('Reset failed')
      console.error(error)
    } finally {
      passwordSubmitting.value = false
    }
  })
}

// Submit form
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const apiFunc = isEdit.value ? updateUser : createUser
      const res = await apiFunc(formData)

      if (res.code === 200) {
        ElMessage.success(isEdit.value ? 'Updated successfully' : 'Created successfully')
        dialogVisible.value = false
        await loadUserPage()
      } else {
        ElMessage.error(res.message || 'Operation failed')
      }
    } catch (error) {
      ElMessage.error('Operation failed')
      console.error(error)
    } finally {
      submitting.value = false
    }
  })
}

// Reset form
const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    username: '',
    password: '',
    realName: '',
    nickname: '',
    gender: 0,
    phone: '',
    email: '',
    deptId: undefined,
    isAdmin: 0,
    status: 1
  })
  formRef.value?.clearValidate()
}

// Handle dialog close
const handleDialogClose = () => {
  resetForm()
}

// Handle page size change
const handleSizeChange = () => {
  loadUserPage()
}

// Handle current page change
const handleCurrentChange = () => {
  loadUserPage()
}

onMounted(() => {
  loadUserPage()
  loadDeptTree()
  loadRoleList()
})
</script>

<style scoped lang="scss">
.user-management {
  padding: 20px;

  .mb-4 {
    margin-bottom: 16px;
  }

  .mt-4 {
    margin-top: 16px;
  }
}
</style>
