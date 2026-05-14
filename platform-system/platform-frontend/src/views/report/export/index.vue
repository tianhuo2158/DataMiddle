<template>
  <div class="report-export-container">
    <!-- 顶部标题栏 -->
    <div class="page-header">
      <div class="header-left">
        <h2><el-icon><Download /></el-icon> 数据导出 & 报表中心</h2>
        <p>支持多格式导出、自定义报表、定时任务</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="showScheduleDialog = true">
          <el-icon><AlarmClock /></el-icon> 定时报表
        </el-button>
        <el-button @click="showHistoryDialog = true">
          <el-icon><Clock /></el-icon> 导出历史
        </el-button>
      </div>
    </div>

    <!-- 模块卡片区 -->
    <el-row :gutter="16" class="module-row">
      <el-col :span="6" v-for="mod in reportModules" :key="mod.id">
        <div
          :class="['module-card', { active: activeModule === mod.id }]"
          @click="selectModule(mod.id)"
        >
          <div class="module-icon" :style="{ background: mod.color }">
            <el-icon :size="24"><component :is="mod.icon" /></el-icon>
          </div>
          <div class="module-info">
            <span class="module-name">{{ mod.name }}</span>
            <span class="module-desc">{{ mod.desc }}</span>
          </div>
          <el-badge v-if="activeModule === mod.id" value="已选" type="primary" class="module-badge" />
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <!-- 左侧：导出配置 -->
      <el-col :span="16">
        <el-card shadow="never" class="config-card">
          <template #header>
            <div class="card-header">
              <el-icon><Filter /></el-icon>
              <span>导出配置</span>
              <el-tag type="success" size="small">{{ currentModuleName }}</el-tag>
            </div>
          </template>

          <el-form :model="exportConfig" label-width="100px" class="export-form">
            <!-- 时间范围 -->
            <el-form-item label="时间范围">
              <div class="date-shortcuts">
                <el-button
                  v-for="shortcut in dateShortcuts"
                  :key="shortcut.label"
                  :type="selectedShortcut === shortcut.label ? 'primary' : 'default'"
                  size="small"
                  @click="applyShortcut(shortcut)"
                >{{ shortcut.label }}</el-button>
              </div>
              <el-date-picker
                v-model="exportConfig.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width:100%;margin-top:8px"
              />
            </el-form-item>

            <!-- 导出格式 -->
            <el-form-item label="导出格式">
              <div class="format-cards">
                <div
                  v-for="fmt in exportFormats"
                  :key="fmt.value"
                  :class="['format-card', { selected: exportConfig.format === fmt.value }]"
                  @click="exportConfig.format = fmt.value"
                >
                  <div class="format-icon" :style="{ color: fmt.color }">
                    <el-icon :size="24"><component :is="fmt.icon" /></el-icon>
                  </div>
                  <span class="format-name">{{ fmt.label }}</span>
                  <span class="format-ext">{{ fmt.ext }}</span>
                </div>
              </div>
            </el-form-item>

            <!-- 字段选择 -->
            <el-form-item label="导出字段">
              <div class="field-selector">
                <div class="field-ops">
                  <el-button size="small" @click="selectAllFields">全选</el-button>
                  <el-button size="small" @click="clearAllFields">清空</el-button>
                  <el-button size="small" @click="defaultFields">默认字段</el-button>
                </div>
                <div class="field-list">
                  <el-checkbox
                    v-for="field in currentFields"
                    :key="field.key"
                    v-model="field.selected"
                    class="field-item"
                  >
                    {{ field.label }}
                    <el-tag v-if="field.required" size="small" type="danger" effect="plain">必选</el-tag>
                  </el-checkbox>
                </div>
              </div>
            </el-form-item>

            <!-- 筛选条件 -->
            <el-form-item label="筛选条件">
              <el-row :gutter="12">
                <el-col :span="8" v-if="activeModule === 'inventory'">
                  <el-select v-model="exportConfig.filters.status" placeholder="库存状态" clearable style="width:100%">
                    <el-option label="正常" value="normal" />
                    <el-option label="预警" value="warning" />
                    <el-option label="缺货" value="out" />
                  </el-select>
                </el-col>
                <el-col :span="8" v-if="activeModule === 'order'">
                  <el-select v-model="exportConfig.filters.orderStatus" placeholder="订单状态" clearable style="width:100%">
                    <el-option label="待处理" value="pending" />
                    <el-option label="已完成" value="done" />
                    <el-option label="已取消" value="cancelled" />
                  </el-select>
                </el-col>
                <el-col :span="8">
                  <el-input v-model="exportConfig.filters.keyword" placeholder="关键字搜索" clearable>
                    <template #prefix><el-icon><Search /></el-icon></template>
                  </el-input>
                </el-col>
                <el-col :span="8">
                  <el-select v-model="exportConfig.filters.dept" placeholder="按部门" clearable style="width:100%">
                    <el-option label="研发部" value="dev" />
                    <el-option label="运营部" value="ops" />
                    <el-option label="采购部" value="purchase" />
                  </el-select>
                </el-col>
              </el-row>
            </el-form-item>

            <!-- 高级选项 -->
            <el-form-item label="高级选项">
              <div class="advanced-opts">
                <el-checkbox v-model="exportConfig.advanced.includeChart">
                  <span>包含图表</span>
                  <el-tooltip content="在 Excel/PDF 中插入统计图表">
                    <el-icon style="margin-left:4px;color:#909399"><QuestionFilled /></el-icon>
                  </el-tooltip>
                </el-checkbox>
                <el-checkbox v-model="exportConfig.advanced.includeSummary">汇总行</el-checkbox>
                <el-checkbox v-model="exportConfig.advanced.encrypted">加密保护</el-checkbox>
                <el-checkbox v-model="exportConfig.advanced.compress">压缩打包 (.zip)</el-checkbox>
              </div>
            </el-form-item>

            <!-- 文件名 -->
            <el-form-item label="文件名">
              <el-input v-model="exportConfig.filename" placeholder="自定义文件名（留空自动生成）">
                <template #append>
                  <el-tooltip content="支持变量: {date}, {time}, {module}">
                    <el-icon><InfoFilled /></el-icon>
                  </el-tooltip>
                </template>
              </el-input>
            </el-form-item>

            <!-- 操作按钮 -->
            <el-form-item>
              <div class="export-actions">
                <el-button
                  type="primary"
                  size="large"
                  @click="handleExport"
                  :loading="exporting"
                  style="min-width:140px"
                >
                  <el-icon><Download /></el-icon>
                  {{ exporting ? '导出中...' : '立即导出' }}
                </el-button>
                <el-button size="large" @click="previewReport">
                  <el-icon><View /></el-icon> 预览报表
                </el-button>
                <el-button size="large" @click="resetConfig">
                  <el-icon><RefreshLeft /></el-icon> 重置
                </el-button>
              </div>
            </el-form-item>
          </el-form>

          <!-- 导出进度条 -->
          <div v-if="exporting" class="export-progress">
            <div class="progress-header">
              <span>正在导出：{{ progressText }}</span>
              <span>{{ progressPercent }}%</span>
            </div>
            <el-progress
              :percentage="progressPercent"
              :color="progressColors"
              :stroke-width="10"
              striped
              striped-flow
            />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：快速导出 + 最近记录 -->
      <el-col :span="8">
        <!-- 快速导出模板 -->
        <el-card shadow="never" class="quick-card">
          <template #header>
            <div class="card-header">
              <el-icon><Lightning /></el-icon>
              <span>快速导出模板</span>
            </div>
          </template>
          <div class="quick-list">
            <div
              v-for="tpl in quickTemplates"
              :key="tpl.id"
              class="quick-item"
              @click="applyTemplate(tpl)"
            >
              <div class="quick-icon" :style="{ background: tpl.color }">
                <el-icon><component :is="tpl.icon" /></el-icon>
              </div>
              <div class="quick-info">
                <span class="quick-name">{{ tpl.name }}</span>
                <span class="quick-meta">{{ tpl.format }} · {{ tpl.fields }}个字段</span>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>

        <!-- 最近导出记录 -->
        <el-card shadow="never" class="history-card" style="margin-top:16px">
          <template #header>
            <div class="card-header">
              <el-icon><Clock /></el-icon>
              <span>最近导出</span>
            </div>
          </template>
          <div class="history-list">
            <div v-for="record in recentExports" :key="record.id" class="history-item">
              <div class="history-icon" :class="record.format">
                <span>{{ record.format.toUpperCase() }}</span>
              </div>
              <div class="history-info">
                <span class="history-name">{{ record.name }}</span>
                <span class="history-meta">{{ record.size }} · {{ record.time }}</span>
              </div>
              <div class="history-actions">
                <el-button text size="small" type="primary" @click="downloadRecord(record)">
                  <el-icon><Download /></el-icon>
                </el-button>
                <el-button text size="small" type="danger" @click="deleteRecord(record.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 存储使用 -->
        <el-card shadow="never" style="margin-top:16px">
          <template #header>
            <div class="card-header">
              <el-icon><PieChart /></el-icon>
              <span>存储使用</span>
            </div>
          </template>
          <div class="storage-info">
            <el-progress
              type="dashboard"
              :percentage="storagePercent"
              :color="storageColors"
              :width="100"
            />
            <div class="storage-detail">
              <p>已使用 <strong>{{ storageUsed }}</strong> / {{ storageTotal }}</p>
              <p style="color:#909399;font-size:12px">导出文件保留 {{ exportConfig.advanced.compress ? '7' : '30' }} 天后自动清理</p>
              <el-button size="small" type="danger" plain @click="cleanStorage">
                <el-icon><Delete /></el-icon> 清理旧文件
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 报表预览弹窗 -->
    <el-dialog v-model="showPreview" :title="`${currentModuleName} 报表预览`" width="80%" top="5vh">
      <div class="preview-content">
        <div class="preview-toolbar">
          <el-tag>{{ exportConfig.format.toUpperCase() }} 格式预览</el-tag>
          <span style="color:#909399;font-size:12px;margin-left:12px">共 {{ previewData.total }} 条记录</span>
          <el-button type="primary" size="small" style="margin-left:auto" @click="handleExport">
            <el-icon><Download /></el-icon> 确认导出
          </el-button>
        </div>
        <el-table :data="previewData.rows" border stripe size="small" style="margin-top:12px" max-height="480">
          <el-table-column
            v-for="col in previewData.columns"
            :key="col.prop"
            :prop="col.prop"
            :label="col.label"
            :width="col.width"
            show-overflow-tooltip
          />
        </el-table>
      </div>
    </el-dialog>

    <!-- 定时报表弹窗 -->
    <el-dialog v-model="showScheduleDialog" title="定时报表设置" width="500px">
      <el-form :model="scheduleForm" label-width="90px">
        <el-form-item label="报表模块">
          <el-select v-model="scheduleForm.module" style="width:100%">
            <el-option v-for="mod in reportModules" :key="mod.id" :label="mod.name" :value="mod.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="执行频率">
          <el-radio-group v-model="scheduleForm.frequency">
            <el-radio label="daily">每日</el-radio>
            <el-radio label="weekly">每周</el-radio>
            <el-radio label="monthly">每月</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="执行时间">
          <el-time-picker v-model="scheduleForm.time" format="HH:mm" placeholder="选择时间" />
        </el-form-item>
        <el-form-item label="接收邮箱">
          <el-input v-model="scheduleForm.email" placeholder="多个邮箱用逗号分隔" />
        </el-form-item>
        <el-form-item label="导出格式">
          <el-radio-group v-model="scheduleForm.format">
            <el-radio label="xlsx">Excel</el-radio>
            <el-radio label="pdf">PDF</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showScheduleDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSchedule">
          <el-icon><Check /></el-icon> 保存定时任务
        </el-button>
      </template>
    </el-dialog>

    <!-- 导出历史弹窗 -->
    <el-dialog v-model="showHistoryDialog" title="导出历史记录" width="720px">
      <el-table :data="allExportHistory" border stripe>
        <el-table-column prop="name" label="文件名" show-overflow-tooltip />
        <el-table-column prop="module" label="模块" width="100" />
        <el-table-column prop="format" label="格式" width="80">
          <template #default="{ row }">
            <el-tag :type="formatTagType(row.format)" size="small">{{ row.format.toUpperCase() }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="size" label="大小" width="90" />
        <el-table-column prop="time" label="导出时间" width="160" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="downloadRecord(row)">
              <el-icon><Download /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElNotification } from 'element-plus'
import {
  Download, AlarmClock, Clock, Filter, Search, View, RefreshLeft,
  Delete, ArrowRight, Check, InfoFilled, QuestionFilled, PieChart,
  Lightning
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

// ===== 报表模块 =====
const reportModules = [
  { id: 'inventory', name: '库存报表', desc: '库存明细/变动/预警', icon: 'Box', color: 'linear-gradient(135deg,#667eea,#764ba2)' },
  { id: 'order', name: '订单报表', desc: '销售/采购订单明细', icon: 'ShoppingCart', color: 'linear-gradient(135deg,#f093fb,#f5576c)' },
  { id: 'finance', name: '财务报表', desc: '收支汇总/利润分析', icon: 'Money', color: 'linear-gradient(135deg,#4facfe,#00f2fe)' },
  { id: 'supplier', name: '供应商报表', desc: '供应商绩效/交货率', icon: 'Van', color: 'linear-gradient(135deg,#43e97b,#38f9d7)' },
  { id: 'logistics', name: '物流报表', desc: '运单/时效/费用分析', icon: 'Location', color: 'linear-gradient(135deg,#fa709a,#fee140)' },
  { id: 'customer', name: '客户报表', desc: '客户分析/消费画像', icon: 'User', color: 'linear-gradient(135deg,#a18cd1,#fbc2eb)' },
  { id: 'product', name: '商品报表', desc: '销量/库存/周转分析', icon: 'ShoppingBag', color: 'linear-gradient(135deg,#ffecd2,#fcb69f)' },
  { id: 'audit', name: '审计日志', desc: '操作日志/安全审计', icon: 'Document', color: 'linear-gradient(135deg,#a1c4fd,#c2e9fb)' }
]

const activeModule = ref('inventory')
const currentModuleName = computed(() =>
  reportModules.find(m => m.id === activeModule.value)?.name || '库存报表'
)

const selectModule = (id: string) => {
  activeModule.value = id
  loadFieldsForModule(id)
}

// ===== 字段定义 =====
const fieldsMap: Record<string, Array<{ key: string; label: string; selected: boolean; required?: boolean }>> = {
  inventory: [
    { key: 'productCode', label: '商品编号', selected: true, required: true },
    { key: 'productName', label: '商品名称', selected: true, required: true },
    { key: 'category', label: '商品分类', selected: true },
    { key: 'warehouse', label: '仓库', selected: true },
    { key: 'totalQty', label: '总库存', selected: true },
    { key: 'availableQty', label: '可用库存', selected: true },
    { key: 'lockedQty', label: '锁定库存', selected: false },
    { key: 'safetyStock', label: '安全库存', selected: false },
    { key: 'unitCost', label: '单位成本', selected: true },
    { key: 'totalValue', label: '库存总值', selected: true },
    { key: 'lastInDate', label: '最近入库', selected: false },
    { key: 'lastOutDate', label: '最近出库', selected: false }
  ],
  order: [
    { key: 'orderNo', label: '订单编号', selected: true, required: true },
    { key: 'orderDate', label: '下单时间', selected: true, required: true },
    { key: 'customerName', label: '客户名称', selected: true },
    { key: 'productName', label: '商品名称', selected: true },
    { key: 'quantity', label: '数量', selected: true },
    { key: 'unitPrice', label: '单价', selected: true },
    { key: 'totalAmount', label: '总金额', selected: true },
    { key: 'status', label: '状态', selected: true },
    { key: 'remark', label: '备注', selected: false }
  ],
  finance: [
    { key: 'date', label: '日期', selected: true, required: true },
    { key: 'revenue', label: '收入', selected: true },
    { key: 'cost', label: '成本', selected: true },
    { key: 'profit', label: '利润', selected: true },
    { key: 'profitRate', label: '利润率', selected: true },
    { key: 'category', label: '类别', selected: false }
  ]
}

const currentFields = ref(fieldsMap['inventory'])

const loadFieldsForModule = (id: string) => {
  currentFields.value = fieldsMap[id] || fieldsMap['inventory']
}

const selectAllFields = () => currentFields.value.forEach(f => (f.selected = true))
const clearAllFields = () => currentFields.value.forEach(f => { if (!f.required) f.selected = false })
const defaultFields = () => {
  currentFields.value.forEach(f => {
    f.selected = f.required || ['productCode', 'productName', 'totalQty', 'availableQty', 'totalValue',
      'orderNo', 'orderDate', 'totalAmount', 'status', 'date', 'revenue', 'profit'].includes(f.key)
  })
}

// ===== 导出配置 =====
const exportFormats = [
  { value: 'xlsx', label: 'Excel', ext: '.xlsx', icon: 'Grid', color: '#217346' },
  { value: 'csv', label: 'CSV', ext: '.csv', icon: 'Document', color: '#0078D4' },
  { value: 'pdf', label: 'PDF', ext: '.pdf', icon: 'Printer', color: '#E4251B' },
  { value: 'json', label: 'JSON', ext: '.json', icon: 'Files', color: '#F5A623' }
]

const dateShortcuts = [
  { label: '今天', days: 0 },
  { label: '近7天', days: 7 },
  { label: '近30天', days: 30 },
  { label: '本月', days: -1 },
  { label: '上月', days: -2 },
  { label: '本季度', days: -3 }
]

const selectedShortcut = ref('近7天')

const exportConfig = reactive({
  dateRange: [
    dayjs().subtract(7, 'day').toDate(),
    dayjs().toDate()
  ] as [Date, Date],
  format: 'xlsx',
  filters: {
    status: '',
    orderStatus: '',
    keyword: '',
    dept: ''
  },
  advanced: {
    includeChart: true,
    includeSummary: true,
    encrypted: false,
    compress: false
  },
  filename: ''
})

const applyShortcut = (shortcut: { label: string; days: number }) => {
  selectedShortcut.value = shortcut.label
  const now = dayjs()
  if (shortcut.days === 0) {
    exportConfig.dateRange = [now.toDate(), now.toDate()]
  } else if (shortcut.days > 0) {
    exportConfig.dateRange = [now.subtract(shortcut.days, 'day').toDate(), now.toDate()]
  } else if (shortcut.days === -1) {
    exportConfig.dateRange = [now.startOf('month').toDate(), now.toDate()]
  } else if (shortcut.days === -2) {
    const lastMonth = now.subtract(1, 'month')
    exportConfig.dateRange = [lastMonth.startOf('month').toDate(), lastMonth.endOf('month').toDate()]
  } else {
    const quarter = Math.floor(now.month() / 3)
    exportConfig.dateRange = [
      now.month(quarter * 3).startOf('month').toDate(),
      now.toDate()
    ]
  }
}

const resetConfig = () => {
  applyShortcut({ label: '近7天', days: 7 })
  exportConfig.format = 'xlsx'
  exportConfig.filters.status = ''
  exportConfig.filters.keyword = ''
  exportConfig.advanced.includeChart = true
  exportConfig.advanced.includeSummary = true
  exportConfig.advanced.encrypted = false
  exportConfig.advanced.compress = false
  exportConfig.filename = ''
  defaultFields()
}

// ===== 导出逻辑 =====
const exporting = ref(false)
const progressPercent = ref(0)
const progressText = ref('')
const progressColors = [
  { color: '#409EFF', percentage: 50 },
  { color: '#67C23A', percentage: 100 }
]

const handleExport = async () => {
  exporting.value = true
  progressPercent.value = 0

  const steps = [
    '连接数据源...',
    '查询数据...',
    '处理字段...',
    '生成文件...',
    '压缩打包...',
    '完成'
  ]

  for (let i = 0; i < steps.length; i++) {
    progressText.value = steps[i]
    progressPercent.value = Math.round(((i + 1) / steps.length) * 100)
    await sleep(300 + Math.random() * 200)
  }

  exporting.value = false

  const filename = exportConfig.filename ||
    `${currentModuleName.value}_${dayjs().format('YYYYMMDD_HHmmss')}.${exportConfig.format}`

  addToHistory(filename)

  ElNotification({
    title: '导出成功',
    message: `${filename} 已生成，大小约 ${Math.round(Math.random() * 500 + 100)} KB`,
    type: 'success',
    duration: 4000
  })

  showPreview.value = false
}

const sleep = (ms: number) => new Promise(resolve => setTimeout(resolve, ms))

// ===== 预览 =====
const showPreview = ref(false)
const previewData = reactive({
  total: 0,
  columns: [] as any[],
  rows: [] as any[]
})

const previewReport = () => {
  const cols = currentFields.value
    .filter(f => f.selected)
    .map(f => ({ prop: f.key, label: f.label, width: 120 }))

  const rows = Array.from({ length: 8 }, (_, i) => {
    const row: Record<string, any> = {}
    cols.forEach(c => {
      if (c.prop.includes('Code') || c.prop.includes('No')) row[c.prop] = `CODE-${1000 + i}`
      else if (c.prop.includes('Name')) row[c.prop] = `示例商品 ${i + 1}`
      else if (c.prop.includes('Qty') || c.prop.includes('quantity')) row[c.prop] = Math.round(Math.random() * 1000)
      else if (c.prop.includes('Value') || c.prop.includes('Amount') || c.prop.includes('Price')) row[c.prop] = `¥${(Math.random() * 10000).toFixed(2)}`
      else if (c.prop.includes('Date') || c.prop.includes('date')) row[c.prop] = dayjs().subtract(i, 'day').format('YYYY-MM-DD')
      else if (c.prop.includes('status') || c.prop.includes('Status')) row[c.prop] = ['正常', '预警', '缺货'][i % 3]
      else row[c.prop] = `数据 ${i + 1}`
    })
    return row
  })

  previewData.total = 1248
  previewData.columns = cols
  previewData.rows = rows
  showPreview.value = true
}

// ===== 快速模板 =====
const quickTemplates = [
  { id: 1, name: '每日库存快报', format: 'Excel', fields: 6, icon: 'Box', color: 'linear-gradient(135deg,#667eea,#764ba2)' },
  { id: 2, name: '月度销售汇总', format: 'PDF', fields: 8, icon: 'TrendCharts', color: 'linear-gradient(135deg,#f093fb,#f5576c)' },
  { id: 3, name: '供应商评估报告', format: 'Excel', fields: 12, icon: 'Van', color: 'linear-gradient(135deg,#4facfe,#00f2fe)' },
  { id: 4, name: '财务利润报表', format: 'PDF', fields: 9, icon: 'Money', color: 'linear-gradient(135deg,#43e97b,#38f9d7)' },
  { id: 5, name: '全量数据备份', format: 'CSV', fields: 20, icon: 'Download', color: 'linear-gradient(135deg,#fa709a,#fee140)' }
]

const applyTemplate = (tpl: any) => {
  ElMessage.success(`已应用模板：${tpl.name}`)
  exportConfig.format = tpl.format.toLowerCase()
}

// ===== 历史记录 =====
const recentExports = reactive([
  { id: 1, name: '库存报表_20260225.xlsx', format: 'xlsx', size: '256 KB', time: '昨天 18:30', module: '库存' },
  { id: 2, name: '月度销售_202601.pdf', format: 'pdf', size: '1.2 MB', time: '2天前', module: '订单' },
  { id: 3, name: '供应商数据_20260220.csv', format: 'csv', size: '89 KB', time: '1周前', module: '供应商' },
  { id: 4, name: '财务报表_202601.xlsx', format: 'xlsx', size: '432 KB', time: '2周前', module: '财务' }
])

const allExportHistory = computed(() => recentExports)

const addToHistory = (name: string) => {
  recentExports.unshift({
    id: Date.now(),
    name,
    format: exportConfig.format,
    size: `${Math.round(Math.random() * 500 + 50)} KB`,
    time: '刚刚',
    module: currentModuleName.value
  })
  if (recentExports.length > 10) recentExports.pop()
}

const downloadRecord = (record: any) => {
  ElMessage.success(`开始下载：${record.name}`)
}

const deleteRecord = (id: number) => {
  const idx = recentExports.findIndex(r => r.id === id)
  if (idx > -1) {
    recentExports.splice(idx, 1)
    ElMessage.success('已删除')
  }
}

const formatTagType = (fmt: string) => {
  const map: Record<string, string> = { xlsx: 'success', pdf: 'danger', csv: 'info', json: 'warning' }
  return map[fmt] || ''
}

// ===== 存储 =====
const storageUsed = ref('1.2 GB')
const storageTotal = ref('10 GB')
const storagePercent = ref(12)
const storageColors = [
  { color: '#67C23A', percentage: 60 },
  { color: '#E6A23C', percentage: 80 },
  { color: '#F56C6C', percentage: 100 }
]

const cleanStorage = () => {
  ElMessage.success('已清理 30 天前的旧导出文件，释放 356 MB')
  storagePercent.value = Math.max(5, storagePercent.value - 3)
}

// ===== 定时报表 =====
const showScheduleDialog = ref(false)
const showHistoryDialog = ref(false)

const scheduleForm = reactive({
  module: 'inventory',
  frequency: 'daily',
  time: new Date(2026, 0, 1, 8, 0),
  email: '',
  format: 'xlsx'
})

const saveSchedule = () => {
  showScheduleDialog.value = false
  ElNotification({
    title: '定时任务已设置',
    message: `将在每${scheduleForm.frequency === 'daily' ? '日' : scheduleForm.frequency === 'weekly' ? '周' : '月'} 自动发送${currentModuleName.value}到指定邮箱`,
    type: 'success'
  })
}
</script>

<style scoped>
.report-export-container {
  min-height: 100%;
}

/* 顶部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #1a2f5e, #0d6efd);
  padding: 20px 24px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 4px;
  color: #fff;
  font-size: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-header p {
  margin: 0;
  color: rgba(255,255,255,0.7);
  font-size: 13px;
}

.header-right {
  display: flex;
  gap: 10px;
}

/* 模块卡片 */
.module-row {
  margin-bottom: 0;
}

.module-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: #fff;
  border-radius: 8px;
  border: 2px solid #e4e7ed;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  margin-bottom: 0;
}

.module-card:hover {
  border-color: #409EFF;
  box-shadow: 0 2px 12px rgba(64,158,255,0.15);
}

.module-card.active {
  border-color: #409EFF;
  background: linear-gradient(135deg, #ecf5ff, #fff);
  box-shadow: 0 2px 12px rgba(64,158,255,0.2);
}

.module-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.module-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.module-name {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
}

.module-desc {
  font-size: 11px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.module-badge {
  position: absolute;
  top: 6px;
  right: 8px;
}

/* 配置卡片 */
.config-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.export-form {
  padding-top: 8px;
}

/* 日期快捷 */
.date-shortcuts {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-bottom: 0;
}

/* 格式卡片 */
.format-cards {
  display: flex;
  gap: 10px;
}

.format-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 16px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  min-width: 70px;
  transition: all 0.2s;
}

.format-card:hover {
  border-color: #409EFF;
}

.format-card.selected {
  border-color: #409EFF;
  background: #ecf5ff;
}

.format-name {
  font-size: 13px;
  font-weight: 600;
}

.format-ext {
  font-size: 11px;
  color: #909399;
}

/* 字段选择 */
.field-selector {
  width: 100%;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  overflow: hidden;
}

.field-ops {
  padding: 8px 12px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  gap: 6px;
}

.field-list {
  padding: 10px 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.field-item {
  margin: 0;
}

/* 高级选项 */
.advanced-opts {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

/* 导出按钮 */
.export-actions {
  display: flex;
  gap: 12px;
}

/* 进度条 */
.export-progress {
  margin-top: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
}

/* 快速导出 */
.quick-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.quick-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 8px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.15s;
}

.quick-item:hover {
  background: #f5f7fa;
}

.quick-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
  font-size: 16px;
}

.quick-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.quick-name {
  font-size: 13px;
  color: #303133;
}

.quick-meta {
  font-size: 11px;
  color: #909399;
}

.quick-arrow {
  color: #c0c4cc;
}

/* 历史记录 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 4px;
  border-bottom: 1px dashed #f0f0f0;
}

.history-item:last-child {
  border-bottom: none;
}

.history-icon {
  width: 36px;
  height: 36px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 700;
  color: #fff;
  flex-shrink: 0;
}

.history-icon.xlsx { background: #217346; }
.history-icon.pdf { background: #E4251B; }
.history-icon.csv { background: #0078D4; }
.history-icon.json { background: #F5A623; }

.history-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.history-name {
  font-size: 12px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-meta {
  font-size: 11px;
  color: #909399;
}

.history-actions {
  display: flex;
  gap: 2px;
}

/* 存储 */
.storage-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.storage-detail {
  flex: 1;
}

.storage-detail p {
  margin: 0 0 4px;
  font-size: 13px;
  color: #606266;
}

/* 预览 */
.preview-toolbar {
  display: flex;
  align-items: center;
}
</style>
