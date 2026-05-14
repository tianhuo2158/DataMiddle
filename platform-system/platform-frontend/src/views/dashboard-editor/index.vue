<template>
  <div class="editor-page">
    <!-- 顶部工具栏 -->
    <div class="editor-toolbar">
      <div class="toolbar-left">
        <el-icon class="logo-icon"><Grid /></el-icon>
        <span class="toolbar-title">看板编辑器</span>
        <el-divider direction="vertical" />
        <el-input v-model="boardName" size="small" style="width:180px" placeholder="看板名称" />
        <el-tag size="small" type="success">已保存</el-tag>
      </div>
      <div class="toolbar-center">
        <el-button-group>
          <el-button size="small" :type="zoom === 0.75 ? 'primary' : ''" @click="zoom = 0.75">75%</el-button>
          <el-button size="small" :type="zoom === 1 ? 'primary' : ''" @click="zoom = 1">100%</el-button>
          <el-button size="small" :type="zoom === 1.25 ? 'primary' : ''" @click="zoom = 1.25">125%</el-button>
        </el-button-group>
        <el-button size="small" :icon="Grid" @click="showGrid = !showGrid" :type="showGrid ? 'primary' : ''">网格</el-button>
      </div>
      <div class="toolbar-right">
        <el-button size="small" plain @click="clearCanvas">清空画布</el-button>
        <el-button size="small" plain @click="importLayout">导入布局</el-button>
        <el-button size="small" plain @click="exportLayout">导出 JSON</el-button>
        <el-button size="small" type="warning" :icon="Document" @click="showImportDialog = true">
          导入文件数据
        </el-button>
        <el-button size="small" type="primary" @click="previewMode = !previewMode">
          {{ previewMode ? '退出预览' : '预览' }}
        </el-button>
        <el-button size="small" type="success" @click="saveBoard">保存看板</el-button>
      </div>
    </div>

    <div class="editor-body">
      <!-- 左侧：组件面板 -->
      <div class="component-panel" v-if="!previewMode">
        <div class="panel-header">组件库</div>

        <div class="panel-search">
          <el-input v-model="componentSearch" size="small" placeholder="搜索组件..." clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>

        <div v-for="group in filteredComponentGroups" :key="group.name" class="component-group">
          <div class="group-label">{{ group.name }}</div>
          <div class="component-grid">
            <div
              v-for="comp in group.items"
              :key="comp.type"
              class="comp-item"
              draggable="true"
              @dragstart="onDragStart($event, comp)"
            >
              <div class="comp-icon" :style="`background: ${comp.color}`">
                <el-icon><component :is="comp.icon" /></el-icon>
              </div>
              <span class="comp-name">{{ comp.name }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间：画布区 -->
      <div
        class="canvas-wrap"
        ref="canvasWrap"
        @dragover.prevent
        @drop="onDrop"
        @click.self="selectedWidget = null"
      >
        <div
          class="canvas"
          :style="{
            transform: `scale(${zoom})`,
            backgroundImage: showGrid && !previewMode ? 'linear-gradient(rgba(99,102,241,0.08) 1px, transparent 1px), linear-gradient(90deg, rgba(99,102,241,0.08) 1px, transparent 1px)' : 'none',
            backgroundSize: '20px 20px'
          }"
        >
          <!-- 占位提示 -->
          <div v-if="widgets.length === 0" class="canvas-placeholder">
            <el-icon class="ph-icon"><Grid /></el-icon>
            <p>从左侧拖拽组件到此处</p>
            <p class="ph-sub">支持拖拽、调整大小、自由布局</p>
          </div>

          <!-- 渲染的组件 -->
          <div
            v-for="widget in widgets"
            :key="widget.id"
            class="widget-item"
            :class="{ selected: selectedWidget?.id === widget.id, 'preview-mode': previewMode }"
            :style="{
              left: widget.x + 'px',
              top: widget.y + 'px',
              width: widget.w + 'px',
              height: widget.h + 'px',
              zIndex: widget.z
            }"
            @mousedown="!previewMode && startDrag($event, widget)"
            @click.stop="!previewMode && (selectedWidget = widget)"
          >
            <!-- 选中时的控制点 -->
            <template v-if="!previewMode && selectedWidget?.id === widget.id">
              <div class="resize-handle n" @mousedown.stop="startResize($event, widget, 'n')"></div>
              <div class="resize-handle s" @mousedown.stop="startResize($event, widget, 's')"></div>
              <div class="resize-handle e" @mousedown.stop="startResize($event, widget, 'e')"></div>
              <div class="resize-handle w" @mousedown.stop="startResize($event, widget, 'w')"></div>
              <div class="resize-handle ne" @mousedown.stop="startResize($event, widget, 'ne')"></div>
              <div class="resize-handle nw" @mousedown.stop="startResize($event, widget, 'nw')"></div>
              <div class="resize-handle se" @mousedown.stop="startResize($event, widget, 'se')"></div>
              <div class="resize-handle sw" @mousedown.stop="startResize($event, widget, 'sw')"></div>
              <div class="widget-toolbar">
                <el-icon @click.stop="duplicateWidget(widget)"><CopyDocument /></el-icon>
                <el-icon @click.stop="bringToFront(widget)"><Top /></el-icon>
                <el-icon @click.stop="removeWidget(widget.id)" class="del-icon"><Delete /></el-icon>
              </div>
            </template>

            <!-- 组件内容渲染 -->
            <WidgetRenderer :widget="widget" :preview="previewMode" />
          </div>
        </div>
      </div>

      <!-- 右侧：属性面板 -->
      <div class="property-panel" v-if="!previewMode">
        <template v-if="selectedWidget">
          <div class="panel-header">属性配置</div>

          <el-form label-position="top" size="small" class="prop-form">
            <el-form-item label="组件标题">
              <el-input v-model="selectedWidget.title" />
            </el-form-item>
            <el-form-item label="位置 X / Y">
              <div style="display:flex;gap:8px">
                <el-input-number v-model="selectedWidget.x" :step="10" style="flex:1" />
                <el-input-number v-model="selectedWidget.y" :step="10" style="flex:1" />
              </div>
            </el-form-item>
            <el-form-item label="宽度 / 高度">
              <div style="display:flex;gap:8px">
                <el-input-number v-model="selectedWidget.w" :min="80" :step="20" style="flex:1" />
                <el-input-number v-model="selectedWidget.h" :min="60" :step="20" style="flex:1" />
              </div>
            </el-form-item>
            <el-form-item label="背景颜色">
              <el-color-picker v-model="selectedWidget.bgColor" show-alpha />
            </el-form-item>
            <el-form-item label="边框圆角">
              <el-slider v-model="selectedWidget.borderRadius" :max="32" show-input />
            </el-form-item>
            <el-form-item label="背景渐变">
              <el-select v-model="selectedWidget.gradient">
                <el-option label="无" value="" />
                <el-option label="蓝紫渐变" value="linear-gradient(135deg,#667eea,#764ba2)" />
                <el-option label="橙红渐变" value="linear-gradient(135deg,#f093fb,#f5576c)" />
                <el-option label="青蓝渐变" value="linear-gradient(135deg,#4facfe,#00f2fe)" />
                <el-option label="绿薄荷" value="linear-gradient(135deg,#43e97b,#38f9d7)" />
                <el-option label="金橙渐变" value="linear-gradient(135deg,#fa8231,#f7b733)" />
                <el-option label="深空黑" value="linear-gradient(135deg,#0f0c29,#302b63)" />
              </el-select>
            </el-form-item>
            <el-form-item label="数值显示">
              <el-input v-model="selectedWidget.value" placeholder="如：¥12,345" />
            </el-form-item>
            <el-form-item label="副标题">
              <el-input v-model="selectedWidget.subtitle" placeholder="如：较昨日 ↑12%" />
            </el-form-item>
            <el-form-item label="层级 Z-Index">
              <el-input-number v-model="selectedWidget.z" :min="1" :max="100" />
            </el-form-item>
          </el-form>

          <el-button type="danger" plain size="small" style="width:100%;margin-top:8px" @click="removeWidget(selectedWidget.id)">
            删除此组件
          </el-button>
        </template>

        <template v-else>
          <div class="panel-header">看板属性</div>
          <el-form label-position="top" size="small" class="prop-form">
            <el-form-item label="看板名称">
              <el-input v-model="boardName" />
            </el-form-item>
            <el-form-item label="画布背景">
              <el-select v-model="canvasBg">
                <el-option label="浅灰" value="#f0f2f5" />
                <el-option label="深空黑" value="#080f1f" />
                <el-option label="纯白" value="#ffffff" />
                <el-option label="深蓝" value="#0d1b2a" />
              </el-select>
            </el-form-item>
            <el-form-item label="画布尺寸">
              <el-select v-model="canvasSize">
                <el-option label="1920×1080 (16:9)" value="1920x1080" />
                <el-option label="1280×720 (HD)" value="1280x720" />
                <el-option label="2560×1440 (2K)" value="2560x1440" />
                <el-option label="自由布局" value="free" />
              </el-select>
            </el-form-item>
          </el-form>

          <el-divider>快速模板</el-divider>
          <div class="template-list">
            <div
              v-for="tpl in templates"
              :key="tpl.name"
              class="tpl-item"
              @click="applyTemplate(tpl)"
            >
              <div class="tpl-preview" :style="`background:${tpl.color}`">
                <el-icon><component :is="tpl.icon" /></el-icon>
              </div>
              <span>{{ tpl.name }}</span>
            </div>
          </div>
        </template>
      </div>
    </div>

    <!-- 底部状态栏 -->
    <div class="status-bar" v-if="!previewMode">
      <span>组件数量：{{ widgets.length }}</span>
      <span>|</span>
      <span v-if="selectedWidget">选中：{{ selectedWidget.title }} ({{ selectedWidget.x }}, {{ selectedWidget.y }})</span>
      <span v-else>点击组件选中 · 拖拽移动 · 拖拽边缘调整大小</span>
      <span class="status-right">画布：{{ canvasSize }} · 缩放：{{ (zoom * 100).toFixed(0) }}%</span>
    </div>

    <!-- 文件数据导入弹窗 -->
    <DataImportDialog v-model="showImportDialog" @import="onFileDataImport" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Grid, Search, CopyDocument, Top, Delete, Document } from '@element-plus/icons-vue'
import WidgetRenderer from './WidgetRenderer.vue'
import DataImportDialog from './DataImportDialog.vue'

const boardName = ref('我的看板')
const zoom = ref(1)
const showGrid = ref(true)
const previewMode = ref(false)
const canvasBg = ref('#f0f2f5')
const canvasSize = ref('1920x1080')
const componentSearch = ref('')
const selectedWidget = ref<any>(null)
const canvasWrap = ref<HTMLElement>()
const showImportDialog = ref(false)

interface Widget {
  id: string
  type: string
  title: string
  x: number
  y: number
  w: number
  h: number
  z: number
  bgColor: string
  gradient: string
  borderRadius: number
  value: string
  subtitle: string
  icon?: string
  color?: string
}

const widgets = ref<Widget[]>([])

// 组件库定义
const componentGroups = [
  {
    name: '数据卡片',
    items: [
      { type: 'kpi-card', name: 'KPI卡片', icon: 'TrendCharts', color: '#667eea' },
      { type: 'stat-card', name: '统计卡片', icon: 'DataAnalysis', color: '#4facfe' },
      { type: 'progress-card', name: '进度卡片', icon: 'Odometer', color: '#43e97b' },
      { type: 'compare-card', name: '对比卡片', icon: 'Switch', color: '#fa8231' }
    ]
  },
  {
    name: '图表组件',
    items: [
      { type: 'bar-chart', name: '柱状图', icon: 'Histogram', color: '#667eea' },
      { type: 'line-chart', name: '折线图', icon: 'TrendCharts', color: '#f093fb' },
      { type: 'pie-chart', name: '饼图', icon: 'PieChart', color: '#4facfe' },
      { type: 'area-chart', name: '面积图', icon: 'DataLine', color: '#43e97b' }
    ]
  },
  {
    name: '表格列表',
    items: [
      { type: 'data-table', name: '数据表格', icon: 'Grid', color: '#764ba2' },
      { type: 'rank-list', name: '排行榜', icon: 'List', color: '#f5576c' },
      { type: 'alert-list', name: '预警列表', icon: 'Warning', color: '#fa8231' }
    ]
  },
  {
    name: '装饰元素',
    items: [
      { type: 'title-block', name: '标题块', icon: 'EditPen', color: '#9b59b6' },
      { type: 'divider-line', name: '分隔线', icon: 'Minus', color: '#95a5a6' },
      { type: 'image-block', name: '图片框', icon: 'Picture', color: '#e67e22' },
      { type: 'clock-widget', name: '时钟', icon: 'Clock', color: '#1abc9c' }
    ]
  }
]

const filteredComponentGroups = computed(() => {
  if (!componentSearch.value) return componentGroups
  return componentGroups.map(g => ({
    ...g,
    items: g.items.filter(i => i.name.includes(componentSearch.value))
  })).filter(g => g.items.length > 0)
})

// 拖拽新增
let dragComp: any = null
const onDragStart = (e: DragEvent, comp: any) => {
  dragComp = comp
  e.dataTransfer!.effectAllowed = 'copy'
}

const onDrop = (e: DragEvent) => {
  if (!dragComp || !canvasWrap.value) return
  const rect = canvasWrap.value.getBoundingClientRect()
  const x = Math.round((e.clientX - rect.left - 60) / zoom.value / 20) * 20
  const y = Math.round((e.clientY - rect.top - 40) / zoom.value / 20) * 20
  addWidget(dragComp, Math.max(0, x), Math.max(0, y))
  dragComp = null
}

const defaultSizes: Record<string, [number, number]> = {
  'kpi-card': [200, 110],
  'stat-card': [220, 120],
  'progress-card': [240, 130],
  'compare-card': [280, 130],
  'bar-chart': [400, 260],
  'line-chart': [400, 260],
  'pie-chart': [300, 260],
  'area-chart': [420, 260],
  'data-table': [560, 280],
  'rank-list': [280, 300],
  'alert-list': [340, 220],
  'title-block': [400, 60],
  'divider-line': [600, 24],
  'image-block': [240, 160],
  'clock-widget': [200, 100]
}

const addWidget = (comp: any, x = 80, y = 80) => {
  const [w, h] = defaultSizes[comp.type] || [240, 140]
  widgets.value.push({
    id: `w-${Date.now()}`,
    type: comp.type,
    title: comp.name,
    x, y, w, h,
    z: widgets.value.length + 1,
    bgColor: '#ffffff',
    gradient: '',
    borderRadius: 12,
    value: getDefaultValue(comp.type),
    subtitle: getDefaultSubtitle(comp.type),
    icon: comp.icon,
    color: comp.color
  })
}

const getDefaultValue = (type: string) => {
  const map: Record<string, string> = {
    'kpi-card': '¥128,450',
    'stat-card': '3,842',
    'progress-card': '78%',
    'compare-card': '+12.5%'
  }
  return map[type] || ''
}
const getDefaultSubtitle = (type: string) => {
  const map: Record<string, string> = {
    'kpi-card': '较上月 ↑8.3%',
    'stat-card': '今日新增 +128',
    'progress-card': '目标达成率',
    'compare-card': '同比增长'
  }
  return map[type] || ''
}

// 拖拽移动
let dragState: any = null
const startDrag = (e: MouseEvent, widget: any) => {
  selectedWidget.value = widget
  const startX = e.clientX
  const startY = e.clientY
  const origX = widget.x
  const origY = widget.y
  dragState = { widget, startX, startY, origX, origY, mode: 'move' }
  document.addEventListener('mousemove', onMouseMove)
  document.addEventListener('mouseup', onMouseUp)
  e.preventDefault()
}

const startResize = (e: MouseEvent, widget: any, dir: string) => {
  dragState = {
    widget, dir, mode: 'resize',
    startX: e.clientX, startY: e.clientY,
    origX: widget.x, origY: widget.y,
    origW: widget.w, origH: widget.h
  }
  document.addEventListener('mousemove', onMouseMove)
  document.addEventListener('mouseup', onMouseUp)
  e.preventDefault()
}

const onMouseMove = (e: MouseEvent) => {
  if (!dragState) return
  const dx = (e.clientX - dragState.startX) / zoom.value
  const dy = (e.clientY - dragState.startY) / zoom.value
  const w = dragState.widget

  if (dragState.mode === 'move') {
    w.x = Math.max(0, Math.round((dragState.origX + dx) / 10) * 10)
    w.y = Math.max(0, Math.round((dragState.origY + dy) / 10) * 10)
  } else {
    const dir = dragState.dir
    if (dir.includes('e')) w.w = Math.max(80, Math.round((dragState.origW + dx) / 10) * 10)
    if (dir.includes('s')) w.h = Math.max(60, Math.round((dragState.origH + dy) / 10) * 10)
    if (dir.includes('w')) {
      const newW = Math.max(80, dragState.origW - dx)
      w.x = dragState.origX + dragState.origW - newW
      w.w = newW
    }
    if (dir.includes('n')) {
      const newH = Math.max(60, dragState.origH - dy)
      w.y = dragState.origY + dragState.origH - newH
      w.h = newH
    }
  }
}

const onMouseUp = () => {
  dragState = null
  document.removeEventListener('mousemove', onMouseMove)
  document.removeEventListener('mouseup', onMouseUp)
}

onUnmounted(() => {
  document.removeEventListener('mousemove', onMouseMove)
  document.removeEventListener('mouseup', onMouseUp)
})

// 组件操作
const removeWidget = (id: string) => {
  widgets.value = widgets.value.filter(w => w.id !== id)
  if (selectedWidget.value?.id === id) selectedWidget.value = null
}

const duplicateWidget = (widget: any) => {
  widgets.value.push({ ...widget, id: `w-${Date.now()}`, x: widget.x + 20, y: widget.y + 20 })
}

const bringToFront = (widget: any) => {
  widget.z = Math.max(...widgets.value.map(w => w.z)) + 1
}

const clearCanvas = () => {
  widgets.value = []
  selectedWidget.value = null
}

// 快速模板
const templates = [
  { name: '销售大屏', icon: 'TrendCharts', color: 'linear-gradient(135deg,#667eea,#764ba2)' },
  { name: '库存看板', icon: 'Box', color: 'linear-gradient(135deg,#4facfe,#00f2fe)' },
  { name: '物流追踪', icon: 'Location', color: 'linear-gradient(135deg,#43e97b,#38f9d7)' },
  { name: '财务报表', icon: 'Money', color: 'linear-gradient(135deg,#fa8231,#f7b733)' }
]

const applyTemplate = (tpl: any) => {
  clearCanvas()
  boardName.value = tpl.name
  const presets = [
    { type: 'kpi-card', title: '今日销售额', x: 20, y: 20 },
    { type: 'kpi-card', title: '订单数量', x: 240, y: 20 },
    { type: 'kpi-card', title: '客户总数', x: 460, y: 20 },
    { type: 'kpi-card', title: '完成率', x: 680, y: 20 },
    { type: 'bar-chart', title: '月度趋势', x: 20, y: 160 },
    { type: 'pie-chart', title: '分类占比', x: 440, y: 160 },
    { type: 'rank-list', title: '销售排行', x: 760, y: 160 },
    { type: 'data-table', title: '明细数据', x: 20, y: 460 },
    { type: 'alert-list', title: '预警信息', x: 600, y: 460 }
  ]
  presets.forEach(p => {
    const comp = componentGroups.flatMap(g => g.items).find(i => i.type === p.type)
    if (comp) addWidget({ ...comp, name: p.title }, p.x, p.y)
  })
  ElMessage.success(`已应用模板：${tpl.name}`)
}

const saveBoard = () => {
  ElMessage.success(`看板"${boardName.value}"已保存（共 ${widgets.value.length} 个组件）`)
}

// ─── File data import handler ─────────────────────────────────────────────────
const onFileDataImport = (widgetConfig: any) => {
  const [w, h] = defaultSizes[widgetConfig.type] || [400, 280]
  // Place near center of visible canvas
  const x = 40 + (widgets.value.length % 3) * (w + 20)
  const y = 40 + Math.floor(widgets.value.length / 3) * (h + 20)
  widgets.value.push({
    id: `w-${Date.now()}`,
    type: widgetConfig.type,
    title: widgetConfig.title,
    x, y, w, h,
    z: widgets.value.length + 1,
    bgColor: '#ffffff',
    gradient: '',
    borderRadius: 12,
    value: '',
    subtitle: `来自 ${widgetConfig.importedData.fileName}`,
    icon: '',
    color: widgetConfig.color,
    importedData: widgetConfig.importedData
  })
  selectedWidget.value = widgets.value[widgets.value.length - 1]
}

const exportLayout = () => {
  const data = JSON.stringify({ name: boardName.value, widgets: widgets.value }, null, 2)
  const blob = new Blob([data], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${boardName.value}.json`
  a.click()
  URL.revokeObjectURL(url)
}

const importLayout = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.json'
  input.onchange = (e: any) => {
    const file = e.target.files[0]
    if (!file) return
    const reader = new FileReader()
    reader.onload = (ev) => {
      try {
        const data = JSON.parse(ev.target?.result as string)
        boardName.value = data.name || boardName.value
        widgets.value = data.widgets || []
        ElMessage.success('导入成功')
      } catch {
        ElMessage.error('JSON 格式错误')
      }
    }
    reader.readAsText(file)
  }
  input.click()
}
</script>

<style scoped>
.editor-page {
  height: calc(100vh - 60px);
  display: flex;
  flex-direction: column;
  background: #f8f9ff;
  margin: -20px;
  overflow: hidden;
}

/* 顶部工具栏 */
.editor-toolbar {
  height: 52px;
  background: #fff;
  border-bottom: 1px solid #e8eaf0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  gap: 12px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.toolbar-left, .toolbar-center, .toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}
.toolbar-center { flex: 1; justify-content: center; }
.logo-icon { font-size: 20px; color: #667eea; }
.toolbar-title { font-size: 15px; font-weight: 600; color: #1a1a2e; }

/* 编辑器主体 */
.editor-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* 左侧组件面板 */
.component-panel {
  width: 200px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid #e8eaf0;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}
.panel-header {
  padding: 12px 16px 8px;
  font-size: 12px;
  font-weight: 600;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
  position: sticky;
  top: 0;
  z-index: 1;
}
.panel-search {
  padding: 8px 12px;
  background: #fafafa;
}
.component-group { padding: 8px 12px; }
.group-label {
  font-size: 11px;
  color: #bbb;
  font-weight: 600;
  margin-bottom: 6px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}
.component-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
}
.comp-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 8px 4px;
  border-radius: 8px;
  cursor: grab;
  transition: all 0.2s;
  border: 1px solid transparent;
}
.comp-item:hover {
  background: #f0f5ff;
  border-color: #c3d4fd;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102,126,234,0.15);
}
.comp-item:active { cursor: grabbing; }
.comp-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #fff;
}
.comp-name { font-size: 11px; color: #555; text-align: center; line-height: 1.2; }

/* 画布区 */
.canvas-wrap {
  flex: 1;
  overflow: auto;
  position: relative;
  background: #eef0f8;
}
.canvas {
  position: relative;
  min-width: 1600px;
  min-height: 900px;
  transform-origin: top left;
  margin: 20px;
  background: inherit;
}
.canvas-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #bbb;
  pointer-events: none;
}
.ph-icon { font-size: 64px; margin-bottom: 12px; opacity: 0.3; }
.ph-sub { font-size: 13px; margin-top: 4px; }

/* 组件项 */
.widget-item {
  position: absolute;
  cursor: move;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  transition: box-shadow 0.2s;
  user-select: none;
}
.widget-item:hover:not(.preview-mode) {
  box-shadow: 0 4px 20px rgba(0,0,0,0.15);
}
.widget-item.selected {
  outline: 2px solid #667eea;
  outline-offset: 2px;
  box-shadow: 0 0 0 4px rgba(102,126,234,0.2), 0 4px 20px rgba(0,0,0,0.15);
}
.widget-item.preview-mode { cursor: default; }

/* 调整大小把手 */
.resize-handle {
  position: absolute;
  width: 8px;
  height: 8px;
  background: #667eea;
  border: 2px solid #fff;
  border-radius: 50%;
  z-index: 10;
}
.resize-handle.n  { top: -4px; left: 50%; transform: translateX(-50%); cursor: n-resize; }
.resize-handle.s  { bottom: -4px; left: 50%; transform: translateX(-50%); cursor: s-resize; }
.resize-handle.e  { right: -4px; top: 50%; transform: translateY(-50%); cursor: e-resize; }
.resize-handle.w  { left: -4px; top: 50%; transform: translateY(-50%); cursor: w-resize; }
.resize-handle.ne { top: -4px; right: -4px; cursor: ne-resize; }
.resize-handle.nw { top: -4px; left: -4px; cursor: nw-resize; }
.resize-handle.se { bottom: -4px; right: -4px; cursor: se-resize; }
.resize-handle.sw { bottom: -4px; left: -4px; cursor: sw-resize; }

/* 组件工具栏 */
.widget-toolbar {
  position: absolute;
  top: -30px;
  right: 0;
  background: #1a1a2e;
  border-radius: 6px;
  padding: 4px 8px;
  display: flex;
  gap: 8px;
  z-index: 20;
}
.widget-toolbar .el-icon {
  cursor: pointer;
  color: #aaa;
  font-size: 14px;
  transition: color 0.2s;
}
.widget-toolbar .el-icon:hover { color: #fff; }
.widget-toolbar .del-icon:hover { color: #ff4d4f; }

/* 右侧属性面板 */
.property-panel {
  width: 220px;
  flex-shrink: 0;
  background: #fff;
  border-left: 1px solid #e8eaf0;
  overflow-y: auto;
}
.prop-form { padding: 0 16px 16px; }
:deep(.prop-form .el-form-item) { margin-bottom: 12px; }
:deep(.prop-form .el-form-item__label) {
  font-size: 12px;
  color: #888;
  padding-bottom: 4px;
  line-height: 1.4;
}

/* 快速模板 */
.template-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 0 16px 16px;
}
.tpl-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  width: calc(50% - 4px);
  padding: 8px 4px;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
  transition: all 0.2s;
}
.tpl-item:hover { border-color: #667eea; box-shadow: 0 2px 8px rgba(102,126,234,0.2); }
.tpl-preview {
  width: 40px; height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #fff;
}
.tpl-item span { font-size: 11px; color: #555; text-align: center; }

/* 状态栏 */
.status-bar {
  height: 28px;
  background: #fff;
  border-top: 1px solid #e8eaf0;
  display: flex;
  align-items: center;
  padding: 0 16px;
  gap: 12px;
  font-size: 12px;
  color: #999;
  flex-shrink: 0;
}
.status-right { margin-left: auto; }
</style>
