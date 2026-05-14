<template>
  <div class="warehouse-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="仓库名称">
          <el-input
            v-model="searchForm.warehouseName"
            placeholder="请输入仓库名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="仓库类型">
          <el-select
            v-model="searchForm.warehouseType"
            placeholder="请选择类型"
            clearable
            style="width: 140px"
          >
            <el-option label="成品库" :value="1" />
            <el-option label="原料库" :value="2" />
            <el-option label="中转库" :value="3" />
            <el-option label="前置仓" :value="4" />
            <el-option label="虚拟仓" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库分类">
          <el-select v-model="searchForm.warehouseCategory" placeholder="全部" clearable style="width: 120px">
            <el-option label="实体仓" value="PHYSICAL" />
            <el-option label="前置仓" value="FORWARD" />
            <el-option label="虚拟仓" value="VIRTUAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 100px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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
        <el-icon><Plus /></el-icon>新增仓库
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
        <el-table-column prop="warehouseCode" label="仓库编码" width="140" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="仓库名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="warehouseType" label="仓库类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.warehouseType === 1" type="success" size="small">成品库</el-tag>
            <el-tag v-else-if="row.warehouseType === 2" type="warning" size="small">原料库</el-tag>
            <el-tag v-else-if="row.warehouseType === 3" type="info" size="small">中转库</el-tag>
            <el-tag v-else-if="row.warehouseType === 4" type="" size="small">前置仓</el-tag>
            <el-tag v-else-if="row.warehouseType === 5" type="danger" size="small">虚拟仓</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="warehouseCategory" label="分类" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.warehouseCategory === 'PHYSICAL'" type="success" size="small">实体仓</el-tag>
            <el-tag v-else-if="row.warehouseCategory === 'FORWARD'" type="" size="small">前置仓</el-tag>
            <el-tag v-else-if="row.warehouseCategory === 'VIRTUAL'" type="danger" size="small">虚拟仓</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="virtualType" label="虚拟仓类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.virtualType === 'PRESALE'" type="warning" size="small">预售仓</el-tag>
            <el-tag v-else-if="row.virtualType === 'CAMPAIGN'" type="danger" size="small">大促仓</el-tag>
            <el-tag v-else-if="row.virtualType === 'FESTIVAL'" type="" size="small">节日仓</el-tag>
            <el-tag v-else-if="row.virtualType === 'CHANNEL'" type="info" size="small">渠道仓</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="manager" label="负责人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="address" label="仓库地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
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
              {{ row.status === 1 ? '禁用' : '启用' }}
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
      width="600px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        class="dialog-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="仓库编码" prop="warehouseCode">
              <el-input
                v-model="formData.warehouseCode"
                placeholder="如：WH001"
                :disabled="isEdit"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="仓库名称" prop="warehouseName">
              <el-input v-model="formData.warehouseName" placeholder="请输入仓库名称" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="仓库类型" prop="warehouseType">
              <el-select v-model="formData.warehouseType" placeholder="请选择" style="width: 100%">
                <el-option label="成品库" :value="1" />
                <el-option label="原料库" :value="2" />
                <el-option label="中转库" :value="3" />
                <el-option label="前置仓" :value="4" />
                <el-option label="虚拟仓" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="仓库分类">
              <el-select v-model="formData.warehouseCategory" placeholder="请选择" style="width: 100%">
                <el-option label="实体仓" value="PHYSICAL" />
                <el-option label="前置仓" value="FORWARD" />
                <el-option label="虚拟仓" value="VIRTUAL" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="formData.warehouseCategory === 'VIRTUAL'">
          <el-col :span="12">
            <el-form-item label="虚拟仓类型">
              <el-select v-model="formData.virtualType" placeholder="请选择" style="width: 100%">
                <el-option label="预售仓" value="PRESALE" />
                <el-option label="大促仓" value="CAMPAIGN" />
                <el-option label="节日仓" value="FESTIVAL" />
                <el-option label="渠道仓" value="CHANNEL" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="formData.warehouseCategory === 'FORWARD'">
          <el-col :span="8">
            <el-form-item label="纬度">
              <el-input-number v-model="formData.latitude" :precision="6" style="width:100%" placeholder="如39.9042" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="经度">
              <el-input-number v-model="formData.longitude" :precision="6" style="width:100%" placeholder="如116.4074" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="服务半径(km)">
              <el-input-number v-model="formData.serviceRadius" :min="1" :max="500" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-input v-model="formData.manager" placeholder="请输入负责人姓名" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="仓库地址">
          <el-input v-model="formData.address" placeholder="请输入仓库详细地址" clearable />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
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

// =================== 响应式数据 ===================
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()

const searchForm = reactive({
  warehouseName: '',
  warehouseType: null as number | null,
  warehouseCategory: '' as string,
  status: null as number | null
})

const pagination = reactive({
  current: 1,
  size: 10
})

const formData = reactive({
  id: null as number | null,
  warehouseCode: '',
  warehouseName: '',
  warehouseType: null as number | null,
  warehouseCategory: 'PHYSICAL' as string,
  virtualType: '' as string,
  latitude: null as number | null,
  longitude: null as number | null,
  serviceRadius: 50 as number,
  manager: '',
  contactPhone: '',
  address: '',
  status: 1,
  remark: ''
})

const formRules = {
  warehouseCode: [
    { required: true, message: '请输入仓库编码', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2到20个字符', trigger: 'blur' }
  ],
  warehouseName: [
    { required: true, message: '请输入仓库名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符', trigger: 'blur' }
  ],
  warehouseType: [
    { required: true, message: '请选择仓库类型', trigger: 'change' }
  ]
}

// =================== 计算属性 ===================
const dialogTitle = ref('新增仓库')

// =================== 数据加载 ===================
const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size
    }
    if (searchForm.warehouseName) params.warehouseName = searchForm.warehouseName
    if (searchForm.warehouseType !== null) params.warehouseType = searchForm.warehouseType
    if (searchForm.warehouseCategory) params.warehouseCategory = searchForm.warehouseCategory
    if (searchForm.status !== null) params.status = searchForm.status

    const res = await axios.get(`${BASE_URL}/system/warehouse/page`, { params })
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

// =================== 搜索/重置 ===================
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.warehouseName = ''
  searchForm.warehouseType = null
  searchForm.warehouseCategory = ''
  searchForm.status = null
  pagination.current = 1
  loadData()
}

// =================== 分页 ===================
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  loadData()
}

const handleCurrentChange = (page: number) => {
  pagination.current = page
  loadData()
}

// =================== 多选 ===================
const handleSelectionChange = (rows: any[]) => {
  selectedIds.value = rows.map(r => r.id)
}

// =================== 新增 ===================
const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新增仓库'
  resetFormData()
  dialogVisible.value = true
}

// =================== 编辑 ===================
const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '编辑仓库'
  Object.assign(formData, {
    id: row.id,
    warehouseCode: row.warehouseCode,
    warehouseName: row.warehouseName,
    warehouseType: row.warehouseType,
    warehouseCategory: row.warehouseCategory || 'PHYSICAL',
    virtualType: row.virtualType || '',
    latitude: row.latitude || null,
    longitude: row.longitude || null,
    serviceRadius: row.serviceRadius || 50,
    manager: row.manager || '',
    contactPhone: row.contactPhone || '',
    address: row.address || '',
    status: row.status ?? 1,
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

// =================== 启用/禁用切换 ===================
const handleToggleStatus = async (row: any) => {
  const newStatus = row.status === 1 ? 0 : 1
  const label = newStatus === 1 ? '启用' : '禁用'
  try {
    await ElMessageBox.confirm(`确定要${label}仓库【${row.warehouseName}】吗？`, '提示', {
      type: 'warning'
    })
    const res = await axios.put(`${BASE_URL}/system/warehouse`, {
      id: row.id,
      warehouseCode: row.warehouseCode,
      warehouseName: row.warehouseName,
      warehouseType: row.warehouseType,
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

// =================== 删除 ===================
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除仓库【${row.warehouseName}】吗？此操作不可恢复！`, '警告', {
      type: 'warning',
      confirmButtonText: '确定删除',
      confirmButtonClass: 'el-button--danger'
    })
    const res = await axios.delete(`${BASE_URL}/system/warehouse/${row.id}`)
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

// =================== 批量删除 ===================
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条记录吗？`, '警告', {
      type: 'warning'
    })
    const results = await Promise.all(
      selectedIds.value.map(id => axios.delete(`${BASE_URL}/system/warehouse/${id}`))
    )
    const successCount = results.filter(r => r.data.code === 200).length
    ElMessage.success(`成功删除 ${successCount} 条记录`)
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('批量删除失败')
  }
}

// =================== 提交 ===================
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      let res
      if (isEdit.value) {
        res = await axios.put(`${BASE_URL}/system/warehouse`, { ...formData })
      } else {
        res = await axios.post(`${BASE_URL}/system/warehouse`, { ...formData })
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

// =================== 对话框关闭 ===================
const handleDialogClose = () => {
  formRef.value?.resetFields()
  resetFormData()
}

const resetFormData = () => {
  Object.assign(formData, {
    id: null,
    warehouseCode: '',
    warehouseName: '',
    warehouseType: null,
    warehouseCategory: 'PHYSICAL',
    virtualType: '',
    latitude: null,
    longitude: null,
    serviceRadius: 50,
    manager: '',
    contactPhone: '',
    address: '',
    status: 1,
    remark: ''
  })
}

// =================== 初始化 ===================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.warehouse-container {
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
