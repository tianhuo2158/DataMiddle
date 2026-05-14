import request from '@/utils/request'
import type { ApiResponse, Department } from '@/types'

/**
 * Department Management API
 */

// Get department tree
export const getDeptTree = (): Promise<ApiResponse<Department[]>> => {
  return request({
    url: '/system/dept/tree',
    method: 'get'
  })
}

// Get active department list (for dropdown)
export const getActiveDeptList = (): Promise<ApiResponse<Department[]>> => {
  return request({
    url: '/system/dept/active-list',
    method: 'get'
  })
}

// Get department by ID
export const getDeptById = (id: number): Promise<ApiResponse<Department>> => {
  return request({
    url: `/system/dept/get/${id}`,
    method: 'get'
  })
}

// Create department
export const createDept = (data: Department): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/dept/create',
    method: 'post',
    data
  })
}

// Update department
export const updateDept = (data: Department): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/dept/update',
    method: 'put',
    data
  })
}

// Delete department
export const deleteDept = (id: number): Promise<ApiResponse<null>> => {
  return request({
    url: `/system/dept/delete/${id}`,
    method: 'delete'
  })
}

export default {
  getDeptTree,
  getActiveDeptList,
  getDeptById,
  createDept,
  updateDept,
  deleteDept
}
