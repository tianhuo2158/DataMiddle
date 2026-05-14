<template>
  <el-dialog
    v-model="visible"
    title="导入文件数据"
    width="800px"
    :close-on-click-modal="false"
    class="data-import-dialog"
    @close="reset"
  >
    <!-- Step 1: Upload -->
    <div v-if="step === 1" class="step-upload">
      <div
        class="drop-zone"
        :class="{ 'drag-over': isDragging, 'has-file': !!dataset }"
        @dragover.prevent="isDragging = true"
        @dragleave="isDragging = false"
        @drop.prevent="onFileDrop"
        @click="triggerUpload"
      >
        <template v-if="!dataset && !loading">
          <div class="dz-icon">
            <el-icon><Upload /></el-icon>
          </div>
          <p class="dz-title">拖拽文件到此处，或点击选择文件</p>
          <div class="dz-formats">
            <el-tag v-for="fmt in supportedFormats" :key="fmt.ext" size="small" :type="fmt.type" class="fmt-tag">
              .{{ fmt.ext }}
            </el-tag>
          </div>
          <p class="dz-hint">支持 XLS、XLSX、CSV、JSON、TXT、MD、PDF，最大 10MB</p>
        </template>
        <template v-else-if="loading">
          <el-icon class="loading-icon"><Loading /></el-icon>
          <p>正在解析文件...</p>
        </template>
        <template v-else-if="dataset">
          <div class="file-info">
            <div class="file-icon-wrap" :class="`ext-${dataset.fileType}`">
              <span class="file-ext">{{ dataset.fileType.toUpperCase() }}</span>
            </div>
            <div class="file-meta">
              <p class="file-name">{{ dataset.fileName }}</p>
              <p class="file-stat">
                {{ dataset.headers.length }} 列 · {{ dataset.rows.length }} 行数据
                <el-tag size="small" type="success" style="margin-left:8px">解析成功</el-tag>
              </p>
            </div>
            <el-button link type="danger" @click.stop="reset">重新选择</el-button>
          </div>
        </template>
      </div>

      <input ref="fileInputRef" type="file" style="display:none" :accept="acceptList" @change="onFileChange" />

      <!-- Preview Table -->
      <div v-if="dataset && dataset.rows.length > 0" class="preview-section">
        <div class="preview-header">
          <span class="preview-title">数据预览（前 {{ Math.min(dataset.rows.length, 8) }} 行）</span>
          <div class="col-config">
            <span class="col-hint">标签列：</span>
            <el-select v-model="labelColIdx" size="small" style="width:110px">
              <el-option v-for="(h, i) in dataset.headers" :key="i" :label="h || `列${i+1}`" :value="i" />
            </el-select>
            <span class="col-hint" style="margin-left:8px">数值列：</span>
            <el-select v-model="valueColIdx" size="small" style="width:110px">
              <el-option v-for="(h, i) in dataset.headers" :key="i" :label="h || `列${i+1}`" :value="i" />
            </el-select>
          </div>
        </div>

        <div class="table-scroll">
          <table class="preview-table">
            <thead>
              <tr>
                <th v-for="(h, i) in dataset.headers" :key="i"
                  :class="{ 'col-label': i === labelColIdx, 'col-value': i === valueColIdx }">
                  {{ h || `列${i+1}` }}
                  <span v-if="i === labelColIdx" class="col-badge label-badge">标签</span>
                  <span v-if="i === valueColIdx" class="col-badge value-badge">数值</span>
                </th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, ri) in dataset.rows.slice(0, 8)" :key="ri">
                <td v-for="(cell, ci) in row" :key="ci"
                  :class="{ 'col-label': ci === labelColIdx, 'col-value': ci === valueColIdx }">
                  {{ cell }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Step 2: Chart config -->
    <div v-if="step === 2 && dataset" class="step-config">
      <div class="config-body">
        <!-- Left: chart type selector -->
        <div class="chart-type-panel">
          <p class="ct-label">选择图表类型</p>
          <div class="chart-type-grid">
            <div
              v-for="ct in chartTypes"
              :key="ct.type"
              class="ct-item"
              :class="{ active: selectedChartType === ct.type }"
              @click="selectedChartType = ct.type"
            >
              <div class="ct-icon" :style="`background:${ct.color}`">
                <el-icon><component :is="ct.icon" /></el-icon>
              </div>
              <span class="ct-name">{{ ct.name }}</span>
              <el-tag v-if="dataset.suggestedChart === ct.type" size="small" type="warning" class="recommended-tag">推荐</el-tag>
            </div>
          </div>
        </div>

        <!-- Right: preview + settings -->
        <div class="chart-preview-panel">
          <p class="ct-label">图表预览</p>
          <div class="mini-preview">
            <!-- Bar preview -->
            <template v-if="selectedChartType === 'bar-chart'">
              <div class="mp-bar-area">
                <div v-for="(item, i) in previewSeries.slice(0, 8)" :key="i" class="mp-bar-col">
                  <div class="mp-bar-wrap">
                    <div class="mp-bar-fill" :style="`height:${item.pct}%;background:${chartColor}`"></div>
                  </div>
                  <span class="mp-label">{{ item.label }}</span>
                </div>
              </div>
            </template>

            <!-- Line preview -->
            <template v-else-if="selectedChartType === 'line-chart'">
              <svg width="100%" height="120" viewBox="0 0 320 120" preserveAspectRatio="none">
                <defs>
                  <linearGradient id="pvGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" :stop-color="chartColor" stop-opacity="0.4"/>
                    <stop offset="100%" :stop-color="chartColor" stop-opacity="0"/>
                  </linearGradient>
                </defs>
                <path :d="lineAreaPath" fill="url(#pvGrad)" />
                <path :d="lineMainPath" :stroke="chartColor" stroke-width="2" fill="none" stroke-linecap="round"/>
                <circle v-for="(pt, i) in linePointsSvg" :key="i" :cx="pt.x" :cy="pt.y" r="3" :fill="chartColor"/>
              </svg>
              <div class="mp-labels">
                <span v-for="(item, i) in previewSeries.slice(0, 6)" :key="i">{{ item.label }}</span>
              </div>
            </template>

            <!-- Pie preview -->
            <template v-else-if="selectedChartType === 'pie-chart'">
              <div class="mp-pie-area">
                <svg width="110" height="110" viewBox="0 0 110 110">
                  <circle v-for="(seg, i) in pieSvgSegments" :key="i"
                    cx="55" cy="55" r="40"
                    fill="transparent"
                    :stroke="pieColors[i % pieColors.length]"
                    stroke-width="25"
                    :stroke-dasharray="`${seg.dashLen} ${251 - seg.dashLen}`"
                    :stroke-dashoffset="-seg.offset"
                    transform="rotate(-90 55 55)"
                  />
                  <text x="55" y="58" text-anchor="middle" font-size="11" fill="#555">占比</text>
                </svg>
                <div class="mp-pie-legend">
                  <div v-for="(item, i) in previewSeries.slice(0, 6)" :key="i" class="mp-leg-item">
                    <span class="mp-dot" :style="`background:${pieColors[i % pieColors.length]}`"></span>
                    {{ item.label }}
                  </div>
                </div>
              </div>
            </template>

            <!-- Table preview -->
            <template v-else>
              <table class="mp-table">
                <thead>
                  <tr><th v-for="h in dataset.headers.slice(0,4)" :key="h">{{ h }}</th></tr>
                </thead>
                <tbody>
                  <tr v-for="(row, i) in dataset.rows.slice(0,4)" :key="i">
                    <td v-for="(cell, ci) in row.slice(0,4)" :key="ci">{{ cell }}</td>
                  </tr>
                </tbody>
              </table>
            </template>
          </div>

          <!-- Widget settings -->
          <div class="widget-settings">
            <el-form label-position="top" size="small">
              <el-form-item label="组件标题">
                <el-input v-model="widgetTitle" :placeholder="dataset.fileName" />
              </el-form-item>
              <el-form-item label="主题色">
                <div class="color-presets">
                  <div v-for="c in colorPresets" :key="c" class="color-dot"
                    :class="{ active: chartColor === c }"
                    :style="`background:${c}`"
                    @click="chartColor = c"
                  ></div>
                  <el-color-picker v-model="chartColor" size="small" />
                </div>
              </el-form-item>
              <el-form-item label="行数限制">
                <el-slider v-model="maxRows" :min="5" :max="Math.min(dataset.rows.length, 100)" :step="5" show-input />
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <div class="footer-info" v-if="dataset">
          <el-icon><InfoFilled /></el-icon>
          {{ dataset.rows.length }} 行数据 · {{ dataset.fileType.toUpperCase() }} 格式
        </div>
        <div style="flex:1"></div>
        <el-button @click="visible = false">取消</el-button>
        <el-button v-if="step === 1 && dataset" type="primary" @click="step = 2">
          下一步：选择图表
        </el-button>
        <el-button v-if="step === 2" @click="step = 1">上一步</el-button>
        <el-button v-if="step === 2" type="success" :icon="Check" @click="confirmImport">
          添加到看板
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, Loading, Check, InfoFilled } from '@element-plus/icons-vue'
import { parseFile, datasetToBarSeries, datasetToPieSeries, type ParsedDataset } from './fileParser'

const props = defineProps<{ modelValue: boolean }>()
const emit = defineEmits<{
  'update:modelValue': [val: boolean]
  'import': [widgetConfig: any]
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v)
})

const step = ref(1)
const loading = ref(false)
const isDragging = ref(false)
const dataset = ref<ParsedDataset | null>(null)
const fileInputRef = ref<HTMLInputElement>()
const labelColIdx = ref(0)
const valueColIdx = ref(1)
const selectedChartType = ref<string>('bar-chart')
const widgetTitle = ref('')
const chartColor = ref('#667eea')
const maxRows = ref(20)

const supportedFormats = [
  { ext: 'xlsx', type: '' }, { ext: 'xls', type: '' },
  { ext: 'csv', type: 'success' }, { ext: 'json', type: 'warning' },
  { ext: 'txt', type: 'info' }, { ext: 'md', type: 'info' },
  { ext: 'pdf', type: 'danger' }
]

const acceptList = '.xls,.xlsx,.csv,.json,.txt,.md,.pdf'

const chartTypes = [
  { type: 'bar-chart', name: '柱状图', icon: 'Histogram', color: '#667eea' },
  { type: 'line-chart', name: '折线图', icon: 'TrendCharts', color: '#f093fb' },
  { type: 'pie-chart', name: '饼图', icon: 'PieChart', color: '#4facfe' },
  { type: 'data-table', name: '数据表格', icon: 'Grid', color: '#764ba2' }
]

const pieColors = ['#667eea', '#f093fb', '#4facfe', '#43e97b', '#fa8231', '#f5576c', '#00f2fe', '#38f9d7']

const colorPresets = ['#667eea', '#f093fb', '#4facfe', '#43e97b', '#fa8231', '#f5576c', '#1a1a2e', '#52c41a']

// Computed preview series
const previewSeries = computed(() => {
  if (!dataset.value) return []
  const { labels, values } = datasetToBarSeries(
    { ...dataset.value, rows: dataset.value.rows.slice(0, maxRows.value) },
    labelColIdx.value,
    valueColIdx.value
  )
  const max = Math.max(...values, 1)
  return labels.map((label, i) => ({
    label: String(label).slice(0, 8),
    value: values[i],
    pct: Math.round((values[i] / max) * 100)
  }))
})

const linePointsSvg = computed(() => {
  const pts = previewSeries.value.slice(0, 6)
  if (pts.length === 0) return []
  const maxV = Math.max(...pts.map(p => p.value), 1)
  return pts.map((p, i) => ({
    x: 20 + i * (280 / Math.max(pts.length - 1, 1)),
    y: 110 - (p.value / maxV) * 90
  }))
})
const lineMainPath = computed(() =>
  linePointsSvg.value.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ')
)
const lineAreaPath = computed(() => {
  const pts = linePointsSvg.value
  if (pts.length === 0) return ''
  return pts.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ') +
    ` L ${pts[pts.length - 1].x} 120 L ${pts[0].x} 120 Z`
})

const pieSvgSegments = computed(() => {
  const series = previewSeries.value.slice(0, 6)
  const total = series.reduce((s, p) => s + p.value, 0) || 1
  const circumference = 251.2
  let offset = 0
  return series.map(p => {
    const dashLen = (p.value / total) * circumference
    const seg = { dashLen, offset }
    offset += dashLen
    return seg
  })
})

// Auto-suggest chart type when dataset loaded
watch(dataset, (ds) => {
  if (ds) {
    selectedChartType.value = ds.suggestedChart
    widgetTitle.value = ds.fileName.replace(/\.[^.]+$/, '')
    // Auto detect label/value columns
    labelColIdx.value = 0
    valueColIdx.value = ds.numericCols.length > 0 ? ds.numericCols[0] : Math.min(1, ds.headers.length - 1)
    maxRows.value = Math.min(ds.rows.length, 20)
  }
})

const triggerUpload = () => fileInputRef.value?.click()

const processFile = async (file: File) => {
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小超过 10MB 限制')
    return
  }
  loading.value = true
  dataset.value = null
  try {
    dataset.value = await parseFile(file)
    if (dataset.value.rows.length === 0) {
      ElMessage.warning('未检测到有效数据，请检查文件内容')
    } else {
      ElMessage.success(`解析成功：${dataset.value.rows.length} 行数据`)
    }
  } catch (e) {
    ElMessage.error('文件解析失败：' + e)
  } finally {
    loading.value = false
  }
}

const onFileChange = (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (file) processFile(file)
}

const onFileDrop = (e: DragEvent) => {
  isDragging.value = false
  const file = e.dataTransfer?.files?.[0]
  if (file) processFile(file)
}

const confirmImport = () => {
  if (!dataset.value) return
  const rows = dataset.value.rows.slice(0, maxRows.value)
  const ds: ParsedDataset = { ...dataset.value, rows }

  // Build serializable chart data
  const { labels, values } = datasetToBarSeries(ds, labelColIdx.value, valueColIdx.value)

  const widgetConfig = {
    type: selectedChartType.value,
    title: widgetTitle.value || dataset.value.fileName,
    color: chartColor.value,
    // Embedded dataset for WidgetRenderer
    importedData: {
      headers: ds.headers,
      rows,
      labels,
      values,
      labelCol: labelColIdx.value,
      valueCol: valueColIdx.value,
      pieSeries: datasetToPieSeries(ds, labelColIdx.value, valueColIdx.value),
      fileName: ds.fileName
    }
  }

  emit('import', widgetConfig)
  visible.value = false
  ElMessage.success(`已添加"${widgetConfig.title}"到看板`)
}

const reset = () => {
  dataset.value = null
  step.value = 1
  loading.value = false
  if (fileInputRef.value) fileInputRef.value.value = ''
}
</script>

<style scoped>
.data-import-dialog :deep(.el-dialog__body) { padding: 16px 24px; }

/* Upload Zone */
.drop-zone {
  border: 2px dashed #d0d5e8;
  border-radius: 12px;
  padding: 32px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.25s;
  background: #fafbff;
  min-height: 160px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.drop-zone:hover, .drop-zone.drag-over {
  border-color: #667eea;
  background: #f0f4ff;
}
.drop-zone.has-file { border-color: #52c41a; background: #f6ffed; }

.dz-icon { font-size: 40px; color: #aab0d0; }
.dz-title { font-size: 15px; color: #555; font-weight: 500; margin: 0; }
.dz-formats { display: flex; flex-wrap: wrap; gap: 6px; justify-content: center; }
.fmt-tag { font-size: 11px; }
.dz-hint { font-size: 12px; color: #aaa; margin: 0; }

.loading-icon { font-size: 36px; color: #667eea; animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

.file-info { display: flex; align-items: center; gap: 14px; width: 100%; }
.file-icon-wrap { width: 52px; height: 52px; border-radius: 10px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.file-icon-wrap.ext-xlsx, .file-icon-wrap.ext-xls { background: linear-gradient(135deg,#1e7e34,#28a745); }
.file-icon-wrap.ext-csv { background: linear-gradient(135deg,#0d6efd,#6610f2); }
.file-icon-wrap.ext-json { background: linear-gradient(135deg,#fd7e14,#ffc107); }
.file-icon-wrap.ext-pdf { background: linear-gradient(135deg,#dc3545,#ff6b6b); }
.file-icon-wrap.ext-md, .file-icon-wrap.ext-txt { background: linear-gradient(135deg,#6c757d,#adb5bd); }
.file-ext { color: #fff; font-size: 11px; font-weight: 700; letter-spacing: 0.5px; }
.file-meta { flex: 1; text-align: left; }
.file-name { font-size: 14px; font-weight: 600; color: #333; margin: 0 0 4px; }
.file-stat { font-size: 12px; color: #888; margin: 0; }

/* Preview Table */
.preview-section { margin-top: 16px; }
.preview-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.preview-title { font-size: 13px; font-weight: 600; color: #555; }
.col-config { display: flex; align-items: center; gap: 4px; }
.col-hint { font-size: 12px; color: #888; }

.table-scroll { overflow-x: auto; max-height: 200px; overflow-y: auto; border-radius: 8px; border: 1px solid #eee; }
.preview-table { width: 100%; border-collapse: collapse; font-size: 12px; }
.preview-table th { background: #f8f9ff; padding: 6px 10px; color: #666; font-weight: 600; position: sticky; top: 0; white-space: nowrap; border-bottom: 1px solid #eee; }
.preview-table td { padding: 5px 10px; color: #555; border-bottom: 1px solid #f5f5f5; white-space: nowrap; max-width: 120px; overflow: hidden; text-overflow: ellipsis; }
.col-label { background: #fffbe6 !important; }
.col-value { background: #f0f5ff !important; }
.col-badge { margin-left: 4px; font-size: 9px; padding: 1px 4px; border-radius: 3px; }
.label-badge { background: #fffbe6; color: #d48806; }
.value-badge { background: #e6f4ff; color: #0958d9; }

/* Step 2 */
.config-body { display: flex; gap: 20px; }

.chart-type-panel { width: 200px; flex-shrink: 0; }
.ct-label { font-size: 12px; font-weight: 600; color: #888; text-transform: uppercase; margin: 0 0 10px; letter-spacing: 0.5px; }
.chart-type-grid { display: grid; gap: 8px; }
.ct-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  border: 2px solid transparent;
  cursor: pointer;
  transition: all 0.2s;
  background: #fafafa;
  position: relative;
}
.ct-item:hover { border-color: #c3d4fd; background: #f0f5ff; }
.ct-item.active { border-color: #667eea; background: #f0f4ff; }
.ct-icon { width: 32px; height: 32px; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 15px; flex-shrink: 0; }
.ct-name { font-size: 13px; color: #333; font-weight: 500; }
.recommended-tag { position: absolute; right: 8px; font-size: 9px; }

.chart-preview-panel { flex: 1; min-width: 0; }
.mini-preview {
  border: 1px solid #eee;
  border-radius: 10px;
  padding: 12px;
  background: #fff;
  min-height: 160px;
  display: flex;
  flex-direction: column;
  margin-bottom: 12px;
}

/* Bar preview */
.mp-bar-area { flex: 1; display: flex; align-items: flex-end; gap: 4px; }
.mp-bar-col { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 3px; height: 100px; }
.mp-bar-wrap { flex: 1; width: 100%; display: flex; align-items: flex-end; }
.mp-bar-fill { width: 100%; border-radius: 3px 3px 0 0; min-height: 4px; transition: height 0.5s; }
.mp-label { font-size: 9px; color: #aaa; overflow: hidden; max-width: 100%; text-overflow: ellipsis; white-space: nowrap; }

/* Line preview */
.mp-labels { display: flex; justify-content: space-between; padding: 0 4px; }
.mp-labels span { font-size: 9px; color: #aaa; }

/* Pie preview */
.mp-pie-area { display: flex; align-items: center; gap: 12px; }
.mp-pie-legend { display: flex; flex-direction: column; gap: 4px; }
.mp-leg-item { display: flex; align-items: center; gap: 5px; font-size: 11px; color: #555; }
.mp-dot { width: 7px; height: 7px; border-radius: 50%; flex-shrink: 0; }

/* Table preview */
.mp-table { width: 100%; border-collapse: collapse; font-size: 11px; }
.mp-table th { background: #f8f9ff; padding: 4px 6px; color: #888; font-weight: 600; border-bottom: 1px solid #eee; }
.mp-table td { padding: 4px 6px; color: #555; border-bottom: 1px solid #f5f5f5; }

/* Color presets */
.color-presets { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; }
.color-dot { width: 20px; height: 20px; border-radius: 50%; cursor: pointer; border: 2px solid transparent; transition: transform 0.2s; }
.color-dot:hover { transform: scale(1.2); }
.color-dot.active { border-color: #333; transform: scale(1.15); }

/* Widget settings */
.widget-settings { background: #fafafa; border-radius: 8px; padding: 12px; }

/* Footer */
.dialog-footer { display: flex; align-items: center; width: 100%; }
.footer-info { display: flex; align-items: center; gap: 5px; font-size: 12px; color: #888; }
</style>
