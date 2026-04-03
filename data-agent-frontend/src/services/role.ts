import request from '@/utils/request'

/**
 * 角色管理相关接口
 */

// 角色类型定义
export interface Role {
  id?: number
  roleName: string
  roleCode?: string
  description?: string
  dataScope?: number
  status?: number // 0: 禁用, 1: 启用
  createTime?: string
  updateTime?: string
}

// 分页查询参数
export interface RoleQueryParams {
  pageNum?: number
  pageSize?: number
  roleName?: string
}

// 分页响应数据结构
export interface RolePageData {
  records: Role[]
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
 * 分页查询角色列表
 * @param params 查询参数
 * @returns 角色分页数据
 */
export function getRoleList(params: RoleQueryParams) {
  return request.get<ApiResponse<RolePageData>>('/role/list', {
    params
  })
}

/**
 * 获取单个角色详情
 * @param id 角色ID
 * @returns 角色详情
 */
export function getRoleById(id: number | string) {
  return request.get<ApiResponse<Role>>(`/role/${id}`)
}

/**
 * 创建新角色
 * @param data 角色数据
 * @returns 操作结果
 */
export function createRole(data: Role) {
  return request.post<ApiResponse<Role>>('/role', data)
}

/**
 * 更新角色信息
 * @param data 角色数据
 * @returns 操作结果
 */
export function updateRole(data: Role) {
  return request.put<ApiResponse<Role>>('/role', data)
}

/**
 * 删除单个角色
 * @param id 角色ID
 * @returns 操作结果
 */
export function deleteRole(id: number | string) {
  return request.delete<ApiResponse<any>>(`/role/${id}`)
}

/**
 * 删除角色，可以批量删除
 * @param ids 角色ID数组
 * @returns 操作结果
 */
export function batchDeleteRoles(ids: number[]) {
  return request.delete<ApiResponse<any>>('/role/batch', { data: ids })
}

/**
 * 修改角色状态
 * @param id 角色ID
 * @returns 操作结果
 */
export function updateRoleStatus(id: number | string) {
  return request.patch<ApiResponse<any>>(`/role/${id}/status`)
}

/**
 * 获取所有角色详情
 * @returns 角色列表
 */
export function getAllRoleList() {
  return request.get<ApiResponse<Role[]>>(`/role/listall`)
}