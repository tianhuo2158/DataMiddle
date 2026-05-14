<template>
  <div class="channel-container">

    <!-- 顶部统计卡片 -->
    <el-row :gutter="12" style="margin-bottom:16px">
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-item">
            <el-icon class="stat-icon" style="background:#ecf5ff;color:#409eff"><Shop /></el-icon>
            <div>
              <div class="stat-num">{{ stats.total || 0 }}</div>
              <div class="stat-label">渠道总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-item">
            <el-icon class="stat-icon" style="background:#f0f9eb;color:#67c23a"><OfficeBuilding /></el-icon>
            <div>
              <div class="stat-num">{{ stats.OFFLINE || 0 }}</div>
              <div class="stat-label">线下门店</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-item">
            <el-icon class="stat-icon" style="background:#fdf6ec;color:#e6a23c"><Connection /></el-icon>
            <div>
              <div class="stat-num">{{ stats.ONLINE || 0 }}</div>
              <div class="stat-label">线上平台</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-item">
            <el-icon class="stat-icon" style="background:#fef0f0;color:#f56c6c"><Link /></el-icon>
            <div>
              <div class="stat-num">{{ stats.docked || 0 }}</div>
              <div class="stat-label">已对接平台</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="渠道编码">
          <el-input v-model="searchForm.channelCode" placeholder="请输入渠道编码" clearable style="width:140px" />
        </el-form-item>
        <el-form-item label="渠道名称">
          <el-input v-model="searchForm.channelName" placeholder="请输入渠道名称" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="渠道类型">
          <el-select v-model="searchForm.channelType" placeholder="全部" clearable style="width:120px">
            <el-option label="线下门店" value="OFFLINE" />
            <el-option label="线上平台" value="ONLINE" />
          </el-select>
        </el-form-item>
        <el-form-item label="对接状态">
          <el-select v-model="searchForm.dockingStatus" placeholder="全部" clearable style="width:120px">
            <el-option label="已对接" :value="1" />
            <el-option label="未对接" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:100px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>新增渠道
      </el-button>
      <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
        <el-icon><Delete /></el-icon>批量删除
      </el-button>
      <el-button type="success" :disabled="selectedIds.length === 0" @click="handleBatchEnable">
        <el-icon><CircleCheck /></el-icon>批量启用
      </el-button>
      <el-button type="warning" :disabled="selectedIds.length === 0" @click="handleBatchDisable">
        <el-icon><CircleClose /></el-icon>批量停用
      </el-button>
      <el-button type="info" :disabled="selectedIds.length === 0" @click="handleMarkDocked">
        <el-icon><Connection /></el-icon>标记已对接
      </el-button>
      <el-tag type="info" style="margin-left:auto;float:right">
        共 {{ total }} 条渠道
      </el-tag>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="channelCode" label="渠道编码" width="110" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.channelCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="channelName" label="渠道名称" min-width="130" />
        <el-table-column prop="channelType" label="渠道类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.channelType === 'ONLINE' ? 'warning' : 'success'" size="small">
              {{ row.channelType === 'ONLINE' ? '线上平台' : '线下门店' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="channelPlatform" label="平台名称" min-width="130" />
        <el-table-column prop="region" label="区域" width="120" />
        <el-table-column prop="dockingStatus" label="对接状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.dockingStatus === 1 ? 'success' : 'danger'" size="small">
              {{ row.dockingStatus === 1 ? '已对接' : '未对接' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button link type="warning" size="small" @click="handleDocking(row)">
              <el-icon><Connection /></el-icon>对接
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editMode ? '编辑渠道' : '新增渠道'"
      width="600px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="渠道编码" prop="channelCode">
              <el-input
                v-model="formData.channelCode"
                placeholder="如：KXL / TM / DOUYIN"
                :disabled="editMode"
                maxlength="30"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="渠道名称" prop="channelName">
              <el-input v-model="formData.channelName" placeholder="请输入渠道名称" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="渠道类型" prop="channelType">
              <el-radio-group v-model="formData.channelType">
                <el-radio value="OFFLINE">线下门店</el-radio>
                <el-radio value="ONLINE">线上平台</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序序号">
              <el-input-number v-model="formData.sortOrder" :min="1" :max="9999" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="平台名称">
              <el-input
                v-model="formData.channelPlatform"
                :placeholder="formData.channelType === 'ONLINE' ? '如：天猫、京东、小红书' : '线下门店无需填写'"
                maxlength="100"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="区域">
              <el-input
                v-model="formData.region"
                :placeholder="formData.channelType === 'OFFLINE' ? '如：乌鲁木齐市' : '线上填：全国'"
                maxlength="100"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="对接状态">
              <el-radio-group v-model="formData.dockingStatus">
                <el-radio :value="1">已对接</el-radio>
                <el-radio :value="0">未对接</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="formData.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="对接说明">
          <el-input
            v-model="formData.dockingRemark"
            type="textarea"
            :rows="2"
            placeholder="填写API对接方式、账号信息、对接负责人等（不含敏感信息）"
            maxlength="500"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注信息"
            maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ editMode ? '保存修改' : '确认新增' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 对接配置对话框 -->
    <el-dialog
      v-model="dockingDialogVisible"
      title="平台对接配置"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="渠道编码">{{ dockingRow?.channelCode }}</el-descriptions-item>
        <el-descriptions-item label="渠道名称">{{ dockingRow?.channelName }}</el-descriptions-item>
        <el-descriptions-item label="平台名称">{{ dockingRow?.channelPlatform || '-' }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="dockingRow?.dockingStatus === 1 ? 'success' : 'danger'">
            {{ dockingRow?.dockingStatus === 1 ? '已对接' : '未对接' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-divider />
      <el-alert type="info" :closable="false" style="margin-bottom:12px">
        <template #title>
          <span>对接说明</span>
        </template>
        <div style="margin-top:6px;line-height:1.8;font-size:13px">
          <div>1. 线上平台对接需申请平台开发者账号，获取 AppKey / AppSecret</div>
          <div>2. 配置 Webhook 回调地址到平台开放平台设置</div>
          <div>3. 联系技术团队配置相应的数据同步任务</div>
          <div>4. 测试数据同步后修改对接状态为"已对接"</div>
        </div>
      </el-alert>
      <el-form label-width="90px">
        <el-form-item label="对接状态">
          <el-radio-group v-model="dockingForm.dockingStatus">
            <el-radio :value="1">已对接</el-radio>
            <el-radio :value="0">未对接</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="对接说明">
          <el-input
            v-model="dockingForm.dockingRemark"
            type="textarea"
            :rows="3"
            placeholder="记录对接进度、负责人、API文档地址等"
            maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dockingDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="saveDocking">保存对接信息</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Delete, Edit, CircleCheck, CircleClose,
  Shop, OfficeBuilding, Connection, Link
} from '@element-plus/icons-vue'
import {
  getChannelPage, createChannel, updateChannel, deleteChannel,
  batchDeleteChannel, batchUpdateChannelStatus, batchUpdateDockingStatus,
  getChannelStatsByType, getChannelStatsByDocking
} from '../../../api/masterdata/channel'

// ── 统计数据 ─────────────────────────────────────────────────
const stats = ref<Record<string, number>>({})

const loadStats = async () => {
  const [r1, r2] = await Promise.all([getChannelStatsByType(), getChannelStatsByDocking()])
  if (r1.data?.code === 200) Object.assign(stats.value, r1.data.data)
  if (r2.data?.code === 200) Object.assign(stats.value, r2.data.data)
}

// ── 列表查询 ─────────────────────────────────────────────────
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])

const searchForm = reactive({
  channelCode: '',
  channelName: '',
  channelType: '',
  dockingStatus: null as number | null,
  status: null as number | null,
})

const pagination = reactive({ current: 1, size: 20 })

const loadData = async () => {
  loading.value = true
  try {
    const { data: res } = await getChannelPage({
      current: pagination.current,
      size: pagination.size,
      channelCode: searchForm.channelCode || undefined,
      channelName: searchForm.channelName || undefined,
      channelType: searchForm.channelType || undefined,
      dockingStatus: searchForm.dockingStatus ?? undefined,
      status: searchForm.status ?? undefined,
    })
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => {
  Object.assign(searchForm, { channelCode: '', channelName: '', channelType: '', dockingStatus: null, status: null })
  pagination.current = 1
  loadData()
}

const handleSelectionChange = (rows: any[]) => {
  selectedIds.value = rows.map(r => r.id)
}

// ── 新增/编辑 ─────────────────────────────────────────────────
const dialogVisible = ref(false)
const editMode = ref(false)
const submitting = ref(false)
const formRef = ref()

const defaultForm = () => ({
  id: null as number | null,
  channelCode: '',
  channelName: '',
  channelType: 'ONLINE',
  channelPlatform: '',
  region: '',
  dockingStatus: 0,
  dockingRemark: '',
  sortOrder: 100,
  status: 1,
  remark: '',
})

const formData = reactive(defaultForm())

const formRules = {
  channelCode: [
    { required: true, message: '请输入渠道编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9_]{1,30}$/, message: '编码只能包含大写字母、数字和下划线', trigger: 'blur' },
  ],
  channelName: [{ required: true, message: '请输入渠道名称', trigger: 'blur' }],
  channelType: [{ required: true, message: '请选择渠道类型', trigger: 'change' }],
}

const resetForm = () => {
  Object.assign(formData, defaultForm())
  formRef.value?.clearValidate()
}

const handleCreate = () => {
  editMode.value = false
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  editMode.value = true
  Object.assign(formData, { ...row })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitting.value = true
  try {
    const api = editMode.value ? updateChannel : createChannel
    const { data: res } = await api({ ...formData })
    if (res.code === 200) {
      ElMessage.success(editMode.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      loadData()
      loadStats()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// ── 删除 ─────────────────────────────────────────────────────
const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确认删除渠道「${row.channelName}」？`, '提示', { type: 'warning' })
  const { data: res } = await deleteChannel(row.id)
  if (res.code === 200) { ElMessage.success('删除成功'); loadData(); loadStats() }
  else ElMessage.error(res.message)
}

const handleBatchDelete = async () => {
  await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条渠道？`, '提示', { type: 'warning' })
  const { data: res } = await batchDeleteChannel(selectedIds.value)
  if (res.code === 200) { ElMessage.success('批量删除成功'); loadData(); loadStats() }
  else ElMessage.error(res.message)
}

// ── 状态变更 ──────────────────────────────────────────────────
const handleStatusChange = async (row: any) => {
  try {
    await batchUpdateChannelStatus([row.id], row.status)
    ElMessage.success(row.status === 1 ? '已启用' : '已停用')
    loadStats()
  } catch {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('状态修改失败')
  }
}

const handleBatchEnable = async () => {
  const { data: res } = await batchUpdateChannelStatus(selectedIds.value, 1)
  if (res.code === 200) { ElMessage.success('批量启用成功'); loadData(); loadStats() }
}
const handleBatchDisable = async () => {
  const { data: res } = await batchUpdateChannelStatus(selectedIds.value, 0)
  if (res.code === 200) { ElMessage.success('批量停用成功'); loadData(); loadStats() }
}

const handleMarkDocked = async () => {
  const { data: res } = await batchUpdateDockingStatus(selectedIds.value, 1)
  if (res.code === 200) { ElMessage.success('已标记为已对接'); loadData(); loadStats() }
}

// ── 对接配置弹窗 ──────────────────────────────────────────────
const dockingDialogVisible = ref(false)
const dockingRow = ref<any>(null)
const dockingForm = reactive({ dockingStatus: 0, dockingRemark: '' })

const handleDocking = (row: any) => {
  dockingRow.value = row
  dockingForm.dockingStatus = row.dockingStatus
  dockingForm.dockingRemark = row.dockingRemark || ''
  dockingDialogVisible.value = true
}

const saveDocking = async () => {
  submitting.value = true
  try {
    const { data: res } = await updateChannel({
      ...dockingRow.value,
      dockingStatus: dockingForm.dockingStatus,
      dockingRemark: dockingForm.dockingRemark,
    })
    if (res.code === 200) {
      ElMessage.success('对接信息已保存')
      dockingDialogVisible.value = false
      loadData()
      loadStats()
    } else {
      ElMessage.error(res.message)
    }
  } finally {
    submitting.value = false
  }
}

onMounted(() => { loadData(); loadStats() })
</script>

<style scoped>
.channel-container { padding: 16px; }

.stat-card { border-radius: 8px; }
.stat-item { display: flex; align-items: center; gap: 14px; }
.stat-icon { font-size: 22px; padding: 10px; border-radius: 8px; }
.stat-num { font-size: 24px; font-weight: 700; color: #303133; line-height: 1.2; }
.stat-label { font-size: 12px; color: #909399; margin-top: 2px; }

.search-card { margin-bottom: 12px; }
.search-form .el-form-item { margin-bottom: 0; }

.toolbar-card { margin-bottom: 12px; display: flex; align-items: center; }

.table-card { }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
