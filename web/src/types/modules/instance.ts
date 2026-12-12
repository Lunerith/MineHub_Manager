// 引入依赖
import type { Core } from './core'
import type { Java } from './java'
import type { EnableStatus } from './app'
import { INSTANCE_ACTION, INSTANCE_GAME_DIFFICULTY, INSTANCE_GAME_MODE, INSTANCE_LAYOUT_MODE, INSTANCE_LOG_STREAM, INSTANCE_STATUS } from '@/constants'

// 定义常量类型转换
export type InstanceAction = typeof INSTANCE_ACTION[keyof typeof INSTANCE_ACTION]
export type InstanceRunStatus = typeof INSTANCE_STATUS[keyof typeof INSTANCE_STATUS]
export type InstanceGameMode = typeof INSTANCE_GAME_MODE[keyof typeof INSTANCE_GAME_MODE]
export type InstanceLogStream = typeof INSTANCE_LOG_STREAM[keyof typeof INSTANCE_LOG_STREAM]
export type InstanceLayoutMode = typeof INSTANCE_LAYOUT_MODE[keyof typeof INSTANCE_LAYOUT_MODE]
export type InstanceGameDifficulty = typeof INSTANCE_GAME_DIFFICULTY[keyof typeof INSTANCE_GAME_DIFFICULTY]

// 定义实例请求类型
export interface InstanceSave {
  name: string
  minMemoryMb: number
  maxMemoryMb: number
  jvmArguments: string[]
  instanceAddress: string
  instancePort: number
  maxPlayers: number
  gameDifficulty: InstanceGameDifficulty
  gameMode: InstanceGameMode
  whitelistMode: EnableStatus
  onlineMode: EnableStatus
}

// 定义创建实例请求类型
export interface InstanceCreate extends InstanceSave {
  coreId: string
  javaId: string
}

// 定义实例响应类型
export interface Instance {
  id: string
  instanceGroupId: string | null
  instanceCoreId: string
  instanceJavaId: string
  instanceName: string
  instanceAddress: string
  instancePort: number
  instanceMinMemoryMb: number
  instanceMaxMemoryMb: number
  instanceMaxPlayers: number
  instanceWorkingDirectory: string
  instanceJvmArguments: string[]
  instanceGameDifficulty: InstanceGameDifficulty
  instanceGameMode: InstanceGameMode
  instanceWhitelistMode: EnableStatus
  instanceOnlineMode: EnableStatus
  instanceStatus: InstanceRunStatus
  core: Core
  java: Java
  createTime: string
  updateTime: string
}

// 定义实例状态事件
export interface InstanceStatusEvent {
  instanceId: string
  status: InstanceRunStatus
  stopTimedOut: boolean
  recoveryRequired: boolean
  message: string | null
}

// 定义实例配置项
export interface InstanceProperties {
  key: string
  value: string
  type: string
  options: { value: string, label: string }[]
}

// 定义实例日志事件
export interface InstanceLogEvent {
  instanceId: string
  stream: InstanceLogStream
  content: string
}
