<template>
  <div class="budget-inventory">
    <div class="page-header">
      <div>
        <h2>库存基准（截至2026年2月底）</h2>
        <span class="subtitle">科脉+云牧联总库存 · 门店库存 · 外仓礼盒库存</span>
      </div>
      <div class="header-right">
        <el-button type="warning" size="small" @click="panelVisible = true">⚙ 调整参数</el-button>
        <router-link to="/finance/budget"><el-button plain size="small">返回总览</el-button></router-link>
      </div>
    </div>

    <!-- 库存总览KPI -->
    <el-row :gutter="14" class="kpi-row">
      <el-col :span="4">
        <div class="inv-kpi" :style="{ borderTopColor: '#409eff' }">
          <div class="inv-kpi-val" style="color:#409eff">约{{ invKpis.finishedTotal.toLocaleString() }}件</div>
          <div class="inv-kpi-label">礼盒成品库存</div>
          <div class="inv-kpi-sub">成品库+兵工园库</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="inv-kpi" :style="{ borderTopColor: '#67c23a' }">
          <div class="inv-kpi-val" style="color:#67c23a">约{{ params.outsideWarehouseQty }}件</div>
          <div class="inv-kpi-label">外仓礼盒库存</div>
          <div class="inv-kpi-sub">6个外仓合计</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="inv-kpi" :style="{ borderTopColor: '#e6a23c' }">
          <div class="inv-kpi-val" style="color:#e6a23c">约{{ params.packagingStockValue }}万元</div>
          <div class="inv-kpi-label">包辅材库存价值</div>
          <div class="inv-kpi-sub">行政库+兵工园行政库</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="inv-kpi" :style="{ borderTopColor: '#909399' }">
          <div class="inv-kpi-val" style="color:#909399">约{{ params.byproductValue }}万元</div>
          <div class="inv-kpi-label">生产废料价值</div>
          <div class="inv-kpi-sub">可作副产品销售</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="inv-kpi" :style="{ borderTopColor: '#f56c6c' }">
          <div class="inv-kpi-val" style="color:#f56c6c">近零</div>
          <div class="inv-kpi-label">原料库存</div>
          <div class="inv-kpi-sub">2月底已基本清空</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="inv-kpi" :style="{ borderTopColor: invKpis.netGapType === 'danger' ? '#f56c6c' : invKpis.netGapType === 'success' ? '#67c23a' : '#e6a23c' }">
          <div class="inv-kpi-val" :style="{ color: invKpis.netGapType === 'danger' ? '#f56c6c' : invKpis.netGapType === 'success' ? '#67c23a' : '#e6a23c' }">
            {{ invKpis.netGap }}
          </div>
          <div class="inv-kpi-label">净采购缺口</div>
          <div class="inv-kpi-sub">礼盒目标{{ giftBoxTotalQty.toLocaleString() }}件 - 现有库存</div>
        </div>
      </el-col>
    </el-row>

    <el-tabs v-model="activeTab" type="border-card" style="margin-top:16px">

      <!-- Tab1：礼盒成品库存 -->
      <el-tab-pane label="礼盒成品库存" name="finished">
        <div class="tab-desc">数据来源：成品库(1010) + 兵工园库(1049)，截至2026年2月底</div>
        <el-table :data="finishedGoodsComputed" border size="small" stripe>
          <el-table-column label="商品编码" prop="code" width="80" />
          <el-table-column label="商品名称" prop="name" width="180" />
          <el-table-column label="仓库" prop="warehouse" width="130" />
          <el-table-column label="结余数量(件)" prop="qty" align="right" width="120">
            <template #default="{ row }">
              <span :class="{ 'qty-warn': row.qty < 50, 'qty-ok': row.qty >= 200 }">{{ row.qty.toLocaleString() }}</span>
            </template>
          </el-table-column>
          <el-table-column label="成本价(元)" prop="cost" align="right" width="110">
            <template #default="{ row }"><span style="color:#909399">{{ row.cost }}</span></template>
          </el-table-column>
          <el-table-column label="库存价值(元)" align="right">
            <template #default="{ row }">
              <span style="color:#f56c6c;font-weight:700">{{ row.amount }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <div class="total-row">
          <span>成品库合计：</span>
          <span class="total-val">共 <strong>{{ invKpis.finishedTotal.toLocaleString() }} 件</strong></span>
          <span class="total-val">库存价值 <strong>约{{ invKpis.finishedValue }} 万元</strong></span>
        </div>
      </el-tab-pane>

      <!-- Tab2：外仓礼盒库存 -->
      <el-tab-pane label="外仓礼盒库存" name="warehouse">
        <div class="tab-desc">外仓：L（拉面馆）、G（光明路）、S（水磨沟）、X（熙康）、Z（中亚）、B（北站）</div>
        <el-row :gutter="14" style="margin-bottom:14px">
          <el-col :span="4" v-for="w in warehouseSummary" :key="w.code">
            <div class="warehouse-card" :style="{ borderColor: w.color }">
              <div class="wh-code">{{ w.code }}</div>
              <div class="wh-name">{{ w.name }}</div>
              <div class="wh-total" :style="{ color: w.color }">{{ w.total }}件</div>
              <div class="wh-val">{{ w.value }}</div>
            </div>
          </el-col>
        </el-row>
        <el-table :data="warehouseStock" border size="small" stripe>
          <el-table-column label="商品名称" prop="name" width="180" />
          <el-table-column label="品类" prop="category" width="100" />
          <el-table-column label="L仓" prop="L" align="center" width="65" />
          <el-table-column label="G仓" prop="G" align="center" width="65" />
          <el-table-column label="S仓" prop="S" align="center" width="65" />
          <el-table-column label="X仓" prop="X" align="center" width="65" />
          <el-table-column label="Z仓" prop="Z" align="center" width="65" />
          <el-table-column label="B仓" prop="B" align="center" width="65" />
          <el-table-column label="合计(件)" prop="total" align="right" width="90">
            <template #default="{ row }"><span style="font-weight:700;color:#409eff">{{ row.total }}</span></template>
          </el-table-column>
          <el-table-column label="成本价(元)" prop="costPrice" align="right" width="100" />
          <el-table-column label="库存金额(元)" prop="totalValue" align="right">
            <template #default="{ row }"><span style="color:#67c23a;font-weight:600">{{ row.totalValue }}</span></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- Tab3：包辅材库存 -->
      <el-tab-pane label="包辅材库存" name="packaging">
        <div class="tab-desc">数据来源：行政库(1011) + 兵工园行政库(1050)，截至2026年2月底</div>
        <el-table :data="packagingStock" border size="small" stripe :max-height="500">
          <el-table-column label="商品编码" prop="code" width="80" />
          <el-table-column label="物料名称" prop="name" width="200" />
          <el-table-column label="结余数量" prop="qty" align="right" width="110">
            <template #default="{ row }"><span style="color:#409eff;font-weight:600">{{ row.qty.toLocaleString() }}</span></template>
          </el-table-column>
          <el-table-column label="单位" prop="unit" align="center" width="60" />
          <el-table-column label="成本价(元)" prop="cost" align="right" width="110" />
          <el-table-column label="库存金额(元)" prop="amount" align="right">
            <template #default="{ row }"><span style="color:#e6a23c;font-weight:600">{{ row.amount }}</span></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- Tab4：原材料库存 -->
      <el-tab-pane label="原材料库存" name="rawmaterial">
        <div class="tab-desc">2月底原材料库存极少（春节后进入采购淡季），主要为生产废料</div>
        <el-row :gutter="14">
          <el-col :span="12">
            <div class="card">
              <div class="card-title">生产废料库存（可销售副产品）</div>
              <el-table :data="byproducts" border size="small" stripe>
                <el-table-column label="品名" prop="name" />
                <el-table-column label="数量(kg)" prop="qty" align="right" />
                <el-table-column label="成本价" prop="cost" align="right" />
                <el-table-column label="金额(元)" prop="amount" align="right">
                  <template #default="{ row }"><span style="color:#67c23a">{{ row.amount }}</span></template>
                </el-table-column>
              </el-table>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="card">
              <div class="card-title">库存预算扣减说明</div>
              <div class="deduct-note">
                <div class="dn-item" v-for="item in deductNotes" :key="item.title">
                  <div class="dn-title">{{ item.title }}</div>
                  <div class="dn-content">{{ item.content }}</div>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>

    <BudgetParamsPanel v-model="panelVisible" />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import BudgetParamsPanel from './BudgetParamsPanel.vue'
import { params, giftBoxTotalQty, inventoryKpisComputed, finishedGoodsComputed } from './budgetModel'

const activeTab = ref('finished')
const panelVisible = ref(false)

const invKpis = inventoryKpisComputed

const warehouseSummary = [
  { code:'L', name:'拉面馆仓', total:47,  value:'约3.9万', color:'#409eff' },
  { code:'G', name:'光明路仓', total:26,  value:'约1.9万', color:'#67c23a' },
  { code:'S', name:'水磨沟仓', total:57,  value:'约4.5万', color:'#e6a23c' },
  { code:'X', name:'熙康仓',   total:28,  value:'约2.0万', color:'#9c27b0' },
  { code:'Z', name:'中亚仓',   total:54,  value:'约3.9万', color:'#f56c6c' },
  { code:'B', name:'北站仓',   total:1,   value:'约0.05万',color:'#909399' },
]

const warehouseStock = [
  { name:'小羯羊全羊',        category:'羊肉礼盒', L:17, G:9,  S:11, X:8,  Z:5,  B:0, total:50,  costPrice:'823.6', totalValue:'41,180' },
  { name:'乳羔羊全羊',        category:'羊肉礼盒', L:11, G:6,  S:6,  X:0,  Z:2,  B:1, total:26,  costPrice:'495.1', totalValue:'12,873' },
  { name:'乳羔羊全羊（南疆）',category:'羊肉礼盒', L:19, G:11, S:8,  X:3,  Z:9,  B:0, total:50,  costPrice:'493.3', totalValue:'24,665' },
  { name:'草膘牛精品',        category:'牛肉礼盒', L:0,  G:0,  S:10, X:6,  Z:6,  B:0, total:22,  costPrice:'267.2', totalValue:'5,878' },
  { name:'草膘牛精选',        category:'牛肉礼盒', L:0,  G:0,  S:17, X:1,  Z:5,  B:0, total:23,  costPrice:'415.0', totalValue:'9,545' },
  { name:'新疆胡杨鸽',        category:'鸡肉礼盒', L:0,  G:0,  S:1,  X:0,  Z:0,  B:0, total:1,   costPrice:'53.4',  totalValue:'53' },
  { name:'羔羊羊寸排',        category:'羊肉礼盒', L:0,  G:0,  S:0,  X:0,  Z:5,  B:0, total:5,   costPrice:'43.6',  totalValue:'218' },
  { name:'羔羊前腿排',        category:'羊肉礼盒', L:0,  G:0,  S:0,  X:0,  Z:9,  B:0, total:9,   costPrice:'42.7',  totalValue:'384' },
  { name:'羔羊后腿排',        category:'羊肉礼盒', L:0,  G:0,  S:0,  X:0,  Z:14, B:0, total:14,  costPrice:'43.5',  totalValue:'609' },
  { name:'羔羊羊蝎子',        category:'羊肉礼盒', L:0,  G:0,  S:0,  X:0,  Z:8,  B:0, total:8,   costPrice:'44.3',  totalValue:'354' },
]

const packagingStock = [
  { code:'21001', name:'牛排保温袋',         qty:1661,  unit:'个', cost:'2.89',  amount:'4,808' },
  { code:'21002', name:'中档保温袋',          qty:3455,  unit:'个', cost:'4.78',  amount:'16,509' },
  { code:'21004', name:'羊肉纸箱小号',        qty:2690,  unit:'个', cost:'3.14',  amount:'8,441' },
  { code:'21005', name:'羊肉纸箱大号',        qty:1700,  unit:'个', cost:'3.92',  amount:'6,659' },
  { code:'21006', name:'4号淘宝箱',           qty:985,   unit:'个', cost:'1.40',  amount:'1,375' },
  { code:'21007', name:'5号淘宝箱',           qty:701,   unit:'个', cost:'1.20',  amount:'841' },
  { code:'21018', name:'手提袋-无纺布',       qty:7300,  unit:'个', cost:'0.98',  amount:'7,160' },
  { code:'21019', name:'保鲜袋375*475',       qty:15650, unit:'个', cost:'1.49',  amount:'23,300' },
  { code:'21039', name:'牛肉卷外包装袋-200g', qty:15100, unit:'个', cost:'0.32',  amount:'4,832' },
  { code:'21040', name:'羊肉卷外包装袋-200g', qty:20100, unit:'个', cost:'0.32',  amount:'6,432' },
  { code:'21052', name:'烤全羊外包（行政库）',qty:186,   unit:'个', cost:'14.89', amount:'2,770' },
  { code:'21052', name:'烤全羊外包（兵工园）',qty:600,   unit:'个', cost:'14.89', amount:'8,934' },
  { code:'21053', name:'烤全羊无纺布手提袋',  qty:729,   unit:'个', cost:'11.99', amount:'8,741' },
  { code:'21063', name:'黑贴体板240×145',     qty:10000, unit:'张', cost:'1.50',  amount:'15,000' },
  { code:'21064', name:'黑贴体板220×145',     qty:4900,  unit:'张', cost:'1.60',  amount:'7,840' },
]

const byproducts = [
  { name:'隔膜肉（成品库）',      qty:'131',    cost:'10元/kg', amount:'1,311' },
  { name:'隔膜肉（兵工园）',      qty:'1,859',  cost:'10元/kg', amount:'18,595' },
  { name:'羔羊-羊鞭（成品库）',   qty:'485',    cost:'3元/kg',  amount:'1,455' },
  { name:'羔羊-羊板筋',           qty:'310',    cost:'3元/kg',  amount:'930' },
  { name:'羔羊-脊骨（兵工园）',   qty:'18,290', cost:'3元/kg',  amount:'54,870' },
  { name:'羔羊-腿骨（兵工园）',   qty:'1,594',  cost:'3元/kg',  amount:'4,784' },
  { name:'羔羊-筋拐（兵工园）',   qty:'7,345',  cost:'3元/kg',  amount:'22,035' },
  { name:'羔羊-羊骨头（兵工园）', qty:'3,110',  cost:'3元/kg',  amount:'9,330' },
]

const deductNotes = [
  { title: '礼盒成品库存扣减', content: `年度采购计划 = 礼盒销售目标${giftBoxTotalQty.value.toLocaleString()}件 - 现有成品库存${params.finishedStock.reduce((s,r)=>s+r.qty,0)}件 - 外仓${params.outsideWarehouseQty}件 = 净缺口${inventoryKpisComputed.value.netGap}。可直接抵扣Q1销售需求，减少采购压力。` },
  { title: '外仓库存处理', content: '外仓共约220件礼盒，分布在6个前置仓，已计入可用库存。按门店备货原则，不扣减总采购计划，而是作为安全库存缓冲。' },
  { title: '原材料库存建议', content: `2月底原料近零，建议在3-4月开始分批采购。根据成品率${(params.yieldRates.northSheep*100).toFixed(1)}%，每生产1万件5kg礼盒需约57吨胴体，分3-4批次采购可降低价格波动风险。` },
  { title: '包辅材充裕度评估', content: `现有包辅材约${params.packagingStockValue}万元，按去年消耗速度可支撑约2-3个月用量。建议在礼盒旺季（8月、1月）提前2个月补货，避免缺货停产。` },
]
</script>

<style scoped>
.budget-inventory { padding: 20px; background: #f5f7fa; min-height: 100%; }
.page-header { display:flex; justify-content:space-between; align-items:center; background:#fff; border-radius:8px; padding:16px 20px; margin-bottom:16px; box-shadow:0 2px 8px rgba(0,0,0,0.06); }
.page-header h2 { margin:0; font-size:20px; color:#1d2129; }
.subtitle { color:#86909c; font-size:13px; margin-left:10px; }
.header-right { display:flex; gap:10px; align-items:center; }
.kpi-row { margin-bottom:0; }
.inv-kpi { background:#fff; border-radius:8px; padding:14px 16px; border-top:3px solid #409eff; box-shadow:0 2px 8px rgba(0,0,0,0.06); }
.inv-kpi-val { font-size:20px; font-weight:700; }
.inv-kpi-label { font-size:12px; color:#606266; margin-top:4px; }
.inv-kpi-sub { font-size:11px; color:#909399; margin-top:2px; }
.tab-desc { font-size:12px; color:#909399; margin-bottom:12px; padding:6px 10px; background:#f5f7fa; border-radius:4px; }
.card { background:#fff; border-radius:8px; padding:16px 20px; box-shadow:0 2px 8px rgba(0,0,0,0.06); }
.card-title { font-size:14px; font-weight:600; color:#1d2129; margin-bottom:14px; border-left:3px solid #409eff; padding-left:8px; }

.qty-warn { color: #f56c6c; font-weight:700; }
.qty-ok   { color: #67c23a; font-weight:600; }

.total-row {
  display: flex; gap: 24px; align-items: center; margin-top: 12px;
  padding: 10px 16px; background: #f5f7fa; border-radius: 6px; font-size: 13px; color: #606266;
}
.total-val { color: #1d2129; }
.total-val strong { color: #409eff; }

.warehouse-card { border:2px solid #ebeef5; border-radius:8px; padding:12px; text-align:center; margin-bottom:0; }
.wh-code { font-size:18px; font-weight:700; color:#1d2129; }
.wh-name { font-size:11px; color:#909399; margin:2px 0; }
.wh-total { font-size:20px; font-weight:700; }
.wh-val { font-size:12px; color:#606266; margin-top:2px; }

.deduct-note { display:flex; flex-direction:column; gap:12px; }
.dn-item { padding:10px 12px; background:#f5f7fa; border-radius:6px; border-left:3px solid #409eff; }
.dn-title { font-size:13px; font-weight:600; color:#1d2129; margin-bottom:4px; }
.dn-content { font-size:12px; color:#606266; line-height:1.6; }
</style>
