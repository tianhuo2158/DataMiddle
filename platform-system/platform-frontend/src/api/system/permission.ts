import request from '@/utils/request'
import type { ApiResponse, Permission, PermissionQueryParams, PageResult } from '@/types'

/**
 * Permission Management API
 */

// Get permission page list
export const getPermissionPage = (params: PermissionQueryParams): Promise<ApiResponse<PageResult<Permission>>> => {
  return request({
    url: '/system/permission/page',
    method: 'get',
    params
  })
}

// Create permission
export const createPermission = (data: Permission): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/permission/create',
    method: 'post',
    data
  })
}

// Update permission
export const updatePermission = (data: Permission): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/permission/update',
    method: 'put',
    data
  })
}

// Delete permission
export const deletePermission = (id: number): Promise<ApiResponse<null>> => {
  return request({
    url: `/system/permission/delete/${id}`,
    method: 'delete'
  })
}

// Get active permission list (for dropdown)
export const getActivePermissionList = (): Promise<ApiResponse<Permission[]>> => {
  return request({
    url: '/system/permission/active-list',
    method: 'get'
  })
}

// Get all permissions (for tree)
export const getAllPermissions = (): Promise<ApiResponse<Permission[]>> => {
  return request({
    url: '/system/permission/list',
    method: 'get'
  })
}

export default {
  getPermissionPage,
  createPermission,
  updatePermission,
  deletePermission,
  getActivePermissionList,
  getAllPermissions
}
