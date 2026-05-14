<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="分销商名称">
          <el-input v-model="searchForm.distributorName" placeholder="请输入分销商名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.distributorType" placeholder="全部" clearable style="width:120px">
            <el-option label="一级代理" :value="1" />
            <el-option label="二级代理" :value="2" />
            <el-option label="零售商" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="searchForm.city" placeholder="城市" clearable style="width:120px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:100px">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>分销商列表</span>
          <el-button type="primary" @click="handleAdd">新增分销商</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="distributorCode" label="编码" width="120" />
        <el-table-column prop="distributorName" label="分销商名称" min-width="160" />
        <el-table-column prop="distributorType" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.distributorType]?.type" size="small">
              {{ typeTagMap[row.distributorType]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="联系人" width="90" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="city" label="城市" width="90" />
        <el-table-column prop="priceLevel" label="价格等级" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ priceLevelMap[row.priceLevel] || row.priceLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creditLimit" label="信用额度" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.creditLimit) }}</template>
        </el-table-column>
        <el-table-column prop="availableCredit" label="可用额度" width="110" align="right">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.availableCredit <= 0 }">{{ formatMoney(row.availableCredit) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="累计采购" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column prop="paymentTermDays" label="账期(天)" width="80" align="center" />
        <el-table-column prop="username" label="登录账号" width="110" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="handleResetPwd(row)">重置密码</el-button>
            <el-button :type="row.status === 1 ? 'danger' : 'success'" link size="small"
                       @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="mt-16"
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @change="fetchData"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分销商编码" prop="distributorCode">
              <el-input v-model="form.distributorCode" placeholder="如DIST001" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分销商名称" prop="distributorName">
              <el-input v-model="form.distributorName" placeholder="请输入分销商名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="distributorType">
              <el-select v-model="form.distributorType" style="width:100%">
                <el-option label="一级代理" :value="1" />
                <el-option label="二级代理" :value="2" />
                <el-option label="零售商" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格等级" prop="priceLevel">
              <el-select v-model="form.priceLevel" style="width:100%">
                <el-option label="一级价" :value="1" />
                <el-option label="二级价" :value="2" />
                <el-option label="三级价" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="信用额度" prop="creditLimit">
              <el-input-number v-model="form.creditLimit" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账期(天)" prop="paymentTermDays">
              <el-input-number v-model="form.paymentTermDays" :min="0" :max="180" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="省">
              <el-input v-model="form.province" placeholder="如广东省" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="城市">
              <el-input v-model="form.city" placeholder="如广州市" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="详细地址">
              <el-input v-model="form.address" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="登录账号" prop="username">
              <el-input v-model="form.username" placeholder="B端登录账号" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="!isEdit">
            <el-form-item label="初始密码" prop="password">
              <el-input v-model="form.password" type="password" placeholder="至少6位" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>

    <!-- 重置密码弹窗 -->
    <el-dialog v-model="pwdDialogVisible" title="重置密码" width="380px">
      <el-form :model="pwdForm" label-width="80px">
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" placeholder="至少6位" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmResetPwd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import axios from 'axios'

const BASE = '/api/distributor'

const typeTagMap: Record<number, { label: string; type: string }> = {
  1: { label: '一级代理', type: 'danger' },
  2: { label: '二级代理', type: 'warning' },
  3: { label: '零售商', type: 'info' }
}
const priceLevelMap: Record<number, string> = { 1: '一级价', 2: '二级价', 3: '三级价' }

const loading = ref(false)
const saving = ref(false)
const tableData = ref<any[]>([])
const pagination = reactive({ pageNum: 1, pageSize: 20, total: 0 })
const searchForm = reactive({ distributorName: '', distributorType: null, city: '', status: null })

function formatMoney(val: any) {
  if (val == null) return '0.00'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...searchForm, pageNum: pagination.pageNum, pageSize: pagination.pageSize }
    const res = await axios.get(BASE + '/page', { params })
    tableData.value = res.data.data?.records || []
    pagination.total = res.data.data?.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() { pagination.pageNum = 1; fetchData() }
function handleReset() {
  Object.assign(searchForm, { distributorName: '', distributorType: null, city: '', status: null })
  handleSearch()
}

// 新增/编辑
const dialogVisible = ref(false)
const dialogTitle = ref('新增分销商')
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<any>({})
const rules = {
  distributorCode: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  distributorName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  distributorType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增分销商'
  Object.assign(form, {
    distributorCode: '', distributorName: '', distributorType: 1, priceLevel: 1,
    contactPerson: '', contactPhone: '', creditLimit: 0, paymentTermDays: 30,
    province: '', city: '', address: '', username: '', password: '', remark: ''
  })
  dialogVisible.value = true
}

function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑分销商'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

function resetForm() { formRef.value?.clearValidate() }

async function handleSave() {
  await formRef.value?.validate()
  saving.value = true
  try {
    if (isEdit.value) {
      await axios.put(`${BASE}/${form.id}`, form)
    } else {
      await axios.post(BASE, form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  } finally {
    saving.value = false
  }
}

async function handleToggleStatus(row: any) {
  const newStatus = row.status === 1 ? 0 : 1
  const label = newStatus === 1 ? '启用' : '停用'
  await ElMessageBox.confirm(`确定要${label}分销商「${row.distributorName}」吗？`, '提示', { type: 'warning' })
  await axios.put(`${BASE}/${row.id}/status`, null, { params: { status: newStatus } })
  ElMessage.success(`已${label}`)
  fetchData()
}

// 重置密码
const pwdDialogVisible = ref(false)
const pwdForm = reactive({ newPassword: '', distributorId: null as any })

function handleResetPwd(row: any) {
  pwdForm.newPassword = ''
  pwdForm.distributorId = row.id
  pwdDialogVisible.value = true
}

async function confirmResetPwd() {
  if (!pwdForm.newPassword || pwdForm.newPassword.length < 6) {
    ElMessage.warning('密码至少6位')
    return
  }
  await axios.put(`${BASE}/${pwdForm.distributorId}/reset-password`, { newPassword: pwdForm.newPassword })
  ElMessage.success('密码重置成功')
  pwdDialogVisible.value = false
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 16px; }
.search-card { margin-bottom: 12px; }
.mt-16 { margin-top: 16px; }
.text-danger { color: #f56c6c; font-weight: 600; }
</style>
