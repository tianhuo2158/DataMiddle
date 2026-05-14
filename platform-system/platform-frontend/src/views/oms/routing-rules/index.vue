<template>
  <div class="rules-page">
    <el-tabs v-model="activeTab" type="border-card">

      <!-- Tab1: 路由规则管理 -->
      <el-tab-pane label="路由规则管理" name="rules">
        <div class="tab-toolbar">
          <el-select v-model="rulesFilter.category" placeholder="仓库分类" clearable style="width:140px">
            <el-option label="前置仓 FORWARD" value="FORWARD"/>
            <el-option label="虚拟仓 VIRTUAL" value="VIRTUAL"/>
          </el-select>
          <el-select v-model="rulesFilter.status" placeholder="状态" clearable style="width:120px">
            <el-option label="启用" :value="1"/>
            <el-option label="禁用" :value="0"/>
          </el-select>
          <el-button type="primary" @click="loadRules">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button type="success" @click="openRuleDialog(null)">
            <el-icon><Plus /></el-icon> 新增规则
          </el-button>
        </div>

        <el-table :data="rulesList" stripe v-loading="rulesLoading" style="margin-top:12px">
          <el-table-column prop="ruleCode" label="规则编码" width="130"/>
          <el-table-column prop="ruleName" label="规则名称" min-width="150"/>
          <el-table-column prop="sourceWarehouseCategory" label="来源仓类型" width="110">
            <template #default="{row}">
              <el-tag :type="row.sourceWarehouseCategory === 'FORWARD' ? 'primary' : 'warning'" size="small">
                {{ row.sourceWarehouseCategory }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="triggerThreshold" label="触发阈值" width="100">
            <template #default="{row}">
              <el-tag type="danger" size="small">≤ {{ row.triggerThreshold }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="replenishQty" label="补货数量" width="100">
            <template #default="{row}">{{ row.replenishQty || '自动' }}</template>
          </el-table-column>
          <el-table-column prop="priority" label="优先级" width="80"/>
          <el-table-column prop="channelTag" label="渠道标签" width="120">
            <template #default="{row}">
              <el-tag v-if="row.channelTag" size="small">{{ row.channelTag }}</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{row}">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" show-overflow-tooltip/>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link @click="openRuleDialog(row)">编辑</el-button>
              <el-popconfirm title="确认删除该规则？" @confirm="deleteRule(row.id)">
                <template #reference>
                  <el-button type="danger" link>删除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- Tab2: 多仓库存监控 -->
      <el-tab-pane label="多仓库存监控" name="stock">
        <div class="tab-toolbar">
          <el-select v-model="stockFilter.category" placeholder="仓库分类" clearable style="width:140px" @change="loadStockSummary">
            <el-option label="全部" value=""/>
            <el-option label="前置仓 FORWARD" value="FORWARD"/>
            <el-option label="虚拟仓 VIRTUAL" value="VIRTUAL"/>
            <el-option label="总仓 PHYSICAL" value="PHYSICAL"/>
          </el-select>
          <el-button type="primary" @click="loadStockSummary">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
          <el-button type="warning" @click="triggerFullSync">
            <el-icon><Refresh /></el-icon> 全量同步快照
          </el-button>
          <el-button type="danger" @click="runAutoScan">
            <el-icon><Operation /></el-icon> 自动寻源扫描
          </el-button>
        </div>

        <el-row :gutter="16" style="margin-top:16px" v-loading="stockLoading">
          <el-col :span="8" v-for="wh in stockSummary" :key="wh.warehouseId" style="margin-bottom:16px">
            <el-card class="wh-card" :class="{ 'wh-alert': wh.lowStockCount > 0 }">
              <div class="wh-header">
                <span class="wh-name">{{ wh.warehouseName }}</span>
                <el-tag :type="getCategoryTagType(wh.category)" size="small">{{ wh.category }}</el-tag>
              </div>
              <el-row :gutter="8" style="margin-top:12px">
                <el-col :span="8" class="wh-stat">
                  <div class="wh-stat-val">{{ wh.totalSkuCount }}</div>
                  <div class="wh-stat-lbl">SKU总数</div>
                </el-col>
                <el-col :span="8" class="wh-stat">
                  <div class="wh-stat-val">{{ wh.totalAvailableQty }}</div>
                  <div class="wh-stat-lbl">可用库存</div>
                </el-col>
                <el-col :span="8" class="wh-stat">
                  <div class="wh-stat-val" :style="{ color: wh.lowStockCount > 0 ? '#F56C6C' : '#67C23A' }">
                    {{ wh.lowStockCount }}
                  </div>
                  <div class="wh-stat-lbl">低库存SKU</div>
                </el-col>
              </el-row>
              <div style="margin-top:12px;display:flex;gap:8px" v-if="wh.category !== 'PHYSICAL'">
                <el-button size="small" type="warning" @click="replenishWarehouse(wh.warehouseId)" style="flex:1">
                  触发补货
                </el-button>
                <el-button size="small" @click="viewStockDetail(wh)" style="flex:1">
                  查看明细
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- Tab3: 寻源日志 -->
      <el-tab-pane label="寻源路由日志" name="logs">
        <div class="tab-toolbar">
          <el-select v-model="logsFilter.status" placeholder="状态" clearable style="width:140px">
            <el-option label="待审批 PENDING" value="PENDING"/>
            <el-option label="已审批 APPROVED" value="APPROVED"/>
            <el-option label="已完成 COMPLETED" value="COMPLETED"/>
            <el-option label="已拒绝 REJECTED" value="REJECTED"/>
          </el-select>
          <el-button type="primary" @click="loadLogs">
            <el-icon><Search /></el-icon> 查询
          </el-button>
        </div>

        <el-table :data="logsList" stripe v-loading="logsLoading" style="margin-top:12px">
          <el-table-column prop="id" label="ID" width="80"/>
          <el-table-column prop="sourceWarehouseId" label="来源仓ID" width="100"/>
          <el-table-column prop="targetWarehouseId" label="目标仓ID" width="100"/>
          <el-table-column prop="productId" label="商品ID" width="100"/>
          <el-table-column prop="requestedQty" label="申请数量" width="100"/>
          <el-table-column prop="approvedQty" label="审批数量" width="100">
            <template #default="{row}">{{ row.approvedQty || '-' }}</template>
          </el-table-column>
          <el-table-column prop="triggerSource" label="触发来源" width="120">
            <template #default="{row}">
              <el-tag size="small" :type="row.triggerSource === 'AUTO' ? 'warning' : 'info'">
                {{ row.triggerSource }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{row}">
              <el-tag :type="getLogStatusType(row.status)" size="small">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"/>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{row}">
              <el-button v-if="row.status === 'PENDING'" type="success" link
                         @click="openApproveDialog(row)">审批</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination v-model:current-page="logsPagination.current" v-model:page-size="logsPagination.size"
          :total="logsPagination.total" layout="total, prev, pager, next" style="margin-top:12px"
          @current-change="loadLogs"/>
      </el-tab-pane>

    </el-tabs>

    <!-- 规则新增/编辑弹窗 -->
    <el-dialog v-model="ruleDialog.visible" :title="ruleDialog.isEdit ? '编辑路由规则' : '新增路由规则'" width="560px">
      <el-form :model="ruleForm" label-width="110px" size="default">
        <el-form-item label="规则编码">
          <el-input v-model="ruleForm.ruleCode" placeholder="如：RULE_FORWARD_GZ"/>
        </el-form-item>
        <el-form-item label="规则名称">
          <el-input v-model="ruleForm.ruleName" placeholder="如：广州前置仓补货规则"/>
        </el-form-item>
        <el-form-item label="来源仓分类">
          <el-select v-model="ruleForm.sourceWarehouseCategory" style="width:100%">
            <el-option label="前置仓 FORWARD" value="FORWARD"/>
            <el-option label="虚拟仓 VIRTUAL" value="VIRTUAL"/>
          </el-select>
        </el-form-item>
        <el-form-item label="来源仓ID">
          <el-input-number v-model="ruleForm.sourceWarehouseId" :min="0" placeholder="0=全部该类型" style="width:100%"/>
          <div style="font-size:11px;color:#909399">为空或0时对所有该分类仓库生效</div>
        </el-form-item>
        <el-form-item label="目标仓ID">
          <el-input-number v-model="ruleForm.targetWarehouseId" :min="1" style="width:100%"/>
        </el-form-item>
        <el-form-item label="触发阈值">
          <el-input-number v-model="ruleForm.triggerThreshold" :min="0" style="width:100%"/>
          <div style="font-size:11px;color:#909399">可用库存 ≤ 此值时自动触发补货</div>
        </el-form-item>
        <el-form-item label="补货数量">
          <el-input-number v-model="ruleForm.replenishQty" :min="0" style="width:100%"/>
          <div style="font-size:11px;color:#909399">0=自动计算（阈值×2）</div>
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="ruleForm.priority" :min="1" :max="99" style="width:100%"/>
        </el-form-item>
        <el-form-item label="渠道标签">
          <el-select v-model="ruleForm.channelTag" clearable style="width:100%">
            <el-option label="大促 CAMPAIGN" value="CAMPAIGN"/>
            <el-option label="预售 PRESALE" value="PRESALE"/>
            <el-option label="节日 FESTIVAL" value="FESTIVAL"/>
            <el-option label="渠道 CHANNEL" value="CHANNEL"/>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="ruleForm.status" :active-value="1" :inactive-value="0"
                     active-text="启用" inactive-text="禁用"/>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="ruleForm.remark" type="textarea" :rows="2"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ruleDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="saveRule" :loading="ruleDialog.saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 审批弹窗 -->
    <el-dialog v-model="approveDialog.visible" title="审批寻源请求" width="400px">
      <el-form label-width="100px">
        <el-form-item label="申请数量">
          <span>{{ approveDialog.row?.requestedQty }}</span>
        </el-form-item>
        <el-form-item label="审批数量">
          <el-input-number v-model="approveDialog.qty" :min="1" style="width:100%"/>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="approveDialog.operator"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="doApprove">确认审批</el-button>
      </template>
    </el-dialog>

    <!-- 库存明细抽屉 -->
    <el-drawer v-model="stockDetailDrawer.visible" :title="'库存明细：' + stockDetailDrawer.warehouseName" size="60%">
      <el-table :data="stockDetailDrawer.list" stripe v-loading="stockDetailDrawer.loading">
        <el-table-column prop="productCode" label="商品编码" width="130"/>
        <el-table-column prop="productName" label="商品名称" min-width="150"/>
        <el-table-column prop="availableQty" label="可用库存" width="100"/>
        <el-table-column prop="lockedQty" label="锁定库存" width="100"/>
        <el-table-column prop="replenishThreshold" label="补货阈值" width="100"/>
        <el-table-column label="库存状态" width="100">
          <template #default="{row}">
            <el-tag :type="row.availableQty <= row.replenishThreshold ? 'danger' : 'success'" size="small">
              {{ row.availableQty <= row.replenishThreshold ? '低库存' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const BASE = '/api'
const activeTab = ref('rules')

// ===== 路由规则 =====
const rulesFilter = reactive({ category: '', status: null as number | null })
const rulesList = ref<any[]>([])
const rulesLoading = ref(false)

async function loadRules() {
  rulesLoading.value = true
  try {
    const params: any = {}
    if (rulesFilter.category) params.category = rulesFilter.category
    if (rulesFilter.status !== null) params.status = rulesFilter.status
    const { data } = await axios.get(`${BASE}/inventory/multi-warehouse/routing/rules`, { params })
    if (data.code === 200) rulesList.value = data.data || []
  } catch (e: any) { ElMessage.error(e.message) }
  finally { rulesLoading.value = false }
}

const ruleDialog = reactive({ visible: false, isEdit: false, saving: false })
const ruleForm = reactive<any>({
  id: null, ruleCode: '', ruleName: '', sourceWarehouseCategory: 'FORWARD',
  sourceWarehouseId: null, targetWarehouseId: null, triggerThreshold: 10,
  replenishQty: 0, priority: 1, channelTag: '', status: 1, remark: ''
})

function openRuleDialog(row: any) {
  ruleDialog.isEdit = !!row
  if (row) { Object.assign(ruleForm, row) }
  else {
    Object.assign(ruleForm, {
      id: null, ruleCode: '', ruleName: '', sourceWarehouseCategory: 'FORWARD',
      sourceWarehouseId: null, targetWarehouseId: null, triggerThreshold: 10,
      replenishQty: 0, priority: 1, channelTag: '', status: 1, remark: ''
    })
  }
  ruleDialog.visible = true
}

async function saveRule() {
  ruleDialog.saving = true
  try {
    const { data } = await axios.post(`${BASE}/inventory/multi-warehouse/routing/rules`, ruleForm)
    if (data.code === 200) {
      ElMessage.success('保存成功')
      ruleDialog.visible = false
      loadRules()
    } else { ElMessage.error(data.message) }
  } catch (e: any) { ElMessage.error(e.message) }
  finally { ruleDialog.saving = false }
}

async function deleteRule(id: number) {
  try {
    const { data } = await axios.delete(`${BASE}/inventory/multi-warehouse/routing/rules/${id}`)
    if (data.code === 200) { ElMessage.success('删除成功'); loadRules() }
    else { ElMessage.error(data.message) }
  } catch (e: any) { ElMessage.error(e.message) }
}

// ===== 多仓库存监控 =====
const stockFilter = reactive({ category: '' })
const stockSummary = ref<any[]>([])
const stockLoading = ref(false)

function getCategoryTagType(c: string) {
  if (c === 'FORWARD') return 'primary'
  if (c === 'VIRTUAL') return 'warning'
  return 'info'
}

async function loadStockSummary() {
  stockLoading.value = true
  try {
    const params: any = {}
    if (stockFilter.category) params.category = stockFilter.category
    const { data } = await axios.get(`${BASE}/inventory/multi-warehouse/stock/summary`, { params })
    if (data.code === 200) stockSummary.value = data.data || []
  } catch (e: any) { ElMessage.error(e.message) }
  finally { stockLoading.value = false }
}

async function triggerFullSync() {
  try {
    const { data } = await axios.post(`${BASE}/inventory/multi-warehouse/stock/sync`)
    if (data.code === 200) { ElMessage.success('全量同步已触发'); loadStockSummary() }
    else ElMessage.error(data.message)
  } catch (e: any) { ElMessage.error(e.message) }
}

async function runAutoScan() {
  try {
    const { data } = await axios.post(`${BASE}/inventory/multi-warehouse/routing/auto-scan`)
    if (data.code === 200) { ElMessage.success(data.data); loadLogs() }
    else ElMessage.error(data.message)
  } catch (e: any) { ElMessage.error(e.message) }
}

async function replenishWarehouse(warehouseId: number) {
  try {
    const { data } = await axios.post(`${BASE}/inventory/multi-warehouse/routing/replenish/${warehouseId}`)
    if (data.code === 200) { ElMessage.success(data.data) }
    else ElMessage.error(data.message)
  } catch (e: any) { ElMessage.error(e.message) }
}

// 库存明细抽屉
const stockDetailDrawer = reactive({
  visible: false, warehouseName: '', loading: false, list: [] as any[], warehouseId: 0
})

async function viewStockDetail(wh: any) {
  stockDetailDrawer.warehouseName = wh.warehouseName
  stockDetailDrawer.warehouseId = wh.warehouseId
  stockDetailDrawer.visible = true
  stockDetailDrawer.loading = true
  try {
    const { data } = await axios.get(`${BASE}/inventory/multi-warehouse/forward/stock`, {
      params: { warehouseId: wh.warehouseId, current: 1, size: 100 }
    })
    if (data.code === 200) stockDetailDrawer.list = data.data?.records || []
  } catch (e: any) { ElMessage.error(e.message) }
  finally { stockDetailDrawer.loading = false }
}

// ===== 寻源日志 =====
const logsFilter = reactive({ status: '' })
const logsList = ref<any[]>([])
const logsLoading = ref(false)
const logsPagination = reactive({ current: 1, size: 20, total: 0 })

function getLogStatusType(s: string) {
  const map: Record<string, string> = { PENDING: 'warning', APPROVED: 'primary', COMPLETED: 'success', REJECTED: 'danger' }
  return map[s] || 'info'
}

async function loadLogs() {
  logsLoading.value = true
  try {
    const params: any = { current: logsPagination.current, size: logsPagination.size }
    if (logsFilter.status) params.status = logsFilter.status
    const { data } = await axios.get(`${BASE}/inventory/multi-warehouse/routing/logs`, { params })
    if (data.code === 200) {
      logsList.value = data.data?.records || []
      logsPagination.total = data.data?.total || 0
    }
  } catch (e: any) { ElMessage.error(e.message) }
  finally { logsLoading.value = false }
}

const approveDialog = reactive({ visible: false, row: null as any, qty: 0, operator: 'admin' })
function openApproveDialog(row: any) {
  approveDialog.row = row
  approveDialog.qty = row.requestedQty
  approveDialog.visible = true
}

async function doApprove() {
  try {
    const { data } = await axios.put(
      `${BASE}/inventory/multi-warehouse/routing/approve/${approveDialog.row.id}`,
      null,
      { params: { approvedQty: approveDialog.qty, operator: approveDialog.operator } }
    )
    if (data.code === 200) { ElMessage.success('审批成功'); approveDialog.visible = false; loadLogs() }
    else ElMessage.error(data.message)
  } catch (e: any) { ElMessage.error(e.message) }
}

onMounted(() => { loadRules(); loadStockSummary(); loadLogs() })
</script>

<style scoped>
.rules-page { padding: 20px; }
.tab-toolbar { display: flex; gap: 10px; flex-wrap: wrap; align-items: center; }
.wh-card { transition: all .2s; }
.wh-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,.12); }
.wh-alert { border: 1px solid #F56C6C; }
.wh-header { display: flex; justify-content: space-between; align-items: center; }
.wh-name { font-weight: 600; font-size: 14px; }
.wh-stat { text-align: center; }
.wh-stat-val { font-size: 22px; font-weight: 700; color: #303133; }
.wh-stat-lbl { font-size: 11px; color: #909399; margin-top: 2px; }
</style>
