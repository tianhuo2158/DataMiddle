<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.activityName" placeholder="请输入" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:120px">
            <el-option label="未开始" value="PENDING" />
            <el-option label="进行中" value="ACTIVE" />
            <el-option label="已结束" value="ENDED" />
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
          <span>秒杀活动列表</span>
          <el-button type="primary" @click="handleAdd">新增秒杀</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="activityName" label="活动名称" min-width="150" />
        <el-table-column prop="productId" label="商品ID" width="90" align="center" />
        <el-table-column prop="seckillPrice" label="秒杀价" width="100" align="right">
          <template #default="{ row }">
            <span style="color:#f56c6c;font-weight:600">¥{{ row.seckillPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="原价" width="100" align="right">
          <template #default="{ row }">¥{{ row.originalPrice }}</template>
        </el-table-column>
        <el-table-column prop="totalStock" label="总库存" width="90" align="center" />
        <el-table-column prop="soldCount" label="已售" width="80" align="center" />
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getSeckillStatusType(row.status)">{{ getSeckillStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 'ACTIVE'" type="warning" link @click="handleEnd(row)">结束</el-button>
            <el-button v-if="row.status !== 'ACTIVE'" type="danger" link @click="handleDelete(row)">删除</el-button>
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
    <el-dialog v-model="formVisible" :title="isEdit ? '编辑秒杀活动' : '新增秒杀活动'" width="560px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="form.activityName" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="商品ID" prop="productId">
          <el-input-number v-model="form.productId" :min="1" placeholder="商品ID" style="width:100%" />
        </el-form-item>
        <el-form-item label="秒杀价格" prop="seckillPrice">
          <el-input-number v-model="form.seckillPrice" :min="0.01" :precision="2" placeholder="秒杀价格" style="width:100%" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="form.originalPrice" :min="0.01" :precision="2" placeholder="商品原价" style="width:100%" />
        </el-form-item>
        <el-form-item label="秒杀库存" prop="totalStock">
          <el-input-number v-model="form.totalStock" :min="1" placeholder="秒杀总库存" style="width:100%" />
        </el-form-item>
        <el-form-item label="每人限购">
          <el-input-number v-model="form.limitPerUser" :min="1" :max="99" placeholder="每人限购数量" style="width:100%" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" style="width:100%" value-format="YYYY-MM-DDTHH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" style="width:100%" value-format="YYYY-MM-DDTHH:mm:ss" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="actionLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const actionLoading = ref(false)
const tableData = ref<any[]>([])
const formVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const searchForm = reactive({ activityName: '', status: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive<any>({
  id: null, activityName: '', productId: null, seckillPrice: null,
  originalPrice: null, totalStock: null, limitPerUser: 1, startTime: '', endTime: ''
})
const rules = {
  activityName: [{ required: true, message: '请输入活动名称' }],
  productId: [{ required: true, message: '请输入商品ID' }],
  seckillPrice: [{ required: true, message: '请输入秒杀价格' }],
  totalStock: [{ required: true, message: '请输入库存数量' }],
  startTime: [{ required: true, message: '请选择开始时间' }],
  endTime: [{ required: true, message: '请选择结束时间' }]
}

const getSeckillStatusType = (s: string) => ({ PENDING: 'warning', ACTIVE: 'success', ENDED: 'info' }[s] || 'info')
const getSeckillStatusLabel = (s: string) => ({ PENDING: '未开始', ACTIVE: '进行中', ENDED: '已结束' }[s] || s)
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.activityName) params.activityName = searchForm.activityName
    if (searchForm.status) params.status = searchForm.status
    const res = await axios.get('/api/mall/seckill/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.activityName = ''; searchForm.status = ''; pagination.current = 1; loadData() }

const resetForm = () => {
  Object.assign(form, { id: null, activityName: '', productId: null, seckillPrice: null, originalPrice: null, totalStock: null, limitPerUser: 1, startTime: '', endTime: '' })
}

const handleAdd = () => { resetForm(); isEdit.value = false; formVisible.value = true }
const handleEdit = (row: any) => {
  Object.assign(form, row)
  isEdit.value = true
  formVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  actionLoading.value = true
  try {
    const api = isEdit.value ? '/api/mall/seckill/update' : '/api/mall/seckill/create'
    const method = isEdit.value ? 'put' : 'post'
    const res = await axios[method](api, form)
    if (res.data.code === 200) { ElMessage.success(isEdit.value ? '更新成功' : '创建成功'); formVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { actionLoading.value = false }
}

const handleEnd = async (row: any) => {
  await ElMessageBox.confirm(`确认结束秒杀活动「${row.activityName}」？`, '结束确认', { type: 'warning' })
  try {
    const res = await axios.put(`/api/mall/seckill/${row.id}/end`)
    if (res.data.code === 200) { ElMessage.success('已结束'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确认删除秒杀活动「${row.activityName}」？`, '删除确认', { type: 'warning' })
  try {
    const res = await axios.delete(`/api/mall/seckill/${row.id}`)
    if (res.data.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
