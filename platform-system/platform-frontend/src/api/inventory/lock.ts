import request from '@/utils/request'
import type { StockLock } from '@/types'

const BASE_URL = '/api/inventory/stock-lock'

// Lock Stock
export function lockStock(data: {
  warehouseId: number
  productId: number
  legalEntityId: number
  quantity: number
  docType: string
  docNo: string
  expireHours?: number
}) {
  return request.post<string>(`${BASE_URL}/lock`, data)
}

// Unlock Stock
export function unlockStock(data: {
  lockNo?: string
  orderNo?: string
}) {
  return request.post<void>(`${BASE_URL}/unlock`, data)
}

// Consume Stock
export function consumeStock(data: {
  lockNo?: string
  orderNo?: string
}) {
  return request.post<void>(`${BASE_URL}/consume`, data)
}

// List Stock Locks
export function listStockLocks(warehouseId: number, productId: number, legalEntityId: number) {
  return request.get<StockLock[]>(`${BASE_URL}/list`, {
    params: { warehouseId, productId, legalEntityId }
  })
}

// Get By Order No
export function getByOrderNo(orderNo: string) {
  return request.get<StockLock>(`${BASE_URL}/order/${orderNo}`)
}

// Get Locked Quantity
export function getLockedQty(productId: number, warehouseId: number, legalEntityId: number) {
  return request.get<number>(`${BASE_URL}/locked-qty`, {
    params: { productId, warehouseId, legalEntityId }
  })
}

// Get By Doc No
export function getByDocNo(docType: string, docNo: string) {
  return request.get<StockLock[]>(`${BASE_URL}/by-doc`, {
    params: { docType, docNo }
  })
}

// Get Expiring Soon
export function getExpiringSoon(hours?: number) {
  return request.get<StockLock[]>(`${BASE_URL}/expiring-soon`, {
    params: { hours }
  })
}
