<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="姓名">
          <el-input v-model="searchForm.name" placeholder="输入姓名搜索" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:110px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">新增导购员</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header><span>导购员管理</span></template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="nickname" label="昵称" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="storeName" label="所属门店" width="140" />
        <el-table-column prop="totalOrders" label="代客下单数" width="110" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleStats(row)">{{ row.totalOrders || 0 }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="累计金额" width="110" align="right">
          <template #default="{ row }">¥{{ Number(row.totalAmount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleShare(row)">生成链接</el-button>
            <el-button :type="row.status === 1 ? 'info' : 'success'" link @click="handleToggle(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="顾客看到的名字（不填则显示姓名）" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>

    <!-- 业绩详情弹窗 -->
    <el-dialog v-model="statsVisible" title="导购员业绩详情" width="600px">
      <div v-if="statsData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ statsData.staffName }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ statsData.nickname }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ statsData.phone }}</el-descriptions-item>
          <el-descriptions-item label="代客下单数">{{ statsData.totalOrders || 0 }} 单</el-descriptions-item>
          <el-descriptions-item label="累计金额">¥{{ Number(statsData.totalAmount || 0).toFixed(2) }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:20px" v-if="statsData.productStats && statsData.productStats.length">
          <div style="font-weight:600;margin-bottom:10px">商品销售明细</div>
          <el-table :data="statsData.productStats" border size="small">
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column prop="saleCount" label="销售数量" width="100" align="center" />
            <el-table-column prop="saleAmount" label="销售金额" width="120" align="right">
              <template #default="{ row }">¥{{ Number(row.saleAmount || 0).toFixed(2) }}</template>
            </el-table-column>
          </el-table>
        </div>
        <el-empty v-else description="暂无代客下单记录" :image-size="60" style="margin-top:20px" />
      </div>
    </el-dialog>

    <!-- 生成分享链接弹窗 -->
    <el-dialog v-model="shareVisible" title="生成代客下单链接" width="520px">
      <el-form label-width="90px">
        <el-form-item label="选择商品">
          <el-input v-model="shareProductId" placeholder="请输入商品ID" type="number" style="width:200px" />
          <el-button type="primary" style="margin-left:10px" @click="handleGenShare">生成</el-button>
        </el-form-item>
        <template v-if="shareParams">
          <el-form-item label="页面路径">
            <el-input :value="shareParams.fullPath" readonly>
              <template #append>
                <el-button @click="copyText(shareParams.fullPath)">复制</el-button>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="说明">
            <el-text type="info" size="small">
              将此路径配置为小程序二维码或分享链接，顾客扫码后将看到"{{ shareParams.staffName }} 为您推荐了这件商品"
            </el-text>
          </el-form-item>
        </template>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import {
  getGuideStaffPage, addGuideStaff, updateGuideStaff,
  toggleGuideStaff, deleteGuideStaff, getGuideStaffStats, generateShareParams
} from '@/api/mall/guide-staff'

const loading = ref(false)
const tableData = ref<any[]>([])
const searchForm = reactive({ name: '', status: undefined as number | undefined })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

// 表单弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增导购员')
const submitting = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ id: undefined as number | undefined, name: '', nickname: '', phone: '', remark: '' })
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

// 业绩弹窗
const statsVisible = ref(false)
const statsData = ref<any>(null)

// 分享链接弹窗
const shareVisible = ref(false)
const shareStaffId = ref<number>(0)
const shareProductId = ref('')
const shareParams = ref<any>(null)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res: any = await getGuideStaffPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      name: searchForm.name || undefined,
      status: searchForm.status
    })
    if (res && res.code === 200) {
      tableData.value = res.data?.records || []
      pagination.total = res.data?.total || 0
    }
  } finally {
    loading.value = false
  }
}

function handleSearch() { pagination.pageNum = 1; loadData() }
function handleReset() { searchForm.name = ''; searchForm.status = undefined; pagination.pageNum = 1; loadData() }

function handleAdd() {
  dialogTitle.value = '新增导购员'
  Object.assign(form, { id: undefined, name: '', nickname: '', phone: '', remark: '' })
  dialogVisible.value = true
}

function handleEdit(row: any) {
  dialogTitle.value = '编辑导购员'
  Object.assign(form, { id: row.id, name: row.name, nickname: row.nickname || '', phone: row.phone, remark: row.remark || '' })
  dialogVisible.value = true
}

function resetForm() { formRef.value?.resetFields() }

async function handleSubmit() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    if (form.id) {
      await updateGuideStaff({ id: form.id, name: form.name, nickname: form.nickname, phone: form.phone, remark: form.remark })
      ElMessage.success('修改成功')
    } else {
      await addGuideStaff({ name: form.name, nickname: form.nickname, phone: form.phone, remark: form.remark })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleToggle(row: any) {
  const action = row.status === 1 ? '禁用' : '启用'
  await ElMessageBox.confirm(`确认${action}导购员"${row.name}"？`, '提示', { type: 'warning' })
  await toggleGuideStaff(row.id)
  ElMessage.success(`${action}成功`)
  loadData()
}

async function handleDelete(row: any) {
  await ElMessageBox.confirm(`确认删除导购员"${row.name}"？删除后不可恢复`, '警告', { type: 'warning' })
  await deleteGuideStaff(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleStats(row: any) {
  statsData.value = null
  statsVisible.value = true
  const res: any = await getGuideStaffStats(row.id)
  if (res && res.code === 200) statsData.value = res.data
}

function handleShare(row: any) {
  shareStaffId.value = row.id
  shareProductId.value = ''
  shareParams.value = null
  shareVisible.value = true
}

async function handleGenShare() {
  if (!shareProductId.value) { ElMessage.warning('请输入商品ID'); return }
  const res: any = await generateShareParams(shareStaffId.value, Number(shareProductId.value))
  if (res && res.code === 200) {
    shareParams.value = res.data
    ElMessage.success('生成成功')
  } else {
    ElMessage.error(res?.message || '生成失败')
  }
}

function copyText(text: string) {
  navigator.clipboard.writeText(text).then(() => ElMessage.success('已复制到剪贴板'))
}

function formatTime(t: string) {
  if (!t) return '-'
  return t.replace('T', ' ').substring(0, 19)
}
</script>

<style scoped>
.page-container { padding: 16px; }
.search-card { margin-bottom: 16px; }
.table-card { }
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
