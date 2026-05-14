import request from '@/utils/request'
import type { Menu } from '@/types/system'

/**
 * 获取菜单树
 */
export function getMenuTree() {
  return request<Menu[]>({
    url: '/system/menu/tree',
    method: 'get'
  })
}

/**
 * 获取所有菜单列表
 */
export function getAllMenuList() {
  return request<Menu[]>({
    url: '/system/menu/list',
    method: 'get'
  })
}

/**
 * 根据用户ID获取菜单树
 */
export function getMenuTreeByUserId(userId: number) {
  return request<Menu[]>({
    url: `/system/menu/tree/user/${userId}`,
    method: 'get'
  })
}

/**
 * 根据ID查询菜单
 */
export function getMenuById(id: number) {
  return request<Menu>({
    url: `/system/menu/get/${id}`,
    method: 'get'
  })
}

/**
 * 创建菜单
 */
export function createMenu(data: Menu) {
  return request<void>({
    url: '/system/menu/create',
    method: 'post',
    data
  })
}

/**
 * 更新菜单
 */
export function updateMenu(data: Menu) {
  return request<void>({
    url: '/system/menu/update',
    method: 'put',
    data
  })
}

/**
 * 删除菜单
 */
export function deleteMenu(id: number) {
  return request<void>({
    url: `/system/menu/delete/${id}`,
    method: 'delete'
  })
}
