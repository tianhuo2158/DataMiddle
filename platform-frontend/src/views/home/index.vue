<template>
  <div class="home-page">

    <!-- ① Hero 区域 -->
    <div class="home-hero">
      <div class="hero-content">
        <div class="hero-tag">SUPPLY CHAIN DATA PLATFORM</div>
        <h1 class="hero-title">供应链数据中心</h1>
        <p class="hero-subtitle">全链路数字化管理平台 · 实时掌控供应链全局态势</p>
        <div class="hero-stats">
          <div class="hero-stat" v-for="stat in heroStats" :key="stat.label">
            <div class="hero-stat-value" :style="{ color: stat.color }">{{ stat.value }}</div>
            <div class="hero-stat-label">{{ stat.label }}</div>
          </div>
        </div>
        <div class="hero-actions">
          <button class="btn-primary" @click="scrollToMap">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
              <circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/>
              <path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/>
            </svg>
            查看全景图
          </button>
          <button class="btn-outline" @click="scrollToModules">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
              <rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/>
              <rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/>
            </svg>
            进入功能模块
          </button>
        </div>
      </div>

      <!-- 右侧：供应链节点图（纯SVG，稳定） -->
      <div class="hero-svg-wrap">
        <svg viewBox="0 0 480 320" width="100%" height="100%" preserveAspectRatio="xMidYMid meet">
          <defs>
            <filter id="ng">
              <feGaussianBlur stdDeviation="3" result="b"/>
              <feMerge><feMergeNode in="b"/><feMergeNode in="SourceGraphic"/></feMerge>
            </filter>
          </defs>
          <g stroke="rgba(54,209,220,0.18)" stroke-width="1.5" fill="none">
            <line x1="240" y1="160" x2="240" y2="55"/>
            <line x1="240" y1="160" x2="370" y2="95"/>
            <line x1="240" y1="160" x2="410" y2="200"/>
            <line x1="240" y1="160" x2="340" y2="290"/>
            <line x1="240" y1="160" x2="140" y2="290"/>
            <line x1="240" y1="160" x2="70" y2="200"/>
            <line x1="240" y1="160" x2="110" y2="95"/>
          </g>
          <!-- 中心 -->
          <circle cx="240" cy="160" r="40" fill="rgba(54,209,220,0.06)" stroke="#36d1dc" stroke-width="1.5" filter="url(#ng)"/>
          <text x="240" y="155" text-anchor="middle" font-size="11" fill="#cdd3de" font-weight="700">数据中心</text>
          <text x="240" y="170" text-anchor="middle" font-size="9" fill="#36d1dc">核心枢纽</text>
          <!-- 节点 -->
          <circle cx="240" cy="55" r="22" fill="rgba(123,97,255,0.12)" stroke="#7b61ff" stroke-width="1.5" filter="url(#ng)"/>
          <text x="240" y="52" text-anchor="middle" font-size="12" fill="#7b61ff">🏭</text>
          <text x="240" y="65" text-anchor="middle" font-size="9" fill="#cdd3de" font-weight="600">供应商</text>
          <text x="240" y="86" text-anchor="middle" font-size="8" fill="#7b61ff">48家</text>

          <circle cx="370" cy="95" r="20" fill="rgba(255,112,67,0.12)" stroke="#ff7043" stroke-width="1.5" filter="url(#ng)"/>
          <text x="370" y="92" text-anchor="middle" font-size="12" fill="#ff7043">🛒</text>
          <text x="370" y="105" text-anchor="middle" font-size="9" fill="#cdd3de" font-weight="600">采购</text>
          <text x="370" y="124" text-anchor="middle" font-size="8" fill="#ff7043">¥284万</text>

          <circle cx="410" cy="200" r="22" fill="rgba(76,175,80,0.12)" stroke="#4caf50" stroke-width="1.5" filter="url(#ng)"/>
          <text x="410" y="197" text-anchor="middle" font-size="12" fill="#4caf50">📦</text>
          <text x="410" y="210" text-anchor="middle" font-size="9" fill="#cdd3de" font-weight="600">库存</text>
          <text x="410" y="231" text-anchor="middle" font-size="8" fill="#4caf50">48,632件</text>

          <circle cx="340" cy="290" r="20" fill="rgba(255,193,7,0.12)" stroke="#ffc107" stroke-width="1.5" filter="url(#ng)"/>
          <text x="340" y="287" text-anchor="middle" font-size="12" fill="#ffc107">📈</text>
          <text x="340" y="300" text-anchor="middle" font-size="9" fill="#cdd3de" font-weight="600">销售</text>
          <text x="340" y="314" text-anchor="middle" font-size="8" fill="#ffc107">¥512万</text>

          <circle cx="140" cy="290" r="20" fill="rgba(233,30,99,0.12)" stroke="#e91e63" stroke-width="1.5" filter="url(#ng)"/>
          <text x="140" y="287" text-anchor="middle" font-size="12" fill="#e91e63">⚙️</text>
          <text x="140" y="300" text-anchor="middle" font-size="9" fill="#cdd3de" font-weight="600">生产</text>
          <text x="140" y="314" text-anchor="middle" font-size="8" fill="#e91e63">92.4%</text>

          <circle cx="70" cy="200" r="20" fill="rgba(64,158,255,0.12)" stroke="#409eff" stroke-width="1.5" filter="url(#ng)"/>
          <text x="70" y="197" text-anchor="middle" font-size="12" fill="#409eff">📋</text>
          <text x="70" y="210" text-anchor="middle" font-size="9" fill="#cdd3de" font-weight="600">订单</text>
          <text x="70" y="231" text-anchor="middle" font-size="8" fill="#409eff">1,284</text>

          <circle cx="110" cy="95" r="20" fill="rgba(103,194,58,0.12)" stroke="#67c23a" stroke-width="1.5" filter="url(#ng)"/>
          <text x="110" y="92" text-anchor="middle" font-size="12" fill="#67c23a">✅</text>
          <text x="110" y="105" text-anchor="middle" font-size="9" fill="#cdd3de" font-weight="600">质检</text>
          <text x="110" y="124" text-anchor="middle" font-size="8" fill="#67c23a">98.7%</text>
        </svg>
      </div>
    </div>

    <!-- ② 分层钻透式全景图 -->
    <div class="section-panorama" ref="mapRef">
      <div class="section-header">
        <div class="section-tag">LAYERED PANORAMA</div>
        <h2>供应链分层钻透全景图</h2>
        <p>点击各层级模块，可下钻查看详细数据</p>
      </div>

      <!-- 层级说明 -->
      <div class="layer-legend">
        <div class="legend-item" v-for="l in layers" :key="l.label">
          <div class="legend-dot" :style="{ background: l.color }"></div>
          <span>{{ l.label }}</span>
        </div>
      </div>

      <!-- 分层卡片区 -->
      <div class="panorama-layers">
        <div
          v-for="(layer, li) in panoramaLayers"
          :key="layer.key"
          class="pan-layer"
          :class="{ 'layer-expanded': expandedLayer === layer.key }"
          :style="{ '--lc': layer.color, '--li': li }"
        >
          <!-- 层标题 -->
          <div class="pan-layer-header" @click="toggleLayer(layer.key)">
            <div class="pan-layer-left">
              <div class="pan-layer-num">L{{ li + 1 }}</div>
              <div class="pan-layer-icon" :style="{ background: layer.color + '20' }">
                <span v-html="layer.svg"></span>
              </div>
              <div>
                <div class="pan-layer-title">{{ layer.title }}</div>
                <div class="pan-layer-sub">{{ layer.subtitle }}</div>
              </div>
            </div>
            <div class="pan-layer-right">
              <div class="pan-layer-kpi" v-for="kpi in layer.kpis" :key="kpi.label">
                <div class="kpi-val" :style="{ color: layer.color }">{{ kpi.value }}</div>
                <div class="kpi-label">{{ kpi.label }}</div>
              </div>
              <div class="pan-expand-btn">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16"
                  :style="{ transform: expandedLayer === layer.key ? 'rotate(180deg)' : 'rotate(0)', transition: 'transform 0.25s' }">
                  <polyline points="6,9 12,15 18,9"/>
                </svg>
              </div>
            </div>
          </div>

          <!-- 下钻展开内容 -->
          <div class="pan-layer-body" v-show="expandedLayer === layer.key">
            <div class="pan-modules-grid">
              <div
                class="pan-module-card"
                v-for="mod in layer.modules"
                :key="mod.name"
                @click="$router.push(mod.path)"
              >
                <div class="pmc-icon" :style="{ background: layer.color + '15', color: layer.color }">
                  <span v-html="mod.svg"></span>
                </div>
                <div class="pmc-name">{{ mod.name }}</div>
                <div class="pmc-value" :style="{ color: layer.color }">{{ mod.value }}</div>
                <div class="pmc-label">{{ mod.label }}</div>
                <div class="pmc-arrow">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
                    <line x1="5" y1="12" x2="19" y2="12"/><polyline points="12,5 19,12 12,19"/>
                  </svg>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- ③ 核心模块快捷入口（仪表板功能整合） -->
    <div class="section-modules" ref="modulesRef">
      <div class="section-header">
        <div class="section-tag">QUICK ACCESS</div>
        <h2>核心模块快捷入口</h2>
        <p>按业务场景快速直达，提升操作效率</p>
      </div>
      <div class="modules-grid">
        <div
          v-for="mod in coreModules"
          :key="mod.key"
          class="module-card"
          :style="{ '--accent': mod.color }"
          @click="$router.push(mod.path)"
        >
          <div class="module-card-bg"></div>
          <div class="module-icon" :style="{ background: mod.color + '18' }">
            <span v-html="mod.svg"></span>
          </div>
          <div class="module-info">
            <div class="module-name">{{ mod.name }}</div>
            <div class="module-desc">{{ mod.desc }}</div>
          </div>
          <div class="module-count">
            <span class="count-num">{{ mod.count }}</span>
            <span class="count-label">{{ mod.countLabel }}</span>
          </div>
          <div class="module-arrow">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
              <line x1="5" y1="12" x2="19" y2="12"/><polyline points="12,5 19,12 12,19"/>
            </svg>
          </div>
        </div>
      </div>
    </div>

    <!-- ④ 系统状态概览 -->
    <div class="section-status">
      <div class="section-header">
        <div class="section-tag">SYSTEM STATUS</div>
        <h2>今日系统状态概览</h2>
      </div>
      <div class="status-grid">
        <div class="status-card" v-for="st in statusItems" :key="st.key">
          <div class="status-icon" :style="{ background: st.iconBg }">
            <span v-html="st.svg"></span>
          </div>
          <div class="status-body">
            <div class="status-value">{{ st.value }}</div>
            <div class="status-label">{{ st.label }}</div>
            <div class="status-change" :class="st.changeType">{{ st.change }}</div>
          </div>
          <div class="status-chart">
            <svg viewBox="0 0 80 32" preserveAspectRatio="none">
              <defs>
                <linearGradient :id="`grad-${st.key}`" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" :stop-color="st.color" stop-opacity="0.3"/>
                  <stop offset="100%" :stop-color="st.color" stop-opacity="0"/>
                </linearGradient>
              </defs>
              <polygon :points="st.sparklineArea" :fill="`url(#grad-${st.key})`"/>
              <polyline :points="st.sparkline" fill="none" :stroke="st.color" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
        </div>
      </div>
    </div>

    <!-- ⑤ 最近活动 + 待处理预警 -->
    <div class="section-activity">
      <div class="activity-left">
        <div class="section-header left-align">
          <div class="section-tag">RECENT ACTIVITY</div>
          <h2>最近业务活动</h2>
        </div>
        <div class="activity-list">
          <div class="activity-item" v-for="act in recentActivity" :key="act.id">
            <div class="activity-timeline">
              <div class="act-dot" :style="{ background: act.color }"></div>
              <div class="act-line"></div>
            </div>
            <div class="activity-content">
              <div class="act-title">{{ act.title }}</div>
              <div class="act-desc">{{ act.desc }}</div>
              <div class="act-time">{{ act.time }}</div>
            </div>
            <div class="act-badge" :style="{ background: act.color + '22', color: act.color }">{{ act.type }}</div>
          </div>
        </div>
      </div>
      <div class="activity-right">
        <div class="section-header left-align">
          <div class="section-tag">ALERTS</div>
          <h2>待处理预警</h2>
        </div>
        <div class="alert-cards">
          <div class="alert-card-item" v-for="al in alertItems" :key="al.id" :class="`level-${al.level}`">
            <div class="alert-level-bar"></div>
            <div class="alert-body">
              <div class="alert-title">{{ al.title }}</div>
              <div class="alert-desc">{{ al.desc }}</div>
            </div>
            <div class="alert-meta">
              <div class="alert-badge">{{ al.module }}</div>
              <div class="alert-time">{{ al.time }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const modulesRef = ref<HTMLElement | null>(null)
const mapRef = ref<HTMLElement | null>(null)
const expandedLayer = ref<string | null>('supply')

const scrollToModules = () => modulesRef.value?.scrollIntoView({ behavior: 'smooth' })
const scrollToMap = () => mapRef.value?.scrollIntoView({ behavior: 'smooth' })
const toggleLayer = (key: string) => {
  expandedLayer.value = expandedLayer.value === key ? null : key
}

const heroStats = [
  { label: '今日订单', value: '1,284', color: '#36d1dc' },
  { label: '库存商品', value: '48,632', color: '#7b61ff' },
  { label: '在途采购', value: '¥284万', color: '#ff7043' },
  { label: '月销售额', value: '¥512万', color: '#4caf50' },
]

// 分层图例
const layers = [
  { label: '供应层', color: '#7b61ff' },
  { label: '采购层', color: '#ff7043' },
  { label: '仓储层', color: '#36d1dc' },
  { label: '生产层', color: '#ffc107' },
  { label: '销售层', color: '#4caf50' },
]

const iconBox = (svgPath: string) => svgPath

// 分层全景图数据
const panoramaLayers = [
  {
    key: 'supply',
    title: '供应商管理层',
    subtitle: '供应商资质 · 合同管理 · 绩效评估',
    color: '#7b61ff',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><path d="M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z"/><polyline points="9,22 9,12 15,12 15,22"/></svg>',
    kpis: [
      { label: '活跃供应商', value: '48家' },
      { label: '本月到货率', value: '96.2%' },
    ],
    modules: [
      { name: '供应商列表', path: '/masterdata/supplier', value: '48', label: '活跃供应商',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 00-3-3.87"/><path d="M16 3.13a4 4 0 010 7.75"/></svg>' },
      { name: '采购申请', path: '/purchase/request', value: '12', label: '待审批',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14,2 14,8 20,8"/><line x1="16" y1="13" x2="8" y2="13"/></svg>' },
      { name: '采购订单', path: '/purchase/order', value: '¥284万', label: '本月采购',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.68 13.39a2 2 0 002 1.61h9.72a2 2 0 002-1.61L23 6H6"/></svg>' },
    ]
  },
  {
    key: 'purchase',
    title: '采购入库层',
    subtitle: '采购收货 · 质检验收 · 入库上架',
    color: '#ff7043',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/><circle cx="12" cy="10" r="3"/></svg>',
    kpis: [
      { label: '待收货', value: '23单' },
      { label: '质检通过率', value: '98.5%' },
    ],
    modules: [
      { name: '采购收货', path: '/purchase/receipt', value: '23', label: '待收货单',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M20 7H4a2 2 0 00-2 2v6a2 2 0 002 2h16a2 2 0 002-2V9a2 2 0 00-2-2z"/><path d="M16 21V5a2 2 0 00-2-2h-4a2 2 0 00-2 2v16"/></svg>' },
      { name: '采购质检', path: '/purchase/quality', value: '98.5%', label: '质检通过率',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M22 11.08V12a10 10 0 11-5.93-9.14"/><polyline points="22,4 12,14.01 9,11.01"/></svg>' },
      { name: '采购入库', path: '/purchase/inbound', value: '8', label: '今日入库单',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/><polyline points="7,10 12,15 17,10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>' },
    ]
  },
  {
    key: 'warehouse',
    title: '仓储管理层',
    subtitle: '库存查询 · 库存调拨 · 盘点管理',
    color: '#36d1dc',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/><polyline points="7.5,4.21 12,6.81 16.5,4.21"/><line x1="12" y1="22.08" x2="12" y2="12"/></svg>',
    kpis: [
      { label: '库存总量', value: '48,632件' },
      { label: '库存预警', value: '3个SKU' },
    ],
    modules: [
      { name: '库存查询', path: '/inventory/stock', value: '48,632', label: '总库存件数',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>' },
      { name: '入库管理', path: '/inventory/inbound', value: '15', label: '今日入库单',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/><polyline points="7,10 12,15 17,10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>' },
      { name: '出库管理', path: '/inventory/outbound', value: '28', label: '今日出库单',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/><polyline points="17,8 12,3 7,8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>' },
    ]
  },
  {
    key: 'production',
    title: '生产制造层',
    subtitle: '生产工单 · 领料管理 · 完工入库',
    color: '#ffc107',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><circle cx="12" cy="12" r="3"/><path d="M19.07 4.93l-1.41 1.41M5.34 18.66l-1.41 1.41M20.5 12H22M2 12H3.5M19.07 19.07l-1.41-1.41M5.34 5.34L3.93 3.93M12 20.5V22M12 2V3.5"/></svg>',
    kpis: [
      { label: '在制工单', value: '34单' },
      { label: '完成率', value: '92.4%' },
    ],
    modules: [
      { name: '生产工单', path: '/production/order', value: '34', label: '在制工单',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14,2 14,8 20,8"/></svg>' },
      { name: '领料管理', path: '/production/picking', value: '18', label: '待领料单',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/></svg>' },
      { name: '完工入库', path: '/production/inbound', value: '92.4%', label: '完成率',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M22 11.08V12a10 10 0 11-5.93-9.14"/><polyline points="22,4 12,14.01 9,11.01"/></svg>' },
    ]
  },
  {
    key: 'sales',
    title: '销售交付层',
    subtitle: '销售订单 · 发货配送 · 退货售后',
    color: '#4caf50',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><polyline points="23,6 13.5,15.5 8.5,10.5 1,18"/><polyline points="17,6 23,6 23,12"/></svg>',
    kpis: [
      { label: '本月销售', value: '¥512万' },
      { label: '发货完成率', value: '97.8%' },
    ],
    modules: [
      { name: '销售订单', path: '/sales/order', value: '¥512万', label: '本月销售额',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/></svg>' },
      { name: '发货管理', path: '/sales/delivery', value: '67', label: '今日发货单',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><rect x="1" y="3" width="15" height="13"/><polygon points="16,8 20,8 23,11 23,16 16,16 16,8"/><circle cx="5.5" cy="18.5" r="2.5"/><circle cx="18.5" cy="18.5" r="2.5"/></svg>' },
      { name: '退货管理', path: '/sales/return', value: '5', label: '待处理退货',
        svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18"><polyline points="1,4 1,10 7,10"/><path d="M3.51 15a9 9 0 102.13-9.36L1 10"/></svg>' },
    ]
  },
]

const coreModules = [
  {
    key: 'inventory', name: '库存管理', desc: '实时库存查询与调拨', path: '/inventory/stock',
    color: '#36d1dc', count: '48,632', countLabel: '在库件数',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="24" height="24"><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><polyline points="7.5,4.21 12,6.81 16.5,4.21"/><line x1="12" y1="22.08" x2="12" y2="12"/></svg>'
  },
  {
    key: 'oms', name: '订单管理', desc: '多平台订单统一处理', path: '/oms/order',
    color: '#7b61ff', count: '1,284', countLabel: '今日订单',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="24" height="24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14,2 14,8 20,8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>'
  },
  {
    key: 'purchase', name: '采购管理', desc: '采购申请到入库全流程', path: '/purchase/order',
    color: '#ff7043', count: '¥284万', countLabel: '本月采购',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="24" height="24"><circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/></svg>'
  },
  {
    key: 'sales', name: '销售管理', desc: '销售订单与发货追踪', path: '/sales/order',
    color: '#4caf50', count: '¥512万', countLabel: '本月销售',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="24" height="24"><polyline points="23,6 13.5,15.5 8.5,10.5 1,18"/><polyline points="17,6 23,6 23,12"/></svg>'
  },
  {
    key: 'production', name: '生产管理', desc: '工单调度与进度跟踪', path: '/production/order',
    color: '#ffc107', count: '92.4%', countLabel: '完成率',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="24" height="24"><circle cx="12" cy="12" r="3"/><path d="M19.07 4.93l-1.41 1.41M5.34 18.66l-1.41 1.41M20.5 12H22M2 12H3.5M19.07 19.07l-1.41-1.41M5.34 5.34L3.93 3.93M12 20.5V22M12 2V3.5"/></svg>'
  },
  {
    key: 'quality', name: '质量管理', desc: '全流程质量检验追溯', path: '/quality/inspection',
    color: '#e91e63', count: '98.7%', countLabel: '合格率',
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="24" height="24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22,4 12,14.01 9,11.01"/></svg>'
  },
]

function makeSparkline(vals: number[]) {
  const w = 80, h = 32
  const max = Math.max(...vals), min = Math.min(...vals)
  const range = max - min || 1
  const coords = vals.map((v, i) => [
    (i / (vals.length - 1)) * w,
    h - ((v - min) / range) * (h - 6) - 3
  ])
  const points = coords.map(([x, y]) => `${x},${y}`).join(' ')
  const area = `0,${h} ${points} ${w},${h}`
  return { points, area }
}

const spark1 = makeSparkline([320, 345, 398, 421, 456, 488, 465, 478, 492, 512])
const spark2 = makeSparkline([1100, 1150, 1200, 1180, 1250, 1284, 1260, 1280, 1290, 1284])
const spark3 = makeSparkline([42000, 44500, 47200, 45800, 49100, 48632, 47800, 48200, 48900, 48632])
const spark4 = makeSparkline([88, 90, 87, 91, 92, 93, 91, 92, 93, 92.4])

const statusItems = [
  {
    key: 'revenue', label: '月销售收入', value: '¥512万', change: '↑ 较上月 +15.6%', changeType: 'up',
    color: '#409eff', iconBg: 'rgba(64,158,255,0.15)',
    sparkline: spark1.points, sparklineArea: spark1.area,
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/></svg>'
  },
  {
    key: 'orders', label: '今日订单量', value: '1,284', change: '↑ 较昨日 +12.3%', changeType: 'up',
    color: '#67c23a', iconBg: 'rgba(103,194,58,0.15)',
    sparkline: spark2.points, sparklineArea: spark2.area,
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/><path d="M16 10a4 4 0 01-8 0"/></svg>'
  },
  {
    key: 'stock', label: '库存总量', value: '48,632件', change: '↓ 出库增加 -2.1%', changeType: 'down',
    color: '#e6a23c', iconBg: 'rgba(230,162,60,0.15)',
    sparkline: spark3.points, sparklineArea: spark3.area,
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/></svg>'
  },
  {
    key: 'production', label: '生产完成率', value: '92.4%', change: '↑ 较上周 +3.2%', changeType: 'up',
    color: '#f56c6c', iconBg: 'rgba(245,108,108,0.15)',
    sparkline: spark4.points, sparklineArea: spark4.area,
    svg: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20"><polyline points="23,6 13.5,15.5 8.5,10.5 1,18"/><polyline points="17,6 23,6 23,12"/></svg>'
  },
]

const recentActivity = [
  { id: 1, title: '采购订单 PO-2026-0031 已确认', desc: '供应商：华南电子科技，金额 ¥128,400', time: '5分钟前', type: '采购', color: '#ff7043' },
  { id: 2, title: '销售订单 SO-20260310-1284 已发货', desc: '物流：顺丰快递，运单号 SF1234567890', time: '12分钟前', type: '销售', color: '#4caf50' },
  { id: 3, title: '库存盘点 IC-2026-0028 已完成', desc: 'A仓-电子区，差异率 0.12%，已审核', time: '28分钟前', type: '库存', color: '#36d1dc' },
  { id: 4, title: '质检单 QC-0057 检验完成', desc: '批次 BATCH-20260310-005，合格率 99.2%', time: '45分钟前', type: '质检', color: '#e91e63' },
  { id: 5, title: '生产工单 WO-2026-0129 完工入库', desc: '产品：蓝牙耳机Pro，完工数量 500件', time: '1小时前', type: '生产', color: '#ffc107' },
]

const alertItems = [
  { id: 1, title: 'SKU-A001 库存低于安全库存', desc: '当前库存 45件，安全库存 100件', module: '库存预警', time: '2分钟前', level: 'high' },
  { id: 2, title: '采购订单 PO-2026-0028 超期未到货', desc: '预计到货 2026-03-08，已超期 2天', module: '采购预警', time: '15分钟前', level: 'high' },
  { id: 3, title: '生产工单 WO-0128 进度滞后', desc: '当前完成率 78%，低于计划 90%', module: '生产预警', time: '32分钟前', level: 'mid' },
  { id: 4, title: '质检合格率低于标准', desc: '批次 QC-0056，合格率 94.2%<95%', module: '质量预警', time: '1小时前', level: 'mid' },
]
</script>

<style scoped lang="scss">
.home-page {
  background: #f5f7fa;
  padding-bottom: 60px;
  min-height: 100%;
}

/* ========== Hero ========== */
.home-hero {
  display: flex;
  align-items: center;
  min-height: 400px;
  background: linear-gradient(135deg, #0d1428 0%, #1a2a4a 50%, #0d1428 100%);
  padding: 40px 48px;
  gap: 40px;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background:
      radial-gradient(ellipse at 30% 50%, rgba(54,209,220,0.08) 0%, transparent 60%),
      radial-gradient(ellipse at 70% 20%, rgba(91,134,229,0.08) 0%, transparent 60%);
    pointer-events: none;
  }
}

.hero-content { flex: 0 0 460px; z-index: 1; }

.hero-tag {
  font-size: 11px;
  letter-spacing: 4px;
  color: rgba(54,209,220,0.7);
  margin-bottom: 12px;
  font-weight: 600;
}

.hero-title {
  font-size: 36px;
  font-weight: 800;
  margin: 0 0 10px;
  line-height: 1.2;
  background: linear-gradient(135deg, #fff 30%, #36d1dc 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 14px;
  color: rgba(255,255,255,0.5);
  margin: 0 0 28px;
  line-height: 1.6;
}

.hero-stats {
  display: flex;
  gap: 28px;
  margin-bottom: 32px;
  flex-wrap: wrap;
}

.hero-stat { text-align: center; }

.hero-stat-value {
  font-size: 22px;
  font-weight: 800;
  font-family: 'Courier New', monospace;
  line-height: 1;
}

.hero-stat-label {
  font-size: 11px;
  color: rgba(255,255,255,0.4);
  margin-top: 4px;
}

.hero-actions { display: flex; gap: 12px; }

.btn-primary {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 24px;
  background: linear-gradient(135deg, #36d1dc, #5b86e5);
  color: #fff; border: none; border-radius: 8px;
  font-size: 14px; font-weight: 600; cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 20px rgba(54,209,220,0.4);
  &:hover { transform: translateY(-2px); box-shadow: 0 6px 28px rgba(54,209,220,0.6); }
}

.btn-outline {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 24px;
  background: transparent; color: rgba(255,255,255,0.7);
  border: 1px solid rgba(255,255,255,0.2); border-radius: 8px;
  font-size: 14px; cursor: pointer; transition: all 0.2s;
  &:hover { border-color: rgba(54,209,220,0.5); color: #36d1dc; }
}

.hero-svg-wrap {
  flex: 1; min-width: 0; height: 320px; z-index: 1;
}

/* ========== 通用 Section ========== */
.section-panorama,
.section-modules,
.section-status,
.section-activity {
  padding: 48px;
}

.section-panorama { background: #fff; border-top: 1px solid #e4e7ed; }
.section-modules   { background: #f5f7fa; }
.section-status    { background: #fff; border-top: 1px solid #e4e7ed; }

.section-header {
  text-align: center;
  margin-bottom: 32px;

  &.left-align { text-align: left; }

  .section-tag {
    font-size: 11px; letter-spacing: 4px; color: #36d1dc;
    font-weight: 700; margin-bottom: 8px;
  }

  h2 { font-size: 26px; font-weight: 700; color: #1a2a4a; margin: 0 0 8px; }
  p  { font-size: 14px; color: #909399; margin: 0; }
}

/* ========== 分层全景图 ========== */
.layer-legend {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 28px;
  flex-wrap: wrap;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #606266;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.panorama-layers {
  display: flex;
  flex-direction: column;
  gap: 0;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  overflow: hidden;
}

.pan-layer {
  border-bottom: 1px solid #e4e7ed;

  &:last-child { border-bottom: none; }

  &.layer-expanded {
    .pan-layer-header { background: rgba(var(--li), 0.02); }
  }
}

.pan-layer-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 24px;
  cursor: pointer;
  transition: background 0.2s;
  border-left: 4px solid var(--lc);

  &:hover { background: #fafbff; }
}

.pan-layer-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.pan-layer-num {
  font-size: 11px;
  font-weight: 700;
  color: var(--lc);
  width: 24px;
  text-align: center;
  background: rgba(128,128,128,0.08);
  border-radius: 4px;
  padding: 2px 0;
}

.pan-layer-icon {
  width: 40px; height: 40px;
  border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;

  svg { stroke: var(--lc); }
}

.pan-layer-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.pan-layer-sub {
  font-size: 12px;
  color: #909399;
  margin-top: 3px;
}

.pan-layer-right {
  display: flex;
  align-items: center;
  gap: 32px;
}

.pan-layer-kpi {
  text-align: right;
}

.kpi-val {
  font-size: 16px;
  font-weight: 700;
  font-family: 'Courier New', monospace;
  line-height: 1;
}

.kpi-label {
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 3px;
}

.pan-expand-btn {
  color: #909399;
  padding: 4px;
}

/* 下钻展开内容 */
.pan-layer-body {
  background: #fafbff;
  border-top: 1px solid #f0f2f5;
  padding: 20px 24px;
}

.pan-modules-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.pan-module-card {
  position: relative;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: var(--lc);
    box-shadow: 0 4px 16px rgba(0,0,0,0.08);
    transform: translateY(-2px);
  }
}

.pmc-icon {
  width: 34px; height: 34px;
  border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 4px;

  svg { stroke: currentColor; }
}

.pmc-name { font-size: 13px; font-weight: 600; color: #303133; }
.pmc-value { font-size: 18px; font-weight: 700; font-family: 'Courier New', monospace; }
.pmc-label { font-size: 11px; color: #909399; }

.pmc-arrow {
  position: absolute;
  right: 14px;
  bottom: 14px;
  color: #c0c4cc;
  transition: color 0.2s;

  .pan-module-card:hover & { color: var(--lc); }
}

/* ========== 核心模块 ========== */
.modules-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.module-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  cursor: pointer;
  transition: all 0.25s;
  overflow: hidden;

  .module-card-bg {
    position: absolute; inset: 0;
    background: linear-gradient(135deg, var(--accent) 0%, transparent 50%);
    opacity: 0; transition: opacity 0.25s;
  }

  &:hover {
    border-color: var(--accent);
    transform: translateY(-3px);
    box-shadow: 0 8px 24px rgba(0,0,0,0.1);
    .module-card-bg { opacity: 0.05; }
    .module-name { color: var(--accent); }
    .module-arrow { opacity: 1; transform: translateX(0); }
  }
}

.module-icon {
  width: 48px; height: 48px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; z-index: 1;
  svg { stroke: var(--accent); }
}

.module-info { flex: 1; min-width: 0; z-index: 1; }

.module-name {
  font-size: 15px; font-weight: 600; color: #1a2a4a; transition: color 0.2s;
}

.module-desc {
  font-size: 12px; color: #909399; margin-top: 3px;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}

.module-count { text-align: right; z-index: 1; flex-shrink: 0; }

.count-num {
  display: block; font-size: 16px; font-weight: 700;
  color: var(--accent); font-family: 'Courier New', monospace;
}

.count-label { font-size: 11px; color: #c0c4cc; }

.module-arrow {
  z-index: 1; color: var(--accent); opacity: 0;
  transform: translateX(-6px); transition: all 0.2s; flex-shrink: 0;
}

/* ========== 状态卡片 ========== */
.status-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.status-card {
  background: #fff; border: 1px solid #e4e7ed;
  border-radius: 12px; padding: 20px;
  display: flex; flex-direction: column; gap: 12px;
  transition: all 0.2s;
  &:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.08); transform: translateY(-2px); }
}

.status-icon {
  width: 40px; height: 40px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
}

.status-value { font-size: 22px; font-weight: 700; color: #1a2a4a; font-family: 'Courier New', monospace; }
.status-label { font-size: 12px; color: #909399; margin-top: 2px; }
.status-change {
  font-size: 12px; font-weight: 600; margin-top: 6px;
  &.up   { color: #67c23a; }
  &.down { color: #f56c6c; }
}

.status-chart { height: 36px; margin: -4px; svg { width: 100%; height: 100%; } }

/* ========== 活动区 ========== */
.section-activity {
  display: flex;
  gap: 32px;
  background: #f5f7fa;
}

.activity-left { flex: 0 0 480px; }
.activity-right { flex: 1; }
.activity-list { display: flex; flex-direction: column; gap: 0; }

.activity-item {
  display: flex; align-items: flex-start; gap: 14px;
  padding: 14px 0; border-bottom: 1px solid #ebeef5;
  &:last-child { border-bottom: none; }
}

.activity-timeline { display: flex; flex-direction: column; align-items: center; flex-shrink: 0; padding-top: 4px; }
.act-dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }
.act-line { width: 1px; flex: 1; background: #ebeef5; margin-top: 4px; min-height: 32px; }
.activity-item:last-child .act-line { display: none; }
.activity-content { flex: 1; min-width: 0; }
.act-title { font-size: 13px; font-weight: 600; color: #303133; line-height: 1.4; }
.act-desc  { font-size: 12px; color: #909399; margin-top: 3px; }
.act-time  { font-size: 11px; color: #c0c4cc; margin-top: 4px; }
.act-badge { font-size: 11px; padding: 2px 8px; border-radius: 8px; white-space: nowrap; font-weight: 600; flex-shrink: 0; }

/* ========== 预警卡片 ========== */
.alert-cards { display: flex; flex-direction: column; gap: 10px; }

.alert-card-item {
  display: flex; align-items: center; gap: 14px;
  padding: 14px 16px; background: #fff; border-radius: 10px;
  border: 1px solid #e4e7ed; position: relative; overflow: hidden;
  transition: all 0.2s;

  .alert-level-bar {
    position: absolute; left: 0; top: 0; bottom: 0; width: 4px;
    border-radius: 4px 0 0 4px;
  }

  &.level-high .alert-level-bar { background: #f56c6c; }
  &.level-mid  .alert-level-bar { background: #e6a23c; }
  &:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); transform: translateX(3px); }
}

.alert-body { flex: 1; min-width: 0; padding-left: 4px; }
.alert-title { font-size: 13px; font-weight: 600; color: #303133; }
.alert-desc  { font-size: 12px; color: #909399; margin-top: 3px; }
.alert-meta  { flex-shrink: 0; text-align: right; }
.alert-badge {
  font-size: 11px; padding: 2px 8px; border-radius: 8px;
  background: #fef0f0; color: #f56c6c; font-weight: 600;
}
.level-mid .alert-badge { background: #fdf6ec; color: #e6a23c; }
.alert-time { font-size: 11px; color: #c0c4cc; margin-top: 4px; }
</style>
