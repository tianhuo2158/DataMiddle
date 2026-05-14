import request from '@/utils/request'
import type { ApiResponse, Menu } from '@/types'

/**
 * Menu Management API
 */

// Get menu tree
export const getMenuTree = (): Promise<ApiResponse<Menu[]>> => {
  return request({
    url: '/system/menu/tree',
    method: 'get'
  })
}

// Get all menu list
export const getAllMenuList = (): Promise<ApiResponse<Menu[]>> => {
  return request({
    url: '/system/menu/list',
    method: 'get'
  })
}

// Get menu by ID
export const getMenuById = (id: number): Promise<ApiResponse<Menu>> => {
  return request({
    url: `/system/menu/get/${id}`,
    method: 'get'
  })
}

// Create menu
export const createMenu = (data: Menu): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/menu/create',
    method: 'post',
    data
  })
}

// Update menu
export const updateMenu = (data: Menu): Promise<ApiResponse<null>> => {
  return request({
    url: '/system/menu/update',
    method: 'put',
    data
  })
}

// Delete menu
export const deleteMenu = (id: number): Promise<ApiResponse<null>> => {
  return request({
    url: `/system/menu/delete/${id}`,
    method: 'delete'
  })
}

// Get menu tree by user ID
export const getMenuTreeByUserId = (userId: number): Promise<ApiResponse<Menu[]>> => {
  return request({
    url: `/system/menu/tree/user/${userId}`,
    method: 'get'
  })
}

export default {
  getMenuTree,
  getAllMenuList,
  getMenuById,
  createMenu,
  updateMenu,
  deleteMenu,
  getMenuTreeByUserId
}
