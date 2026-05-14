import request from '../request'

// 渠道主数据管理
export function getChannelPage(params?: any) {
  return request.get('/masterdata/channel/page', { params })
}

export function getChannelById(id: number) {
  return request.get(`/masterdata/channel/${id}`)
}

export function getChannelList() {
  return request.get('/masterdata/channel/list')
}

export function createChannel(data: any) {
  return request.post('/masterdata/channel', data)
}

export function updateChannel(data: any) {
  return request.put('/masterdata/channel', data)
}

export function deleteChannel(id: number) {
  return request.delete(`/masterdata/channel/${id}`)
}

export function batchDeleteChannel(ids: number[]) {
  return request.delete('/masterdata/channel/batch', { data: ids })
}

export function batchUpdateChannelStatus(ids: number[], status: number) {
  return request.put('/masterdata/channel/batch/status', ids, { params: { status } })
}

export function batchUpdateDockingStatus(ids: number[], dockingStatus: number) {
  return request.put('/masterdata/channel/batch/docking-status', ids, { params: { dockingStatus } })
}

export function getChannelStatsByType() {
  return request.get('/masterdata/channel/statistics/type')
}

export function getChannelStatsByDocking() {
  return request.get('/masterdata/channel/statistics/docking')
}
