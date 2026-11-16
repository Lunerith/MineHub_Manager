// 引入依赖
import { onBeforeUnmount, ref, shallowRef, type Ref } from 'vue'

// WebSocket 消息类型
export type WebSocketMessageType = 'REQUEST' | 'RESPONSE' | 'EVENT'

// WebSocket 消息信封
export interface WebSocketMessage<T = unknown> {
  requestId: string | null
  type: WebSocketMessageType
  module: string
  action: string
  payload: T
  timestamp: number
}

// WebSocket 连接状态
export type AdminWebSocketStatus = 'closed' | 'connecting' | 'open' | 'reconnecting'

// WebSocket 组合式函数配置
export interface AdminWebSocketOptions {
  url?: string
  reconnect?: boolean
  reconnectDelay?: number
  maxReconnectDelay?: number
  requestTimeout?: number
}

// WebSocket 请求参数
export interface AdminWebSocketRequest<T = unknown> {
  module: string
  action: string
  payload: T
  timeout?: number
}

// WebSocket 默认配置
const DEFAULT_RECONNECT_DELAY = 1_000
const DEFAULT_MAX_RECONNECT_DELAY = 30_000
const DEFAULT_REQUEST_TIMEOUT = 10_000

// 生成 Admin WebSocket 地址
function getDefaultUrl() {
  if (typeof window === 'undefined') return ''
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  return `${protocol}//${window.location.host}/ws/client`
}

// 生成请求标识
function createRequestId() {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') return crypto.randomUUID()
  return `${Date.now()}-${Math.random().toString(36).slice(2)}`
}

// 连接 Admin WebSocket
export function useAdminWebSocket(options: AdminWebSocketOptions = {}) {
  const socket: Ref<WebSocket | null> = shallowRef(null)
  const status = ref<AdminWebSocketStatus>('closed')
  const lastError = ref<Event | Error | null>(null)
  const reconnectCount = ref(0)

  const url = options.url ?? getDefaultUrl()
  const shouldReconnect = options.reconnect ?? true
  const reconnectDelay = options.reconnectDelay ?? DEFAULT_RECONNECT_DELAY
  const maxReconnectDelay = options.maxReconnectDelay ?? DEFAULT_MAX_RECONNECT_DELAY
  const requestTimeout = options.requestTimeout ?? DEFAULT_REQUEST_TIMEOUT
  const eventHandlers = new Map<string, Set<(message: WebSocketMessage) => void>>()
  const pendingRequests = new Map<string, {
    resolve: (message: WebSocketMessage) => void
    reject: (error: Error) => void
    timer: ReturnType<typeof setTimeout>
  }>()

  let reconnectTimer: ReturnType<typeof setTimeout> | undefined
  let manuallyClosed = false

  // 分发收到的消息
  function dispatch(message: WebSocketMessage) {
    if (message.type === 'RESPONSE' && message.requestId) {
      const pending = pendingRequests.get(message.requestId)
      if (pending) {
        clearTimeout(pending.timer)
        pendingRequests.delete(message.requestId)
        pending.resolve(message)
      }
    }
    const handlers = eventHandlers.get(`${message.module}:${message.action}`)
    handlers?.forEach(handler => handler(message))
  }

  // 清理未完成的请求
  function rejectPendingRequests(error: Error) {
    pendingRequests.forEach(pending => {
      clearTimeout(pending.timer)
      pending.reject(error)
    })
    pendingRequests.clear()
  }

  // 计划重连
  function scheduleReconnect() {
    if (!shouldReconnect || manuallyClosed || reconnectTimer || !url) return
    const delay = Math.min(reconnectDelay * 2 ** reconnectCount.value, maxReconnectDelay)
    reconnectCount.value += 1
    status.value = 'reconnecting'
    reconnectTimer = setTimeout(() => {
      reconnectTimer = undefined
      connect()
    }, delay)
  }

  // 建立 WebSocket 连接
  function connect() {
    if (!url || socket.value || status.value === 'connecting') return
    manuallyClosed = false
    status.value = reconnectCount.value > 0 ? 'reconnecting' : 'connecting'
    lastError.value = null

    let nextSocket: WebSocket
    try {
      nextSocket = new WebSocket(url)
    } catch (error) {
      status.value = 'closed'
      lastError.value = error instanceof Error ? error : new Error('WebSocket 地址无效')
      scheduleReconnect()
      return
    }
    socket.value = nextSocket

    nextSocket.onopen = () => {
      if (socket.value !== nextSocket) return
      status.value = 'open'
      reconnectCount.value = 0
    }

    nextSocket.onmessage = event => {
      if (socket.value !== nextSocket) return
      try {
        dispatch(JSON.parse(event.data) as WebSocketMessage)
      } catch (error) {
        lastError.value = error instanceof Error ? error : new Error('WebSocket 消息格式错误')
      }
    }

    nextSocket.onerror = event => {
      if (socket.value !== nextSocket) return
      lastError.value = event
    }

    nextSocket.onclose = () => {
      if (socket.value !== nextSocket) return
      socket.value = null
      status.value = 'closed'
      rejectPendingRequests(new Error('Admin WebSocket 连接已关闭'))
      scheduleReconnect()
    }
  }

  // 主动关闭 WebSocket 连接
  function disconnect() {
    manuallyClosed = true
    if (reconnectTimer) {
      clearTimeout(reconnectTimer)
      reconnectTimer = undefined
    }
    rejectPendingRequests(new Error('Admin WebSocket 连接已关闭'))
    const currentSocket = socket.value
    socket.value = null
    status.value = 'closed'
    currentSocket?.close(1000, 'Client shutdown')
  }

  // 发送消息信封
  function send<T>(message: WebSocketMessage<T>) {
    if (socket.value?.readyState !== WebSocket.OPEN) throw new Error('Admin WebSocket 尚未连接')
    socket.value.send(JSON.stringify(message))
  }

  // 请求 Admin 并等待响应
  function request<TRequest, TResponse>(request: AdminWebSocketRequest<TRequest>) {
    const requestId = createRequestId()
    const timeout = request.timeout ?? requestTimeout
    return new Promise<WebSocketMessage<TResponse>>((resolve, reject) => {
      const timer = setTimeout(() => {
        pendingRequests.delete(requestId)
        reject(new Error(`WebSocket 请求超时: ${request.module}:${request.action}`))
      }, timeout)
      pendingRequests.set(requestId, { resolve: resolve as (message: WebSocketMessage) => void, reject, timer })
      try {
        send({
          requestId,
          type: 'REQUEST',
          module: request.module,
          action: request.action,
          payload: request.payload,
          timestamp: Date.now()
        })
      } catch (error) {
        clearTimeout(timer)
        pendingRequests.delete(requestId)
        reject(error instanceof Error ? error : new Error('WebSocket 请求发送失败'))
      }
    })
  }

  // 订阅指定模块和操作的事件
  function subscribe(module: string, action: string, handler: (message: WebSocketMessage) => void) {
    const key = `${module}:${action}`
    const handlers = eventHandlers.get(key) ?? new Set<(message: WebSocketMessage) => void>()
    handlers.add(handler)
    eventHandlers.set(key, handlers)
    return () => {
      handlers.delete(handler)
      if (handlers.size === 0) eventHandlers.delete(key)
    }
  }

  onBeforeUnmount(disconnect)

  return {
    socket,
    status,
    lastError,
    reconnectCount,
    connect,
    disconnect,
    send,
    request,
    subscribe
  }
}
