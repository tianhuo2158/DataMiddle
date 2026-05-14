import request from '@/utils/request'
import type { Department } from '@/types/system'

/**
 * 获取部门树
 */
export function getDeptTree() {
  return request<Department[]>({
    url: '/system/dept/tree',
    method: 'get'
  })
}

/**
 * 获取所有启用的部门列表
 */
export function getActiveDeptList() {
  return request<Department[]>({
    url: '/system/dept/active-list',
    method: 'get'
  })
}

/**
 * 根据ID查询部门
 */
export function getDeptById(id: number) {
  return request<Department>({
    url: `/system/dept/get/${id}`,
    method: 'get'
  })
}

/**
 * 创建部门
 */
export function createDept(data: Department) {
  return request<void>({
    url: '/system/dept/create',
    method: 'post',
    data
  })
}

/**
 * 更新部门
 */
export function updateDept(data: Department) {
  return request<void>({
    url: '/system/dept/update',
    method: 'put',
    data
  })
}

/**
 * 删除部门
 */
export function deleteDept(id: number) {
  return request<void>({
    url: `/system/dept/delete/${id}`,
    method: 'delete'
  })
}
