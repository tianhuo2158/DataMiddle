import request from '@/utils/request'
import type { Permission } from '@/types/system'

// 分页查询参数
export interface PermissionPageParams {
  current: number
  size: number
  permissionName?: string
  permissionCode?: string
  status?: number
}

// 分页查询响应
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/**
 * 分页查询权限
 */
export function getPermissionPage(params: PermissionPageParams) {
  return request<PageResult<Permission>>({
    url: '/system/permission/page',
    method: 'get',
    params
  })
}

/**
 * 获取所有启用的权限列表
 */
export function getActivePermissionList() {
  return request<Permission[]>({
    url: '/system/permission/active-list',
    method: 'get'
  })
}

/**
 * 根据ID查询权限
 */
export function getPermissionById(id: number) {
  return request<Permission>({
    url: `/system/permission/get/${id}`,
    method: 'get'
  })
}

/**
 * 创建权限
 */
export function createPermission(data: Permission) {
  return request<void>({
    url: '/system/permission/create',
    method: 'post',
    data
  })
}

/**
 * 更新权限
 */
export function updatePermission(data: Permission) {
  return request<void>({
    url: '/system/permission/update',
    method: 'put',
    data
  })
}

/**
 * 删除权限
 */
export function deletePermission(id: number) {
  return request<void>({
    url: `/system/permission/delete/${id}`,
    method: 'delete'
  })
}
