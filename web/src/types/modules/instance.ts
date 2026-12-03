import type { INSTANCE_RUN_STATUS } from '@/views/Instances/constants/instanceStatus'

// 定义实例运行状态类型
export type InstanceRunStatus = typeof INSTANCE_RUN_STATUS[keyof typeof INSTANCE_RUN_STATUS] | 5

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
  runtimeEpoch: string
  runtimeVersion: string
}

// 定义实例运行信息和实时事件
export interface InstanceRuntime {
  runStatus: InstanceRunStatus
  exitCode: number | null
  errorMessage: string | null
  stopTimedOut: boolean
  epoch: string
  version: string
}

export interface InstanceStatusEvent extends InstanceRuntime { instanceId: string }
export interface InstanceLogEvent { instanceId: string, stream: 'stdout' | 'stderr', content: string }

// 定义实例详情响应类型
export interface InstanceDetail extends InstanceListItem {
  coreName: string
  workingDirectory: string
  jvmArguments: string[]
  enableWhitelist: number
  onlineMode: number
  createTime: string
  updateTime: string
}
