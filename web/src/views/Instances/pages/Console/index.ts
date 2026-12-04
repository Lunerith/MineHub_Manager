// 引入依赖
import type { StatusIndicatorStatus } from '@/components'

// 定义日志通道状态
export interface LogChannelState {
  label: string
  indicator: StatusIndicatorStatus
}
