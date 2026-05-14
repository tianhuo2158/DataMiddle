import request from '@/utils/request'
import type { Supplier, SupplierQueryParams, PageResult } from '@/types'

const BASE_URL = '/api/masterdata/supplier'

// Page Query
export function getSupplierPage(params: SupplierQueryParams) {
  return request.get<PageResult<Supplier>>(`${BASE_URL}/page`, { params })
}

// Get by ID
export function getSupplierById(id: number) {
  return request.get<Supplier>(`${BASE_URL}/${id}`)
}

// Create
export function createSupplier(data: Supplier) {
  return request.post<void>(BASE_URL, data)
}

// Update
export function updateSupplier(data: Supplier) {
  return request.put<void>(BASE_URL, data)
}

// Delete
export function deleteSupplier(id: number) {
  return request.delete<void>(`${BASE_URL}/${id}`)
}

// Batch Delete
export function batchDeleteSuppliers(ids: number[]) {
  return request.delete<void>(`${BASE_URL}/batch`, { data: ids })
}

// Update Status
export function updateSupplierStatus(id: number, status: number) {
  return request.put<void>(`${BASE_URL}/${id}/status/${status}`)
}

// Batch Update Status
export function batchUpdateSupplierStatus(ids: number[], status: number) {
  return request.put<void>(`${BASE_URL}/batch/status/${status}`, ids)
}

// Export
export function exportSuppliers(params: SupplierQueryParams) {
  return request.get(`${BASE_URL}/export`, {
    params,
    responseType: 'blob'
  })
}

// Download Template
export function downloadSupplierTemplate() {
  return request.get(`${BASE_URL}/template`, {
    responseType: 'blob'
  })
}

// Import
export function importSuppliers(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<void>(`${BASE_URL}/import`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// Get All Suppliers (for selection)
export function getAllSuppliers() {
  return request.get<Supplier[]>(`${BASE_URL}/all`)
}

// Check Code Unique
export function checkSupplierCodeUnique(code: string, id?: number) {
  return request.get<boolean>(`${BASE_URL}/check-code`, {
    params: { code, id }
  })
}
