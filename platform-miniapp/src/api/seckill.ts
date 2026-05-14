import request from '../utils/request'

// 秒杀活动列表
export function getSeckillActivities(params?: any) {
  return request({ url: '/mall/seckill/activities', method: 'GET', data: params })
}

// 获取活动商品列表
export function getSeckillProducts(activityId: number, params?: any) {
  return request({ url: `/mall/seckill/${activityId}/products`, method: 'GET', data: params })
}

// 秒杀下单
export function createSeckillOrder(data: any) {
  return request({ url: '/mall/seckill/order', method: 'POST', data })
}
