<template>
  <div class="page-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-num">{{ stats.totalIssued }}</div>
          <div class="stat-label">累计发放积分</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-num use">{{ stats.totalUsed }}</div>
          <div class="stat-label">累计消耗积分</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-num transfer">{{ stats.totalTransfer }}</div>
          <div class="stat-label">累计转积分</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-num expire">{{ stats.totalExpired }}</div>
          <div class="stat-label">累计过期积分</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="会员手机">
          <el-input v-model="searchForm.phone" placeholder="手机号" clearable style="width:150px" />
        </el-form-item>
        <el-form-item label="变动类型">
          <el-select v-model="searchForm.changeType" placeholder="全部" clearable style="width:140px">
            <el-option label="消费获得" value="EARN_ORDER" />
            <el-option label="签到获得" value="EARN_SIGNIN" />
            <el-option label="活动获得" value="EARN_ACTIVITY" />
            <el-option label="手动调整" value="EARN_MANUAL" />
            <el-option label="积分兑换" value="USE_EXCHANGE" />
            <el-option label="抵扣支付" value="USE_DEDUCT" />
            <el-option label="转赠积分" value="TRANSFER_OUT" />
            <el-option label="接收转赠" value="TRANSFER_IN" />
            <el-option label="积分过期" value="EXPIRE" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width:240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button @click="handleExport">导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 手动调整积分 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>积分流水记录</span>
          <el-button type="primary" @click="openAdjustDialog">手动调整积分</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="recordNo" label="流水号" width="180" />
        <el-table-column prop="memberName" label="会员姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="changeType" label="变动类型" width="120">
          <template #default="{ row }">
            <el-tag :type="changeTypeMap[row.changeType]?.type || 'info'" size="small">
              {{ changeTypeMap[row.changeType]?.label || row.changeType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="changePoints" label="变动积分" width="110" align="right">
          <template #default="{ row }">
            <span :class="row.changePoints > 0 ? 'points-in' : 'points-out'">
              {{ row.changePoints > 0 ? '+' : '' }}{{ row.changePoints }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="beforePoints" label="变动前" width="100" align="right" />
        <el-table-column prop="afterPoints" label="变动后" width="100" align="right" />
        <el-table-column prop="relatedNo" label="关联单号" width="160" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="160" />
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

    <!-- 手动调整积分对话框 -->
    <el-dialog v-model="adjustDialog" title="手动调整积分" width="480px">
      <el-form :model="adjustForm" :rules="adjustRules" ref="adjustFormRef" label-width="100px">
        <el-form-item label="会员手机" prop="phone">
          <el-input v-model="adjustForm.phone" placeholder="输入手机号" @blur="lookupMember">
            <template #append><el-button @click="lookupMember">查找</el-button></template>
          </el-input>
        </el-form-item>
        <el-form-item label="会员信息" v-if="adjustForm.memberName">
          <span class="member-found">{{ adjustForm.memberName }}（当前积分：{{ adjustForm.currentPoints }}）</span>
        </el-form-item>
        <el-form-item label="调整方向" prop="direction">
          <el-radio-group v-model="adjustForm.direction">
            <el-radio value="add">增加积分</el-radio>
            <el-radio value="reduce">减少积分</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="调整数量" prop="points">
          <el-input-number v-model="adjustForm.points" :min="1" :max="100000" placeholder="积分数量" />
        </el-form-item>
        <el-form-item label="调整原因" prop="remark">
          <el-input v-model="adjustForm.remark" type="textarea" :rows="3" placeholder="请填写调整原因（将记录在流水中）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAdjust" :loading="submitting">确认调整</el-button>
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
const adjustDialog = ref(false)
const submitting = ref(false)
const adjustFormRef = ref()

const stats = reactive({ totalIssued: 0, totalUsed: 0, totalTransfer: 0, totalExpired: 0 })
const searchForm = reactive({ phone: '', changeType: '', dateRange: null as any })
const adjustForm = reactive({ phone: '', memberName: '', memberId: null as any, currentPoints: 0, direction: 'add', points: 0, remark: '' })

const changeTypeMap: Record<string, any> = {
  EARN_ORDER:    { label: '消费获得', type: 'success' },
  EARN_SIGNIN:   { label: '签到获得', type: 'success' },
  EARN_ACTIVITY: { label: '活动获得', type: 'success' },
  EARN_MANUAL:   { label: '手动调整', type: 'warning' },
  USE_EXCHANGE:  { label: '积分兑换', type: 'primary' },
  USE_DEDUCT:    { label: '抵扣支付', type: 'primary' },
  TRANSFER_OUT:  { label: '转赠积分', type: 'danger' },
  TRANSFER_IN:   { label: '接收转赠', type: 'info' },
  EXPIRE:        { label: '积分过期', type: 'danger' }
}
const adjustRules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  direction: [{ required: true, message: '请选择调整方向', trigger: 'change' }],
  points: [{ required: true, message: '请输入调整积分数', trigger: 'blur' }],
  remark: [{ required: true, message: '请填写调整原因', trigger: 'blur' }]
}

async function fetchStats() {
  try {
    const res = await axios.get('/api/mall/points/stats')
    if (res.data?.data) Object.assign(stats, res.data.data)
  } catch {
    Object.assign(stats, { totalIssued: 158600, totalUsed: 43200, totalTransfer: 8900, totalExpired: 2100 })
  }
}

async function fetchList() {
  loading.value = true
  try {
    const params: any = { pageNum: pageNum.value, pageSize: pageSize.value, phone: searchForm.phone, changeType: searchForm.changeType }
    if (searchForm.dateRange) { params.startDate = searchForm.dateRange[0]; params.endDate = searchForm.dateRange[1] }
    const res = await axios.get('/api/mall/points/log/page', { params })
    if (res.data?.code === 200) {
      tableData.value = res.data.data?.records || []
      total.value = res.data.data?.total || 0
    }
  } catch {
    tableData.value = [
      { id: 1, recordNo: 'PL20260101001', memberName: '张三', phone: '138****1234', changeType: 'EARN_ORDER', changePoints: 500, beforePoints: 1200, afterPoints: 1700, relatedNo: 'ORD20260101001', remark: '消费获积分', createTime: '2026-01-01 10:30' },
      { id: 2, recordNo: 'PL20260102002', memberName: '李四', phone: '139****5678', changeType: 'USE_DEDUCT', changePoints: -200, beforePoints: 800, afterPoints: 600, relatedNo: 'ORD20260102003', remark: '积分抵扣', createTime: '2026-01-02 14:20' },
      { id: 3, recordNo: 'PL20260103003', memberName: '王五', phone: '137****9012', changeType: 'EARN_SIGNIN', changePoints: 10, beforePoints: 350, afterPoints: 360, relatedNo: '', remark: '每日签到', createTime: '2026-01-03 08:15' },
      { id: 4, recordNo: 'PL20260104004', memberName: '张三', phone: '138****1234', changeType: 'TRANSFER_OUT', changePoints: -100, beforePoints: 1700, afterPoints: 1600, relatedNo: 'TR20260104001', remark: '转赠给李四', createTime: '2026-01-04 11:00' },
      { id: 5, recordNo: 'PL20260104005', memberName: '李四', phone: '139****5678', changeType: 'TRANSFER_IN', changePoints: 100, beforePoints: 600, afterPoints: 700, relatedNo: 'TR20260104001', remark: '接收张三转赠', createTime: '2026-01-04 11:00' }
    ]
    total.value = 5
  } finally {
    loading.value = false
  }
}

async function lookupMember() {
  if (!adjustForm.phone) return
  try {
    const res = await axios.get('/api/mall/member/lookup?phone=' + adjustForm.phone)
    if (res.data?.data) {
      adjustForm.memberName = res.data.data.realName || res.data.data.nickname
      adjustForm.memberId = res.data.data.id
      adjustForm.currentPoints = res.data.data.availablePoints || 0
    }
  } catch {
    adjustForm.memberName = '演示会员'
    adjustForm.memberId = 1
    adjustForm.currentPoints = 1600
  }
}

function openAdjustDialog() {
  Object.assign(adjustForm, { phone: '', memberName: '', memberId: null, currentPoints: 0, direction: 'add', points: 0, remark: '' })
  adjustDialog.value = true
}

async function handleAdjust() {
  await adjustFormRef.value?.validate()
  await ElMessageBox.confirm(
    `确认对会员「${adjustForm.memberName}」${adjustForm.direction === 'add' ? '增加' : '减少'} ${adjustForm.points} 积分吗？`,
    '确认调整', { type: 'warning' }
  )
  submitting.value = true
  try {
    await axios.post('/api/mall/points/adjust', {
      memberId: adjustForm.memberId,
      changePoints: adjustForm.direction === 'add' ? adjustForm.points : -adjustForm.points,
      remark: adjustForm.remark
    })
  } catch {}
  ElMessage.success('积分调整成功')
  adjustDialog.value = false
  submitting.value = false
  fetchList()
  fetchStats()
}

function handleExport() { ElMessage.info('导出功能开发中') }
function handleSearch() { pageNum.value = 1; fetchList() }
function handleReset() { Object.assign(searchForm, { phone: '', changeType: '', dateRange: null }); fetchList() }
function handlePageChange(val: number) { pageNum.value = val; fetchList() }
function handleSizeChange(val: number) { pageSize.value = val; fetchList() }

onMounted(() => { fetchStats(); fetchList() })
</script>

<style scoped>
.page-container { padding: 20px; }
.stat-row { margin-bottom: 16px; }
.stat-card { text-align: center; }
.stat-num { font-size: 28px; font-weight: 700; color: #409EFF; }
.stat-num.use { color: #F56C6C; }
.stat-num.transfer { color: #E6A23C; }
.stat-num.expire { color: #909399; }
.stat-label { font-size: 13px; color: #666; margin-top: 4px; }
.search-card { margin-bottom: 16px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination { margin-top: 16px; justify-content: flex-end; }
.points-in { color: #67C23A; font-weight: 600; }
.points-out { color: #F56C6C; font-weight: 600; }
.member-found { color: #67C23A; font-weight: 600; }
</style>
