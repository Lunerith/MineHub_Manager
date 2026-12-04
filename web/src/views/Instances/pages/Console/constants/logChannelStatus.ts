// 引入依赖
import type { LogChannelState } from '../index'
import type { WebSocketStatus } from '@/composables'

// 映射连接状态对应的日志通道文案和指示灯
export const logChannelStates: Record<WebSocketStatus, LogChannelState> = {
  disconnected: { label: '日志通道关闭', indicator: 'gray' },
  connecting: { label: '日志通道异常', indicator: 'warning' },
  connected: { label: '日志通道正常', indicator: 'success' },
  reconnecting: { label: '日志通道异常', indicator: 'warning' }
}
