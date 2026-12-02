// 引入依赖
import { request } from '@/utils'
import type { ApiResponse, InstanceCreate, InstanceDetail, InstanceListItem, InstanceSave } from '@/types'

// 查询实例列表
export function getInstances() {
  return request.get<ApiResponse<InstanceListItem[]>>('/api/instances')
}

// 查询实例详情
export function getInstance(id: string) {
  return request.get<ApiResponse<InstanceDetail>>(`/api/instances/${encodeURIComponent(id)}`)
}

// 创建实例
export function createInstance(data: InstanceCreate) {
  return request.post<ApiResponse<InstanceDetail>>('/api/instances', data)
}

// 更新实例配置
export function updateInstance(id: string, data: InstanceSave) {
  return request.put<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}`, data)
}

// 删除实例
export function deleteInstance(id: string) {
  return request.delete<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}`)
}
