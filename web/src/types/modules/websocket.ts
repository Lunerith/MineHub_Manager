// 引入依赖
import { WEBSOCKET_STATUS } from '@/constants'

// 定义 WebSocket 连接状态类型
export type WebSocketStatus = typeof WEBSOCKET_STATUS[keyof typeof WEBSOCKET_STATUS]

// 定义 WebSocket 事件信封
export interface WebSocketEnvelope<T> {
  module: string
  type: string
  event: string
  data: T
  timestamp: string
}
