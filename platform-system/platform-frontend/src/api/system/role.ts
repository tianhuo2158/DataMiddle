import request from '@/utils/request'
import type { ApiResponse, Role, RoleQueryParams, PageResult } from '@/types'

/**
 * Role Management API
 */

// Get role page list
export const getRolePage = (params: RoleQueryParams): Promise<ApiResponse<PageResult<Role>>> => {
  return request({
    url: '/system/role/page',
    method: 'get',
    params
  })
}

// Create role
export const createRole = (data: Role): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/role/create',
    method: 'post',
    data
  })
}

// Update role
export const updateRole = (data: Role): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/role/update',
    method: 'put',
    data
  })
}

// Delete role
export const deleteRole = (id: number): Promise<ApiResponse<null>> => {
  return request({
    url: `/system/role/delete/${id}`,
    method: 'delete'
  })
}

// Get active role list (for dropdown)
export const getActiveRoleList = (): Promise<ApiResponse<Role[]>> => {
  return request({
    url: '/system/role/active-list',
    method: 'get'
  })
}

// Assign permissions to role
export const assignPermissions = (data: { roleId: number; permissionIds: number[] }): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/role/assign-permissions',
    method: 'post',
    data
  })
}

// Get role's permission IDs
export const getRolePermissionIds = (roleId: number): Promise<ApiResponse<number[]>> => {
  return request({
    url: `/system/role/permission-ids/${roleId}`,
    method: 'get'
  })
}

// Batch delete roles
export const batchDeleteRole = (ids: number[]): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/role/batch-delete',
    method: 'delete',
    data: { ids }
  })
}

// Get active permission list (for dropdown)
export const getActivePermissionList = (): Promise<ApiResponse<any[]>> => {
  return request({
    url: '/system/permission/active-list',
    method: 'get'
  })
}

export default {
  getRolePage,
  createRole,
  updateRole,
  deleteRole,
  batchDeleteRole,
  getActiveRoleList,
  assignPermissions,
  getRolePermissionIds,
  getActivePermissionList
}
