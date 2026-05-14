import request from '../request'

// 订单列表（分页）
export const getOrderPage = (params: {
  pageNum?: number
  pageSize?: number
  orderNo?: string
  status?: string
  userId?: number
  startTime?: string
  endTime?: string
}) => request({ url: '/mall/order/page', method: 'get', params })

// 订单详情
export const getOrderDetail = (id: number) =>
  request({ url: `/mall/order/${id}`, method: 'get' })

// 更新订单状态（发货等）
export const updateOrderStatus = (id: number, status: string) =>
  request({ url: `/mall/order/${id}/status`, method: 'put', data: { status } })

// 取消订单
export const cancelOrder = (id: number, reason?: string) =>
  request({ url: `/mall/order/${id}/cancel`, method: 'put', data: { reason } })

// 订单发货
export const shipOrder = (id: number, data: { logisticsCompany: string; logisticsNo: string }) =>
  request({ url: `/mall/order/${id}/ship`, method: 'put', data })

// 强制完成订单
export const completeOrder = (id: number) =>
  request({ url: `/mall/order/${id}/complete`, method: 'put' })

// 删除订单
export const deleteOrder = (id: number) =>
  request({ url: `/mall/order/${id}`, method: 'delete' })

// 订单统计数量（各状态）
export const getOrderCountByStatus = () =>
  request({ url: '/mall/order/count-by-status', method: 'get' })
