import request from '../request'

// 兑换商品列表（分页）
export const getExchangeProductPage = (params: {
  pageNum?: number
  pageSize?: number
  productName?: string
  status?: number
}) => request({ url: '/mall/points/exchange/products/admin', method: 'get', params })

// 新增兑换商品
export const createExchangeProduct = (data: any) =>
  request({ url: '/mall/points/exchange/products', method: 'post', data })

// 编辑兑换商品
export const updateExchangeProduct = (id: number, data: any) =>
  request({ url: `/mall/points/exchange/products/${id}`, method: 'put', data })

// 删除兑换商品
export const deleteExchangeProduct = (id: number) =>
  request({ url: `/mall/points/exchange/products/${id}`, method: 'delete' })

// 兑换记录列表（分页）
export const getExchangeOrderPage = (params: {
  pageNum?: number
  pageSize?: number
  exchangeNo?: string
  status?: number
  userId?: number
}) => request({ url: '/mall/points/exchange/admin-page', method: 'get', params })

// 审核兑换
export const approveExchange = (id: number) =>
  request({ url: `/mall/points/exchange/${id}/approve`, method: 'put' })

// 拒绝兑换
export const rejectExchange = (id: number, reason: string) =>
  request({ url: `/mall/points/exchange/${id}/reject`, method: 'put', data: { reason } })

// 发货
export const shipExchange = (id: number, data: { logisticsCompany: string; logisticsNo: string }) =>
  request({ url: `/mall/points/exchange/${id}/ship`, method: 'put', data })
