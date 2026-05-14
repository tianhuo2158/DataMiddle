<template>
  <div class="pos-terminal-page">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- Tab1: POS订单管理 -->
      <el-tab-pane label="POS订单" name="orders">
        <div class="toolbar">
          <el-select v-model="filter.storeId" placeholder="全部门店" clearable style="width:160px" @change="loadOrders">
            <el-option v-for="s in storeOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
          <el-select v-model="filter.status" placeholder="全部状态" clearable style="width:140px;margin-left:8px" @change="loadOrders">
            <el-option label="已支付" value="PAID" />
            <el-option label="已退款" value="REFUNDED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
          <el-button type="primary" style="margin-left:8px" @click="loadOrders">查询</el-button>
          <el-button style="margin-left:8px" @click="showPushDialog = true">模拟POS推单</el-button>
        </div>

        <el-table :data="orderList" border stripe style="margin-top:12px" v-loading="loadingOrders">
          <el-column-adapter>
            <el-table-column prop="posOrderNo" label="POS订单号" width="180" />
            <el-table-column prop="platformOrderNo" label="平台订单号" width="180" />
            <el-table-column prop="storeName" label="门店" width="120" />
            <el-table-column prop="cashierId" label="收银员" width="90" />
            <el-table-column prop="memberId" label="会员ID" width="90">
              <template #default="{ row }">
                <el-tag v-if="row.memberId" type="success" size="small">{{ row.memberId }}</el-tag>
                <el-tag v-else type="info" size="small">匿名</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="originalAmount" label="原始金额" width="100" />
            <el-table-column prop="discountAmount" label="优惠金额" width="100" />
            <el-table-column prop="payAmount" label="实付金额" width="100" />
            <el-table-column prop="payMethod" label="支付方式" width="100">
              <template #default="{ row }">
                <el-tag :type="payMethodType(row.payMethod)" size="small">{{ row.payMethod }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="earnedPoints" label="获得积分" width="90" />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="consumeTime" label="消费时间" width="165" />
            <el-table-column label="操作" width="90" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 'PAID'" link type="danger" size="small" @click="refundOrder(row)">退款</el-button>
              </template>
            </el-table-column>
          </el-column-adapter>
        </el-table>

        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          style="margin-top:12px;justify-content:flex-end;display:flex"
          @current-change="loadOrders"
        />
      </el-tab-pane>

      <!-- Tab2: 核销码校验 -->
      <el-tab-pane label="核销码校验" name="verify">
        <div class="verify-panel">
          <el-card class="verify-card">
            <template #header>
              <span>POS扫码校验 — 模拟收银台验券</span>
            </template>
            <el-form label-width="110px" style="max-width:520px">
              <el-form-item label="优惠券码">
                <el-input v-model="verifyCouponCode" placeholder="输入或扫描优惠券核销码" clearable />
              </el-form-item>
              <el-form-item label="门店ID（可选）">
                <el-input-number v-model="verifyStoreId" :min="1" controls-position="right" style="width:180px" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="verifying" @click="doVerify">立即校验</el-button>
                <el-button @click="verifyCouponCode=''; verifyResult=null">清空</el-button>
              </el-form-item>
            </el-form>
            <el-alert v-if="verifyResult" :type="verifyResult.valid ? 'success' : 'error'"
              :title="verifyResult.valid ? '优惠券有效' : '优惠券无效'"
              :description="verifyResultDesc"
              show-icon style="margin-top:12px" />
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Tab3: 门店统计 -->
      <el-tab-pane label="门店统计" name="stats">
        <div class="toolbar">
          <el-select v-model="statsForm.storeId" placeholder="选择门店" style="width:160px">
            <el-option v-for="s in storeOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
          <el-date-picker v-model="statsDateRange" type="daterange"
            start-placeholder="开始日期" end-placeholder="结束日期"
            value-format="YYYY-MM-DD" style="margin-left:8px;width:240px" />
          <el-button type="primary" style="margin-left:8px" :loading="loadingStats" @click="loadStats">查询统计</el-button>
        </div>

        <div v-if="statsData" class="stats-cards">
          <el-card class="stat-card">
            <div class="stat-num">{{ statsData.totalOrders }}</div>
            <div class="stat-label">总订单数</div>
          </el-card>
          <el-card class="stat-card">
            <div class="stat-num">¥ {{ statsData.totalAmount }}</div>
            <div class="stat-label">总销售额</div>
          </el-card>
          <el-card class="stat-card">
            <div class="stat-num">{{ statsData.memberOrders }}</div>
            <div class="stat-label">会员订单</div>
          </el-card>
          <el-card class="stat-card">
            <div class="stat-num">{{ statsData.memberRate }}</div>
            <div class="stat-label">会员识别率</div>
          </el-card>
          <el-card class="stat-card">
            <div class="stat-num">{{ statsData.totalPointsIssued }}</div>
            <div class="stat-label">发放积分</div>
          </el-card>
        </div>
        <el-empty v-else description="请选择门店和时间段查询" style="margin-top:40px" />
      </el-tab-pane>
    </el-tabs>

    <!-- 模拟POS推单对话框 -->
    <el-dialog v-model="showPushDialog" title="模拟POS推单" width="600px">
      <el-form :model="pushForm" label-width="110px">
        <el-form-item label="POS订单号">
          <el-input v-model="pushForm.posOrderNo" />
        </el-form-item>
        <el-form-item label="会员手机号">
          <el-input v-model="pushForm.phone" placeholder="可选，用于会员识别" />
        </el-form-item>
        <el-form-item label="门店ID">
          <el-input-number v-model="pushForm.storeId" :min="1" controls-position="right" style="width:180px" />
        </el-form-item>
        <el-form-item label="门店名称">
          <el-input v-model="pushForm.storeName" />
        </el-form-item>
        <el-form-item label="收银员">
          <el-input v-model="pushForm.cashierId" />
        </el-form-item>
        <el-form-item label="原始金额">
          <el-input-number v-model="pushForm.originalAmount" :precision="2" :step="10" style="width:180px" />
        </el-form-item>
        <el-form-item label="实付金额">
          <el-input-number v-model="pushForm.payAmount" :precision="2" :step="10" style="width:180px" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="pushForm.payMethod" style="width:150px">
            <el-option label="微信" value="WECHAT" />
            <el-option label="支付宝" value="ALIPAY" />
            <el-option label="现金" value="CASH" />
            <el-option label="刷卡" value="CARD" />
            <el-option label="混合" value="MIXED" />
          </el-select>
        </el-form-item>
        <el-form-item label="优惠券核销码">
          <el-input v-model="pushForm.couponCode" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPushDialog = false">取消</el-button>
        <el-button type="primary" :loading="pushing" @click="doPush">提交推单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const BASE = '/api/integration/pos'

const activeTab = ref('orders')

// ---- 门店选项 ----
const storeOptions = ref([
  { label: 'Flagship Store', value: 1 },
  { label: 'Branch Store A', value: 2 },
  { label: 'Branch Store B', value: 3 }
])

// ---- 订单列表 ----
const orderList = ref<any[]>([])
const loadingOrders = ref(false)
const filter = ref({ storeId: null as number | null, status: '' })
const pagination = ref({ current: 1, size: 10, total: 0 })

async function loadOrders() {
  loadingOrders.value = true
  try {
    const params: any = {
      current: pagination.value.current,
      size: pagination.value.size
    }
    if (filter.value.storeId) params.storeId = filter.value.storeId
    if (filter.value.status) params.status = filter.value.status
    const res = await axios.get(`${BASE}/order/page`, { params })
    const data = res.data?.data
    orderList.value = data?.records || []
    pagination.value.total = data?.total || 0
  } catch (e) {
    ElMessage.error('加载订单失败')
  } finally {
    loadingOrders.value = false
  }
}

function statusType(s: string) {
  return s === 'PAID' ? 'success' : s === 'REFUNDED' ? 'warning' : 'info'
}
function statusLabel(s: string) {
  return s === 'PAID' ? '已支付' : s === 'REFUNDED' ? '已退款' : '已取消'
}
function payMethodType(m: string) {
  const map: any = { WECHAT: 'success', ALIPAY: 'primary', CASH: 'info', CARD: 'warning', MIXED: '' }
  return map[m] || ''
}

async function refundOrder(row: any) {
  await ElMessageBox.confirm(`确认对订单 ${row.posOrderNo} 发起退款？`, '退款确认', { type: 'warning' })
  try {
    await axios.post(`${BASE}/order/refund`, { posOrderNo: row.posOrderNo, reason: 'manual refund' })
    ElMessage.success('退款成功')
    loadOrders()
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '退款失败')
  }
}

// ---- 核销码校验 ----
const verifyCouponCode = ref('')
const verifyStoreId = ref<number | undefined>(undefined)
const verifying = ref(false)
const verifyResult = ref<any>(null)

const verifyResultDesc = computed(() => {
  if (!verifyResult.value) return ''
  const r = verifyResult.value
  if (!r.valid) return r.message || '无效'
  const parts = []
  if (r.couponName) parts.push('券名: ' + r.couponName)
  if (r.couponType) parts.push('类型: ' + r.couponType)
  if (r.discountAmount) parts.push('面值: ¥' + r.discountAmount)
  if (r.discountRate) parts.push('折扣率: ' + r.discountRate)
  if (r.minAmount) parts.push('最低消费: ¥' + r.minAmount)
  if (r.memberId) parts.push('归属会员: ' + r.memberId)
  return parts.join('  |  ')
})

async function doVerify() {
  if (!verifyCouponCode.value) {
    ElMessage.warning('请输入优惠券码')
    return
  }
  verifying.value = true
  try {
    const params: any = { couponCode: verifyCouponCode.value }
    if (verifyStoreId.value) params.storeId = verifyStoreId.value
    const res = await axios.get(`${BASE}/coupon/verify`, { params })
    verifyResult.value = res.data?.data || {}
  } catch (e) {
    ElMessage.error('校验失败')
  } finally {
    verifying.value = false
  }
}

// ---- 门店统计 ----
const statsForm = ref({ storeId: 1 })
const statsDateRange = ref<string[]>([])
const loadingStats = ref(false)
const statsData = ref<any>(null)

async function loadStats() {
  if (!statsForm.value.storeId) {
    ElMessage.warning('请选择门店')
    return
  }
  if (!statsDateRange.value || statsDateRange.value.length < 2) {
    ElMessage.warning('请选择日期范围')
    return
  }
  loadingStats.value = true
  try {
    const res = await axios.get(`${BASE}/store/summary`, {
      params: {
        storeId: statsForm.value.storeId,
        startDate: statsDateRange.value[0],
        endDate: statsDateRange.value[1]
      }
    })
    statsData.value = res.data?.data || null
  } catch (e) {
    ElMessage.error('统计加载失败')
  } finally {
    loadingStats.value = false
  }
}

// ---- 模拟推单 ----
const showPushDialog = ref(false)
const pushing = ref(false)
const pushForm = ref({
  posOrderNo: 'POS' + Date.now(),
  phone: '',
  storeId: 1,
  storeName: 'Flagship Store',
  cashierId: 'C001',
  originalAmount: 258.00,
  payAmount: 208.00,
  payMethod: 'WECHAT',
  couponCode: '',
  items: [{ productId: 1, productName: 'Beef Premium', qty: 2, price: 129.00 }]
})

async function doPush() {
  pushing.value = true
  try {
    const payload = { ...pushForm.value }
    const res = await axios.post(`${BASE}/order/push`, payload)
    const data = res.data?.data
    ElMessage.success(`推单成功！平台单号: ${data?.platformOrderNo}, 积分: ${data?.earnedPoints}`)
    showPushDialog.value = false
    pushForm.value.posOrderNo = 'POS' + Date.now()
    loadOrders()
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '推单失败')
  } finally {
    pushing.value = false
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.pos-terminal-page { padding: 16px; }
.toolbar { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; }
.verify-panel { display: flex; justify-content: center; padding: 24px 0; }
.verify-card { width: 580px; }
.stats-cards { display: flex; flex-wrap: wrap; gap: 16px; margin-top: 24px; }
.stat-card { flex: 1 1 160px; min-width: 140px; text-align: center; }
.stat-num { font-size: 28px; font-weight: 700; color: #409EFF; margin-bottom: 8px; }
.stat-label { font-size: 13px; color: #888; }
</style>
