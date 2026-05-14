import request from '@/utils/request'
import type { BatchStock, PageResult } from '@/types'

const BASE_URL = '/api/inventory/batch-stock'

// Page Query
export function getBatchStockPage(params: {
  current: number
  size: number
  warehouseId?: number
  productId?: number
  batchNo?: string
}) {
  return request.get<PageResult<BatchStock>>(`${BASE_URL}/page`, { params })
}

// Get Detail
export function getBatchStockDetail(batchNo: string) {
  return request.get<BatchStock>(`${BASE_URL}/${batchNo}`)
}

// Get Batches by Product
export function getBatchesByProduct(productId: number, warehouseId: number, legalEntityId: number) {
  return request.get<BatchStock[]>(`${BASE_URL}/by-product`, {
    params: { productId, warehouseId, legalEntityId }
  })
}

// Get Expiring Batches
export function getExpiringBatches(warehouseId?: number, legalEntityId?: number, days?: number) {
  return request.get<BatchStock[]>(`${BASE_URL}/expiring`, {
    params: { warehouseId, legalEntityId, days }
  })
}

// Get Expired Batches
export function getExpiredBatches(warehouseId?: number, legalEntityId?: number) {
  return request.get<BatchStock[]>(`${BASE_URL}/expired`, {
    params: { warehouseId, legalEntityId }
  })
}

// Get Aging Batches
export function getAgingBatches(warehouseId?: number, legalEntityId?: number, days?: number) {
  return request.get<BatchStock[]>(`${BASE_URL}/aging`, {
    params: { warehouseId, legalEntityId, days }
  })
}

// Get Summary
export function getBatchStockSummary(params: {
  warehouseId?: number
  productId?: number
  legalEntityId?: number
}) {
  return request.get<Record<string, any>>(`${BASE_URL}/summary`, { params })
}
