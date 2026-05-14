import request from '@/utils/request'
import type { Stock, StockQueryParams, StockStatistics, StockAdjustment, PageResult } from '@/types'

const BASE_URL = '/api/inventory/stock'

// Page Query
export function getStockPage(params: StockQueryParams) {
  return request.get<PageResult<Stock>>(`${BASE_URL}/page`, { params })
}

// Get Statistics
export function getStockStatistics(params: {
  warehouseId?: number
  legalEntityId?: number
  productType?: number
}) {
  return request.get<StockStatistics>(`${BASE_URL}/statistics`, { params })
}

// Get Alert Stocks
export function getAlertStocks(params: {
  warehouseId?: number
  legalEntityId?: number
  productType?: number
  alertType?: number
}) {
  return request.get<Stock[]>(`${BASE_URL}/alert`, { params })
}

// Query Single Stock
export function queryStock(warehouseId: number, productId: number, legalEntityId: number) {
  return request.get<number>(`${BASE_URL}/query`, {
    params: { warehouseId, productId, legalEntityId }
  })
}

// Adjust Stock
export function adjustStock(data: {
  warehouseId: number
  productId: number
  legalEntityId: number
  adjustmentType: string
  quantity: number
  reasonCode: number
  remark?: string
}) {
  return request.post<number>(`${BASE_URL}/adjust`, data)
}

// Get Adjustment Records
export function getAdjustmentRecords(params: {
  current: number
  size: number
  warehouseId?: number
  productId?: number
  adjustmentType?: string
  reasonCode?: number
}) {
  return request.get<PageResult<StockAdjustment>>(`${BASE_URL}/adjust/records`, { params })
}
