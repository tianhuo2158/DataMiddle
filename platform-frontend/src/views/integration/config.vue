<template>
  <div class="page-container">
    <!-- 页面头部 -->
    <div class="page-header" style="margin-bottom:20px">
      <div>
        <h2 style="margin:0;font-size:20px;font-weight:600">集成供应商配置</h2>
        <p style="margin:4px 0 0;color:#999;font-size:13px">
          管理 WMS / OMS / POS / TMS 供应商接入配置，切换供应商无需修改代码
        </p>
      </div>
      <div style="display:flex;gap:10px">
        <el-button type="primary" :icon="Plus" @click="openAddDialog()">新增配置</el-button>
        <el-button :icon="Refresh" @click="reloadCache">刷新缓存</el-button>
      </div>
    </div>

    <!-- 状态概览卡片 -->
    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="6" v-for="sys in systemOverview" :key="sys.type">
        <el-card shadow="hover" class="overview-card" :class="{ 'active': sys.activeProvider }">
          <div class="overview-header">
            <div class="sys-badge" :style="{ background: sys.color }">{{ sys.type }}</div>
            <el-tag :type="sys.activeProvider ? 'success' : 'info'" size="small">
              {{ sys.activeProvider ? '已接入' : '未配置' }}
            </el-tag>
          </div>
          <div class="sys-name">{{ sys.label }}</div>
          <div class="sys-provider" v-if="sys.activeProvider">
            当前：{{ sys.activeProvider }}
          </div>
          <div class="sys-provider inactive" v-else>未启用任何供应商</div>
          <el-button
            size="small"
            style="margin-top:10px;width:100%"
            :type="sys.activeProvider ? 'default' : 'primary'"
            @click="testConn(sys.type)"
            :loading="testing[sys.type]"
          >
            {{ sys.activeProvider ? '测试连通性' : '去配置' }}
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <!-- 配置列表 -->
    <el-tabs v-model="activeTab" style="margin-bottom:16px">
      <el-tab-pane label="全部" name="ALL" />
      <el-tab-pane label="WMS仓储" name="WMS" />
      <el-tab-pane label="OMS电商" name="OMS" />
      <el-tab-pane label="POS门店" name="POS" />
      <el-tab-pane label="TMS物流" name="TMS" />
      <el-tab-pane label="其他系统" name="YML" />
    </el-tabs>

    <el-table :data="filteredList" border stripe v-loading="loading" style="width:100%">
      <el-table-column label="系统类型" prop="systemType" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="typeTagMap[row.systemType] || 'info'" size="small">{{ row.systemType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="供应商编码" prop="providerCode" width="180" />
      <el-table-column label="供应商名称" prop="providerName" min-width="160" />
      <el-table-column label="API地址" prop="apiBaseUrl" min-width="200" show-overflow-tooltip />
      <el-table-column label="同步间隔" prop="syncInterval" width="100" align="center">
        <template #default="{ row }">
          <span v-if="row.syncInterval === 0">仅回调</span>
          <span v-else>{{ row.syncInterval }}分钟</span>
        </template>
      </el-table-column>
      <el-table-column label="最后同步" prop="lastSyncTime" width="160" />
      <el-table-column label="同步结果" prop="lastSyncResult" width="100" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.lastSyncResult" :type="resultTagMap[row.lastSyncResult]" size="small">
            {{ row.lastSyncResult }}
          </el-tag>
          <span v-else style="color:#ccc">-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="90" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            @change="toggleStatus(row)"
            active-text="启用"
            inactive-text="禁用"
            inline-prompt
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button
            v-if="row.status !== 1"
            type="success" link size="small"
            @click="enableConfig(row)"
          >启用</el-button>
          <el-button type="warning" link size="small" @click="testConnById(row)">测试</el-button>
          <el-button type="danger" link size="small" @click="deleteConfig(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editForm.id ? '编辑集成配置' : '新增集成配置'"
      width="620px"
      @close="resetForm"
    >
      <el-form :model="editForm" :rules="formRules" ref="formRef" label-width="110px">
        <el-form-item label="系统类型" prop="systemType">
          <el-select v-model="editForm.systemType" placeholder="请选择系统类型" style="width:100%">
            <el-option label="WMS - 仓储管理系统" value="WMS" />
            <el-option label="OMS - 电商订单系统" value="OMS" />
            <el-option label="POS - 门店销售系统" value="POS" />
            <el-option label="TMS - 运输管理系统" value="TMS" />
            <el-option label="YML - 云牧联ERP" value="YML" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商编码" prop="providerCode">
          <el-input v-model="editForm.providerCode" placeholder="如：yiwei_wms / mabang_oms / youzan_pos" />
          <div class="form-tip">对应代码中 Adapter.getProviderCode() 的返回值</div>
        </el-form-item>
        <el-form-item label="供应商名称" prop="providerName">
          <el-input v-model="editForm.providerName" placeholder="如：易微WMS / 马帮ERP / 有赞POS" />
        </el-form-item>
        <el-form-item label="API地址" prop="apiBaseUrl">
          <el-input v-model="editForm.apiBaseUrl" placeholder="http://api.supplier.com/v1" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="AppKey">
              <el-input v-model="editForm.appKey" placeholder="AppKey / ClientId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="AppSecret">
              <el-input
                v-model="editForm.appSecret"
                type="password"
                show-password
                placeholder="AppSecret / ClientSecret"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="同步间隔(分)">
          <el-input-number
            v-model="editForm.syncInterval"
            :min="0"
            :max="1440"
            placeholder="0=仅接收回调，不主动轮询"
            style="width:200px"
          />
          <span style="margin-left:8px;color:#999;font-size:12px">0 = 仅Webhook回调模式</span>
        </el-form-item>
        <el-form-item label="扩展配置">
          <el-input
            v-model="editForm.extraConfig"
            type="textarea"
            :rows="3"
            placeholder='JSON格式，如：{"shopId":"123","signType":"MD5"}'
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.remark" type="textarea" :rows="2"
            placeholder="记录供应商联系人、合同编号、接入日期等信息" />
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="editForm.statusBool" active-text="启用" inactive-text="禁用" />
          <span v-if="editForm.statusBool" style="margin-left:12px;color:#f56c6c;font-size:12px">
            启用后同类型其他配置将自动禁用
          </span>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveConfig" :loading="saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 连通性测试结果 -->
    <el-dialog v-model="testResultVisible" title="连通性测试结果" width="460px">
      <div class="test-result" v-if="testResult">
        <div class="test-status" :class="testResult.connected ? 'ok' : 'fail'">
          <span class="test-icon">{{ testResult.connected ? '✓' : '✗' }}</span>
          <span>{{ testResult.message }}</span>
        </div>
        <el-descriptions border :column="1" size="small" style="margin-top:16px">
          <el-descriptions-item label="系统类型">{{ testResult.systemType }}</el-descriptions-item>
          <el-descriptions-item label="当前供应商">{{ testResult.providerName }}</el-descriptions-item>
          <el-descriptions-item label="响应耗时">{{ testResult.costMs }} ms</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/api'

// ==================== 状态 ====================
const loading = ref(false)
const saving = ref(false)
const activeTab = ref('ALL')
const configList = ref<any[]>([])
const dialogVisible = ref(false)
const testResultVisible = ref(false)
const testResult = ref<any>(null)
const testing = reactive<Record<string, boolean>>({})
const formRef = ref()

const typeTagMap: Record<string, string> = {
  WMS: 'success', OMS: 'primary', POS: 'warning', TMS: 'info', YML: ''
}
const resultTagMap: Record<string, string> = {
  SUCCESS: 'success', FAILED: 'danger', PARTIAL: 'warning'
}

// 编辑表单
const editForm = ref({
  id: null as number | null,
  systemType: '',
  providerCode: '',
  providerName: '',
  apiBaseUrl: '',
  appKey: '',
  appSecret: '',
  extraConfig: '',
  syncInterval: 5,
  remark: '',
  statusBool: false
})

const formRules = {
  systemType: [{ required: true, message: '请选择系统类型', trigger: 'change' }],
  providerCode: [{ required: true, message: '请填写供应商编码', trigger: 'blur' }],
  providerName: [{ required: true, message: '请填写供应商名称', trigger: 'blur' }]
}

// 概览数据
const systemOverview = computed(() => {
  const types = [
    { type: 'WMS', label: '仓储管理系统', color: '#67c23a' },
    { type: 'OMS', label: '电商订单系统', color: '#409eff' },
    { type: 'POS', label: '门店销售系统', color: '#e6a23c' },
    { type: 'TMS', label: '运输管理系统', color: '#909399' }
  ]
  return types.map(t => {
    const active = configList.value.find(c => c.systemType === t.type && c.status === 1)
    return { ...t, activeProvider: active?.providerName || null }
  })
})

const filteredList = computed(() => {
  if (activeTab.value === 'ALL') return configList.value
  return configList.value.filter(c => c.systemType === activeTab.value)
})

// ==================== 方法 ====================
const loadList = async () => {
  loading.value = true
  try {
    const res = await axios.get(`${BASE}/integration/config/list`)
    configList.value = res.data?.data || []
  } catch (e) {
    ElMessage.error('加载配置列表失败')
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row: any) => {
  editForm.value = {
    id: row.id,
    systemType: row.systemType,
    providerCode: row.providerCode,
    providerName: row.providerName,
    apiBaseUrl: row.apiBaseUrl || '',
    appKey: row.appKey || '',
    appSecret: '',  // 安全起见不回显
    extraConfig: row.extraConfig || '',
    syncInterval: row.syncInterval ?? 5,
    remark: row.remark || '',
    statusBool: row.status === 1
  }
  dialogVisible.value = true
}

const resetForm = () => {
  editForm.value = {
    id: null, systemType: '', providerCode: '', providerName: '',
    apiBaseUrl: '', appKey: '', appSecret: '', extraConfig: '',
    syncInterval: 5, remark: '', statusBool: false
  }
  formRef.value?.resetFields()
}

const saveConfig = async () => {
  await formRef.value?.validate()
  saving.value = true
  try {
    const payload = {
      ...editForm.value,
      status: editForm.value.statusBool ? 1 : 0,
      appSecret: editForm.value.appSecret || undefined
    }
    await axios.post(`${BASE}/integration/config/save`, payload)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const toggleStatus = async (row: any) => {
  const action = row.status === 1 ? 'disable' : 'enable'
  await axios.put(`${BASE}/integration/config/${row.id}/${action}`)
  ElMessage.success(action === 'enable' ? '已启用（同类型其他配置已自动禁用）' : '已禁用')
  loadList()
}

const enableConfig = async (row: any) => {
  await axios.put(`${BASE}/integration/config/${row.id}/enable`)
  ElMessage.success(`已启用：${row.providerName}`)
  loadList()
}

const deleteConfig = (row: any) => {
  ElMessageBox.confirm(`确定删除「${row.providerName}」的配置吗？`, '确认删除', {
    type: 'warning'
  }).then(async () => {
    await axios.delete(`${BASE}/integration/config/${row.id}`)
    ElMessage.success('已删除')
    loadList()
  })
}

const testConn = async (systemType: string) => {
  testing[systemType] = true
  try {
    const res = await axios.post(`${BASE}/integration/config/test/${systemType}`)
    testResult.value = res.data?.data
    testResultVisible.value = true
  } catch (e) {
    ElMessage.error('测试请求失败')
  } finally {
    testing[systemType] = false
  }
}

const testConnById = async (row: any) => {
  testConn(row.systemType)
}

const reloadCache = async () => {
  await axios.post(`${BASE}/integration/config/reload`)
  ElMessage.success('缓存已刷新，新配置立即生效')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.overview-card {
  transition: box-shadow .2s;
}
.overview-card.active {
  border-color: #67c23a;
}
.overview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.sys-badge {
  color: #fff;
  font-weight: 700;
  font-size: 13px;
  padding: 3px 10px;
  border-radius: 4px;
}
.sys-name {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}
.sys-provider {
  font-size: 12px;
  color: #67c23a;
}
.sys-provider.inactive {
  color: #999;
}
.form-tip {
  font-size: 11px;
  color: #aaa;
  margin-top: 2px;
}
.test-result .test-status {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
}
.test-status.ok {
  background: #f0f9eb;
  color: #67c23a;
}
.test-status.fail {
  background: #fef0f0;
  color: #f56c6c;
}
.test-icon {
  font-size: 22px;
}
</style>
