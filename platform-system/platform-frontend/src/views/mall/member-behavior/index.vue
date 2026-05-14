<template>
  <div class="behavior-page">
    <el-tabs v-model="activeTab" type="border-card">

      <!-- ========== Tab1: 行为记录 ========== -->
      <el-tab-pane label="行为记录" name="logs">
        <div class="toolbar">
          <el-input v-model="logFilter.memberId" placeholder="会员ID" clearable style="width:140px"
            @keyup.enter="loadLogs" />
          <el-select v-model="logFilter.behaviorType" placeholder="行为类型" clearable style="width:160px;margin-left:8px"
            @change="loadLogs">
            <el-option v-for="t in behaviorTypes" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
          <el-button type="primary" style="margin-left:8px" @click="loadLogs">查询</el-button>
          <el-button style="margin-left:8px" @click="showReportDialog = true">模拟上报</el-button>
        </div>

        <el-table :data="logList" border stripe style="margin-top:12px" v-loading="loadingLogs">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="memberId" label="会员ID" width="90">
            <template #default="{ row }">
              <span v-if="row.memberId">{{ row.memberId }}</span>
              <el-tag v-else type="info" size="small">匿名</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="behaviorType" label="行为类型" width="160">
            <template #default="{ row }">
              <el-tag :type="behaviorTagType(row.behaviorType)" size="small">{{ row.behaviorType }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="targetType" label="对象类型" width="100" />
          <el-table-column prop="targetName" label="对象名称" min-width="160" show-overflow-tooltip />
          <el-table-column prop="channel" label="渠道" width="90">
            <template #default="{ row }">
              <el-tag :type="channelTagType(row.channel)" size="small">{{ row.channel }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="staySeconds" label="停留(秒)" width="90" />
          <el-table-column prop="amount" label="金额" width="100">
            <template #default="{ row }">
              <span v-if="row.amount" style="color:#e6a23c">¥{{ row.amount }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="pagePath" label="页面路径" width="200" show-overflow-tooltip />
          <el-table-column prop="behaviorTime" label="行为时间" width="160" />
        </el-table>

        <el-pagination
          style="margin-top:12px;text-align:right"
          layout="total,prev,pager,next,sizes"
          :total="logTotal"
          :current-page="logPage"
          :page-size="logPageSize"
          @current-change="(p) => { logPage = p; loadLogs() }"
          @size-change="(s) => { logPageSize = s; logPage = 1; loadLogs() }" />
      </el-tab-pane>

      <!-- ========== Tab2: 会员摘要(RFM) ========== -->
      <el-tab-pane label="会员行为摘要" name="summary">
        <div class="toolbar">
          <el-input v-model="summaryMemberId" placeholder="会员ID" style="width:140px" />
          <el-input-number v-model="summaryDays" :min="7" :max="365" style="width:120px;margin-left:8px" />
          <span style="margin-left:4px;color:#606266;font-size:13px">天</span>
          <el-button type="primary" style="margin-left:8px" @click="loadSummary">查询</el-button>
        </div>

        <div v-if="summaryData.length > 0" style="margin-top:16px">
          <el-table :data="summaryData" border stripe>
            <el-table-column prop="behaviorType" label="行为类型" width="180">
              <template #default="{ row }">
                <el-tag :type="behaviorTagType(row.behaviorType)" size="small">{{ row.behaviorType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="cnt" label="次数" width="100" />
            <el-table-column prop="totalAmount" label="金额合计" width="120">
              <template #default="{ row }">
                <span v-if="row.totalAmount">¥{{ row.totalAmount }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="lastTime" label="最近一次" min-width="160" />
          </el-table>
        </div>
        <el-empty v-else-if="summaryLoaded" description="暂无行为数据" style="margin-top:40px" />
      </el-tab-pane>

      <!-- ========== Tab3: 品类偏好 ========== -->
      <el-tab-pane label="品类偏好" name="category">
        <div class="toolbar">
          <el-input v-model="prefMemberId" placeholder="会员ID" style="width:140px" />
          <el-input-number v-model="prefDays" :min="7" :max="180" style="width:120px;margin-left:8px" />
          <span style="margin-left:4px;color:#606266;font-size:13px">天</span>
          <el-button type="primary" style="margin-left:8px" @click="loadCategoryPref">查询</el-button>
        </div>

        <div v-if="prefData.length > 0" style="margin-top:16px">
          <div class="pref-chart">
            <div v-for="(item, idx) in prefData" :key="idx" class="pref-bar-row">
              <span class="pref-label">{{ item.productCategory || '未分类' }}</span>
              <div class="pref-bar-bg">
                <div class="pref-bar-fill" :style="{ width: prefBarWidth(item.cnt) + '%', background: prefColors[idx % prefColors.length] }"></div>
              </div>
              <span class="pref-count">{{ item.cnt }} 次</span>
            </div>
          </div>
        </div>
        <el-empty v-else-if="prefLoaded" description="暂无偏好数据" style="margin-top:40px" />
      </el-tab-pane>

      <!-- ========== Tab4: 热门商品排行 ========== -->
      <el-tab-pane label="热门商品" name="hot">
        <div class="toolbar">
          <el-input-number v-model="hotDays" :min="1" :max="90" style="width:100px" />
          <span style="margin-left:4px;color:#606266;font-size:13px">天内</span>
          <el-input-number v-model="hotTopK" :min="5" :max="50" style="width:100px;margin-left:8px" />
          <span style="margin-left:4px;color:#606266;font-size:13px">名</span>
          <el-button type="primary" style="margin-left:8px" @click="loadHotProducts">查询</el-button>
        </div>

        <el-table v-if="hotData.length > 0" :data="hotData" border stripe style="margin-top:12px">
          <el-table-column type="index" label="排名" width="70" />
          <el-table-column prop="targetId" label="商品ID" width="90" />
          <el-table-column prop="targetName" label="商品名称" min-width="180" show-overflow-tooltip />
          <el-table-column prop="productCategory" label="品类" width="100" />
          <el-table-column prop="cnt" label="互动次数" width="110">
            <template #default="{ row }">
              <el-tag type="danger">{{ row.cnt }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else-if="hotLoaded" description="暂无热门数据" style="margin-top:40px" />
      </el-tab-pane>

    </el-tabs>

    <!-- 模拟上报对话框 -->
    <el-dialog v-model="showReportDialog" title="模拟行为上报" width="500px">
      <el-form :model="reportForm" label-width="90px" size="small">
        <el-form-item label="会员ID">
          <el-input v-model="reportForm.memberId" placeholder="留空表示匿名" />
        </el-form-item>
        <el-form-item label="行为类型" required>
          <el-select v-model="reportForm.behaviorType" style="width:100%">
            <el-option v-for="t in behaviorTypes" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="对象类型">
          <el-select v-model="reportForm.targetType" style="width:100%" clearable>
            <el-option label="PRODUCT" value="PRODUCT" />
            <el-option label="CATEGORY" value="CATEGORY" />
            <el-option label="ORDER" value="ORDER" />
            <el-option label="KEYWORD" value="KEYWORD" />
            <el-option label="COUPON" value="COUPON" />
          </el-select>
        </el-form-item>
        <el-form-item label="对象ID">
          <el-input v-model="reportForm.targetId" placeholder="如商品ID" />
        </el-form-item>
        <el-form-item label="对象名称">
          <el-input v-model="reportForm.targetName" />
        </el-form-item>
        <el-form-item label="渠道">
          <el-select v-model="reportForm.channel" style="width:100%">
            <el-option label="MINIAPP" value="MINIAPP" />
            <el-option label="H5" value="H5" />
            <el-option label="WEB" value="WEB" />
            <el-option label="POS" value="POS" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额">
          <el-input v-model="reportForm.amount" placeholder="仅下单/支付时填写" />
        </el-form-item>
        <el-form-item label="停留秒数">
          <el-input v-model="reportForm.staySeconds" placeholder="仅VIEW类型" />
        </el-form-item>
        <el-form-item label="设备ID">
          <el-input v-model="reportForm.deviceId" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReport">上报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const activeTab = ref('logs')

// ---- 行为类型配置 ----
const behaviorTypes = [
  { value: 'VIEW_PRODUCT',   label: '浏览商品' },
  { value: 'VIEW_CATEGORY',  label: '浏览分类' },
  { value: 'SEARCH',         label: '搜索' },
  { value: 'ADD_CART',       label: '加入购物车' },
  { value: 'REMOVE_CART',    label: '移出购物车' },
  { value: 'CREATE_ORDER',   label: '创建订单' },
  { value: 'PAY_ORDER',      label: '支付订单' },
  { value: 'CANCEL_ORDER',   label: '取消订单' },
  { value: 'SHARE_PRODUCT',  label: '分享商品' },
  { value: 'COLLECT',        label: '收藏' },
  { value: 'REVIEW',         label: '发表评价' },
  { value: 'SIGN_IN',        label: '签到' },
  { value: 'COUPON_RECEIVE', label: '领取优惠券' },
  { value: 'COUPON_USE',     label: '使用优惠券' },
]

const behaviorTagType = (type: string) => {
  const map: Record<string, string> = {
    PAY_ORDER: 'danger', CREATE_ORDER: 'warning',
    ADD_CART: 'warning', VIEW_PRODUCT: '', SEARCH: 'info',
    SIGN_IN: 'success', COUPON_RECEIVE: 'success', COUPON_USE: 'success',
  }
  return map[type] || 'info'
}
const channelTagType = (c: string) => ({ MINIAPP: 'success', H5: '', POS: 'warning', WEB: 'info' }[c] || 'info')

// ---- Tab1: 行为记录 ----
const logFilter = ref({ memberId: '', behaviorType: '' })
const logList = ref<any[]>([])
const logTotal = ref(0)
const logPage = ref(1)
const logPageSize = ref(20)
const loadingLogs = ref(false)

const loadLogs = async () => {
  loadingLogs.value = true
  try {
    const params: any = { pageNum: logPage.value, pageSize: logPageSize.value }
    if (logFilter.value.memberId) params.memberId = logFilter.value.memberId
    if (logFilter.value.behaviorType) params.behaviorType = logFilter.value.behaviorType
    const res = await axios.get('/api/mall/behavior/page', { params })
    if (res.data.code === 200) {
      logList.value = res.data.data.records || []
      logTotal.value = res.data.data.total || 0
    }
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loadingLogs.value = false
  }
}

// ---- Tab2: 会员摘要 ----
const summaryMemberId = ref('1')
const summaryDays = ref(90)
const summaryData = ref<any[]>([])
const summaryLoaded = ref(false)

const loadSummary = async () => {
  if (!summaryMemberId.value) { ElMessage.warning('请输入会员ID'); return }
  try {
    const res = await axios.get(`/api/mall/behavior/summary/${summaryMemberId.value}`, {
      params: { days: summaryDays.value }
    })
    if (res.data.code === 200) {
      summaryData.value = res.data.data || []
      summaryLoaded.value = true
    }
  } catch (e) { ElMessage.error('查询失败') }
}

// ---- Tab3: 品类偏好 ----
const prefMemberId = ref('1')
const prefDays = ref(30)
const prefData = ref<any[]>([])
const prefLoaded = ref(false)
const prefColors = ['#409EFF','#67C23A','#E6A23C','#F56C6C','#909399','#9B59B6','#1ABC9C']

const prefBarWidth = (cnt: number) => {
  const max = Math.max(...prefData.value.map((d: any) => d.cnt), 1)
  return Math.round((cnt / max) * 100)
}

const loadCategoryPref = async () => {
  if (!prefMemberId.value) { ElMessage.warning('请输入会员ID'); return }
  try {
    const res = await axios.get(`/api/mall/behavior/category-preference/${prefMemberId.value}`, {
      params: { days: prefDays.value }
    })
    if (res.data.code === 200) {
      prefData.value = res.data.data || []
      prefLoaded.value = true
    }
  } catch (e) { ElMessage.error('查询失败') }
}

// ---- Tab4: 热门商品 ----
const hotDays = ref(7)
const hotTopK = ref(10)
const hotData = ref<any[]>([])
const hotLoaded = ref(false)

const loadHotProducts = async () => {
  try {
    const res = await axios.get('/api/mall/behavior/hot-products', {
      params: { days: hotDays.value, topK: hotTopK.value }
    })
    if (res.data.code === 200) {
      hotData.value = res.data.data || []
      hotLoaded.value = true
    }
  } catch (e) { ElMessage.error('查询失败') }
}

// ---- 模拟上报 ----
const showReportDialog = ref(false)
const submitting = ref(false)
const reportForm = ref({
  memberId: '', behaviorType: 'VIEW_PRODUCT', targetType: 'PRODUCT',
  targetId: '', targetName: '', channel: 'MINIAPP',
  amount: '', staySeconds: '', deviceId: 'web-test-device'
})

const submitReport = async () => {
  if (!reportForm.value.behaviorType) { ElMessage.warning('请选择行为类型'); return }
  submitting.value = true
  try {
    const payload: any = {
      behaviorType: reportForm.value.behaviorType,
      channel: reportForm.value.channel,
      deviceId: reportForm.value.deviceId,
      behaviorTime: new Date().toISOString().replace('T', ' ').substring(0, 19)
    }
    if (reportForm.value.memberId) payload.memberId = Number(reportForm.value.memberId)
    if (reportForm.value.targetType) payload.targetType = reportForm.value.targetType
    if (reportForm.value.targetId) payload.targetId = Number(reportForm.value.targetId)
    if (reportForm.value.targetName) payload.targetName = reportForm.value.targetName
    if (reportForm.value.amount) payload.amount = Number(reportForm.value.amount)
    if (reportForm.value.staySeconds) payload.staySeconds = Number(reportForm.value.staySeconds)

    const res = await axios.post('/api/mall/behavior/report', payload)
    if (res.data.code === 200) {
      ElMessage.success('上报成功')
      showReportDialog.value = false
      loadLogs()
    } else {
      ElMessage.error(res.data.message || '上报失败')
    }
  } catch (e) {
    ElMessage.error('上报失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadLogs()
  loadHotProducts()
})
</script>

<style scoped>
.behavior-page { padding: 16px; }
.toolbar { display: flex; align-items: center; flex-wrap: wrap; gap: 4px; }

.pref-chart { max-width: 640px; margin-top: 8px; }
.pref-bar-row {
  display: flex; align-items: center; margin-bottom: 12px;
}
.pref-label {
  width: 100px; font-size: 13px; color: #303133;
  text-align: right; padding-right: 12px; flex-shrink: 0;
}
.pref-bar-bg {
  flex: 1; height: 22px; background: #f0f0f0; border-radius: 4px; overflow: hidden;
}
.pref-bar-fill {
  height: 100%; border-radius: 4px; transition: width 0.5s ease;
}
.pref-count {
  width: 64px; font-size: 13px; color: #606266;
  text-align: right; padding-left: 10px; flex-shrink: 0;
}
</style>
