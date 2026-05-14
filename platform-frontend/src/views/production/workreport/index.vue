<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>工序报工</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">新建报工</el-button>
        </div>
      </template>

      <el-form :model="query" inline class="search-form">
        <el-form-item label="工单编号">
          <el-input v-model="query.orderNo" clearable placeholder="请输入工单编号" style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="reportNo" label="报工单号" width="160" />
        <el-table-column prop="orderNo" label="工单编号" width="160" />
        <el-table-column prop="processName" label="工序名称" width="130" />
        <el-table-column prop="reportQty" label="报工数量" width="100" />
        <el-table-column prop="qualifiedQty" label="合格数量" width="100" />
        <el-table-column prop="defectQty" label="不合格数量" width="110" />
        <el-table-column prop="workHours" label="工时(小时)" width="110" />
        <el-table-column prop="operator" label="操作员" width="100" />
        <el-table-column prop="createTime" label="报工时间" width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @change="loadList"
      />
    </el-card>

    <!-- 新建报工对话框 -->
    <el-dialog v-model="dialogVisible" title="新建工序报工" width="560px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="工单ID" prop="orderId">
          <el-input-number v-model="form.orderId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="工序名称" prop="processName">
          <el-input v-model="form.processName" placeholder="请输入工序名称" />
        </el-form-item>
        <el-form-item label="报工数量" prop="reportQty">
          <el-input-number v-model="form.reportQty" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="合格数量" prop="qualifiedQty">
          <el-input-number v-model="form.qualifiedQty" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="不合格数量">
          <el-input-number v-model="form.defectQty" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="工时(小时)">
          <el-input-number v-model="form.workHours" :min="0" :precision="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="操作员" prop="operator">
          <el-input v-model="form.operator" placeholder="请输入操作员" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">提交报工</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-drawer v-model="detailVisible" title="报工单详情" size="480px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="报工单号">{{ detail.reportNo }}</el-descriptions-item>
        <el-descriptions-item label="工单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="工序名称">{{ detail.processName }}</el-descriptions-item>
        <el-descriptions-item label="操作员">{{ detail.operator }}</el-descriptions-item>
        <el-descriptions-item label="报工数量">{{ detail.reportQty }}</el-descriptions-item>
        <el-descriptions-item label="合格数量">{{ detail.qualifiedQty }}</el-descriptions-item>
        <el-descriptions-item label="不合格数量">{{ detail.defectQty }}</el-descriptions-item>
        <el-descriptions-item label="工时(小时)">{{ detail.workHours }}</el-descriptions-item>
        <el-descriptions-item label="报工时间" :span="2">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/api/production/work-report'
const loading = ref(false)
const submitting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const query = reactive({ orderNo: '', current: 1, size: 10 })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive<any>({ orderId: undefined, processName: '', reportQty: 1, qualifiedQty: 1, defectQty: 0, workHours: 0, operator: '', remark: '' })
const rules = { orderId: [{ required: true, message: '请输入工单ID' }], processName: [{ required: true, message: '请输入工序名称' }], reportQty: [{ required: true, message: '请输入报工数量' }], qualifiedQty: [{ required: true, message: '请输入合格数量' }], operator: [{ required: true, message: '请输入操作员' }] }
const detailVisible = ref(false)
const detail = ref<any>(null)

async function loadList() {
  loading.value = true
  try {
    const { data } = await axios.get(`${BASE}/list`, { params: { current: query.current, size: query.size, orderNo: query.orderNo || undefined } })
    list.value = data.data?.records || data.data || []
    total.value = data.data?.total || list.value.length
  } catch { ElMessage.error('查询失败') } finally { loading.value = false }
}

function resetQuery() { query.orderNo = ''; query.current = 1; loadList() }
function openCreate() { Object.assign(form, { orderId: undefined, processName: '', reportQty: 1, qualifiedQty: 1, defectQty: 0, workHours: 0, operator: '', remark: '' }); dialogVisible.value = true }

async function submitForm() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await axios.post(`${BASE}/create`, form)
    ElMessage.success('报工成功')
    dialogVisible.value = false
    loadList()
  } catch { ElMessage.error('报工失败') } finally { submitting.value = false }
}

async function viewDetail(row: any) {
  try {
    const { data } = await axios.get(`${BASE}/${row.id}`)
    detail.value = data.data
    detailVisible.value = true
  } catch { ElMessage.error('获取详情失败') }
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 12px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
