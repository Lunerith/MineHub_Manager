// 引入依赖
import { request } from '@/utils'
import type { ApiResponse, InstanceCreate, InstanceDetail, InstanceListItem, InstanceRuntime, InstanceSave } from '@/types'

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

// 查询实例运行信息
export function getInstanceRuntime(id: string) {
  return request.get<ApiResponse<InstanceRuntime>>(`/api/instances/${encodeURIComponent(id)}/runtime`)
}

// 控制实例运行状态
export function controlInstance(id: string, action: 'start' | 'stop' | 'restart') {
  return request.post<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}/${action}`)
}

// 向实例发送控制台命令
export function sendInstanceCommand(id: string, command: string) {
  return request.post<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}/commands`, { command })
}
