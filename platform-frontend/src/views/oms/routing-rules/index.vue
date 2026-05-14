<template>
  <div class="routing-rules-page">
    <div class="page-header">
      <h2 class="page-title">路由规则 &amp; 补货</h2>
      <p class="page-desc">配置前置仓/虚拟仓补货路由规则，管理自动寻源策略与补货日志</p>
    </div>

    <el-tabs v-model="activeTab" type="border-card">
      <!-- Tab1: 路由规则 -->
      <el-tab-pane label="路由规则配置" name="rules">
        <div class="tab-toolbar">
          <div class="toolbar-left">
            <el-select v-model="filterCategory" placeholder="仓库分类" clearable style="width:140px" @change="loadRules">
              <el-option label="前置仓" value="FORWARD" />
              <el-option label="虚拟仓" value="VIRTUAL" />
            </el-select>
            <el-select v-model="filterStatus" placeholder="状态" clearable style="width:100px;margin-left:8px" @change="loadRules">
              <el-option label="启用" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
            <el-button style="margin-left:8px" :loading="rulesLoading" @click="loadRules">刷新</el-button>
          </div>
          <el-button type="primary" @click="openRuleDialog(null)">
            <el-icon><Plus /></el-icon> 新增规则
          </el-button>
        </div>

        <el-table :data="rules" v-loading="rulesLoading" stripe border style="margin-top:12px">
          <el-table-column prop="ruleCode" label="规则编码" width="130" />
          <el-table-column prop="ruleName" label="规则名称" min-width="150" />
          <el-table-column prop="sourceWarehouseCategory" label="源仓类型" width="90">
            <template #default="{ row }">
              <el-tag :type="row.sourceWarehouseCategory === 'FORWARD' ? 'primary' : 'warning'" size="small">
                {{ row.sourceWarehouseCategory === 'FORWARD' ? '前置仓' : '虚拟仓' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="channelTag" label="渠道标签" width="110">
            <template #default="{ row }">
              <el-tag v-if="row.channelTag" size="small" type="info">{{ row.channelTag }}</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="triggerThreshold" label="触发阈值" width="90" align="center" />
          <el-table-column prop="replenishQty" label="补货数量" width="90" align="center">
            <template #default="{ row }">{{ row.replenishQty || '自动' }}</template>
          </el-table-column>
          <el-table-column prop="priority" label="优先级" width="80" align="center" />
          <el-table-column prop="status" label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="1"
                :inactive-value="0"
                @change="toggleRuleStatus(row)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
          <el-table-column label="操作" width="130" align="center">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="openRuleDialog(row)">编辑</el-button>
              <el-popconfirm title="确认删除此规则？" @confirm="deleteRule(row.id)">
                <template #reference>
                  <el-button type="danger" link size="small">删除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- Tab2: 补货管理 -->
      <el-tab-pane label="补货触发" name="replenish">
        <div class="replenish-actions">
          <el-card class="action-card">
            <template #header><span>一键自动补货</span></template>
            <p class="action-desc">扫描所有低于阈值的前置仓和虚拟仓，按路由规则批量触发寻源补货请求。</p>
            <el-button type="warning" :loading="autoLoading" @click="doAutoRouting" style="width:100%">
              <el-icon><Refresh /></el-icon>
              一键自动补货（全仓扫描）
            </el-button>
            <div v-if="autoResult" class="auto-result">
              <el-alert :title="autoResult" type="success" :closable="false" show-icon />
            </div>
          </el-card>

          <el-card class="action-card">
            <template #header><span>手动触发寻源</span></template>
            <el-form :model="manualForm" label-width="90px">
              <el-form-item label="源仓库ID">
                <el-input-number v-model="manualForm.sourceWarehouseId" :min="1" style="width:100%" />
              </el-form-item>
              <el-form-item label="商品ID">
                <el-input-number v-model="manualForm.productId" :min="1" style="width:100%" />
              </el-form-item>
              <el-form-item label="请求数量">
                <el-input-number v-model="manualForm.requestedQty" :min="1" style="width:100%" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="manualLoading" @click="doManualTrigger" style="width:100%">
                  触发寻源
                </el-button>
              </el-form-item>
            </el-form>
            <div v-if="manualResult" class="manual-result">
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="状态">
                  <el-tag :type="manualResult.success ? 'success' : 'danger'">
                    {{ manualResult.success ? '成功' : '失败' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="来源仓">{{ manualResult.sourceWarehouseName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="目标仓">{{ manualResult.targetWarehouseName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="调拨数量">{{ manualResult.approvedQty || manualResult.requestedQty || '-' }}</el-descriptions-item>
                <el-descriptions-item label="消息">{{ manualResult.message || '-' }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Tab3: 寻源日志 -->
      <el-tab-pane label="寻源日志" name="logs">
        <div class="tab-toolbar">
          <el-select v-model="logFilter.status" placeholder="日志状态" clearable style="width:130px" @change="loadLogs">
            <el-option label="待审批" value="PENDING" />
            <el-option label="已批准" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
          <el-button style="margin-left:8px" :loading="logsLoading" @click="loadLogs">刷新</el-button>
        </div>

        <el-table :data="logs" v-loading="logsLoading" stripe border style="margin-top:12px">
          <el-table-column prop="id" label="ID" width="70" align="center" />
          <el-table-column prop="sourceWarehouseId" label="源仓ID" width="80" align="center" />
          <el-table-column prop="productId" label="商品ID" width="80" align="center" />
          <el-table-column prop="requestedQty" label="请求量" width="80" align="center" />
          <el-table-column prop="approvedQty" label="批准量" width="80" align="center">
            <template #default="{ row }">{{ row.approvedQty ?? '-' }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="statusTagType(row.status)" size="small">{{ row.status || '-' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="triggerSource" label="触发来源" width="100" />
          <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
          <el-table-column prop="createTime" label="创建时间" width="155" />
          <el-table-column label="操作" width="110" align="center">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'PENDING'"
                type="primary" link size="small"
                @click="openApproveDialog(row)"
              >审批</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap">
          <el-pagination
            v-model:current-page="logPage.pageNum"
            v-model:page-size="logPage.pageSize"
            :total="logPage.total"
            layout="total, prev, pager, next"
            @change="loadLogs"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 规则编辑弹窗 -->
    <el-dialog v-model="ruleDialogVisible" :title="editingRule?.id ? '编辑路由规则' : '新增路由规则'" width="520px">
      <el-form :model="ruleForm" label-width="110px">
        <el-form-item label="规则编码">
          <el-input v-model="ruleForm.ruleCode" placeholder="如: RULE_FORWARD_XJ_001" />
        </el-form-item>
        <el-form-item label="规则名称">
          <el-input v-model="ruleForm.ruleName" placeholder="如: 新疆前置仓补货规则" />
        </el-form-item>
        <el-form-item label="源仓类型">
          <el-select v-model="ruleForm.sourceWarehouseCategory" style="width:100%">
            <el-option label="前置仓 (FORWARD)" value="FORWARD" />
            <el-option label="虚拟仓 (VIRTUAL)" value="VIRTUAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="渠道标签">
          <el-select v-model="ruleForm.channelTag" clearable style="width:100%">
            <el-option label="大促活动 (CAMPAIGN)" value="CAMPAIGN" />
            <el-option label="渠道专属 (CHANNEL)" value="CHANNEL" />
            <el-option label="预售专用 (PRESALE)" value="PRESALE" />
            <el-option label="节日大促 (FESTIVAL)" value="FESTIVAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="触发阈值">
          <el-input-number v-model="ruleForm.triggerThreshold" :min="0" style="width:100%" />
          <div class="form-hint">可用库存 ≤ 此值时自动触发补货</div>
        </el-form-item>
        <el-form-item label="补货数量">
          <el-input-number v-model="ruleForm.replenishQty" :min="0" style="width:100%" placeholder="0=自动计算" />
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="ruleForm.priority" :min="1" :max="99" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="ruleForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="ruleForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ruleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingRule" @click="saveRule">保存</el-button>
      </template>
    </el-dialog>

    <!-- 审批弹窗 -->
    <el-dialog v-model="approveDialogVisible" title="审批补货申请" width="400px">
      <el-form label-width="90px">
        <el-form-item label="申请量">{{ approvingLog?.requestedQty }}</el-form-item>
        <el-form-item label="批准数量">
          <el-input-number v-model="approveForm.approvedQty" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="approveForm.operator" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="approvingLoading" @click="doApprove">确认审批</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'

const activeTab = ref('rules')

// ===== 路由规则 =====
const rules = ref<any[]>([])
const rulesLoading = ref(false)
const filterCategory = ref('')
const filterStatus = ref<number | ''>('')

async function loadRules() {
  rulesLoading.value = true
  try {
    const params: any = {}
    if (filterCategory.value) params.category = filterCategory.value
    if (filterStatus.value !== '') params.status = filterStatus.value
    const res = await axios.get('/api/multiwarehouse/routing-rules/list', { params })
    rules.value = res.data?.data || []
  } catch (e: any) {
    ElMessage.error('加载规则失败：' + (e.response?.data?.message || e.message))
  } finally {
    rulesLoading.value = false
  }
}

async function toggleRuleStatus(row: any) {
  try {
    await axios.post('/api/multiwarehouse/routing-rules/save', row)
    ElMessage.success('状态已更新')
  } catch (e: any) {
    ElMessage.error('更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

async function deleteRule(id: number) {
  try {
    await axios.delete(`/api/multiwarehouse/routing-rules/${id}`)
    ElMessage.success('删除成功')
    loadRules()
  } catch (e: any) {
    ElMessage.error('删除失败：' + (e.response?.data?.message || e.message))
  }
}

// 规则弹窗
const ruleDialogVisible = ref(false)
const editingRule = ref<any>(null)
const savingRule = ref(false)
const ruleForm = reactive({
  id: null as any,
  ruleCode: '',
  ruleName: '',
  sourceWarehouseCategory: 'FORWARD',
  channelTag: '',
  triggerThreshold: 10,
  replenishQty: 0,
  priority: 10,
  status: 1,
  remark: ''
})

function openRuleDialog(row: any) {
  editingRule.value = row
  if (row) {
    Object.assign(ruleForm, row)
  } else {
    Object.assign(ruleForm, {
      id: null, ruleCode: '', ruleName: '',
      sourceWarehouseCategory: 'FORWARD', channelTag: '',
      triggerThreshold: 10, replenishQty: 0,
      priority: 10, status: 1, remark: ''
    })
  }
  ruleDialogVisible.value = true
}

async function saveRule() {
  if (!ruleForm.ruleName) { ElMessage.warning('请填写规则名称'); return }
  savingRule.value = true
  try {
    await axios.post('/api/multiwarehouse/routing-rules/save', ruleForm)
    ElMessage.success('保存成功')
    ruleDialogVisible.value = false
    loadRules()
  } catch (e: any) {
    ElMessage.error('保存失败：' + (e.response?.data?.message || e.message))
  } finally {
    savingRule.value = false
  }
}

// ===== 补货 =====
const autoLoading = ref(false)
const autoResult = ref('')
const manualLoading = ref(false)
const manualResult = ref<any>(null)
const manualForm = reactive({ sourceWarehouseId: 1, productId: 1, requestedQty: 100 })

async function doAutoRouting() {
  autoLoading.value = true
  autoResult.value = ''
  try {
    const res = await axios.post('/api/multiwarehouse/routing-rules/replenish/auto')
    autoResult.value = res.data?.message || '完成'
    ElMessage.success(autoResult.value)
  } catch (e: any) {
    ElMessage.error('自动补货失败：' + (e.response?.data?.message || e.message))
  } finally {
    autoLoading.value = false
  }
}

async function doManualTrigger() {
  manualLoading.value = true
  manualResult.value = null
  try {
    const res = await axios.post('/api/multiwarehouse/routing-rules/replenish/trigger', null, {
      params: {
        sourceWarehouseId: manualForm.sourceWarehouseId,
        productId: manualForm.productId,
        requestedQty: manualForm.requestedQty
      }
    })
    manualResult.value = res.data?.data || {}
    ElMessage.success('触发成功')
  } catch (e: any) {
    ElMessage.error('触发失败：' + (e.response?.data?.message || e.message))
  } finally {
    manualLoading.value = false
  }
}

// ===== 寻源日志 =====
const logs = ref<any[]>([])
const logsLoading = ref(false)
const logFilter = reactive({ status: '' })
const logPage = reactive({ pageNum: 1, pageSize: 20, total: 0 })

async function loadLogs() {
  logsLoading.value = true
  try {
    const params: any = { pageNum: logPage.pageNum, pageSize: logPage.pageSize }
    if (logFilter.status) params.status = logFilter.status
    const res = await axios.get('/api/multiwarehouse/routing-rules/logs', { params })
    const data = res.data?.data
    logs.value = data?.records || []
    logPage.total = data?.total || 0
  } catch (e: any) {
    ElMessage.error('加载日志失败：' + (e.response?.data?.message || e.message))
  } finally {
    logsLoading.value = false
  }
}

function statusTagType(status: string) {
  const map: any = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', COMPLETED: '' }
  return map[status] || 'info'
}

// 审批弹窗
const approveDialogVisible = ref(false)
const approvingLog = ref<any>(null)
const approvingLoading = ref(false)
const approveForm = reactive({ approvedQty: 0, operator: 'admin' })

function openApproveDialog(row: any) {
  approvingLog.value = row
  approveForm.approvedQty = row.requestedQty
  approveDialogVisible.value = true
}

async function doApprove() {
  approvingLoading.value = true
  try {
    await axios.post(`/api/multiwarehouse/routing-rules/logs/${approvingLog.value.id}/approve`, null, {
      params: { approvedQty: approveForm.approvedQty, operator: approveForm.operator }
    })
    ElMessage.success('审批成功')
    approveDialogVisible.value = false
    loadLogs()
  } catch (e: any) {
    ElMessage.error('审批失败：' + (e.response?.data?.message || e.message))
  } finally {
    approvingLoading.value = false
  }
}

onMounted(() => {
  loadRules()
  loadLogs()
})
</script>

<style scoped>
.routing-rules-page { padding: 24px; }
.page-header { margin-bottom: 24px; }
.page-title { font-size: 22px; font-weight: 700; color: #1f2d3d; margin: 0 0 6px; }
.page-desc { color: #909399; font-size: 14px; margin: 0; }

.tab-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}
.toolbar-left { display: flex; align-items: center; }

.replenish-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  padding: 8px 0;
}
.action-desc { color: #606266; font-size: 13px; margin: 0 0 16px; }
.auto-result { margin-top: 12px; }
.manual-result { margin-top: 12px; }

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

.form-hint { font-size: 11px; color: #909399; margin-top: 2px; }
</style>
