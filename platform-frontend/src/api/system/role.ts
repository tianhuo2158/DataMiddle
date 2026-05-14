import request from '../../utils/request'

// 角色分页查询
export const getRolePage = (params: any) => {
  return request({
    url: '/system/role/page',
    method: 'get',
    params
  })
}

// 获取启用的角色列表
export const getActiveRoleList = () => {
  return request({
    url: '/system/role/active-list',
    method: 'get'
  })
}

// 新增角色
export const createRole = (data: any) => {
  return request({
    url: '/system/role/create',
    method: 'post',
    data
  })
}

// 更新角色
export const updateRole = (data: any) => {
  return request({
    url: '/system/role/update',
    method: 'put',
    data
  })
}

// 删除角色
export const deleteRole = (id: number) => {
  return request({
    url: `/system/role/delete/${id}`,
    method: 'delete'
  })
}

// 批量删除角色
export const batchDeleteRole = (ids: number[]) => {
  return request({
    url: '/system/role/batch',
    method: 'delete',
    data: ids
  })
}

// 分配权限
export const assignPermissions = (roleId: number, permissionIds: number[]) => {
  return request({
    url: '/system/role/assign-permissions',
    method: 'post',
    data: {
      roleId,
      permissionIds
    }
  })
}

// 获取角色的权限ID列表
export const getRolePermissionIds = (roleId: number) => {
  return request({
    url: `/system/role/permission-ids/${roleId}`,
    method: 'get'
  })
}

// 获取所有启用的权限列表
export const getActivePermissionList = () => {
  return request({
    url: '/system/permission/active-list',
    method: 'get'
  })
}
