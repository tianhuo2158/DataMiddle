import request from '../request'

// 供应商管理
export function getSupplierPage(params?: any) {
  return request.get('/masterdata/supplier/page', { params })
}

export function getSupplierById(id: number) {
  return request.get(`/masterdata/supplier/${id}`)
}

export function createSupplier(data: any) {
  return request.post('/masterdata/supplier', data)
}

export function updateSupplier(id: number, data: any) {
  return request.put(`/masterdata/supplier/${id}`, data)
}

export function deleteSupplier(id: number) {
  return request.delete(`/masterdata/supplier/${id}`)
}

export function updateSupplierStatus(id: number, status: number) {
  return request.put(`/masterdata/supplier/${id}/status`, { status })
}
