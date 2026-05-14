import request from '../request'

// 客户管理
export function getCustomerPage(params?: any) {
  return request.get('/masterdata/customer/page', { params })
}

export function getCustomerById(id: number) {
  return request.get(`/masterdata/customer/${id}`)
}

export function createCustomer(data: any) {
  return request.post('/masterdata/customer', data)
}

export function updateCustomer(id: number, data: any) {
  return request.put(`/masterdata/customer/${id}`, data)
}

export function deleteCustomer(id: number) {
  return request.delete(`/masterdata/customer/${id}`)
}

export function updateCustomerStatus(id: number, status: number) {
  return request.put(`/masterdata/customer/${id}/status`, { status })
}
