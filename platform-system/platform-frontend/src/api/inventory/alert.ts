import request from '@/utils/request'
import type { StockAlert, PageResult } from '@/types'

const BASE_URL = '/api/inventory/alert'

// Page Query
export function getAlertPage(params: {
  pageNum: number
  pageSize: number
  warehouseId?: number
  productId?: number
  alertType?: number
  status?: number
}) {
  return request.get<PageResult<StockAlert>>(`${BASE_URL}/page`, { params })
}

// Get Unhandled Count
export function getUnhandledCount(warehouseId?: number, productId?: number) {
  return request.get<number>(`${BASE_URL}/unhandled-count`, {
    params: { warehouseId, productId }
  })
}

// Get Alert Detail
export function getAlertDetail(alertId: number) {
  return request.get<StockAlert>(`${BASE_URL}/${alertId}`)
}

// Handle Alert
export function handleAlert(alertId: number, handler: string, handleRemark?: string) {
  return request.post<void>(`${BASE_URL}/handle/${alertId}`, null, {
    params: { handler, handleRemark }
  })
}

// Batch Handle Alerts
export function batchHandleAlerts(alertIds: number[], handler: string, handleRemark?: string) {
  return request.post<void>(`${BASE_URL}/batch-handle`, alertIds, {
    params: { handler, handleRemark }
  })
}

// Ignore Alert
export function ignoreAlert(alertId: number, handler: string, reason: string) {
  return request.post<void>(`${BASE_URL}/ignore/${alertId}`, null, {
    params: { handler, reason }
  })
}

// Send Notification
export function sendNotification(alertId: number, notifyType: string) {
  return request.post<void>(`${BASE_URL}/notify/${alertId}`, null, {
    params: { notifyType }
  })
}

// Batch Send Notifications
export function batchSendNotifications(alertIds: number[], notifyType: string) {
  return request.post<void>(`${BASE_URL}/batch-notify`, alertIds, {
    params: { notifyType }
  })
}

// Get Statistics
export function getAlertStatistics(params: {
  warehouseId?: number
  startDate?: string
  endDate?: string
}) {
  return request.get<Record<string, any>>(`${BASE_URL}/statistics`, { params })
}

// Manual Scan
export function scanAlerts() {
  return request.post<void>(`${BASE_URL}/scan`)
}
