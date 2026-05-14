import request from '../utils/request'

// ======================== Sales Analytics ========================

export const getSalesTrend = (days = 30) => {
  return request({ url: '/analytics/sales/trend', method: 'get', params: { days } })
}

export const getTopProducts = (topN = 10, startDate?: string, endDate?: string) => {
  return request({
    url: '/analytics/sales/top-products',
    method: 'get',
    params: { topN, startDate, endDate }
  })
}

export const getSalesOverview = () => {
  return request({ url: '/analytics/sales/overview', method: 'get' })
}

// ======================== Inventory Analytics ========================

export const getInventoryABC = () => {
  return request({ url: '/analytics/inventory/abc', method: 'get' })
}

export const getInventoryByWarehouse = () => {
  return request({ url: '/analytics/inventory/by-warehouse', method: 'get' })
}

// ======================== Purchase Analytics ========================

export const getSupplierRank = (startDate?: string, endDate?: string) => {
  return request({
    url: '/analytics/purchase/supplier-rank',
    method: 'get',
    params: { startDate, endDate }
  })
}

export const getPurchaseForecast2026 = (category?: string) => {
  return request({
    url: '/analytics/purchase/forecast-2026',
    method: 'get',
    params: category ? { category } : {}
  })
}

export const getPurchaseForecastSummary = () => {
  return request({ url: '/analytics/purchase/forecast-2026/summary', method: 'get' })
}

export const getPurchaseMaterialDetail = () => {
  return request({ url: '/analytics/purchase/forecast-2026/material-detail', method: 'get' })
}

// ======================== ETL / Doris Status ========================

export const getEtlStatus = () => {
  return request({ url: '/analytics/etl/status', method: 'get' })
}

export const getDorisStatus = () => {
  return request({ url: '/analytics/status', method: 'get' })
}

// ======================== ETL Monitor (EtlMonitorController) ========================

/** 所有ODS表最新同步状态列表 */
export const getEtlAllStatus = () => {
  return request({ url: '/analytics/etl/status', method: 'get' })
}

/** 同步概要统计：total/success/failed/running/pending/successRate */
export const getEtlSummary = () => {
  return request({ url: '/analytics/etl/summary', method: 'get' })
}

/** 某表同步历史（最近N条） */
export const getEtlHistory = (tableName: string, limit = 10) => {
  return request({ url: '/analytics/etl/history', method: 'get', params: { tableName, limit } })
}

/** 某次同步任务的步骤明细 */
export const getEtlDetail = (syncLogId: number) => {
  return request({ url: '/analytics/etl/detail', method: 'get', params: { syncLogId } })
}

/** 最近N条步骤日志（实时轮询） */
export const getEtlRecentLogs = (limit = 20) => {
  return request({ url: '/analytics/etl/recent-logs', method: 'get', params: { limit } })
}

/** 手动触发同步（全量或单表） */
export const triggerEtlSync = (tableName?: string, operator = 'admin') => {
  return request({ url: '/analytics/etl/trigger', method: 'post', data: { tableName, operator } })
}
