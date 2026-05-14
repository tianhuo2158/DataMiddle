import request from '../request'

export interface CartItem {
  id?: number
  userId?: number
  storeId?: number
  productId: number
  productName?: string
  productImage?: string
  specification?: string
  price?: number
  quantity: number
  selected?: number
  createTime?: string
}

// 查询购物车列表
export const getCartList = () =>
  request({ url: '/mall/cart/list', method: 'get' })

// 添加到购物车
export const addToCart = (data: CartItem) =>
  request({ url: '/mall/cart/add', method: 'post', data })

// 更新数量
export const updateQuantity = (id: number, quantity: number) =>
  request({ url: `/mall/cart/update-quantity/${id}`, method: 'put', params: { quantity } })

// 删除购物车项
export const deleteCartItem = (id: number) =>
  request({ url: `/mall/cart/delete/${id}`, method: 'delete' })

// 清空购物车
export const clearCart = () =>
  request({ url: '/mall/cart/clear', method: 'delete' })

// 勾选/全选
export const selectItems = (cartItemIds: number[] | null, selected: number) =>
  request({
    url: '/mall/cart/select',
    method: 'put',
    params: { cartItemIds: cartItemIds?.join(',') || null, selected }
  })

// 获取购物车数量
export const getCartCount = () =>
  request({ url: '/mall/cart/count', method: 'get' })
