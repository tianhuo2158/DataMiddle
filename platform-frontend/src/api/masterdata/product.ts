import request from '@/utils/request'
import type { Product } from '@/types/system'

// 分页查询参数
export interface ProductPageParams {
  current: number
  size: number
  productName?: string
  productType?: number
  status?: number
}

// 分页查询响应
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/**
 * 分页查询商品
 */
export function getProductPage(params: ProductPageParams) {
  return request<PageResult<Product>>({
    url: '/masterdata/product/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询商品
 */
export function getProductById(id: number) {
  return request<Product>({
    url: `/masterdata/product/${id}`,
    method: 'get'
  })
}

/**
 * 根据商品编码查询
 */
export function getProductByCode(productCode: string) {
  return request<Product>({
    url: `/masterdata/product/code/${productCode}`,
    method: 'get'
  })
}

/**
 * 创建商品
 */
export function createProduct(data: Product) {
  return request<number>({
    url: '/masterdata/product',
    method: 'post',
    data
  })
}

/**
 * 更新商品
 */
export function updateProduct(data: Product) {
  return request<boolean>({
    url: '/masterdata/product',
    method: 'put',
    data
  })
}

/**
 * 删除商品
 */
export function deleteProduct(id: number) {
  return request<boolean>({
    url: `/masterdata/product/${id}`,
    method: 'delete'
  })
}
