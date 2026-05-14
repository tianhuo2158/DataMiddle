import request from '../request'

// 分页查询导购员（含业绩）
export const getGuideStaffPage = (params: {
  pageNum?: number
  pageSize?: number
  storeId?: number
  name?: string
  status?: number
}) => request({ url: '/mall/guide-staff/page', method: 'get', params })

// 导购员详情
export const getGuideStaffById = (id: number) =>
  request({ url: `/mall/guide-staff/${id}`, method: 'get' })

// 新增导购员
export const addGuideStaff = (data: {
  name: string
  nickname?: string
  phone: string
  storeId?: number
  storeName?: string
  remark?: string
}) => request({ url: '/mall/guide-staff/add', method: 'post', data })

// 修改导购员
export const updateGuideStaff = (data: {
  id: number
  name?: string
  nickname?: string
  phone?: string
  storeId?: number
  storeName?: string
  remark?: string
}) => request({ url: '/mall/guide-staff/update', method: 'put', data })

// 启用/禁用
export const toggleGuideStaff = (id: number) =>
  request({ url: `/mall/guide-staff/toggle/${id}`, method: 'put' })

// 删除导购员
export const deleteGuideStaff = (id: number) =>
  request({ url: `/mall/guide-staff/${id}`, method: 'delete' })

// 业绩统计
export const getGuideStaffStats = (staffId: number) =>
  request({ url: `/mall/guide-staff/stats/${staffId}`, method: 'get' })

// 门店排行榜
export const getGuideStaffRank = (storeId: number) =>
  request({ url: '/mall/guide-staff/rank', method: 'get', params: { storeId } })

// 生成分享参数
export const generateShareParams = (staffId: number, productId: number) =>
  request({ url: '/mall/guide-staff/share-params', method: 'get', params: { staffId, productId } })
