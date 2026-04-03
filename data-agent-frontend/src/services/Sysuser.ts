import request from '@/utils/request'

/**
 * 用户管理相关接口
 */

// 用户类型定义
export interface User {
  id?: number
  username: string
  password?: string
  email?: string
  phone?: string
  status?: number // 0: 禁用, 1: 启用
  createTime?: string
  updateTime?: string
  avatar?: string
}

// 分页查询参数
export interface UserQueryParams {
  pageNum?: number
  pageSize?: number
  username?: string
}

// 分页响应数据结构
export interface UserPageData {
  records: User[]
  total: number
  current: number
  size: number
}

// 通用响应数据结构
export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

/**
 * 分页查询用户列表
 * @param params 查询参数
 * @returns 用户分页数据
 */
export function getUserList(params: UserQueryParams) {
  return request.get<ApiResponse<UserPageData>>('/user/list',{
     params
  } )
}

/**
 * 获取单个用户详情
 * @param id 用户ID
 * @returns 用户详情
 */
export function getUserById(id: number | string) {
  return request.get<ApiResponse<User>>(`/user/${id}`)
}

/**
 * 创建新用户
 * @param data 用户数据
 * @returns 操作结果
 */
export function createUser(data: User) {
  return request.post<ApiResponse<User>>('/user', data)
}

/**
 * 更新用户信息
 * @param data 用户数据
 * @returns 操作结果
 */
export function updateUser(data: User) {
  return request.put<ApiResponse<User>>('/user/update/id', data)
}

/**
 * 删除单个用户
 * @param id 用户ID
 * @returns 操作结果
 */
export function deleteUser(id: number | string) {
  return request.delete<ApiResponse<any>>(`/user/${id}`)
}

/**
 * 删除用户，可以批量删除
 * @param ids 用户ID数组
 * @returns 操作结果
 */
export function batchDeleteUsers(ids: number[]) {
  return request.delete<ApiResponse<any>>('/user/batch', { data: ids })
}

/**
 * 修改用户状态
 * @param id 用户ID
 * @returns 操作结果
 */
export function updateUserStatus(id: number | string) {
  return request.patch<ApiResponse<any>>(`/user/${id}/status`)
}

/**
 * 查询用户角色权限
 */
export function getUserRoles(id: number | string) {
  return request.get<ApiResponse<User>>(`/user/${id}/roles`)
}


/**
 * 查询用户角色权限
 */
export function getUserCount() {
  return request.get<ApiResponse<User>>(`/user/count`)
}

