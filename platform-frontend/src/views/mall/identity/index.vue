<template>
  <div class="identity-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="stat in statCards" :key="stat.key">
        <div class="stat-card">
          <div class="stat-icon" :class="stat.color">
            <el-icon><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ channelStats[stat.key] ?? '-' }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="main-tabs" @tab-change="onTabChange">
      <!-- Tab1: 身份查询 -->
      <el-tab-pane label="身份查询" name="query">
        <div class="search-card">
          <el-form :model="lookupForm" inline>
            <el-form-item label="手机号">
              <el-input v-model="lookupForm.phone" placeholder="请输入手机号" clearable style="width:150px" />
            </el-form-item>
            <el-form-item label="微信OpenID">
              <el-input v-model="lookupForm.openId" placeholder="请输入OpenID" clearable style="width:180px" />
            </el-form-item>
            <el-form-item label="UnionID">
              <el-input v-model="lookupForm.unionId" placeholder="请输入UnionID" clearable style="width:180px" />
            </el-form-item>
            <el-form-item label="会员卡号">
              <el-input v-model="lookupForm.cardNo" placeholder="请输入会员卡号" clearable style="width:150px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleLookup" :loading="lookupLoading">
                <el-icon><Search /></el-icon> 识别会员
              </el-button>
              <el-button @click="resetLookup"><el-icon><Refresh /></el-icon> 重置</el-button>
            </el-form-item>
          </el-form>

          <!-- 识别结果 -->
          <div v-if="lookupResult !== null" class="lookup-result">
            <el-alert
              v-if="lookupResult > 0"
              :title="`识别成功：会员ID = ${lookupResult}`"
              type="success"
              show-icon
              :closable="false"
            >
              <template #default>
                <el-button size="small" type="primary" text @click="loadMemberIdentities(lookupResult)">
                  查看该会员所有标识 →
                </el-button>
              </template>
            </el-alert>
            <el-alert v-else title="未找到匹配的会员" type="warning" show-icon :closable="false" />
          </div>
        </div>

        <!-- 按会员ID查询标识列表 -->
        <div class="table-card" style="margin-top:16px">
          <div class="table-header">
            <span class="table-title">会员标识列表</span>
            <div style="display:flex;align-items:center;gap:10px">
              <el-input
                v-model="adminSearch.memberId"
                placeholder="会员ID"
                clearable
                style="width:130px"
                @keyup.enter="loadAdminList"
              />
              <el-input
                v-model="adminSearch.identityValue"
                placeholder="标识值搜索"
                clearable
                style="width:180px"
                @keyup.enter="loadAdminList"
              />
              <el-button type="primary" size="small" @click="loadAdminList">查询</el-button>
            </div>
          </div>
          <el-table :data="identityList" v-loading="listLoading" stripe border size="small">
            <el-table-column prop="memberId" label="会员ID" width="100" />
            <el-table-column prop="identityType" label="标识类型" width="160">
              <template #default="{ row }">
                <el-tag :type="identityTypeTagMap[row.identityType] || 'info'" size="small">
                  {{ identityTypeLabelMap[row.identityType] || row.identityType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="identityValue" label="标识值" min-width="200" show-overflow-tooltip />
            <el-table-column prop="channel" label="来源渠道" width="120">
              <template #default="{ row }">
                <el-tag type="info" size="small">{{ row.channel || '-' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="isPrimary" label="主标识" width="90">
              <template #default="{ row }">
                <el-tag v-if="row.isPrimary" type="success" size="small">主</el-tag>
                <span v-else class="text-muted">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="绑定时间" width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" size="small" text @click="handleUnbind(row)">解绑</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="adminPagination.page"
            v-model:page-size="adminPagination.size"
            :total="adminPagination.total"
            :page-sizes="[20, 50, 100]"
            layout="total, sizes, prev, pager, next"
            class="pagination"
            @size-change="loadAdminList"
            @current-change="loadAdminList"
          />
        </div>
      </el-tab-pane>

      <!-- Tab2: 账号合并 -->
      <el-tab-pane label="账号合并" name="merge">
        <div class="merge-card">
          <div class="merge-desc">
            <el-alert
              title="账号合并说明：将「来源会员」的所有身份标识合并到「目标会员」，合并后来源会员账号将被禁用，此操作不可逆。"
              type="warning"
              :closable="false"
              show-icon
            />
          </div>
          <el-form :model="mergeForm" label-width="110px" class="merge-form">
            <el-form-item label="来源会员ID">
              <el-input v-model="mergeForm.sourceMemberId" placeholder="被合并的会员ID" style="width:200px" />
            </el-form-item>
            <el-form-item label="目标会员ID">
              <el-input v-model="mergeForm.targetMemberId" placeholder="保留的会员ID" style="width:200px" />
            </el-form-item>
            <el-form-item label="合并原因">
              <el-select v-model="mergeForm.reason" style="width:200px">
                <el-option label="手动合并" value="MANUAL" />
                <el-option label="重复注册" value="DUPLICATE" />
                <el-option label="渠道迁移" value="CHANNEL_MIGRATION" />
                <el-option label="用户申请" value="USER_REQUEST" />
              </el-select>
            </el-form-item>
            <el-form-item label="操作人">
              <el-input v-model="mergeForm.operator" placeholder="操作人" style="width:200px" />
            </el-form-item>
            <el-form-item>
              <el-button type="danger" @click="handleMerge" :loading="mergeLoading">
                <el-icon><Merge /></el-icon> 执行合并
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 合并日志 -->
        <div class="table-card" style="margin-top:16px">
          <div class="table-header">
            <span class="table-title">合并日志</span>
            <el-button size="small" @click="loadMergeLogs">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
          </div>
          <el-table :data="mergeLogList" v-loading="mergeLogLoading" stripe border size="small">
            <el-table-column prop="sourceMemberId" label="来源会员ID" width="120" />
            <el-table-column prop="targetMemberId" label="目标会员ID" width="120" />
            <el-table-column prop="reason" label="合并原因" width="130">
              <template #default="{ row }">
                <el-tag type="warning" size="small">{{ row.reason }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operator" label="操作人" width="110" />
            <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
            <el-table-column prop="createTime" label="合并时间" width="160" />
          </el-table>
          <el-pagination
            v-model:current-page="mergeLogPagination.page"
            :total="mergeLogPagination.total"
            :page-size="mergeLogPagination.size"
            layout="total, prev, pager, next"
            class="pagination"
            @current-change="(p) => { mergeLogPagination.page = p; loadMergeLogs() }"
          />
        </div>
      </el-tab-pane>

      <!-- Tab3: 绑定管理 -->
      <el-tab-pane label="绑定管理" name="bind">
        <div class="bind-card">
          <el-form :model="bindForm" inline label-width="90px">
            <el-form-item label="会员ID">
              <el-input v-model="bindForm.memberId" placeholder="会员ID" style="width:130px" />
            </el-form-item>
            <el-form-item label="标识类型">
              <el-select v-model="bindForm.identityType" style="width:160px">
                <el-option label="手机号" value="PHONE" />
                <el-option label="微信OpenID" value="WECHAT_OPENID" />
                <el-option label="微信UnionID" value="WECHAT_UNIONID" />
                <el-option label="会员卡号" value="MEMBER_CARD" />
                <el-option label="设备指纹" value="DEVICE" />
                <el-option label="支付宝" value="ALIPAY" />
              </el-select>
            </el-form-item>
            <el-form-item label="标识值">
              <el-input v-model="bindForm.identityValue" placeholder="标识值" style="width:200px" />
            </el-form-item>
            <el-form-item label="渠道">
              <el-input v-model="bindForm.channel" placeholder="来源渠道" style="width:130px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleBind" :loading="bindLoading">
                <el-icon><Link /></el-icon> 绑定
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 渠道分布 -->
        <el-row :gutter="16" style="margin-top:16px">
          <el-col :span="12">
            <div class="table-card">
              <div class="table-header"><span class="table-title">渠道分布统计</span></div>
              <el-table :data="channelStatList" size="small" border stripe>
                <el-table-column prop="channel" label="渠道" />
                <el-table-column prop="count" label="标识数量" align="right" />
              </el-table>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="table-card">
              <div class="table-header"><span class="table-title">标识类型分布</span></div>
              <el-table :data="typeStatList" size="small" border stripe>
                <el-table-column prop="identityType" label="类型">
                  <template #default="{ row }">
                    <el-tag :type="identityTypeTagMap[row.identityType] || 'info'" size="small">
                      {{ identityTypeLabelMap[row.identityType] || row.identityType }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="count" label="数量" align="right" />
              </el-table>
            </div>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Link } from '@element-plus/icons-vue'
import request from '@/utils/request'

// 图标临时处理（Merge图标用Switch替代）
const Merge = 'Switch'

// ========== 枚举映射 ==========
const identityTypeLabelMap: Record<string, string> = {
  PHONE: '手机号',
  WECHAT_OPENID: '微信OpenID',
  WECHAT_UNIONID: '微信UnionID',
  MEMBER_CARD: '会员卡号',
  DEVICE: '设备指纹',
  ALIPAY: '支付宝'
}
const identityTypeTagMap: Record<string, string> = {
  PHONE: 'success',
  WECHAT_OPENID: 'primary',
  WECHAT_UNIONID: 'primary',
  MEMBER_CARD: 'warning',
  DEVICE: 'info',
  ALIPAY: 'danger'
}

// ========== 统计卡片 ==========
const statCards = [
  { key: 'phone', label: '手机号绑定数', color: 'green', icon: 'Phone' },
  { key: 'wechat', label: '微信绑定数', color: 'blue', icon: 'ChatDotRound' },
  { key: 'card', label: '会员卡绑定数', color: 'orange', icon: 'CreditCard' },
  { key: 'total', label: '标识总数', color: 'purple', icon: 'User' }
]
const channelStats = reactive<Record<string, number>>({
  phone: 0, wechat: 0, card: 0, total: 0
})

// ========== Tab ==========
const activeTab = ref('query')

// ========== 身份查询 ==========
const lookupForm = reactive({ phone: '', openId: '', unionId: '', cardNo: '' })
const lookupLoading = ref(false)
const lookupResult = ref<number | null>(null)

// ========== 管理员列表 ==========
const adminSearch = reactive({ memberId: '', identityValue: '' })
const identityList = ref<any[]>([])
const listLoading = ref(false)
const adminPagination = reactive({ page: 1, size: 20, total: 0 })

// ========== 合并 ==========
const mergeForm = reactive({ sourceMemberId: '', targetMemberId: '', reason: 'MANUAL', operator: 'admin' })
const mergeLoading = ref(false)
const mergeLogList = ref<any[]>([])
const mergeLogLoading = ref(false)
const mergeLogPagination = reactive({ page: 1, size: 20, total: 0 })

// ========== 绑定 ==========
const bindForm = reactive({ memberId: '', identityType: 'PHONE', identityValue: '', channel: '' })
const bindLoading = ref(false)
const channelStatList = ref<any[]>([])
const typeStatList = ref<any[]>([])

// ========== 方法 ==========
const loadStats = async () => {
  try {
    const [typeRes, channelRes] = await Promise.all([
      request<any>({ url: '/mall/identity/stats/type', method: 'get' }),
      request<any>({ url: '/mall/identity/stats/channel', method: 'get' })
    ])
    typeStatList.value = typeRes.data || []
    channelStatList.value = channelRes.data || []

    // 汇总统计卡片
    let phoneCount = 0, wechatCount = 0, cardCount = 0, total = 0
    for (const item of (typeRes.data || [])) {
      total += item.count || 0
      if (item.identityType === 'PHONE') phoneCount = item.count
      if (item.identityType === 'WECHAT_OPENID' || item.identityType === 'WECHAT_UNIONID') wechatCount += item.count
      if (item.identityType === 'MEMBER_CARD') cardCount = item.count
    }
    channelStats.phone = phoneCount
    channelStats.wechat = wechatCount
    channelStats.card = cardCount
    channelStats.total = total
  } catch {}
}

const handleLookup = async () => {
  const { phone, openId, unionId, cardNo } = lookupForm
  if (!phone && !openId && !unionId && !cardNo) {
    ElMessage.warning('请至少输入一个标识')
    return
  }
  lookupLoading.value = true
  try {
    const params: any = {}
    if (phone) params.phone = phone
    if (openId) params.openId = openId
    if (unionId) params.unionId = unionId
    if (cardNo) params.cardNo = cardNo
    const res = await request<any>({ url: '/mall/identity/lookup', method: 'get', params })
    lookupResult.value = res.data || 0
  } catch {
    lookupResult.value = 0
  } finally {
    lookupLoading.value = false
  }
}

const resetLookup = () => {
  lookupForm.phone = ''
  lookupForm.openId = ''
  lookupForm.unionId = ''
  lookupForm.cardNo = ''
  lookupResult.value = null
}

const loadMemberIdentities = async (memberId: number) => {
  adminSearch.memberId = String(memberId)
  loadAdminList()
}

const loadAdminList = async () => {
  listLoading.value = true
  try {
    const params: any = {
      page: adminPagination.page,
      size: adminPagination.size
    }
    if (adminSearch.memberId) params.memberId = adminSearch.memberId
    if (adminSearch.identityValue) params.identityValue = adminSearch.identityValue
    const res = await request<any>({ url: '/mall/identity/admin/list', method: 'get', params })
    identityList.value = res.data || []
    adminPagination.total = identityList.value.length
  } catch {
    ElMessage.error('查询失败')
  } finally {
    listLoading.value = false
  }
}

const handleUnbind = async (row: any) => {
  try {
    await ElMessageBox.confirm(
      `确定解绑会员 ${row.memberId} 的 ${identityTypeLabelMap[row.identityType] || row.identityType} 标识吗？`,
      '解绑确认', { type: 'warning', confirmButtonText: '确定解绑', cancelButtonText: '取消' }
    )
    await request({
      url: '/mall/identity/unbind',
      method: 'delete',
      params: { memberId: row.memberId, identityType: row.identityType }
    })
    ElMessage.success('解绑成功')
    loadAdminList()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(e?.message || '解绑失败')
  }
}

const handleMerge = async () => {
  if (!mergeForm.sourceMemberId || !mergeForm.targetMemberId) {
    ElMessage.warning('请填写来源会员ID和目标会员ID')
    return
  }
  try {
    await ElMessageBox.confirm(
      `将会员 ${mergeForm.sourceMemberId} 合并到 ${mergeForm.targetMemberId}，此操作不可逆，确定执行？`,
      '合并确认', { type: 'error', confirmButtonText: '确定合并', cancelButtonText: '取消' }
    )
    mergeLoading.value = true
    await request({
      url: '/mall/identity/merge',
      method: 'post',
      data: {
        sourceMemberId: Number(mergeForm.sourceMemberId),
        targetMemberId: Number(mergeForm.targetMemberId),
        reason: mergeForm.reason,
        operator: mergeForm.operator
      }
    })
    ElMessage.success('合并成功')
    mergeForm.sourceMemberId = ''
    mergeForm.targetMemberId = ''
    loadMergeLogs()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(e?.message || '合并失败')
  } finally {
    mergeLoading.value = false
  }
}

const loadMergeLogs = async () => {
  mergeLogLoading.value = true
  try {
    const res = await request<any>({
      url: '/mall/identity/merge-log',
      method: 'get',
      params: { page: mergeLogPagination.page, size: mergeLogPagination.size }
    })
    mergeLogList.value = res.data || []
    mergeLogPagination.total = mergeLogList.value.length
  } catch {} finally {
    mergeLogLoading.value = false
  }
}

const handleBind = async () => {
  if (!bindForm.memberId || !bindForm.identityValue) {
    ElMessage.warning('请填写会员ID和标识值')
    return
  }
  bindLoading.value = true
  try {
    await request({
      url: '/mall/identity/bind',
      method: 'post',
      data: {
        memberId: bindForm.memberId,
        identityType: bindForm.identityType,
        identityValue: bindForm.identityValue,
        channel: bindForm.channel
      }
    })
    ElMessage.success('绑定成功')
    bindForm.identityValue = ''
    loadStats()
  } catch (e: any) {
    ElMessage.error(e?.message || '绑定失败')
  } finally {
    bindLoading.value = false
  }
}

const onTabChange = (tab: string) => {
  if (tab === 'merge') loadMergeLogs()
  if (tab === 'bind') loadStats()
}

onMounted(() => {
  loadStats()
  loadAdminList()
})
</script>

<style scoped lang="scss">
.identity-container {
  padding: 0;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);

  .stat-icon {
    width: 44px;
    height: 44px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    flex-shrink: 0;

    &.blue   { background: rgba(64,158,255,0.12); color: #409eff; }
    &.green  { background: rgba(103,194,58,0.12); color: #67c23a; }
    &.orange { background: rgba(230,162,60,0.12); color: #e6a23c; }
    &.purple { background: rgba(145,85,253,0.12); color: #9155fd; }
  }

  .stat-info {
    .stat-value {
      font-size: 22px;
      font-weight: 700;
      color: #1a2a4a;
      line-height: 1;
    }
    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.main-tabs {
  :deep(.el-tabs__header) {
    background: #fff;
    border-radius: 8px 8px 0 0;
    padding: 0 16px;
    margin-bottom: 0;
  }
  :deep(.el-tabs__content) {
    padding-top: 16px;
  }
}

.search-card, .merge-card, .bind-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.lookup-result {
  margin-top: 12px;
}

.table-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);

  .table-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 14px;

    .table-title {
      font-size: 15px;
      font-weight: 600;
      color: #1a2a4a;
    }
  }
}

.merge-desc { margin-bottom: 16px; }

.merge-form {
  max-width: 500px;
}

.pagination {
  margin-top: 14px;
  justify-content: flex-end;
}

.text-muted {
  color: #c0c4cc;
}
</style>
