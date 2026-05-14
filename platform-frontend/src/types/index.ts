// Global Type Definitions

export interface LoginForm {
  username: string
  password: string
}

export interface UserInfo {
  id: number
  username: string
  realName: string
  email: string
  mobile?: string
  avatar?: string
  deptId?: number
  roles?: string[]
  permissions?: string[]
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageParams {
  pageNum: number
  pageSize: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}
