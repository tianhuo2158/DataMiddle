<template>
  <div class="layered-panorama">
    <!-- 层级导航面包屑 -->
    <div class="layer-breadcrumb">
      <div
        v-for="(crumb, i) in breadcrumb"
        :key="crumb.id"
        class="crumb-item"
        :class="{ active: i === breadcrumb.length - 1, clickable: i < breadcrumb.length - 1 }"
        @click="i < breadcrumb.length - 1 && drillUp(i)"
      >
        <span class="crumb-label">{{ crumb.label }}</span>
        <span v-if="i < breadcrumb.length - 1" class="crumb-sep">›</span>
      </div>
    </div>

    <!-- 当前层级描述 -->
    <div class="layer-desc">
      <div class="layer-badge" :style="{ background: currentLayer.color + '22', color: currentLayer.color }">
        第{{ currentDepth + 1 }}层
      </div>
      <span class="layer-title">{{ currentLayer.title }}</span>
      <span class="layer-hint">{{ currentLayer.hint }}</span>
    </div>

    <!-- 主视图区域 -->
    <div class="panorama-view">
      <!-- 侧边层级指示器 -->
      <div class="layer-indicator">
        <div
          v-for="(layer, i) in layerDefs"
          :key="layer.id"
          class="layer-dot"
          :class="{ active: i === currentDepth }"
          :style="{ '--lc': layer.color }"
          :title="layer.title"
          @click="jumpToLayer(i)"
        >
          <div class="ld-bar"></div>
          <div class="ld-label">{{ layer.shortLabel }}</div>
        </div>
      </div>

      <!-- 节点图 -->
      <div class="node-canvas" @click.self="handleCanvasClick">
        <transition-group name="node-fade" tag="div" class="node-canvas-inner">
          <div
            v-for="node in currentNodes"
            :key="node.id"
            class="pano-node"
            :class="{ expandable: node.children && node.children.length > 0, selected: selectedNode === node.id }"
            :style="{
              left: node.x + '%',
              top: node.y + '%',
              '--nc': node.color,
              '--ns': node.size === 'lg' ? '90px' : node.size === 'sm' ? '60px' : '76px'
            }"
            @click.stop="handleNodeClick(node)"
          >
            <!-- 光圈动画 -->
            <div class="node-halo" v-if="node.pulse"></div>
            <!-- 节点主体 -->
            <div class="node-body">
              <div class="node-icon">{{ node.icon }}</div>
              <div class="node-name">{{ node.name }}</div>
              <div v-if="node.metric" class="node-metric">{{ node.metric }}</div>
            </div>
            <!-- 可展开指示 -->
            <div v-if="node.children && node.children.length > 0" class="node-expand-hint">
              <svg viewBox="0 0 12 12" fill="currentColor"><path d="M6 2v8M2 6h8" stroke="currentColor" stroke-width="1.5" fill="none"/></svg>
            </div>
            <!-- 连接线到子节点的汇聚点 -->
            <div class="node-connector"></div>
          </div>
        </transition-group>

        <!-- SVG 连接线层 -->
        <svg class="connection-svg" viewBox="0 0 100 100" preserveAspectRatio="none">
          <defs>
            <marker id="arrow" markerWidth="6" markerHeight="6" refX="5" refY="3" orient="auto">
              <path d="M0,0 L0,6 L6,3 z" fill="rgba(54,209,220,0.5)"/>
            </marker>
          </defs>
          <g v-for="edge in currentEdges" :key="`${edge.from}-${edge.to}`">
            <path
              :d="getCurvePath(edge)"
              fill="none"
              :stroke="edge.color || 'rgba(54,209,220,0.3)'"
              stroke-width="0.4"
              stroke-dasharray="2,2"
              marker-end="url(#arrow)"
            />
          </g>
        </svg>
      </div>

      <!-- 右侧详情面板 -->
      <transition name="panel-slide">
        <div v-if="selectedNodeData" class="detail-panel">
          <div class="detail-header" :style="{ borderTopColor: selectedNodeData.color }">
            <div class="detail-icon" :style="{ background: selectedNodeData.color + '22' }">
              {{ selectedNodeData.icon }}
            </div>
            <div class="detail-title-area">
              <div class="detail-name">{{ selectedNodeData.name }}</div>
              <div class="detail-layer">{{ currentLayer.title }}</div>
            </div>
            <button class="detail-close" @click="selectedNode = null">✕</button>
          </div>

          <div class="detail-body">
            <!-- KPI指标 -->
            <div v-if="selectedNodeData.kpis" class="detail-kpis">
              <div class="detail-kpi" v-for="kpi in selectedNodeData.kpis" :key="kpi.label">
                <div class="kpi-val" :style="{ color: selectedNodeData.color }">{{ kpi.value }}</div>
                <div class="kpi-lbl">{{ kpi.label }}</div>
              </div>
            </div>

            <!-- 功能列表 -->
            <div v-if="selectedNodeData.features" class="detail-features">
              <div class="feat-title">核心功能</div>
              <div
                v-for="feat in selectedNodeData.features"
                :key="feat.name"
                class="feat-item"
                :class="{ clickable: feat.path }"
                @click="feat.path && $emit('navigate', feat.path)"
              >
                <span class="feat-dot" :style="{ background: selectedNodeData.color }"></span>
                <span class="feat-name">{{ feat.name }}</span>
                <span v-if="feat.path" class="feat-link">→</span>
              </div>
            </div>

            <!-- 钻入按钮 -->
            <button
              v-if="selectedNodeData.children && selectedNodeData.children.length > 0"
              class="drill-btn"
              :style="{ '--dc': selectedNodeData.color }"
              @click="drillInto(selectedNodeData)"
            >
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/><line x1="11" y1="8" x2="11" y2="14"/><line x1="8" y1="11" x2="14" y2="11"/></svg>
              深入查看 {{ selectedNodeData.children.length }} 个子模块
            </button>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const emit = defineEmits<{ (e: 'navigate', path: string): void }>()

// ========== 层级定义 ==========
const layerDefs = [
  { id: 'L0', title: '供应链战略总览', shortLabel: '战略层', color: '#36d1dc', hint: '点击节点可深入查看下一层级详情' },
  { id: 'L1', title: '业务域详情层', shortLabel: '业务层', color: '#7b61ff', hint: '查看各业务域的功能模块分布' },
  { id: 'L2', title: '功能模块执行层', shortLabel: '执行层', color: '#ff7043', hint: '具体功能模块与操作入口' },
]

interface PanoFeature { name: string; path?: string }
interface PanoKpi { label: string; value: string }
interface PanoNode {
  id: string; name: string; icon: string; color: string;
  x: number; y: number; size?: 'sm' | 'md' | 'lg'; metric?: string; pulse?: boolean;
  kpis?: PanoKpi[]; features?: PanoFeature[]; children?: PanoNode[]
}
interface PanoEdge { from: string; to: string; color?: string }

// ========== 三层数据结构 ==========
// L0：战略总览层
const L0Nodes: PanoNode[] = [
  {
    id: 'sc-hub', name: '供应链中枢', icon: '⬡', color: '#36d1dc', x: 43, y: 38,
    size: 'lg', pulse: true, metric: '全链路协同',
    kpis: [
      { label: '在管SKU', value: '2,486' }, { label: '活跃供应商', value: '48家' },
      { label: '今日吞吐', value: '1,284单' }, { label: '系统健康度', value: '99.2%' }
    ],
    features: [{ name: '进入数据大屏', path: '/dashboard' }, { name: '查看系统日志' }],
    children: [] // L1展开
  },
  {
    id: 'upstream', name: '上游采购域', icon: '🏭', color: '#7b61ff', x: 15, y: 18,
    size: 'md', metric: '¥284万/月',
    kpis: [{ label: '供应商数', value: '48家' }, { label: '在途金额', value: '¥284万' }],
    features: [
      { name: '采购订单管理', path: '/purchase/order' },
      { name: '采购申请', path: '/purchase/request' },
      { name: '供应商管理', path: '/masterdata/supplier' }
    ],
    children: []
  },
  {
    id: 'midstream', name: '中台库存域', icon: '📦', color: '#4caf50', x: 72, y: 18,
    size: 'md', metric: '48,632件',
    kpis: [{ label: '总库存', value: '48,632件' }, { label: '仓库数', value: '3个' }],
    features: [
      { name: '库存查询', path: '/inventory/stock' },
      { name: '入库管理', path: '/inventory/inbound' },
      { name: '出库管理', path: '/inventory/outbound' }
    ],
    children: []
  },
  {
    id: 'downstream', name: '下游销售域', icon: '📈', color: '#ffc107', x: 15, y: 65,
    size: 'md', metric: '¥512万/月',
    kpis: [{ label: '月销售额', value: '¥512万' }, { label: '今日订单', value: '1,284' }],
    features: [
      { name: '销售订单', path: '/sales/order' },
      { name: '发货管理', path: '/sales/delivery' },
      { name: '商城订单', path: '/mall/order' }
    ],
    children: []
  },
  {
    id: 'production', name: '生产制造域', icon: '⚙️', color: '#e91e63', x: 72, y: 65,
    size: 'md', metric: '完成率92.4%',
    kpis: [{ label: '在产工单', value: '28个' }, { label: '完成率', value: '92.4%' }],
    features: [
      { name: '生产工单', path: '/production/order' },
      { name: '领料管理', path: '/production/picking' },
      { name: '工序报工', path: '/production/workreport' }
    ],
    children: []
  },
  {
    id: 'quality', name: '质量保障域', icon: '✅', color: '#67c23a', x: 43, y: 75,
    size: 'sm', metric: '合格率98.7%',
    kpis: [{ label: '今日质检', value: '156批' }, { label: '合格率', value: '98.7%' }],
    features: [
      { name: '质检单管理', path: '/quality/inspection' },
      { name: '质量追溯', path: '/quality/trace' }
    ],
    children: []
  },
]

const L0Edges: PanoEdge[] = [
  { from: 'sc-hub', to: 'upstream', color: 'rgba(123,97,255,0.4)' },
  { from: 'sc-hub', to: 'midstream', color: 'rgba(76,175,80,0.4)' },
  { from: 'sc-hub', to: 'downstream', color: 'rgba(255,193,7,0.4)' },
  { from: 'sc-hub', to: 'production', color: 'rgba(233,30,99,0.4)' },
  { from: 'upstream', to: 'midstream', color: 'rgba(54,209,220,0.3)' },
  { from: 'midstream', to: 'downstream', color: 'rgba(54,209,220,0.3)' },
  { from: 'production', to: 'midstream', color: 'rgba(54,209,220,0.3)' },
  { from: 'quality', to: 'production', color: 'rgba(103,194,58,0.3)' },
]

// ========== 状态 ==========
const currentDepth = ref(0)
const breadcrumb = ref([{ id: 'L0', label: '供应链总览' }])
const drillStack = ref<{ nodes: PanoNode[], edges: PanoEdge[], label: string }[]>([
  { nodes: L0Nodes, edges: L0Edges, label: '供应链总览' }
])
const selectedNode = ref<string | null>(null)

const currentLayer = computed(() => layerDefs[Math.min(currentDepth.value, layerDefs.length - 1)])
const currentNodes = computed(() => drillStack.value[drillStack.value.length - 1].nodes)
const currentEdges = computed(() => drillStack.value[drillStack.value.length - 1].edges)
const selectedNodeData = computed(() =>
  selectedNode.value ? currentNodes.value.find(n => n.id === selectedNode.value) || null : null
)

function handleNodeClick(node: PanoNode) {
  if (selectedNode.value === node.id) {
    selectedNode.value = null
  } else {
    selectedNode.value = node.id
  }
}

function handleCanvasClick() {
  selectedNode.value = null
}

function drillInto(node: PanoNode) {
  if (!node.children || node.children.length === 0) return

  // 生成子层节点（基于L1展开逻辑）
  const childNodes = generateChildNodes(node)
  const childEdges = generateChildEdges(childNodes)

  drillStack.value.push({ nodes: childNodes, edges: childEdges, label: node.name })
  breadcrumb.value.push({ id: node.id, label: node.name })
  currentDepth.value = Math.min(currentDepth.value + 1, layerDefs.length - 1)
  selectedNode.value = null
}

function drillUp(targetIndex: number) {
  const steps = drillStack.value.length - 1 - targetIndex
  for (let i = 0; i < steps; i++) {
    drillStack.value.pop()
    breadcrumb.value.pop()
  }
  currentDepth.value = Math.max(0, breadcrumb.value.length - 1)
  selectedNode.value = null
}

function jumpToLayer(layerIndex: number) {
  if (layerIndex >= drillStack.value.length) return
  drillUp(layerIndex)
}

// 从节点的 features 生成子节点
function generateChildNodes(parent: PanoNode): PanoNode[] {
  const features = parent.features || []
  const count = Math.max(features.length, 3)
  const cx = 50, cy = 50, r = 30
  return features.map((feat, i) => {
    const angle = (i / count) * Math.PI * 2 - Math.PI / 2
    return {
      id: `${parent.id}-child-${i}`,
      name: feat.name,
      icon: ['📝', '🔍', '📊', '⚡', '🔧', '📌'][i % 6],
      color: parent.color,
      x: cx + Math.cos(angle) * r,
      y: cy + Math.sin(angle) * r,
      size: 'sm' as const,
      metric: '',
      kpis: [],
      features: feat.path ? [{ name: '前往该功能', path: feat.path }] : [],
      children: []
    }
  })
}

function generateChildEdges(nodes: PanoNode[]): PanoEdge[] {
  const edges: PanoEdge[] = []
  for (let i = 0; i < nodes.length - 1; i++) {
    edges.push({ from: nodes[i].id, to: nodes[i + 1].id, color: 'rgba(54,209,220,0.25)' })
  }
  return edges
}

// SVG曲线路径（基于百分比坐标）
function getCurvePath(edge: PanoEdge): string {
  const fromNode = currentNodes.value.find(n => n.id === edge.from)
  const toNode = currentNodes.value.find(n => n.id === edge.to)
  if (!fromNode || !toNode) return ''
  const x1 = fromNode.x, y1 = fromNode.y
  const x2 = toNode.x, y2 = toNode.y
  const cx = (x1 + x2) / 2, cy = (y1 + y2) / 2 - 10
  return `M ${x1} ${y1} Q ${cx} ${cy} ${x2} ${y2}`
}
</script>

<style scoped lang="scss">
.layered-panorama {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* ========== 面包屑 ========== */
.layer-breadcrumb {
  display: flex;
  align-items: center;
  gap: 4px;
}

.crumb-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;

  &.active {
    color: #1a2a4a;
    font-weight: 600;
  }

  &.clickable {
    cursor: pointer;
    &:hover { color: #36d1dc; }
  }
}

.crumb-sep {
  color: #c0c4cc;
  font-size: 16px;
}

/* ========== 层级描述 ========== */
.layer-desc {
  display: flex;
  align-items: center;
  gap: 10px;
}

.layer-badge {
  font-size: 11px;
  font-weight: 700;
  padding: 3px 10px;
  border-radius: 12px;
  letter-spacing: 1px;
}

.layer-title {
  font-size: 15px;
  font-weight: 700;
  color: #1a2a4a;
}

.layer-hint {
  font-size: 12px;
  color: #909399;
  margin-left: 4px;
}

/* ========== 主视图区 ========== */
.panorama-view {
  display: flex;
  gap: 16px;
  height: 480px;
}

/* ========== 层级指示器 ========== */
.layer-indicator {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  flex-shrink: 0;
  width: 80px;
}

.layer-dot {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  opacity: 0.4;
  transition: all 0.2s;

  &.active {
    opacity: 1;
  }

  &:hover {
    opacity: 0.8;
  }
}

.ld-bar {
  width: 4px;
  height: 32px;
  border-radius: 2px;
  background: var(--lc);
}

.ld-label {
  font-size: 10px;
  color: #606266;
  text-align: center;
  white-space: nowrap;
}

/* ========== 节点画布 ========== */
.node-canvas {
  flex: 1;
  position: relative;
  background: linear-gradient(135deg, #f8fbff 0%, #eef3fa 100%);
  border-radius: 16px;
  border: 1px solid #e4e7ed;
  overflow: hidden;
  min-height: 0;
}

.node-canvas-inner {
  position: absolute;
  inset: 0;
}

.connection-svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

/* ========== 节点样式 ========== */
.pano-node {
  position: absolute;
  width: var(--ns);
  height: var(--ns);
  transform: translate(-50%, -50%);
  cursor: pointer;

  .node-halo {
    position: absolute;
    inset: -12px;
    border-radius: 50%;
    border: 2px solid var(--nc);
    opacity: 0.3;
    animation: halo-pulse 2.5s infinite;
  }

  .node-body {
    width: 100%;
    height: 100%;
    border-radius: 50%;
    background: rgba(255,255,255,0.9);
    border: 2px solid var(--nc);
    box-shadow: 0 4px 16px rgba(0,0,0,0.08), 0 0 0 4px rgba(0,0,0,0.06);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 2px;
    transition: all 0.2s;
    position: relative;
    z-index: 1;
  }

  .node-icon { font-size: 20px; line-height: 1; }
  .node-name { font-size: 11px; font-weight: 700; color: #1a2a4a; text-align: center; padding: 0 4px; line-height: 1.2; }
  .node-metric { font-size: 9px; color: var(--nc); font-weight: 600; }

  .node-expand-hint {
    position: absolute;
    bottom: -4px;
    right: -4px;
    width: 18px;
    height: 18px;
    border-radius: 50%;
    background: var(--nc);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 2;
    svg { width: 10px; height: 10px; }
  }

  &:hover .node-body {
    transform: scale(1.08);
    box-shadow: 0 8px 24px rgba(0,0,0,0.15), 0 0 0 6px rgba(0,0,0,0.08);
  }

  &.selected .node-body {
    border-color: var(--nc);
    background: rgba(255,255,255,0.92);
    box-shadow: 0 6px 20px rgba(0,0,0,0.2);
  }
}

@keyframes halo-pulse {
  0%, 100% { transform: scale(1); opacity: 0.3; }
  50% { transform: scale(1.15); opacity: 0.1; }
}

.node-fade-enter-active,
.node-fade-leave-active { transition: all 0.3s ease; }
.node-fade-enter-from,
.node-fade-leave-to { opacity: 0; transform: translate(-50%, -50%) scale(0.7); }

/* ========== 详情面板 ========== */
.detail-panel {
  width: 280px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 16px;
  border: 1px solid #e4e7ed;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.detail-header {
  padding: 16px;
  border-top: 3px solid #36d1dc;
  display: flex;
  align-items: center;
  gap: 10px;
  background: #fafbfc;
  border-bottom: 1px solid #f0f0f0;
  flex-shrink: 0;
}

.detail-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.detail-title-area { flex: 1; min-width: 0; }
.detail-name { font-size: 14px; font-weight: 700; color: #1a2a4a; }
.detail-layer { font-size: 11px; color: #909399; margin-top: 2px; }

.detail-close {
  background: none;
  border: none;
  color: #c0c4cc;
  cursor: pointer;
  font-size: 14px;
  padding: 4px;
  border-radius: 4px;
  &:hover { color: #606266; background: #f0f0f0; }
}

.detail-body {
  padding: 16px;
  overflow-y: auto;
  flex: 1;
}

.detail-kpis {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin-bottom: 16px;
}

.detail-kpi {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 10px;
  text-align: center;
  .kpi-val { font-size: 16px; font-weight: 700; font-family: 'Courier New', monospace; }
  .kpi-lbl { font-size: 11px; color: #909399; margin-top: 3px; }
}

.detail-features {
  margin-bottom: 16px;
}

.feat-title {
  font-size: 12px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.feat-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 8px;
  border-radius: 6px;
  font-size: 13px;
  color: #303133;
  transition: background 0.15s;

  &.clickable {
    cursor: pointer;
    &:hover {
      background: #f5f7fa;
      color: #36d1dc;
      .feat-link { opacity: 1; }
    }
  }
}

.feat-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  flex-shrink: 0;
}

.feat-name { flex: 1; }

.feat-link {
  color: #36d1dc;
  font-size: 14px;
  opacity: 0;
  transition: opacity 0.15s;
}

.drill-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px;
  background: rgba(54, 209, 220, 0.1);
  border: 1px solid rgba(54, 209, 220, 0.3);
  border-radius: 8px;
  color: var(--dc);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;

  svg { width: 16px; height: 16px; }

  &:hover {
    background: rgba(54, 209, 220, 0.18);
    transform: scale(1.02);
  }
}

.panel-slide-enter-active,
.panel-slide-leave-active { transition: all 0.3s ease; }
.panel-slide-enter-from,
.panel-slide-leave-to { opacity: 0; transform: translateX(20px); }
</style>
