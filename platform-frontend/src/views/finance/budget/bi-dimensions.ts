/**
 * 多维度BI分析 - 类型定义
 * 定义所有数据结构和接口类型
 */

export interface DimensionItem {
  code: string
  name: string
  type?: 'offline' | 'online'
  annualTarget?: number
  color?: string
  pct?: number
}

export interface DrilldownRow {
  dimension: string           // 'time' | 'channel' | 'category' | 'sku'
  dimensionKey: string
  dimensionLabel: string
  timeLevel?: number
  timeKey?: string
  periodStart?: string
  periodEnd?: string
  channelCode?: string
  budgetGroup?: string
  targetAmount: number
  actualAmount: number
  completionRate: number
  gapAmount: number
  isFuture: boolean
  hasChildren: boolean
  children?: DrilldownRow[]
}

export interface KPISummary {
  label: string
  value: string
  color?: string
  sub?: string
  progress?: number
}

export interface TrendPoint {
  date: string
  label?: string
  target: number
  actual: number
  cumTarget: number
  cumActual: number
}

export interface AlertItem {
  itemKey: string
  itemName: string
  target: number
  actual: number
  gap: number
  rate: number
  severity: 'danger' | 'warning' | 'info'
  message?: string
}

export interface ChannelBattleCard {
  channelCode: string
  channelName: string
  target: number
  actual: number
  gap: number
  rate: number
  statusLevel: string
  statusColor: string
  trend7?: number[]
  trend7Dates?: string[]
}

export interface MatrixRow {
  channel: string
  channelCode?: string
  [key: string]: any
}

export interface MultiDimQueryParams {
  timeLevel: number           // 1=年 2=季 3=月 4=周 5=天
  timeKey?: string            // 具体时间键，如 2026-04
  channelCode?: string        // 渠道代码
  channelCodes?: string[]     // 多渠道
  budgetGroup?: string        // 品类
  budgetGroups?: string[]     // 多品类
  skuCode?: string            // SKU编码
  skuCodes?: string[]         // 多SKU
  drillChildren?: boolean     // 是否返回下层明细
  includeTrend?: boolean      // 是否返回趋势序列
}

export interface MultiDimQueryResponse {
  timeLevel: number
  timeKey: string
  timeLevelName: string
  rangeStart: string
  rangeEnd: string
  effectiveEnd: string
  channelCode?: string
  budgetGroup?: string
  skuCode?: string
  target: number
  targetQty: number
  actual: number
  actualQty: number
  gap: number
  rate: number
  expectedRate: number
  paceIndex: number
  timeProgress: number
  statusLevel: string
  statusColor: string
  children: DrilldownRow[]
  trend: TrendPoint[]
}

export interface TodaySnapshot {
  date: string
  todayTarget: number
  todayActual: number
  todayRate: number
  mtdTarget: number
  mtdActual: number
  mtdRate: number
  ytdTarget: number
  ytdActual: number
  ytdRate: number
  annualTarget: number
  timeProgress: number
}

export interface BIDashboard {
  timeLevel: number
  timeKey: string
  timeLevelName: string
  rangeStart: string
  rangeEnd: string
  timeProgress: number
  totalTarget: number
  totalActual: number
  totalRate: number
  totalGap: number
  channelList: {
    code: string
    name: string
    target: number
    actual: number
    gap: number
    rate: number
    paceIndex: number
    status: string
  }[]
  groupList: {
    group: string
    target: number
    actual: number
    gap: number
    rate: number
  }[]
  matrix: MatrixRow[]
  skuList: {
    skuCode: string
    skuName: string
    unitPrice: number
    annualQtyTarget: number
    annualAmountTarget: number
    periodTarget: number
    periodQtyTarget: number
    actual: number
    actualQty: number
    gap: number
    rate: number
    status: string
  }[]
  trend30: TrendPoint[]
}

// 拖拽相关类型
export interface DragItem {
  type: 'channel' | 'category' | 'sku' | 'time'
  idx: number
  data: DimensionItem
}

export interface DropTarget {
  type: 'channel' | 'category' | 'sku'
  idx: number
}
