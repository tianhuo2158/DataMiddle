import request from '../request'

// 优惠券模板列表（分页）
export const getCouponTemplatePage = (params: {
  pageNum?: number
  pageSize?: number
  couponName?: string
  couponType?: string
  status?: number
}) => request({ url: '/mall/coupon-template/page', method: 'get', params })

// 新增优惠券模板
export const createCouponTemplate = (data: any) =>
  request({ url: '/mall/coupon-template', method: 'post', data })

// 编辑优惠券模板
export const updateCouponTemplate = (id: number, data: any) =>
  request({ url: `/mall/coupon-template/${id}`, method: 'put', data })

// 删除优惠券模板
export const deleteCouponTemplate = (id: number) =>
  request({ url: `/mall/coupon-template/${id}`, method: 'delete' })

// 发放优惠券
export const issueCoupon = (couponId: number, userIds: number[]) =>
  request({ url: `/mall/coupon-template/${couponId}/issue`, method: 'post', data: { userIds } })

// 用户优惠券列表
export const getUserCouponPage = (params: {
  pageNum?: number
  pageSize?: number
  userId?: number
  status?: number
  couponId?: number
}) => request({ url: '/mall/my-coupon/admin-page', method: 'get', params })
