<template>
  <div class="bom-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="成品名称">
          <el-input
            v-model="searchForm.productName"
            placeholder="请输入成品名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 130px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>新增BOM
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="bomCode" label="BOM编码" width="140" />
        <el-table-column prop="productCode" label="成品编码" width="140" />
        <el-table-column prop="productName" label="成品名称" min-width="160" />
        <el-table-column prop="version" label="版本" width="100" align="center" />
        <el-table-column prop="details" label="物料数量" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info">{{ row.details ? row.details.length : 0 }} 项</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">
              <el-icon><View /></el-icon>详情
            </el-button>
            <el-button type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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
      width="820px"
      :close-on-click-modal="false"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="BOM编码" prop="bomCode">
              <el-input v-model="form.bomCode" placeholder="请输入BOM编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="BOM版本" prop="version">
              <el-input v-model="form.version" placeholder="如 V1.0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="成品编码" prop="productCode">
              <el-input v-model="form.productCode" placeholder="请输入成品编码" @blur="fillProductName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="成品名称" prop="productName">
              <el-input v-model="form.productName" placeholder="成品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- BOM明细 -->
        <el-divider content-position="left">物料明细</el-divider>
        <div class="detail-toolbar">
          <el-button type="primary" size="small" @click="addDetail">
            <el-icon><Plus /></el-icon>添加物料
          </el-button>
        </div>
        <el-table :data="form.details" border size="small" class="detail-table">
          <el-table-column label="序号" width="55" align="center">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column label="原料编码" min-width="130">
            <template #default="{ row }">
              <el-input v-model="row.materialCode" placeholder="原料编码" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="原料名称" min-width="150">
            <template #default="{ row }">
              <el-input v-model="row.materialName" placeholder="原料名称" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="原料类型" width="120">
            <template #default="{ row }">
              <el-select v-model="row.materialType" placeholder="类型" size="small">
                <el-option label="原料" :value="1" />
                <el-option label="半成品" :value="2" />
                <el-option label="耗材" :value="4" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="用量" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="0" :precision="4" size="small" style="width:90px" />
            </template>
          </el-table-column>
          <el-table-column label="单位" width="80">
            <template #default="{ row }">
              <el-input v-model="row.unit" placeholder="单位" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="损耗率(%)" width="110">
            <template #default="{ row }">
              <el-input-number v-model="row.lossRate" :min="0" :max="100" :precision="2" size="small" style="width:90px" />
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="110">
            <template #default="{ row }">
              <el-input v-model="row.remark" placeholder="备注" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="60" align="center">
            <template #default="{ $index }">
              <el-button type="danger" link size="small" @click="removeDetail($index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="BOM详情" width="750px">
      <el-descriptions :column="2" border v-if="currentBom">
        <el-descriptions-item label="BOM编码">{{ currentBom.bomCode }}</el-descriptions-item>
        <el-descriptions-item label="BOM版本">{{ currentBom.version }}</el-descriptions-item>
        <el-descriptions-item label="成品编码">{{ currentBom.productCode }}</el-descriptions-item>
        <el-descriptions-item label="成品名称">{{ currentBom.productName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentBom.status === 1 ? 'success' : 'danger'">
            {{ currentBom.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentBom.createTime }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">物料明细</el-divider>
      <el-table :data="currentBom?.details" border size="small" v-if="currentBom">
        <el-table-column prop="materialCode" label="原料编码" width="130" />
        <el-table-column prop="materialName" label="原料名称" min-width="150" />
        <el-table-column prop="materialTypeName" label="类型" width="80" align="center" />
        <el-table-column prop="quantity" label="用量" width="90" align="center" />
        <el-table-column prop="unit" label="单位" width="70" align="center" />
        <el-table-column prop="lossRate" label="损耗率(%)" width="100" align="center" />
        <el-table-column prop="remark" label="备注" min-width="110" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, View } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE_URL = '/api/masterdata/bom'

// 表格
const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ productName: '', status: null })
const pagination = reactive({ current: 1, size: 10, total: 0 })

// 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增BOM')
const submitting = ref(false)
const formRef = ref(null)
const detailVisible = ref(false)
const currentBom = ref(null)

const form = reactive({
  id: null,
  bomCode: '',
  productId: null,
  productCode: '',
  productName: '',
  version: 'V1.0',
  status: 1,
  details: []
})

const rules = {
  bomCode: [{ required: true, message: '请输入BOM编码', trigger: 'blur' }],
  productCode: [{ required: true, message: '请输入成品编码', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入成品名称', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      productName: searchForm.productName || undefined,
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
  searchForm.productName = ''
  searchForm.status = null
  handleSearch()
}

function handleCreate() {
  dialogTitle.value = '新增BOM'
  resetForm()
  dialogVisible.value = true
}

async function handleEdit(row) {
  dialogTitle.value = '编辑BOM'
  resetForm()
  try {
    const res = await axios.get(`${BASE_URL}/${row.id}`)
    if (res.data.code === 200) {
      const d = res.data.data
      form.id = d.id
      form.bomCode = d.bomCode
      form.productCode = d.productCode
      form.productName = d.productName
      form.version = d.version
      form.status = d.status
      form.details = (d.details || []).map(item => ({ ...item }))
      dialogVisible.value = true
    }
  } catch (e) {
    ElMessage.error('获取详情失败')
  }
}

async function handleView(row) {
  try {
    const res = await axios.get(`${BASE_URL}/${row.id}`)
    if (res.data.code === 200) {
      currentBom.value = res.data.data
      detailVisible.value = true
    }
  } catch (e) {
    ElMessage.error('获取详情失败')
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除 BOM "${row.bomCode}"？`, '提示', { type: 'warning' })
  try {
    const res = await axios.delete(`${BASE_URL}/${row.id}`)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchData()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (e) {
    ElMessage.error('删除失败')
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

function addDetail() {
  form.details.push({
    materialCode: '',
    materialName: '',
    materialType: 1,
    quantity: 1,
    unit: 'kg',
    lossRate: 0,
    remark: ''
  })
}

function removeDetail(index) {
  form.details.splice(index, 1)
}

function fillProductName() {
  // 可后续联动查询成品信息
}

function resetForm() {
  form.id = null
  form.bomCode = ''
  form.productId = null
  form.productCode = ''
  form.productName = ''
  form.version = 'V1.0'
  form.status = 1
  form.details = []
  formRef.value?.clearValidate()
}

onMounted(fetchData)
</script>

<style scoped>
.bom-container { padding: 0; }
.search-card { margin-bottom: 12px; }
.toolbar-card { margin-bottom: 12px; }
.table-card { }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
.detail-toolbar { margin-bottom: 8px; }
.detail-table { margin-top: 4px; }
</style>
