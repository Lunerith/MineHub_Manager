// 引入依赖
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

// 定义实例状态事件
export interface InstanceStatusEvent {
  instanceId: string
  runStatus: InstanceRunStatus
}

// 定义实例日志事件
export interface InstanceLogEvent {
  instanceId: string
  generation: string
  sequence: string
  stream: 'stdout' | 'stderr'
  content: string
}

// 定义实例日志快照
export interface InstanceLogSnapshot {
  generation: string
  reset: boolean
  truncated: boolean
  entries: InstanceLogEvent[]
}

// 定义 WebSocket 事件信封
export interface WebSocketEnvelope<T> {
  module: string
  type: string
  event: string
  data: T
  timestamp: string
}
