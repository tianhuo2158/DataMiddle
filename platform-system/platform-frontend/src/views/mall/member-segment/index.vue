<template>
  <div class="segment-container">

    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-value" style="color:#409EFF">{{ stats.totalSegments }}</div>
            <div class="stat-label">分群总数</div>
          </div>
          <el-icon class="stat-icon" style="color:#409EFF"><Collection /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-value" style="color:#67C23A">{{ stats.activeSegments }}</div>
            <div class="stat-label">启用分群</div>
          </div>
          <el-icon class="stat-icon" style="color:#67C23A"><CircleCheck /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-value" style="color:#E6A23C">{{ stats.dailySegments }}</div>
            <div class="stat-label">每日自动刷新</div>
          </div>
          <el-icon class="stat-icon" style="color:#E6A23C"><Clock /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-value" style="color:#F56C6C">{{ stats.totalMembers }}</div>
            <div class="stat-label">覆盖会员数</div>
          </div>
          <el-icon class="stat-icon" style="color:#F56C6C"><User /></el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主体 -->
    <el-card class="main-card" shadow="never">
      <!-- 工具栏 -->
      <div class="tab-toolbar">
        <div class="toolbar-left">
          <el-input v-model="searchName" placeholder="搜索分群名称" clearable style="width:220px" @keyup.enter="loadList" />
          <el-select v-model="filterMode" placeholder="刷新模式" clearable style="width:140px;margin-left:8px" @change="loadList">
            <el-option label="手动" value="MANUAL" />
            <el-option label="每日自动" value="DAILY" />
            <el-option label="实时" value="REALTIME" />
          </el-select>
          <el-button type="primary" plain :icon="Search" style="margin-left:8px" @click="loadList">查询</el-button>
        </div>
        <div class="toolbar-right">
          <el-button type="primary" :icon="Plus" @click="openCreate">新建分群</el-button>
        </div>
      </div>

      <!-- 分群列表表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border class="segment-table">
        <el-table-column label="分群名称" prop="segmentName" min-width="160" show-overflow-tooltip />
        <el-table-column label="描述" prop="description" min-width="200" show-overflow-tooltip />
        <el-table-column label="刷新模式" prop="refreshMode" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="modeTagType(row.refreshMode)" size="small">{{ modeLabel(row.refreshMode) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="预估人数" prop="estimatedCount" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info" effect="plain">{{ row.estimatedCount || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="关联动作" prop="linkedAction" width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.linkedAction" style="color:#E6A23C;font-size:12px">{{ row.linkedAction }}</span>
            <span v-else style="color:#ccc">-</span>
          </template>
        </el-table-column>
        <el-table-column label="最后刷新" prop="lastRefreshTime" width="160" align="center">
          <template #default="{ row }">
            <span v-if="row.lastRefreshTime" style="font-size:12px">{{ formatTime(row.lastRefreshTime) }}</span>
            <span v-else style="color:#ccc;font-size:12px">未刷新</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="80" align="center">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="toggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" plain @click="openRefresh(row)">刷新</el-button>
            <el-button size="small" type="warning" plain @click="openSendCoupon(row)">发券</el-button>
            <el-button size="small" plain @click="openStats(row)">统计</el-button>
            <el-button size="small" plain @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" plain @click="doDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :total="page.total"
          layout="total, prev, pager, next"
          @current-change="loadList"
        />
      </div>
    </el-card>

    <!-- ===== 新建/编辑分群 Dialog ===== -->
    <el-dialog v-model="editDialog.visible" :title="editDialog.isEdit ? '编辑分群' : '新建分群'"
               width="780px" destroy-on-close>
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="90px">
        <el-form-item label="分群名称" prop="segmentName">
          <el-input v-model="editForm.segmentName" placeholder="如：古尔邦节高意向客群" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="editForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="刷新模式" prop="refreshMode">
          <el-radio-group v-model="editForm.refreshMode">
            <el-radio value="MANUAL">手动</el-radio>
            <el-radio value="DAILY">每日自动（凌晨3:30）</el-radio>
            <el-radio value="REALTIME">实时</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="关联动作">
          <el-input v-model="editForm.linkedAction" placeholder="如：PRESALE_COUPON_GURBAN_2026（可选）" />
        </el-form-item>

        <!-- 规则构建器 -->
        <el-form-item label="分群规则">
          <div class="rule-builder">
            <div class="rule-logic">
              <span style="margin-right:8px;font-size:13px;color:#606266">条件逻辑：</span>
              <el-radio-group v-model="editForm.logic" size="small">
                <el-radio-button value="AND">AND（全部满足）</el-radio-button>
                <el-radio-button value="OR">OR（任一满足）</el-radio-button>
              </el-radio-group>
            </div>

            <div v-for="(cond, idx) in editForm.conditions" :key="idx" class="rule-row">
              <el-select v-model="cond.field" placeholder="条件字段" style="width:160px">
                <el-option label="RFM等级" value="rfm_level" />
                <el-option label="生命周期" value="lifecycle" />
                <el-option label="消费能力" value="consumption_level" />
                <el-option label="会员标签" value="tags" />
                <el-option label="会员等级" value="member_level" />
                <el-option label="最后下单距今(天)" value="last_order_days" />
              </el-select>
              <el-select v-model="cond.operator" placeholder="操作符" style="width:110px;margin:0 8px">
                <el-option label="等于" value="eq" />
                <el-option label="包含" value="in" />
                <el-option label="大于等于" value="gte" />
                <el-option label="小于等于" value="lte" />
                <el-option label="contains" value="contains" />
              </el-select>
              <el-input v-model="cond.rawValue" placeholder="值（多个用逗号分隔）" style="flex:1" />
              <el-button :icon="Delete" type="danger" plain size="small" style="margin-left:8px"
                         @click="removeCondition(idx)" />
            </div>

            <el-button type="primary" plain size="small" :icon="Plus" style="margin-top:8px"
                       @click="addCondition">添加条件</el-button>
          </div>
        </el-form-item>

        <!-- 实时预估 -->
        <el-form-item label="预估人数">
          <el-button plain size="small" @click="doEstimate" :loading="estimating">预估</el-button>
          <span v-if="estimateResult !== null" style="margin-left:12px;color:#409EFF;font-weight:600">
            约 {{ estimateResult }} 人
          </span>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>

    <!-- ===== 发券 Dialog ===== -->
    <el-dialog v-model="couponDialog.visible" title="定向发券" width="460px" destroy-on-close>
      <el-form :model="couponForm" label-width="110px">
        <el-form-item label="分群">
          <el-tag>{{ couponDialog.segmentName }}</el-tag>
          <span style="margin-left:8px;color:#909399;font-size:12px">预估 {{ couponDialog.count }} 人</span>
        </el-form-item>
        <el-form-item label="优惠券模板ID" required>
          <el-input-number v-model="couponForm.couponTemplateId" :min="1" style="width:200px" />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="couponForm.operator" placeholder="admin" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="couponDialog.visible = false">取消</el-button>
        <el-button type="warning" @click="doSendCoupon" :loading="sending">确认发券</el-button>
      </template>
    </el-dialog>

    <!-- ===== 效果统计 Dialog ===== -->
    <el-dialog v-model="statsDialog.visible" title="分群效果统计" width="500px" destroy-on-close>
      <div v-if="statsData" class="stats-panel">
        <div class="stats-row">
          <span class="stats-label">分群名称</span>
          <span class="stats-value">{{ statsData.segmentName }}</span>
        </div>
        <div class="stats-row">
          <span class="stats-label">刷新模式</span>
          <el-tag :type="modeTagType(statsData.refreshMode)" size="small">{{ modeLabel(statsData.refreshMode) }}</el-tag>
        </div>
        <div class="stats-row">
          <span class="stats-label">预估人数</span>
          <span class="stats-value highlight">{{ statsData.estimatedCount }}</span>
        </div>
        <div class="stats-row">
          <span class="stats-label">实际人数（快照）</span>
          <span class="stats-value highlight">{{ statsData.actualCount }}</span>
        </div>
        <div class="stats-row">
          <span class="stats-label">最后刷新时间</span>
          <span class="stats-value">{{ statsData.lastRefreshTime ? formatTime(statsData.lastRefreshTime) : '未刷新' }}</span>
        </div>
        <div class="stats-row" v-if="memberIdList.length > 0">
          <span class="stats-label">会员ID列表</span>
          <div class="member-id-list">
            <el-tag v-for="mid in memberIdList.slice(0,20)" :key="mid" size="small" style="margin:2px">{{ mid }}</el-tag>
            <span v-if="memberIdList.length > 20" style="color:#909399;font-size:12px">...共{{ memberIdList.length }}人</span>
          </div>
        </div>
      </div>
      <div v-else style="text-align:center;padding:40px;color:#909399">加载中...</div>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Collection, CircleCheck, Clock, User,
  Search, Plus, Delete
} from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/api/mall/member-segment'

// ===== 统计卡片 =====
const stats = reactive({ totalSegments: 0, activeSegments: 0, dailySegments: 0, totalMembers: 0 })

// ===== 列表 =====
const loading = ref(false)
const tableData = ref([])
const searchName = ref('')
const filterMode = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })

async function loadList() {
  loading.value = true
  try {
    const p = new URLSearchParams()
    p.append('current', page.current)
    p.append('size', page.size)
    if (searchName.value) p.append('segmentName', searchName.value)
    if (filterMode.value) p.append('refreshMode', filterMode.value)
    const res = await axios.get(`${BASE}/page?${p.toString()}`)
    if (res.data.code === 200) {
      const d = res.data.data
      tableData.value = d.records || []
      page.total = d.total || 0
      computeStats(d.records || [])
    }
  } finally {
    loading.value = false
  }
}

function computeStats(records) {
  stats.totalSegments = page.total
  stats.activeSegments = records.filter(r => r.status === 1).length
  stats.dailySegments = records.filter(r => r.refreshMode === 'DAILY').length
  stats.totalMembers = records.reduce((s, r) => s + (r.estimatedCount || 0), 0)
}

// ===== 编辑 Dialog =====
const editDialog = reactive({ visible: false, isEdit: false })
const editFormRef = ref(null)
const submitting = ref(false)
const estimating = ref(false)
const estimateResult = ref(null)

const editForm = reactive({
  id: null,
  segmentName: '',
  description: '',
  refreshMode: 'MANUAL',
  linkedAction: '',
  logic: 'AND',
  conditions: []
})

const editRules = {
  segmentName: [{ required: true, message: '请输入分群名称', trigger: 'blur' }],
  refreshMode: [{ required: true, message: '请选择刷新模式', trigger: 'change' }]
}

function openCreate() {
  Object.assign(editForm, { id: null, segmentName: '', description: '', refreshMode: 'MANUAL', linkedAction: '', logic: 'AND', conditions: [] })
  estimateResult.value = null
  editDialog.isEdit = false
  editDialog.visible = true
}

function openEdit(row) {
  const parsed = row.rulesJson ? JSON.parse(row.rulesJson) : { logic: 'AND', conditions: [] }
  Object.assign(editForm, {
    id: row.id,
    segmentName: row.segmentName,
    description: row.description || '',
    refreshMode: row.refreshMode,
    linkedAction: row.linkedAction || '',
    logic: parsed.logic || 'AND',
    conditions: (parsed.conditions || []).map(c => ({
      field: c.field,
      operator: c.operator,
      rawValue: Array.isArray(c.value) ? c.value.join(',') : String(c.value)
    }))
  })
  estimateResult.value = null
  editDialog.isEdit = true
  editDialog.visible = true
}

function addCondition() {
  editForm.conditions.push({ field: '', operator: 'eq', rawValue: '' })
}

function removeCondition(idx) {
  editForm.conditions.splice(idx, 1)
}

function buildRulesJson() {
  const conditions = editForm.conditions.map(c => {
    let v = c.rawValue
    if (c.operator === 'in' || c.operator === 'contains') {
      const arr = v.split(',').map(s => s.trim()).filter(Boolean)
      v = c.operator === 'in' ? arr : arr[0]
    } else if (c.field === 'member_level' || c.field === 'last_order_days') {
      v = parseInt(v)
    }
    return { field: c.field, operator: c.operator, value: v }
  })
  return JSON.stringify({ logic: editForm.logic, conditions })
}

async function doEstimate() {
  const rulesJson = buildRulesJson()
  estimating.value = true
  try {
    const res = await axios.post(`${BASE}/estimate`, { rulesJson })
    if (res.data.code === 200) estimateResult.value = res.data.data
  } finally {
    estimating.value = false
  }
}

async function submitEdit() {
  await editFormRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      id: editForm.id,
      segmentName: editForm.segmentName,
      description: editForm.description,
      refreshMode: editForm.refreshMode,
      linkedAction: editForm.linkedAction || null,
      rulesJson: buildRulesJson()
    }
    if (editDialog.isEdit) {
      await axios.put(`${BASE}/update`, payload)
      ElMessage.success('更新成功')
    } else {
      await axios.post(`${BASE}/create`, payload)
      ElMessage.success('创建成功')
    }
    editDialog.visible = false
    loadList()
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(row) {
  row.status = row.status === 1 ? 0 : 1
  await axios.put(`${BASE}/update`, { id: row.id, status: row.status })
  ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
}

async function doDelete(row) {
  await ElMessageBox.confirm(`确认删除分群「${row.segmentName}」？`, '提示', { type: 'warning' })
  await axios.delete(`${BASE}/${row.id}`)
  ElMessage.success('删除成功')
  loadList()
}

// ===== 刷新分群 =====
async function openRefresh(row) {
  await ElMessageBox.confirm(`刷新分群「${row.segmentName}」将重新计算所有会员，继续？`, '提示', { type: 'info' })
  const res = await axios.post(`${BASE}/${row.id}/refresh`)
  if (res.data.code === 200) {
    ElMessage.success(`刷新完成，命中 ${res.data.data} 人`)
    loadList()
  }
}

// ===== 发券 Dialog =====
const couponDialog = reactive({ visible: false, segmentId: null, segmentName: '', count: 0 })
const couponForm = reactive({ couponTemplateId: 1, operator: 'admin' })
const sending = ref(false)

function openSendCoupon(row) {
  couponDialog.segmentId = row.id
  couponDialog.segmentName = row.segmentName
  couponDialog.count = row.estimatedCount || 0
  couponForm.operator = 'admin'
  couponDialog.visible = true
}

async function doSendCoupon() {
  sending.value = true
  try {
    const res = await axios.post(`${BASE}/send-coupon`, {
      segmentId: couponDialog.segmentId,
      couponTemplateId: couponForm.couponTemplateId,
      operator: couponForm.operator
    })
    if (res.data.code === 200) {
      ElMessage.success(`成功发券 ${res.data.data} 人`)
      couponDialog.visible = false
    }
  } finally {
    sending.value = false
  }
}

// ===== 效果统计 Dialog =====
const statsDialog = reactive({ visible: false })
const statsData = ref(null)
const memberIdList = ref([])

async function openStats(row) {
  statsData.value = null
  memberIdList.value = []
  statsDialog.visible = true
  const [statsRes, idsRes] = await Promise.all([
    axios.get(`${BASE}/${row.id}/stats`),
    axios.get(`${BASE}/${row.id}/member-ids`)
  ])
  if (statsRes.data.code === 200) statsData.value = statsRes.data.data
  if (idsRes.data.code === 200) memberIdList.value = idsRes.data.data || []
}

// ===== 工具函数 =====
function modeLabel(m) {
  return { MANUAL: '手动', DAILY: '每日', REALTIME: '实时' }[m] || m
}
function modeTagType(m) {
  return { MANUAL: 'info', DAILY: 'success', REALTIME: 'warning' }[m] || ''
}
function formatTime(t) {
  if (!t) return ''
  return String(t).replace('T', ' ').substring(0, 16)
}

onMounted(loadList)
</script>

<style scoped>
.segment-container { padding: 16px; background: #f5f7fa; min-height: calc(100vh - 60px); }

.stat-row { margin-bottom: 16px; }
.stat-card { position: relative; overflow: hidden; }
.stat-content { position: relative; z-index: 1; }
.stat-value { font-size: 28px; font-weight: 700; line-height: 1.2; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.stat-icon { position: absolute; right: 16px; top: 50%; transform: translateY(-50%); font-size: 48px; opacity: 0.15; }

.main-card { border-radius: 8px; }
.tab-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.toolbar-left { display: flex; align-items: center; gap: 4px; }

.segment-table { width: 100%; margin-top: 8px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

.rule-builder { background: #f8f9fa; border: 1px solid #e4e7ed; border-radius: 6px; padding: 16px; width: 100%; }
.rule-logic { margin-bottom: 12px; }
.rule-row { display: flex; align-items: center; margin-bottom: 8px; }

.stats-panel { padding: 8px 0; }
.stats-row { display: flex; align-items: flex-start; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
.stats-row:last-child { border-bottom: none; }
.stats-label { width: 120px; color: #909399; font-size: 13px; flex-shrink: 0; }
.stats-value { color: #303133; font-size: 14px; }
.stats-value.highlight { color: #409EFF; font-weight: 700; font-size: 20px; }
.member-id-list { display: flex; flex-wrap: wrap; gap: 4px; }
</style>
