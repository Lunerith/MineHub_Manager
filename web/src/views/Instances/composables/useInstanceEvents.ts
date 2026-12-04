// 引入依赖
import { onUnmounted, watch } from 'vue'
import { useAdminWebSocket } from '@/composables'
import type { InstanceStatusEvent, WebSocketEnvelope } from '@/types'

// 订阅实例状态变更并在连接恢复时重新同步
export function useInstanceEvents(onStatus: (event: InstanceStatusEvent) => void, onReconnect: () => void) {
  const socket = useAdminWebSocket()
  const unsubscribe = socket.subscribe('/topic/instances/status', (message) => {
    let envelope: Partial<WebSocketEnvelope<unknown>>
    try { envelope = JSON.parse(message.body) }
    catch { return }
    if (envelope.module !== 'instance' || envelope.type !== 'status' || envelope.event !== 'changed') return
    if (!envelope.data || typeof envelope.data !== 'object') return
    const value = envelope.data as Partial<InstanceStatusEvent>
    if (typeof value.instanceId !== 'string'
      || typeof value.runStatus !== 'number'
      || !Number.isInteger(value.runStatus)
      || value.runStatus < 0
      || value.runStatus > 4
    ) return
    onStatus({ instanceId: value.instanceId, runStatus: value.runStatus })
  })

  const stopWatch = watch(socket.status, (status) => {
    if (status === 'connected') onReconnect()
  })

  onUnmounted(() => { stopWatch(); unsubscribe() })
  return { status: socket.status }
}
