<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="券名称">
          <el-input v-model="searchForm.couponName" placeholder="请输入优惠券名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="券类型">
          <el-select v-model="searchForm.couponType" placeholder="全部" clearable style="width:130px">
            <el-option label="满减券" value="DISCOUNT" />
            <el-option label="折扣券" value="RATE" />
            <el-option label="兑换券" value="EXCHANGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:100px">
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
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
          <span>优惠券模板</span>
          <el-button type="primary" @click="handleAdd">新增优惠券</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="couponName" label="券名称" min-width="150" />
        <el-table-column prop="couponType" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.couponType === 'DISCOUNT' ? 'danger' : row.couponType === 'RATE' ? 'warning' : 'primary'" size="small">
              {{ { DISCOUNT: '满减', RATE: '折扣', EXCHANGE: '兑换' }[row.couponType] || row.couponType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="couponAmount" label="优惠金额" width="100" align="right">
          <template #default="{ row }">{{ row.couponAmount ? '¥' + row.couponAmount : '-' }}</template>
        </el-table-column>
        <el-table-column prop="minimumAmount" label="使用门槛" width="100" align="right">
          <template #default="{ row }">{{ row.minimumAmount ? '满¥' + row.minimumAmount : '无门槛' }}</template>
        </el-table-column>
        <el-table-column prop="requiredPoints" label="兑换积分" width="90" align="right">
          <template #default="{ row }">{{ row.requiredPoints || '-' }}</template>
        </el-table-column>
        <el-table-column prop="totalCount" label="发行数量" width="90" align="right" />
        <el-table-column prop="usedCount" label="已用数量" width="90" align="right" />
        <el-table-column prop="startTime" label="有效期开始" width="130">
          <template #default="{ row }">{{ formatDate(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="有效期结束" width="130">
          <template #default="{ row }">{{ formatDate(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status == 1 ? 'success' : 'danger'" size="small">{{ row.status == 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑优惠券' : '新增优惠券'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="券名称" prop="couponName">
          <el-input v-model="form.couponName" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="券类型" prop="couponType">
          <el-select v-model="form.couponType" style="width:100%">
            <el-option label="满减券" value="DISCOUNT" />
            <el-option label="折扣券" value="RATE" />
            <el-option label="兑换券" value="EXCHANGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="优惠金额">
          <el-input-number v-model="form.couponAmount" :min="0" :precision="2" style="width:100%" placeholder="满减金额" />
        </el-form-item>
        <el-form-item label="使用门槛">
          <el-input-number v-model="form.minimumAmount" :min="0" :precision="2" style="width:100%" placeholder="0表示无门槛" />
        </el-form-item>
        <el-form-item label="兑换积分">
          <el-input-number v-model="form.requiredPoints" :min="0" style="width:100%" placeholder="积分兑换所需积分数" />
        </el-form-item>
        <el-form-item label="发行数量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="有效期" prop="startTime">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width:100%"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
const dateRange = ref<string[]>([])

const searchForm = reactive({ couponName: '', couponType: '', status: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({
  id: null, couponName: '', couponType: 'DISCOUNT', couponAmount: null as number | null,
  minimumAmount: 0, requiredPoints: 0, totalCount: 100, startTime: '', endTime: '', status: 1
})
const rules = {
  couponName: [{ required: true, message: '请输入券名称', trigger: 'blur' }],
  couponType: [{ required: true, message: '请选择券类型', trigger: 'change' }],
  totalCount: [{ required: true, message: '请输入发行数量', trigger: 'blur' }]
}

const formatDate = (t: string) => t ? t.substring(0, 10) : '-'

const handleDateChange = (val: string[]) => {
  if (val && val.length === 2) {
    form.startTime = val[0] + 'T00:00:00'
    form.endTime = val[1] + 'T23:59:59'
  } else {
    form.startTime = ''
    form.endTime = ''
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.couponName) params.couponName = searchForm.couponName
    if (searchForm.couponType) params.couponType = searchForm.couponType
    if (searchForm.status !== '') params.status = searchForm.status
    const res = await axios.get('/api/mall/coupon-template/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { couponName: '', couponType: '', status: '' }); pagination.current = 1; loadData() }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, couponName: '', couponType: 'DISCOUNT', couponAmount: null, minimumAmount: 0, requiredPoints: 0, totalCount: 100, startTime: '', endTime: '', status: 1 })
  dateRange.value = []
  dialogVisible.value = true
}
const handleEdit = (row: any) => {
  isEdit.value = true
  Object.assign(form, row)
  dateRange.value = row.startTime && row.endTime ? [row.startTime.substring(0, 10), row.endTime.substring(0, 10)] : []
  dialogVisible.value = true
}
const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确定删除优惠券"${row.couponName}"？`, '提示', { type: 'warning' })
  try {
    const res = await axios.delete(`/api/mall/coupon-template/delete/${row.id}`)
    if (res.data.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('删除失败') }
}
const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    const url = isEdit.value ? '/api/mall/coupon-template/update' : '/api/mall/coupon-template/create'
    const method = isEdit.value ? 'put' : 'post'
    const res = await axios[method](url, form)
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
