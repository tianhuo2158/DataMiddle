import request from '../utils/request'

// 拼团活动列表
export function getGroupActivities(params?: any) {
  return request({ url: '/mall/group/activities', method: 'GET', data: params })
}

// 发起拼团
export function openGroup(data: any) {
  return request({ url: '/mall/group/open', method: 'POST', data })
}

// 加入拼团
export function joinGroup(data: any) {
  return request({ url: '/mall/group/join', method: 'POST', data })
}

// 拼团状态查询
export function getGroupStatus(groupId: number) {
  return request({ url: `/mall/group/${groupId}/status`, method: 'GET' })
}
