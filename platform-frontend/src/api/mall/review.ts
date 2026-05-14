import request from '../request'

// 商品评价列表（分页）
export const getReviewPage = (params: {
  pageNum?: number
  pageSize?: number
  productId?: number
  userId?: number
  rating?: number
  status?: number
  hasReply?: boolean
}) => request({ url: '/mall/review/page', method: 'get', params })

// 评价详情
export const getReviewDetail = (id: number) =>
  request({ url: `/mall/review/${id}`, method: 'get' })

// 回复评价
export const replyReview = (id: number, replyContent: string) =>
  request({ url: `/mall/review/${id}/reply`, method: 'post', data: { replyContent } })

// 审核评价（显示/隐藏）
export const toggleReviewVisible = (id: number, visible: boolean) =>
  request({ url: `/mall/review/${id}/visible`, method: 'put', data: { visible } })

// 删除评价
export const deleteReview = (id: number) =>
  request({ url: `/mall/review/${id}`, method: 'delete' })

// 评价统计（评分分布等）
export const getReviewStats = (productId?: number) =>
  request({ url: '/mall/review/stats', method: 'get', params: { productId } })
