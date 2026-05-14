import request from '@/utils/request'
import type { Product, ProductQueryParams, PageResult } from '@/types'

/**
 * Product Management API
 */

// Get product list with pagination
export const getProductPage = (params: ProductQueryParams) => {
  return request.get<PageResult<Product>>('/masterdata/product/page', { params })
}

// Get product by ID
export const getProductById = (id: number) => {
  return request.get<Product>(`/masterdata/product/${id}`)
}

// Get product by code
export const getProductByCode = (productCode: string) => {
  return request.get<Product>(`/masterdata/product/code/${productCode}`)
}

// Create product
export const createProduct = (data: Product) => {
  return request.post<number>('/masterdata/product', data)
}

// Update product
export const updateProduct = (data: Product) => {
  return request.put<boolean>('/masterdata/product', data)
}

// Delete product
export const deleteProduct = (id: number) => {
  return request.delete<boolean>(`/masterdata/product/${id}`)
}

// Batch delete products
export const batchDeleteProducts = (ids: number[]) => {
  return request.delete<boolean>('/masterdata/product/batch', { data: ids })
}

// Batch update product status
export const batchUpdateStatus = (ids: number[], status: number) => {
  return request.put<boolean>('/masterdata/product/batch/status', ids, { 
    params: { status } 
  })
}

// Batch update product category
export const batchUpdateCategory = (ids: number[], category: string) => {
  return request.put<boolean>('/masterdata/product/batch/category', ids, { 
    params: { category } 
  })
}

// Get products by price range
export const getProductsByPriceRange = (params: {
  current: number
  size: number
  minPrice?: number
  maxPrice?: number
}) => {
  return request.get<PageResult<Product>>('/masterdata/product/price-range', { params })
}

// Get products by legal entity
export const getProductsByLegalEntity = (legalEntityId: number, params: {
  current: number
  size: number
}) => {
  return request.get<PageResult<Product>>(
    `/masterdata/product/legal-entity/${legalEntityId}`, 
    { params }
  )
}

// Statistics APIs
export const getStatisticsByCategory = () => {
  return request.get<Record<string, number>>('/masterdata/product/statistics/category')
}

export const getStatisticsByType = () => {
  return request.get<Record<string, number>>('/masterdata/product/statistics/type')
}

export const getStatisticsByStatus = () => {
  return request.get<Record<string, number>>('/masterdata/product/statistics/status')
}

// Export products
export const exportProducts = (params?: {
  productName?: string
  productType?: string
  status?: number
}) => {
  return request.get('/masterdata/product/export', { 
    params,
    responseType: 'blob'
  })
}

// Download import template
export const downloadTemplate = () => {
  return request.get('/masterdata/product/template', {
    responseType: 'blob'
  })
}

// Import products
export const importProducts = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<string>('/masterdata/product/import', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export default {
  getProductPage,
  getProductById,
  getProductByCode,
  createProduct,
  updateProduct,
  deleteProduct,
  batchDeleteProducts,
  batchUpdateStatus,
  batchUpdateCategory,
  getProductsByPriceRange,
  getProductsByLegalEntity,
  getStatisticsByCategory,
  getStatisticsByType,
  getStatisticsByStatus,
  exportProducts,
  downloadTemplate,
  importProducts
}
