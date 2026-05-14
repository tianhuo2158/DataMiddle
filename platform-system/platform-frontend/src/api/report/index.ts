import request from '@/utils/request'
import type {
  StockCostAnalysisVO,
  StockTurnoverAnalysisVO,
  AbcAnalysisVO,
  StockAgeAnalysisVO,
  StockDistributionVO,
  SlowMovingProductVO,
  StockForecastVO,
  InventoryTurnoverAnalysis,
  PageResult
} from '@/types'

// ==================== Stock Report APIs ====================

/**
 * 库存成本分析
 */
export const getStockCostAnalysis = (params?: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  groupBy?: string
}) => {
  return request.get<StockCostAnalysisVO>('/inventory/report/cost-analysis', { params })
}

/**
 * 库存周转率分析
 */
export const getStockTurnoverAnalysis = (params?: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  startDate?: string
  endDate?: string
  groupBy?: string
}) => {
  return request.get<StockTurnoverAnalysisVO>('/inventory/report/turnover-analysis', { params })
}

/**
 * ABC分类分析
 */
export const getAbcAnalysis = (params?: {
  legalEntityId?: number
  warehouseCode?: string
  dimension?: string
  aPercentage?: number
  bPercentage?: number
}) => {
  return request.get<AbcAnalysisVO>('/inventory/report/abc-analysis', { params })
}

/**
 * 库龄分析
 */
export const getStockAgeAnalysis = (params?: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  groupBy?: string
  includeCost?: boolean
}) => {
  return request.get<StockAgeAnalysisVO>('/inventory/report/age-analysis', { params })
}

/**
 * 库存分布分析
 */
export const getStockDistribution = (params?: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  dimension?: string
}) => {
  return request.get<StockDistributionVO>('/inventory/report/distribution', { params })
}

/**
 * 滞销商品分析
 */
export const getSlowMovingAnalysis = (params?: {
  legalEntityId?: number
  warehouseCode?: string
  daysThreshold?: number
  minQuantity?: number
  orderBy?: string
  orderDir?: string
}) => {
  return request.get<SlowMovingProductVO>('/inventory/report/slow-moving', { params })
}

/**
 * 库存预测
 */
export const getStockForecast = (params?: {
  legalEntityId?: number
  warehouseCode?: string
  productCode?: string
  forecastDays?: number
  historyDays?: number
  method?: string
  safetyStockMultiplier?: number
}) => {
  return request.get<StockForecastVO>('/inventory/report/forecast', { params })
}

// ==================== Inventory Turnover Analysis APIs ====================

/**
 * 执行周转率分析
 */
export const executeTurnoverAnalysis = (params: Record<string, any>) => {
  return request.post<InventoryTurnoverAnalysis>('/api/inventory/turnover/analyze', params)
}

/**
 * 分页查询周转率分析
 */
export const getTurnoverAnalysisList = (params: {
  pageNum?: number
  pageSize?: number
}) => {
  return request.get<PageResult<InventoryTurnoverAnalysis>>('/api/inventory/turnover/list', { params })
}

/**
 * 根据ID查询周转率分析详情
 */
export const getTurnoverAnalysisById = (id: number) => {
  return request.get<InventoryTurnoverAnalysis>(`/api/inventory/turnover/${id}`)
}

/**
 * 根据仓库查询周转率分析
 */
export const getTurnoverByWarehouse = (warehouseId: number, params: {
  pageNum?: number
  pageSize?: number
}) => {
  return request.get<PageResult<InventoryTurnoverAnalysis>>(
    `/api/inventory/turnover/by-warehouse/${warehouseId}`,
    { params }
  )
}

/**
 * 根据ABC分类查询
 */
export const getTurnoverByCategory = (category: string, params: {
  pageNum?: number
  pageSize?: number
}) => {
  return request.get<PageResult<InventoryTurnoverAnalysis>>(
    `/api/inventory/turnover/by-category/${category}`,
    { params }
  )
}

/**
 * 查询低周转商品
 */
export const getLowTurnoverProducts = (params: {
  pageNum?: number
  pageSize?: number
}) => {
  return request.get<PageResult<InventoryTurnoverAnalysis>>('/api/inventory/turnover/low-turnover', { params })
}

/**
 * 删除周转率分析记录
 */
export const deleteTurnoverAnalysis = (id: number) => {
  return request.delete<void>(`/api/inventory/turnover/${id}`)
}

export default {
  // Stock Report
  getStockCostAnalysis,
  getStockTurnoverAnalysis,
  getAbcAnalysis,
  getStockAgeAnalysis,
  getStockDistribution,
  getSlowMovingAnalysis,
  getStockForecast,
  
  // Turnover Analysis
  executeTurnoverAnalysis,
  getTurnoverAnalysisList,
  getTurnoverAnalysisById,
  getTurnoverByWarehouse,
  getTurnoverByCategory,
  getLowTurnoverProducts,
  deleteTurnoverAnalysis
}
