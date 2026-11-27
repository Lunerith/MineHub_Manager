// 引入依赖
import type { WebSocketStatus } from '@/composables'
import type { StatusIndicatorStatus } from '@/components'

// 定义 WebSocket 状态展示
export const webSocketStatusItems: Record<WebSocketStatus, { label: string, indicator: StatusIndicatorStatus }> = {
  disconnected: { label: 'WS 未连接', indicator: 'error' },
  connecting: { label: 'WS 连接中', indicator: 'warning' },
  connected: { label: 'WS 已连接', indicator: 'success' },
  reconnecting: { label: 'WS 重新连接中', indicator: 'warning' }
}
