<template>
  <div class="history-platform">

    <!-- ═══ 顶部快照栏 ═══ -->
    <div class="snap-bar">
      <div class="snap-title">
        <el-icon><TrendCharts /></el-icon>
        <span>多维度历史数据分析平台</span>
        <el-tag type="warning" size="small">管理年度 2026.04-2027.03</el-tag>
      </div>

      <!-- 年度目标卡片组 -->
      <div class="snap-kpis">
        <!-- 2026年度目标（原有） -->
        <div class="kpi-card kpi-current">
          <div class="kpi-label">2026年度总目标</div>
          <div class="kpi-value kpi-gold">1.433亿</div>
          <div class="kpi-sub">当前完成 445.6万 · 3.1%</div>
        </div>

        <!-- ★ 新增：历史数据入口卡片 -->
        <div class="kpi-card kpi-history"
          v-for="yr in historyYears" :key="yr.year"
          :class="{ active: activeHistoryYear === yr.year }"
          @click="openHistory(yr.year)">
          <div class="kpi-label">
            <el-icon><Clock /></el-icon>
            {{ yr.year }}年历史数据
          </div>
          <div class="kpi-value" :style="{ color: yr.color }">{{ yr.total }}</div>
          <div class="kpi-sub">{{ yr.sub }}</div>
          <el-tag size="small" :type="yr.tagType" style="margin-top:4px">点击展开</el-tag>
        </div>

        <!-- 同期对比入口 -->
        <div class="kpi-card kpi-compare" :class="{ active: showCompare }" @click="showCompare = !showCompare">
          <div class="kpi-label"><el-icon><DataAnalysis /></el-icon> 同期对比</div>
          <div class="kpi-value" style="color:#67C23A">YoY / MoM</div>
          <div class="kpi-sub">年 / 季 / 月 / 周 / 天</div>
          <el-tag size="small" type="success" style="margin-top:4px">{{ showCompare ? '收起' : '展开' }}</el-tag>
        </div>
      </div>
    </div>

    <!-- ═══ 历史年度展开面板 ═══ -->
    <transition name="slide-down">
      <div v-if="activeHistoryYear" class="history-panel">
        <div class="hp-header">
          <div class="hp-title">
            <el-icon><Calendar /></el-icon>
            {{ activeHistoryYear }}年度销售数据明细
            <el-tag type="info" size="small">管理年 {{ activeHistoryYear }}.04 - {{ activeHistoryYear + 1 }}.03</el-tag>
          </div>
          <div style="display:flex;gap:8px;align-items:center">
            <el-button size="small" type="primary" plain @click="exportData">
              <el-icon><Download /></el-icon> 导出报表
            </el-button>
            <el-button size="small" text @click="activeHistoryYear = null">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="hp-body">
          <!-- 左侧：维度控制台 -->
          <div class="dim-console">
            <div class="dc-title"><el-icon><Operation /></el-icon> 维度控制台</div>
            <div class="dc-hint">拖拽维度到右侧空白区组合分析</div>

            <!-- 渠道维度 -->
            <div class="dim-group">
              <div class="dg-label">渠道</div>
              <div class="dim-tags">
                <div v-for="ch in channels" :key="ch.code"
                  class="dim-tag draggable-tag"
                  :class="{ 'tag-active': selectedDims.channels.includes(ch.code) }"
                  draggable="true"
                  @dragstart="onDragStart('channel', ch)"
                  @click="toggleDim('channels', ch.code)">
                  <el-icon class="drag-icon"><Grid /></el-icon>
                  {{ ch.name }}
                  <span class="tag-val">{{ ch.amount }}万</span>
                </div>
              </div>
            </div>

            <!-- 品类维度 -->
            <div class="dim-group">
              <div class="dg-label">品类</div>
              <div class="dim-tags">
                <!-- 一级 -->
                <div v-for="cat in categories" :key="cat.code"
                  class="dim-tag draggable-tag"
                  :class="{ 'tag-active': selectedDims.categories.includes(cat.code), 'has-children': cat.children }"
                  draggable="true"
                  @dragstart="onDragStart('category', cat)"
                  @click="toggleCatExpand(cat.code)">
                  <el-icon class="drag-icon"><Grid /></el-icon>
                  <el-icon v-if="cat.children" style="font-size:10px">
                    <ArrowDown v-if="expandedCats.includes(cat.code)" />
                    <ArrowRight v-else />
                  </el-icon>
                  {{ cat.name }}
                  <span class="tag-val">{{ cat.amount }}万</span>
                </div>
                <!-- 礼盒三级 -->
                <template v-if="expandedCats.includes('gift')">
                  <div v-for="sub in giftSubCategories" :key="sub.code"
                    class="dim-tag draggable-tag sub-tag"
                    :class="{ 'tag-active': selectedDims.categories.includes(sub.code) }"
                    draggable="true"
                    @dragstart="onDragStart('category', sub)"
                    @click.stop="toggleDim('categories', sub.code)">
                    <el-icon class="drag-icon"><Grid /></el-icon>
                    └ {{ sub.name }}
                    <span class="tag-val">{{ sub.amount }}万</span>
                  </div>
                </template>
              </div>
            </div>

            <!-- 时间维度 -->
            <div class="dim-group">
              <div class="dg-label">时间</div>
              <div class="dim-tags">
                <div v-for="tl in timeLevels" :key="tl.code"
                  class="dim-tag draggable-tag"
                  :class="{ 'tag-active': selectedDims.timeLevel === tl.code }"
                  draggable="true"
                  @dragstart="onDragStart('time', tl)"
                  @click="selectedDims.timeLevel = tl.code; refreshTable()">
                  <el-icon class="drag-icon"><Grid /></el-icon>
                  {{ tl.name }}
                </div>
              </div>
            </div>
          </div>

          <!-- 右侧：数据展示区 -->
          <div class="data-area"
            @dragover.prevent="dragOverArea = true"
            @dragleave="dragOverArea = false"
            @drop="onDropToArea">

            <!-- 拖放提示 -->
            <transition name="fade">
              <div v-if="dragOverArea" class="drop-hint">
                <el-icon style="font-size:32px"><Plus /></el-icon>
                <div>松开鼠标添加维度</div>
              </div>
            </transition>

            <!-- 已选维度面包屑 -->
            <div class="selected-dims-bar" v-if="hasSelectedDims">
              <span class="sdb-label">当前维度：</span>
              <el-tag v-for="ch in selectedDims.channels" :key="ch" closable size="small" type="primary"
                @close="removeDim('channels', ch)" style="margin-right:4px">
                渠道: {{ getChannelName(ch) }}
              </el-tag>
              <el-tag v-for="cat in selectedDims.categories" :key="cat" closable size="small" type="success"
                @close="removeDim('categories', cat)" style="margin-right:4px">
                品类: {{ getCatName(cat) }}
              </el-tag>
              <el-tag v-if="selectedDims.timeLevel" closable size="small" type="warning"
                @close="selectedDims.timeLevel = ''; refreshTable()">
                时间: {{ getTimeName(selectedDims.timeLevel) }}
              </el-tag>
              <el-button size="small" text type="danger" @click="clearDims" style="margin-left:8px">
                清空维度
              </el-button>
            </div>
            <div v-else class="drop-empty-hint">
              <el-icon style="font-size:24px;color:#c0c4cc"><Grid /></el-icon>
              <span>从左侧拖拽维度到此处，或直接点击左侧维度标签</span>
            </div>

            <!-- 汇总 KPI -->
            <div class="summary-kpis" v-if="hasSelectedDims || true">
              <div class="sk-item" v-for="s in summaryKpis" :key="s.label">
                <div class="sk-label">{{ s.label }}</div>
                <div class="sk-value" :style="{ color: s.color }">{{ s.value }}</div>
                <div class="sk-trend" v-if="s.trend">
                  <span :style="{ color: s.trend > 0 ? '#67C23A' : '#F56C6C' }">
                    {{ s.trend > 0 ? '▲' : '▼' }}{{ Math.abs(s.trend) }}%
                  </span>
                  <span style="color:#999;font-size:11px"> vs {{ activeHistoryYear - 1 }}年</span>
                </div>
              </div>
            </div>

            <!-- 数据明细表 -->
            <el-table :data="tableData" stripe max-height="380" style="margin-top:12px"
              v-loading="tableLoading"
              :default-sort="{ prop: 'amount', order: 'descending' }">
              <el-table-column :label="currentDimLabel" min-width="140" fixed>
                <template #default="{ row }">
                  <span class="row-name" @click="drillInto(row)">
                    <el-icon v-if="row.drillable" style="color:#409EFF;font-size:12px"><ArrowRight /></el-icon>
                    {{ row.label }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="销售额（万）" prop="amount" sortable min-width="110" align="right">
                <template #default="{ row }">
                  <span class="num-primary">{{ row.amount }}</span>
                </template>
              </el-table-column>
              <el-table-column label="占比" min-width="80" align="right">
                <template #default="{ row }">
                  <span class="num-pct">{{ row.pct }}%</span>
                </template>
              </el-table-column>
              <el-table-column label="销量（件）" prop="qty" sortable min-width="100" align="right">
                <template #default="{ row }">{{ row.qty }}</template>
              </el-table-column>
              <el-table-column label="同比增减" min-width="100" align="right">
                <template #default="{ row }">
                  <span :style="{ color: row.yoy >= 0 ? '#67C23A' : '#F56C6C', fontWeight: 600 }">
                    {{ row.yoy >= 0 ? '+' : '' }}{{ row.yoy }}%
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="趋势" min-width="100" align="center">
                <template #default="{ row }">
                  <div class="mini-bar">
                    <div class="mb-fill" :style="{ width: row.pct + '%', background: row.yoy >= 0 ? '#409EFF' : '#F56C6C' }" />
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </transition>

    <!-- ═══ 同期对比面板 ═══ -->
    <transition name="slide-down">
      <div v-if="showCompare" class="compare-panel">
        <div class="cp-header">
          <div class="cp-title">
            <el-icon><DataAnalysis /></el-icon>
            同期对比分析（2026 vs 2025 vs 2024）
          </div>
          <div style="display:flex;gap:8px;align-items:center">
            <!-- 时间粒度切换 -->
            <el-radio-group v-model="compareGranularity" size="small" @change="refreshCompare">
              <el-radio-button value="year">年</el-radio-button>
              <el-radio-button value="quarter">季度</el-radio-button>
              <el-radio-button value="month">月</el-radio-button>
              <el-radio-button value="week">周</el-radio-button>
              <el-radio-button value="day">天</el-radio-button>
            </el-radio-group>
            <el-button size="small" type="primary" plain @click="exportCompare">
              <el-icon><Download /></el-icon> 导出
            </el-button>
            <el-button size="small" text @click="showCompare = false"><el-icon><Close /></el-icon></el-button>
          </div>
        </div>

        <!-- 图表区 -->
        <div class="cp-charts">
          <div class="cp-chart-main" ref="compareChartRef" style="height:300px"></div>
          <div class="cp-chart-side">
            <!-- 同期对比小卡片 -->
            <div class="cmp-card" v-for="cmp in compareCards" :key="cmp.label">
              <div class="cc-label">{{ cmp.label }}</div>
              <div class="cc-row">
                <div class="cc-year" v-for="yr in cmp.years" :key="yr.year">
                  <div class="ccy-label">{{ yr.year }}年</div>
                  <div class="ccy-val" :style="{ color: yr.color }">{{ yr.value }}</div>
                  <div class="ccy-yoy" v-if="yr.yoy !== undefined">
                    <span :style="{ color: yr.yoy >= 0 ? '#67C23A' : '#F56C6C' }">
                      {{ yr.yoy >= 0 ? '▲' : '▼' }}{{ Math.abs(yr.yoy) }}%
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 同期对比明细表 -->
        <el-table :data="compareTableData" stripe max-height="280" style="margin-top:12px">
          <el-table-column :label="granularityLabel" min-width="100" fixed>
            <template #default="{ row }"><span style="font-weight:600">{{ row.period }}</span></template>
          </el-table-column>
          <el-table-column label="2026年（万）" min-width="100" align="right">
            <template #default="{ row }"><span style="color:#E6A23C;font-weight:600">{{ row.y2026 }}</span></template>
          </el-table-column>
          <el-table-column label="2025年（万）" min-width="100" align="right">
            <template #default="{ row }"><span style="color:#409EFF">{{ row.y2025 }}</span></template>
          </el-table-column>
          <el-table-column label="2024年（万）" min-width="100" align="right">
            <template #default="{ row }"><span style="color:#909399">{{ row.y2024 }}</span></template>
          </el-table-column>
          <el-table-column label="同比26vs25" min-width="100" align="right">
            <template #default="{ row }">
              <span :style="{ color: row.yoy2526 >= 0 ? '#67C23A' : '#F56C6C', fontWeight: 600 }">
                {{ row.yoy2526 >= 0 ? '+' : '' }}{{ row.yoy2526 }}%
              </span>
            </template>
          </el-table-column>
          <el-table-column label="同比25vs24" min-width="100" align="right">
            <template #default="{ row }">
              <span :style="{ color: row.yoy2425 >= 0 ? '#67C23A' : '#F56C6C' }">
                {{ row.yoy2425 >= 0 ? '+' : '' }}{{ row.yoy2425 }}%
              </span>
            </template>
          </el-table-column>
          <el-table-column label="趋势" min-width="120" align="center">
            <template #default="{ row }">
              <div class="trend-bars">
                <div class="tb-bar" v-for="(v, i) in [row.y2024, row.y2025, row.y2026]" :key="i"
                  :style="{ height: (v / maxCompareVal * 40) + 'px', background: ['#909399','#409EFF','#E6A23C'][i] }" />
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </transition>

    <!-- ═══ 主内容区（当无历史面板展开时显示） ═══ -->
    <div class="main-hint" v-if="!activeHistoryYear && !showCompare">
      <el-empty description="点击上方历史数据卡片展开详细分析，或点击同期对比查看年度对比">
        <template #image>
          <el-icon style="font-size:64px;color:#c0c4cc"><TrendCharts /></el-icon>
        </template>
        <el-button type="primary" @click="openHistory(2025)">查看2025年历史数据</el-button>
        <el-button @click="showCompare = true" style="margin-left:12px">打开同期对比</el-button>
      </el-empty>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, type Ref } from 'vue'
import request from '@/utils/request'
import * as echarts from 'echarts'
import {
  TrendCharts, Clock, DataAnalysis, Calendar, Operation, Grid,
  ArrowDown, ArrowRight, Plus, Close, Download, Back
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const BASE = '/finance/budget-drilldown'

// ── 顶部历史年度入口 ──────────────────────────────────────────
const historyYears = ref([
  { year: 2024, total: '加载中...', sub: '管理年实际完成', color: '#909399', tagType: 'info' as const },
  { year: 2025, total: '加载中...', sub: '管理年实际完成', color: '#409EFF', tagType: 'primary' as const },
])

const activeHistoryYear = ref<number | null>(null)
const showCompare = ref(false)

function openHistory(year: number) {
  activeHistoryYear.value = activeHistoryYear.value === year ? null : year
  if (activeHistoryYear.value) refreshTable()
}

// ── 维度数据 ──────────────────────────────────────────────────
const channels = [
  { code: 'DS',  name: '私域+抖音', amount: 3536 },
  { code: 'KXL', name: '克西路店',  amount: 2980 },
  { code: 'BJL', name: '北京路店',  amount: 2364 },
  { code: 'QNL', name: '青年路店',  amount: 1808 },
  { code: 'HBL', name: '河北路店',  amount: 1311 },
  { code: 'NHL', name: '南湖店',    amount: 596  },
  { code: 'JD',  name: '天猫京东',  amount: 1738 },
]

const categories = [
  { code: 'gift',    name: '礼盒',      amount: 7560, children: true },
  { code: 'fresh',   name: '生鲜',      amount: 3200, children: false },
  { code: 'cooked',  name: '熟食+其他', amount: 1480, children: false },
  { code: 'newprod', name: '新品',      amount: 560,  children: false },
]

const giftSubCategories = [
  { code: 'gift_fullsheep', name: '全羊礼盒', amount: 3800 },
  { code: 'gift_selected',  name: '精选礼盒', amount: 2400 },
  { code: 'gift_premium',   name: '精品礼盒', amount: 1360 },
]

const timeLevels = [
  { code: 'year',    name: '年度' },
  { code: 'quarter', name: '季度' },
  { code: 'month',   name: '月度' },
  { code: 'week',    name: '周' },
  { code: 'day',     name: '日' },
]

const expandedCats = ref<string[]>([])

function toggleCatExpand(code: string) {
  const cat = categories.find(c => c.code === code)
  if (cat?.children) {
    const idx = expandedCats.value.indexOf(code)
    if (idx >= 0) expandedCats.value.splice(idx, 1)
    else expandedCats.value.push(code)
  } else {
    toggleDim('categories', code)
  }
}

// ── 已选维度 ──────────────────────────────────────────────────
const selectedDims = ref({
  channels: [] as string[],
  categories: [] as string[],
  timeLevel: 'month',
})

const hasSelectedDims = computed(() =>
  selectedDims.value.channels.length > 0 ||
  selectedDims.value.categories.length > 0
)

const currentDimLabel = computed(() => {
  if (selectedDims.value.channels.length > 0 && selectedDims.value.categories.length > 0) return '渠道 × 品类'
  if (selectedDims.value.channels.length > 0) return '渠道'
  if (selectedDims.value.categories.length > 0) return '品类'
  return getTimeName(selectedDims.value.timeLevel)
})

function toggleDim(type: 'channels' | 'categories', code: string) {
  const arr = selectedDims.value[type] as string[]
  const idx = arr.indexOf(code)
  if (idx >= 0) arr.splice(idx, 1)
  else arr.push(code)
  refreshTable()
}

function removeDim(type: 'channels' | 'categories', code: string) {
  const arr = selectedDims.value[type] as string[]
  const idx = arr.indexOf(code)
  if (idx >= 0) { arr.splice(idx, 1); refreshTable() }
}

function clearDims() {
  selectedDims.value.channels = []
  selectedDims.value.categories = []
  selectedDims.value.timeLevel = 'month'
  refreshTable()
}

function getChannelName(code: string) { return channels.find(c => c.code === code)?.name || code }
function getCatName(code: string) {
  return categories.find(c => c.code === code)?.name ||
    giftSubCategories.find(c => c.code === code)?.name || code
}
function getTimeName(code: string) { return timeLevels.find(t => t.code === code)?.name || code }

// ── 拖拽 ──────────────────────────────────────────────────────
const dragOverArea = ref(false)
let dragPayload: { dimType: string; item: any } | null = null

function onDragStart(dimType: string, item: any) {
  dragPayload = { dimType, item }
}

function onDropToArea() {
  dragOverArea.value = false
  if (!dragPayload) return
  const { dimType, item } = dragPayload
  if (dimType === 'channel') {
    if (!selectedDims.value.channels.includes(item.code))
      selectedDims.value.channels.push(item.code)
  } else if (dimType === 'category') {
    if (!selectedDims.value.categories.includes(item.code))
      selectedDims.value.categories.push(item.code)
  } else if (dimType === 'time') {
    selectedDims.value.timeLevel = item.code
  }
  dragPayload = null
  refreshTable()
}

// ── 表格数据（对接真实后端API） ─────────────────────────
const tableData = ref<any[]>([])
const tableLoading = ref(false)

const summaryKpis = ref([
  { label: '年度销售额', value: '...', color: '#409EFF', trend: 0 },
  { label: '销售件数',   value: '...', color: '#67C23A', trend: 0 },
  { label: '客单价',     value: '...', color: '#E6A23C', trend: 0 },
  { label: '最高月份',   value: '...', color: '#F56C6C', trend: undefined as number | undefined },
])

// v 单位：元
function fmtAmt(v: number): string {
  if (v >= 100000000) return (v / 100000000).toFixed(2) + '亿'
  if (v >= 10000) return (v / 10000).toFixed(0) + '万'
  return v.toFixed(0) + '元'
}
function fmtNum(v: number): string {
  if (v >= 10000) return (v / 10000).toFixed(1) + '万件'
  return v.toLocaleString() + '件'
}

/** 将 timeLevel 字符串转换为后端 timeLevel 数字 */
function timeLevelCode(level: string): number {
  const map: Record<string, number> = { year: 1, quarter: 2, month: 3, week: 4, day: 5 }
  return map[level] ?? 3
}

async function refreshTable() {
  const yr = activeHistoryYear.value
  if (!yr) return
  tableLoading.value = true
  try {
    const level = selectedDims.value.timeLevel
    const tl = timeLevelCode(level)
    const ch = selectedDims.value.channels.length > 0 ? selectedDims.value.channels.join(',') : undefined
    const grp = selectedDims.value.categories.length > 0 ? selectedDims.value.categories.join(',') : undefined

    const res = await request.get(`${BASE}/hist-sales`, {
      params: { fiscalYear: yr, timeLevel: tl, channelCode: ch, budgetGroup: grp },
      timeout: 8000
    })
    if (res.code === 200 && res.data?.length > 0) {
      tableData.value = res.data.map((r: any) => ({
        label: r.label || r.timeKey,
        amount: Math.round(Number(r.actual) / 10000 * 10) / 10,  // 元→万
        target: Math.round(Number(r.target) / 10000 * 10) / 10,
        qty: r.qty != null ? Number(r.qty) : Math.round(Number(r.actual) / 480),
        pct: Number(r.actual) > 0 && Number(r.target) > 0
          ? Math.round(Number(r.actual) / Number(r.target) * 1000) / 10
          : 0,
        yoy: r.yoy || 0,
        rate: r.rate || 0,
        drillable: r.hasChild !== false && tl < 5,
        isFuture: r.isFuture || false,
        gap: Math.round(Number(r.gap) / 10000 * 10) / 10,
      }))
      // 更新 summaryKpis
      const totalActual = tableData.value.reduce((s, r) => s + r.amount, 0)  // 单位：万
      const totalQty = tableData.value.reduce((s, r) => s + r.qty, 0)
      const maxRow = [...tableData.value].sort((a, b) => b.amount - a.amount)[0]
      // totalActual已是万元，直接格式化显示
      summaryKpis.value[0].value = totalActual >= 10000
        ? (totalActual / 10000).toFixed(2) + '亿'
        : totalActual.toFixed(0) + '万'
      summaryKpis.value[1].value = fmtNum(totalQty)
      summaryKpis.value[2].value = totalQty > 0 ? Math.round(totalActual * 10000 / totalQty) + '元' : '-'
      summaryKpis.value[3].value = maxRow ? (maxRow.label + ' (' + maxRow.pct.toFixed(1) + '%)') : '-'
    } else {
      tableData.value = []
    }
  } catch (e) {
    console.error('refreshTable error', e)
    tableData.value = []
  } finally {
    tableLoading.value = false
  }
}

/** 加载历史年度汇总数据（顶部卡片）*/
async function loadHistoryYearSummary() {
  for (let i = 0; i < historyYears.value.length; i++) {
    const yr = historyYears.value[i]
    try {
      const res = await request.get(`${BASE}/hist-sales`, {
        params: { fiscalYear: yr.year, timeLevel: 1 },
        timeout: 5000
      })
      if (res.code === 200 && res.data?.length > 0) {
        const total = res.data.reduce((s: number, r: any) => s + Number(r.actual), 0)
        historyYears.value[i] = {
          ...yr,
          total: fmtAmt(total),
          sub: `${yr.year}财年实际完成`
        }
      } else {
        historyYears.value[i] = { ...yr, total: '暂无数据', sub: `${yr.year}财年` }
      }
    } catch (e) {
      console.warn('loadHistoryYearSummary error', yr.year, e)
      historyYears.value[i] = { ...yr, total: '加载失败', sub: `${yr.year}财年` }
    }
  }
}

function drillInto(row: any) {
  if (!row.drillable) return
  ElMessage.info(`下钻到 ${row.label} 的明细数据（对接后端后展示）`)
}

// ── 同期对比数据 ───────────────────────────────────────────────
const compareGranularity = ref('month')
const compareChartRef = ref<HTMLElement>()
let compareChart: echarts.ECharts | null = null

const granularityLabel = computed(() => {
  const map: Record<string, string> = { year: '年份', quarter: '季度', month: '月份', week: '周', day: '日期' }
  return map[compareGranularity.value] || '时间'
})

const compareCards = [
  {
    label: '全年销售额',
    years: [
      { year: 2024, value: '8,920万', color: '#909399' },
      { year: 2025, value: '1.187亿', color: '#409EFF', yoy: 33.1 },
      { year: 2026, value: '1.433亿(目标)', color: '#E6A23C', yoy: 20.7 },
    ]
  },
  {
    label: '春节旺季销售',
    years: [
      { year: 2024, value: '4,731万', color: '#909399' },
      { year: 2025, value: '6,296万', color: '#409EFF', yoy: 33.1 },
      { year: 2026, value: '8,100万(目标)', color: '#E6A23C', yoy: 28.6 },
    ]
  },
  {
    label: '中秋季销售',
    years: [
      { year: 2024, value: '699万', color: '#909399' },
      { year: 2025, value: '982万', color: '#409EFF', yoy: 40.5 },
      { year: 2026, value: '1,185万(目标)', color: '#E6A23C', yoy: 20.7 },
    ]
  },
]

const compareTableData = ref<any[]>([])
const maxCompareVal = ref(6300)

async function refreshCompare() {
  const g = compareGranularity.value
  try {
    const res = await request.get(`${BASE}/year-compare`, {
      params: { granularity: g },
      timeout: 10000
    })
    if (res.code === 200 && res.data?.length > 0) {
      const rows = res.data
      compareTableData.value = rows
      maxCompareVal.value = Math.max(...rows.map((r: any) => Math.max(r.y2026 || 0, r.y2025 || 0, r.y2024 || 0)))
      nextTick(() => renderCompareChart(rows))
    } else {
      // fallback to static data if no DB data yet
      loadCompareFallback(g)
    }
  } catch (e) {
    console.warn('yearCompare API error, using fallback', e)
    loadCompareFallback(g)
  }
}

function loadCompareFallback(g: string) {
  const data: Record<string, any[]> = {
    month: [
      { period: '4月',  y2026: 372,  y2025: 312,  y2024: 272,  yoy2526: 19.2,  yoy2425: 14.7 },
      { period: '5月',  y2026: 358,  y2025: 460,  y2024: 227,  yoy2526: -22.2, yoy2425: 102.6 },
      { period: '6月',  y2026: 473,  y2025: 349,  y2024: 501,  yoy2526: 35.5,  yoy2425: -30.3 },
      { period: '7月',  y2026: 293,  y2025: 297,  y2024: 219,  yoy2526: -1.3,  yoy2425: 35.6 },
      { period: '8月',  y2026: 343,  y2025: 337,  y2024: 259,  yoy2526: 1.8,   yoy2425: 30.1 },
      { period: '9月',  y2026: 1185, y2025: 1235, y2024: 877,  yoy2526: -4.0,  yoy2425: 40.8 },
      { period: '10月', y2026: 602,  y2025: 819,  y2024: 507,  yoy2526: -26.5, yoy2425: 61.5 },
      { period: '11月', y2026: 884,  y2025: 1037, y2024: 1021, yoy2526: -14.8, yoy2425: 1.6 },
      { period: '12月', y2026: 1476, y2025: 1323, y2024: 1480, yoy2526: 11.6,  yoy2425: -10.6 },
      { period: '1月',  y2026: 5763, y2025: 2782, y2024: 6360, yoy2526: 107.2, yoy2425: -56.3 },
      { period: '2月',  y2026: 1556, y2025: 4168, y2024: 253,  yoy2526: -62.7, yoy2425: 1547.0 },
      { period: '3月',  y2026: 295,  y2025: 318,  y2024: 232,  yoy2526: -7.2,  yoy2425: 37.1 },
    ],
    quarter: [
      { period: 'Q1(4-6月)',   y2026: 1203, y2025: 1121, y2024: 1000, yoy2526: 7.3,  yoy2425: 12.1 },
      { period: 'Q2(7-9月)',   y2026: 1821, y2025: 1869, y2024: 1355, yoy2526: -2.6, yoy2425: 37.9 },
      { period: 'Q3(10-12月)', y2026: 2962, y2025: 3179, y2024: 3008, yoy2526: -6.8, yoy2425: 5.7 },
      { period: 'Q4(1-3月)',   y2026: 7614, y2025: 7268, y2024: 6845, yoy2526: 4.8,  yoy2425: 6.2 },
    ],
    year: [
      { period: '管理年度', y2026: 14330, y2025: 13438, y2024: 12207, yoy2526: 6.6, yoy2425: 10.1 },
    ],
  }
  const rows = data[g] || data.month
  compareTableData.value = rows
  maxCompareVal.value = Math.max(...rows.map((r: any) => Math.max(r.y2026, r.y2025, r.y2024)))
  nextTick(() => renderCompareChart(rows))
}

function renderCompareChart(rows: any[]) {
  if (!compareChartRef.value) return
  if (!compareChart) {
    compareChart = echarts.init(compareChartRef.value)
  }
  compareChart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: {
      data: ['2026年(目标)', '2025年', '2024年'],
      textStyle: { color: '#ccc' }, top: 8,
    },
    grid: { left: 60, right: 20, top: 40, bottom: 40 },
    xAxis: {
      type: 'category',
      data: rows.map(r => r.period),
      axisLabel: { color: '#aaa', fontSize: 11 },
      axisLine: { lineStyle: { color: '#444' } },
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#aaa', fontSize: 11, formatter: (v: number) => v >= 1000 ? (v / 10000).toFixed(1) + '亿' : v + '万' },
      splitLine: { lineStyle: { color: '#333' } },
    },
    series: [
      {
        name: '2024年', type: 'bar', data: rows.map(r => r.y2024),
        itemStyle: { color: '#606266' }, barMaxWidth: 20,
      },
      {
        name: '2025年', type: 'bar', data: rows.map(r => r.y2025),
        itemStyle: { color: '#409EFF' }, barMaxWidth: 20,
      },
      {
        name: '2026年(目标)', type: 'line', data: rows.map(r => r.y2026),
        lineStyle: { color: '#E6A23C', width: 2 },
        itemStyle: { color: '#E6A23C' },
        symbol: 'circle', symbolSize: 6,
        areaStyle: { color: 'rgba(230,162,60,0.1)' },
      },
    ]
  })
}

// ── 导出（v3） ────────────────────────────────────────────────
async function exportData() {
  const yr = activeHistoryYear.value
  if (!yr) return
  const tl = timeLevelCode(selectedDims.value.timeLevel)
  const ch = selectedDims.value.channels.length > 0 ? selectedDims.value.channels.join(',') : undefined
  const grp = selectedDims.value.categories.length > 0 ? selectedDims.value.categories.join(',') : undefined

  ElMessage.info(`正在生成${yr}年度Excel，请稍候...`)
  try {
    const params = new URLSearchParams({ fiscalYear: String(yr), timeLevel: String(tl) })
    if (ch) params.append('channelCode', ch)
    if (grp) params.append('budgetGroup', grp)
    const resp = await fetch(`/api${BASE}/export-hist-sales?${params.toString()}`)
    if (!resp.ok) throw new Error(`HTTP ${resp.status}`)
    const blob = await resp.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${yr}年度销售明细.xlsx`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败，请重试')
    console.error('exportData error', e)
  }
}

async function exportCompare() {
  ElMessage.info('正在导出同期对比报表，请稍候...')
  try {
    const params = new URLSearchParams({ granularity: compareGranularity.value })
    const resp = await fetch(`/api${BASE}/export-compare?${params.toString()}`)
    if (!resp.ok) throw new Error(`HTTP ${resp.status}`)
    const blob = await resp.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `同期对比分析_${compareGranularity.value}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败，请重试')
    console.error('exportCompare error', e)
  }
}

// ── 初始化 ────────────────────────────────────────────────────
onMounted(async () => {
  // 异步加载历史年度汇总
  loadHistoryYearSummary()
  // 默认展示2025年历史数据
  openHistory(2025)
  // 默认展示同期对比
  showCompare.value = true
  refreshCompare()
})
</script>

<style scoped>
.history-platform {
  background: #0f1929;
  min-height: 100vh;
  color: #e0e6f0;
  padding: 12px;
  font-family: 'Microsoft YaHei', sans-serif;
}

/* ── 顶部快照栏 ── */
.snap-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(135deg, #1a2740 0%, #0d1e35 100%);
  border: 1px solid #2a3f5f;
  border-radius: 8px;
  padding: 10px 16px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.snap-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 700;
  color: #e0e6f0;
  white-space: nowrap;
  margin-right: 8px;
}
.snap-kpis {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  flex: 1;
}
.kpi-card {
  background: rgba(255,255,255,0.04);
  border: 1px solid #2a3f5f;
  border-radius: 8px;
  padding: 10px 14px;
  cursor: pointer;
  transition: all 0.2s;
  min-width: 130px;
}
.kpi-card:hover, .kpi-card.active {
  border-color: #409EFF;
  background: rgba(64,158,255,0.12);
  transform: translateY(-1px);
}
.kpi-current { border-left: 3px solid #E6A23C; }
.kpi-history { border-left: 3px solid #409EFF; }
.kpi-compare { border-left: 3px solid #67C23A; }
.kpi-label { font-size: 11px; color: #909399; display: flex; align-items: center; gap: 4px; }
.kpi-value { font-size: 18px; font-weight: 700; margin: 4px 0 2px; }
.kpi-gold { color: #E6A23C; }
.kpi-sub { font-size: 11px; color: #606266; }

/* ── 历史面板 ── */
.history-panel {
  background: #131f30;
  border: 1px solid #2a3f5f;
  border-radius: 8px;
  margin-bottom: 12px;
  overflow: hidden;
}
.hp-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  background: linear-gradient(90deg, #1a2f50 0%, #131f30 100%);
  border-bottom: 1px solid #2a3f5f;
}
.hp-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #e0e6f0;
}
.hp-body {
  display: flex;
  height: 520px;
}

/* ── 维度控制台 ── */
.dim-console {
  width: 220px;
  background: #0d1927;
  border-right: 1px solid #2a3f5f;
  padding: 12px;
  overflow-y: auto;
  flex-shrink: 0;
}
.dc-title {
  font-size: 12px;
  font-weight: 700;
  color: #909399;
  text-transform: uppercase;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 4px;
}
.dc-hint {
  font-size: 11px;
  color: #606266;
  margin-bottom: 12px;
  padding: 4px 6px;
  background: rgba(64,158,255,0.08);
  border-radius: 4px;
  border-left: 2px solid #409EFF;
}
.dim-group { margin-bottom: 14px; }
.dg-label {
  font-size: 11px;
  font-weight: 700;
  color: #5b7fa6;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 6px;
  padding-bottom: 4px;
  border-bottom: 1px solid #1e3050;
}
.dim-tags { display: flex; flex-direction: column; gap: 4px; }
.dim-tag {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 5px 8px;
  background: rgba(255,255,255,0.03);
  border: 1px solid #1e3050;
  border-radius: 4px;
  font-size: 12px;
  color: #b0bec5;
  cursor: pointer;
  transition: all 0.15s;
  user-select: none;
}
.dim-tag:hover { border-color: #409EFF; color: #409EFF; background: rgba(64,158,255,0.08); }
.dim-tag.tag-active { border-color: #409EFF; background: rgba(64,158,255,0.18); color: #66b1ff; }
.dim-tag.sub-tag { margin-left: 12px; font-size: 11px; }
.drag-icon { font-size: 10px; color: #4a5568; flex-shrink: 0; }
.tag-val { margin-left: auto; font-size: 11px; color: #5b7fa6; }

/* ── 数据区 ── */
.data-area {
  flex: 1;
  padding: 12px 16px;
  overflow-y: auto;
  position: relative;
}
.drop-hint {
  position: absolute;
  inset: 0;
  background: rgba(64,158,255,0.1);
  border: 2px dashed #409EFF;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #409EFF;
  font-size: 14px;
  z-index: 10;
  pointer-events: none;
}
.drop-empty-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #4a5568;
  font-size: 12px;
  padding: 8px;
  border: 1px dashed #2a3f5f;
  border-radius: 6px;
  margin-bottom: 10px;
}
.selected-dims-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  margin-bottom: 10px;
  padding: 6px 10px;
  background: rgba(64,158,255,0.06);
  border-radius: 6px;
  border: 1px solid #1e3050;
}
.sdb-label { font-size: 11px; color: #909399; white-space: nowrap; }

/* 汇总KPI */
.summary-kpis {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.sk-item {
  flex: 1;
  min-width: 110px;
  background: rgba(255,255,255,0.04);
  border: 1px solid #1e3050;
  border-radius: 6px;
  padding: 8px 12px;
}
.sk-label { font-size: 11px; color: #909399; margin-bottom: 2px; }
.sk-value { font-size: 16px; font-weight: 700; }
.sk-trend { font-size: 11px; margin-top: 2px; }

/* 表格数字 */
.num-primary { color: #409EFF; font-weight: 600; }
.num-pct { color: #909399; }
.row-name { cursor: pointer; display: flex; align-items: center; gap: 4px; color: #e0e6f0; }
.row-name:hover { color: #409EFF; }

/* mini bar */
.mini-bar {
  height: 6px;
  background: #1e3050;
  border-radius: 3px;
  overflow: hidden;
  width: 100%;
}
.mb-fill { height: 100%; border-radius: 3px; transition: width 0.3s; }

/* ── 同期对比面板 ── */
.compare-panel {
  background: #131f30;
  border: 1px solid #2a3f5f;
  border-radius: 8px;
  padding: 14px 16px;
  margin-bottom: 12px;
}
.cp-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.cp-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #e0e6f0;
}
.cp-charts {
  display: flex;
  gap: 12px;
}
.cp-chart-main { flex: 1; }
.cp-chart-side {
  width: 300px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.cmp-card {
  background: rgba(255,255,255,0.04);
  border: 1px solid #1e3050;
  border-radius: 6px;
  padding: 8px 12px;
}
.cc-label { font-size: 11px; color: #909399; margin-bottom: 6px; }
.cc-row { display: flex; gap: 8px; }
.cc-year { flex: 1; }
.ccy-label { font-size: 10px; color: #606266; }
.ccy-val { font-size: 13px; font-weight: 700; }
.ccy-yoy { font-size: 11px; margin-top: 2px; }

/* 趋势小柱 */
.trend-bars {
  display: flex;
  align-items: flex-end;
  gap: 2px;
  height: 40px;
  justify-content: center;
}
.tb-bar { width: 12px; border-radius: 2px 2px 0 0; transition: height 0.3s; }

/* ── 动画 ── */
.slide-down-enter-active, .slide-down-leave-active {
  transition: all 0.3s ease;
}
.slide-down-enter-from, .slide-down-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

/* ── 主提示区 ── */
.main-hint {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 0;
}

/* ── Element Plus 表格暗色覆盖 ── */
:deep(.el-table) {
  background: transparent;
  color: #c0cfe0;
}
:deep(.el-table tr) { background: transparent; }
:deep(.el-table th) { background: #1a2740 !important; color: #8ea6c0; font-size: 12px; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: rgba(255,255,255,0.02);
}
:deep(.el-table__body tr:hover > td) { background: rgba(64,158,255,0.08) !important; }
:deep(.el-table td) { border-bottom-color: #1e3050; }
:deep(.el-table th) { border-bottom-color: #2a3f5f; }
:deep(.el-empty__description) { color: #606266; }

/* ── 滚动条 ── */
.dim-console::-webkit-scrollbar,
.data-area::-webkit-scrollbar { width: 4px; }
.dim-console::-webkit-scrollbar-track,
.data-area::-webkit-scrollbar-track { background: transparent; }
.dim-console::-webkit-scrollbar-thumb,
.data-area::-webkit-scrollbar-thumb { background: #2a3f5f; border-radius: 2px; }
</style>
