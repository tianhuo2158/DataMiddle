import request from '@/utils/request'
import type { ApiResponse, User, UserQueryParams, PageResult, ResetPasswordRequest, AssignRolesRequest } from '@/types'

/**
 * User Management API
 */

// Get user page list
export const getUserPage = (params: UserQueryParams): Promise<ApiResponse<PageResult<User>>> => {
  return request({
    url: '/system/user/page',
    method: 'get',
    params
  })
}

// Get user by ID
export const getUserById = (id: number): Promise<ApiResponse<User>> => {
  return request({
    url: `/system/user/${id}`,
    method: 'get'
  })
}

// Create user
export const createUser = (data: User): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

// Update user
export const updateUser = (data: User): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

// Delete user
export const deleteUser = (id: number): Promise<ApiResponse<null>> => {
  return request({
    url: `/system/user/${id}`,
    method: 'delete'
  })
}

// Reset password
export const resetPassword = (data: ResetPasswordRequest): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/user/reset-password',
    method: 'put',
    data
  })
}

// Update user status
export const updateUserStatus = (id: number, status: number): Promise<ApiResponse<null>> => {
  return request({
    url: `/system/user/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// Assign roles to user
export const assignRoles = (data: AssignRolesRequest): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/user/assign-roles',
    method: 'post',
    data
  })
}

// Get user's role IDs
export const getUserRoleIds = (userId: number): Promise<ApiResponse<number[]>> => {
  return request({
    url: `/system/user/role-ids/${userId}`,
    method: 'get'
  })
}

// Batch delete users
export const batchDeleteUser = (ids: number[]): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/user/batch-delete',
    method: 'delete',
    data: { ids }
  })
}

export default {
  getUserPage,
  getUserById,
  createUser,
  updateUser,
  deleteUser,
  batchDeleteUser,
  resetPassword,
  updateUserStatus,
  assignRoles,
  getUserRoleIds
}
