// 引入依赖
import { request } from '@/utils'
import type { ApiResponse, InstanceCreate, InstanceDetail, InstanceListItem, InstanceSave } from '@/types'

// 查询实例列表和详情
export const getInstances = () => request.get<ApiResponse<InstanceListItem[]>>('/api/instances')
export const getInstance = (id: string) => request.get<ApiResponse<InstanceDetail>>(`/api/instances/${encodeURIComponent(id)}`)

// 创建, 更新和删除实例
export const createInstance = (data: InstanceCreate) => request.post<ApiResponse<InstanceDetail>>('/api/instances', data)
export const updateInstance = (id: string, data: InstanceSave) => request.put<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}`, data)
export const deleteInstance = (id: string) => request.delete<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}`)
