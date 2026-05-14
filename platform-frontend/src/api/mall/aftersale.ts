import request from '../request'

// 售后申请列表（分页）
export const getAfterSalePage = (params: {
  pageNum?: number
  pageSize?: number
  orderNo?: string
  serviceStatus?: string
  serviceType?: number
  userId?: number
}) => request({ url: '/mall/after-sale/page', method: 'get', params })

// 售后详情
export const getAfterSaleDetail = (id: number) =>
  request({ url: `/mall/after-sale/${id}`, method: 'get' })

// 审核通过
export const approveAfterSale = (id: number, remark?: string) =>
  request({ url: `/mall/after-sale/${id}/approve`, method: 'put', data: { remark } })

// 审核拒绝
export const rejectAfterSale = (id: number, reason: string) =>
  request({ url: `/mall/after-sale/${id}/reject`, method: 'put', data: { reason } })

// 确认退款
export const confirmRefund = (id: number, actualRefundAmount: number) =>
  request({ url: `/mall/after-sale/${id}/refund`, method: 'put', data: { actualRefundAmount } })

// 完成售后
export const completeAfterSale = (id: number) =>
  request({ url: `/mall/after-sale/${id}/complete`, method: 'put' })

// 售后统计
export const getAfterSaleStats = () =>
  request({ url: '/mall/after-sale/stats', method: 'get' })
