import request from '../utils/request'

// 添加购物车
export const addToCart = (data: { productId: number; quantity: number; specification?: string }) =>
  request({ url: '/mall/cart/add', method: 'POST', data })

// 更新购物车数量
export const updateCartQuantity = (id: number, quantity: number) =>
  request({ url: `/mall/cart/update-quantity/${id}?quantity=${quantity}`, method: 'PUT' })

// 删除购物车商品
export const deleteCartItem = (id: number) =>
  request({ url: `/mall/cart/delete/${id}`, method: 'DELETE' })

// 购物车列表
export const getCartList = () =>
  request({ url: '/mall/cart/list', showLoading: false })

// 购物车数量
export const getCartCount = () =>
  request({ url: '/mall/cart/count', showLoading: false })

// 清空购物车
export const clearCart = () =>
  request({ url: '/mall/cart/clear', method: 'DELETE' })

// 勾选/全选购物车商品
export const selectCartItems = (params: { userId?: number; cartItemIds?: string; selected: number }) =>
  request({ url: '/mall/cart/select', method: 'PUT', data: params })
