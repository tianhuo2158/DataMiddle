import request from '@/utils/request'
import type { StockTransfer, TransferRequest } from '@/types'

/**
 * 库存调拨管理API
 */

// 1. 创建调拨单
export function createTransfer(data: TransferRequest) {
  return request.post<string>('/inventory/stock-transfer/create', data)
}

// 2. 审核调拨单
export function auditTransfer(params: {
  transferNo: string
  auditPerson: string
  pass: boolean
  reason?: string
}) {
  return request.post<void>('/inventory/stock-transfer/audit', null, { params })
}

// 3. 执行调出
export function executeOut(params: { transferNo: string; outPerson: string }) {
  return request.post<void>('/inventory/stock-transfer/execute-out', null, { params })
}

// 4. 执行调入
export function executeIn(params: { transferNo: string; inPerson: string }) {
  return request.post<void>('/inventory/stock-transfer/execute-in', null, { params })
}

// 5. 取消调拨单
export function cancelTransfer(params: { transferNo: string; reason: string }) {
  return request.post<void>('/inventory/stock-transfer/cancel', null, { params })
}

// 6. 查询调拨单详情
export function getTransferDetail(transferNo: string) {
  return request.get<any>('/inventory/stock-transfer/detail', { params: { transferNo } })
}

// 7. 查询调拨单列表
export function getTransferList(params: { warehouseId?: number; status?: number }) {
  return request.get<StockTransfer[]>('/inventory/stock-transfer/list', { params })
}
