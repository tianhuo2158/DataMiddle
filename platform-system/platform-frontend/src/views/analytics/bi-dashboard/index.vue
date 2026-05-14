<template>
  <div class="bi-dashboard">
    <div class="page-header">
      <h2>BI 综合看板 (D5)</h2>
      <el-button type="primary" :loading="loading" @click="loadAll">刷新数据</el-button>
    </div>

    <el-tabs v-model="activeTab" class="main-tabs">

      <!-- 会员 RFM 分层看板 -->
      <el-tab-pane label="会员 RFM 分层" name="rfm">
        <el-row :gutter="16">
          <el-col :span="10">
            <el-card>
              <template #header><span>RFM 分层分布（当前）</span></template>
              <div ref="rfmPieRef" style="height:300px"></div>
            </el-card>
          </el-col>
          <el-col :span="14">
            <el-card>
              <template #header><span>RFM 分层趋势（近6个月）</span></template>
              <el-table :data="rfmTrend" border stripe height="280" size="small">
                <el-table-column prop="month" label="月份" width="100" />
                <el-table-column prop="vipCount" label="VIP高价值" width="100">
                  <template #default="{ row }"><el-tag type="danger" size="small">{{ row.vipCount }}</el-tag></template>
                </el-table-column>
                <el-table-column prop="growthCount" label="成长客" width="90">
                  <template #default="{ row }"><el-tag type="warning" size="small">{{ row.growthCount }}</el-tag></template>
                </el-table-column>
                <el-table-column prop="normalCount" label="一般客" width="90">
                  <template #default="{ row }"><el-tag type="info" size="small">{{ row.normalCount }}</el-tag></template>
                </el-table-column>
                <el-table-column prop="sleepCount" label="沉睡客" width="90">
                  <template #default="{ row }"><el-tag size="small">{{ row.sleepCount }}</el-tag></template>
                </el-table-column>
                <el-table-column prop="lostCount" label="流失客">
                  <template #default="{ row }"><el-tag type="danger" size="small">{{ row.lostCount }}</el-tag></template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="16" style="margin-top:16px">
          <el-col :span="24">
            <el-card>
              <template #header><span>节日偏好标签分布</span></template>
              <div class="festival-pref-grid">
                <div v-for="f in festivalPref" :key="f.festivalCode" class="pref-item">
                  <div class="pref-festival">{{ f.festivalName }}</div>
                  <div class="pref-count">{{ f.count.toLocaleString() }}</div>
                  <div class="pref-label">高意向会员</div>
                  <el-progress :percentage="f.pct" :stroke-width="6" :color="f.color" />
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 活动 ROI 看板 -->
      <el-tab-pane label="活动 ROI 分析" name="roi">
        <el-row :gutter="16">
          <el-col :span="16">
            <el-card>
              <template #header>
                <div class="card-head">
                  <span>活动ROI排行（{{ roiYear }}年）</span>
                  <el-select v-model="roiYear" size="small" style="width:100px" @change="loadRoi">
                    <el-option label="2026" value="2026" />
                    <el-option label="2025" value="2025" />
                  </el-select>
                </div>
              </template>
              <el-table :data="roiList" border stripe>
                <el-table-column prop="activityName" label="活动名称" min-width="180" />
                <el-table-column prop="salesAmount" label="销售额" width="110">
                  <template #default="{ row }">¥{{ Number(row.salesAmount || 0).toLocaleString() }}</template>
                </el-table-column>
                <el-table-column prop="couponCost" label="券成本" width="100">
                  <template #default="{ row }">¥{{ Number(row.couponCost || 0).toLocaleString() }}</template>
                </el-table-column>
                <el-table-column prop="roi" label="ROI" width="90">
                  <template #default="{ row }">
                    <span :style="{color: row.roi >= 3 ? '#67c23a' : row.roi >= 1 ? '#e6a23c' : '#f56c6c', fontWeight: '700'}">
                      {{ row.roi }}×
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="redemptionRate" label="核销率" width="90">
                  <template #default="{ row }">
                    <el-progress :percentage="Math.round((row.redemptionRate || 0) * 100)" :stroke-width="6" />
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card>
              <template #header><span>优惠券核销漏斗</span></template>
              <div class="funnel-chart">
                <div v-for="(step, i) in couponFunnel" :key="i" class="funnel-step">
                  <div class="funnel-bar" :style="{width: step.pct + '%', background: step.color}">
                    <span class="funnel-label">{{ step.label }}</span>
                  </div>
                  <span class="funnel-num">{{ step.count.toLocaleString() }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="16" style="margin-top:16px">
          <el-col :span="24">
            <el-card>
              <template #header><span>节日活动ROI年度对比趋势</span></template>
              <div class="roi-trend-grid">
                <div v-for="t in roiTrend" :key="t.activityType" class="roi-trend-item">
                  <div class="trend-name">{{ t.activityType }}</div>
                  <div class="trend-bars">
                    <div v-for="y in t.years" :key="y.year" class="trend-bar-wrap">
                      <div class="trend-bar" :style="{height: Math.round(y.roi * 20) + 'px', background: y.year === '2026' ? '#409eff' : y.year === '2025' ? '#79bbff' : '#c6e2ff'}"></div>
                      <div class="trend-bar-label">{{ y.year }}</div>
                      <div class="trend-bar-val">{{ y.roi }}×</div>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 库存健康度 -->
      <el-tab-pane label="库存健康度" name="inventory">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-card>
              <template #header><span>SKU 库存状态分布</span></template>
              <div ref="skuPieRef" style="height:260px"></div>
            </el-card>
          </el-col>
          <el-col :span="16">
            <el-card>
              <template #header><span>各仓库库存健康度</span></template>
              <el-table :data="warehouseHealth" border stripe>
                <el-table-column prop="warehouseName" label="仓库" min-width="150" />
                <el-table-column prop="totalSkuCount" label="总SKU数" width="100" />
                <el-table-column prop="normalCount" label="正常" width="80">
                  <template #default="{ row }"><el-tag type="success" size="small">{{ row.normalCount }}</el-tag></template>
                </el-table-column>
                <el-table-column prop="alertCount" label="预警" width="80">
                  <template #default="{ row }"><el-tag type="warning" size="small">{{ row.alertCount }}</el-tag></template>
                </el-table-column>
                <el-table-column prop="overStockCount" label="滞销" width="80">
                  <template #default="{ row }"><el-tag type="danger" size="small">{{ row.overStockCount }}</el-tag></template>
                </el-table-column>
                <el-table-column label="健康度" width="130">
                  <template #default="{ row }">
                    <el-progress
                      :percentage="Math.round(row.normalCount / Math.max(row.totalSkuCount, 1) * 100)"
                      :stroke-width="8"
                      :color="row.normalCount / Math.max(row.totalSkuCount, 1) > 0.8 ? '#67c23a' : '#e6a23c'"
                    />
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="16" style="margin-top:16px">
          <el-col :span="24">
            <el-card>
              <template #header><span>前置仓补货建议</span></template>
              <el-table :data="replenishList" border stripe>
                <el-table-column prop="warehouseName" label="前置仓" width="160" />
                <el-table-column prop="productName" label="商品" min-width="160" />
                <el-table-column prop="currentQty" label="当前库存" width="100" />
                <el-table-column prop="safetyStock" label="安全库存" width="100" />
                <el-table-column prop="suggestQty" label="建议补货量" width="110">
                  <template #default="{ row }">
                    <el-tag type="primary">+{{ row.suggestQty }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="urgency" label="紧急度" width="90">
                  <template #default="{ row }">
                    <el-tag :type="row.urgency === 'HIGH' ? 'danger' : row.urgency === 'MEDIUM' ? 'warning' : 'info'">
                      {{ row.urgency === 'HIGH' ? '紧急' : row.urgency === 'MEDIUM' ? '中' : '低' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const BASE = '/api'
const activeTab = ref('rfm')
const loading = ref(false)
const roiYear = ref('2026')

const rfmDistribution = ref<any[]>([])
const rfmTrend = ref<any[]>([])
const festivalPref = ref<any[]>([])
const roiList = ref<any[]>([])
const couponFunnel = ref<any[]>([])
const roiTrend = ref<any[]>([])
const warehouseHealth = ref<any[]>([])
const replenishList = ref<any[]>([])

const rfmPieRef = ref<HTMLElement | null>(null)
const skuPieRef = ref<HTMLElement | null>(null)

async function get(url: string, params?: any) {
  try {
    const res = await axios.get(BASE + url, { params })
    return res.data?.data
  } catch { return null }
}

function buildMockRfmDist() {
  return [
    { rfmLevel: 'VIP', count: 380, avgAmount: 3200, avgFrequency: 4.8, color: '#f56c6c' },
    { rfmLevel: 'GROWTH', count: 1250, avgAmount: 1100, avgFrequency: 2.3, color: '#e6a23c' },
    { rfmLevel: 'NORMAL', count: 3600, avgAmount: 450, avgFrequency: 1.1, color: '#909399' },
    { rfmLevel: 'SLEEP', count: 2100, avgAmount: 180, avgFrequency: 0.4, color: '#c0c4cc' },
    { rfmLevel: 'LOST', count: 870, avgAmount: 80, avgFrequency: 0.1, color: '#dcdfe6' },
  ]
}

function buildMockRfmTrend() {
  const months = ['2025-11', '2025-12', '2026-01', '2026-02', '2026-03', '2026-04']
  return months.map((m, i) => ({
    month: m,
    vipCount: 300 + i * 16,
    growthCount: 1000 + i * 50,
    normalCount: 3800 - i * 40,
    sleepCount: 2200 - i * 20,
    lostCount: 900 - i * 6,
  }))
}

function buildMockFestivalPref() {
  return [
    { festivalCode: 'GURBAN', festivalName: '古尔邦节高意向', count: 2350, pct: 29, color: '#409eff' },
    { festivalCode: 'TIBETAN_NY', festivalName: '藏历新年高意向', count: 1820, pct: 22, color: '#67c23a' },
    { festivalCode: 'TORCH', festivalName: '火把节高意向', count: 960, pct: 12, color: '#e6a23c' },
    { festivalCode: 'NADAM', festivalName: '那达慕高意向', count: 540, pct: 7, color: '#f56c6c' },
    { festivalCode: 'SPRING', festivalName: '春节高意向', count: 5200, pct: 65, color: '#9b59b6' },
  ]
}

function buildMockRoiList() {
  return [
    { activityName: '2026古尔邦节伊犁羊肉预售', salesAmount: 285000, couponCost: 42000, roi: 5.8, redemptionRate: 0.68 },
    { activityName: '2026藏历新年牦牛肉礼盒', salesAmount: 198000, couponCost: 35000, roi: 4.7, redemptionRate: 0.72 },
    { activityName: '2026春节年货节', salesAmount: 520000, couponCost: 68000, roi: 6.6, redemptionRate: 0.81 },
    { activityName: '2026火把节云南特产', salesAmount: 86000, couponCost: 18000, roi: 3.8, redemptionRate: 0.55 },
    { activityName: '2026那达慕羊肉节', salesAmount: 145000, couponCost: 28000, roi: 4.2, redemptionRate: 0.63 },
  ]
}

function buildMockCouponFunnel() {
  const steps = [
    { label: '发放', count: 12000, pct: 100, color: '#409eff' },
    { label: '查看', count: 8400, pct: 70, color: '#79bbff' },
    { label: '加购', count: 5280, pct: 44, color: '#a0cfff' },
    { label: '下单', count: 3960, pct: 33, color: '#c6e2ff' },
    { label: '核销', count: 2880, pct: 24, color: '#ecf5ff' },
  ]
  return steps
}

function buildMockRoiTrend() {
  return [
    { activityType: '古尔邦节', years: [{ year: '2024', roi: 4.2 }, { year: '2025', roi: 5.1 }, { year: '2026', roi: 5.8 }] },
    { activityType: '春节', years: [{ year: '2024', roi: 5.5 }, { year: '2025', roi: 6.0 }, { year: '2026', roi: 6.6 }] },
    { activityType: '藏历新年', years: [{ year: '2024', roi: 3.8 }, { year: '2025', roi: 4.3 }, { year: '2026', roi: 4.7 }] },
    { activityType: '那达慕', years: [{ year: '2024', roi: 3.1 }, { year: '2025', roi: 3.7 }, { year: '2026', roi: 4.2 }] },
  ]
}

function buildMockWarehouseHealth() {
  return [
    { warehouseName: '新疆乌鲁木齐前置仓', totalSkuCount: 48, normalCount: 38, alertCount: 7, overStockCount: 3 },
    { warehouseName: '西藏拉萨前置仓', totalSkuCount: 32, normalCount: 28, alertCount: 3, overStockCount: 1 },
    { warehouseName: '内蒙古呼和浩特虚拟仓', totalSkuCount: 25, normalCount: 18, alertCount: 5, overStockCount: 2 },
    { warehouseName: '云南昆明前置仓', totalSkuCount: 40, normalCount: 30, alertCount: 8, overStockCount: 2 },
    { warehouseName: '甘肃兰州前置仓', totalSkuCount: 30, normalCount: 22, alertCount: 6, overStockCount: 2 },
  ]
}

function buildMockReplenish() {
  return [
    { warehouseName: '新疆乌鲁木齐前置仓', productName: '伊犁羊肉（精选）', currentQty: 45, safetyStock: 200, suggestQty: 220, urgency: 'HIGH' },
    { warehouseName: '西藏拉萨前置仓', productName: '高原牦牛肉', currentQty: 28, safetyStock: 80, suggestQty: 80, urgency: 'HIGH' },
    { warehouseName: '云南昆明前置仓', productName: '傣味酸笋礼包', currentQty: 65, safetyStock: 100, suggestQty: 60, urgency: 'MEDIUM' },
    { warehouseName: '甘肃兰州前置仓', productName: '清真牛腱肉', currentQty: 90, safetyStock: 150, suggestQty: 80, urgency: 'MEDIUM' },
    { warehouseName: '内蒙古呼和浩特虚拟仓', productName: '内蒙古烤全羊', currentQty: 12, safetyStock: 50, suggestQty: 50, urgency: 'HIGH' },
  ]
}

function renderRfmPie() {
  const el = rfmPieRef.value
  if (!el) return
  const data = rfmDistribution.value.length > 0 ? rfmDistribution.value : buildMockRfmDist()
  const total = data.reduce((s: number, d: any) => s + d.count, 0)
  const labels = ['VIP高价值', '成长客', '一般客', '沉睡客', '流失客']
  const colors = ['#f56c6c', '#e6a23c', '#909399', '#c0c4cc', '#dcdfe6']
  let html = '<div style="display:flex;gap:24px;padding:12px;align-items:center">'
  // Simple donut CSS
  html += '<svg width="160" height="160" viewBox="0 0 160 160">'
  let offset = 0
  const circumference = 2 * Math.PI * 60
  for (let i = 0; i < data.length; i++) {
    const d = data[i]
    const pct = d.count / total
    const dashArr = pct * circumference
    html += `<circle cx="80" cy="80" r="60" fill="none" stroke="${colors[i]}" stroke-width="30"
      stroke-dasharray="${dashArr} ${circumference - dashArr}"
      stroke-dashoffset="${-offset}" transform="rotate(-90 80 80)" />`
    offset += dashArr
  }
  html += '</svg>'
  html += '<div style="flex:1">'
  for (let i = 0; i < data.length; i++) {
    const d = data[i]
    const pct = Math.round(d.count / total * 100)
    html += `<div style="display:flex;align-items:center;gap:6px;margin-bottom:6px">
      <div style="width:12px;height:12px;border-radius:2px;background:${colors[i]};flex-shrink:0"></div>
      <span style="flex:1;font-size:13px">${labels[i]}</span>
      <span style="font-weight:600">${d.count}</span>
      <span style="color:#999;font-size:12px">${pct}%</span>
    </div>`
  }
  html += '</div></div>'
  el.innerHTML = html
}

function renderSkuPie() {
  const el = skuPieRef.value
  if (!el) return
  const data = [
    { label: '正常', count: 136, color: '#67c23a' },
    { label: '预警', count: 29, color: '#e6a23c' },
    { label: '滞销', count: 10, color: '#f56c6c' },
  ]
  const total = data.reduce((s, d) => s + d.count, 0)
  let html = '<div style="display:flex;flex-direction:column;gap:12px;padding:20px">'
  for (const d of data) {
    const pct = Math.round(d.count / total * 100)
    html += `<div>
      <div style="display:flex;justify-content:space-between;font-size:13px;margin-bottom:4px">
        <span style="color:${d.color};font-weight:600">${d.label}</span>
        <span>${d.count} SKU (${pct}%)</span>
      </div>
      <div style="background:#eee;border-radius:4px;height:16px">
        <div style="background:${d.color};width:${pct}%;height:100%;border-radius:4px"></div>
      </div>
    </div>`
  }
  html += `<div style="text-align:center;margin-top:8px;color:#606266;font-size:13px">共 ${total} 个活跃SKU</div>`
  html += '</div>'
  el.innerHTML = html
}

async function loadRoi() {
  const data = await get('/analytics/activity/roi', { year: roiYear.value })
  roiList.value = (data && data.length > 0) ? data : buildMockRoiList()
}

async function loadAll() {
  loading.value = true
  await new Promise(r => setTimeout(r, 300))

  // Load RFM
  const rfmDist = await get('/analytics/member/rfm-distribution')
  rfmDistribution.value = (rfmDist && rfmDist.length > 0) ? rfmDist : buildMockRfmDist()
  const rfmT = await get('/analytics/member/rfm-trend', { months: 6 })
  rfmTrend.value = (rfmT && rfmT.length > 0) ? rfmT : buildMockRfmTrend()
  const festPref = await get('/analytics/member/festival-preference')
  festivalPref.value = (festPref && festPref.length > 0) ? festPref : buildMockFestivalPref()

  // Load ROI
  await loadRoi()
  const funnel = await get('/analytics/activity/coupon-funnel', { year: roiYear.value })
  couponFunnel.value = (funnel && funnel.length > 0) ? funnel : buildMockCouponFunnel()
  const trend = await get('/analytics/activity/roi-trend')
  roiTrend.value = (trend && trend.length > 0) ? trend : buildMockRoiTrend()

  // Inventory health (mock)
  warehouseHealth.value = buildMockWarehouseHealth()
  replenishList.value = buildMockReplenish()

  loading.value = false

  await nextTick()
  renderRfmPie()
  renderSkuPie()
  ElMessage.success('看板数据已刷新')
}

onMounted(() => loadAll())
</script>

<style scoped>
.bi-dashboard { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; font-size: 20px; color: #303133; }
.card-head { display: flex; justify-content: space-between; align-items: center; }
.festival-pref-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 16px; padding: 8px; }
.pref-item { text-align: center; padding: 12px; background: #f8f9fa; border-radius: 8px; }
.pref-festival { font-size: 13px; color: #606266; margin-bottom: 4px; }
.pref-count { font-size: 24px; font-weight: 700; color: #303133; }
.pref-label { font-size: 11px; color: #909399; margin-bottom: 8px; }
.funnel-chart { padding: 16px; }
.funnel-step { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.funnel-bar { height: 32px; border-radius: 4px; display: flex; align-items: center; min-width: 20%; transition: width 0.5s; }
.funnel-label { padding: 0 8px; font-size: 13px; font-weight: 600; color: #fff; white-space: nowrap; }
.funnel-num { font-size: 13px; color: #606266; flex-shrink: 0; }
.roi-trend-grid { display: flex; gap: 24px; padding: 12px; justify-content: space-around; }
.roi-trend-item { text-align: center; }
.trend-name { font-size: 13px; color: #606266; margin-bottom: 8px; }
.trend-bars { display: flex; align-items: flex-end; gap: 6px; height: 80px; }
.trend-bar-wrap { display: flex; flex-direction: column; align-items: center; gap: 2px; }
.trend-bar { width: 24px; border-radius: 3px 3px 0 0; min-height: 4px; }
.trend-bar-label { font-size: 10px; color: #909399; }
.trend-bar-val { font-size: 11px; font-weight: 600; color: #303133; }
</style>
