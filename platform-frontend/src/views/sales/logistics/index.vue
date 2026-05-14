<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>运费配置</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">新增配置</el-button>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="code" label="物流编码" width="120" />
        <el-table-column prop="name" label="物流公司名称" />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="baseFreight" label="基础运费(元)" width="120">
          <template #default="{ row }">¥{{ row.baseFreight }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button :type="row.status === 1 ? 'warning' : 'success'" link @click="toggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑物流配置' : '新增物流配置'" width="520px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="物流编码" prop="code">
          <el-input v-model="form.code" placeholder="如：SF、YTO" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="物流公司名称" prop="name">
          <el-input v-model="form.name" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactPerson" placeholder="业务联系人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" placeholder="联系电话" />
        </el-form-item>
        <el-form-item label="基础运费(元)">
          <el-input-number v-model="form.baseFreight" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="API地址">
          <el-input v-model="form.apiUrl" placeholder="物流API接口地址（可选）" />
        </el-form-item>
        <el-form-item label="API密钥">
          <el-input v-model="form.apiKey" placeholder="API密钥（可选）" show-password />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/sales/logistics/config'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive<any>({ id: undefined, code: '', name: '', contactPerson: '', contactPhone: '', baseFreight: 0, apiUrl: '', apiKey: '', status: 1, remark: '' })
const rules = { code: [{ required: true, message: '请输入物流编码' }], name: [{ required: true, message: '请输入物流公司名称' }] }

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/list`)
    list.value = data.data || []
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function openCreate() {
  isEdit.value = false
  Object.assign(form, { id: undefined, code: '', name: '', contactPerson: '', contactPhone: '', baseFreight: 0, apiUrl: '', apiKey: '', status: 1, remark: '' })
  dialogVisible.value = true
}

function openEdit(row: any) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function submitForm() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await axios.put(`${BASE}/update`, form)
    } else {
      await axios.post(`${BASE}/create`, form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    loadList()
  } catch { ElMessage.error('保存失败') } finally { submitting.value = false }
}

async function toggleStatus(row: any) {
  try {
    await axios.put(`${BASE}/update`, { ...row, status: row.status === 1 ? 0 : 1 })
    ElMessage.success('状态已更新')
    loadList()
  } catch { ElMessage.error('操作失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
