<template>
  <div class="sales-page">
    <!-- ═══════ 页头 ═══════ -->
    <div class="page-header">
      <div class="header-left">
        <h2>2026 销售预算明细</h2>
        <span class="subtitle">SKU × 渠道 × 月 穿透矩阵 | 礼盒 / 生鲜 / 熟食新品 全维度</span>
      </div>
      <div class="header-right">
        <el-tag type="success" size="large" effect="dark">全年合计 {{ fmt(totalRevenue) }}</el-tag>
        <el-tag type="primary" size="large">礼盒 {{ fmt(giftRevenue) }}</el-tag>
        <el-tag type="warning" size="large">生鲜 {{ fmt(freshRevenue) }}</el-tag>
        <router-link to="/finance/budget">
          <el-button size="small">← 返回总览</el-button>
        </router-link>
        <router-link to="/finance/budget/supply">
          <el-button type="warning" size="small">供应链计划 →</el-button>
        </router-link>
      </div>
    </div>

    <!-- ═══════ TAB 切换 ═══════ -->
    <el-tabs v-model="activeTab" class="main-tabs">

      <!-- ════ TAB1：礼盒 SKU × 渠道 矩阵 ════ -->
      <el-tab-pane label="礼盒 SKU × 渠道" name="gift">
        <div class="card">
          <div class="card-title">
            礼盒16款 × 7渠道 交叉矩阵
            <span class="card-subtitle">各格 = 该SKU在该渠道的年度销售额（万元）；行合计 = 全渠道总额；列合计 = 该渠道礼盒总额</span>
            <el-radio-group v-model="giftViewMode" size="small" style="margin-left:auto">
              <el-radio-button value="amount">金额（万）</el-radio-button>
              <el-radio-button value="qty">数量（件）</el-radio-button>
              <el-radio-button value="pct">渠道占比%</el-radio-button>
            </el-radio-group>
          </div>

          <!-- 子分类筛选 -->
          <div class="filter-bar">
            <el-radio-group v-model="skuFilter" size="small">
              <el-radio-button value="all">全部</el-radio-button>
              <el-radio-button value="fullSheep">全羊系列</el-radio-button>
              <el-radio-button value="selected">精选系列</el-radio-button>
              <el-radio-button value="premium">精品系列</el-radio-button>
              <el-radio-button value="beef">牛肉系列</el-radio-button>
            </el-radio-group>
            <span class="filter-hint">筛选显示的SKU分类</span>
          </div>

          <div class="sku-cross-wrap">
            <table class="sku-cross-table">
              <thead>
                <tr>
                  <th class="col-sku">SKU</th>
                  <th class="col-name">品名</th>
                  <th class="col-price">单价</th>
                  <th class="col-target">年任务</th>
                  <th v-for="ch in channels" :key="ch.code" :class="ch.group === 'online' ? 'col-online' : 'col-offline'">
                    {{ ch.shortName }}
                  </th>
                  <th class="col-total">合计</th>
                  <th class="col-yoy">YoY</th>
                </tr>
              </thead>
              <tbody>
                <template v-for="(cat, catIdx) in skuCategories" :key="cat.key">
                  <tr v-if="skuFilter === 'all' || skuFilter === cat.key" class="cat-header-row">
                    <td :colspan="5 + channels.length" class="cat-label">
                      {{ cat.label }}
                      <span class="cat-subtotal">{{ fmt(catSubtotal(cat.key)) }}</span>
                    </td>
                  </tr>
                  <template v-if="skuFilter === 'all' || skuFilter === cat.key">
                    <tr v-for="(sku, si) in filteredSkus(cat.key)" :key="sku.code"
                        :class="si % 2 === 0 ? 'tr-even' : 'tr-odd'">
                      <td class="col-sku"><span class="sku-code">{{ sku.code }}</span></td>
                      <td class="col-name">
                        <div class="sku-name">{{ sku.name }}</div>
                        <div class="sku-meta">成本 {{ sku.costPrice }} | {{ sku.weight }}kg</div>
                      </td>
                      <td class="col-price">¥{{ sku.price2026 }}</td>
                      <td class="col-target">{{ sku.target2026.toLocaleString() }}</td>
                      <!-- 各渠道分配 -->
                      <td v-for="ch in channels" :key="ch.code"
                          :class="['cell-channel', ch.group === 'online' ? 'online-bg' : '']">
                        <div v-if="giftViewMode === 'amount'">
                          {{ fmtW(getSkuChannelAmt(sku, ch.code)) }}
                        </div>
                        <div v-else-if="giftViewMode === 'qty'">
                          {{ getSkuChannelQty(sku, ch.code) }}
                        </div>
                        <div v-else>
                          {{ pct(getSkuChannelAmt(sku, ch.code), getSkuTotal(sku)) }}
                        </div>
                      </td>
                      <td class="col-total"><strong>{{ fmt(getSkuTotal(sku)) }}</strong></td>
                      <td class="col-yoy">
                        <span :class="getYoy(sku) >= 0 ? 'yoy-up' : 'yoy-dn'">
                          {{ getYoy(sku) >= 0 ? '+' : '' }}{{ getYoy(sku).toFixed(1) }}%
                        </span>
                      </td>
                    </tr>
                  </template>
                </template>
                <!-- 汇总行 -->
                <tr class="tr-total">
                  <td colspan="4" class="td-total-label">礼盒合计</td>
                  <td v-for="ch in channels" :key="ch.code" class="td-total-cell">
                    <strong>{{ fmtW(getChannelGiftTotal(ch.code)) }}</strong>
                  </td>
                  <td class="td-total-cell"><strong>{{ fmt(giftRevenue) }}</strong></td>
                  <td></td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="cross-hint">
            各渠道礼盒金额 = 渠道总目标 × 该渠道礼盒占比（来自总览页交叉矩阵）× SKU结构系数
          </div>
        </div>
      </el-tab-pane>

      <!-- ════ TAB2：礼盒 × 月度 穿透 ════ -->
      <el-tab-pane label="礼盒 × 月度节奏" name="giftMonth">
        <div class="card">
          <div class="card-title">
            礼盒 SKU × 月度 销售节奏
            <span class="card-subtitle">基于月度占比 × SKU渠道季节系数 推算每款SKU每月目标额</span>
          </div>
          <div class="sku-month-wrap">
            <table class="sku-cross-table">
              <thead>
                <tr>
                  <th class="col-name" style="min-width:150px">SKU品名</th>
                  <th class="col-price">单价</th>
                  <th v-for="m in fiscalMonths" :key="m.month"
                      :class="['col-month', isHolidayMonth(m.month) ? 'month-holiday-hd' : '']">
                    {{ m.label }}
                    <div class="month-holiday-tag" v-if="getHolidayName(m.month)">{{ getHolidayName(m.month) }}</div>
                  </th>
                  <th class="col-total">合计</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(sku, si) in skuList" :key="sku.code"
                    :class="si % 2 === 0 ? 'tr-even' : 'tr-odd'">
                  <td>
                    <div class="sku-name">{{ sku.name }}</div>
                    <div class="sku-meta">{{ sku.code }}</div>
                  </td>
                  <td class="col-price">¥{{ sku.price2026 }}</td>
                  <td v-for="m in fiscalMonths" :key="m.month"
                      :class="['cell-month', isHolidayMonth(m.month) ? 'holiday-cell' : '']">
                    {{ fmtW(getSkuMonthAmt(sku, m.month)) }}
                  </td>
                  <td class="col-total"><strong>{{ fmt(getSkuTotal(sku)) }}</strong></td>
                </tr>
                <!-- 汇总 -->
                <tr class="tr-total">
                  <td colspan="2" class="td-total-label">礼盒月度合计</td>
                  <td v-for="m in fiscalMonths" :key="m.month" class="td-total-cell">
                    <strong>{{ fmtW(getMonthGiftTotal(m.month)) }}</strong>
                  </td>
                  <td class="td-total-cell"><strong>{{ fmt(giftRevenue) }}</strong></td>
                </tr>
                <!-- 占比行 -->
                <tr class="tr-pct">
                  <td colspan="2" class="td-total-label" style="color:#64748b">月占礼盒%</td>
                  <td v-for="m in fiscalMonths" :key="m.month" class="td-pct-row">
                    {{ pct(getMonthGiftTotal(m.month), giftRevenue) }}
                  </td>
                  <td>100%</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </el-tab-pane>

      <!-- ════ TAB3：生鲜 SKU ════ -->
      <el-tab-pane label="生鲜 SKU" name="fresh">
        <div class="card">
          <div class="card-title">
            生鲜 SKU 年度目标分解
            <span class="card-subtitle">冷鲜（羊肉+牛肉）2290万 + 果蔬/水果300万 + 鸡蛋/禽270万 | 生鲜合计目标 2860万</span>
          </div>
          <table class="sku-cross-table">
            <thead>
              <tr>
                <th>商品编码</th>
                <th>品名</th>
                <th>子分组</th>
                <th>品类</th>
                <th>单位</th>
                <th>均价</th>
                <th>年度目标额</th>
                <th>占生鲜%</th>
                <th v-for="ch in offlineChannels" :key="ch.code">{{ ch.shortName }}</th>
                <th>月度高峰</th>
              </tr>
            </thead>
            <tbody>
              <template v-for="(grp, gi) in freshGroups" :key="gi">
                <tr class="cat-header-row">
                  <td :colspan="9 + offlineChannels.length" class="cat-label">
                    {{ grp.label }}
                    <span class="cat-subtotal">{{ fmt(grp.items.reduce((s,i) => s+i.annualTarget, 0)) }}</span>
                  </td>
                </tr>
                <tr v-for="(item, ii) in grp.items" :key="item.code"
                    :class="ii % 2 === 0 ? 'tr-even' : 'tr-odd'">
                  <td><span class="sku-code">{{ item.code }}</span></td>
                  <td class="sku-name">{{ item.name }}</td>
                  <td><span class="sub-group-tag">{{ item.subGroup }}</span></td>
                  <td>{{ categoryLabel(item.category) }}</td>
                  <td>{{ item.unit }}</td>
                  <td>¥{{ item.avgPrice }}</td>
                  <td class="td-amount"><strong>{{ fmt(item.annualTarget) }}</strong></td>
                  <td class="td-pct-sm">{{ pct(item.annualTarget, freshRevenue) }}</td>
                  <td v-for="ch in offlineChannels" :key="ch.code" class="cell-channel">
                    {{ fmtW(item.annualTarget * getFreshChannelRatio(ch.code)) }}
                  </td>
                  <td class="peak-cell">{{ getFreshPeak(item.category) }}</td>
                </tr>
              </template>
              <tr class="tr-total">
                <td colspan="6" class="td-total-label">生鲜合计</td>
                <td class="td-total-cell"><strong>{{ fmt(freshRevenue) }}</strong></td>
                <td class="td-total-cell">100%</td>
                <td v-for="ch in offlineChannels" :key="ch.code" class="td-total-cell">
                  {{ fmtW(freshRevenue * getFreshChannelRatio(ch.code)) }}
                </td>
                <td></td>
              </tr>
            </tbody>
          </table>
        </div>
      </el-tab-pane>

      <!-- ════ TAB4：熟食+新品 SKU ════ -->
      <el-tab-pane label="熟食+新品" name="cooked">
        <div class="card">
          <div class="card-title">
            熟食 + 新品 SKU 年度目标
            <span class="card-subtitle">熟食/加工品目标825万 | 新品目标550万</span>
          </div>
          <table class="sku-cross-table">
            <thead>
              <tr>
                <th>商品编码</th>
                <th>品名</th>
                <th>品类</th>
                <th>售价</th>
                <th>年度目标额</th>
                <th>占品类%</th>
                <th>主要渠道</th>
                <th>月度节奏</th>
              </tr>
            </thead>
            <tbody>
              <template v-for="grp in comboGroups" :key="grp.key">
                <tr class="cat-header-row">
                  <td colspan="8" class="cat-label">
                    {{ grp.label }}
                    <span class="cat-subtotal">{{ fmt(grp.items.reduce((s,i) => s+i.annualTarget, 0)) }}</span>
                  </td>
                </tr>
                <tr v-for="(item, ii) in grp.items" :key="item.code"
                    :class="ii % 2 === 0 ? 'tr-even' : 'tr-odd'">
                  <td><span class="sku-code">{{ item.code }}</span></td>
                  <td class="sku-name">{{ item.name }}</td>
                  <td>
                    <el-tag :type="item.category === 'newProduct' ? 'success' : 'info'" size="small">
                      {{ item.category === 'newProduct' ? '新品' : '熟食' }}
                    </el-tag>
                  </td>
                  <td>{{ item.price > 0 ? '¥' + item.price : '待定' }}</td>
                  <td class="td-amount"><strong>{{ fmt(item.annualTarget) }}</strong></td>
                  <td class="td-pct-sm">
                    {{ pct(item.annualTarget,
                       item.category === 'newProduct' ? comboNewTotal : comboCookedTotal) }}
                  </td>
                  <td>{{ getComboPrimaryChannel(item.category) }}</td>
                  <td class="peak-cell">{{ getComboPeak(item.category) }}</td>
                </tr>
              </template>
            </tbody>
          </table>
        </div>
      </el-tab-pane>

      <!-- ════ TAB5：全渠道 × 月度 汇总 ════ -->
      <el-tab-pane label="渠道 × 月度 汇总" name="channelMonth">
        <div class="card">
          <div class="card-title">
            7渠道 × 12月 全年销售目标矩阵
            <span class="card-subtitle">基于渠道总目标 + 渠道月度系数 推算；可作为月度经营目标分解基础</span>
          </div>
          <div class="channel-month-wrap">
            <table class="sku-cross-table">
              <thead>
                <tr>
                  <th class="col-channel">渠道</th>
                  <th class="col-group">属性</th>
                  <th v-for="m in fiscalMonths" :key="m.month"
                      :class="['col-month', isHolidayMonth(m.month) ? 'month-holiday-hd' : '']">
                    {{ m.label }}
                    <div class="month-holiday-tag" v-if="getHolidayName(m.month)">{{ getHolidayName(m.month) }}</div>
                  </th>
                  <th class="col-total">全年</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(ch, ci) in channels" :key="ch.code"
                    :class="ci % 2 === 0 ? 'tr-even' : 'tr-odd'">
                  <td>
                    <span class="ch-badge" :class="ch.group">{{ ch.code }}</span>
                    {{ ch.shortName }}
                  </td>
                  <td>
                    <el-tag :type="ch.group === 'online' ? 'warning' : 'primary'" size="small">
                      {{ ch.group === 'online' ? '线上' : '线下' }}
                    </el-tag>
                  </td>
                  <td v-for="m in fiscalMonths" :key="m.month"
                      :class="['cell-month', isHolidayMonth(m.month) ? 'holiday-cell' : '']">
                    {{ fmtW(getChannelMonthAmt(ch.code, m.month, ch.target)) }}
                  </td>
                  <td class="col-total"><strong>{{ fmt(ch.target) }}</strong></td>
                </tr>
                <tr class="tr-total">
                  <td colspan="2" class="td-total-label">全渠道合计</td>
                  <td v-for="m in fiscalMonths" :key="m.month" class="td-total-cell">
                    <strong>{{ fmtW(getMonthAllChannelTotal(m.month)) }}</strong>
                  </td>
                  <td class="td-total-cell"><strong>{{ fmt(channelGrandTotal) }}</strong></td>
                </tr>
                <tr class="tr-pct">
                  <td colspan="2" class="td-total-label" style="color:#64748b">月占全年%</td>
                  <td v-for="m in fiscalMonths" :key="m.month" class="td-pct-row">
                    {{ pct(getMonthAllChannelTotal(m.month), channelGrandTotal) }}
                  </td>
                  <td>100%</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </el-tab-pane>

      <!-- ════ TAB6：2026全年销售流水 ════ -->
      <el-tab-pane label="2026全年销售流水" name="salesFlow">
        <div class="card">
          <div class="card-title">
            2026年全年销售流水预测明细（财务口径）
            <span class="card-subtitle">已剔除储值卡+各类运费1,692万（不计入销售收入）；含新品550万；1-3月实际 / 4-12月加权预测（2024×40%＋2025×60%），共 {{ sfAllRows.length }} 条记录，合计 {{ fmtWan(sfKpi.grand) }}</span>
          </div>

          <!-- KPI 汇总卡片 -->
          <div class="sf-kpi-row">
            <div class="sf-kpi-card">
              <div class="sf-kpi-label">全年预测总额</div>
              <div class="sf-kpi-value">{{ fmtWan(sfKpi.grand) }}</div>
            </div>
            <div class="sf-kpi-card sf-kpi-actual">
              <div class="sf-kpi-label">1-3月实际</div>
              <div class="sf-kpi-value">{{ fmtWan(sfKpi.actual) }}</div>
            </div>
            <div class="sf-kpi-card sf-kpi-forecast">
              <div class="sf-kpi-label">4-12月预测</div>
              <div class="sf-kpi-value">{{ fmtWan(sfKpi.forecast) }}</div>
            </div>
            <div class="sf-kpi-card">
              <div class="sf-kpi-label">筛选后小计</div>
              <div class="sf-kpi-value" style="color:#7c3aed">{{ fmtWan(sfFilteredTotal) }}</div>
            </div>
          </div>

          <!-- 筛选栏 -->
          <div class="sf-filter-bar">
            <label class="sf-filter-label">月份</label>
            <el-select v-model="sfFilterMonth" placeholder="全部月份" clearable size="small" style="width:110px">
              <el-option v-for="m in 12" :key="m" :label="m + '月'" :value="m" />
            </el-select>

            <label class="sf-filter-label">渠道</label>
            <el-select v-model="sfFilterChannel" placeholder="全部渠道" clearable size="small" style="width:120px">
              <el-option v-for="ch in sfChannelOptions" :key="ch" :label="ch" :value="ch" />
            </el-select>

            <label class="sf-filter-label">品类</label>
            <el-select v-model="sfFilterCategory" placeholder="全部品类" clearable size="small" style="width:130px">
              <el-option v-for="cat in sfCategoryOptions" :key="cat" :label="cat" :value="cat" />
            </el-select>

            <label class="sf-filter-label">商品名称</label>
            <el-input v-model="sfSearchName" placeholder="搜索商品名称/编码" clearable size="small" style="width:180px" />

            <el-radio-group v-model="sfFilterActual" size="small" style="margin-left:8px">
              <el-radio-button value="">全部</el-radio-button>
              <el-radio-button value="actual">实际</el-radio-button>
              <el-radio-button value="forecast">预测</el-radio-button>
            </el-radio-group>

            <span class="sf-result-count">共 {{ sfFiltered.length }} 条</span>

            <el-button
              type="success"
              size="small"
              :icon="Download"
              :loading="sfExporting"
              style="margin-left:auto"
              @click="exportSalesFlow"
            >导出电子表格</el-button>
          </div>

          <!-- 明细流水表 -->
          <div class="sf-table-wrap">
            <table class="sf-table">
              <thead>
                <tr>
                  <th class="sf-col-month">月份</th>
                  <th class="sf-col-channel">渠道</th>
                  <th class="sf-col-sku">商品编码</th>
                  <th class="sf-col-name">商品名称</th>
                  <th class="sf-col-cat">销售分类</th>
                  <th class="sf-col-qty">数量</th>
                  <th class="sf-col-amt">金额（元）</th>
                  <th class="sf-col-tag">类型</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(row, ri) in sfPagedRows" :key="ri"
                    :class="[row.isActual ? 'sf-row-actual' : 'sf-row-forecast', ri % 2 === 0 ? 'tr-even' : 'tr-odd']">
                  <td class="sf-col-month">{{ row.month }}月</td>
                  <td class="sf-col-channel">{{ row.channel }}</td>
                  <td class="sf-col-sku">{{ row.sku }}</td>
                  <td class="sf-col-name">{{ row.name }}</td>
                  <td class="sf-col-cat">
                    <span class="sf-cat-tag" :style="sfCatColor(row.category)">{{ row.category }}</span>
                  </td>
                  <td class="sf-col-qty">{{ row.qty.toFixed(1) }}</td>
                  <td class="sf-col-amt">{{ row.amount.toLocaleString('zh-CN', {minimumFractionDigits:2, maximumFractionDigits:2}) }}</td>
                  <td class="sf-col-tag">
                    <span :class="row.isActual ? 'sf-badge sf-badge-actual' : 'sf-badge sf-badge-forecast'">
                      {{ row.isActual ? '实际' : '预测' }}
                    </span>
                  </td>
                </tr>
                <tr v-if="sfPagedRows.length === 0">
                  <td colspan="8" style="text-align:center;color:#94a3b8;padding:24px">暂无数据</td>
                </tr>
              </tbody>
              <!-- 合计行 -->
              <tfoot>
                <tr class="tr-total">
                  <td colspan="5" style="text-align:right"><strong>筛选合计</strong></td>
                  <td class="sf-col-qty"><strong>{{ sfFilteredQtyTotal.toFixed(1) }}</strong></td>
                  <td class="sf-col-amt"><strong>{{ sfFilteredTotal.toLocaleString('zh-CN', {minimumFractionDigits:2, maximumFractionDigits:2}) }}</strong></td>
                  <td></td>
                </tr>
              </tfoot>
            </table>
          </div>

          <!-- 分页 -->
          <div class="sf-pagination">
            <el-pagination
              v-model:current-page="sfCurrentPage"
              v-model:page-size="sfPageSize"
              :page-sizes="[50, 100, 200, 500]"
              :total="sfFiltered.length"
              layout="total, sizes, prev, pager, next, jumper"
              small
            />
          </div>

          <!-- 算法说明 -->
          <div class="sf-algo-note">
            <strong>预测算法：</strong>4-12月各SKU预测值 = 同渠道2024年同月 × 40% + 2025年同月 × 60%；若2024年无该SKU则全用2025年数据。
            3月数据为2026年3月1-26日实际流水，未含月末数据。
          </div>
        </div>
      </el-tab-pane>

    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { Download } from '@element-plus/icons-vue'
import {
  SKU_LIST_DEFAULT, NON_GIFT_DEFAULTS, CHANNEL_DEFAULTS,
  CHANNEL_CATEGORY_RATIOS_DEFAULT, MONTH_ALLOC_DEFAULT,
  CHANNEL_MONTH_FACTOR, FRESH_SKU_LIST, COMBO_SKU_LIST,
  type SkuRow, type FreshSkuRow
} from './budgetData'

const activeTab = ref('gift')
const giftViewMode = ref<'amount'|'qty'|'pct'>('amount')
const skuFilter = ref('all')
// ── 2026全年销售流水明细数据 ────────────────────────────────
import sfRawData from './salesFlowData.json'

interface SfRow {
  month: number
  channel: string
  sku: string
  name: string
  category: string
  qty: number
  amount: number
  isActual: boolean
}

const sfAllRows = sfRawData as SfRow[]

// 筛选状态
const sfFilterMonth = ref<number | ''>('')
const sfFilterChannel = ref('')
const sfFilterCategory = ref('')
const sfSearchName = ref('')
const sfFilterActual = ref<'actual' | 'forecast' | ''>('')
const sfCurrentPage = ref(1)
const sfPageSize = ref(100)

// 下拉选项
const sfChannelOptions = computed(() => [...new Set(sfAllRows.map(r => r.channel))].sort())
const sfCategoryOptions = computed(() => [...new Set(sfAllRows.map(r => r.category).filter(Boolean))].sort())

// 品类颜色映射
const SF_CAT_COLORS: Record<string, string> = {
  '冷鲜牛肉': 'background:#fee2e2;color:#991b1b',
  '冷鲜羊肉': 'background:#fce7f3;color:#9d174d',
  '熟食及其他': 'background:#fef9c3;color:#854d0e',
  '果蔬类': 'background:#dcfce7;color:#166534',
  '鸡肉类礼盒': 'background:#dbeafe;color:#1e40af',
  '牛肉类礼盒': 'background:#ffedd5;color:#9a3412',
  '羊肉类礼盒': 'background:#f3e8ff;color:#6b21a8',
}
function sfCatColor(cat: string) { return SF_CAT_COLORS[cat] || 'background:#f1f5f9;color:#475569' }

// 筛选
const sfFiltered = computed(() => {
  let rows = sfAllRows
  if (sfFilterMonth.value !== '') rows = rows.filter(r => r.month === sfFilterMonth.value)
  if (sfFilterChannel.value) rows = rows.filter(r => r.channel === sfFilterChannel.value)
  if (sfFilterCategory.value) rows = rows.filter(r => r.category === sfFilterCategory.value)
  if (sfFilterActual.value === 'actual') rows = rows.filter(r => r.isActual)
  if (sfFilterActual.value === 'forecast') rows = rows.filter(r => !r.isActual)
  if (sfSearchName.value.trim()) {
    const kw = sfSearchName.value.trim().toLowerCase()
    rows = rows.filter(r => r.name.toLowerCase().includes(kw) || r.sku.toLowerCase().includes(kw))
  }
  return rows
})

// 筛选后小计
const sfFilteredTotal = computed(() => sfFiltered.value.reduce((s, r) => s + r.amount, 0))
const sfFilteredQtyTotal = computed(() => sfFiltered.value.reduce((s, r) => s + r.qty, 0))

// 分页（筛选变化时重置页码）
watch(sfFiltered, () => { sfCurrentPage.value = 1 })
const sfPagedRows = computed(() => {
  const start = (sfCurrentPage.value - 1) * sfPageSize.value
  return sfFiltered.value.slice(start, start + sfPageSize.value)
})

// KPI
const sfKpi = computed(() => {
  const grand = sfAllRows.reduce((s, r) => s + r.amount, 0)
  const actual = sfAllRows.filter(r => r.isActual).reduce((s, r) => s + r.amount, 0)
  return { grand, actual, forecast: grand - actual }
})

function fmtWan(val: number): string {
  return (val / 10000).toFixed(1) + '万'
}

// ── 导出电子表格 ──────────────────────────────────────────
const sfExporting = ref(false)

function exportSalesFlow() {
  sfExporting.value = true
  try {
    const rows = sfFiltered.value
    // 构建筛选条件描述
    const parts: string[] = []
    if (sfFilterMonth.value !== '') parts.push(sfFilterMonth.value + '月')
    if (sfFilterChannel.value) parts.push(sfFilterChannel.value)
    if (sfFilterCategory.value) parts.push(sfFilterCategory.value)
    if (sfFilterActual.value === 'actual') parts.push('实际')
    if (sfFilterActual.value === 'forecast') parts.push('预测')
    if (sfSearchName.value.trim()) parts.push(sfSearchName.value.trim())
    const filterDesc = parts.length ? parts.join('_') : '全部'

    // BOM头（Excel识别UTF-8）
    const BOM = '\uFEFF'
    // 标题行
    const header = ['月份', '渠道', '商品编码', '商品名称', '销售分类', '数量', '金额（元）', '类型'].join(',')
    // 数据行
    const dataLines = rows.map(r => [
      r.month + '月',
      escapeCsv(r.channel),
      escapeCsv(r.sku),
      escapeCsv(r.name),
      escapeCsv(r.category),
      r.qty.toFixed(1),
      r.amount.toFixed(2),
      r.isActual ? '实际' : '预测'
    ].join(','))
    // 合计行
    const totalQty = rows.reduce((s, r) => s + r.qty, 0)
    const totalAmt = rows.reduce((s, r) => s + r.amount, 0)
    const totalLine = ['合计', '', '', '', '', totalQty.toFixed(1), totalAmt.toFixed(2), ''].join(',')

    const csv = BOM + [header, ...dataLines, totalLine].join('\r\n')
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `2026全年销售流水_${filterDesc}_${rows.length}条_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '')}.csv`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
  } finally {
    sfExporting.value = false
  }
}

function escapeCsv(val: string): string {
  if (!val) return ''
  if (val.includes(',') || val.includes('"') || val.includes('\n')) {
    return '"' + val.replace(/"/g, '""') + '"'
  }
  return val
}

// ── 基础数据 ─────────────────────────────────────────────
const skuList = SKU_LIST_DEFAULT
const channels = CHANNEL_DEFAULTS
const channelRatios = CHANNEL_CATEGORY_RATIOS_DEFAULT
const monthAllocs = MONTH_ALLOC_DEFAULT
const freshSkuList = FRESH_SKU_LIST
const comboSkuList = COMBO_SKU_LIST
const nonGiftDefaults = NON_GIFT_DEFAULTS

const fiscalMonths = [
  { month:4, label:'4月' }, { month:5, label:'5月' }, { month:6, label:'6月' },
  { month:7, label:'7月' }, { month:8, label:'8月' }, { month:9, label:'9月' },
  { month:10,label:'10月'},{ month:11,label:'11月'},{ month:12,label:'12月'},
  { month:1, label:'1月' }, { month:2, label:'2月' }, { month:3, label:'3月' },
]

const HOLIDAY_MONTHS: Record<number, string> = {
  3:'肉孜节(3/21)', 6:'古尔邦节(6/27)', 9:'中秋(9/21)', 10:'国庆(10/1)', 2:'春节(2/17)'
}

// ── 计算层 ───────────────────────────────────────────────
const giftRevenue = computed(() => skuList.reduce((s, sk) => s + sk.target2026 * sk.price2026, 0))
const freshRevenue = computed(() => nonGiftDefaults[0].target)
const cookedRevenue = computed(() => nonGiftDefaults[1].target)
const newProductRevenue = computed(() => nonGiftDefaults[2].target)
const totalRevenue = computed(() => giftRevenue.value + freshRevenue.value + cookedRevenue.value + newProductRevenue.value)
const channelGrandTotal = computed(() => channels.reduce((s, c) => s + c.target, 0))
const offlineChannels = computed(() => channels.filter(c => c.group === 'offline'))

const comboCookedTotal = computed(() => comboSkuList.filter(c => c.category === 'cooked').reduce((s,i) => s+i.annualTarget, 0))
const comboNewTotal    = computed(() => comboSkuList.filter(c => c.category === 'newProduct').reduce((s,i) => s+i.annualTarget, 0))

// SKU 分组
const skuCategories = [
  { key:'fullSheep', label:'全羊系列（高客单）' },
  { key:'selected',  label:'精选系列（中高档）' },
  { key:'premium',   label:'精品系列（大众走量）' },
  { key:'beef',      label:'牛肉系列' },
]
function filteredSkus(catKey: string) {
  return skuList.filter(s => s.subCategory === catKey)
}
function catSubtotal(catKey: string) {
  return filteredSkus(catKey).reduce((s, sk) => s + sk.target2026 * sk.price2026, 0)
}

// 生鲜分组（按 budgetData.ts 实际 category 值）
const freshGroups = computed(() => [
  {
    label:'冷鲜羊肉',
    items: freshSkuList.filter(f => f.category === 'lamb'),
    subGroups: ['胴体/整羊','分割肉','肉卷/涮片','内脏/杂件','骨类']
  },
  {
    label:'冷鲜牛肉',
    items: freshSkuList.filter(f => f.category === 'beef'),
    subGroups: ['分割肉','牛排','肉卷/涮片','内脏/杂件']
  },
  {
    label:'果蔬 / 水果 / 套餐',
    items: freshSkuList.filter(f => f.category === 'veggie'),
    subGroups: ['有机蔬菜','羊粪蔬菜','水果/节令','套餐/礼盒']
  },
  {
    label:'鸡蛋 / 禽类',
    items: freshSkuList.filter(f => f.category === 'egg' || f.category === 'other'),
    subGroups: ['有机蛋','精品蛋','禽类']
  },
])
// 熟食+新品分组
const comboGroups = computed(() => [
  { key:'cooked',     label:'熟食/加工品', items: comboSkuList.filter(c => c.category === 'cooked') },
  { key:'newProduct', label:'新品',         items: comboSkuList.filter(c => c.category === 'newProduct') },
])

// ── SKU × 渠道 金额计算 ──────────────────────────────────
// 渠道礼盒占比
function getChannelGiftRatio(channelCode: string): number {
  const r = channelRatios.find(cr => cr.channelCode === channelCode)
  return r ? r.gift : 0
}
// 某渠道所有礼盒总金额
function getChannelGiftTotal(channelCode: string): number {
  const ch = channels.find(c => c.code === channelCode)
  if (!ch) return 0
  return ch.target * getChannelGiftRatio(channelCode)
}
// 各渠道礼盒金额总和
const totalChannelGiftSum = computed(() =>
  channels.reduce((s, ch) => s + getChannelGiftTotal(ch.code), 0)
)
// SKU在全渠道总额
function getSkuTotal(sku: SkuRow): number {
  return sku.target2026 * sku.price2026
}
// SKU在某渠道的金额：按该渠道礼盒总额在全礼盒中的比例 × SKU总额
function getSkuChannelAmt(sku: SkuRow, channelCode: string): number {
  const channelGiftAmt = getChannelGiftTotal(channelCode)
  const ratio = totalChannelGiftSum.value > 0 ? channelGiftAmt / totalChannelGiftSum.value : 0
  return getSkuTotal(sku) * ratio
}
function getSkuChannelQty(sku: SkuRow, channelCode: string): number {
  const amt = getSkuChannelAmt(sku, channelCode)
  return sku.price2026 > 0 ? Math.round(amt / sku.price2026) : 0
}
function getYoy(sku: SkuRow): number {
  const base = sku.sales2025 * sku.origPrice
  if (!base) return 0
  return (getSkuTotal(sku) / base - 1) * 100
}

// ── SKU × 月度 ──────────────────────────────────────────
// 获取月度占比（来自monthAllocs）
function getMonthPct(month: number): number {
  const m = monthAllocs.find(ma => ma.month === month)
  return m ? m.pct / 100 : 0
}
// SKU在某月的金额（简化：SKU月度 = SKU年度 × 月度占比，后续可按渠道加权）
function getSkuMonthAmt(sku: SkuRow, month: number): number {
  return getSkuTotal(sku) * getMonthPct(month)
}
// 某月礼盒全部SKU合计
function getMonthGiftTotal(month: number): number {
  return giftRevenue.value * getMonthPct(month)
}

// ── 渠道 × 月度 ─────────────────────────────────────────
function getChannelMonthAmt(channelCode: string, month: number, annualTarget: number): number {
  const factors = CHANNEL_MONTH_FACTOR[channelCode]
  if (!factors) return annualTarget * getMonthPct(month)
  // 用渠道系数归一化后分配
  const totalFactor = Object.values(factors).reduce((s, v) => s + v, 0)
  const monthFactor = factors[month] ?? 1
  return annualTarget * monthFactor / totalFactor
}
function getMonthAllChannelTotal(month: number): number {
  return channels.reduce((s, ch) => s + getChannelMonthAmt(ch.code, month, ch.target), 0)
}

// ── 生鲜渠道分配 ─────────────────────────────────────────
// 生鲜主要来自线下门店
const FRESH_CHANNEL_RATIOS: Record<string, number> = {
  KXL: 0.32, BJL: 0.24, QNL: 0.18, HBL: 0.14, NHL: 0.08, DS: 0.02, TM: 0.02
}
function getFreshChannelRatio(code: string): number {
  return FRESH_CHANNEL_RATIOS[code] ?? 0
}
function getFreshPeak(cat: string): string {
  if (cat === 'lamb') return '6月古尔邦(6/27) / 2月春节(2/17)'
  if (cat === 'beef') return '10月双节 / 2月春节(2/17)'
  if (cat === 'veggie') return '全年均衡，夏季果蔬高峰'
  if (cat === 'egg') return '全年均衡，节日略增'
  return '节日期间略增'
}
function categoryLabel(cat: string): string {
  const m: Record<string,string> = {
    lamb:'冷鲜羊肉', beef:'冷鲜牛肉',
    veggie:'果蔬类', egg:'鸡蛋', other:'禽类'
  }
  return m[cat] || cat
}

// ── 熟食新品辅助 ─────────────────────────────────────────
function getComboPrimaryChannel(cat: string): string {
  return cat === 'newProduct' ? '线上（DS+TM）主导' : '线下门店（现做现卖）'
}
function getComboPeak(cat: string): string {
  return cat === 'newProduct' ? '6月/2月节日期间' : '全年均衡，节日略增'
}

// ── 节假日辅助 ───────────────────────────────────────────
function isHolidayMonth(month: number): boolean {
  return [3, 6, 9, 10, 2].includes(month)
}
function getHolidayName(month: number): string {
  return HOLIDAY_MONTHS[month] || ''
}

// ── 格式化 ────────────────────────────────────────────────
function fmt(v: number): string {
  if (v >= 1e8) return (v / 1e8).toFixed(2) + '亿'
  if (v >= 1e4) return (v / 1e4).toFixed(0) + '万'
  return v.toFixed(0) + '元'
}
function fmtW(v: number): string {
  if (v >= 1e4) return (v / 1e4).toFixed(1) + '万'
  return v.toFixed(0)
}
function pct(a: number, b: number): string {
  if (!b) return '0%'
  return (a / b * 100).toFixed(1) + '%'
}
</script>

<style scoped>
.sales-page { padding: 16px; background: #f0f2f5; min-height: 100vh; }

.page-header {
  display: flex; justify-content: space-between; align-items: center;
  background: #fff; padding: 14px 20px; border-radius: 8px;
  margin-bottom: 12px; box-shadow: 0 1px 4px rgba(0,0,0,.08);
}
.page-header h2 { margin: 0; font-size: 18px; color: #1e293b; }
.subtitle { font-size: 12px; color: #94a3b8; }
.header-right { display: flex; gap: 8px; align-items: center; flex-wrap: wrap; }

.main-tabs { background: transparent; }
:deep(.el-tabs__header) { background: #fff; padding: 0 16px; border-radius: 8px 8px 0 0; margin-bottom: 0; }
:deep(.el-tabs__content) { padding: 0; }

.card {
  background: #fff; border-radius: 0 0 8px 8px; padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.card-title {
  font-size: 14px; font-weight: 600; color: #334155;
  margin-bottom: 12px; display: flex; align-items: center; gap: 6px; flex-wrap: wrap;
}
.card-subtitle { font-size: 11px; color: #94a3b8; font-weight: 400; }

.filter-bar {
  display: flex; align-items: center; gap: 12px; margin-bottom: 12px;
  padding: 8px 12px; background: #f8fafc; border-radius: 6px;
}
.filter-hint { font-size: 12px; color: #94a3b8; }

/* ── 表格通用 ── */
.sku-cross-wrap, .sku-month-wrap, .channel-month-wrap { overflow-x: auto; }
.sku-cross-table {
  width: 100%; border-collapse: collapse; font-size: 12px; white-space: nowrap;
}
.sku-cross-table th {
  background: #f8fafc; color: #475569; padding: 8px 10px;
  text-align: center; border-bottom: 2px solid #e2e8f0; position: sticky; top: 0; z-index: 1;
}
.sku-cross-table td {
  padding: 6px 10px; text-align: center;
  border-bottom: 1px solid #f1f5f9; vertical-align: middle;
}
.col-sku { min-width: 60px; text-align: left !important; }
.col-name { min-width: 140px; text-align: left !important; }
.col-channel { min-width: 100px; text-align: left !important; }
.col-group { min-width: 60px; }
.col-price { min-width: 60px; }
.col-target { min-width: 70px; }
.col-total { background: #f0f9ff; font-weight: 600; min-width: 80px; }
.col-yoy  { min-width: 60px; }
.col-month { min-width: 65px; }
.col-offline { background: #eff6ff !important; }
.col-online  { background: #fef9c3 !important; }
.month-holiday-hd { background: #fff1f2 !important; color: #b91c1c !important; }
.month-holiday-tag { font-size: 9px; color: #ef4444; }

.sku-code {
  font-size: 10px; background: #eff6ff; color: #3b82f6;
  padding: 1px 5px; border-radius: 4px; font-weight: 600;
}
.sku-name { font-size: 12px; font-weight: 500; color: #1e293b; }
.sku-meta { font-size: 10px; color: #94a3b8; }

.cat-header-row td { background: #f1f5f9 !important; }
.cat-label {
  text-align: left !important; font-size: 12px;
  font-weight: 700; color: #475569; padding: 6px 12px !important;
}
.cat-subtotal { margin-left: 12px; color: #3b82f6; font-size: 12px; }

.tr-even { background: #fff; }
.tr-odd  { background: #fafcff; }
.tr-total { background: #f0f9ff !important; }
.tr-pct { background: #fafafa !important; font-size: 11px; color: #64748b; }

.td-total-label { text-align: left !important; font-weight: 700; font-size: 12px; }
.td-total-cell  { font-weight: 700; color: #1e293b; }
.td-pct-row { color: #64748b; font-size: 11px; }
.td-amount  { font-weight: 600; color: #1e293b; }
.td-pct-sm  { font-size: 11px; color: #64748b; }

.cell-channel { min-width: 70px; }
.online-bg { background: #fffef0 !important; }
.cell-month { min-width: 65px; }
.holiday-cell { background: #fff1f2 !important; font-weight: 600; color: #b91c1c; }

.yoy-up { color: #16a34a; font-weight: 600; }
.yoy-dn { color: #dc2626; font-weight: 600; }
.peak-cell { font-size: 11px; color: #64748b; white-space: normal; max-width: 120px; }

.ch-badge { padding: 1px 5px; border-radius: 4px; font-size: 10px; font-weight: 700; margin-right: 4px; }
.ch-badge.offline { background: #dbeafe; color: #1d4ed8; }
.ch-badge.online  { background: #fef3c7; color: #b45309; }

.cross-hint { font-size: 11px; color: #94a3b8; margin-top: 8px; }

.sub-group-tag {
  font-size: 10px; background: #f0fdf4; color: #16a34a;
  padding: 1px 6px; border-radius: 4px; white-space: nowrap;
}

/* ══ 2026全年销售流水 Tab ══ */
.sf-kpi-row {
  display: flex; gap: 12px; margin-bottom: 14px; flex-wrap: wrap;
}
.sf-kpi-card {
  flex: 1; min-width: 150px; background: #f8fafc; border: 1px solid #e2e8f0;
  border-radius: 8px; padding: 12px 16px; text-align: center;
}
.sf-kpi-actual { border-color: #3b82f6; background: #eff6ff; }
.sf-kpi-forecast { border-color: #f59e0b; background: #fffbeb; }
.sf-kpi-label { font-size: 12px; color: #64748b; margin-bottom: 4px; }
.sf-kpi-value { font-size: 20px; font-weight: 700; color: #1e293b; }

/* 筛选栏 */
.sf-filter-bar {
  display: flex; align-items: center; gap: 8px; flex-wrap: wrap;
  background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px;
  padding: 10px 14px; margin-bottom: 12px;
}
.sf-filter-label { font-size: 12px; color: #64748b; white-space: nowrap; }
.sf-result-count {
  margin-left: auto; font-size: 12px; color: #7c3aed; font-weight: 600;
}

/* 明细表 */
.sf-table-wrap { overflow-x: auto; }
.sf-table {
  width: 100%; border-collapse: collapse; font-size: 12px; min-width: 820px;
}
.sf-table th {
  border: 1px solid #e2e8f0; padding: 7px 8px;
  background: #f1f5f9; font-weight: 600; white-space: nowrap;
  text-align: center; color: #374151;
}
.sf-table td {
  border: 1px solid #e2e8f0; padding: 5px 8px; white-space: nowrap;
}
.sf-col-month { text-align: center; min-width: 50px; }
.sf-col-channel { text-align: left; min-width: 90px; }
.sf-col-sku { text-align: left; min-width: 70px; font-family: monospace; }
.sf-col-name { text-align: left; min-width: 150px; max-width: 220px; overflow: hidden; text-overflow: ellipsis; }
.sf-col-cat { text-align: center; min-width: 90px; }
.sf-col-qty { text-align: right; min-width: 65px; }
.sf-col-amt { text-align: right; min-width: 100px; font-family: monospace; }
.sf-col-tag { text-align: center; min-width: 50px; }

.sf-row-actual td { background: #f0f9ff; }
.sf-row-forecast td { background: #fffbeb; }
.sf-table tfoot td { background: #e2e8f0; font-weight: 700; padding: 6px 8px; }

.sf-badge {
  display: inline-block; font-size: 10px; padding: 1px 6px; border-radius: 4px;
  font-weight: 700;
}
.sf-badge-actual { background: #3b82f6; color: #fff; }
.sf-badge-forecast { background: #f59e0b; color: #fff; }

.sf-cat-tag {
  display: inline-block; font-size: 10px; padding: 1px 6px; border-radius: 4px;
}

/* 分页 */
.sf-pagination {
  display: flex; justify-content: flex-end; margin-top: 12px;
}

.sf-algo-note {
  margin-top: 12px; font-size: 11px; color: #64748b;
  background: #f8fafc; border-left: 3px solid #94a3b8;
  padding: 8px 12px; border-radius: 0 4px 4px 0; line-height: 1.8;
}
</style>
