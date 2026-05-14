import request from '@/utils/request'
import type { 
  TurnoverAnalysis, 
  AbcAnalysisResult, 
  ObsoleteStock, 
  StockAgeAnalysisResult,
  PageResult 
} from '@/types'

/**
 * 库存分析API
 */

// ========== 周转率分析 ==========

// 1. 执行周转率分析
export function analyzeTurnover(data?: any) {
  return request.post<TurnoverAnalysis>('/api/inventory/turnover/analyze', data || {})
}

// 2. 分页查询周转率分析
export function getTurnoverPage(params: { pageNum?: number; pageSize?: number }) {
  return request.get<PageResult<TurnoverAnalysis>>('/api/inventory/turnover/list', { params })
}

// 3. 查询周转率详情
export function getTurnoverDetail(id: number) {
  return request.get<TurnoverAnalysis>(`/api/inventory/turnover/${id}`)
}

// 4. 根据仓库查询
export function getTurnoverByWarehouse(warehouseId: number, params: { pageNum?: number; pageSize?: number }) {
  return request.get<PageResult<TurnoverAnalysis>>(`/api/inventory/turnover/by-warehouse/${warehouseId}`, { params })
}

// 5. 根据ABC分类查询
export function getTurnoverByCategory(category: string, params: { pageNum?: number; pageSize?: number }) {
  return request.get<PageResult<TurnoverAnalysis>>(`/api/inventory/turnover/by-category/${category}`, { params })
}

// 6. 查询低周转商品
export function getLowTurnover(params: { pageNum?: number; pageSize?: number }) {
  return request.get<PageResult<TurnoverAnalysis>>('/api/inventory/turnover/low-turnover', { params })
}

// 7. 高级周转率分析（StockReportController）
export function getTurnoverAnalysis(params: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  startDate?: string
  endDate?: string
  groupBy?: string
}) {
  return request.get<any>('/inventory/report/turnover-analysis', { params })
}

// ========== ABC分类分析 ==========

// 1. ABC分类分析
export function getAbcAnalysis(params: {
  legalEntityId?: number
  warehouseCode?: string
  dimension?: string  // VALUE-按价值, QUANTITY-按数量, TURNOVER-按周转率
  aPercentage?: number
  bPercentage?: number
}) {
  return request.get<AbcAnalysisResult>('/inventory/report/abc-analysis', { params })
}

// ========== 呆滞库存分析 ==========

// 1. 分析呆滞库存
export function analyzeObsoleteStock() {
  return request.post<ObsoleteStock[]>('/inventory/obsolete/analyze')
}

// 2. 分页查询呆滞库存
export function getObsoleteStockPage(params: {
  page?: number
  size?: number
  level?: string
  minDays?: number
}) {
  return request.get<PageResult<ObsoleteStock>>('/inventory/obsolete/page', { params })
}

// 3. 根据呆滞等级查询
export function getObsoleteStockByLevel(params: { level?: string; minDays?: number }) {
  return request.get<ObsoleteStock[]>('/inventory/obsolete/list', { params })
}

// 4. 查询呆滞库存详情
export function getObsoleteStockDetail(id: number) {
  return request.get<ObsoleteStock>(`/inventory/obsolete/${id}`)
}

// 5. 更新处置建议
export function updateDisposalSuggestion(id: number, disposalSuggestion: string) {
  return request.put<void>(`/inventory/obsolete/${id}/disposal`, null, {
    params: { disposalSuggestion }
  })
}

// 6. 滞销商品分析（StockReportController）
export function getSlowMovingAnalysis(params: {
  legalEntityId?: number
  warehouseCode?: string
  daysThreshold?: number
  minQuantity?: number
  orderBy?: string
  orderDir?: string
}) {
  return request.get<any>('/inventory/report/slow-moving', { params })
}

// ========== 库龄分析 ==========

// 1. 库龄分析
export function getStockAgeAnalysis(params: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  groupBy?: string  // AGE_RANGE-按库龄区间, WAREHOUSE-按仓库, PRODUCT-按商品
  includeCost?: boolean
}) {
  return request.get<StockAgeAnalysisResult>('/inventory/report/age-analysis', { params })
}

// ========== 成本分析 ==========

// 1. 库存成本分析
export function getCostAnalysis(params: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  groupBy?: string  // WAREHOUSE-按仓库, PRODUCT-按商品, CATEGORY-按分类
}) {
  return request.get<any>('/inventory/report/cost-analysis', { params })
}

// ========== 分布分析 ==========

// 1. 库存分布分析
export function getDistributionAnalysis(params: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  dimension?: string  // BY_WAREHOUSE-按仓库, BY_PRODUCT-按商品, BY_CATEGORY-按分类
}) {
  return request.get<any>('/inventory/report/distribution', { params })
}

// ========== 库存预测 ==========

// 1. 库存预测
export function getForecast(params: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  forecastDays?: number
  historyDays?: number
  method?: string  // SIMPLE-简单平均, WEIGHTED-加权平均, EXPONENTIAL-指数平滑
  safetyStockMultiplier?: number
}) {
  return request.get<any>('/inventory/report/forecast', { params })
}
