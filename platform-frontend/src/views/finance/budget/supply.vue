<template>
  <div class="budget-supply">
    <div class="page-header">
      <div>
        <h2>供应链计划</h2>
        <span class="subtitle">成品率 · 原料采购价 · 物料需求 · 月度排程</span>
      </div>
      <div class="header-right">
        <el-button type="warning" size="small" @click="panelVisible = true">⚙ 调整参数</el-button>
        <router-link to="/finance/budget"><el-button plain size="small">返回总览</el-button></router-link>
      </div>
    </div>

    <el-tabs v-model="activeTab" type="border-card">

      <!-- Tab1：成品率 -->
      <el-tab-pane label="加工成品率" name="yield">
        <div class="tab-desc">数据来源：26年2月实测成品率，涵盖北疆羊、南疆羊、金羯羊、牛礼盒四条产线</div>
        <el-row :gutter="16">
          <el-col :span="6" v-for="y in yieldData" :key="y.name">
            <div class="yield-card">
              <div class="yield-title">{{ y.name }}</div>
              <div class="yield-main">
                <div class="yield-big" :style="{ color: y.color }">{{ y.rate }}</div>
                <div class="yield-label">综合成品率</div>
              </div>
              <el-divider style="margin:10px 0" />
              <div class="yield-detail">
                <div v-for="step in y.steps" :key="step.name" class="yield-step">
                  <span class="step-name">{{ step.name }}</span>
                  <div class="step-bar-bg">
                    <div class="step-bar" :style="{ width: step.pct + '%', background: y.color }"></div>
                  </div>
                  <span class="step-val">{{ step.val }}</span>
                </div>
              </div>
              <div class="yield-note">
                投入量: {{ y.input }}kg → 打包重量: {{ y.output }}kg
              </div>
            </div>
          </el-col>
        </el-row>

        <div class="card mt16">
          <div class="card-title">产线成品率趋势（2025年8月 - 2026年2月）</div>
          <el-table :data="yieldTrend" border size="small" stripe>
            <el-table-column label="产线" prop="line" width="130" />
            <el-table-column label="25年8月" prop="m8" align="center" />
            <el-table-column label="25年9月" prop="m9" align="center" />
            <el-table-column label="25年10月" prop="m10" align="center" />
            <el-table-column label="25年11月" prop="m11" align="center" />
            <el-table-column label="25年12月" prop="m12" align="center" />
            <el-table-column label="26年1月" prop="m1" align="center" />
            <el-table-column label="26年2月" prop="m2" align="center">
              <template #default="{ row }">
                <span style="font-weight:700;color:#409eff">{{ row.m2 }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- Tab2：原料采购价格 -->
      <el-tab-pane label="原料采购价格" name="price">
        <div class="tab-desc">最新采购价格（截至2026年3月），用于预算成本测算</div>
        <el-row :gutter="16">
          <el-col :span="12">
            <div class="card">
              <div class="card-title">羔羊胴体采购价（主力原料）</div>
              <el-table :data="lambPrices" border size="small" stripe>
                <el-table-column label="品名" prop="name" />
                <el-table-column label="验收重量标准" prop="std" />
                <el-table-column label="最新单价(元/kg)" prop="price" align="center">
                  <template #default="{ row }">
                    <span class="price-val" :class="{ 'price-high': row.price >= 77 }">{{ row.price }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="最后调价" prop="date" align="center" />
              </el-table>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="card">
              <div class="card-title">牛肉采购价（1009/1010牧场）</div>
              <el-table :data="beefPrices" border size="small" stripe>
                <el-table-column label="品名" prop="name" />
                <el-table-column label="1009申请价" prop="p1009" align="center">
                  <template #default="{ row }"><span class="price-val">{{ row.p1009 }}</span></template>
                </el-table-column>
                <el-table-column label="1009补贴后" prop="s1009" align="center">
                  <template #default="{ row }"><span class="price-high">{{ row.s1009 }}</span></template>
                </el-table-column>
                <el-table-column label="最后调价" prop="date" align="center" />
              </el-table>
            </div>
          </el-col>
        </el-row>

        <div class="card mt16">
          <div class="card-title">其他原料价格</div>
          <el-row :gutter="12">
            <el-col :span="4" v-for="p in otherPrices" :key="p.name">
              <div class="other-price-card">
                <div class="op-name">{{ p.name }}</div>
                <div class="op-price">{{ p.price }}</div>
                <div class="op-unit">{{ p.unit }}</div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>

      <!-- Tab3：物料需求 -->
      <el-tab-pane label="主要BOM汇总" name="bom">
        <div class="tab-desc">每个礼盒的主要物料消耗，用于包材采购计划</div>
        <div class="card">
          <div class="card-title">礼盒主要物料汇总（包辅材+调料）</div>
          <el-table :data="bomSummary" border size="small" stripe>
            <el-table-column label="礼盒名称" prop="name" width="160" />
            <el-table-column label="目标数量" align="center" width="90">
              <template #default="{ row }">
                <span style="color:#409eff;font-weight:600">{{ row.target }}</span>
              </template>
            </el-table-column>
            <el-table-column label="外包箱" prop="box" align="center" />
            <el-table-column label="内包/铝箔纸" prop="inner" align="center" />
            <el-table-column label="热缩袋" prop="shrink" align="center" />
            <el-table-column label="调料套件" prop="spice" align="center" />
            <el-table-column label="包材小计(元/件)" prop="materialCost" align="right">
              <template #default="{ row }">
                <span style="color:#e6a23c;font-weight:600">{{ row.materialCost }}</span>
              </template>
            </el-table-column>
            <el-table-column label="年度包材总成本" align="right">
              <template #default="{ row }">
                <span style="color:#f56c6c;font-weight:700">{{ row.totalMat }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- Tab4：月度排程（自动计算）-->
      <el-tab-pane label="月度供应排程" name="schedule">
        <div class="tab-desc">
          基于销售目标（{{ giftBoxTotalQty.toLocaleString() }}件）、成品率（{{ (params.yieldRates.northSheep * 100).toFixed(1) }}%）
          和安全系数（{{ params.safetyFactor }}）自动推算的月度供应排程
        </div>
        <div class="card">
          <div class="card-title">月度原料采购量建议（北疆羔羊胴体，主力产线）</div>
          <el-table :data="monthlyScheduleComputed" border size="small" stripe>
            <el-table-column label="月份" prop="month" width="75" fixed />
            <el-table-column label="礼盒销售计划(件)" prop="salePlan" align="right" />
            <el-table-column label="所需成品量(kg)" prop="finishedKg" align="right" />
            <el-table-column label="考虑成品率投料需求(kg)" prop="inputKg" align="right" />
            <el-table-column label="建议采购量(kg)" prop="buyKg" align="right">
              <template #default="{ row }"><span style="color:#409eff;font-weight:700">{{ row.buyKg }}</span></template>
            </el-table-column>
            <el-table-column label="关键节点" prop="event">
              <template #default="{ row }">
                <el-tag v-if="row.event" :type="row.eventType" size="small">{{ row.event }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div class="schedule-note">
            注：成品率取参数配置中北疆羊成品率（{{ (params.yieldRates.northSheep * 100).toFixed(1) }}%）；
            单件全羊礼盒均重约{{ params.avgKgPerBox }}kg；
            安全库存系数{{ params.safetyFactor }}（旺季消库存月份适当降低采购）；
            此表为估算，实际需结合库存基准调整。
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <BudgetParamsPanel v-model="panelVisible" />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import BudgetParamsPanel from './BudgetParamsPanel.vue'
import { params, giftBoxTotalQty, monthlyScheduleComputed } from './budgetModel'

const activeTab = ref('yield')
const panelVisible = ref(false)

// 以下数据暂时保留（成品率实测值、采购价、BOM不随参数变化）
const yieldData = [
  {
    name: '北疆羊（主力）', rate: `${(params.yieldRates.northSheep * 100).toFixed(1)}%`, color: '#409eff', input: '14,481', output: '12,760',
    steps: [
      { name: '洗羊', val: '100%', pct: 100 },
      { name: '粗分割', val: '91.5%', pct: 91.5 },
      { name: '速冻折耗', val: '99.5%', pct: 99.5 },
      { name: '精分割', val: '92.9%', pct: 92.9 },
      { name: '分称', val: '99.9%', pct: 99.9 },
      { name: '真空包装', val: '104%', pct: 100 },
    ]
  },
  {
    name: '南疆羊', rate: `${(params.yieldRates.southSheep * 100).toFixed(1)}%`, color: '#67c23a', input: '1,727', output: '1,491',
    steps: [
      { name: '洗羊', val: '100%', pct: 100 },
      { name: '粗分割', val: '95.7%', pct: 95.7 },
      { name: '精分割', val: '88.5%', pct: 88.5 },
      { name: '分称', val: '99.7%', pct: 99.7 },
      { name: '真空', val: '103.5%', pct: 100 },
    ]
  },
  {
    name: '金羯羊', rate: `${(params.yieldRates.goldenSheep * 100).toFixed(1)}%`, color: '#e6a23c', input: '2,047', output: '1,671',
    steps: [
      { name: '粗分割', val: '84.3%', pct: 84.3 },
      { name: '速冻折耗', val: '98.8%', pct: 98.8 },
      { name: '精分割', val: '87.9%', pct: 87.9 },
      { name: '分称', val: '107%', pct: 100 },
      { name: '真空', val: '104.6%', pct: 100 },
    ]
  },
  {
    name: '牛礼盒', rate: `${(params.yieldRates.beef * 100).toFixed(1)}%`, color: '#f56c6c', input: '10,275', output: '9,136',
    steps: [
      { name: '配货', val: '96.6%', pct: 96.6 },
      { name: '速冻库', val: '90.2%', pct: 90.2 },
      { name: '锯骨', val: '95.9%', pct: 95.9 },
      { name: '分称', val: '102.8%', pct: 100 },
      { name: '真空', val: '104.3%', pct: 100 },
    ]
  },
]

const yieldTrend = [
  { line: '北疆羊', m8:'88.3%', m9:'87.9%', m10:'88.5%', m11:'87.8%', m12:'88.0%', m1:'88.2%', m2:'88.1%' },
  { line: '南疆羊', m8:'85.5%', m9:'86.1%', m10:'86.8%', m11:'85.9%', m12:'86.0%', m1:'86.5%', m2:'86.3%' },
  { line: '金羯羊', m8:'80.1%', m9:'81.3%', m10:'82.0%', m11:'81.5%', m12:'81.8%', m1:'82.1%', m2:'81.6%' },
  { line: '牛礼盒', m8:'87.5%', m9:'88.0%', m10:'88.9%', m11:'88.3%', m12:'88.7%', m1:'89.1%', m2:'88.9%' },
]

const lambPrices = [
  { name: '羔羊胴体（标准）',    std: '11.5-15.5kg',  price: 77,   date: '2026-02-04' },
  { name: '羔羊胴体（非标）',    std: '—',            price: 74,   date: '2026-02-04' },
  { name: '羔羊胴体（百家牧场）',std: '10-14kg',      price: 69.6, date: '2025-08-22' },
  { name: '金羯羊胴体',          std: '/',            price: 70,   date: '2025-12-17' },
  { name: '南疆羔羊胴体',        std: '12.5-16.5kg',  price: 77,   date: '2026-02-04' },
  { name: '冰碴驹俐',            std: '10-14kg',      price: 72,   date: '2025-10-30' },
  { name: '全脂羊（北疆）',      std: '北疆',         price: 48,   date: '2024-07-24' },
  { name: '全脂羊（南疆）',      std: '南疆',         price: 51,   date: '2024-07-24' },
]

const beefPrices = [
  { name: '小牛-前腿肉', p1009: 62, s1009: '65.2', date: '2026-02-01' },
  { name: '小牛-后腿肉', p1009: 62, s1009: '65.2', date: '2026-02-01' },
  { name: '小牛-里脊',   p1009: 62, s1009: '65.2', date: '2026-02-01' },
  { name: '小牛-肋排',   p1009: 62, s1009: '65.2', date: '2026-02-01' },
  { name: '大牛尾原料',  p1009: 62, s1009: '65.2', date: '2026-02-01' },
  { name: 'WTJG生牛肉',  p1009: 50, s1009: '50',   date: '2026-01-10' },
]

const otherPrices = [
  { name: '羊心',     price: '25',    unit: '元/kg' },
  { name: '羊尾油',   price: '15',    unit: '元/kg' },
  { name: '矿盐',     price: '2',     unit: '元/kg' },
  { name: '孜然颗粒', price: '19.5',  unit: '元/kg' },
  { name: '辣子面',   price: '19',    unit: '元/kg' },
  { name: '红枣',     price: '14.8',  unit: '元/kg' },
  { name: '枸杞',     price: '57.3',  unit: '元/kg' },
  { name: '马肉',     price: '66',    unit: '元/kg' },
  { name: '芦花鸡原料',price: '95',   unit: '元/只' },
  { name: '牛油',     price: '5',     unit: '元/kg' },
  { name: '牛棒骨',   price: '8',     unit: '元/kg' },
  { name: '马肠',     price: '300',   unit: '元/根' },
]

// BOM中目标数量从skus中读取
const bomSkuMap: Record<string, string> = {
  '金羯羊-全羊': '50044',
  '追风驹俐-全羊': '50010',
  '冰碴驹俐-全羊': '50001',
  '小羯羊-全羊': '50006',
  '乳羔羊-全羊': '50007',
  '草膘牛-精选': '50054',
  '草膘牛-精品': '50009',
}

const bomSummary = [
  { name:'金羯羊-全羊',   get target() { const s = params.skus.find(x => x.code === '50044'); return s ? s.target26.toLocaleString() : '-' }, box:'1个外包', inner:'1号黑色内包', shrink:'47个', spice:'矿盐+孜然+辣子面+红枣+枸杞', materialCost:'82.4', get totalMat() { const s = params.skus.find(x => x.code === '50044'); return s ? `${(s.target26 * 82.4 / 10000).toFixed(1)}万` : '-' } },
  { name:'追风驹俐-全羊', get target() { const s = params.skus.find(x => x.code === '50010'); return s ? s.target26.toLocaleString() : '-' }, box:'1个外包', inner:'1号黑色内包', shrink:'47个', spice:'矿盐+孜然+辣子面+红枣+枸杞', materialCost:'65.8', get totalMat() { const s = params.skus.find(x => x.code === '50010'); return s ? `${(s.target26 * 65.8 / 10000).toFixed(1)}万` : '-' } },
  { name:'冰碴驹俐-全羊', get target() { const s = params.skus.find(x => x.code === '50001'); return s ? s.target26.toLocaleString() : '-' }, box:'1个外包', inner:'1号内包',     shrink:'按型', spice:'标准套件',                   materialCost:'~60',  get totalMat() { const s = params.skus.find(x => x.code === '50001'); return s ? `${(s.target26 * 60 / 10000).toFixed(0)}万` : '-' } },
  { name:'小羯羊-全羊',   get target() { const s = params.skus.find(x => x.code === '50006'); return s ? s.target26.toLocaleString() : '-' }, box:'1个外包', inner:'1号内包',     shrink:'按型', spice:'标准套件',                   materialCost:'~60',  get totalMat() { const s = params.skus.find(x => x.code === '50006'); return s ? `${(s.target26 * 60 / 10000).toFixed(0)}万` : '-' } },
  { name:'乳羔羊-全羊',   get target() { const s = params.skus.find(x => x.code === '50007'); return s ? s.target26.toLocaleString() : '-' }, box:'1个外包', inner:'2号内包',     shrink:'25个', spice:'标准套件',                   materialCost:'~45',  get totalMat() { const s = params.skus.find(x => x.code === '50007'); return s ? `${(s.target26 * 45 / 10000).toFixed(0)}万` : '-' } },
  { name:'草膘牛-精选',   get target() { const s = params.skus.find(x => x.code === '50054'); return s ? s.target26.toLocaleString() : '-' }, box:'1个外包', inner:'2号内包',     shrink:'按型', spice:'无（牛礼盒无调料）',         materialCost:'~40',  get totalMat() { const s = params.skus.find(x => x.code === '50054'); return s ? `${(s.target26 * 40 / 10000).toFixed(0)}万` : '-' } },
  { name:'草膘牛-精品',   get target() { const s = params.skus.find(x => x.code === '50009'); return s ? s.target26.toLocaleString() : '-' }, box:'1个外包', inner:'2号内包',     shrink:'按型', spice:'无',                         materialCost:'~38',  get totalMat() { const s = params.skus.find(x => x.code === '50009'); return s ? `${(s.target26 * 38 / 10000).toFixed(1)}万` : '-' } },
]
</script>

<style scoped>
.budget-supply { padding: 20px; background: #f5f7fa; min-height: 100%; }
.page-header { display:flex; justify-content:space-between; align-items:center; background:#fff; border-radius:8px; padding:16px 20px; margin-bottom:16px; box-shadow:0 2px 8px rgba(0,0,0,0.06); }
.page-header h2 { margin:0; font-size:20px; color:#1d2129; }
.subtitle { color:#86909c; font-size:13px; margin-left:10px; }
.header-right { display:flex; gap:10px; align-items:center; }
.tab-desc { font-size:12px; color:#909399; margin-bottom:12px; padding:6px 10px; background:#f5f7fa; border-radius:4px; }
.card { background:#fff; border-radius:8px; padding:16px 20px; box-shadow:0 2px 8px rgba(0,0,0,0.06); }
.card-title { font-size:14px; font-weight:600; color:#1d2129; margin-bottom:14px; border-left:3px solid #409eff; padding-left:8px; }
.mt16 { margin-top:16px; }

.yield-card { background:#fff; border:1px solid #ebeef5; border-radius:8px; padding:16px; }
.yield-title { font-size:13px; font-weight:600; color:#1d2129; margin-bottom:8px; }
.yield-main { text-align:center; padding:8px 0; }
.yield-big { font-size:36px; font-weight:700; line-height:1; }
.yield-label { font-size:12px; color:#909399; margin-top:4px; }
.yield-detail { display:flex; flex-direction:column; gap:5px; }
.yield-step { display:flex; align-items:center; gap:6px; }
.step-name { width:60px; font-size:11px; color:#606266; flex-shrink:0; text-align:right; }
.step-bar-bg { flex:1; height:10px; background:#f4f4f5; border-radius:3px; overflow:hidden; }
.step-bar { height:100%; border-radius:3px; transition:width 0.5s; }
.step-val { width:42px; font-size:11px; color:#1d2129; font-weight:600; }
.yield-note { font-size:11px; color:#909399; margin-top:8px; border-top:1px dashed #ebeef5; padding-top:6px; }

.price-val { color:#409eff; font-weight:600; }
.price-high { color:#f56c6c; font-weight:700; }

.other-price-card { background:#fafafa; border:1px solid #ebeef5; border-radius:6px; padding:10px; text-align:center; margin-bottom:12px; }
.op-name { font-size:12px; color:#606266; margin-bottom:4px; }
.op-price { font-size:18px; font-weight:700; color:#409eff; }
.op-unit { font-size:11px; color:#909399; }

.schedule-note { font-size:12px; color:#909399; margin-top:10px; padding:8px; background:#f5f7fa; border-radius:4px; }
</style>
