import request from '@/utils/request'
import type { SalesOutbound, PageResult } from '@/types'

/**
 * 销售出库管理API
 */

// 1. 创建出库单
export function createOutbound(orderId: number) {
  return request.post<number>('/sales/outbound/create', { orderId })
}

// 2. 审核出库单
export function auditOutbound(id: number, data: { approved: boolean; auditUser: string }) {
  return request.post<void>(`/sales/outbound/audit/${id}`, data)
}

// 3. 确认出库
export function confirmOutbound(id: number, outboundUser: string) {
  return request.post<void>(`/sales/outbound/confirm/${id}`, { outboundUser })
}

// 4. 取消出库单
export function cancelOutbound(id: number) {
  return request.post<void>(`/sales/outbound/cancel/${id}`)
}

// 5. 出库单详情（含明细）
export function getOutboundDetail(id: number) {
  return request.get<any>(`/sales/outbound/detail/${id}`)
}

// 6. 出库单分页列表
export function getOutboundPage(params: {
  current?: number
  size?: number
  status?: string
}) {
  return request.get<PageResult<SalesOutbound>>('/sales/outbound/page', { params })
}

// 7. 根据订单查询出库单
export function getOutboundByOrder(orderId: number) {
  return request.get<SalesOutbound[]>(`/sales/outbound/by-order/${orderId}`)
}

// 8. 出库统计
export function getOutboundStatistics() {
  return request.get<Record<string, number>>('/sales/outbound/statistics')
}
