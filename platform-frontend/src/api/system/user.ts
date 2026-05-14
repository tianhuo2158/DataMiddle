import request from '../../utils/request'

// 用户分页查询
export const getUserPage = (params: any) => {
  return request({
    url: '/system/user/page',
    method: 'get',
    params
  })
}

// 新增用户
export const createUser = (data: any) => {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

// 更新用户
export const updateUser = (data: any) => {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

// 删除用户
export const deleteUser = (id: number) => {
  return request({
    url: `/system/user/${id}`,
    method: 'delete'
  })
}

// 批量删除
export const batchDeleteUser = (ids: number[]) => {
  return request({
    url: '/system/user/batch',
    method: 'delete',
    data: ids
  })
}

// 修改用户状态
export const updateUserStatus = (id: number, status: number) => {
  return request({
    url: `/system/user/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// 重置密码
export const resetPassword = (userId: number, newPassword: string) => {
  return request({
    url: '/system/user/reset-password',
    method: 'put',
    data: { userId, newPassword }
  })
}

// 分配角色
export const assignRoles = (userId: number, roleIds: number[]) => {
  return request({
    url: '/system/user/assign-roles',
    method: 'post',
    data: { userId, roleIds }
  })
}

// 获取用户的角色ID列表
export const getUserRoleIds = (userId: number) => {
  return request({
    url: `/system/user/role-ids/${userId}`,
    method: 'get'
  })
}
