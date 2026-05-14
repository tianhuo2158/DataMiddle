<template>
  <div class="budget-page">
    <!-- ═══════════════ 页头 ═══════════════ -->
    <div class="page-header">
      <div class="header-left">
        <h2>2026 年度预算总览</h2>
        <span class="subtitle">管理年度：2026年4月 — 2027年3月 &nbsp;|&nbsp; 数据截止：2026年3月实际值</span>
      </div>
      <div class="header-right">
        <el-tag type="success" size="large" effect="dark">总目标 {{ fmt(grandTotal) }}</el-tag>
        <el-tag type="warning" size="large">礼盒 {{ fmt(giftTotal) }} ({{ pct(giftTotal, grandTotal) }})</el-tag>
        <router-link to="/finance/budget/sales">
          <el-button type="primary" size="small">销售明细 →</el-button>
        </router-link>
        <router-link to="/finance/budget/supply">
          <el-button type="warning" size="small">供应链计划 →</el-button>
        </router-link>
        <router-link to="/finance/budget/inventory">
          <el-button size="small">库存基准 →</el-button>
        </router-link>
      </div>
    </div>

    <!-- ═══════════════ KPI 卡片 ═══════════════ -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :span="4" v-for="k in kpiCards" :key="k.label">
        <div class="kpi-card" :style="{ borderTopColor: k.color }">
          <div class="kpi-value" :style="{ color: k.color }">{{ k.value }}</div>
          <div class="kpi-label">{{ k.label }}</div>
          <div class="kpi-sub">{{ k.sub }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- ═══════════════ 第一层：品类构成 + 渠道汇总 + 月度节奏 ═══════════════ -->
    <el-row :gutter="16" style="margin-top:16px">

      <!-- 品类构成 -->
      <el-col :span="8">
        <div class="card">
          <div class="card-title">品类目标构成（可调）
            <el-tooltip content="修改任意品类目标后，合计自动重算" placement="top">
              <el-icon style="color:#999;cursor:help"><InfoFilled /></el-icon>
            </el-tooltip>
          </div>
          <div class="category-list">
            <div class="category-item">
              <div class="cat-header">
                <span class="cat-dot" style="background:#3b82f6"></span>
                <span class="cat-name">礼盒（16款合计）</span>
                <el-tag size="small" type="primary" effect="plain">A类主力</el-tag>
              </div>
              <div class="cat-bar-wrap">
                <div class="cat-bar" :style="{ width: pctNum(giftTotal,grandTotal)+'%', background:'#3b82f6' }"></div>
              </div>
              <div class="cat-nums">
                <span class="cat-amount">{{ fmt(giftTotal) }}</span>
                <span class="cat-pct">{{ pct(giftTotal,grandTotal) }}</span>
                <span class="cat-note auto-badge">自动</span>
              </div>
            </div>
            <div class="category-item" v-for="cat in nonGiftTargets" :key="cat.name">
              <div class="cat-header">
                <span class="cat-dot" :style="{ background: cat.color }"></span>
                <span class="cat-name">{{ cat.name }}</span>
              </div>
              <div class="cat-bar-wrap">
                <div class="cat-bar" :style="{ width: pctNum(cat.target,grandTotal)+'%', background: cat.color }"></div>
              </div>
              <div class="cat-nums">
                <el-input-number
                  v-model="cat.target"
                  :min="0" :step="100000" :precision="0"
                  size="small" style="width:130px"
                  @change="refreshAll"
                />
                <span class="cat-pct">{{ pct(cat.target,grandTotal) }}</span>
              </div>
            </div>
            <div class="category-total">
              <span>全年合计</span>
              <span class="total-num" :class="Math.abs(totalDiff) > 5000 ? 'diff-warn' : 'diff-ok'">{{ fmt(grandTotal) }}</span>
              <el-tooltip v-if="Math.abs(totalDiff) > 1000"
                :content="`与1.433亿基准偏差 ${fmtDiff(totalDiff)}`" placement="top">
                <el-tag :type="Math.abs(totalDiff) > 500000 ? 'danger' : 'warning'" size="small">
                  {{ fmtDiff(totalDiff) }}
                </el-tag>
              </el-tooltip>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 渠道汇总 -->
      <el-col :span="8">
        <div class="card">
          <div class="card-title">渠道目标汇总（可调）</div>
          <div class="channel-summary">
            <div class="channel-group-label">线下门店 &nbsp; <span class="group-total">{{ fmt(offlineTotal) }}</span></div>
            <div class="channel-row" v-for="ch in offlineChannels" :key="ch.code">
              <div class="ch-name">
                <span class="ch-code">{{ ch.code }}</span>
                {{ ch.shortName }}
                <el-tag v-if="ch.openDate" type="warning" size="small" effect="plain">新店</el-tag>
              </div>
              <div class="ch-bar-wrap">
                <div class="ch-bar" :style="{ width: pctNum(ch.target, grandTotal) + '%', background:'#3b82f6' }"></div>
              </div>
              <div class="ch-right">
                <el-input-number v-model="ch.target" :min="0" :step="100000" :precision="0"
                  size="small" style="width:120px" @change="refreshAll" />
                <span class="ch-pct">{{ pct(ch.target, channelGrandTotal) }}</span>
              </div>
            </div>

            <div class="channel-group-label" style="margin-top:8px">线上渠道 &nbsp; <span class="group-total">{{ fmt(onlineTotal) }}</span></div>
            <div class="channel-row" v-for="ch in onlineChannels" :key="ch.code">
              <div class="ch-name">
                <span class="ch-code">{{ ch.code }}</span>
                {{ ch.shortName }}
              </div>
              <div class="ch-bar-wrap">
                <div class="ch-bar" :style="{ width: pctNum(ch.target, grandTotal) + '%', background:'#f59e0b' }"></div>
              </div>
              <div class="ch-right">
                <el-input-number v-model="ch.target" :min="0" :step="100000" :precision="0"
                  size="small" style="width:120px" @change="refreshAll" />
                <span class="ch-pct">{{ pct(ch.target, channelGrandTotal) }}</span>
              </div>
            </div>

            <div class="channel-total-row">
              <span>渠道合计</span>
              <span class="total-num">{{ fmt(channelGrandTotal) }}</span>
              <el-tag :type="Math.abs(channelGrandTotal - grandTotal) > 100000 ? 'danger' : 'success'" size="small">
                {{ Math.abs(channelGrandTotal - grandTotal) < 1000 ? '已平衡' : fmtDiff(channelGrandTotal - grandTotal) }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 月度目标节奏 -->
      <el-col :span="8">
        <div class="card">
          <div class="card-title">
            月度销售节奏（历史数据驱动）
            <el-tooltip placement="top">
              <template #content>
                <div style="max-width:320px;font-size:12px;line-height:1.8">
                  <b>月度分解算法说明（v3，基于利润表历史数据）：</b><br/>
                  数据来源：11、25年03-05年02利润表.xlsx 实际收入数据<br/>
                  <b>★ 1月（春节2027-01-29）：</b>52%≈7452万，历史最大月！<br/>
                  参考2024管理年（春节同为1月29日）实际53%≈6883万。<br/>
                  <b>🌙 古尔邦节(6/27)：</b>历史实际仅3.3%≈473万（3年均值）。<br/>
                  注：商业估算18%与实际数据严重不符，利润表是准确来源。<br/>
                  <b>🎋 中秋(9/21)：</b>历史均8.3%≈1189万（最稳定节日）。<br/>
                  <b>📅 12月：</b>历史均10.3%≈1476万（年底备货，非淡季）。<br/>
                  <b>🏠 11月：</b>历史均6.0%≈860万（不是淡季，原2.5%严重低估）。<br/>
                  各月占比可在下方表中直接修改，总和必须=100%。
                </div>
              </template>
              <el-icon style="color:#999;cursor:help"><InfoFilled /></el-icon>
            </el-tooltip>
          </div>
          <div class="monthly-chart">
            <el-tooltip v-for="m in monthlyTargets" :key="m.month"
              :content="`${m.label}：${fmtW(m.amount)}（${m.pct.toFixed(1)}%）${m.holiday ? ' | ' + m.holiday : ''}`"
              placement="top">
              <div class="month-bar-wrap">
                <div class="month-label">{{ m.label }}</div>
                <div class="month-bar-bg">
                  <div class="month-bar-fill"
                    :style="{ height: (m.amount / maxMonthAmount * 100) + '%',
                              background: m.isHoliday ? '#ef4444' : (m.pct > 5 ? '#f59e0b' : '#3b82f6') }"
                  ></div>
                </div>
                <div class="month-amount">{{ fmtW(m.amount) }}</div>
                <div class="month-pct">{{ m.pct.toFixed(1) }}%</div>
                <div v-if="m.holiday" class="month-holiday-dot"
                  :style="{ background: m.isHoliday ? '#ef4444' : '#f59e0b' }"></div>
              </div>
            </el-tooltip>
          </div>
          <!-- 节假日图例明细 -->
          <div class="month-holiday-row">
            <span v-for="m in monthlyTargets.filter(x => x.holiday)" :key="m.month"
              class="holiday-chip" :class="m.isHoliday ? 'chip-red' : 'chip-orange'">
              {{ m.label }} {{ m.holiday }}
            </span>
          </div>
          <div class="month-legend">
            <span><i style="background:#ef4444"></i> 节日旺季</span>
            <span><i style="background:#f59e0b"></i> 小高峰</span>
            <span><i style="background:#3b82f6"></i> 常规月份</span>
          </div>
          <div class="pct-sum-hint">
            各月占比之和：
            <span :class="Math.abs(pctSum - 100) < 0.01 ? 'sum-ok' : 'sum-warn'">
              {{ pctSum.toFixed(1) }}%
            </span>
            <span v-if="Math.abs(pctSum - 100) > 0.01" style="color:#ef4444;font-size:11px">
              （偏差 {{ (pctSum - 100).toFixed(1) }}%，请调整）
            </span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- ═══════════════ 月度占比精细调整 ═══════════════ -->
    <div class="card" style="margin-top:16px">
      <div class="card-title">
        月度销售占比精细配置
        <span class="card-subtitle">基于历史数据校准，各月占比可手动调整（合计必须=100%）</span>
        <el-button size="small" style="margin-left:auto" @click="resetMonthPct">重置默认值</el-button>
      </div>
      <div class="month-alloc-grid">
        <div class="month-alloc-item" v-for="m in monthAllocs" :key="m.month">
          <div class="ma-header">
            <span class="ma-label" :class="{ 'holiday-tag': m.isHoliday }">{{ m.label }}</span>
            <el-tag v-if="m.holiday" :type="m.isHoliday ? 'danger' : 'warning'" size="small" effect="light">
              {{ m.holiday }}
            </el-tag>
          </div>
          <el-input-number
            v-model="m.pct"
            :min="0" :max="100" :step="0.5" :precision="1"
            size="small" style="width:100%"
            @change="onPctChange"
          />
          <div class="ma-amount">≈ {{ fmtW(grandTotal * m.pct / 100) }}</div>
        </div>
        <div class="month-alloc-item total-item">
          <div class="ma-header"><span class="ma-label">合计</span></div>
          <div class="ma-total-num" :class="Math.abs(pctSum - 100) < 0.01 ? 'sum-ok' : 'sum-warn'">
            {{ pctSum.toFixed(1) }}%
          </div>
          <div class="ma-amount">{{ fmt(grandTotal) }}</div>
        </div>
      </div>
      <div class="month-alloc-hint">
        <el-icon><InfoFilled /></el-icon>
        ★ 2027年春节1月29日，1月是最大月（52%≈7452万）！历史数据来源：利润表实际收入。古尔邦节(6/27)历史实际3.3%。中秋(9/21)历史均8.3%。12月历史均10.3%。11月历史均6.0%（非淡季！）。合计=100%。
      </div>
    </div>

    <!-- ═══════════════ 第二层：渠道 × 品类 交叉矩阵 ═══════════════ -->
    <div class="card" style="margin-top:16px">
      <div class="card-title">
        渠道 × 品类 交叉矩阵
        <span class="card-subtitle">各渠道内部的礼盒/生鲜/熟食/新品占比（可调）→ 自动推算各格金额</span>
      </div>
      <div class="cross-table-wrap">
        <table class="cross-table">
          <thead>
            <tr>
              <th class="th-fixed">渠道</th>
              <th>目标金额</th>
              <th>占公司%</th>
              <th class="th-gift">礼盒占比</th>
              <th class="th-gift">礼盒金额</th>
              <th class="th-fresh">生鲜占比</th>
              <th class="th-fresh">生鲜金额</th>
              <th class="th-cooked">熟食占比</th>
              <th class="th-cooked">熟食金额</th>
              <th class="th-new">新品占比</th>
              <th class="th-new">新品金额</th>
              <th>合计验证</th>
            </tr>
          </thead>
          <tbody>
            <template v-for="(row, ri) in crossMatrix" :key="row.channelCode">
              <tr :class="ri % 2 === 0 ? 'tr-even' : 'tr-odd'">
                <td class="td-fixed">
                  <div class="ch-cell-name">
                    <span class="ch-badge" :class="row.group">{{ row.channelCode }}</span>
                    {{ row.shortName }}
                  </div>
                </td>
                <td class="td-amount">{{ fmt(row.channelTarget) }}</td>
                <td class="td-pct-sm">{{ pct(row.channelTarget, channelGrandTotal) }}</td>
                <td class="td-ratio">
                  <el-input-number v-model="row.giftRatio" :min="0" :max="1" :step="0.01" :precision="2"
                    size="small" style="width:80px" @change="onRatioChange(row)" />
                </td>
                <td class="td-calc gift-bg">{{ fmtW(row.channelTarget * row.giftRatio) }}</td>
                <td class="td-ratio">
                  <el-input-number v-model="row.freshRatio" :min="0" :max="1" :step="0.01" :precision="2"
                    size="small" style="width:80px" @change="onRatioChange(row)" />
                </td>
                <td class="td-calc fresh-bg">{{ fmtW(row.channelTarget * row.freshRatio) }}</td>
                <td class="td-ratio">
                  <el-input-number v-model="row.cookedRatio" :min="0" :max="1" :step="0.01" :precision="2"
                    size="small" style="width:80px" @change="onRatioChange(row)" />
                </td>
                <td class="td-calc cooked-bg">{{ fmtW(row.channelTarget * row.cookedRatio) }}</td>
                <td class="td-ratio">
                  <el-input-number v-model="row.newRatio" :min="0" :max="1" :step="0.01" :precision="2"
                    size="small" style="width:80px" @change="onRatioChange(row)" />
                </td>
                <td class="td-calc new-bg">{{ fmtW(row.channelTarget * row.newRatio) }}</td>
                <td>
                  <el-tag :type="Math.abs(row.sumRatio - 1) < 0.005 ? 'success' : 'danger'" size="small">
                    {{ (row.sumRatio * 100).toFixed(1) }}%
                  </el-tag>
                </td>
              </tr>
            </template>
            <tr class="tr-total">
              <td class="td-fixed"><strong>合计</strong></td>
              <td class="td-amount"><strong>{{ fmt(channelGrandTotal) }}</strong></td>
              <td class="td-pct-sm">100%</td>
              <td></td>
              <td class="td-calc gift-bg"><strong>{{ fmtW(crossGiftTotal) }}</strong></td>
              <td></td>
              <td class="td-calc fresh-bg"><strong>{{ fmtW(crossFreshTotal) }}</strong></td>
              <td></td>
              <td class="td-calc cooked-bg"><strong>{{ fmtW(crossCookedTotal) }}</strong></td>
              <td></td>
              <td class="td-calc new-bg"><strong>{{ fmtW(crossNewTotal) }}</strong></td>
              <td></td>
            </tr>
            <tr class="tr-diff">
              <td class="td-fixed" colspan="3"><em>与品类目标差异</em></td>
              <td></td>
              <td :class="Math.abs(crossGiftTotal - giftTotal) > 50000 ? 'diff-warn' : 'diff-ok'" class="td-calc">
                {{ fmtDiff(crossGiftTotal - giftTotal) }}
              </td>
              <td></td>
              <td :class="Math.abs(crossFreshTotal - nonGiftTargets[0].target) > 50000 ? 'diff-warn' : 'diff-ok'" class="td-calc">
                {{ fmtDiff(crossFreshTotal - nonGiftTargets[0].target) }}
              </td>
              <td></td>
              <td :class="Math.abs(crossCookedTotal - nonGiftTargets[1].target) > 50000 ? 'diff-warn' : 'diff-ok'" class="td-calc">
                {{ fmtDiff(crossCookedTotal - nonGiftTargets[1].target) }}
              </td>
              <td></td>
              <td :class="Math.abs(crossNewTotal - nonGiftTargets[2].target) > 50000 ? 'diff-warn' : 'diff-ok'" class="td-calc">
                {{ fmtDiff(crossNewTotal - nonGiftTargets[2].target) }}
              </td>
              <td></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="cross-hint">
        <el-icon><InfoFilled /></el-icon>
        差异行显示：渠道矩阵推算出的各品类总额 与 左侧品类目标 之间的偏差。偏差 &lt;5万视为合理，标绿；超过5万标红，需调整。
      </div>
    </div>

    <!-- ═══════════════ 关键假设 + 风险预警 ═══════════════ -->
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <div class="card">
          <div class="card-title">关键假设</div>
          <ul class="assumption-list">
            <li>3月数据采用实际发生值（2026年3月1-26日流水），不再预测</li>
            <li>南湖店（NHL）2026年5月1日新开，4月目标为0</li>
            <li><b>月度分解基于利润表历史实际数据（11、25年03-05年02利润表.xlsx）</b>，3年加权均值</li>
            <li><b>★ 春节2027-01-29在1月！1月是最大月：52%≈7452万</b>
              <br/>· 参考2024管理年（春节同为1/29）：1月实际53.05%≈6883万
              <br/>· 12月历史均10.3%（年底备货，非淡季）
              <br/>· 2月春节后收尾：历史参考2024年2.14%，取4.4%（含年后补货）</li>
            <li>古尔邦节（6月27日）：利润表实际数据历史均3.3%≈473万（3年：3.38%/3.79%/2.64%）；与商业估算差异大，利润表为准</li>
            <li>中秋月（9月21日）：历史均8.3%≈1189万（最稳定节日，3年：8.48%/7.83%/8.46%）；国庆10月历史均4.2%</li>
            <li>11月历史均6.0%（非淡季！3年：5.87%/6.17%/5.83%）；原配置2.5%严重低估</li>
            <li>线上渠道（DS/TM）春节敏感度高于线下，线下古尔邦节/中秋敏感度高于线上</li>
          </ul>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card">
          <div class="card-title">重大风险预警</div>
          <div class="risk-list">
            <div class="risk-item risk-high">
              <div class="risk-icon">🔴</div>
              <div>
                <div class="risk-title">★ 1月春节主月（2027-01-29），最大单月风险</div>
                <div class="risk-desc">
                  <b>1月预估7452万（52%）</b>，历史参考2024管理年实际6883万（53%），是全年最关键的月份。<br/>
                  需12月初开始全力备货：礼盒生产入库、线上仓备足、企业团购提前对接；1月15日前所有备货到位；1月20-29日春节前10天冲刺。<br/>
                  <b>2月</b>（4.4%≈630万）：春节后收尾，年后补货+返工订单。
                </div>
              </div>
            </div>
            <div class="risk-item risk-high">
              <div class="risk-icon">🔴</div>
              <div>
                <div class="risk-title">12月年底备货（历史均10.3%≈1476万）</div>
                <div class="risk-desc">12月是全年第二大月（仅次于1月），年底企业采购+礼品备货集中爆发。需11月底完成第一批礼盒生产，12月初开启企业团购对接，确保全月目标达成。</div>
              </div>
            </div>
            <div class="risk-item risk-high">
              <div class="risk-icon">🔴</div>
              <div>
                <div class="risk-title">古尔邦节备货（6月27日，提前60天）</div>
                <div class="risk-desc">历史实际3.3%≈473万（利润表数据）。全羊礼盒/肉礼盒核心节日，需5月初完成礼盒生产和库存布局，重点保障KXL/BJL/QNL三店。注：古尔邦节企业账期结算可能导致当月收入确认偏低。</div>
              </div>
            </div>
            <div class="risk-item risk-high">
              <div class="risk-icon">🔴</div>
              <div>
                <div class="risk-title">中秋+国庆双节备货（9/21+10/1）</div>
                <div class="risk-desc">中秋（9月8.3%≈1189万，最稳定节日）+ 国庆（10月4.2%≈602万）双节合计≈1791万。需8月底完成中秋礼盒备货，9月中旬完成国庆补货。</div>
              </div>
            </div>
            <div class="risk-item risk-mid">
              <div class="risk-icon">🟡</div>
              <div>
                <div class="risk-title">南湖新店爬坡风险</div>
                <div class="risk-desc">新店5月开业，目标600万需6个月爬坡。建议前2个月以生鲜拉客流，礼盒辅助，古尔邦节是新店首个大考。</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue'
import { InfoFilled } from '@element-plus/icons-vue'
import {
  SKU_LIST_DEFAULT, NON_GIFT_DEFAULTS, CHANNEL_DEFAULTS,
  CHANNEL_CATEGORY_RATIOS_DEFAULT, MONTH_ALLOC_DEFAULT,
  type SkuRow, type NonGiftTarget, type ChannelTarget, type MonthAlloc
} from './budgetData'

// ── 可编辑状态 ────────────────────────────────────────────
const skuList = reactive<SkuRow[]>(SKU_LIST_DEFAULT.map(s => ({ ...s })))
const nonGiftTargets = reactive<NonGiftTarget[]>(NON_GIFT_DEFAULTS.map(c => ({ ...c })))
const channels = reactive<ChannelTarget[]>(CHANNEL_DEFAULTS.map(c => ({ ...c })))

// 月度占比（直接百分比，非权重系数）
const monthAllocs = reactive<MonthAlloc[]>(MONTH_ALLOC_DEFAULT.map(m => ({ ...m })))

// 渠道×品类矩阵
interface CrossRow {
  channelCode: string; shortName: string; group: 'offline'|'online'
  channelTarget: number; giftRatio: number; freshRatio: number
  cookedRatio: number; newRatio: number; sumRatio: number
}
const crossMatrix = reactive<CrossRow[]>(
  CHANNEL_CATEGORY_RATIOS_DEFAULT.map(r => {
    const ch = CHANNEL_DEFAULTS.find(c => c.code === r.channelCode)!
    return {
      channelCode: r.channelCode, shortName: ch.shortName, group: ch.group,
      channelTarget: ch.target, giftRatio: r.gift, freshRatio: r.fresh,
      cookedRatio: r.cooked, newRatio: r.newProduct,
      sumRatio: r.gift + r.fresh + r.cooked + r.newProduct,
    }
  })
)

// ── 计算层 ────────────────────────────────────────────────
const giftTotal = computed(() => skuList.reduce((s, sk) => s + sk.target2026 * sk.price2026, 0))
const nonGiftSum = computed(() => nonGiftTargets.reduce((s, c) => s + c.target, 0))
const grandTotal = computed(() => giftTotal.value + nonGiftSum.value)
const totalDiff  = computed(() => grandTotal.value - 143344500)

const offlineChannels   = computed(() => channels.filter(c => c.group === 'offline'))
const onlineChannels    = computed(() => channels.filter(c => c.group === 'online'))
const offlineTotal      = computed(() => offlineChannels.value.reduce((s, c) => s + c.target, 0))
const onlineTotal       = computed(() => onlineChannels.value.reduce((s, c) => s + c.target, 0))
const channelGrandTotal = computed(() => channels.reduce((s, c) => s + c.target, 0))

// 交叉矩阵汇总
const crossGiftTotal   = computed(() => crossMatrix.reduce((s, r) => s + r.channelTarget * r.giftRatio, 0))
const crossFreshTotal  = computed(() => crossMatrix.reduce((s, r) => s + r.channelTarget * r.freshRatio, 0))
const crossCookedTotal = computed(() => crossMatrix.reduce((s, r) => s + r.channelTarget * r.cookedRatio, 0))
const crossNewTotal    = computed(() => crossMatrix.reduce((s, r) => s + r.channelTarget * r.newRatio, 0))

// 月度分解（直接按pct占比）
const pctSum = computed(() => monthAllocs.reduce((s, m) => s + m.pct, 0))
const monthlyTargets = computed(() =>
  monthAllocs.map(m => ({
    ...m,
    amount: grandTotal.value * m.pct / 100,
  }))
)
const maxMonthAmount = computed(() => Math.max(...monthlyTargets.value.map(m => m.amount)))

// KPI 卡片
const kpiCards = computed(() => [
  { label:'年度总目标',   value: fmt(grandTotal.value),          sub:'基准1.433亿',                        color:'#3b82f6' },
  { label:'★春节月预估', value: fmtW(grandTotal.value * 0.52),  sub:'1月(1/29)，最大月，历史实测52%',     color:'#ef4444' },
  { label:'中秋月预估',  value: fmtW(grandTotal.value * 0.083), sub:'9月(9/21)，历史均8.3%',              color:'#f59e0b' },
  { label:'线下门店',     value: fmt(offlineTotal.value),        sub:'5家门店',                             color:'#10b981' },
  { label:'线上渠道',     value: fmt(onlineTotal.value),         sub:'私域+天猫京东',                       color:'#8b5cf6' },
  { label:'礼盒目标',     value: fmt(giftTotal.value),           sub: pct(giftTotal.value, grandTotal.value) + ' 占比', color:'#6366f1' },
])

// ── 事件处理 ──────────────────────────────────────────────
function onRatioChange(row: CrossRow) {
  row.sumRatio = row.giftRatio + row.freshRatio + row.cookedRatio + row.newRatio
}
function onPctChange() {
  // 当某月pct变化时，提示合计是否=100，不自动归一化（保留用户控制权）
}
function resetMonthPct() {
  MONTH_ALLOC_DEFAULT.forEach((def, i) => { monthAllocs[i].pct = def.pct })
}
function refreshAll() {
  crossMatrix.forEach(r => {
    const ch = channels.find(c => c.code === r.channelCode)
    if (ch) { r.channelTarget = ch.target }
  })
}

// ── 格式化工具 ────────────────────────────────────────────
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
function pctNum(a: number, b: number): number {
  if (!b) return 0
  return Math.min(a / b * 100, 100)
}
function fmtDiff(v: number): string {
  if (Math.abs(v) < 100) return '已对齐'
  const s = v >= 0 ? '+' : ''
  if (Math.abs(v) >= 1e4) return s + (v / 1e4).toFixed(1) + '万'
  return s + v.toFixed(0)
}
</script>

<style scoped>
.budget-page { padding: 16px; background: #f0f2f5; min-height: 100vh; }

/* ── 页头 ── */
.page-header {
  display: flex; justify-content: space-between; align-items: center;
  background: #fff; padding: 14px 20px; border-radius: 8px;
  margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,.08);
}
.page-header h2 { margin: 0; font-size: 20px; color: #1e293b; }
.subtitle { font-size: 12px; color: #94a3b8; }
.header-right { display: flex; gap: 8px; align-items: center; flex-wrap: wrap; }

/* ── KPI ── */
.kpi-row { margin-bottom: 0; }
.kpi-card {
  background: #fff; border-radius: 8px; padding: 16px;
  border-top: 3px solid #3b82f6; box-shadow: 0 1px 4px rgba(0,0,0,.06);
  text-align: center;
}
.kpi-value { font-size: 22px; font-weight: 700; }
.kpi-label { font-size: 12px; color: #64748b; margin-top: 4px; }
.kpi-sub   { font-size: 11px; color: #94a3b8; margin-top: 2px; }

/* ── 通用 Card ── */
.card {
  background: #fff; border-radius: 8px; padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06); height: 100%;
}
.card-title {
  font-size: 14px; font-weight: 600; color: #334155;
  margin-bottom: 14px; display: flex; align-items: center; gap: 6px;
}
.card-subtitle { font-size: 11px; color: #94a3b8; font-weight: 400; margin-left: 6px; }

/* ── 品类列表 ── */
.category-item { margin-bottom: 14px; }
.cat-header { display: flex; align-items: center; gap: 6px; margin-bottom: 4px; font-size: 13px; }
.cat-dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }
.cat-name { flex: 1; }
.cat-bar-wrap { background: #f1f5f9; border-radius: 4px; height: 6px; margin-bottom: 6px; overflow: hidden; }
.cat-bar { height: 100%; border-radius: 4px; transition: width .3s; }
.cat-nums { display: flex; align-items: center; gap: 8px; }
.cat-amount { font-weight: 600; font-size: 14px; color: #1e293b; }
.cat-pct { font-size: 12px; color: #64748b; }
.cat-note.auto-badge {
  font-size: 10px; color: #fff; background: #3b82f6; padding: 1px 6px; border-radius: 10px;
}
.category-total {
  display: flex; align-items: center; gap: 10px;
  border-top: 1px dashed #e2e8f0; padding-top: 10px; margin-top: 4px;
  font-size: 13px; font-weight: 600;
}
.total-num { font-size: 16px; color: #1e293b; }

/* ── 渠道 ── */
.channel-group-label { font-size: 12px; color: #64748b; margin-bottom: 8px; font-weight: 600; }
.group-total { color: #1e293b; font-size: 13px; }
.channel-row { display: flex; align-items: center; gap: 6px; margin-bottom: 8px; }
.ch-name { width: 90px; font-size: 12px; display: flex; align-items: center; gap: 4px; }
.ch-code {
  font-size: 10px; background: #eff6ff; color: #3b82f6;
  padding: 1px 4px; border-radius: 4px; font-weight: 600;
}
.ch-bar-wrap { flex: 1; background: #f1f5f9; border-radius: 4px; height: 6px; overflow: hidden; }
.ch-bar { height: 100%; border-radius: 4px; transition: width .3s; }
.ch-right { display: flex; align-items: center; gap: 6px; }
.ch-pct { font-size: 11px; color: #64748b; min-width: 36px; }
.channel-total-row {
  display: flex; align-items: center; gap: 10px;
  border-top: 1px dashed #e2e8f0; padding-top: 8px; margin-top: 8px; font-size: 13px;
}

/* ── 月度图表 ── */
.monthly-chart {
  display: flex; gap: 2px; align-items: flex-end;
  height: 150px; padding: 0 2px; overflow: hidden;
}
.month-bar-wrap {
  flex: 1; display: flex; flex-direction: column;
  align-items: center; gap: 1px; height: 100%; justify-content: flex-end;
  min-width: 0; overflow: hidden;
}
.month-label { font-size: 9px; color: #94a3b8; white-space: nowrap; }
.month-bar-bg {
  width: 100%; flex: 1; background: #f1f5f9;
  border-radius: 3px 3px 0 0; display: flex; align-items: flex-end; overflow: hidden;
}
.month-bar-fill { width: 100%; border-radius: 3px 3px 0 0; transition: height .3s; min-height: 2px; }
.month-amount {
  font-size: 8px; color: #334155; font-weight: 600; text-align: center;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 100%;
}
.month-pct { font-size: 8px; color: #94a3b8; }
.month-holiday {
  font-size: 8px; color: #ef4444; text-align: center;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
  max-width: 100%; line-height: 1.2;
}
/* 节假日小圆点（替代溢出文字） */
.month-holiday-dot {
  width: 6px; height: 6px; border-radius: 50%; flex-shrink: 0; margin-top: 1px;
}
/* 节假日图例行 */
.month-holiday-row {
  display: flex; flex-wrap: wrap; gap: 4px; margin-top: 6px; padding: 0 2px;
}
.holiday-chip {
  font-size: 10px; padding: 2px 7px; border-radius: 10px; white-space: nowrap;
}
.chip-red   { background: #fef2f2; color: #dc2626; border: 1px solid #fca5a5; }
.chip-orange{ background: #fffbeb; color: #d97706; border: 1px solid #fcd34d; }
.month-legend { display: flex; gap: 12px; font-size: 11px; color: #94a3b8; margin-top: 6px; }
.month-legend i {
  display: inline-block; width: 10px; height: 10px;
  border-radius: 2px; margin-right: 3px; vertical-align: middle;
}
.pct-sum-hint { font-size: 12px; margin-top: 6px; color: #64748b; }
.sum-ok { color: #16a34a; font-weight: 600; }
.sum-warn { color: #dc2626; font-weight: 600; }

/* ── 月度占比精细配置 ── */
.month-alloc-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 10px;
  margin-bottom: 10px;
}
.month-alloc-item { text-align: center; }
.ma-header { display: flex; flex-direction: column; align-items: center; gap: 3px; margin-bottom: 4px; min-height: 38px; justify-content: flex-end; }
.ma-label { font-size: 13px; font-weight: 600; color: #334155; }
.ma-label.holiday-tag { color: #ef4444; }
.ma-amount { font-size: 11px; color: #64748b; margin-top: 4px; }
.total-item .ma-total-num { font-size: 20px; font-weight: 700; padding: 6px 0; }
.month-alloc-hint {
  font-size: 11px; color: #94a3b8; display: flex; align-items: center; gap: 4px;
}

/* ── 交叉矩阵表 ── */
.cross-table-wrap { overflow-x: auto; }
.cross-table { width: 100%; border-collapse: collapse; font-size: 12px; }
.cross-table th {
  background: #f8fafc; color: #475569;
  padding: 8px 10px; text-align: center;
  border-bottom: 2px solid #e2e8f0; white-space: nowrap;
}
.cross-table td {
  padding: 7px 10px; text-align: center;
  border-bottom: 1px solid #f1f5f9; vertical-align: middle;
}
.th-fixed, .td-fixed { text-align: left !important; min-width: 110px; }
.th-gift   { background: #eff6ff !important; }
.th-fresh  { background: #f0fdf4 !important; }
.th-cooked { background: #fff7ed !important; }
.th-new    { background: #faf5ff !important; }
.gift-bg   { background: #eff6ff; }
.fresh-bg  { background: #f0fdf4; }
.cooked-bg { background: #fff7ed; }
.new-bg    { background: #faf5ff; }
.td-amount { font-weight: 600; color: #1e293b; }
.td-pct-sm { font-size: 11px; color: #64748b; }
.td-calc   { font-weight: 600; color: #334155; }
.td-ratio  { background: #fafafa; }
.tr-even   { background: #fff; }
.tr-odd    { background: #fafcff; }
.tr-total  { background: #f0f9ff !important; font-size: 13px; }
.tr-diff   { background: #fffbf0 !important; font-size: 11px; color: #92400e; }
.ch-cell-name { display: flex; align-items: center; gap: 6px; }
.ch-badge { padding: 1px 5px; border-radius: 4px; font-size: 10px; font-weight: 700; }
.ch-badge.offline { background: #dbeafe; color: #1d4ed8; }
.ch-badge.online  { background: #fef3c7; color: #b45309; }
.diff-warn { color: #dc2626 !important; }
.diff-ok   { color: #16a34a !important; }
.cross-hint {
  font-size: 11px; color: #94a3b8; margin-top: 8px; display: flex; align-items: center; gap: 4px;
}

/* ── 假设 + 风险 ── */
.assumption-list {
  padding-left: 18px; margin: 0; font-size: 13px; color: #475569; line-height: 2;
}
.risk-list { display: flex; flex-direction: column; gap: 10px; }
.risk-item {
  display: flex; gap: 10px; align-items: flex-start; padding: 10px; border-radius: 8px;
}
.risk-high   { background: #fef2f2; border-left: 3px solid #ef4444; }
.risk-mid    { background: #fffbeb; border-left: 3px solid #f59e0b; }
.risk-icon   { font-size: 16px; flex-shrink: 0; }
.risk-title  { font-size: 13px; font-weight: 600; color: #1e293b; }
.risk-desc   { font-size: 12px; color: #64748b; margin-top: 2px; line-height: 1.5; }
</style>
