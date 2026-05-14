import axios from 'axios'

const BASE = '/api/mall/store'

// 分页查询门店列表
export const getStorePage = (params: {
  pageNum?: number
  pageSize?: number
  storeName?: string
  storeType?: string
  status?: number | string
}) => axios.get(`${BASE}/page`, { params })

// 查询所有启用门店（下拉选项）
export const getStoreList = () => axios.get(`${BASE}/list`)

// 查询门店详情
export const getStoreById = (id: number) => axios.get(`${BASE}/${id}`)

// 创建门店
export const createStore = (data: any) => axios.post(`${BASE}/create`, data)

// 更新门店
export const updateStore = (id: number, data: any) => axios.put(`${BASE}/${id}`, data)

// 启用/停用门店
export const toggleStoreStatus = (id: number, status: number) =>
  axios.put(`${BASE}/${id}/status`, null, { params: { status } })

// 删除门店
export const deleteStore = (id: number) => axios.delete(`${BASE}/${id}`)
