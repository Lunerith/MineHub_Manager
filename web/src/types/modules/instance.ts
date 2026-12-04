import type { INSTANCE_RUN_STATUS } from '@/views/Instances/constants/instanceStatus'

// 定义实例运行状态类型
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

// 定义创建实例请求类型
export interface InstanceCreate extends InstanceSave {
  coreId: string
  javaEnvironmentId: string
}

// 定义实例响应类型
export interface Instance {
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
  coreName: string
  workingDirectory: string
  jvmArguments: string[]
  enableWhitelist: number
  onlineMode: number
  runStatus: InstanceRunStatus
  exitCode: number | null
  errorMessage: string | null
  stopTimedOut: boolean
  createTime: string
  updateTime: string
}

// 定义实例状态事件和日志事件
export interface InstanceStatusEvent {
  instanceId: string
  runStatus: InstanceRunStatus
}
export interface InstanceLogEvent { instanceId: string, stream: 'stdout' | 'stderr', content: string }

export interface WebSocketEnvelope<T> {
  module: string
  type: string
  event: string
  data: T
  timestamp: string
}

// 列表和详情使用相同的实例响应结构
export type InstanceListItem = Instance
export type InstanceDetail = Instance
