import request from '../utils/request'

// 获取会员信息
export const getMemberInfo = () =>
  request({ url: '/mall/member/info' })

// 更新会员信息
export const updateMemberInfo = (data: { nickname?: string; avatar?: string; phone?: string }) =>
  request({ url: '/mall/member/update', method: 'PUT', data })

// 积分明细分页
export const getPointsHistory = (params: { current?: number; size?: number }) =>
  request({ url: '/mall/member/points/history', data: params })

// 收货地址列表
export const getAddressList = () =>
  request({ url: '/mall/member/address/list' })

// 默认地址
export const getDefaultAddress = () =>
  request({ url: '/mall/member/address/default', showLoading: false })

// 添加地址
export const addAddress = (data: object) =>
  request({ url: '/mall/member/address/add', method: 'POST', data })

// 更新地址
export const updateAddress = (data: object) =>
  request({ url: '/mall/member/address/update', method: 'PUT', data })

// 删除地址
export const deleteAddress = (addressId: number) =>
  request({ url: `/mall/member/address/${addressId}`, method: 'DELETE' })

// 设置默认地址
export const setDefaultAddress = (addressId: number) =>
  request({ url: `/mall/member/address/${addressId}/set-default`, method: 'PUT' })
