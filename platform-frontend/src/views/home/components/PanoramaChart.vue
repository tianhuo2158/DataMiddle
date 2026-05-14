<template>
  <div class="panorama-mini" ref="container">
    <svg class="pano-svg" :viewBox="`0 0 ${W} ${H}`" preserveAspectRatio="xMidYMid meet">
      <defs>
        <filter id="glow">
          <feGaussianBlur stdDeviation="3" result="coloredBlur"/>
          <feMerge><feMergeNode in="coloredBlur"/><feMergeNode in="SourceGraphic"/></feMerge>
        </filter>
        <linearGradient id="linePulse" x1="0%" y1="0%" x2="100%" y2="0%">
          <stop offset="0%" stop-color="#36d1dc" stop-opacity="0"/>
          <stop offset="50%" stop-color="#36d1dc" stop-opacity="1"/>
          <stop offset="100%" stop-color="#36d1dc" stop-opacity="0"/>
          <animateTransform attributeName="gradientTransform" type="translate" from="-1 0" to="1 0" dur="2s" repeatCount="indefinite"/>
        </linearGradient>
      </defs>

      <!-- 连接线 -->
      <g class="pano-lines">
        <line v-for="edge in edges" :key="`${edge[0]}-${edge[1]}`"
          :x1="nodeMap[edge[0]]?.x" :y1="nodeMap[edge[0]]?.y"
          :x2="nodeMap[edge[1]]?.x" :y2="nodeMap[edge[1]]?.y"
          stroke="rgba(54,209,220,0.2)" stroke-width="1.5"
        />
        <!-- 数据流动线 -->
        <line v-for="(edge, i) in flowEdges" :key="`flow-${i}`"
          :x1="nodeMap[edge[0]]?.x" :y1="nodeMap[edge[0]]?.y"
          :x2="nodeMap[edge[1]]?.x" :y2="nodeMap[edge[1]]?.y"
          stroke="url(#linePulse)" stroke-width="2" opacity="0.6"
        />
      </g>

      <!-- 节点 -->
      <g v-for="node in nodes" :key="node.id">
        <!-- 外光圈 -->
        <circle
          :cx="node.x" :cy="node.y" :r="node.r + 8"
          :fill="`${node.color}18`"
          :stroke="node.color" stroke-width="0.5" stroke-opacity="0.4"
        >
          <animate v-if="node.pulse" attributeName="r" :values="`${node.r+6};${node.r+14};${node.r+6}`" dur="3s" repeatCount="indefinite"/>
          <animate v-if="node.pulse" attributeName="stroke-opacity" values="0.4;0.1;0.4" dur="3s" repeatCount="indefinite"/>
        </circle>
        <!-- 主圆 -->
        <circle
          :cx="node.x" :cy="node.y" :r="node.r"
          :fill="`${node.color}22`"
          :stroke="node.color" stroke-width="1.5"
          filter="url(#glow)"
        />
        <!-- 图标文字 -->
        <text :x="node.x" :y="node.y - 3" text-anchor="middle" dominant-baseline="middle"
          font-size="14" :fill="node.color">{{ node.icon }}</text>
        <!-- 标签 -->
        <text :x="node.x" :y="node.y + node.r + 14" text-anchor="middle"
          font-size="10" fill="#cdd3de" font-weight="600">{{ node.label }}</text>
        <text v-if="node.value" :x="node.x" :y="node.y + node.r + 24" text-anchor="middle"
          font-size="9" :fill="node.color">{{ node.value }}</text>
      </g>
    </svg>
  </div>
</template>

<script setup lang="ts">
const W = 480
const H = 320

interface PanoNode {
  id: string; x: number; y: number; r: number;
  color: string; icon: string; label: string; value?: string; pulse?: boolean
}

// 核心节点布局：中心是数据中心，周围是各业务域
const nodes: PanoNode[] = [
  // 中心：数据中心
  { id: 'core', x: 240, y: 160, r: 36, color: '#36d1dc', icon: '⬡', label: '数据中心', value: '核心枢纽', pulse: true },
  // 第一圈：主要业务域
  { id: 'supply', x: 240, y: 55, r: 24, color: '#7b61ff', icon: '🏭', label: '供应商', value: '48家' },
  { id: 'purchase', x: 370, y: 95, r: 22, color: '#ff7043', icon: '🛒', label: '采购', value: '¥284万' },
  { id: 'inventory', x: 410, y: 200, r: 24, color: '#4caf50', icon: '📦', label: '库存', value: '48,632件' },
  { id: 'sales', x: 340, y: 290, r: 22, color: '#ffc107', icon: '📈', label: '销售', value: '¥512万' },
  { id: 'production', x: 140, y: 290, r: 22, color: '#e91e63', icon: '⚙️', label: '生产', value: '92.4%' },
  { id: 'oms', x: 70, y: 200, r: 22, color: '#409eff', icon: '📋', label: '订单', value: '1,284' },
  { id: 'quality', x: 110, y: 95, r: 22, color: '#67c23a', icon: '✅', label: '质检', value: '98.7%' },
  // 第二圈：末端节点
  { id: 'customer', x: 240, y: 290, r: 16, color: '#36d1dc', icon: '👤', label: '客户' },
  { id: 'logistics', x: 430, y: 140, r: 16, color: '#7b61ff', icon: '🚚', label: '物流' },
]

// 连接关系
const edges: [string, string][] = [
  ['core', 'supply'], ['core', 'purchase'], ['core', 'inventory'],
  ['core', 'sales'], ['core', 'production'], ['core', 'oms'],
  ['core', 'quality'], ['supply', 'purchase'], ['purchase', 'inventory'],
  ['inventory', 'sales'], ['sales', 'customer'], ['inventory', 'logistics'],
  ['production', 'inventory'], ['quality', 'production'],
]

// 数据流动动画线（部分边）
const flowEdges: [string, string][] = [
  ['supply', 'purchase'], ['purchase', 'inventory'], ['inventory', 'sales'],
]

// 将边转换为坐标查找
const nodeMap = Object.fromEntries(nodes.map(n => [n.id, n]))
</script>

<style scoped lang="scss">
.panorama-mini {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pano-svg {
  width: 100%;
  height: 100%;
}
</style>
