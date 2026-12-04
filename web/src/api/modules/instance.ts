// 引入依赖
import { request } from '@/utils'
import type { ApiResponse, Instance, InstanceCreate, InstanceLogSnapshot, InstanceSave } from '@/types'

// 查询实例列表
export function getInstances() {
  return request.get<ApiResponse<Instance[]>>('/api/instances')
}

// 查询实例详情
export function getInstance(id: string) {
  return request.get<ApiResponse<Instance>>(`/api/instances/${encodeURIComponent(id)}`)
}

// 查询实例日志快照或指定序号后的日志
export function getInstanceLogs(id: string, cursor?: { generation: string, after: string }) {
  return request.get<ApiResponse<InstanceLogSnapshot>>(`/api/instances/${encodeURIComponent(id)}/logs`, { params: cursor })
}

// 创建实例
export function createInstance(data: InstanceCreate) {
  return request.post<ApiResponse<Instance>>('/api/instances', data)
}

// 更新实例配置
export function updateInstance(id: string, data: InstanceSave) {
  return request.put<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}`, data)
}

// 删除实例
export function deleteInstance(id: string) {
  return request.delete<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}`)
}


// 控制实例运行状态
export function controlInstance(id: string, action: 'start' | 'stop' | 'restart') {
  return request.post<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}/${action}`)
}

// 向实例发送控制台命令
export function sendInstanceCommand(id: string, command: string) {
  return request.post<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}/commands`, { command })
}
