import request from '@/utils/request'
import type {
  MallProductList,
  MallProductDetail,
  MallCart,
  MallOrder,
  MallMember,
  WxLoginRequest,
  WxLoginResponse,
  PageResult
} from '@/types'

// ==================== 认证登录 ====================

/**
 * 微信小程序登录
 */
export function wxLogin(data: WxLoginRequest) {
  return request<WxLoginResponse>({
    url: '/mall/auth/wx-login',
    method: 'post',
    data
  })
}

/**
 * 刷新Token
 */
export function refreshToken(refreshToken: string) {
  return request<WxLoginResponse>({
    url: '/mall/auth/refresh-token',
    method: 'post',
    params: { refreshToken }
  })
}

/**
 * 登出
 */
export function logout() {
  return request<void>({
    url: '/mall/auth/logout',
    method: 'post'
  })
}

// ==================== 商品管理 ====================

/**
 * 商品列表（分页）
 */
export function getProductList(params: {
  current?: number
  size?: number
  keyword?: string
}) {
  return request<PageResult<MallProductList>>({
    url: '/mall/product/list',
    method: 'get',
    params
  })
}

/**
 * 商品详情
 */
export function getProductDetail(id: number) {
  return request<MallProductDetail>({
    url: `/mall/product/${id}`,
    method: 'get'
  })
}

/**
 * 热门商品
 */
export function getHotProducts(limit: number = 10) {
  return request<MallProductList[]>({
    url: '/mall/product/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 新品推荐
 */
export function getNewProducts(limit: number = 10) {
  return request<MallProductList[]>({
    url: '/mall/product/new',
    method: 'get',
    params: { limit }
  })
}

/**
 * 搜索商品
 */
export function searchProducts(keyword: string, limit: number = 20) {
  return request<MallProductList[]>({
    url: '/mall/product/search',
    method: 'get',
    params: { keyword, limit }
  })
}

/**
 * 商品分类列表
 */
export function getCategories() {
  return request<string[]>({
    url: '/mall/product/categories',
    method: 'get'
  })
}

/**
 * 根据商品类型查询
 */
export function getProductsByType(productType: number, limit: number = 20) {
  return request<MallProductList[]>({
    url: `/mall/product/by-type/${productType}`,
    method: 'get',
    params: { limit }
  })
}

/**
 * 批量查询商品
 */
export function batchGetProducts(ids: number[]) {
  return request<MallProductDetail[]>({
    url: '/mall/product/batch',
    method: 'post',
    data: ids
  })
}

// ==================== 购物车管理 ====================

/**
 * 添加商品到购物车
 */
export function addToCart(data: Partial<MallCart>) {
  return request<void>({
    url: '/mall/cart/add',
    method: 'post',
    data
  })
}

/**
 * 更新购物车数量
 */
export function updateCartQuantity(id: number, quantity: number) {
  return request<void>({
    url: `/mall/cart/update-quantity/${id}`,
    method: 'put',
    params: { quantity }
  })
}

/**
 * 删除购物车商品
 */
export function deleteCartItem(id: number) {
  return request<void>({
    url: `/mall/cart/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 查询用户购物车
 */
export function getCartList() {
  return request<MallCart[]>({
    url: '/mall/cart/list',
    method: 'get'
  })
}

/**
 * 获取购物车数量
 */
export function getCartCount() {
  return request<number>({
    url: '/mall/cart/count',
    method: 'get'
  })
}

/**
 * 清空购物车
 */
export function clearCart() {
  return request<void>({
    url: '/mall/cart/clear',
    method: 'delete'
  })
}

/**
 * 勾选/全选商品
 */
export function selectCartItems(data: {
  userId: number
  cartItemIds?: number[]
  selected: number
}) {
  return request<void>({
    url: '/mall/cart/select',
    method: 'put',
    params: data
  })
}

// ==================== 订单管理 ====================

/**
 * 创建订单
 */
export function createOrder(data: {
  cartItemIds: number[]
  userCouponId?: number
  usePoints?: number
  addressInfo: {
    receiverName: string
    receiverPhone: string
    receiverProvince?: string
    receiverCity?: string
    receiverDistrict?: string
    receiverAddress: string
  }
  remark?: string
}) {
  return request<MallOrder>({
    url: '/mall/order/create',
    method: 'post',
    data
  })
}

/**
 * 查询用户所有订单
 */
export function getOrderList(status?: string) {
  return request<MallOrder[]>({
    url: '/mall/order/list',
    method: 'get',
    params: { status }
  })
}

/**
 * 分页查询订单
 */
export function getOrderPage(params: {
  current?: number
  size?: number
  status?: string
}) {
  return request<PageResult<MallOrder>>({
    url: '/mall/order/page',
    method: 'get',
    params
  })
}

/**
 * 查询订单详情
 */
export function getOrderDetail(orderNo: string) {
  return request<Record<string, any>>({
    url: `/mall/order/detail/${orderNo}`,
    method: 'get'
  })
}

/**
 * 取消订单
 */
export function cancelOrder(orderNo: string, cancelReason?: string) {
  return request<void>({
    url: `/mall/order/cancel/${orderNo}`,
    method: 'put',
    params: { cancelReason }
  })
}

/**
 * 确认支付
 */
export function confirmPay(orderNo: string) {
  return request<void>({
    url: `/mall/order/confirm-pay/${orderNo}`,
    method: 'put'
  })
}

/**
 * 完成订单
 */
export function completeOrder(orderNo: string) {
  return request<void>({
    url: `/mall/order/complete/${orderNo}`,
    method: 'put'
  })
}
