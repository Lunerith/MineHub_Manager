// 引入依赖
import { request } from '@/utils'
import type { ApiResponse, Instance, InstanceAction, InstanceCreate, InstanceProperties, InstanceSave } from '@/types'

// 查询实例列表
export function getInstances() {
  return request.get<ApiResponse<Instance[]>>('/api/instances')
}

// 查询实例详情
export function getInstance(id: string) {
  return request.get<ApiResponse<Instance>>(`/api/instances/${encodeURIComponent(id)}`)
}

// 创建实例
export function createInstance(data: InstanceCreate) {
  return request.post<ApiResponse<boolean>>('/api/instances', data)
}

// 更新实例配置
export function updateInstance(id: string, data: InstanceSave) {
  return request.put<ApiResponse<boolean>>(`/api/instances/${encodeURIComponent(id)}`, data)
}

// 删除实例
export function deleteInstance(id: string) {
  return request.delete<ApiResponse<boolean>>(`/api/instances/${encodeURIComponent(id)}`)
}

// 读取配置文件
export function getInstanceProperties(id: string) {
  return request.get<ApiResponse<InstanceProperties[]>>(`/api/instances/${encodeURIComponent(id)}/properties`)
}

// 更新实例配置文件
export function updateInstanceProperties(id: string, updates: Record<string, string>) {
  return request.put<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}/properties`, updates)
}

// 控制实例运行状态
export function controlInstance(id: string, action: InstanceAction) {
  return request.post<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}/${action}`)
}
