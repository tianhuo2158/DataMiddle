import request from '../request'

// 营销活动列表（分页）
export const getMarketingActivityPage = (params: {
  pageNum?: number
  pageSize?: number
  activityName?: string
  activityType?: string
  status?: number
}) => request({ url: '/mall/marketing-activity/page', method: 'get', params })

// 新增营销活动
export const createMarketingActivity = (data: any) =>
  request({ url: '/mall/marketing-activity', method: 'post', data })

// 编辑营销活动
export const updateMarketingActivity = (id: number, data: any) =>
  request({ url: `/mall/marketing-activity/${id}`, method: 'put', data })

// 删除营销活动
export const deleteMarketingActivity = (id: number) =>
  request({ url: `/mall/marketing-activity/${id}`, method: 'delete' })

// 启用/禁用活动
export const toggleActivityStatus = (id: number, status: number) =>
  request({ url: `/mall/marketing-activity/${id}/status`, method: 'put', data: { status } })

// 秒杀活动列表（分页）
export const getSeckillPage = (params: {
  pageNum?: number
  pageSize?: number
  activityName?: string
  status?: number
}) => request({ url: '/mall/seckill/page', method: 'get', params })

// 新增秒杀活动
export const createSeckill = (data: any) =>
  request({ url: '/mall/seckill', method: 'post', data })

// 编辑秒杀活动
export const updateSeckill = (id: number, data: any) =>
  request({ url: `/mall/seckill/${id}`, method: 'put', data })

// 删除秒杀活动
export const deleteSeckill = (id: number) =>
  request({ url: `/mall/seckill/${id}`, method: 'delete' })

// 拼团活动列表（分页）
export const getGroupBuyPage = (params: {
  pageNum?: number
  pageSize?: number
  activityName?: string
  status?: number
}) => request({ url: '/mall/group-buy/page', method: 'get', params })

// 新增拼团活动
export const createGroupBuy = (data: any) =>
  request({ url: '/mall/group-buy', method: 'post', data })

// 编辑拼团活动
export const updateGroupBuy = (id: number, data: any) =>
  request({ url: `/mall/group-buy/${id}`, method: 'put', data })

// 删除拼团活动
export const deleteGroupBuy = (id: number) =>
  request({ url: `/mall/group-buy/${id}`, method: 'delete' })
