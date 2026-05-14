<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>采购申请单</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">新建申请</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :model="query" inline class="search-form">
        <el-form-item label="状态">
          <el-select v-model="query.requestStatus" clearable placeholder="全部状态" style="width:140px">
            <el-option label="草稿" :value="0" />
            <el-option label="待审批" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
            <el-option label="已取消" :value="9" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="requestNo" label="申请单号" width="180" />
        <el-table-column prop="requestDept" label="申请部门" width="120" />
        <el-table-column prop="requestPerson" label="申请人" width="100" />
        <el-table-column prop="requestReason" label="申请原因" show-overflow-tooltip />
        <el-table-column prop="requestStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.requestStatus)">{{ statusLabel(row.requestStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="warning" link @click="openApprove(row)" v-if="row.requestStatus === 1">审批</el-button>
            <el-button type="danger" link @click="doCancel(row)" v-if="[0,1].includes(row.requestStatus)">取消</el-button>
            <el-button type="danger" link @click="doDelete(row)" v-if="row.requestStatus === 0">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @change="loadList"
      />
    </el-card>

    <!-- 新建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="申请部门" prop="requestDept">
          <el-input v-model="form.requestDept" placeholder="请输入申请部门" />
        </el-form-item>
        <el-form-item label="申请人" prop="requestPerson">
          <el-input v-model="form.requestPerson" placeholder="请输入申请人" />
        </el-form-item>
        <el-form-item label="申请原因" prop="requestReason">
          <el-input v-model="form.requestReason" type="textarea" :rows="3" placeholder="请输入申请原因" />
        </el-form-item>
        <el-form-item label="紧急程度">
          <el-select v-model="form.urgencyLevel" placeholder="请选择">
            <el-option label="普通" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="特急" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="期望到货日">
          <el-date-picker v-model="form.expectedDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>

    <!-- 审批对话框 -->
    <el-dialog v-model="approveVisible" title="审批采购申请" width="480px">
      <el-form :model="approveForm" label-width="90px">
        <el-form-item label="审批结果">
          <el-radio-group v-model="approveForm.approved">
            <el-radio :label="true">通过</el-radio>
            <el-radio :label="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.approveRemark" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApprove" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="申请单详情" size="500px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="申请单号">{{ detail.requestNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(detail.requestStatus)">{{ statusLabel(detail.requestStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请部门">{{ detail.requestDept }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detail.requestPerson }}</el-descriptions-item>
        <el-descriptions-item label="申请原因" :span="2">{{ detail.requestReason }}</el-descriptions-item>
        <el-descriptions-item label="申请时间" :span="2">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top:16px" v-if="detail?.items?.length">
        <div style="font-weight:600;margin-bottom:8px">申请明细</div>
        <el-table :data="detail.items" border size="small">
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column prop="quantity" label="申请数量" width="90" />
          <el-table-column prop="unit" label="单位" width="70" />
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/api/purchase/request'

const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ requestStatus: undefined as any, pageNum: 1, pageSize: 10 })

const dialogVisible = ref(false)
const dialogTitle = ref('新建采购申请')
const formRef = ref()
const form = reactive<any>({ requestDept: '', requestPerson: '', requestReason: '', urgencyLevel: 1, expectedDate: '', remark: '' })
const rules = { requestDept: [{ required: true, message: '请输入申请部门' }], requestPerson: [{ required: true, message: '请输入申请人' }], requestReason: [{ required: true, message: '请输入申请原因' }] }

const approveVisible = ref(false)
const approveForm = reactive({ requestId: 0 as any, approved: true, approveRemark: '' })
const detailVisible = ref(false)
const detail = ref<any>(null)

const statusLabel = (s: number) => ({ 0: '草稿', 1: '待审批', 2: '已通过', 3: '已拒绝', 9: '已取消' }[s] || '未知')
const statusType = (s: number) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 9: '' }[s] || 'info')

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/list`, { params: { requestStatus: query.requestStatus || undefined, pageNum: query.pageNum, pageSize: query.pageSize } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function resetQuery() { query.requestStatus = undefined; query.pageNum = 1; loadList() }

function openCreate() {
  Object.assign(form, { id: undefined, requestDept: '', requestPerson: '', requestReason: '', urgencyLevel: 1, expectedDate: '', remark: '' })
  dialogTitle.value = '新建采购申请'
  dialogVisible.value = true
}

async function submitForm() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await axios.post(`${BASE}/create`, form)
    ElMessage.success('提交成功')
    dialogVisible.value = false
    loadList()
  } catch { ElMessage.error('提交失败') } finally { submitting.value = false }
}

function openApprove(row: any) {
  approveForm.requestId = row.id
  approveForm.approved = true
  approveForm.approveRemark = ''
  approveVisible.value = true
}

async function submitApprove() {
  submitting.value = true
  try {
    await axios.post(`${BASE}/approve`, approveForm)
    ElMessage.success('审批完成')
    approveVisible.value = false
    loadList()
  } catch { ElMessage.error('审批失败') } finally { submitting.value = false }
}

async function viewDetail(row: any) {
  try {
    const { data } = await axios.get(`${BASE}/detail/${row.id}`)
    detail.value = data.data
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

async function doCancel(row: any) {
  await ElMessageBox.confirm('确认取消该申请单？', '提示', { type: 'warning' })
  try {
    await axios.post(`${BASE}/cancel/${row.id}`)
    ElMessage.success('已取消')
    loadList()
  } catch { ElMessage.error('操作失败') }
}

async function doDelete(row: any) {
  await ElMessageBox.confirm('确认删除该申请单？', '提示', { type: 'warning' })
  try {
    await axios.delete(`${BASE}/delete/${row.id}`)
    ElMessage.success('已删除')
    loadList()
  } catch { ElMessage.error('删除失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
