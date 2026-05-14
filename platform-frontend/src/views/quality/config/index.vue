<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="项目类型">
          <el-select v-model="searchForm.itemType" placeholder="全部" clearable style="width:120px">
            <el-option label="外观" :value="1" />
            <el-option label="尺寸" :value="2" />
            <el-option label="性能" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>质检项配置</span>
          <el-button type="primary" @click="handleAdd">新增配置</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="configId" label="ID" width="70" align="center" />
        <el-table-column prop="itemCode" label="质检项编码" width="130" />
        <el-table-column prop="itemName" label="质检项名称" min-width="150" />
        <el-table-column prop="itemType" label="项目类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="[,'','primary','success','info'][row.itemType]">
              {{ { 1:'外观', 2:'尺寸', 3:'性能', 4:'其他' }[row.itemType] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="standardDesc" label="标准描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="isRequired" label="是否必检" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.isRequired === 1 ? 'danger' : 'info'">
              {{ row.isRequired === 1 ? '必检' : '可选' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column prop="isActive" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isActive"
              :active-value="1"
              :inactive-value="0"
              @change="handleToggleActive(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑质检项' : '新增质检项'" width="540px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="质检项编码" prop="itemCode">
          <el-input v-model="form.itemCode" placeholder="如：APP-001" />
        </el-form-item>
        <el-form-item label="质检项名称" prop="itemName">
          <el-input v-model="form.itemName" placeholder="如：外观检查" />
        </el-form-item>
        <el-form-item label="项目类型" prop="itemType">
          <el-select v-model="form.itemType" style="width:100%">
            <el-option label="外观" :value="1" />
            <el-option label="尺寸" :value="2" />
            <el-option label="性能" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="标准描述">
          <el-input v-model="form.standardDesc" type="textarea" :rows="3" placeholder="请描述质检标准" />
        </el-form-item>
        <el-form-item label="是否必检">
          <el-switch v-model="form.isRequired" :active-value="1" :inactive-value="0" active-text="必检" inactive-text="可选" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.isActive" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const searchForm = reactive({ itemType: null })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({
  configId: null, itemCode: '', itemName: '', itemType: 1,
  standardDesc: '', isRequired: 1, sortOrder: 0, isActive: 1
})
const rules = {
  itemCode: [{ required: true, message: '请输入质检项编码', trigger: 'blur' }],
  itemName: [{ required: true, message: '请输入质检项名称', trigger: 'blur' }],
  itemType: [{ required: true, message: '请选择项目类型', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.itemType) params.itemType = searchForm.itemType
    const res = await axios.get('/api/quality/config/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.itemType = null; pagination.current = 1; loadData() }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { configId: null, itemCode: '', itemName: '', itemType: 1, standardDesc: '', isRequired: 1, sortOrder: 0, isActive: 1 })
  dialogVisible.value = true
}
const handleEdit = (row: any) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}
const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确定删除质检项"${row.itemName}"？`, '提示', { type: 'warning' })
  try {
    const res = await axios.delete(`/api/quality/config/${row.configId}`)
    if (res.data.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('删除失败') }
}
const handleToggleActive = async (row: any) => {
  try {
    await axios.put(`/api/quality/config/${row.configId}/active`, null, { params: { isActive: row.isActive } })
    ElMessage.success('状态更新成功')
  } catch {
    row.isActive = row.isActive === 1 ? 0 : 1
    ElMessage.error('更新失败')
  }
}
const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    const res = isEdit.value
      ? await axios.put(`/api/quality/config/${form.configId}`, form)
      : await axios.post('/api/quality/config', form)
    if (res.data.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('保存失败') }
  finally { submitLoading.value = false }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
