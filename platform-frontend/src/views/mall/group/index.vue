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
          <span>拼团活动列表</span>
          <el-button type="primary" @click="handleAdd">新增拼团</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="activityName" label="活动名称" min-width="150" />
        <el-table-column prop="productId" label="商品ID" width="90" align="center" />
        <el-table-column prop="groupPrice" label="拼团价" width="100" align="right">
          <template #default="{ row }">
            <span style="color:#f56c6c;font-weight:600">¥{{ row.groupPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="原价" width="100" align="right">
          <template #default="{ row }">¥{{ row.originalPrice }}</template>
        </el-table-column>
        <el-table-column prop="groupSize" label="成团人数" width="90" align="center" />
        <el-table-column prop="groupDuration" label="拼团时长(h)" width="110" align="center" />
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" link @click="handleViewGroups(row)">团列表</el-button>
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
    <el-dialog v-model="formVisible" :title="isEdit ? '编辑拼团活动' : '新增拼团活动'" width="560px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="form.activityName" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="商品ID" prop="productId">
          <el-input-number v-model="form.productId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="拼团价格" prop="groupPrice">
          <el-input-number v-model="form.groupPrice" :min="0.01" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="form.originalPrice" :min="0.01" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="成团人数" prop="groupSize">
          <el-input-number v-model="form.groupSize" :min="2" :max="99" style="width:100%" />
        </el-form-item>
        <el-form-item label="拼团时长(h)">
          <el-input-number v-model="form.groupDuration" :min="1" :max="168" style="width:100%" />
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

    <!-- 团列表弹窗 -->
    <el-dialog v-model="groupsVisible" title="拼团详情列表" width="700px">
      <div v-if="currentActivity">
        <el-tag style="margin-bottom:12px">活动：{{ currentActivity.activityName }} | 成团人数：{{ currentActivity.groupSize }}人</el-tag>
      </div>
      <el-table :data="groupList" border size="small">
        <el-table-column prop="groupNo" label="团号" width="160" />
        <el-table-column prop="teamLeaderId" label="团长ID" width="90" align="center" />
        <el-table-column prop="currentSize" label="当前人数" width="90" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' ? 'success' : row.status === 'FORMING' ? 'warning' : 'danger'" size="small">
              {{ { FORMING: '拼团中', SUCCESS: '已成团', FAILED: '已失败' }[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="截止时间" width="160">
          <template #default="{ row }">{{ formatTime(row.expireTime) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const actionLoading = ref(false)
const tableData = ref<any[]>([])
const formVisible = ref(false)
const groupsVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const currentActivity = ref<any>(null)
const groupList = ref<any[]>([])

const searchForm = reactive({ activityName: '', status: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive<any>({ id: null, activityName: '', productId: null, groupPrice: null, originalPrice: null, groupSize: 2, groupDuration: 24, startTime: '', endTime: '' })
const rules = {
  activityName: [{ required: true, message: '请输入活动名称' }],
  productId: [{ required: true, message: '请输入商品ID' }],
  groupPrice: [{ required: true, message: '请输入拼团价格' }],
  groupSize: [{ required: true, message: '请输入成团人数' }],
  startTime: [{ required: true, message: '请选择开始时间' }],
  endTime: [{ required: true, message: '请选择结束时间' }]
}

const getStatusType = (s: string) => ({ PENDING: 'warning', ACTIVE: 'success', ENDED: 'info' }[s] || 'info')
const getStatusLabel = (s: string) => ({ PENDING: '未开始', ACTIVE: '进行中', ENDED: '已结束' }[s] || s)
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.activityName) params.activityName = searchForm.activityName
    if (searchForm.status) params.status = searchForm.status
    const res = await axios.get('/api/mall/group/page', { params })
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
const handleAdd = () => { Object.assign(form, { id: null, activityName: '', productId: null, groupPrice: null, originalPrice: null, groupSize: 2, groupDuration: 24, startTime: '', endTime: '' }); isEdit.value = false; formVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, row); isEdit.value = true; formVisible.value = true }

const handleSubmit = async () => {
  await formRef.value.validate()
  actionLoading.value = true
  try {
    const api = isEdit.value ? '/api/mall/group/update' : '/api/mall/group/create'
    const method = isEdit.value ? 'put' : 'post'
    const res = await axios[method](api, form)
    if (res.data.code === 200) { ElMessage.success(isEdit.value ? '更新成功' : '创建成功'); formVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { actionLoading.value = false }
}

const handleViewGroups = async (row: any) => {
  currentActivity.value = row
  try {
    const res = await axios.get(`/api/mall/group/${row.id}`)
    if (res.data.code === 200) {
      const data = res.data.data
      groupList.value = data.groups || []
      groupsVisible.value = true
    }
  } catch { ElMessage.error('查询失败') }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
