// 引入依赖
import type { WebSocketStatus } from '@/composables'
import type { StatusIndicatorStatus } from '@/components'
import { WEBSOCKET_STATUS } from '@/constants'

// 定义 WebSocket 状态展示
export const webSocketStatusItems: Record<WebSocketStatus, { label: string, indicator: StatusIndicatorStatus }> = {
  [WEBSOCKET_STATUS.DISCONNECTED]: { label: 'WS 未连接', indicator: 'error' },
  [WEBSOCKET_STATUS.CONNECTING]: { label: 'WS 连接中', indicator: 'warning' },
  [WEBSOCKET_STATUS.CONNECTED]: { label: 'WS 已连接', indicator: 'success' },
  [WEBSOCKET_STATUS.RECONNECTING]: { label: 'WS 重新连接中', indicator: 'warning' }
}
