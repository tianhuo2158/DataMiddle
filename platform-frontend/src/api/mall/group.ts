import request from '../request'

// 拼团活动管理
export function getGroupActivities(params?: any) {
  return request.get('/mall/group/activities', { params })
}

export function createGroupActivity(data: any) {
  return request.post('/mall/group/activities', data)
}

export function updateGroupActivity(id: number, data: any) {
  return request.put(`/mall/group/activities/${id}`, data)
}

export function deleteGroupActivity(id: number) {
  return request.delete(`/mall/group/activities/${id}`)
}

export function updateGroupActivityStatus(id: number, status: string) {
  return request.put(`/mall/group/activities/${id}/status`, { status })
}

// 拼团记录查询
export function getGroupRecords(params?: any) {
  return request.get('/mall/group/records', { params })
}

export function getGroupDetail(groupId: number) {
  return request.get(`/mall/group/${groupId}`)
}
