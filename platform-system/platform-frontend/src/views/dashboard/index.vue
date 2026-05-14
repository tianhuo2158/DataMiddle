<template>
  <div class="dashboard-wrapper" :class="[`skin-${currentSkin}`, `view-${viewMode}`]">
    <!-- =================== 工具栏 =================== -->
    <div class="dashboard-toolbar">
      <div class="toolbar-left">
        <span class="toolbar-title">
          <el-icon><Monitor /></el-icon>
          数据大屏
        </span>
        <div class="template-tabs">
          <button
            v-for="tpl in templates"
            :key="tpl.id"
            :class="['tpl-btn', { active: currentTemplate === tpl.id }]"
            @click="switchTemplate(tpl.id)"
          >
            <el-icon><component :is="tpl.icon" /></el-icon>
            {{ tpl.name }}
          </button>
        </div>
      </div>

      <div class="toolbar-center">
        <div class="view-mode-group">
          <button
            v-for="vm in viewModes"
            :key="vm.id"
            :class="['vm-btn', { active: viewMode === vm.id }]"
            @click="switchViewMode(vm.id)"
            :title="vm.label"
          >
            <el-icon><component :is="vm.icon" /></el-icon>
            <span>{{ vm.label }}</span>
          </button>
        </div>
        <div v-if="viewMode === 'rotate360'" class="rotate-controls">
          <button class="ctrl-btn" @click="rotateY -= 15">◀</button>
          <button class="ctrl-btn" :class="{ active: autoRotate }" @click="autoRotate = !autoRotate">
            <el-icon><Refresh /></el-icon>
          </button>
          <button class="ctrl-btn" @click="rotateY += 15">▶</button>
          <span class="angle-display">{{ (rotateY % 360 + 360) % 360 }}°</span>
        </div>
      </div>

      <div class="toolbar-right">
        <div class="skin-picker">
          <span class="skin-label">皮肤：</span>
          <div
            v-for="skin in skins"
            :key="skin.id"
            :class="['skin-dot', { active: currentSkin === skin.id }]"
            :style="{ background: skin.dot }"
            :title="skin.name"
            @click="switchSkin(skin.id)"
          ></div>
        </div>
        <span class="live-time">{{ currentTime }}</span>
        <el-button type="primary" plain size="small" @click="refreshAll">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
        <el-button size="small" @click="toggleFullscreen">
          <el-icon><FullScreen /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- =================== 3D 视口 =================== -->
    <div class="viewport-3d" :style="viewport3dStyle">
      <div class="scene-3d" :style="scene3dStyle">

        <!-- 模板1：供应链总览 -->
        <div v-if="currentTemplate === 'supplychain'" class="screen-container screen-supplychain">
          <div class="sc-header">
            <div class="sc-header-left">
              <div class="pulse-dot"></div>
              <span>实时监控</span>
            </div>
            <div class="sc-header-title">
              <span class="title-en">SUPPLY CHAIN</span>
              <h1>供应链数据中心 · 全局总览</h1>
            </div>
            <div class="sc-header-right">
              <div class="date-display">{{ currentDate }}</div>
              <div class="time-display">{{ currentTimeBig }}</div>
            </div>
          </div>

          <div class="kpi-row">
            <div
              class="kpi-card card-3d"
              v-for="kpi in kpiList"
              :key="kpi.key"
              @mousemove="onCard3dMove($event, 'kpi-' + kpi.key)"
              @mouseleave="onCard3dLeave('kpi-' + kpi.key)"
              :style="card3dStyles['kpi-' + kpi.key]"
            >
              <div class="kpi-glow" :style="{ background: kpi.color }"></div>
              <div class="kpi-icon-wrap" :style="{ background: kpi.bg }">
                <el-icon :size="22"><component :is="kpi.icon" /></el-icon>
              </div>
              <div class="kpi-body">
                <div class="kpi-value" :style="{ color: kpi.color }">
                  <span class="kpi-num">{{ kpi.value }}</span>
                  <span class="kpi-unit">{{ kpi.unit }}</span>
                </div>
                <div class="kpi-label">{{ kpi.label }}</div>
              </div>
              <div class="kpi-trend" :class="kpi.trend > 0 ? 'up' : 'down'">
                <el-icon><component :is="kpi.trend > 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
                {{ Math.abs(kpi.trend) }}%
              </div>
            </div>
          </div>

          <div class="charts-main">
            <div class="col-left">
              <div class="chart-card card-3d" @mousemove="onCard3dMove($event,'ct1')" @mouseleave="onCard3dLeave('ct1')" :style="card3dStyles['ct1']">
                <div class="chart-card-header">
                  <span class="chart-title">库存趋势（近30天）</span>
                  <div class="chart-badge badge-blue">实时</div>
                </div>
                <div ref="stockTrendRef" class="chart-body"></div>
              </div>
              <div class="chart-card card-3d" @mousemove="onCard3dMove($event,'ct2')" @mouseleave="onCard3dLeave('ct2')" :style="card3dStyles['ct2']">
                <div class="chart-card-header">
                  <span class="chart-title">采购执行率</span>
                  <div class="chart-badge badge-green">本月</div>
                </div>
                <div ref="purchaseRateRef" class="chart-body chart-body-sm"></div>
              </div>
            </div>

            <div class="col-center">
              <div class="chart-card center-top card-3d" @mousemove="onCard3dMove($event,'ct3')" @mouseleave="onCard3dLeave('ct3')" :style="card3dStyles['ct3']">
                <div class="chart-card-header">
                  <span class="chart-title">订单流量分布</span>
                  <div class="chart-badge badge-purple">今日</div>
                </div>
                <div ref="orderFlowRef" class="chart-body-lg"></div>
              </div>
              <div class="center-bottom-row">
                <div
                  class="mini-ring-card card-3d"
                  v-for="ring in ringStats"
                  :key="ring.key"
                  @mousemove="onCard3dMove($event,'ring-'+ring.key)"
                  @mouseleave="onCard3dLeave('ring-'+ring.key)"
                  :style="card3dStyles['ring-'+ring.key]"
                >
                  <div :ref="(el: any) => ringRefs[ring.key] = el" class="mini-ring"></div>
                  <div class="mini-ring-label">{{ ring.label }}</div>
                  <div class="mini-ring-value" :style="{ color: ring.color }">{{ ring.value }}</div>
                </div>
              </div>
            </div>

            <div class="col-right">
              <div class="chart-card card-3d" @mousemove="onCard3dMove($event,'ct4')" @mouseleave="onCard3dLeave('ct4')" :style="card3dStyles['ct4']">
                <div class="chart-card-header">
                  <span class="chart-title">销售TOP10</span>
                  <div class="chart-badge badge-orange">本月</div>
                </div>
                <div ref="salesTopRef" class="chart-body"></div>
              </div>
              <div class="chart-card alert-card card-3d" @mousemove="onCard3dMove($event,'ct5')" @mouseleave="onCard3dLeave('ct5')" :style="card3dStyles['ct5']">
                <div class="chart-card-header">
                  <span class="chart-title">预警提醒</span>
                  <el-badge :value="alertList.length" type="danger" />
                </div>
                <div class="alert-list">
                  <div v-for="(item, idx) in alertList" :key="idx" :class="['alert-item', `alert-${item.level}`]">
                    <div class="alert-dot"></div>
                    <div class="alert-text">
                      <div class="alert-msg">{{ item.msg }}</div>
                      <div class="alert-time">{{ item.time }}</div>
                    </div>
                    <div class="alert-tag">{{ item.tag }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="sc-footer">
            <div class="footer-item" v-for="ft in footerStats" :key="ft.label">
              <span class="ft-label">{{ ft.label }}</span>
              <el-progress :percentage="ft.pct" :stroke-width="6" :color="ft.color" :show-text="false" style="flex:1;margin:0 10px" />
              <span class="ft-value" :style="{ color: ft.color }">{{ ft.value }}</span>
            </div>
          </div>
        </div>

        <!-- 模板2：运营分析 -->
        <div v-if="currentTemplate === 'operation'" class="screen-container screen-operation">
          <div class="op-header">
            <h1><el-icon><TrendCharts /></el-icon> 运营分析看板</h1>
            <div class="op-date">{{ currentDate }} · 数据每5分钟刷新</div>
          </div>

          <el-row :gutter="16" class="op-kpi-row">
            <el-col :span="6" v-for="opk in opKpiList" :key="opk.key">
              <div
                class="op-kpi-card card-3d"
                :style="[{ '--accent': opk.color }, card3dStyles['opk-'+opk.key]]"
                @mousemove="onCard3dMove($event,'opk-'+opk.key)"
                @mouseleave="onCard3dLeave('opk-'+opk.key)"
              >
                <div class="op-kpi-top">
                  <div class="op-kpi-icon"><el-icon :size="28"><component :is="opk.icon" /></el-icon></div>
                  <div class="op-kpi-change" :class="opk.change > 0 ? 'up' : 'down'">
                    <el-icon><component :is="opk.change > 0 ? 'Top' : 'Bottom'" /></el-icon>
                    {{ Math.abs(opk.change) }}%
                  </div>
                </div>
                <div class="op-kpi-value">{{ opk.value }}</div>
                <div class="op-kpi-label">{{ opk.label }}</div>
                <div class="op-kpi-bar">
                  <div class="op-kpi-fill" :style="{ width: opk.pct + '%', background: opk.color }"></div>
                </div>
              </div>
            </el-col>
          </el-row>

          <el-row :gutter="16" class="op-charts-row">
            <el-col :span="12">
              <div class="op-chart-card card-3d" @mousemove="onCard3dMove($event,'oc1')" @mouseleave="onCard3dLeave('oc1')" :style="card3dStyles['oc1']">
                <div class="op-chart-title">销售收入趋势（月度）</div>
                <div ref="salesTrendRef" class="op-chart-body"></div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="op-chart-card card-3d" @mousemove="onCard3dMove($event,'oc2')" @mouseleave="onCard3dLeave('oc2')" :style="card3dStyles['oc2']">
                <div class="op-chart-title">订单状态分布</div>
                <div ref="orderStatusRef" class="op-chart-body"></div>
              </div>
            </el-col>
          </el-row>

          <el-row :gutter="16" class="op-charts-row2">
            <el-col :span="8">
              <div class="op-chart-card card-3d" @mousemove="onCard3dMove($event,'oc3')" @mouseleave="onCard3dLeave('oc3')" :style="card3dStyles['oc3']">
                <div class="op-chart-title">商品分类库存占比</div>
                <div ref="categoryStockRef" class="op-chart-body-sm"></div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="op-chart-card card-3d" @mousemove="onCard3dMove($event,'oc4')" @mouseleave="onCard3dLeave('oc4')" :style="card3dStyles['oc4']">
                <div class="op-chart-title">采购 vs 销售（本年）</div>
                <div ref="purchaseSalesRef" class="op-chart-body-sm"></div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="op-chart-card card-3d" @mousemove="onCard3dMove($event,'oc5')" @mouseleave="onCard3dLeave('oc5')" :style="card3dStyles['oc5']">
                <div class="op-chart-title">退货率趋势</div>
                <div ref="returnRateRef" class="op-chart-body-sm"></div>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 模板3：实时监控 -->
        <div v-if="currentTemplate === 'monitor'" class="screen-container screen-monitor">
          <div class="mon-header">
            <div class="mon-logo">
              <el-icon :size="24"><Monitor /></el-icon>
              <span>实时监控中心</span>
            </div>
            <div class="mon-status-bar">
              <span class="status-dot green"></span> 系统正常
              <span class="status-dot blue ms-16"></span> 服务在线
              <span class="status-dot orange ms-16"></span> 预警: {{ alertList.length }}条
            </div>
            <div class="mon-time">{{ currentTime }}</div>
          </div>

          <div class="mon-body">
            <div class="mon-panel card-3d" @mousemove="onCard3dMove($event,'mp1')" @mouseleave="onCard3dLeave('mp1')" :style="card3dStyles['mp1']">
              <div class="mon-panel-title">库存水位监控</div>
              <div class="water-level-list">
                <div class="water-item" v-for="wl in waterLevels" :key="wl.name">
                  <div class="water-name">{{ wl.name }}</div>
                  <div class="water-bar-wrap">
                    <div class="water-bar-fill" :style="{ width: wl.pct + '%', background: wl.pct > 80 ? '#f56c6c' : wl.pct > 50 ? '#e6a23c' : '#67c23a' }"></div>
                    <span class="water-pct">{{ wl.pct }}%</span>
                  </div>
                  <div class="water-qty">{{ wl.qty }}</div>
                </div>
              </div>
              <div ref="radarRef" class="mon-radar"></div>
            </div>

            <div class="mon-panel mon-center card-3d" @mousemove="onCard3dMove($event,'mp2')" @mouseleave="onCard3dLeave('mp2')" :style="card3dStyles['mp2']">
              <div class="mon-panel-title">今日订单处理流</div>
              <div ref="funnelRef" class="mon-funnel"></div>
              <div class="mon-panel-title mt-16">实时事件流</div>
              <div class="event-stream">
                <transition-group name="event-fade" tag="div">
                  <div v-for="ev in eventStream" :key="ev.id" :class="['event-item', `ev-${ev.type}`]">
                    <span class="ev-time">{{ ev.time }}</span>
                    <span class="ev-tag">{{ ev.tag }}</span>
                    <span class="ev-msg">{{ ev.msg }}</span>
                  </div>
                </transition-group>
              </div>
            </div>

            <div class="mon-panel card-3d" @mousemove="onCard3dMove($event,'mp3')" @mouseleave="onCard3dLeave('mp3')" :style="card3dStyles['mp3']">
              <div class="mon-panel-title">生产工单进度</div>
              <div class="production-list">
                <div class="prod-item" v-for="prod in productionItems" :key="prod.id">
                  <div class="prod-header">
                    <span class="prod-no">{{ prod.no }}</span>
                    <span :class="['prod-status', `ps-${prod.status}`]">{{ prod.statusText }}</span>
                  </div>
                  <el-progress :percentage="prod.pct" :color="prod.pct >= 100 ? '#67c23a' : prod.pct > 60 ? '#409eff' : '#e6a23c'" :stroke-width="8" :show-text="false" />
                  <div class="prod-meta">{{ prod.product }} · 计划: {{ prod.plan }} · 完成: {{ prod.done }}</div>
                </div>
              </div>
              <div class="mon-panel-title mt-16">质量指标</div>
              <div ref="gaugeRef" class="mon-gauge"></div>
              <div class="quality-stats">
                <div class="qs-item" v-for="qs in qualityStats" :key="qs.label">
                  <div class="qs-value" :style="{ color: qs.color }">{{ qs.value }}</div>
                  <div class="qs-label">{{ qs.label }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>

    <!-- 视图提示 -->
    <div v-if="viewMode === 'perspective'" class="view-hint">
      鼠标悬停卡片查看 3D 浮层效果
    </div>
    <div v-if="viewMode === 'rotate360'" class="view-hint">
      <span v-if="autoRotate">360° 自动旋转中 · 点击旋转按钮暂停</span>
      <span v-else>手动模式 · 使用 ◀ ▶ 旋转 · 点击旋转按钮开启自动</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick, reactive, watch } from 'vue'

let echarts: typeof import('echarts')
const loadEcharts = async () => {
  if (!echarts) { const mod = await import('echarts'); echarts = mod }
  return echarts
}
type EChartsInstance = ReturnType<typeof import('echarts').init>

// ========== 皮肤系统 ==========
const skins = [
  { id: 'dark-blue',  name: '深海蓝',   dot: 'linear-gradient(135deg,#36d1dc,#5b86e5)' },
  { id: 'cyberpunk',  name: '赛博朋克', dot: 'linear-gradient(135deg,#ff00cc,#ffdd00)' },
  { id: 'aurora',     name: '极光绿',   dot: 'linear-gradient(135deg,#43e97b,#38f9d7)' },
  { id: 'dark-gold',  name: '暗金',     dot: 'linear-gradient(135deg,#f7971e,#ffd200)' },
  { id: 'jade',       name: '翡翠',     dot: 'linear-gradient(135deg,#11998e,#38ef7d)' },
]
const currentSkin = ref('dark-blue')

const skinPalette: Record<string, { primary: string; secondary: string; accent: string }> = {
  'dark-blue': { primary: '#36d1dc', secondary: '#5b86e5', accent: '#7b61ff' },
  'cyberpunk':  { primary: '#ff00cc', secondary: '#ffdd00', accent: '#00ffff' },
  'aurora':     { primary: '#43e97b', secondary: '#38f9d7', accent: '#00e5ff' },
  'dark-gold':  { primary: '#ffd200', secondary: '#f7971e', accent: '#ff6b35' },
  'jade':       { primary: '#38ef7d', secondary: '#11998e', accent: '#00c9b1' },
}

function getSkinColors() { return skinPalette[currentSkin.value] || skinPalette['dark-blue'] }
function switchSkin(id: string) { currentSkin.value = id; nextTick(() => refreshAll()) }

// ========== 视图模式 ==========
const viewModes = [
  { id: 'flat',        label: '平铺',    icon: 'Grid' },
  { id: 'perspective', label: '3D透视',  icon: 'View' },
  { id: 'rotate360',   label: '360旋转', icon: 'Refresh' },
]
const viewMode = ref<'flat' | 'perspective' | 'rotate360'>('flat')
const rotateY = ref(0)
const rotateX = ref(0)
const autoRotate = ref(false)
let autoRotateTimer: number | null = null

function switchViewMode(id: string) {
  viewMode.value = id as 'flat' | 'perspective' | 'rotate360'
  stopAutoRotate()
  if (id === 'flat') { rotateY.value = 0; rotateX.value = 0 }
  else if (id === 'perspective') { rotateY.value = 0; rotateX.value = -8 }
  else if (id === 'rotate360') { rotateX.value = -10; autoRotate.value = true }
}

function startAutoRotate() {
  stopAutoRotate()
  autoRotateTimer = window.setInterval(() => { if (autoRotate.value) rotateY.value += 0.4 }, 30)
}
function stopAutoRotate() {
  if (autoRotateTimer) { clearInterval(autoRotateTimer); autoRotateTimer = null }
}

watch(autoRotate, (v) => { if (v) startAutoRotate(); else stopAutoRotate() })

const viewport3dStyle = computed(() => {
  if (viewMode.value === 'flat') return {}
  return { perspective: '1400px', perspectiveOrigin: '50% 45%' }
})
const scene3dStyle = computed(() => {
  if (viewMode.value === 'flat') return {}
  return {
    transform: `rotateX(${rotateX.value}deg) rotateY(${rotateY.value}deg)`,
    transformStyle: 'preserve-3d',
    transition: viewMode.value === 'perspective' ? 'transform 0.5s ease' : 'none',
    transformOrigin: '50% 50%',
  }
})

// ========== 卡片3D悬停 ==========
const card3dStyles = reactive<Record<string, any>>({})

function onCard3dMove(e: MouseEvent, key: string) {
  if (viewMode.value !== 'perspective') return
  const el = e.currentTarget as HTMLElement
  const rect = el.getBoundingClientRect()
  const cx = (e.clientX - rect.left) / rect.width - 0.5
  const cy = (e.clientY - rect.top) / rect.height - 0.5
  card3dStyles[key] = {
    transform: `perspective(600px) rotateY(${cx * 18}deg) rotateX(${-cy * 14}deg) translateZ(16px)`,
    boxShadow: `${-cx * 24}px ${cy * 24}px 40px rgba(0,0,0,0.6)`,
    zIndex: 10,
    transition: 'transform 0.08s ease, box-shadow 0.08s ease',
  }
}
function onCard3dLeave(key: string) {
  card3dStyles[key] = {
    transform: 'perspective(600px) rotateY(0deg) rotateX(0deg) translateZ(0px)',
    boxShadow: '',
    zIndex: 1,
    transition: 'transform 0.4s ease, box-shadow 0.4s ease',
  }
}

// ========== 状态 ==========
const currentTemplate = ref('supplychain')
const currentTime = ref('')
const currentTimeBig = ref('')
const currentDate = ref('')
const templates = [
  { id: 'supplychain', name: '供应链总览', icon: 'Connection' },
  { id: 'operation',   name: '运营分析',   icon: 'TrendCharts' },
  { id: 'monitor',     name: '实时监控',   icon: 'Monitor' },
]

const stockTrendRef = ref<HTMLElement | null>(null)
const purchaseRateRef = ref<HTMLElement | null>(null)
const orderFlowRef = ref<HTMLElement | null>(null)
const salesTopRef = ref<HTMLElement | null>(null)
const ringRefs = reactive<Record<string, HTMLElement | null>>({})
const salesTrendRef = ref<HTMLElement | null>(null)
const orderStatusRef = ref<HTMLElement | null>(null)
const categoryStockRef = ref<HTMLElement | null>(null)
const purchaseSalesRef = ref<HTMLElement | null>(null)
const returnRateRef = ref<HTMLElement | null>(null)
const radarRef = ref<HTMLElement | null>(null)
const funnelRef = ref<HTMLElement | null>(null)
const gaugeRef = ref<HTMLElement | null>(null)

let chartInstances: EChartsInstance[] = []
let timer: number | null = null
let eventTimer: number | null = null

const kpiList = ref([
  { key: 'order',      label: '今日订单',   value: '1,284',  unit: '单', trend: 12.5, color: '#36d1dc', bg: 'rgba(54,209,220,0.15)',  icon: 'ShoppingCart' },
  { key: 'stock',      label: '库存总量',   value: '48,632', unit: '件', trend: -2.1, color: '#7b61ff', bg: 'rgba(123,97,255,0.15)', icon: 'Box' },
  { key: 'purchase',   label: '采购金额',   value: '￥284万', unit: '',  trend: 8.3,  color: '#ff7043', bg: 'rgba(255,112,67,0.15)', icon: 'Goods' },
  { key: 'sales',      label: '销售收入',   value: '￥512万', unit: '',  trend: 15.6, color: '#4caf50', bg: 'rgba(76,175,80,0.15)',  icon: 'TrendCharts' },
  { key: 'production', label: '生产完成率', value: '92.4',   unit: '%', trend: 3.2,  color: '#ffc107', bg: 'rgba(255,193,7,0.15)',  icon: 'Tools' },
  { key: 'quality',    label: '质检合格率', value: '98.7',   unit: '%', trend: 0.5,  color: '#e91e63', bg: 'rgba(233,30,99,0.15)',  icon: 'Finished' },
])
const ringStats = ref([
  { key: 'r1', label: '订单完成率',   value: '94.2%', color: '#36d1dc', pct: 94 },
  { key: 'r2', label: '库存周转率',   value: '6.8次', color: '#7b61ff', pct: 68 },
  { key: 'r3', label: '供应商准时率', value: '89.1%', color: '#ff7043', pct: 89 },
  { key: 'r4', label: '生产效率',     value: '92.4%', color: '#4caf50', pct: 92 },
])
const alertList = ref([
  { level: 'high', msg: 'SKU-A001 库存低于安全库存',       time: '2分钟前',  tag: '库存预警' },
  { level: 'high', msg: '采购订单PO-2026-0031 超期未到货', time: '15分钟前', tag: '采购预警' },
  { level: 'mid',  msg: '生产工单WO-0128 进度滞后20%',     time: '32分钟前', tag: '生产预警' },
  { level: 'mid',  msg: '质检批次QC-0056 合格率低于标准',  time: '1小时前',  tag: '质量预警' },
  { level: 'low',  msg: '系统磁盘使用率超过75%',           time: '2小时前',  tag: '系统监控' },
])
const footerStats = ref([
  { label: '仓库利用率', pct: 72, value: '72%',   color: '#36d1dc' },
  { label: '订单履行率', pct: 94, value: '94%',   color: '#4caf50' },
  { label: '采购执行率', pct: 86, value: '86%',   color: '#7b61ff' },
  { label: '生产达成率', pct: 92, value: '92%',   color: '#ffc107' },
  { label: '质检合格率', pct: 99, value: '98.7%', color: '#e91e63' },
])
const opKpiList = ref([
  { key: 'revenue',   label: '月销售收入', value: '¥512.4万', change: 15.6, pct: 82, color: '#409eff', icon: 'Money' },
  { key: 'orders',    label: '月订单量',   value: '28,641',   change: 12.3, pct: 76, color: '#67c23a', icon: 'List' },
  { key: 'customers', label: '活跃会员',   value: '15,872',   change: 8.9,  pct: 63, color: '#e6a23c', icon: 'User' },
  { key: 'returns',   label: '退货率',     value: '2.34%',    change: -0.8, pct: 23, color: '#f56c6c', icon: 'RefreshLeft' },
])
const waterLevels = ref([
  { name: 'A区-电子类', pct: 82, qty: '12,450件' },
  { name: 'B区-服装类', pct: 56, qty: '8,230件' },
  { name: 'C区-食品类', pct: 45, qty: '6,100件' },
  { name: 'D区-家电类', pct: 91, qty: '15,670件' },
  { name: 'E区-日化类', pct: 33, qty: '4,890件' },
])
let eventId = 100
const eventStream = ref([
  { id: 1, time: '14:32:05', type: 'order',   tag: '新订单', msg: 'ORD-20260226-1284 已创建' },
  { id: 2, time: '14:31:58', type: 'stock',   tag: '库存',   msg: 'SKU-B002 入库 500件' },
  { id: 3, time: '14:31:44', type: 'alert',   tag: '预警',   msg: 'SKU-A001 库存预警触发' },
  { id: 4, time: '14:31:22', type: 'quality', tag: '质检',   msg: 'QC-0057 检验完成 合格' },
  { id: 5, time: '14:31:10', type: 'order',   tag: '新订单', msg: 'ORD-20260226-1283 已发货' },
])
const productionItems = ref([
  { id: 1, no: 'WO-2026-0128', product: '智能手表A型',   plan: 1000, done: 780,  pct: 78,  status: 'running', statusText: '生产中' },
  { id: 2, no: 'WO-2026-0129', product: '蓝牙耳机Pro',   plan: 500,  done: 500,  pct: 100, status: 'done',    statusText: '已完成' },
  { id: 3, no: 'WO-2026-0130', product: '充电宝20000',   plan: 800,  done: 320,  pct: 40,  status: 'running', statusText: '生产中' },
  { id: 4, no: 'WO-2026-0131', product: '数据线Type-C', plan: 2000, done: 1650, pct: 82,  status: 'running', statusText: '生产中' },
])
const qualityStats = ref([
  { label: '合格品', value: '98.7%', color: '#67c23a' },
  { label: '返工品', value: '0.9%',  color: '#e6a23c' },
  { label: '报废品', value: '0.4%',  color: '#f56c6c' },
])

// ========== 图表工具 ==========
function getTheme() {
  const c = getSkinColors()
  return {
    bg: 'transparent', textColor: '#cdd3de', borderColor: 'rgba(255,255,255,0.1)',
    tooltipBg: 'rgba(13,20,40,0.92)',
    primary: c.primary, secondary: c.secondary, accent: c.accent,
  }
}
function initChart(el: HTMLElement | null): EChartsInstance | null {
  if (!el || !echarts) return null
  const inst = echarts.init(el, null, { renderer: 'canvas' })
  chartInstances.push(inst)
  return inst
}
function disposeCharts() { chartInstances.forEach(c => c.dispose()); chartInstances = [] }

// ========== 供应链图表 ==========
async function initSupplychainCharts() {
  await loadEcharts()
  const t = getTheme()
  const months = ['9月','10月','11月','12月','1月','2月']

  const stockChart = initChart(stockTrendRef.value)
  stockChart?.setOption({
    backgroundColor:'transparent', tooltip:{trigger:'axis',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor}},
    legend:{textStyle:{color:t.textColor},bottom:4},
    grid:{top:20,bottom:40,left:50,right:20},
    xAxis:{type:'category',data:months,axisLine:{lineStyle:{color:t.borderColor}},axisLabel:{color:t.textColor}},
    yAxis:{type:'value',axisLine:{show:false},splitLine:{lineStyle:{color:t.borderColor,type:'dashed'}},axisLabel:{color:t.textColor}},
    series:[
      {name:'总库存',type:'line',smooth:true,data:[42000,44500,47200,45800,49100,48632],areaStyle:{color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:t.primary+'66'},{offset:1,color:t.primary+'00'}])},lineStyle:{color:t.primary,width:2},itemStyle:{color:t.primary}},
      {name:'可用库存',type:'line',smooth:true,data:[38000,40200,42800,41500,44600,43800],areaStyle:{color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:t.secondary+'55'},{offset:1,color:t.secondary+'00'}])},lineStyle:{color:t.secondary,width:2},itemStyle:{color:t.secondary}},
    ]
  })

  const purchaseChart = initChart(purchaseRateRef.value)
  purchaseChart?.setOption({
    backgroundColor:'transparent',tooltip:{backgroundColor:t.tooltipBg,textStyle:{color:t.textColor}},
    radar:{indicator:[{name:'采购准时率',max:100},{name:'供应商评分',max:100},{name:'质量合格率',max:100},{name:'成本节省率',max:100},{name:'需求满足率',max:100}],axisLine:{lineStyle:{color:t.borderColor}},splitLine:{lineStyle:{color:t.borderColor}},name:{textStyle:{color:t.textColor,fontSize:11}}},
    series:[{type:'radar',data:[{value:[89,85,98,76,92],name:'本月',areaStyle:{color:t.primary+'33'},lineStyle:{color:t.primary},itemStyle:{color:t.primary}}]}]
  })

  const orderFlowChart = initChart(orderFlowRef.value)
  orderFlowChart?.setOption({
    backgroundColor:'transparent',tooltip:{trigger:'axis',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor}},
    legend:{textStyle:{color:t.textColor},top:4},
    grid:{top:36,bottom:30,left:50,right:20},
    xAxis:{type:'category',data:['00:00','03:00','06:00','09:00','12:00','15:00','18:00','21:00'],axisLine:{lineStyle:{color:t.borderColor}},axisLabel:{color:t.textColor}},
    yAxis:{type:'value',splitLine:{lineStyle:{color:t.borderColor,type:'dashed'}},axisLabel:{color:t.textColor}},
    series:[
      {name:'新增订单',type:'bar',data:[12,8,5,48,92,78,65,55],itemStyle:{color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:t.primary},{offset:1,color:t.primary+'55'}])},barMaxWidth:18},
      {name:'完成订单',type:'bar',data:[10,6,4,42,85,70,58,48],itemStyle:{color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:t.secondary},{offset:1,color:t.secondary+'55'}])},barMaxWidth:18},
      {name:'订单趋势',type:'line',smooth:true,data:[12,8,5,48,92,78,65,55],lineStyle:{color:t.accent,width:2,type:'dashed'},itemStyle:{color:t.accent},symbolSize:6},
    ]
  })

  const salesTopChart = initChart(salesTopRef.value)
  const products = ['智能手表A','蓝牙耳机Pro','充电宝20000','Type-C数据线','智能音箱','无线鼠标','机械键盘','显示器27寸','手机支架','电竞椅']
  const salesValues = [85,72,68,61,55,48,42,38,34,28]
  const colorsArr = [t.primary,t.secondary,t.accent,'#4caf50','#ffc107','#e91e63','#00bcd4','#9c27b0','#ff5722','#8bc34a']
  salesTopChart?.setOption({
    backgroundColor:'transparent',tooltip:{trigger:'axis',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor}},
    grid:{top:10,bottom:10,left:100,right:40},
    xAxis:{type:'value',splitLine:{lineStyle:{color:t.borderColor,type:'dashed'}},axisLabel:{color:t.textColor}},
    yAxis:{type:'category',data:products.slice().reverse(),axisLabel:{color:t.textColor,fontSize:11},axisLine:{lineStyle:{color:t.borderColor}}},
    series:[{type:'bar',data:salesValues.slice().reverse().map((v,i)=>({value:v,itemStyle:{color:new echarts.graphic.LinearGradient(1,0,0,0,[{offset:0,color:colorsArr[i]},{offset:1,color:'rgba(0,0,0,0.1)'}])}})),barMaxWidth:14,label:{show:true,position:'right',color:t.textColor,fontSize:11,formatter:'{c}万'}}]
  })

  ringStats.value.forEach(ring => {
    nextTick(() => {
      const el = ringRefs[ring.key]
      if (!el) return
      const rc = initChart(el)
      rc?.setOption({
        backgroundColor:'transparent',
        series:[{type:'gauge',startAngle:90,endAngle:-270,radius:'85%',pointer:{show:false},progress:{show:true,overlap:false,roundCap:true,clip:false,itemStyle:{color:ring.color}},axisLine:{lineStyle:{width:8,color:[[1,'rgba(255,255,255,0.08)']]}},splitLine:{show:false},axisTick:{show:false},axisLabel:{show:false},data:[{value:ring.pct,name:'',detail:{show:false}}]}]
      })
    })
  })
}

// ========== 运营分析图表 ==========
async function initOperationCharts() {
  await loadEcharts()
  const t = getTheme()
  const months = ['3月','4月','5月','6月','7月','8月','9月','10月','11月','12月','1月','2月']

  const salesChart = initChart(salesTrendRef.value)
  salesChart?.setOption({
    backgroundColor:'transparent',tooltip:{trigger:'axis',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor}},
    legend:{textStyle:{color:t.textColor},bottom:4},
    grid:{top:20,bottom:44,left:60,right:20},
    xAxis:{type:'category',data:months,axisLine:{lineStyle:{color:t.borderColor}},axisLabel:{color:t.textColor}},
    yAxis:{type:'value',axisLabel:{color:t.textColor,formatter:(v:number)=>`${v}万`},splitLine:{lineStyle:{color:t.borderColor,type:'dashed'}}},
    series:[
      {name:'销售收入',type:'line',smooth:true,data:[320,345,398,421,456,488,465,478,492,508,496,512],areaStyle:{color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:t.primary+'80'},{offset:1,color:t.primary+'00'}])},lineStyle:{color:t.primary,width:2},itemStyle:{color:t.primary}},
      {name:'采购成本',type:'line',smooth:true,data:[245,268,302,318,348,372,355,362,375,388,378,390],lineStyle:{color:'#f56c6c',width:2,type:'dashed'},itemStyle:{color:'#f56c6c'}},
    ]
  })

  const orderStatusChart = initChart(orderStatusRef.value)
  orderStatusChart?.setOption({
    backgroundColor:'transparent',tooltip:{trigger:'item',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor},formatter:'{b}: {c} ({d}%)'},
    legend:{orient:'vertical',right:20,textStyle:{color:t.textColor}},
    series:[{type:'pie',radius:['42%','70%'],center:['42%','50%'],label:{show:false},emphasis:{scale:true,scaleSize:6},data:[
      {name:'待支付',value:1245,itemStyle:{color:'#ffc107'}},
      {name:'已支付',value:4532,itemStyle:{color:t.primary}},
      {name:'已发货',value:8921,itemStyle:{color:'#67c23a'}},
      {name:'已完成',value:12458,itemStyle:{color:t.secondary}},
      {name:'已取消',value:1485,itemStyle:{color:'#f56c6c'}},
    ]}]
  })

  const categoryChart = initChart(categoryStockRef.value)
  categoryChart?.setOption({
    backgroundColor:'transparent',tooltip:{trigger:'item',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor}},
    series:[{type:'pie',radius:['38%','68%'],label:{color:t.textColor,fontSize:11},labelLine:{lineStyle:{color:t.borderColor}},data:[
      {name:'电子类',value:35,itemStyle:{color:t.primary}},
      {name:'服装类',value:22,itemStyle:{color:t.secondary}},
      {name:'家电类',value:18,itemStyle:{color:t.accent}},
      {name:'食品类',value:15,itemStyle:{color:'#4caf50'}},
      {name:'其他',value:10,itemStyle:{color:'#ffc107'}},
    ]}]
  })

  const pvs = initChart(purchaseSalesRef.value)
  pvs?.setOption({
    backgroundColor:'transparent',tooltip:{trigger:'axis',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor}},
    legend:{textStyle:{color:t.textColor},bottom:0,itemHeight:10},
    grid:{top:10,bottom:36,left:50,right:20},
    xAxis:{type:'category',data:months.slice(-6),axisLine:{lineStyle:{color:t.borderColor}},axisLabel:{color:t.textColor}},
    yAxis:{type:'value',axisLabel:{color:t.textColor,formatter:(v:number)=>`${v}万`},splitLine:{lineStyle:{color:t.borderColor,type:'dashed'}}},
    series:[
      {name:'采购',type:'bar',data:[242,258,271,268,278,284],itemStyle:{color:t.secondary},barMaxWidth:18},
      {name:'销售',type:'bar',data:[465,478,492,508,496,512],itemStyle:{color:t.primary},barMaxWidth:18},
    ]
  })

  const returnChart = initChart(returnRateRef.value)
  returnChart?.setOption({
    backgroundColor:'transparent',tooltip:{trigger:'axis',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor},formatter:(p:any)=>`${p[0].axisValue}: ${p[0].data}%`},
    grid:{top:10,bottom:30,left:45,right:20},
    xAxis:{type:'category',data:months,axisLine:{lineStyle:{color:t.borderColor}},axisLabel:{color:t.textColor,fontSize:11}},
    yAxis:{type:'value',axisLabel:{color:t.textColor,formatter:(v:number)=>`${v}%`},splitLine:{lineStyle:{color:t.borderColor,type:'dashed'}},max:5},
    series:[{type:'line',smooth:true,data:[3.2,2.9,2.8,3.1,2.7,2.5,2.8,2.6,2.4,2.5,2.3,2.34],areaStyle:{color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(245,108,108,0.4)'},{offset:1,color:'rgba(245,108,108,0)'}])},lineStyle:{color:'#f56c6c',width:2},itemStyle:{color:'#f56c6c'},markLine:{data:[{yAxis:3,label:{formatter:'目标3%',color:'#e6a23c'},lineStyle:{color:'#e6a23c',type:'dashed'}}],silent:true}}]
  })
}

// ========== 监控看板图表 ==========
async function initMonitorCharts() {
  await loadEcharts()
  const t = getTheme()

  const radarChart = initChart(radarRef.value)
  radarChart?.setOption({
    backgroundColor:'transparent',
    radar:{indicator:[{name:'库存健康',max:100},{name:'订单执行',max:100},{name:'采购效率',max:100},{name:'生产进度',max:100},{name:'质量水平',max:100},{name:'物流时效',max:100}],axisLine:{lineStyle:{color:'rgba(255,255,255,0.1)'}},splitLine:{lineStyle:{color:'rgba(255,255,255,0.1)'}},name:{textStyle:{color:'#8892a4',fontSize:11}},radius:'65%'},
    series:[{type:'radar',data:[
      {value:[82,94,86,92,98,88],name:'当前状态',areaStyle:{color:t.primary+'33'},lineStyle:{color:t.primary,width:2},itemStyle:{color:t.primary}},
      {value:[90,95,90,95,99,92],name:'目标',areaStyle:{color:t.secondary+'1a'},lineStyle:{color:t.secondary,width:1,type:'dashed'},itemStyle:{color:t.secondary}},
    ]}]
  })

  const funnelChart = initChart(funnelRef.value)
  funnelChart?.setOption({
    backgroundColor:'transparent',tooltip:{trigger:'item',backgroundColor:t.tooltipBg,textStyle:{color:t.textColor}},
    series:[{type:'funnel',left:'5%',width:'90%',top:10,bottom:10,label:{position:'inside',color:'#fff',fontSize:12},itemStyle:{borderColor:'#0d1428',borderWidth:2},data:[
      {name:'订单创建',value:1284,itemStyle:{color:'#409eff'}},
      {name:'已付款',value:1156,itemStyle:{color:'#67c23a'}},
      {name:'已拣货',value:1098,itemStyle:{color:'#e6a23c'}},
      {name:'已发货',value:1045,itemStyle:{color:t.secondary}},
      {name:'已完成',value:986,itemStyle:{color:t.primary}},
    ]}]
  })

  const gaugeChart = initChart(gaugeRef.value)
  gaugeChart?.setOption({
    backgroundColor:'transparent',
    series:[{type:'gauge',startAngle:200,endAngle:-20,min:0,max:100,radius:'80%',pointer:{itemStyle:{color:t.primary}},progress:{show:true,roundCap:true,itemStyle:{color:new echarts.graphic.LinearGradient(0,0,1,0,[{offset:0,color:t.primary},{offset:1,color:t.secondary}])}},axisLine:{roundCap:true,lineStyle:{width:12,color:[[1,'rgba(255,255,255,0.08)']]}},axisTick:{lineStyle:{color:'rgba(255,255,255,0.2)'}},splitLine:{lineStyle:{color:'rgba(255,255,255,0.2)'},length:12},axisLabel:{color:t.textColor,fontSize:11},detail:{valueAnimation:true,formatter:'{value}%',color:t.primary,fontSize:20,offsetCenter:[0,'60%']},title:{offsetCenter:[0,'85%'],color:'#8892a4',fontSize:12},data:[{value:98.7,name:'质检合格率'}]}]
  })
}

// ========== 时间 & 事件 ==========
function updateTime() {
  const now = new Date()
  const pad = (n: number) => String(n).padStart(2, '0')
  currentTime.value = `${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  currentTimeBig.value = currentTime.value
  currentDate.value = `${now.getFullYear()}-${pad(now.getMonth()+1)}-${pad(now.getDate())} 星期${'日一二三四五六'[now.getDay()]}`
}

const eventTypes = ['order','stock','quality','alert']
const eventMsgs: Record<string, string[]> = {
  order:  ['ORD-20260226-{n} 已创建','ORD-20260226-{n} 已发货','ORD-20260226-{n} 已完成'],
  stock:  ['SKU-A{n} 入库 {q}件','SKU-B{n} 出库 {q}件','SKU-C{n} 库存预警'],
  quality:['QC-00{n} 检验通过','QC-00{n} 发现不合格品','QC-00{n} 返工完成'],
  alert:  ['库存预警触发 SKU-{n}','采购订单超期提醒','生产进度滞后预警'],
}
function pushEvent() {
  const now = new Date(); const pad=(n:number)=>String(n).padStart(2,'0')
  const type = eventTypes[Math.floor(Math.random()*eventTypes.length)]
  const msgs = eventMsgs[type]
  const msg = msgs[Math.floor(Math.random()*msgs.length)].replace('{n}',String(Math.floor(Math.random()*900)+100)).replace('{q}',String(Math.floor(Math.random()*500)+50))
  const tagMap:Record<string,string>={order:'订单',stock:'库存',quality:'质检',alert:'预警'}
  eventStream.value.unshift({id:++eventId,time:`${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`,type,tag:tagMap[type],msg})
  if(eventStream.value.length>8) eventStream.value.pop()
}

async function switchTemplate(id: string) {
  currentTemplate.value = id; disposeCharts(); await nextTick()
  if (id === 'supplychain') await initSupplychainCharts()
  else if (id === 'operation') await initOperationCharts()
  else if (id === 'monitor') await initMonitorCharts()
}
function refreshAll() { switchTemplate(currentTemplate.value) }
function toggleFullscreen() {
  if (!document.fullscreenElement) document.documentElement.requestFullscreen?.()
  else document.exitFullscreen?.()
}

onMounted(async () => {
  updateTime()
  timer = window.setInterval(updateTime, 1000)
  eventTimer = window.setInterval(pushEvent, 3000)
  await loadEcharts(); await nextTick()
  await initSupplychainCharts()
})
onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (eventTimer) clearInterval(eventTimer)
  stopAutoRotate(); disposeCharts()
})
</script>

<style scoped lang="scss">
/* ==================== 皮肤 CSS 变量 ==================== */
.skin-dark-blue {
  --sp: #36d1dc; --ss: #5b86e5; --sa: #7b61ff;
  --sbg: #080f1f; --scb: rgba(255,255,255,0.03); --sb: rgba(54,209,220,0.15);
  --st: #cdd3de; --stbar: rgba(13,22,42,0.95);
  --sg: radial-gradient(ellipse at 20% 50%,rgba(54,209,220,0.07) 0%,transparent 50%),
        radial-gradient(ellipse at 80% 20%,rgba(91,134,229,0.07) 0%,transparent 50%), #080f1f;
}
.skin-cyberpunk {
  --sp: #ff00cc; --ss: #ffdd00; --sa: #00ffff;
  --sbg: #0d0020; --scb: rgba(255,0,204,0.06); --sb: rgba(255,0,204,0.28);
  --st: #ffaaee; --stbar: rgba(20,0,35,0.97);
  --sg: radial-gradient(ellipse at 15% 35%,rgba(255,0,204,0.15) 0%,transparent 50%),
        radial-gradient(ellipse at 85% 75%,rgba(0,255,255,0.1) 0%,transparent 50%), #0d0020;
}
.skin-aurora {
  --sp: #43e97b; --ss: #38f9d7; --sa: #00e5ff;
  --sbg: #021c10; --scb: rgba(67,233,123,0.05); --sb: rgba(67,233,123,0.22);
  --st: #c8ffdc; --stbar: rgba(2,22,12,0.97);
  --sg: radial-gradient(ellipse at 30% 60%,rgba(67,233,123,0.12) 0%,transparent 50%),
        radial-gradient(ellipse at 70% 25%,rgba(56,249,215,0.1) 0%,transparent 50%), #021c10;
}
.skin-dark-gold {
  --sp: #ffd200; --ss: #f7971e; --sa: #ff6b35;
  --sbg: #1a1000; --scb: rgba(255,210,0,0.05); --sb: rgba(255,210,0,0.22);
  --st: #ffe899; --stbar: rgba(26,16,0,0.97);
  --sg: radial-gradient(ellipse at 25% 55%,rgba(255,210,0,0.12) 0%,transparent 50%),
        radial-gradient(ellipse at 78% 28%,rgba(247,151,30,0.1) 0%,transparent 50%), #1a1000;
}
.skin-jade {
  --sp: #38ef7d; --ss: #11998e; --sa: #00c9b1;
  --sbg: #001a10; --scb: rgba(56,239,125,0.05); --sb: rgba(56,239,125,0.22);
  --st: #b0ffd8; --stbar: rgba(0,22,12,0.97);
  --sg: radial-gradient(ellipse at 22% 58%,rgba(56,239,125,0.12) 0%,transparent 50%),
        radial-gradient(ellipse at 78% 28%,rgba(17,153,142,0.1) 0%,transparent 50%), #001a10;
}

/* ==================== 基础布局 ==================== */
.dashboard-wrapper {
  height: 100%; display: flex; flex-direction: column;
  background: var(--sbg,#080f1f); overflow: hidden; transition: background 0.5s;
}

/* ==================== 工具栏 ==================== */
.dashboard-toolbar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 7px 16px; gap: 10px; flex-shrink: 0; z-index: 20;
  background: var(--stbar,rgba(13,22,42,0.95));
  border-bottom: 1px solid var(--sb,rgba(54,209,220,0.2));
  transition: background 0.5s, border-color 0.5s;
  .toolbar-left { display:flex; align-items:center; gap:14px; flex-shrink:0; }
  .toolbar-title { display:flex; align-items:center; gap:6px; color:var(--sp); font-size:15px; font-weight:700; letter-spacing:1px; white-space:nowrap; }
  .template-tabs { display:flex; gap:5px; }
  .tpl-btn {
    display:flex; align-items:center; gap:5px; padding:5px 12px;
    border:1px solid rgba(255,255,255,0.12); border-radius:20px; background:transparent;
    color:#8892a4; font-size:12px; cursor:pointer; transition:all 0.25s;
    &:hover { border-color:var(--sp); color:var(--sp); }
    &.active { background:linear-gradient(135deg,var(--sp),var(--ss)); border-color:transparent; color:#fff; box-shadow:0 2px 10px rgba(0,0,0,0.4); }
  }
  .toolbar-right { display:flex; align-items:center; gap:8px; flex-shrink:0; }
  .live-time { font-family:'Courier New',monospace; font-size:14px; color:var(--sp); letter-spacing:2px; min-width:78px; }
}

/* 视图模式区 */
.toolbar-center { display:flex; align-items:center; gap:10px; flex:1; justify-content:center; }
.view-mode-group { display:flex; gap:3px; background:rgba(255,255,255,0.05); border-radius:22px; padding:3px; }
.vm-btn {
  display:flex; align-items:center; gap:4px; padding:4px 12px;
  border:none; border-radius:18px; background:transparent; color:#8892a4; font-size:12px; cursor:pointer; transition:all 0.2s;
  &:hover { color:var(--sp); }
  &.active { background:linear-gradient(135deg,var(--sp),var(--ss)); color:#fff; box-shadow:0 2px 8px rgba(0,0,0,0.4); }
}
.rotate-controls { display:flex; align-items:center; gap:5px; }
.ctrl-btn {
  padding:4px 10px; border:1px solid rgba(255,255,255,0.15); border-radius:6px;
  background:transparent; color:#8892a4; cursor:pointer; font-size:12px; transition:all 0.2s;
  display:flex; align-items:center; gap:3px;
  &:hover { border-color:var(--sp); color:var(--sp); }
  &.active { background:var(--sp); color:#fff; border-color:transparent; }
}
.angle-display { font-family:monospace; color:var(--sp); font-size:12px; min-width:38px; text-align:center; }

/* 换肤 */
.skin-picker { display:flex; align-items:center; gap:6px; }
.skin-label { font-size:11px; color:#8892a4; }
.skin-dot {
  width:18px; height:18px; border-radius:50%; cursor:pointer;
  border:2px solid transparent; transition:all 0.2s; flex-shrink:0;
  &:hover { transform:scale(1.25); }
  &.active { border-color:#fff; box-shadow:0 0 8px rgba(255,255,255,0.5); transform:scale(1.2); }
}

/* ==================== 3D 视口 ==================== */
.viewport-3d { flex:1; overflow:hidden; display:flex; flex-direction:column; }
.scene-3d { flex:1; display:flex; flex-direction:column; transform-origin:50% 45%; }

/* ==================== 大屏容器 ==================== */
.screen-container { flex:1; overflow:hidden; padding:12px 16px; display:flex; flex-direction:column; gap:12px; }
.screen-supplychain { background:var(--sg,#080f1f); transition:background 0.5s; }
.screen-operation { background:var(--sbg); transition:background 0.5s; }
.screen-monitor { background:var(--sbg); transition:background 0.5s; }

/* ==================== 供应链大屏 ==================== */
.sc-header {
  display:flex; align-items:center; justify-content:space-between; flex-shrink:0;
  border-bottom:1px solid var(--sb); padding-bottom:10px; transition:border-color 0.5s;
  .sc-header-left { display:flex; align-items:center; gap:8px; color:#67c23a; font-size:13px; }
  .pulse-dot { width:8px; height:8px; border-radius:50%; background:#67c23a; animation:pulse 2s infinite; }
  .sc-header-title {
    text-align:center;
    .title-en { font-size:11px; letter-spacing:6px; color:var(--sp); opacity:0.6; }
    h1 { font-size:22px; font-weight:700; margin:0; letter-spacing:2px; background:linear-gradient(135deg,var(--sp),var(--ss),var(--sa)); -webkit-background-clip:text; -webkit-text-fill-color:transparent; }
  }
  .sc-header-right { text-align:right; .date-display { color:#8892a4; font-size:12px; } .time-display { font-size:20px; font-family:'Courier New',monospace; color:var(--sp); letter-spacing:3px; } }
}

.kpi-row { display:flex; gap:10px; flex-shrink:0; }
.kpi-card {
  flex:1; display:flex; align-items:center; gap:10px; padding:10px 14px;
  background:var(--scb); border:1px solid var(--sb); border-radius:10px;
  position:relative; overflow:hidden; will-change:transform;
  transition:background 0.5s, border-color 0.5s;
  .kpi-glow { position:absolute; top:-20px; right:-20px; width:60px; height:60px; border-radius:50%; opacity:0.18; filter:blur(18px); pointer-events:none; }
  &::before { content:''; position:absolute; top:0; left:0; right:0; height:2px; background:linear-gradient(90deg,transparent,var(--sp),transparent); opacity:0.6; }
  .kpi-icon-wrap { width:42px; height:42px; border-radius:10px; display:flex; align-items:center; justify-content:center; color:#fff; flex-shrink:0; }
  .kpi-body { flex:1; }
  .kpi-value { display:flex; align-items:baseline; gap:3px; .kpi-num { font-size:18px; font-weight:700; font-family:'Courier New',monospace; } .kpi-unit { font-size:11px; opacity:0.7; } }
  .kpi-label { font-size:11px; color:#8892a4; margin-top:2px; }
  .kpi-trend { display:flex; align-items:center; gap:2px; font-size:11px; font-weight:600; &.up { color:#67c23a; } &.down { color:#f56c6c; } }
}

.charts-main { flex:1; display:flex; gap:12px; min-height:0; }
.col-left,.col-right { width:280px; flex-shrink:0; display:flex; flex-direction:column; gap:10px; }
.col-center { flex:1; display:flex; flex-direction:column; gap:10px; min-width:0; }

.chart-card {
  background:var(--scb); border:1px solid var(--sb); border-radius:10px; padding:10px;
  display:flex; flex-direction:column; overflow:hidden; will-change:transform;
  transition:background 0.5s, border-color 0.5s;
  &.center-top { flex:1; } &.alert-card { flex:1; }
  .chart-card-header { display:flex; align-items:center; justify-content:space-between; margin-bottom:8px; flex-shrink:0; .chart-title { font-size:13px; font-weight:600; color:var(--st); } }
  .chart-body { flex:1; min-height:120px; } .chart-body-sm { height:130px; } .chart-body-lg { flex:1; min-height:160px; }
}
.chart-badge { font-size:11px; padding:2px 8px; border-radius:10px; &.badge-blue { background:rgba(64,158,255,0.2); color:#409eff; } &.badge-green { background:rgba(103,194,58,0.2); color:#67c23a; } &.badge-purple { background:rgba(123,97,255,0.2); color:#7b61ff; } &.badge-orange { background:rgba(255,112,67,0.2); color:#ff7043; } }

.center-bottom-row { display:flex; gap:10px; flex-shrink:0; }
.mini-ring-card {
  flex:1; background:var(--scb); border:1px solid var(--sb); border-radius:10px;
  padding:8px; display:flex; flex-direction:column; align-items:center; gap:4px; will-change:transform;
  transition:background 0.5s, border-color 0.5s;
  .mini-ring { width:80px; height:80px; } .mini-ring-label { font-size:11px; color:#8892a4; } .mini-ring-value { font-size:14px; font-weight:700; }
}

.alert-list { overflow-y:auto; flex:1; }
.alert-item {
  display:flex; align-items:flex-start; gap:8px; padding:7px 6px; border-radius:6px; margin-bottom:4px; font-size:12px; cursor:pointer; transition:background 0.2s;
  &:hover { background:rgba(255,255,255,0.04); }
  &.alert-high .alert-dot { background:#f56c6c; box-shadow:0 0 6px #f56c6c; }
  &.alert-mid  .alert-dot { background:#e6a23c; box-shadow:0 0 6px #e6a23c; }
  &.alert-low  .alert-dot { background:#909399; }
  .alert-dot { width:6px; height:6px; border-radius:50%; margin-top:4px; flex-shrink:0; }
  .alert-text { flex:1; } .alert-msg { color:var(--st); line-height:1.4; } .alert-time { color:#666; font-size:11px; margin-top:2px; }
  .alert-tag { font-size:10px; padding:1px 6px; border-radius:8px; background:rgba(255,255,255,0.06); color:#8892a4; white-space:nowrap; }
}

.sc-footer {
  display:flex; gap:16px; padding:8px 14px; background:var(--scb); border:1px solid var(--sb);
  border-radius:8px; flex-shrink:0; transition:background 0.5s, border-color 0.5s;
  .footer-item { flex:1; display:flex; align-items:center; gap:8px; .ft-label { font-size:12px; color:#8892a4; white-space:nowrap; } .ft-value { font-size:13px; font-weight:700; white-space:nowrap; } }
}

/* ==================== 运营分析 ==================== */
.op-header { display:flex; align-items:center; justify-content:space-between; flex-shrink:0; h1 { display:flex; align-items:center; gap:8px; font-size:18px; color:var(--st); margin:0; } .op-date { font-size:12px; color:#8892a4; } }
.op-kpi-row { flex-shrink:0; }
.op-kpi-card {
  background:var(--scb); border:1px solid var(--sb); border-radius:10px; padding:14px;
  position:relative; overflow:hidden; will-change:transform;
  transition:background 0.5s, border-color 0.5s;
  &::after { content:''; position:absolute; bottom:0; left:0; right:0; height:3px; background:var(--accent); opacity:0.7; }
  .op-kpi-top { display:flex; justify-content:space-between; margin-bottom:8px; }
  .op-kpi-icon { color:var(--accent); }
  .op-kpi-change { font-size:12px; font-weight:600; display:flex; align-items:center; gap:2px; &.up { color:#67c23a; } &.down { color:#f56c6c; } }
  .op-kpi-value { font-size:24px; font-weight:700; color:#fff; margin-bottom:4px; }
  .op-kpi-label { font-size:12px; color:#8892a4; margin-bottom:10px; }
  .op-kpi-bar { height:4px; background:rgba(255,255,255,0.06); border-radius:2px; overflow:hidden; }
  .op-kpi-fill { height:100%; border-radius:2px; transition:width 1s; }
}
.op-charts-row,.op-charts-row2 { flex-shrink:0; }
.op-chart-card {
  background:var(--scb); border:1px solid var(--sb); border-radius:10px; padding:12px; will-change:transform;
  transition:background 0.5s, border-color 0.5s;
  .op-chart-title { font-size:13px; font-weight:600; color:var(--st); margin-bottom:8px; }
  .op-chart-body { height:220px; } .op-chart-body-sm { height:180px; }
}

/* ==================== 监控看板 ==================== */
.mon-header {
  display:flex; align-items:center; justify-content:space-between; flex-shrink:0;
  padding-bottom:10px; border-bottom:1px solid var(--sb); transition:border-color 0.5s;
  .mon-logo { display:flex; align-items:center; gap:8px; font-size:16px; font-weight:700; color:var(--sp); }
  .mon-status-bar { display:flex; align-items:center; gap:4px; font-size:13px; color:#8892a4; .ms-16 { margin-left:16px; } }
  .mon-time { font-family:'Courier New',monospace; font-size:16px; color:var(--sp); letter-spacing:3px; }
}
.status-dot { display:inline-block; width:8px; height:8px; border-radius:50%; &.green { background:#67c23a; box-shadow:0 0 6px #67c23a; animation:pulse 2s infinite; } &.blue { background:#409eff; box-shadow:0 0 6px #409eff; } &.orange { background:#e6a23c; box-shadow:0 0 6px #e6a23c; } }
.mon-body { flex:1; display:flex; gap:12px; min-height:0; }
.mon-panel {
  flex:1; display:flex; flex-direction:column; gap:8px;
  background:var(--scb); border:1px solid var(--sb); border-radius:10px; padding:12px; overflow:hidden; will-change:transform;
  transition:background 0.5s, border-color 0.5s;
  &.mon-center { flex:1.2; }
  .mon-panel-title { font-size:13px; font-weight:600; color:var(--st); display:flex; align-items:center; gap:6px; flex-shrink:0; &::before { content:''; display:inline-block; width:3px; height:14px; background:var(--sp); border-radius:2px; transition:background 0.5s; } &.mt-16 { margin-top:8px; } }
  .mon-radar { height:180px; } .mon-funnel { height:180px; flex-shrink:0; } .mon-gauge { height:130px; flex-shrink:0; }
}
.water-level-list { display:flex; flex-direction:column; gap:8px; flex-shrink:0; }
.water-item { display:flex; align-items:center; gap:8px; font-size:12px; .water-name { width:70px; color:#8892a4; flex-shrink:0; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; } .water-bar-wrap { flex:1; height:14px; background:rgba(255,255,255,0.06); border-radius:7px; position:relative; overflow:hidden; .water-bar-fill { height:100%; border-radius:7px; transition:width 1.5s; } .water-pct { position:absolute; right:6px; top:50%; transform:translateY(-50%); font-size:10px; color:#fff; font-weight:600; } } .water-qty { width:60px; text-align:right; color:var(--st); flex-shrink:0; } }
.event-stream { flex:1; overflow-y:auto; &::-webkit-scrollbar { width:4px; } &::-webkit-scrollbar-thumb { background:rgba(255,255,255,0.1); border-radius:2px; } }
.event-item { display:flex; align-items:center; gap:8px; padding:6px 8px; border-radius:6px; font-size:12px; margin-bottom:4px; background:rgba(255,255,255,0.02); .ev-time { color:#666; width:60px; flex-shrink:0; font-family:monospace; } .ev-tag { font-size:10px; padding:1px 6px; border-radius:8px; white-space:nowrap; flex-shrink:0; } .ev-msg { color:var(--st); flex:1; } &.ev-order { border-left:2px solid #409eff; .ev-tag { background:rgba(64,158,255,0.2); color:#409eff; } } &.ev-stock { border-left:2px solid #67c23a; .ev-tag { background:rgba(103,194,58,0.2); color:#67c23a; } } &.ev-quality { border-left:2px solid #e6a23c; .ev-tag { background:rgba(230,162,60,0.2); color:#e6a23c; } } &.ev-alert { border-left:2px solid #f56c6c; .ev-tag { background:rgba(245,108,108,0.2); color:#f56c6c; } } }
.event-fade-enter-active { transition:all 0.4s ease; }
.event-fade-enter-from { opacity:0; transform:translateY(-10px); }
.production-list { display:flex; flex-direction:column; gap:8px; flex-shrink:0; }
.prod-item { padding:8px; background:rgba(255,255,255,0.02); border-radius:6px; .prod-header { display:flex; justify-content:space-between; align-items:center; margin-bottom:6px; } .prod-no { font-size:12px; color:var(--st); font-weight:600; } .prod-status { font-size:10px; padding:2px 8px; border-radius:8px; } .ps-running { background:rgba(64,158,255,0.2); color:#409eff; } .ps-done { background:rgba(103,194,58,0.2); color:#67c23a; } .prod-meta { font-size:11px; color:#666; margin-top:5px; } }
.quality-stats { display:flex; gap:8px; flex-shrink:0; .qs-item { flex:1; text-align:center; padding:8px; background:rgba(255,255,255,0.02); border-radius:6px; } .qs-value { font-size:16px; font-weight:700; } .qs-label { font-size:11px; color:#8892a4; margin-top:3px; } }

/* ==================== 视图提示 ==================== */
.view-hint {
  position:fixed; bottom:14px; left:50%; transform:translateX(-50%);
  font-size:12px; color:rgba(255,255,255,0.45);
  background:rgba(0,0,0,0.4); padding:4px 14px; border-radius:20px;
  pointer-events:none; backdrop-filter:blur(4px); z-index:50;
}

/* ==================== 动画 ==================== */
@keyframes pulse {
  0%,100% { opacity:1; transform:scale(1); }
  50% { opacity:0.5; transform:scale(1.2); }
}
</style>
