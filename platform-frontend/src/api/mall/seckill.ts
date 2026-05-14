import request from '../request'

// 秒杀活动管理
export function getSeckillActivities(params?: any) {
  return request.get('/mall/seckill/activities', { params })
}

export function createSeckillActivity(data: any) {
  return request.post('/mall/seckill/activities', data)
}

export function updateSeckillActivity(id: number, data: any) {
  return request.put(`/mall/seckill/activities/${id}`, data)
}

export function deleteSeckillActivity(id: number) {
  return request.delete(`/mall/seckill/activities/${id}`)
}

export function updateSeckillStatus(id: number, status: string) {
  return request.put(`/mall/seckill/activities/${id}/status`, { status })
}

// 秒杀商品管理
export function getSeckillProducts(activityId: number, params?: any) {
  return request.get(`/mall/seckill/${activityId}/products`, { params })
}

export function addSeckillProduct(activityId: number, data: any) {
  return request.post(`/mall/seckill/${activityId}/products`, data)
}

export function removeSeckillProduct(activityId: number, itemId: number) {
  return request.delete(`/mall/seckill/${activityId}/products/${itemId}`)
}

// 秒杀订单查询
export function getSeckillOrders(params?: any) {
  return request.get('/mall/seckill/orders', { params })
}
