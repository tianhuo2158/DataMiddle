<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="活动类型">
          <el-select v-model="searchForm.activityType" placeholder="全部" clearable style="width:130px">
            <el-option label="满减活动" value="DISCOUNT" />
            <el-option label="满赠活动" value="GIFT" />
            <el-option label="折扣活动" value="RATE" />
            <el-option label="积分倍增" value="POINTS" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:120px">
            <el-option label="未开始" value="PENDING" />
            <el-option label="进行中" value="ACTIVE" />
            <el-option label="已结束" value="ENDED" />
            <el-option label="已禁用" value="DISABLED" />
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
          <span>营销活动列表</span>
          <el-button type="primary" @click="handleAdd">新增活动</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="activityName" label="活动名称" min-width="160" />
        <el-table-column prop="activityType" label="活动类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ getTypeLabel(row.activityType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="activeTimeSlot" label="有效时段" width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.activeTimeSlot" style="color:#409EFF;font-size:13px">{{ row.activeTimeSlot }}</span>
            <span v-else style="color:#C0C4CC">全天</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="活动描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" link @click="handleViewProducts(row)">商品</el-button>
            <el-button v-if="row.status !== 'DISABLED'" type="warning" link @click="handleChangeStatus(row, 'DISABLED')">禁用</el-button>
            <el-button v-if="row.status === 'DISABLED'" type="success" link @click="handleChangeStatus(row, 'ACTIVE')">启用</el-button>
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
    <el-dialog v-model="formVisible" :title="isEdit ? '编辑活动' : '新增活动'" width="580px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="form.activityName" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动类型" prop="activityType">
          <el-select v-model="form.activityType" style="width:100%">
            <el-option label="满减活动" value="DISCOUNT" />
            <el-option label="满赠活动" value="GIFT" />
            <el-option label="折扣活动" value="RATE" />
            <el-option label="积分倍增" value="POINTS" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入活动描述" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" style="width:100%" value-format="YYYY-MM-DDTHH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" style="width:100%" value-format="YYYY-MM-DDTHH:mm:ss" />
        </el-form-item>
        <el-form-item label="有效时段" prop="activeTimeSlot">
          <el-input
            v-model="form.activeTimeSlot"
            placeholder="例如：18:00-19:00，不填表示全天有效"
            style="width:100%"
          >
            <template #prepend>精确到时段</template>
          </el-input>
          <div style="font-size:12px;color:#909399;margin-top:4px">
            填写后活动仅在每天该时段内生效，格式：HH:mm-HH:mm，如 18:00-19:00
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="actionLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 活动商品弹窗 -->
    <el-dialog v-model="productsVisible" title="活动商品管理" width="700px">
      <div style="margin-bottom:12px;display:flex;gap:8px;align-items:center">
        <el-input-number v-model="addProductId" :min="1" placeholder="输入商品ID" style="width:180px" />
        <el-button type="primary" @click="handleAddProduct" :loading="productLoading">添加商品</el-button>
      </div>
      <el-table :data="activityProducts" border size="small">
        <el-table-column prop="productId" label="商品ID" width="90" align="center" />
        <el-table-column prop="productName" label="商品名称" min-width="140" />
        <el-table-column prop="discountValue" label="优惠值" width="100" align="right" />
        <el-table-column label="操作" width="80" align="center">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleRemoveProduct(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const actionLoading = ref(false)
const productLoading = ref(false)
const tableData = ref<any[]>([])
const formVisible = ref(false)
const productsVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const currentActivityId = ref<number>(0)
const activityProducts = ref<any[]>([])
const addProductId = ref<number | null>(null)

const searchForm = reactive({ activityType: '', status: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive<any>({ id: null, activityName: '', activityType: '', description: '', startTime: '', endTime: '', activeTimeSlot: '' })
const rules = {
  activityName: [{ required: true, message: '请输入活动名称' }],
  activityType: [{ required: true, message: '请选择活动类型' }],
  startTime: [{ required: true, message: '请选择开始时间' }],
  endTime: [{ required: true, message: '请选择结束时间' }]
}

const getTypeLabel = (t: string) => ({ DISCOUNT: '满减', GIFT: '满赠', RATE: '折扣', POINTS: '积分倍增' }[t] || t)
const getStatusType = (s: string) => ({ PENDING: 'warning', ACTIVE: 'success', ENDED: 'info', DISABLED: 'danger' }[s] || 'info')
const getStatusLabel = (s: string) => ({ PENDING: '未开始', ACTIVE: '进行中', ENDED: '已结束', DISABLED: '已禁用' }[s] || s)
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.activityType) params.activityType = searchForm.activityType
    if (searchForm.status) params.status = searchForm.status
    const res = await axios.get('/api/mall/marketing/activity/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.activityType = ''; searchForm.status = ''; pagination.current = 1; loadData() }
const handleAdd = () => { Object.assign(form, { id: null, activityName: '', activityType: '', description: '', startTime: '', endTime: '', activeTimeSlot: '' }); isEdit.value = false; formVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, row); isEdit.value = true; formVisible.value = true }

const handleSubmit = async () => {
  await formRef.value.validate()
  actionLoading.value = true
  try {
    const api = isEdit.value ? '/api/mall/marketing/activity/update' : '/api/mall/marketing/activity/create'
    const method = isEdit.value ? 'put' : 'post'
    const res = await axios[method](api, form)
    if (res.data.code === 200) { ElMessage.success(isEdit.value ? '更新成功' : '创建成功'); formVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { actionLoading.value = false }
}

const handleChangeStatus = async (row: any, status: string) => {
  try {
    const res = await axios.put(`/api/mall/marketing/activity/${row.id}/status`, null, { params: { status } })
    if (res.data.code === 200) { ElMessage.success('状态更新成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确认删除活动「${row.activityName}」？`, '删除确认', { type: 'warning' })
  try {
    const res = await axios.delete(`/api/mall/marketing/activity/${row.id}`)
    if (res.data.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
}

const handleViewProducts = async (row: any) => {
  currentActivityId.value = row.id
  try {
    const res = await axios.get(`/api/mall/marketing/activity/${row.id}/products`)
    if (res.data.code === 200) { activityProducts.value = res.data.data || []; productsVisible.value = true }
  } catch { ElMessage.error('查询失败') }
}

const handleAddProduct = async () => {
  if (!addProductId.value) return
  productLoading.value = true
  try {
    const res = await axios.post(`/api/mall/marketing/activity/${currentActivityId.value}/products`, [{ productId: addProductId.value }])
    if (res.data.code === 200) { ElMessage.success('添加成功'); addProductId.value = null; handleViewProducts({ id: currentActivityId.value }) }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { productLoading.value = false }
}

const handleRemoveProduct = async (row: any) => {
  try {
    const res = await axios.delete(`/api/mall/marketing/activity/${currentActivityId.value}/products/${row.productId}`)
    if (res.data.code === 200) { ElMessage.success('移除成功'); handleViewProducts({ id: currentActivityId.value }) }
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
