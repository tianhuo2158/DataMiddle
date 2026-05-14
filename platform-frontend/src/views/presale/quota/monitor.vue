<template>
  <div class="monitor-screen">
    <!-- 顶部标题栏 -->
    <div class="screen-header">
      <div class="header-left">
        <el-button class="back-btn" text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
      </div>
      <div class="header-title">
        <span class="title-icon">▣</span>
        虚拟仓配额监控大屏
      </div>
      <div class="header-right">
        <span class="update-time">更新时间：{{ lastUpdateTime }}</span>
        <el-button class="refresh-btn" :loading="refreshing" @click="refreshAll" text>
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
        <el-switch v-model="autoRefresh" active-text="自动刷新" inactive-text="" style="margin-left:12px" />
      </div>
    </div>

    <!-- 汇总指标行 -->
    <div class="summary-row">
      <div class="summary-card" v-for="item in summaryCards" :key="item.label">
        <div class="s-value" :style="{ color: item.color }">{{ item.value }}</div>
        <div class="s-label">{{ item.label }}</div>
        <div class="s-sub" :style="{ color: item.subColor }">{{ item.sub }}</div>
      </div>
    </div>

    <!-- 主体区域：左侧配额卡墙 + 右侧节日日历 -->
    <div class="main-body">
      <!-- 左侧：活动配额卡墙 -->
      <div class="quota-wall">
        <div class="section-title">
          活动配额实时状态
          <el-select v-model="filterStatus" size="small" style="width:120px;margin-left:12px"
            placeholder="全部状态" clearable @change="applyFilter">
            <el-option label="正常" value="normal" />
            <el-option label="预警(>80%)" value="warn" />
            <el-option label="紧张(>90%)" value="danger" />
            <el-option label="已售罄" value="full" />
          </el-select>
        </div>

        <div class="quota-cards" v-loading="loading">
          <div
            v-for="q in filteredQuotas"
            :key="q.id"
            class="quota-card"
            :class="getCardClass(q)"
          >
            <!-- 卡片头部 -->
            <div class="qc-header">
              <span class="qc-activity">活动 #{{ q.activityId }}</span>
              <el-tag :type="getTagType(q)" size="small">{{ getStatusLabel(q) }}</el-tag>
            </div>

            <!-- 商品信息 -->
            <div class="qc-product">
              <span class="qc-label">商品</span>
              <span class="qc-val">#{{ q.productId }}</span>
              <span class="qc-label" style="margin-left:12px">仓库</span>
              <span class="qc-val">#{{ q.warehouseId }}</span>
            </div>

            <!-- 环形进度 -->
            <div class="qc-ring-row">
              <div class="qc-ring">
                <svg viewBox="0 0 80 80" width="80" height="80">
                  <circle cx="40" cy="40" r="32" fill="none" stroke="#1a2a4a" stroke-width="8"/>
                  <circle
                    cx="40" cy="40" r="32" fill="none"
                    :stroke="getRingColor(q)"
                    stroke-width="8"
                    stroke-linecap="round"
                    :stroke-dasharray="`${getUsedPercent(q) * 2.01} 201`"
                    transform="rotate(-90 40 40)"
                    style="transition: stroke-dasharray 0.6s ease"
                  />
                  <text x="40" y="44" text-anchor="middle" font-size="14" font-weight="bold"
                    :fill="getRingColor(q)">{{ getUsedPercent(q) }}%</text>
                </svg>
                <div class="ring-label">使用率</div>
              </div>
              <div class="qc-nums">
                <div class="num-row">
                  <span class="num-label">总配额</span>
                  <span class="num-val total">{{ q.totalQuota || 0 }}</span>
                </div>
                <div class="num-row">
                  <span class="num-label">已预占</span>
                  <span class="num-val reserved">{{ q.reservedQty || 0 }}</span>
                </div>
                <div class="num-row">
                  <span class="num-label">已确认</span>
                  <span class="num-val confirmed">{{ q.confirmedQty || 0 }}</span>
                </div>
                <div class="num-row">
                  <span class="num-label">可 用</span>
                  <span class="num-val available" :class="{ low: getAvailable(q) < 50 }">
                    {{ getAvailable(q) }}
                  </span>
                </div>
              </div>
            </div>

            <!-- 底部进度条 -->
            <div class="qc-bar">
              <div class="bar-track">
                <div class="bar-fill reserved-fill" :style="{ width: getReservedWidth(q) + '%' }"></div>
                <div class="bar-fill confirmed-fill" :style="{ width: getConfirmedWidth(q) + '%', left: getReservedWidth(q) + '%' }"></div>
              </div>
              <div class="bar-legend">
                <span><i class="dot reserved-dot"></i>预占</span>
                <span><i class="dot confirmed-dot"></i>确认</span>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="qc-actions">
              <el-button size="small" type="primary" plain @click="openAdd(q)">+ 追加配额</el-button>
              <el-button size="small" plain @click="doReconcile">对账</el-button>
            </div>
          </div>

          <el-empty v-if="!loading && filteredQuotas.length === 0"
            description="暂无配额数据" :image-size="80"
            style="width:100%;padding:60px 0" />
        </div>
      </div>

      <!-- 右侧：节日日历 + 预警列表 -->
      <div class="right-panel">
        <!-- 节日模板列 -->
        <div class="festival-panel">
          <div class="section-title">节日预售日历</div>
          <div class="festival-list" v-loading="festivalLoading">
            <div
              v-for="t in festivalTemplates"
              :key="t.festivalCode"
              class="festival-row"
              :class="'type-' + (t.festivalType || 'OTHER').toLowerCase()"
            >
              <div class="fr-left">
                <div class="fr-date">{{ t.typicalDate }}</div>
                <div class="fr-type-tag">{{ typeLabel(t.festivalType) }}</div>
              </div>
              <div class="fr-mid">
                <div class="fr-name">{{ t.festivalName }}</div>
                <div class="fr-desc">提前 {{ t.advanceDays || t.defaultAdvanceDays || 30 }} 天开售 · 定金比例 {{ pct(t.defaultDepositRatio) }}</div>
              </div>
              <div class="fr-right">
                <div class="fr-factor">×{{ t.suggestedQuotaFactor }}</div>
                <div class="fr-factor-label">建议系数</div>
              </div>
            </div>
            <el-empty v-if="!festivalLoading && festivalTemplates.length === 0"
              description="暂无节日模板" :image-size="60" />
          </div>
        </div>

        <!-- 预警列表 -->
        <div class="alert-panel">
          <div class="section-title">
            <el-icon style="color:#f56c6c"><Warning /></el-icon>
            配额预警（使用率 > 80%）
          </div>
          <div class="alert-list">
            <div v-for="q in alertQuotas" :key="q.id" class="alert-row">
              <div class="ar-left">
                <div class="ar-activity">活动 #{{ q.activityId }} · 商品 #{{ q.productId }}</div>
                <el-progress
                  :percentage="getUsedPercent(q)"
                  :color="getRingColor(q)"
                  :stroke-width="6"
                  style="margin-top:4px"
                />
              </div>
              <div class="ar-right">
                <div class="ar-remain" :class="{ critical: getAvailable(q) < 30 }">
                  剩余 {{ getAvailable(q) }}
                </div>
                <el-button size="small" type="danger" plain @click="openAdd(q)" style="margin-top:4px">
                  追加
                </el-button>
              </div>
            </div>
            <el-empty v-if="alertQuotas.length === 0"
              description="暂无预警配额" :image-size="60" />
          </div>
        </div>
      </div>
    </div>

    <!-- 追加/重置配额弹窗 -->
    <el-dialog v-model="addDialog.visible" :title="addDialog.isInit ? '重置配额' : '追加配额'" width="440px">
      <el-form :model="addDialog" label-width="90px">
        <el-form-item label="仓库ID">
          <el-input-number v-model="addDialog.warehouseId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="商品ID">
          <el-input-number v-model="addDialog.productId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="活动ID">
          <el-input-number v-model="addDialog.activityId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item :label="addDialog.isInit ? '初始配额' : '追加数量'">
          <el-input-number v-model="addDialog.qty" :min="1" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="addDialog.submitting" @click="handleAddOrInit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Refresh, Warning } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ---- state ----
const loading = ref(false)
const festivalLoading = ref(false)
const refreshing = ref(false)
const autoRefresh = ref(true)
const lastUpdateTime = ref('')
const filterStatus = ref('')

const allQuotas = ref<any[]>([])
const festivalTemplates = ref<any[]>([])

let timer: ReturnType<typeof setInterval> | null = null

// ---- computed ----
const filteredQuotas = computed(() => {
  if (!filterStatus.value) return allQuotas.value
  return allQuotas.value.filter(q => {
    const p = getUsedPercent(q)
    if (filterStatus.value === 'full') return p >= 100
    if (filterStatus.value === 'danger') return p >= 90 && p < 100
    if (filterStatus.value === 'warn') return p >= 80 && p < 90
    if (filterStatus.value === 'normal') return p < 80
    return true
  })
})

const alertQuotas = computed(() =>
  allQuotas.value.filter(q => getUsedPercent(q) >= 80)
    .sort((a, b) => getUsedPercent(b) - getUsedPercent(a))
)

const summaryCards = computed(() => {
  const total = allQuotas.value.length
  const alertCount = alertQuotas.value.length
  const totalQty = allQuotas.value.reduce((s, q) => s + (q.totalQuota || 0), 0)
  const usedQty = allQuotas.value.reduce((s, q) => s + (q.reservedQty || 0) + (q.confirmedQty || 0), 0)
  const availQty = allQuotas.value.reduce((s, q) => s + getAvailable(q), 0)
  const avgPct = total ? Math.round(allQuotas.value.reduce((s, q) => s + getUsedPercent(q), 0) / total) : 0
  return [
    { label: '配额总量', value: totalQty.toLocaleString(), sub: `${total} 个配额组`, color: '#4fc3f7', subColor: '#90caf9' },
    { label: '已使用', value: usedQty.toLocaleString(), sub: `平均使用率 ${avgPct}%`, color: '#81c784', subColor: '#a5d6a7' },
    { label: '可用配额', value: availQty.toLocaleString(), sub: '实时可售', color: '#64b5f6', subColor: '#90caf9' },
    { label: '预警配额组', value: alertCount, sub: alertCount > 0 ? '需关注' : '状态良好', color: alertCount > 0 ? '#ef9a9a' : '#81c784', subColor: alertCount > 0 ? '#ffcdd2' : '#c8e6c9' },
    { label: '节日模板', value: festivalTemplates.value.length, sub: '活跃模板数', color: '#ffb74d', subColor: '#ffe082' }
  ]
})

// ---- helpers ----
const getAvailable = (q: any) =>
  Math.max(0, (q.totalQuota || 0) - (q.reservedQty || 0) - (q.confirmedQty || 0))

const getUsedPercent = (q: any) => {
  const total = q.totalQuota || 0
  if (!total) return 0
  const used = (q.reservedQty || 0) + (q.confirmedQty || 0)
  return Math.min(Math.round((used / total) * 100), 100)
}

const getReservedWidth = (q: any) => {
  const total = q.totalQuota || 1
  return Math.min(Math.round(((q.reservedQty || 0) / total) * 100), 100)
}

const getConfirmedWidth = (q: any) => {
  const total = q.totalQuota || 1
  return Math.min(Math.round(((q.confirmedQty || 0) / total) * 100), 100)
}

const getRingColor = (q: any) => {
  const p = getUsedPercent(q)
  if (p >= 100) return '#f56c6c'
  if (p >= 90) return '#ff7043'
  if (p >= 80) return '#e6a23c'
  if (p >= 60) return '#409eff'
  return '#67c23a'
}

const getCardClass = (q: any) => {
  const p = getUsedPercent(q)
  if (p >= 100) return 'card-full'
  if (p >= 90) return 'card-danger'
  if (p >= 80) return 'card-warn'
  return 'card-normal'
}

const getTagType = (q: any) => {
  const p = getUsedPercent(q)
  if (p >= 100) return 'danger'
  if (p >= 80) return 'warning'
  return 'success'
}

const getStatusLabel = (q: any) => {
  const p = getUsedPercent(q)
  if (p >= 100) return '已售罄'
  if (p >= 90) return '紧张'
  if (p >= 80) return '预警'
  return '正常'
}

const typeLabel = (type: string) => {
  const map: Record<string, string> = {
    TRADITIONAL: '传统', WESTERN: '西方', ECOMMERCE: '电商',
    HOLIDAY: '节假日', PROMOTION: '促销', OTHER: '其他'
  }
  return map[type] || type
}

const pct = (v: number) => v ? `${Math.round(v * 100)}%` : '-'

// ---- data loading ----
const loadQuotas = async () => {
  loading.value = true
  try {
    const res = await request<any>({ url: '/presale/quota/page', method: 'get', params: { pageNum: 1, pageSize: 100 } })
    allQuotas.value = res?.data?.records || []
    lastUpdateTime.value = new Date().toLocaleTimeString()
  } catch {
    ElMessage.error('配额数据加载失败')
  } finally {
    loading.value = false
  }
}

const loadFestivals = async () => {
  festivalLoading.value = true
  try {
    const res = await request<any>({ url: '/presale/quota/festival/templates', method: 'get', params: {} })
    festivalTemplates.value = res?.data || []
  } catch {} finally {
    festivalLoading.value = false
  }
}

const refreshAll = async () => {
  refreshing.value = true
  await Promise.all([loadQuotas(), loadFestivals()])
  refreshing.value = false
}

const applyFilter = () => {} // computed自动处理

// ---- add quota dialog ----
const addDialog = reactive({
  visible: false,
  isInit: false,
  warehouseId: 1,
  productId: 1,
  activityId: 1,
  qty: 100,
  submitting: false
})

const openAdd = (q: any) => {
  addDialog.warehouseId = q.warehouseId
  addDialog.productId = q.productId
  addDialog.activityId = q.activityId
  addDialog.qty = 100
  addDialog.isInit = false
  addDialog.visible = true
}

const handleAddOrInit = async () => {
  addDialog.submitting = true
  try {
    const url = addDialog.isInit ? '/presale/quota/init' : '/presale/quota/add'
    await request({ url, method: 'post', params: {
      warehouseId: addDialog.warehouseId,
      productId: addDialog.productId,
      activityId: addDialog.activityId,
      [addDialog.isInit ? 'totalQty' : 'addQty']: addDialog.qty
    }})
    ElMessage.success('操作成功')
    addDialog.visible = false
    loadQuotas()
  } catch {
    ElMessage.error('操作失败')
  } finally {
    addDialog.submitting = false
  }
}

const doReconcile = async () => {
  try {
    await request({ url: '/presale/quota/reconcile', method: 'post' })
    ElMessage.success('对账完成')
  } catch {
    ElMessage.error('对账失败')
  }
}

// ---- lifecycle ----
onMounted(() => {
  refreshAll()
  timer = setInterval(() => {
    if (autoRefresh.value) loadQuotas()
  }, 30000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped lang="scss">
.monitor-screen {
  min-height: 100vh;
  background: #0a1628;
  color: #c8d8f0;
  display: flex;
  flex-direction: column;
  padding: 0;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

// ---- 顶部标题栏 ----
.screen-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 28px;
  background: linear-gradient(90deg, #0d1f3c 0%, #112240 50%, #0d1f3c 100%);
  border-bottom: 1px solid #1a3a6a;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-title {
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 3px;
  color: #4fc3f7;
  text-shadow: 0 0 20px rgba(79, 195, 247, 0.5);
  .title-icon { margin-right: 10px; }
}

.header-left, .header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 220px;
}
.header-right { justify-content: flex-end; }

.back-btn, .refresh-btn {
  color: #90caf9 !important;
  &:hover { color: #4fc3f7 !important; }
}

.update-time {
  font-size: 12px;
  color: #607d8b;
}

// ---- 汇总行 ----
.summary-row {
  display: flex;
  gap: 16px;
  padding: 16px 28px;
  background: #0d1f3c;
}

.summary-card {
  flex: 1;
  background: linear-gradient(135deg, #112240 0%, #0d1f3c 100%);
  border: 1px solid #1a3a6a;
  border-radius: 10px;
  padding: 16px 20px;
  text-align: center;
  transition: border-color 0.3s;
  &:hover { border-color: #4fc3f7; }

  .s-value {
    font-size: 28px;
    font-weight: 700;
    line-height: 1.2;
  }
  .s-label {
    font-size: 12px;
    color: #607d8b;
    margin: 4px 0 2px;
  }
  .s-sub {
    font-size: 11px;
  }
}

// ---- 主体布局 ----
.main-body {
  display: flex;
  flex: 1;
  gap: 16px;
  padding: 0 28px 28px;
  overflow: hidden;
}

// ---- 配额卡墙 ----
.quota-wall {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #90caf9;
  padding: 14px 0 10px;
  border-bottom: 1px solid #1a3a6a;
  margin-bottom: 14px;
  display: flex;
  align-items: center;
}

.quota-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 14px;
  overflow-y: auto;
  max-height: calc(100vh - 260px);
  padding-right: 4px;

  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-track { background: transparent; }
  &::-webkit-scrollbar-thumb { background: #1a3a6a; border-radius: 2px; }
}

.quota-card {
  background: #0f2040;
  border: 1px solid #1a3a6a;
  border-radius: 10px;
  padding: 14px;
  transition: all 0.3s;

  &:hover { transform: translateY(-2px); box-shadow: 0 4px 20px rgba(0,0,0,0.4); }

  &.card-warn { border-color: #e6a23c; background: #1a1600; }
  &.card-danger { border-color: #ff7043; background: #1a0e00; }
  &.card-full { border-color: #f56c6c; background: #1a0000;
    animation: pulse-border 2s infinite;
  }
}

@keyframes pulse-border {
  0%, 100% { box-shadow: 0 0 0 0 rgba(245,108,108,0); }
  50% { box-shadow: 0 0 0 4px rgba(245,108,108,0.3); }
}

.qc-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.qc-activity { font-size: 13px; font-weight: 600; color: #4fc3f7; }

.qc-product {
  font-size: 12px;
  color: #607d8b;
  margin-bottom: 10px;
  .qc-label { color: #546e7a; }
  .qc-val { color: #90caf9; margin-left: 4px; }
}

.qc-ring-row {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 12px;
}

.qc-ring {
  text-align: center;
  .ring-label { font-size: 10px; color: #607d8b; margin-top: 2px; }
}

.qc-nums {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.num-row {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  .num-label { color: #546e7a; }
  .num-val {
    font-weight: 600;
    &.total { color: #90caf9; }
    &.reserved { color: #ffb74d; }
    &.confirmed { color: #81c784; }
    &.available { color: #4fc3f7; &.low { color: #f56c6c; } }
  }
}

// ---- 进度条 ----
.qc-bar {
  margin-bottom: 10px;
  .bar-track {
    height: 6px;
    background: #1a3a6a;
    border-radius: 3px;
    position: relative;
    overflow: hidden;
  }
  .bar-fill {
    position: absolute;
    height: 100%;
    border-radius: 3px;
    transition: width 0.6s ease;
    &.reserved-fill { background: #ffb74d; left: 0; }
    &.confirmed-fill { background: #81c784; }
  }
  .bar-legend {
    display: flex;
    gap: 12px;
    margin-top: 4px;
    font-size: 10px;
    color: #546e7a;
    .dot { display: inline-block; width: 8px; height: 8px; border-radius: 50%; margin-right: 3px; }
    .reserved-dot { background: #ffb74d; }
    .confirmed-dot { background: #81c784; }
  }
}

.qc-actions {
  display: flex;
  gap: 8px;
  .el-button { font-size: 11px; padding: 4px 8px; }
}

// ---- 右侧面板 ----
.right-panel {
  width: 320px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
  overflow-y: auto;
  max-height: calc(100vh - 200px);

  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-thumb { background: #1a3a6a; border-radius: 2px; }
}

// ---- 节日面板 ----
.festival-panel {
  background: #0f2040;
  border: 1px solid #1a3a6a;
  border-radius: 10px;
  padding: 14px;
}

.festival-list { max-height: 340px; overflow-y: auto; }

.festival-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
  border-radius: 6px;
  margin-bottom: 6px;
  border-left: 3px solid #1a3a6a;
  background: rgba(255,255,255,0.02);
  transition: background 0.2s;
  &:hover { background: rgba(79,195,247,0.06); }

  &.type-traditional { border-left-color: #e91e63; }
  &.type-ecommerce { border-left-color: #ff9800; }
  &.type-western { border-left-color: #9c27b0; }
  &.type-holiday { border-left-color: #2196f3; }
  &.type-promotion { border-left-color: #4caf50; }
}

.fr-left {
  text-align: center;
  min-width: 48px;
  .fr-date { font-size: 11px; font-weight: 600; color: #90caf9; }
  .fr-type-tag { font-size: 9px; color: #546e7a; margin-top: 2px; }
}

.fr-mid {
  flex: 1;
  .fr-name { font-size: 13px; font-weight: 600; color: #c8d8f0; }
  .fr-desc { font-size: 11px; color: #546e7a; margin-top: 2px; }
}

.fr-right {
  text-align: right;
  .fr-factor { font-size: 16px; font-weight: 700; color: #ffb74d; }
  .fr-factor-label { font-size: 9px; color: #546e7a; }
}

// ---- 预警面板 ----
.alert-panel {
  background: #0f2040;
  border: 1px solid #1a3a6a;
  border-radius: 10px;
  padding: 14px;
  flex: 1;
}

.alert-list { display: flex; flex-direction: column; gap: 8px; }

.alert-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 8px 10px;
  background: rgba(245,108,108,0.06);
  border: 1px solid rgba(245,108,108,0.2);
  border-radius: 6px;
}

.ar-left { flex: 1; min-width: 0; }
.ar-activity { font-size: 12px; color: #90caf9; margin-bottom: 4px; }

.ar-right {
  text-align: center;
  .ar-remain {
    font-size: 13px;
    font-weight: 600;
    color: #e6a23c;
    &.critical { color: #f56c6c; }
  }
}
</style>
