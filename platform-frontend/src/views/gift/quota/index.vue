<template>
  <div class="gift-quota-page">

    <!-- 渠道概览卡片 -->
    <div class="channel-overview">
      <div
        v-for="ch in channelSummary"
        :key="ch.channelTag"
        class="channel-card"
        :class="'level-' + ch.alertLevel?.toLowerCase()"
        @click="filterByChannel(ch.channelTag)"
      >
        <div class="cc-top">
          <span class="cc-name">{{ ch.channelLabel }}</span>
          <el-tag :type="alertTagType(ch.alertLevel)" size="small" round>{{ alertLabel(ch.alertLevel) }}</el-tag>
        </div>
        <el-progress
          :percentage="Number(ch.usageRate || 0)"
          :color="progressColor(ch.alertLevel)"
          :stroke-width="8"
          :show-text="false"
          style="margin:10px 0 8px"
        />
        <div class="cc-nums">
          <div class="cc-num-item">
            <span class="label">总配额</span>
            <span class="val">{{ ch.totalQuota ?? '-' }}</span>
          </div>
          <div class="cc-num-item">
            <span class="label">已使用</span>
            <span class="val used">{{ ch.usedQty ?? 0 }}</span>
          </div>
          <div class="cc-num-item">
            <span class="label">可用</span>
            <span class="val avail">{{ ch.availableQty ?? 0 }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 查询 + 操作栏 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <el-form :inline="true" :model="query" class="filter-form">
          <el-form-item label="渠道">
            <el-select v-model="query.channelTag" clearable placeholder="全部" style="width:130px">
              <el-option label="大促活动" value="CAMPAIGN" />
              <el-option label="预售" value="PRESALE" />
              <el-option label="私域小程序" value="PRIVATE_DOMAIN" />
              <el-option label="线下门店" value="OFFLINE" />
              <el-option label="电商平台" value="PLATFORM" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.status" clearable placeholder="全部" style="width:110px">
              <el-option label="启用中" :value="1" />
              <el-option label="已耗尽" :value="2" />
              <el-option label="已过期" :value="3" />
              <el-option label="已停用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="loadList">查询</el-button>
            <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
        <el-button type="success" :icon="Plus" @click="showCreate = true">新建配额</el-button>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <el-table
        :data="tableData"
        stripe
        v-loading="loading"
        row-class-name="quota-row"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
      >
        <!-- 赠品商品 -->
        <el-table-column label="赠品商品" min-width="180">
          <template #default="{ row }">
            <div class="product-cell">
              <el-tag size="small" type="warning" effect="plain">{{ row.productCode }}</el-tag>
              <span class="product-name">{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>

        <!-- 配额仓库 -->
        <el-table-column label="配额仓库" min-width="150">
          <template #default="{ row }">
            <div class="warehouse-cell">
              <el-tag size="small" :type="warehouseTagType(row.warehouseCategory)" effect="plain">
                {{ row.warehouseCategory === 'VIRTUAL' ? '虚拟仓' : row.warehouseCategory === 'FORWARD' ? '前置仓' : '实体仓' }}
              </el-tag>
              <span class="wh-name">{{ row.warehouseName }}</span>
            </div>
          </template>
        </el-table-column>

        <!-- 渠道 -->
        <el-table-column label="渠道" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="channelTagType(row.channelTag)" effect="light" round size="small">
              {{ channelLabel(row.channelTag) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 配额进度 -->
        <el-table-column label="配额进度" min-width="190">
          <template #default="{ row }">
            <div class="quota-progress">
              <div class="quota-text">
                <span class="used-num">{{ row.usedQty }}</span>
                <span class="slash"> / </span>
                <span class="total-num">{{ row.totalQuota }}</span>
                <el-tag
                  size="small"
                  :type="alertTagType(calcAlertLevel(row))"
                  effect="plain"
                  style="margin-left:8px"
                >
                  可用 {{ row.availableQty }}
                </el-tag>
              </div>
              <el-progress
                :percentage="calcRate(row)"
                :color="progressColor(calcAlertLevel(row))"
                :stroke-width="6"
                :show-text="false"
                style="margin-top:6px"
              />
            </div>
          </template>
        </el-table-column>

        <!-- 成本归属 -->
        <el-table-column label="成本归属" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="info" effect="plain">{{ row.costCenter || '-' }}</el-tag>
          </template>
        </el-table-column>

        <!-- 有效期 -->
        <el-table-column label="有效期" width="175">
          <template #default="{ row }">
            <div class="date-cell">
              <div><span class="date-label">开始</span> {{ formatDate(row.quotaStartTime) }}</div>
              <div><span class="date-label">截止</span> {{ formatDate(row.quotaEndTime) }}</div>
            </div>
          </template>
        </el-table-column>

        <!-- 状态 -->
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>

        <!-- 操作 -->
        <el-table-column label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-btns">
              <el-tooltip content="查看流水" placement="top">
                <el-button size="small" :icon="List" circle @click="showLogs(row)" />
              </el-tooltip>
              <el-tooltip content="追加配额" placement="top">
                <el-button size="small" type="primary" :icon="Plus" circle @click="showAddQuota(row)" />
              </el-tooltip>
              <el-tooltip content="停用" placement="top" v-if="row.status === 1">
                <el-button size="small" type="danger" :icon="SwitchButton" circle @click="disable(row)" />
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @change="loadList"
        />
      </div>
    </el-card>

    <!-- 新建配额 Dialog -->
    <el-dialog v-model="showCreate" title="新建赠品配额分配" width="560px" destroy-on-close>
      <el-form :model="createForm" label-width="110px" :rules="createRules" ref="createRef">
        <el-form-item label="赠品商品ID" prop="productId">
          <el-input v-model="createForm.productId" placeholder="输入赠品商品ID" />
        </el-form-item>
        <el-form-item label="配额仓库ID" prop="warehouseId">
          <el-input v-model="createForm.warehouseId" placeholder="虚拟仓 / 前置仓 ID" />
        </el-form-item>
        <el-form-item label="渠道" prop="channelTag">
          <el-select v-model="createForm.channelTag" style="width:100%">
            <el-option label="大促活动" value="CAMPAIGN" />
            <el-option label="预售" value="PRESALE" />
            <el-option label="私域小程序" value="PRIVATE_DOMAIN" />
            <el-option label="线下门店" value="OFFLINE" />
          </el-select>
        </el-form-item>
        <el-form-item label="总配额" prop="totalQuota">
          <el-input-number v-model="createForm.totalQuota" :min="1" style="width:100%" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="成本归属">
              <el-select v-model="createForm.costCenter" style="width:100%">
                <el-option label="市场部" value="MARKETING" />
                <el-option label="销售部" value="SALES" />
                <el-option label="渠道部" value="CHANNEL" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位成本(元)">
              <el-input-number v-model="createForm.costPerUnit" :precision="2" :min="0" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="有效期">
          <el-date-picker
            v-model="createForm.dateRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">确认创建</el-button>
      </template>
    </el-dialog>

    <!-- 追加配额 Dialog -->
    <el-dialog v-model="showAdd" title="追加配额" width="380px" destroy-on-close>
      <el-descriptions :column="1" border size="small" class="add-desc">
        <el-descriptions-item label="配额单号">{{ addForm.allocCode }}</el-descriptions-item>
        <el-descriptions-item label="当前可用">
          <span style="color:#67c23a;font-weight:600">{{ addForm.available }}</span>
        </el-descriptions-item>
      </el-descriptions>
      <el-form :model="addForm" label-width="90px" style="margin-top:20px">
        <el-form-item label="追加数量">
          <el-input-number v-model="addForm.qty" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="addForm.remark" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd = false">取消</el-button>
        <el-button type="primary" @click="submitAddQuota">确认追加</el-button>
      </template>
    </el-dialog>

    <!-- 扣减流水抽屉 -->
    <el-drawer v-model="showLogDrawer" title="配额扣减流水" size="52%" destroy-on-close>
      <div v-if="currentAlloc" class="log-header">
        <div class="log-product">
          <span class="log-name">{{ currentAlloc.productName }}</span>
          <el-tag type="primary" size="small">{{ channelLabel(currentAlloc.channelTag) }}</el-tag>
        </div>
        <div class="log-stat-row">
          <div class="log-stat">
            <span>已使用</span>
            <strong style="color:#f56c6c">{{ currentAlloc.usedQty }}</strong>
          </div>
          <div class="log-stat">
            <span>总配额</span>
            <strong>{{ currentAlloc.totalQuota }}</strong>
          </div>
          <div class="log-stat">
            <span>可用</span>
            <strong style="color:#67c23a">{{ currentAlloc.availableQty }}</strong>
          </div>
        </div>
      </div>
      <el-table :data="logData" stripe size="small" v-loading="logLoading" style="margin-top:4px">
        <el-table-column prop="deductType" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="deductTypeTag(row.deductType)" size="small">{{ row.deductType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deductQty" label="数量" width="65" align="center" />
        <el-table-column prop="beforeQty" label="扣前" width="65" align="center" />
        <el-table-column prop="afterQty" label="扣后" width="65" align="center" />
        <el-table-column prop="orderNo" label="订单号" min-width="130" />
        <el-table-column prop="operator" label="操作人" width="90" align="center" />
        <el-table-column prop="createTime" label="时间" width="145" />
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, List, SwitchButton } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/api/gift/quota'

const loading = ref(false)
const logLoading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const channelSummary = ref<any[]>([])
const showCreate = ref(false)
const showAdd = ref(false)
const showLogDrawer = ref(false)
const currentAlloc = ref<any>(null)
const logData = ref<any[]>([])
const createRef = ref()

const query = reactive({
  pageNum: 1, pageSize: 10,
  channelTag: '', activityType: '',
  status: null as number | null
})

const createForm = reactive({
  productId: '', warehouseId: '',
  channelTag: 'CAMPAIGN', totalQuota: 1000,
  costCenter: 'MARKETING', costPerUnit: 0,
  dateRange: null as any, remark: ''
})

const createRules = {
  productId:  [{ required: true, message: '必填', trigger: 'blur' }],
  warehouseId:[{ required: true, message: '必填', trigger: 'blur' }],
  channelTag: [{ required: true, message: '必选', trigger: 'change' }],
  totalQuota: [{ required: true, message: '必填', trigger: 'blur' }]
}

const addForm = reactive({ allocId: 0, allocCode: '', available: 0, qty: 100, remark: '' })

async function loadSummary() {
  try {
    const r = await axios.get(`${BASE}/summary/by-channel`)
    channelSummary.value = r.data.data || []
  } catch { /* ignore */ }
}

async function loadList() {
  loading.value = true
  try {
    const p = new URLSearchParams({ pageNum: String(query.pageNum), pageSize: String(query.pageSize) })
    if (query.channelTag) p.append('channelTag', query.channelTag)
    if (query.activityType) p.append('activityType', query.activityType)
    if (query.status !== null) p.append('status', String(query.status))
    const r = await axios.get(`${BASE}/page?${p}`)
    tableData.value = r.data.data?.records || []
    total.value = r.data.data?.total || 0
  } finally { loading.value = false }
}

function resetQuery() {
  query.channelTag = ''; query.activityType = ''; query.status = null; query.pageNum = 1
  loadList()
}
function filterByChannel(ch: string) { query.channelTag = ch; loadList() }

async function submitCreate() {
  await createRef.value?.validate()
  const payload: any = {
    productId: Number(createForm.productId), warehouseId: Number(createForm.warehouseId),
    channelTag: createForm.channelTag, totalQuota: createForm.totalQuota,
    costCenter: createForm.costCenter, costPerUnit: createForm.costPerUnit, remark: createForm.remark
  }
  if (createForm.dateRange) {
    payload.quotaStartTime = createForm.dateRange[0]
    payload.quotaEndTime = createForm.dateRange[1]
  }
  await axios.post(`${BASE}/create`, payload)
  ElMessage.success('创建成功')
  showCreate.value = false; loadList(); loadSummary()
}

function showAddQuota(row: any) {
  Object.assign(addForm, { allocId: row.id, allocCode: row.allocCode, available: row.availableQty, qty: 100, remark: '' })
  showAdd.value = true
}
async function submitAddQuota() {
  await axios.post(`${BASE}/${addForm.allocId}/add-quota?addQty=${addForm.qty}&remark=${encodeURIComponent(addForm.remark)}`)
  ElMessage.success('追加成功'); showAdd.value = false; loadList(); loadSummary()
}
async function disable(row: any) {
  await ElMessageBox.confirm(`确定停用配额 ${row.allocCode}？`, '确认', { type: 'warning' })
  await axios.put(`${BASE}/${row.id}/disable`)
  ElMessage.success('已停用'); loadList()
}
async function showLogs(row: any) {
  currentAlloc.value = row; showLogDrawer.value = true; logLoading.value = true
  try {
    const r = await axios.get(`${BASE}/${row.id}/logs?limit=50`)
    logData.value = r.data.data || []
  } finally { logLoading.value = false }
}

// ── 工具函数 ─────────────────────────────────────────────────
function calcRate(row: any) {
  return row.totalQuota ? Math.min(100, Math.round((row.usedQty / row.totalQuota) * 100)) : 0
}
function calcAlertLevel(row: any) {
  const r = calcRate(row)
  return r >= 95 ? 'CRITICAL' : r >= 80 ? 'WARNING' : 'NORMAL'
}
function progressColor(l: string) {
  return l === 'CRITICAL' ? '#f56c6c' : l === 'WARNING' ? '#e6a23c' : '#67c23a'
}
function alertTagType(l: string) {
  return l === 'CRITICAL' ? 'danger' : l === 'WARNING' ? 'warning' : 'success'
}
function alertLabel(l: string) {
  return l === 'CRITICAL' ? '紧张' : l === 'WARNING' ? '预警' : '正常'
}
function warehouseTagType(cat: string) {
  return cat === 'VIRTUAL' ? 'info' : cat === 'FORWARD' ? 'warning' : ''
}
function channelTagType(tag: string) {
  const m: Record<string, string> = { CAMPAIGN: 'danger', PRESALE: 'warning', PRIVATE_DOMAIN: 'success', OFFLINE: 'info' }
  return m[tag] || 'info'
}
function channelLabel(tag: string) {
  const m: Record<string, string> = {
    CAMPAIGN: '大促活动', PRESALE: '预售', PRIVATE_DOMAIN: '私域小程序', OFFLINE: '线下门店', PLATFORM: '电商平台'
  }
  return m[tag] || tag
}
function statusTagType(s: number) {
  return s === 1 ? 'success' : s === 2 ? 'warning' : s === 3 ? 'info' : 'danger'
}
function statusLabel(s: number) { return ['停用', '启用', '已耗尽', '已过期'][s] || '未知' }
function deductTypeTag(t: string) {
  const m: Record<string, string> = { USE: 'danger', RESERVE: 'warning', RELEASE: 'success', EXPIRE: 'info' }
  return m[t] || ''
}
function formatDate(d: string) { return d ? d.replace('T', ' ').substring(0, 16) : '-' }

onMounted(() => { loadSummary(); loadList() })
</script>

<style scoped>
.gift-quota-page { padding: 16px; background: #f0f2f5; min-height: 100%; }

/* ── 渠道概览卡片 ─────────────────────────────── */
.channel-overview {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 12px;
  margin-bottom: 14px;
}
.channel-card {
  background: #fff;
  border-radius: 10px;
  padding: 16px 18px;
  cursor: pointer;
  border: 1.5px solid #e4e7ed;
  box-shadow: 0 1px 6px rgba(0,0,0,.06);
  transition: all .2s;
}
.channel-card:hover { transform: translateY(-2px); box-shadow: 0 4px 14px rgba(0,0,0,.12); }
.channel-card.level-critical { border-color: #f56c6c; background: #fff6f6; }
.channel-card.level-warning  { border-color: #e6a23c; background: #fffdf0; }
.channel-card.level-normal   { border-color: #67c23a; background: #f6fff0; }
.cc-top { display: flex; justify-content: space-between; align-items: center; }
.cc-name { font-size: 14px; font-weight: 600; color: #303133; }
.cc-nums { display: grid; grid-template-columns: repeat(3, 1fr); gap: 4px; }
.cc-num-item { display: flex; flex-direction: column; align-items: center; }
.cc-num-item .label { font-size: 11px; color: #909399; margin-bottom: 2px; }
.cc-num-item .val { font-size: 15px; font-weight: 700; color: #303133; }
.cc-num-item .val.used  { color: #f56c6c; }
.cc-num-item .val.avail { color: #67c23a; }

/* ── 查询栏 ───────────────────────────────────── */
.filter-card { margin-bottom: 12px; border-radius: 8px; }
:deep(.filter-card .el-card__body) { padding: 14px 18px; }
.filter-row { display: flex; align-items: center; justify-content: space-between; }
.filter-form { display: flex; align-items: center; flex-wrap: wrap; gap: 0; }
:deep(.filter-form .el-form-item) { margin-bottom: 0; margin-right: 12px; }

/* ── 表格 ─────────────────────────────────────── */
.table-card { border-radius: 8px; }
:deep(.quota-row td) { padding: 10px 12px; }
.product-cell { display: flex; align-items: center; gap: 6px; }
.product-name { font-size: 13px; color: #303133; }
.warehouse-cell { display: flex; align-items: center; gap: 6px; }
.wh-name { font-size: 12px; color: #606266; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 90px; }

.quota-progress { padding: 2px 0; }
.quota-text { display: flex; align-items: center; }
.used-num  { font-size: 15px; font-weight: 700; color: #f56c6c; }
.slash     { color: #c0c4cc; margin: 0 4px; font-size: 13px; }
.total-num { font-size: 13px; color: #606266; }

.date-cell { font-size: 12px; color: #606266; line-height: 1.8; }
.date-label { display: inline-block; width: 28px; color: #909399; }

.action-btns { display: flex; gap: 6px; justify-content: center; }

.pagination-wrap { padding: 14px 0 2px; display: flex; justify-content: flex-end; }

/* ── 流水抽屉 ─────────────────────────────────── */
.log-header { padding: 0 0 16px; border-bottom: 1px solid #ebeef5; margin-bottom: 12px; }
.log-product { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.log-name { font-size: 15px; font-weight: 600; color: #303133; }
.log-stat-row { display: flex; gap: 24px; }
.log-stat { display: flex; flex-direction: column; align-items: center; }
.log-stat span { font-size: 11px; color: #909399; margin-bottom: 2px; }
.log-stat strong { font-size: 16px; }

/* ── 追加配额 ─────────────────────────────────── */
.add-desc { margin-bottom: 4px; }
</style>
