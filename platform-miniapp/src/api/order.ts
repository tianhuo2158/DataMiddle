import request from '../utils/request'

// 创建订单
export const createOrder = (data: {
  cartItemIds: number[]
  userCouponId?: number
  usePoints?: number
  addressInfo?: object
  remark?: string
}) => request({ url: '/mall/order/create', method: 'POST', data })

// 订单列表（不分页）
export const getOrderList = (status?: string) =>
  request({ url: `/mall/order/list${status ? `?status=${status}` : ''}` })

// 订单分页
export const getOrderPage = (params: { current?: number; size?: number; status?: string }) =>
  request({ url: '/mall/order/page', data: params })

// 订单详情
export const getOrderDetail = (orderNo: string) =>
  request({ url: `/mall/order/detail/${orderNo}` })

// 取消订单
export const cancelOrder = (orderNo: string, cancelReason?: string) =>
  request({ url: `/mall/order/cancel/${orderNo}${cancelReason ? `?cancelReason=${cancelReason}` : ''}`, method: 'PUT' })

// 确认支付
export const confirmPay = (orderNo: string) =>
  request({ url: `/mall/order/confirm-pay/${orderNo}`, method: 'PUT' })

// 完成订单
export const completeOrder = (orderNo: string) =>
  request({ url: `/mall/order/complete/${orderNo}`, method: 'PUT' })
