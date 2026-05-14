import request from '@/utils/request'
import type {
  LogisticsCompany,
  LogisticsTrack,
  LogisticsTraceDetail,
  DeliveryReceipt,
  SalesDelivery,
  PageResult
} from '@/types'

// ==================== 物流公司管理 ====================

/**
 * 获取启用的物流公司列表
 */
export function getEnabledCompanies() {
  return request<LogisticsCompany[]>({
    url: '/logistics/company/list',
    method: 'get'
  })
}

/**
 * 分页查询物流公司
 */
export function getCompanyPage(params: {
  current?: number
  size?: number
  companyName?: string
}) {
  return request<PageResult<LogisticsCompany>>({
    url: '/logistics/company/page',
    method: 'get',
    params
  })
}

/**
 * 获取物流公司详情
 */
export function getCompanyDetail(id: number) {
  return request<LogisticsCompany>({
    url: `/logistics/company/${id}`,
    method: 'get'
  })
}

// ==================== 物流跟踪管理 ====================

/**
 * 查询物流轨迹（实时）
 */
export function queryTrack(data: {
  trackingNo: string
  companyCode: string
}) {
  return request<LogisticsTrack>({
    url: '/api/logistics/track/query',
    method: 'post',
    data
  })
}

/**
 * 查询物流轨迹（缓存）
 */
export function getTrackByNo(trackingNo: string) {
  return request<LogisticsTrack>({
    url: `/api/logistics/track/${trackingNo}`,
    method: 'get'
  })
}

/**
 * 根据出库单查询物流
 */
export function getTrackByDelivery(deliveryId: number) {
  return request<LogisticsTrack>({
    url: `/api/logistics/track/delivery/${deliveryId}`,
    method: 'get'
  })
}

/**
 * 刷新物流轨迹
 */
export function refreshTrack(trackingNo: string) {
  return request<string>({
    url: `/api/logistics/track/refresh/${trackingNo}`,
    method: 'post'
  })
}

/**
 * 批量刷新物流
 */
export function batchRefreshTracks() {
  return request<number>({
    url: '/api/logistics/track/batch-refresh',
    method: 'post'
  })
}

/**
 * 订阅物流推送
 */
export function subscribeTrack(data: {
  trackingNo: string
  companyCode: string
}) {
  return request<string>({
    url: '/api/logistics/track/subscribe',
    method: 'post',
    data
  })
}

/**
 * 测试接口（模拟数据）
 */
export function testTrack(trackingNo: string) {
  return request<LogisticsTrack>({
    url: `/api/logistics/track/test/${trackingNo}`,
    method: 'get'
  })
}

// ==================== 销售发货管理 ====================

/**
 * 根据出库单创建发货单
 */
export function createDeliveryFromOutbound(outboundId: number) {
  return request<number>({
    url: '/sales/delivery/create-from-outbound',
    method: 'post',
    params: { outboundId }
  })
}

/**
 * 发货确认（录入物流信息）
 */
export function confirmShipment(data: {
  deliveryId: number
  logisticsCompany: string
  logisticsNo: string
  logisticsCode: string
}) {
  return request<void>({
    url: '/sales/delivery/confirm-shipment',
    method: 'post',
    data
  })
}

/**
 * 签收确认
 */
export function confirmReceive(data: {
  deliveryId: number
  confirmUser?: string
}) {
  return request<void>({
    url: '/sales/delivery/confirm-receive',
    method: 'post',
    data
  })
}

/**
 * 根据订单查询发货单
 */
export function getDeliveryByOrder(orderId: number) {
  return request<SalesDelivery[]>({
    url: '/sales/delivery/list-by-order',
    method: 'get',
    params: { orderId }
  })
}

/**
 * 获取发货单详情
 */
export function getDeliveryDetail(id: number) {
  return request<Record<string, any>>({
    url: `/sales/delivery/detail/${id}`,
    method: 'get'
  })
}

/**
 * 取消发货单
 */
export function cancelDelivery(id: number) {
  return request<void>({
    url: `/sales/delivery/cancel/${id}`,
    method: 'post'
  })
}

/**
 * 查询所有发货单
 */
export function getAllDeliveries() {
  return request<SalesDelivery[]>({
    url: '/sales/delivery/list',
    method: 'get'
  })
}
