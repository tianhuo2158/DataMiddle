import request from '../utils/request'

// 售后申请
export function applyAfterSale(data: any) {
  return request({ url: '/mall/after-sale/apply', method: 'POST', data })
}

// 售后列表
export function getAfterSaleList(params: any) {
  return request({ url: '/mall/after-sale/my', method: 'GET', data: params })
}

// 售后详情
export function getAfterSaleDetail(id: number) {
  return request({ url: `/mall/after-sale/${id}`, method: 'GET' })
}

// 撤销申请
export function cancelAfterSale(id: number) {
  return request({ url: `/mall/after-sale/${id}/cancel`, method: 'PUT' })
}
