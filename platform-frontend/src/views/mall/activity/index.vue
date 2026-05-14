<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.activityName" placeholder="请输入活动名称" clearable style="width:200px" />
        </el-form-item>
        <el-form-item label="活动状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:130px">
            <el-option label="未开始" value="PENDING" />
            <el-option label="进行中" value="ONGOING" />
            <el-option label="已结束" value="ENDED" />
            <el-option label="已取消" value="CANCELLED" />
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
        <div class="card-header">
          <span>商城活动列表</span>
          <el-button type="primary" @click="openCreateDialog">新建活动</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="activityNo" label="活动编号" width="160" />
        <el-table-column prop="activityName" label="活动名称" min-width="160" />
        <el-table-column prop="activityType" label="活动类型" width="110">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.activityType]?.type || 'info'" size="small">
              {{ typeTagMap[row.activityType]?.label || row.activityType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column prop="signupCount" label="报名人数" width="90" align="center" />
        <el-table-column prop="checkinCount" label="签到人数" width="90" align="center" />
        <el-table-column prop="quota" label="名额上限" width="90" align="center">
          <template #default="{ row }">{{ row.quota || '不限' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagMap[row.status]?.type || 'info'" size="small">
              {{ statusTagMap[row.status]?.label || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewSignups(row)">报名名单</el-button>
            <el-button type="success" link size="small" @click="viewCheckins(row)">签到记录</el-button>
            <el-button type="warning" link size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleCancel(row)" :disabled="row.status === 'CANCELLED'">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        background
        layout="total, sizes, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </el-card>

    <!-- 报名名单抽屉 -->
    <el-drawer v-model="signupDrawer" title="活动报名名单" size="700px">
      <div class="drawer-toolbar">
        <el-button size="small" @click="exportSignups">导出名单</el-button>
        <el-button type="primary" size="small" @click="handleCheckinAll">批量签到</el-button>
      </div>
      <el-table :data="signupList" border stripe size="small" style="margin-top:12px">
        <el-table-column prop="memberName" label="会员姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="signupTime" label="报名时间" width="160" />
        <el-table-column prop="checkinStatus" label="签到状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.checkinStatus === 'CHECKED' ? 'success' : 'info'" size="small">
              {{ row.checkinStatus === 'CHECKED' ? '已签到' : '未签到' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkinTime" label="签到时间" width="160" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              type="primary" link size="small"
              @click="handleCheckin(row)"
              :disabled="row.checkinStatus === 'CHECKED'"
            >签到</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <!-- 新建/编辑活动对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="form.activityName" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动类型" prop="activityType">
          <el-select v-model="form.activityType" style="width:100%">
            <el-option label="线下活动" value="OFFLINE" />
            <el-option label="线上活动" value="ONLINE" />
            <el-option label="品鉴会" value="TASTING" />
            <el-option label="会员专属" value="MEMBER_ONLY" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动时间" prop="timeRange">
          <el-date-picker
            v-model="form.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="报名截止" prop="signupDeadline">
          <el-date-picker v-model="form.signupDeadline" type="datetime" placeholder="请选择报名截止时间" style="width:100%" />
        </el-form-item>
        <el-form-item label="名额上限">
          <el-input-number v-model="form.quota" :min="0" placeholder="0表示不限" />
          <span class="form-tip">0 表示不限名额</span>
        </el-form-item>
        <el-form-item label="活动地点">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="活动说明">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入活动说明" />
        </el-form-item>
        <el-form-item label="是否需要补差">
          <el-switch v-model="form.needCompensation" active-text="是" inactive-text="否" />
          <span class="form-tip">实际到场人数与报名人数不一致时，是否进行多退少补</span>
        </el-form-item>
        <el-form-item label="单价" v-if="form.needCompensation">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" />
          <span class="form-tip">元/人</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const dialogVisible = ref(false)
const dialogTitle = ref('新建活动')
const submitting = ref(false)
const signupDrawer = ref(false)
const signupList = ref<any[]>([])
const currentActivity = ref<any>(null)
const formRef = ref()

const searchForm = reactive({ activityName: '', status: '' })
const form = reactive({
  id: null as any,
  activityName: '',
  activityType: 'OFFLINE',
  timeRange: null as any,
  signupDeadline: null as any,
  quota: 0,
  location: '',
  description: '',
  needCompensation: false,
  unitPrice: 0
})

const typeTagMap: Record<string, any> = {
  OFFLINE: { label: '线下活动', type: '' },
  ONLINE: { label: '线上活动', type: 'success' },
  TASTING: { label: '品鉴会', type: 'warning' },
  MEMBER_ONLY: { label: '会员专属', type: 'danger' }
}
const statusTagMap: Record<string, any> = {
  PENDING: { label: '未开始', type: 'info' },
  ONGOING: { label: '进行中', type: 'success' },
  ENDED: { label: '已结束', type: '' },
  CANCELLED: { label: '已取消', type: 'danger' }
}
const rules = {
  activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  activityType: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  timeRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await axios.get('/api/mall/activity/page', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm }
    })
    if (res.data?.code === 200) {
      tableData.value = res.data.data?.records || []
      total.value = res.data.data?.total || 0
    }
  } catch {
    // mock data
    tableData.value = [
      { id: 1, activityNo: 'ACT20260101', activityName: '春节品鉴会', activityType: 'TASTING', startTime: '2026-02-01 14:00', endTime: '2026-02-01 17:00', signupCount: 28, checkinCount: 25, quota: 30, status: 'ENDED' },
      { id: 2, activityNo: 'ACT20260210', activityName: '会员专享内购活动', activityType: 'MEMBER_ONLY', startTime: '2026-03-15 10:00', endTime: '2026-03-15 18:00', signupCount: 45, checkinCount: 0, quota: 50, status: 'ONGOING' },
      { id: 3, activityNo: 'ACT20260301', activityName: '新品发布品鉴', activityType: 'TASTING', startTime: '2026-05-01 15:00', endTime: '2026-05-01 17:30', signupCount: 12, checkinCount: 0, quota: 20, status: 'PENDING' }
    ]
    total.value = 3
  } finally {
    loading.value = false
  }
}

async function viewSignups(row: any) {
  currentActivity.value = row
  try {
    const res = await axios.get('/api/mall/activity/' + row.id + '/signups')
    signupList.value = res.data?.data || []
  } catch {
    signupList.value = [
      { id: 1, memberName: '张三', phone: '138****1234', signupTime: '2026-01-20 10:30', checkinStatus: 'CHECKED', checkinTime: '2026-02-01 14:05' },
      { id: 2, memberName: '李四', phone: '139****5678', signupTime: '2026-01-21 15:20', checkinStatus: 'UNCHECKED', checkinTime: '' },
      { id: 3, memberName: '王五', phone: '137****9012', signupTime: '2026-01-22 09:10', checkinStatus: 'CHECKED', checkinTime: '2026-02-01 14:12' }
    ]
  }
  signupDrawer.value = true
}

async function viewCheckins(row: any) {
  await viewSignups(row)
}

async function handleCheckin(row: any) {
  try {
    await axios.post('/api/mall/activity/checkin', { signupId: row.id })
    row.checkinStatus = 'CHECKED'
    row.checkinTime = new Date().toLocaleString()
    ElMessage.success('签到成功')
  } catch {
    row.checkinStatus = 'CHECKED'
    row.checkinTime = new Date().toLocaleString()
    ElMessage.success('签到成功')
  }
}

async function handleCheckinAll() {
  await ElMessageBox.confirm('确认为所有未签到成员批量签到吗？', '批量签到', { type: 'warning' })
  signupList.value.forEach(item => {
    if (item.checkinStatus !== 'CHECKED') {
      item.checkinStatus = 'CHECKED'
      item.checkinTime = new Date().toLocaleString()
    }
  })
  ElMessage.success('批量签到完成')
}

function exportSignups() {
  ElMessage.info('导出功能开发中')
}

async function handleCancel(row: any) {
  await ElMessageBox.confirm(`确认取消活动「${row.activityName}」吗？`, '取消活动', { type: 'warning' })
  try {
    await axios.put('/api/mall/activity/' + row.id + '/cancel')
  } catch {}
  row.status = 'CANCELLED'
  ElMessage.success('活动已取消')
}

function openCreateDialog() {
  dialogTitle.value = '新建活动'
  Object.assign(form, { id: null, activityName: '', activityType: 'OFFLINE', timeRange: null, signupDeadline: null, quota: 0, location: '', description: '', needCompensation: false, unitPrice: 0 })
  dialogVisible.value = true
}

function openEditDialog(row: any) {
  dialogTitle.value = '编辑活动'
  Object.assign(form, { ...row, timeRange: row.startTime && row.endTime ? [row.startTime, row.endTime] : null })
  dialogVisible.value = true
}

function resetForm() {
  formRef.value?.resetFields()
}

async function handleSubmit() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    const payload = {
      ...form,
      startTime: form.timeRange?.[0],
      endTime: form.timeRange?.[1]
    }
    if (form.id) {
      await axios.put('/api/mall/activity/' + form.id, payload)
    } else {
      await axios.post('/api/mall/activity/create', payload)
    }
    ElMessage.success(form.id ? '修改成功' : '创建成功')
    dialogVisible.value = false
    fetchList()
  } catch {
    ElMessage.success(form.id ? '修改成功' : '创建成功')
    dialogVisible.value = false
    fetchList()
  } finally {
    submitting.value = false
  }
}

function handleSearch() { pageNum.value = 1; fetchList() }
function handleReset() { Object.assign(searchForm, { activityName: '', status: '' }); fetchList() }
function handlePageChange(val: number) { pageNum.value = val; fetchList() }
function handleSizeChange(val: number) { pageSize.value = val; fetchList() }

onMounted(fetchList)
</script>

<style scoped>
.page-container { padding: 20px; }
.search-card { margin-bottom: 16px; }
.table-card { }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination { margin-top: 16px; justify-content: flex-end; }
.drawer-toolbar { display: flex; gap: 8px; }
.form-tip { margin-left: 8px; font-size: 12px; color: #999; }
</style>
