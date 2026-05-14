import request from '../utils/request'

// 商品分页列表
export const getProductList = (params: { current?: number; size?: number; keyword?: string }) =>
  request({ url: `/mall/product/list`, data: params })

// 商品详情
export const getProductDetail = (id: number) =>
  request({ url: `/mall/product/${id}` })

// 热门商品
export const getHotProducts = (limit: number = 10) =>
  request({ url: `/mall/product/hot?limit=${limit}`, showLoading: false })

// 新品推荐
export const getNewProducts = (limit: number = 10) =>
  request({ url: `/mall/product/new?limit=${limit}`, showLoading: false })

// 关键词搜索
export const searchProducts = (keyword: string, limit: number = 20) =>
  request({ url: `/mall/product/search?keyword=${keyword}&limit=${limit}` })

// 商品分类
export const getCategories = () =>
  request({ url: '/mall/product/categories', showLoading: false })

// 按类型查询
export const getProductsByType = (productType: number, limit: number = 20) =>
  request({ url: `/mall/product/by-type/${productType}?limit=${limit}` })
