// 引入依赖
import { onUnmounted, watch } from 'vue'
import { useAdminWebSocket } from '@/composables'
import type { InstanceStatusEvent } from '@/types'
import { isNewerVersion } from './instanceRuntime'

// 订阅实例状态并缓存连接期间的最新事件
export function useInstanceEvents(onStatus: (event: InstanceStatusEvent) => void, onReconnect: () => void, onResync: () => void) {
  const socket = useAdminWebSocket()
  const latest = new Map<string, InstanceStatusEvent>()
  const unsubscribe = socket.subscribe('/topic/instances/status', (message) => {
    let event: unknown
    try {
      event = JSON.parse(message.body)
    } catch {
      return
    }
    if (!event || typeof event !== 'object') return
    const value = event as Partial<InstanceStatusEvent>
    if (typeof value.instanceId !== 'string' || typeof value.epoch !== 'string' || typeof value.version !== 'string'
      || !/^\d+$/.test(value.version) || typeof value.runStatus !== 'number' || !Number.isInteger(value.runStatus)
      || value.runStatus < 0 || value.runStatus > 5) return
    const next = value as InstanceStatusEvent
    const previous = latest.get(next.instanceId)
    if (previous && previous.epoch === next.epoch && !isNewerVersion(next.version, previous.version)) return
    latest.set(next.instanceId, next)
    onStatus(next)
  })
  const stopWatch = watch(socket.status, (status) => {
    if (status === 'connected') onReconnect()
    else latest.clear()
  })
  const timer = window.setInterval(() => {
    if (socket.status.value === 'connected' && document.visibilityState === 'visible') onResync()
  }, 15000)
  onUnmounted(() => { window.clearInterval(timer); stopWatch(); unsubscribe() })
  return { status: socket.status, latest }
}
