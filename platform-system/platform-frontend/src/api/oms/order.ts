import request from '@/utils/request'
import type { OmsOrder, PurchaseOrder, SalesOrder, PageResult } from '@/types'

// ==================== OMS订单中心 ====================

/**
 * 分页查询OMS订单
 */
export function getOmsOrderList(params: {
  pageNum: number
  pageSize: number
  platformType?: string
  orderStatus?: number
}) {
  return request.get<PageResult<OmsOrder>>('/oms/order/page', { params })
}

/**
 * 根据OMS订单号查询
 */
export function getOmsOrderByNo(omsOrderNo: string) {
  return request.get<OmsOrder>(`/oms/order/oms-no/${omsOrderNo}`)
}

/**
 * 根据平台订单号查询
 */
export function getOmsOrderByPlatformNo(platformOrderNo: string, platformType: string) {
  return request.get<OmsOrder>(`/oms/order/platform-no/${platformOrderNo}`, {
    params: { platformType }
  })
}

/**
 * 创建OMS订单
 */
export function createOmsOrder(data: OmsOrder) {
  return request.post<number>('/oms/order', data)
}

/**
 * 更新订单状态
 */
export function updateOmsOrderStatus(orderId: number, orderStatus: number) {
  return request.put<void>(`/oms/order/${orderId}/status`, null, {
    params: { orderStatus }
  })
}

/**
 * 查询待路由订单
 */
export function getPendingRoutingOrders() {
  return request.get<OmsOrder[]>('/oms/order/pending-routing')
}

/**
 * 根据ID查询OMS订单
 */
export function getOmsOrderById(orderId: number) {
  return request.get<OmsOrder>(`/oms/order/${orderId}`)
}

// ==================== 采购订单 ====================

/**
 * 分页查询采购订单
 */
export function getPurchaseOrderList(params: {
  page: number
  pageSize: number
  status?: number
  orderNo?: string
  supplierId?: number
}) {
  return request.get<PageResult<PurchaseOrder>>('/purchase/order/list', { params })
}

/**
 * 查询采购订单详情
 */
export function getPurchaseOrderDetail(id: number) {
  return request.get<PurchaseOrder>(`/purchase/order/detail/${id}`)
}

/**
 * 创建采购订单
 */
export function createPurchaseOrder(data: any) {
  return request.post<number>('/purchase/order/create', data)
}

/**
 * 提交采购订单审批
 */
export function submitPurchaseOrder(orderId: number) {
  return request.post<boolean>('/purchase/order/submit', null, {
    params: { orderId }
  })
}

/**
 * 审批采购订单（通过）
 */
export function approvePurchaseOrder(data: {
  orderId: number
  approver: string
  approvalRemark?: string
}) {
  return request.post<boolean>('/purchase/order/approve', data)
}

/**
 * 拒绝采购订单
 */
export function rejectPurchaseOrder(data: {
  orderId: number
  approver: string
  approvalRemark?: string
}) {
  return request.post<boolean>('/purchase/order/reject', data)
}

/**
 * 取消采购订单
 */
export function cancelPurchaseOrder(orderId: number, reason?: string) {
  return request.post<boolean>('/purchase/order/cancel', null, {
    params: { orderId, reason }
  })
}

/**
 * 按状态统计订单数量
 */
export function countPurchaseOrdersByStatus(legalEntityId?: number) {
  return request.get<any[]>('/purchase/order/count-by-status', {
    params: { legalEntityId }
  })
}

// ==================== 销售订单 ====================

/**
 * 分页查询销售订单
 */
export function getSalesOrderList(params: {
  current: number
  size: number
  status?: number
  orderNo?: string
  customerId?: number
}) {
  return request.get<PageResult<SalesOrder>>('/sales/order/page', { params })
}

/**
 * 查询销售订单详情
 */
export function getSalesOrderDetail(id: number) {
  return request.get<SalesOrder>(`/sales/order/${id}`)
}

/**
 * 创建销售订单
 */
export function createSalesOrder(data: any) {
  return request.post<number>('/sales/order', data)
}

/**
 * 更新销售订单
 */
export function updateSalesOrder(data: any) {
  return request.put<void>('/sales/order', data)
}

/**
 * 删除销售订单
 */
export function deleteSalesOrder(id: number) {
  return request.delete<void>(`/sales/order/${id}`)
}

/**
 * 提交销售订单审核
 */
export function submitSalesOrder(id: number) {
  return request.post<void>(`/sales/order/${id}/submit`)
}

/**
 * 审核通过销售订单
 */
export function approveSalesOrder(id: number) {
  return request.post<void>(`/sales/order/${id}/approve`)
}

/**
 * 审核驳回销售订单
 */
export function rejectSalesOrder(id: number, reason: string) {
  return request.post<void>(`/sales/order/${id}/reject`, null, {
    params: { reason }
  })
}

/**
 * 取消销售订单
 */
export function cancelSalesOrder(id: number, reason: string) {
  return request.post<void>(`/sales/order/${id}/cancel`, null, {
    params: { reason }
  })
}

/**
 * 推送到旺店通
 */
export function pushSalesOrderToWdt(id: number) {
  return request.post<void>(`/sales/order/${id}/push-wdt`)
}

/**
 * 批量审核销售订单
 */
export function batchAuditSalesOrders(data: {
  orderIds: number[]
  auditStatus: number
  auditRemark?: string
}) {
  return request.post<number>('/sales/order/batch-audit', data)
}
