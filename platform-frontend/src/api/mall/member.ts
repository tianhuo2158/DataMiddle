import request from '../request'

// 会员列表（分页）
export const getMemberPage = (params: {
  pageNum?: number
  pageSize?: number
  nickname?: string
  phone?: string
  levelCode?: string
}) => request({ url: '/mall/member/page', method: 'get', params })

// 会员详情
export const getMemberDetail = (userId: number) =>
  request({ url: `/mall/member/${userId}`, method: 'get' })

// 调整积分
export const adjustPoints = (data: {
  userId: number
  changePoints: number
  changeType: string
  remark?: string
}) => request({ url: '/mall/member/adjust-points', method: 'post', data })

// 会员等级列表
export const getLevelList = () =>
  request({ url: '/mall/member-level/list', method: 'get' })

// 新增/编辑会员等级
export const saveMemberLevel = (data: any) =>
  data.id
    ? request({ url: `/mall/member-level/${data.id}`, method: 'put', data })
    : request({ url: '/mall/member-level', method: 'post', data })

// 删除会员等级
export const deleteMemberLevel = (id: number) =>
  request({ url: `/mall/member-level/${id}`, method: 'delete' })

// 会员积分记录
export const getPointsRecord = (userId: number, params?: { pageNum?: number; pageSize?: number }) =>
  request({ url: `/mall/member/${userId}/points-record`, method: 'get', params })
