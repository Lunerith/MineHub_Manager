// 引入依赖
import { readonly, ref } from 'vue'
import { WEBSOCKET_STATUS } from '@/constants'
import type { WebSocketStatus } from '@/types'
import { Client, ReconnectionTimeMode } from '@stomp/stompjs'
import type { IMessage, StompSubscription } from '@stomp/stompjs'

// 定义订阅信息
interface SubscriptionEntry {
  destination: string
  callback: (message: IMessage) => void
  subscription?: StompSubscription
}

// 定义变量
let client: Client | undefined
let resolveConnection: (() => void) | undefined
let connectionPromise: Promise<void> | undefined
let rejectConnection: ((error: Error) => void) | undefined

// 定义订阅和状态
const subscriptions = new Set<SubscriptionEntry>()
const status = ref<WebSocketStatus>(WEBSOCKET_STATUS.DISCONNECTED)

// 完成或取消等待中的连接
function settleConnection(error?: Error) {
  if (error) rejectConnection?.(error)
  else resolveConnection?.()
  resolveConnection = undefined
  rejectConnection = undefined
  connectionPromise = undefined
}

// 创建 STOMP 客户端
function createClient() {
  const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
  const brokerURL = `${protocol}://${window.location.host}/ws/web`
  const stompClient = new Client({
    brokerURL,
    reconnectTimeMode: ReconnectionTimeMode.EXPONENTIAL,
    reconnectDelay: 5000,
    maxReconnectDelay: 30000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
  })

  // 创建客户端连接 & 每次连接成功后重新建立仍然有效的订阅
  stompClient.onConnect = () => {
    status.value = WEBSOCKET_STATUS.CONNECTED
    for (const entry of subscriptions) entry.subscription = stompClient.subscribe(
      entry.destination,
      entry.callback
    )
    settleConnection()
  }

  // 断开客户端连接
  stompClient.onWebSocketClose = () => {
    for (const entry of subscriptions) entry.subscription = undefined
    status.value = stompClient.active ? WEBSOCKET_STATUS.RECONNECTING : WEBSOCKET_STATUS.DISCONNECTED
    settleConnection(new Error('Websocket 客户端连接已关闭'))
  }

  // 客户端断开连接回调
  stompClient.onStompError = (frame) => {
    settleConnection(new Error(frame.headers.message || 'STOMP 连接失败'))
    status.value = stompClient.active ? WEBSOCKET_STATUS.RECONNECTING : WEBSOCKET_STATUS.DISCONNECTED
    if (stompClient.active) stompClient.forceDisconnect()
  }

  return stompClient
}

// 建立共享连接
function connect(): Promise<void> {
  if (status.value === WEBSOCKET_STATUS.CONNECTED) return Promise.resolve()
  if (connectionPromise) return connectionPromise

  client ??= createClient()
  status.value = client.active ? WEBSOCKET_STATUS.RECONNECTING : WEBSOCKET_STATUS.CONNECTING

  connectionPromise = new Promise<void>((resolve, reject) => {
    resolveConnection = resolve
    rejectConnection = reject
  })

  const pending = connectionPromise
  if (!client.active) client.activate()
  return pending
}

// 主动断开连接并清理订阅
async function disconnect() {
  settleConnection(new Error('WebSocket 已主动断开'))
  subscriptions.clear()
  if (client) await client.deactivate()
  status.value = WEBSOCKET_STATUS.DISCONNECTED
}

// 发送 STOMP 消息
function send(destination: string, body: string) {
  if (!client?.connected) throw new Error('WebSocket 尚未连接')
  client.publish({ destination, body })
}

// 订阅消息并返回取消订阅方法
function subscribe(destination: string, callback: (message: IMessage) => void) {
  const entry: SubscriptionEntry = { destination, callback }
  subscriptions.add(entry)
  if (client?.connected) entry.subscription = client.subscribe(destination, callback)
  return () => {
    subscriptions.delete(entry)
    entry.subscription?.unsubscribe()
  }
}

// 导出共享 WebSocket 能力
export function useAdminWebSocket() {
  return {
    status: readonly(status),
    connect,
    disconnect,
    send,
    subscribe,
  }
}
