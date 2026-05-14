<template>
  <el-drawer
    v-model="visible"
    title="预算参数配置"
    direction="rtl"
    size="520px"
    :destroy-on-close="false"
  >
    <div class="params-panel">
      <el-alert
        type="info"
        :closable="false"
        title="修改参数后，所有页面数据自动重算。参数仅存储在本地，刷新页面恢复默认值。如需持久化，请点击「导出参数」保存。"
        style="margin-bottom:16px"
      />

      <el-tabs v-model="tab" type="card">
        <!-- 渠道目标 -->
        <el-tab-pane label="渠道目标" name="channel">
          <div class="section-title">线下门店目标（万元）</div>
          <el-form label-width="130px" size="small">
            <el-form-item label="克西路旗舰（KXL）">
              <el-input-number v-model="params.offlineTarget.KXL" :min="0" :step="100" style="width:160px" />
            </el-form-item>
            <el-form-item label="北京路（BJL）">
              <el-input-number v-model="params.offlineTarget.BJL" :min="0" :step="100" style="width:160px" />
            </el-form-item>
            <el-form-item label="青年路（QNL）">
              <el-input-number v-model="params.offlineTarget.QNL" :min="0" :step="100" style="width:160px" />
            </el-form-item>
            <el-form-item label="河北路（HBL）">
              <el-input-number v-model="params.offlineTarget.HBL" :min="0" :step="100" style="width:160px" />
            </el-form-item>
            <el-form-item label="南湖新店（NHL）">
              <el-input-number v-model="params.offlineTarget.NHL" :min="0" :step="100" style="width:160px" />
            </el-form-item>
          </el-form>

          <div class="section-title" style="margin-top:12px">线上渠道目标（万元）</div>
          <el-form label-width="130px" size="small">
            <el-form-item label="私域+有赞+哪哒达尔">
              <el-input-number v-model="params.onlineTarget.private" :min="0" :step="100" style="width:160px" />
            </el-form-item>
            <el-form-item label="天猫京东">
              <el-input-number v-model="params.onlineTarget.tmjd" :min="0" :step="100" style="width:160px" />
            </el-form-item>
          </el-form>

          <div class="section-title" style="margin-top:12px">非礼盒品类目标（万元）</div>
          <el-form label-width="130px" size="small">
            <el-form-item label="生鲜">
              <el-input-number v-model="params.freshTarget" :min="0" :step="100" style="width:160px" />
            </el-form-item>
            <el-form-item label="熟食+其他">
              <el-input-number v-model="params.cookedTarget" :min="0" :step="50" style="width:160px" />
            </el-form-item>
            <el-form-item label="新品">
              <el-input-number v-model="params.newTarget" :min="0" :step="50" style="width:160px" />
            </el-form-item>
          </el-form>

          <div class="summary-box">
            <div class="sum-item">
              <span class="sum-label">线下合计</span>
              <span class="sum-val blue">{{ offlineTotal.toLocaleString() }} 万元</span>
            </div>
            <div class="sum-item">
              <span class="sum-label">线上合计</span>
              <span class="sum-val green">{{ onlineTotal.toLocaleString() }} 万元</span>
            </div>
            <div class="sum-item">
              <span class="sum-label">年度总目标</span>
              <span class="sum-val red">{{ grandTotal.toLocaleString() }} 万元</span>
            </div>
          </div>
        </el-tab-pane>

        <!-- SKU目标 -->
        <el-tab-pane label="SKU目标" name="sku">
          <div class="section-title">礼盒SKU任务量与售价</div>
          <el-table :data="params.skus" size="small" border max-height="500">
            <el-table-column label="编码" prop="code" width="65" />
            <el-table-column label="名称" prop="name" min-width="140" />
            <el-table-column label="26年任务量" width="110" align="center">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.target26"
                  :min="0"
                  :step="500"
                  size="small"
                  style="width:100px"
                  controls-position="right"
                />
              </template>
            </el-table-column>
            <el-table-column label="销售单价" width="110" align="center">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.price26"
                  :min="0"
                  :step="10"
                  size="small"
                  style="width:100px"
                  controls-position="right"
                />
              </template>
            </el-table-column>
            <el-table-column label="成本价" width="110" align="center">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.costPrice"
                  :min="0"
                  :step="10"
                  size="small"
                  style="width:100px"
                  controls-position="right"
                />
              </template>
            </el-table-column>
          </el-table>
          <div class="summary-box">
            <div class="sum-item">
              <span class="sum-label">礼盒总目标</span>
              <span class="sum-val blue">{{ giftBoxTotal.toFixed(0) }} 万元</span>
            </div>
            <div class="sum-item">
              <span class="sum-label">任务总量</span>
              <span class="sum-val green">{{ giftBoxQty.toLocaleString() }} 件</span>
            </div>
            <div class="sum-item">
              <span class="sum-label">加权毛利率</span>
              <span class="sum-val" :class="grossRateClass">{{ weightedGross.toFixed(1) }}%</span>
            </div>
          </div>
        </el-tab-pane>

        <!-- 供应链参数 -->
        <el-tab-pane label="供应链" name="supply">
          <div class="section-title">成品率参数</div>
          <el-form label-width="130px" size="small">
            <el-form-item label="北疆羊成品率(%)">
              <el-input-number v-model="northSheepPct" :min="50" :max="100" :step="0.1" :precision="1" style="width:160px" />
            </el-form-item>
            <el-form-item label="南疆羊成品率(%)">
              <el-input-number v-model="southSheepPct" :min="50" :max="100" :step="0.1" :precision="1" style="width:160px" />
            </el-form-item>
            <el-form-item label="金羯羊成品率(%)">
              <el-input-number v-model="goldenSheepPct" :min="50" :max="100" :step="0.1" :precision="1" style="width:160px" />
            </el-form-item>
            <el-form-item label="牛礼盒成品率(%)">
              <el-input-number v-model="beefPct" :min="50" :max="100" :step="0.1" :precision="1" style="width:160px" />
            </el-form-item>
          </el-form>

          <div class="section-title" style="margin-top:12px">采购与排程参数</div>
          <el-form label-width="130px" size="small">
            <el-form-item label="每件礼盒均重(kg)">
              <el-input-number v-model="params.avgKgPerBox" :min="1" :max="20" :step="0.5" :precision="1" style="width:160px" />
            </el-form-item>
            <el-form-item label="安全库存系数">
              <el-input-number v-model="params.safetyFactor" :min="1" :max="2" :step="0.01" :precision="2" style="width:160px" />
              <span class="form-tip">例如1.08表示多备8%的库存</span>
            </el-form-item>
          </el-form>

          <div class="section-title" style="margin-top:12px">月度权重系数（礼盒销售分布）</div>
          <div class="month-weight-grid">
            <div v-for="(month, i) in params.fiscalMonths" :key="month" class="mw-item">
              <div class="mw-label">{{ month }}</div>
              <el-input-number
                v-model="params.giftBoxMonthWeights[i]"
                :min="0"
                :max="1"
                :step="0.005"
                :precision="3"
                size="small"
                style="width:88px"
                controls-position="right"
              />
              <div class="mw-pct">{{ (params.giftBoxMonthWeights[i] * 100).toFixed(1) }}%</div>
            </div>
          </div>
          <div class="weight-sum" :class="{ 'sum-ok': Math.abs(weightSum - 1) < 0.001, 'sum-err': Math.abs(weightSum - 1) >= 0.001 }">
            合计：{{ (weightSum * 100).toFixed(1) }}%
            <span v-if="Math.abs(weightSum - 1) >= 0.001" class="warn-tip">⚠ 权重之和应为100%</span>
          </div>
        </el-tab-pane>
      </el-tabs>

      <div class="panel-footer">
        <el-button @click="resetToDefault" plain size="small">恢复默认值</el-button>
        <el-button @click="exportParams" type="primary" plain size="small">导出参数(JSON)</el-button>
        <el-button type="primary" size="small" @click="visible = false">完成</el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { params, offlineTotalWan, onlineTotalWan, grandTotalWan, giftBoxTotalWan, giftBoxTotalQty, weightedGrossRate } from './budgetModel'

const visible = defineModel<boolean>({ default: false })
const tab = ref('channel')

// 便于模板显示
const offlineTotal = offlineTotalWan
const onlineTotal = onlineTotalWan
const grandTotal = grandTotalWan
const giftBoxTotal = giftBoxTotalWan
const giftBoxQty = giftBoxTotalQty
const weightedGross = weightedGrossRate

// 成品率转换（%显示）
const northSheepPct = computed({
  get: () => Math.round(params.yieldRates.northSheep * 1000) / 10,
  set: (v: number) => { params.yieldRates.northSheep = v / 100 }
})
const southSheepPct = computed({
  get: () => Math.round(params.yieldRates.southSheep * 1000) / 10,
  set: (v: number) => { params.yieldRates.southSheep = v / 100 }
})
const goldenSheepPct = computed({
  get: () => Math.round(params.yieldRates.goldenSheep * 1000) / 10,
  set: (v: number) => { params.yieldRates.goldenSheep = v / 100 }
})
const beefPct = computed({
  get: () => Math.round(params.yieldRates.beef * 1000) / 10,
  set: (v: number) => { params.yieldRates.beef = v / 100 }
})

const grossRateClass = computed(() => {
  const v = weightedGross.value
  if (v >= 55) return 'green'
  if (v >= 45) return 'blue'
  return 'red'
})

const weightSum = computed(() =>
  params.giftBoxMonthWeights.reduce((s, w) => s + w, 0)
)

function resetToDefault() {
  // 恢复渠道目标
  Object.assign(params.offlineTarget, { KXL:3000, BJL:2380, QNL:1820, HBL:1320, NHL:600 })
  Object.assign(params.onlineTarget, { private:3560, tmjd:1750 })
  params.freshTarget = 2860; params.cookedTarget = 825; params.newTarget = 550
  // 恢复成品率
  Object.assign(params.yieldRates, { northSheep:0.881, southSheep:0.863, goldenSheep:0.816, beef:0.889 })
  params.avgKgPerBox = 6; params.safetyFactor = 1.08
  // 恢复SKU
  const defaults = [
    { code:'50044', target26:500,   price26:3888, costPrice:893 },
    { code:'50010', target26:1000,  price26:2988, costPrice:742 },
    { code:'50001', target26:10000, price26:1700, costPrice:731 },
    { code:'50006', target26:8500,  price26:1790, costPrice:775 },
    { code:'50045', target26:12000, price26:1390, costPrice:500 },
    { code:'50007', target26:20000, price26:1190, costPrice:463 },
    { code:'50002', target26:1500,  price26:1388, costPrice:451 },
    { code:'50052', target26:1000,  price26:1899, costPrice:459 },
    { code:'50004', target26:1500,  price26:899,  costPrice:467 },
    { code:'50022', target26:1000,  price26:899,  costPrice:311 },
    { code:'50023', target26:2000,  price26:980,  costPrice:303 },
    { code:'50003', target26:2000,  price26:799,  costPrice:284 },
    { code:'50005', target26:4000,  price26:699,  costPrice:299 },
    { code:'50008', target26:3000,  price26:599,  costPrice:299 },
    { code:'50054', target26:6000,  price26:899,  costPrice:408 },
    { code:'50009', target26:6000,  price26:599,  costPrice:263 },
  ]
  defaults.forEach(d => {
    const sku = params.skus.find(s => s.code === d.code)
    if (sku) { sku.target26 = d.target26; sku.price26 = d.price26; sku.costPrice = d.costPrice }
  })
  // 恢复月度权重（2026春节=2月17日，旺季从2月2日起，2月高于1月，按财务总监30/70分配）
  const dw = [0.040,0.093,0.050,0.045,0.062,0.087,0.077,0.062,0.068,0.142,0.127,0.092]
  dw.forEach((w, i) => { params.giftBoxMonthWeights[i] = w })
  ElMessage.success('已恢复默认值')
}

function exportParams() {
  const json = JSON.stringify({
    offlineTarget: params.offlineTarget,
    onlineTarget: params.onlineTarget,
    freshTarget: params.freshTarget,
    cookedTarget: params.cookedTarget,
    newTarget: params.newTarget,
    yieldRates: params.yieldRates,
    avgKgPerBox: params.avgKgPerBox,
    safetyFactor: params.safetyFactor,
    skus: params.skus.map(s => ({ code: s.code, target26: s.target26, price26: s.price26, costPrice: s.costPrice })),
    giftBoxMonthWeights: params.giftBoxMonthWeights,
  }, null, 2)
  const blob = new Blob([json], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `budget-params-${new Date().toISOString().slice(0,10)}.json`
  a.click(); URL.revokeObjectURL(url)
  ElMessage.success('参数已导出')
}
</script>

<style scoped>
.params-panel { padding: 4px 0 80px; }
.section-title {
  font-size: 13px; font-weight: 600; color: #1d2129;
  margin-bottom: 10px; border-left: 3px solid #409eff; padding-left: 8px;
}
.summary-box {
  display: flex; gap: 16px; flex-wrap: wrap;
  background: #f5f7fa; border-radius: 6px; padding: 10px 14px; margin-top: 14px;
}
.sum-item { display: flex; flex-direction: column; align-items: center; min-width: 90px; }
.sum-label { font-size: 11px; color: #909399; margin-bottom: 2px; }
.sum-val { font-size: 16px; font-weight: 700; }
.blue { color: #409eff; } .green { color: #67c23a; } .red { color: #f56c6c; }

.month-weight-grid {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; margin-top: 8px;
}
.mw-item { display: flex; flex-direction: column; align-items: center; gap: 3px; }
.mw-label { font-size: 12px; color: #606266; font-weight: 600; }
.mw-pct { font-size: 11px; color: #909399; }

.weight-sum {
  margin-top: 10px; padding: 6px 10px; border-radius: 4px;
  font-size: 13px; font-weight: 600;
}
.sum-ok { background: #f0f9eb; color: #67c23a; }
.sum-err { background: #fef0f0; color: #f56c6c; }
.warn-tip { margin-left: 8px; font-weight: 400; font-size: 12px; }

.form-tip { font-size: 11px; color: #909399; margin-left: 8px; }

.panel-footer {
  position: fixed; bottom: 0; right: 0; width: 520px;
  background: #fff; border-top: 1px solid #ebeef5;
  padding: 12px 20px; display: flex; gap: 10px; justify-content: flex-end;
  z-index: 10;
}
</style>
