// 引入依赖
import { request } from '@/utils'
import type { ApiResponse } from '@/utils'

// 实例运行状态编码
export const INSTANCE_RUN_STATUS = {
  STOPPED: 0,
  STARTING: 1,
  RUNNING: 2,
  STOPPING: 3,
  FAILED: 4
} as const
export type InstanceRunStatus = typeof INSTANCE_RUN_STATUS[keyof typeof INSTANCE_RUN_STATUS]

// 定义实例请求类型
export interface InstanceSave {
  name: string
  minMemoryMb: number
  maxMemoryMb: number
  jvmArguments: string[]
  port: number
  maxPlayers: number
  enableWhitelist: 0 | 1
  onlineMode: 0 | 1
}

export interface InstanceCreate extends InstanceSave {
  coreId: string
  javaEnvironmentId: string
}

// 定义实例响应类型
export interface InstanceListItem {
  id: string
  coreId: string
  javaEnvironmentId: string
  javaVersion: string
  name: string
  type: number
  gameVersion: string
  coreType: number
  minMemoryMb: number
  maxMemoryMb: number
  port: number
  maxPlayers: number
  runStatus: InstanceRunStatus
}

export interface InstanceDetail extends InstanceListItem {
  coreName: string
  workingDirectory: string
  jvmArguments: string[]
  enableWhitelist: number
  onlineMode: number
  createTime: string
  updateTime: string
}

// 查询实例列表和详情
export const getInstances = () => request.get<ApiResponse<InstanceListItem[]>>('/api/instances')
export const getInstance = (id: string) => request.get<ApiResponse<InstanceDetail>>(`/api/instances/${encodeURIComponent(id)}`)

// 创建, 更新和删除实例
export const createInstance = (data: InstanceCreate) => request.post<ApiResponse<InstanceDetail>>('/api/instances', data)
export const updateInstance = (id: string, data: InstanceSave) => request.put<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}`, data)
export const deleteInstance = (id: string) => request.delete<ApiResponse<void>>(`/api/instances/${encodeURIComponent(id)}`)
