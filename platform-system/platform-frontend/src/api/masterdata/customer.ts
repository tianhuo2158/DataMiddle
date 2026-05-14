import request from '@/utils/request'
import type { Customer, CustomerQueryParams, PageResult } from '@/types'

const BASE_URL = '/api/masterdata/customer'

// Page Query
export function getCustomerPage(params: CustomerQueryParams) {
  return request.get<PageResult<Customer>>(`${BASE_URL}/page`, { params })
}

// Get by ID
export function getCustomerById(id: number) {
  return request.get<Customer>(`${BASE_URL}/${id}`)
}

// Create
export function createCustomer(data: Customer) {
  return request.post<void>(BASE_URL, data)
}

// Update
export function updateCustomer(data: Customer) {
  return request.put<void>(BASE_URL, data)
}

// Delete
export function deleteCustomer(id: number) {
  return request.delete<void>(`${BASE_URL}/${id}`)
}

// Batch Delete
export function batchDeleteCustomers(ids: number[]) {
  return request.delete<void>(`${BASE_URL}/batch`, { data: ids })
}

// Update Status
export function updateCustomerStatus(id: number, status: number) {
  return request.put<void>(`${BASE_URL}/${id}/status/${status}`)
}

// Batch Update Status
export function batchUpdateCustomerStatus(ids: number[], status: number) {
  return request.put<void>(`${BASE_URL}/batch/status/${status}`, ids)
}

// Export
export function exportCustomers(params: CustomerQueryParams) {
  return request.get(`${BASE_URL}/export`, {
    params,
    responseType: 'blob'
  })
}

// Download Template
export function downloadCustomerTemplate() {
  return request.get(`${BASE_URL}/template`, {
    responseType: 'blob'
  })
}

// Import
export function importCustomers(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<void>(`${BASE_URL}/import`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// Get All Customers (for selection)
export function getAllCustomers() {
  return request.get<Customer[]>(`${BASE_URL}/all`)
}

// Check Code Unique
export function checkCustomerCodeUnique(code: string, id?: number) {
  return request.get<boolean>(`${BASE_URL}/check-code`, {
    params: { code, id }
  })
}
