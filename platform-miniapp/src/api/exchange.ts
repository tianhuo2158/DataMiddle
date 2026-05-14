import request from '../utils/request'

// 积分兑换商品列表
export const getExchangeProducts = () =>
  request({ url: '/mall/points/exchange/products' })

// 积分兑换商品详情
export const getExchangeProductDetail = (productId: number) =>
  request({ url: `/mall/points/exchange/products/${productId}` })

// 执行积分兑换
export const doExchange = (data: { productId: number; quantity?: number; addressInfo?: object }) =>
  request({ url: '/mall/points/exchange', method: 'POST', data })

// 我的兑换记录
export const getMyExchanges = (params: { current?: number; size?: number; status?: number }) =>
  request({ url: '/mall/points/exchange/my', data: params })

// 兑换记录详情
export const getExchangeDetail = (exchangeId: number) =>
  request({ url: `/mall/points/exchange/${exchangeId}` })

// 取消兑换
export const cancelExchange = (exchangeId: number, reason?: string) =>
  request({ url: `/mall/points/exchange/${exchangeId}/cancel?${reason ? `reason=${reason}` : ''}`, method: 'POST' })

// 确认收货
export const confirmExchangeReceipt = (exchangeId: number) =>
  request({ url: `/mall/points/exchange/${exchangeId}/confirm`, method: 'POST' })

// 我的优惠券列表
export const getMyCoupons = (params: { status?: number; pageNum?: number; pageSize?: number }) =>
  request({ url: '/mall/my-coupon/list', data: params })

// 下单可用优惠券
export const getAvailableCoupons = (totalAmount: number) =>
  request({ url: `/mall/my-coupon/available-for-order?totalAmount=${totalAmount}`, showLoading: false })

// 领取优惠券
export const receiveCoupon = (couponId: number) =>
  request({ url: `/mall/my-coupon/receive?couponId=${couponId}`, method: 'POST' })

// 可领取优惠券列表
export const getAvailableToReceive = (memberLevel?: string) => {
  const url = memberLevel
    ? `/mall/member-coupon/available?memberLevel=${memberLevel}`
    : '/mall/member-coupon/available'
  return request({ url })
}
