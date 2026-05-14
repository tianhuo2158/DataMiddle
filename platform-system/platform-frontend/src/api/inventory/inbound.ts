import request from '@/utils/request'
import type { PurchaseInbound, PageResult } from '@/types'

/**
 * 采购入库管理API
 */

// 1. 查询入库单列表（分页）
export function getInboundList(params: {
  page?: number
  size?: number
  status?: string
  warehouseId?: number
  supplierId?: number
}) {
  return request.get<PageResult<PurchaseInbound>>('/purchase/inbound/list', { params })
}

// 2. 查询入库单详情
export function getInboundDetail(id: number) {
  return request.get<PurchaseInbound>(`/purchase/inbound/${id}`)
}

// 3. 查询待入库单据
export function getPendingInbounds(params: { page?: number; size?: number }) {
  return request.get<PageResult<PurchaseInbound>>('/purchase/inbound/pending', { params })
}

// 4. 质检合格生成入库单
export function createFromInspection(inspectionId: number) {
  return request.post<PurchaseInbound>(`/purchase/inbound/create-from-inspection/${inspectionId}`)
}

// 5. 手动创建入库单
export function createInbound(data: PurchaseInbound) {
  return request.post<PurchaseInbound>('/purchase/inbound/create', data)
}

// 6. 审核入库单
export function approveInbound(id: number, data: { auditorName: string; remark?: string }) {
  return request.post<void>(`/purchase/inbound/${id}/approve`, data)
}

// 7. 执行入库操作
export function executeInbound(id: number) {
  return request.post<void>(`/purchase/inbound/${id}/execute`)
}

// 8. 取消入库单
export function cancelInbound(id: number, reason: string) {
  return request.post<void>(`/purchase/inbound/${id}/cancel`, { reason })
}

// 9. 入库统计
export function getInboundStatistics(params: { startDate: string; endDate: string }) {
  return request.get<{
    totalCount: number
    totalAmount: number
    totalCost: number
    startDate: string
    endDate: string
  }>('/purchase/inbound/stats', { params })
}

// 10. 供应商入库分析
export function getSupplierAnalysis(supplierId: number) {
  return request.get<{
    supplierId: number
    inboundCount: number
    totalAmount: number
  }>(`/purchase/inbound/supplier-analysis/${supplierId}`)
}

// 11. 商品入库趋势
export function getProductTrend(productId: number) {
  return request.get<{
    productId: number
    inboundCount: number
    totalQuantity: number
  }>('/purchase/inbound/product-trend', { params: { productId } })
}
