// 引入依赖
import type { Ref } from 'vue'
import { getInstanceLogs } from '@/api'
import { onUnmounted, ref, watch } from 'vue'
import { useAdminWebSocket } from '@/composables'
import type { InstanceLogEvent, WebSocketEnvelope } from '@/types'

// 定义日志缓存和同步间隔
const flushDelay = 32
const syncDelay = 250
const syncInterval = 10000
const maxPendingEvents = 1000
const maxLogCharacters = 200000

// 保留指定长度内的末尾文本并避免截断字符
function keepLatest(value: string) {
  if (value.length <= maxLogCharacters) return value
  let start = value.length - maxLogCharacters
  const first = value.charCodeAt(start)
  const previous = value.charCodeAt(start - 1)
  if (first >= 0xdc00 && first <= 0xdfff && previous >= 0xd800 && previous <= 0xdbff) start++
  return value.slice(start)
}

// 同步实例历史日志和实时日志
export function useConsoleLogs(instanceId: Readonly<Ref<string>>) {
  const logs = ref('')
  const error = ref('')
  const notice = ref('')
  const loading = ref(false)
  const socket = useAdminWebSocket()
  const pending = new Map<string, InstanceLogEvent>()

  let text = ''
  let version = 0
  let sequence = 0n
  let resync = false
  let syncing = false
  let generation = ''
  let unsubscribe: (() => void) | undefined
  let syncTimer: ReturnType<typeof setTimeout> | undefined
  let interval: ReturnType<typeof setInterval> | undefined
  let flushTimer: ReturnType<typeof setTimeout> | undefined

  // 合并短时间内到达的日志片段
  function append(content: string) {
    text = keepLatest(text + content)
    if (flushTimer !== undefined) return
    flushTimer = setTimeout(() => {
      flushTimer = undefined
      logs.value = keepLatest(logs.value + text)
      text = ''
    }, flushDelay)
  }

  // 清空当前显示的日志
  function clearText() {
    if (flushTimer !== undefined) clearTimeout(flushTimer)
    flushTimer = undefined
    text = ''
    logs.value = ''
  }

  // 延迟合并多次补读请求
  function scheduleSync() {
    if (syncing) { resync = true; return }
    if (syncTimer !== undefined) return
    syncTimer = setTimeout(() => { syncTimer = undefined; void sync() }, syncDelay)
  }

  // 按序追加已收到的连续日志
  function drain() {
    if (!generation) return
    while (true) {
      const key = `${generation}:${sequence + 1n}`
      const entry = pending.get(key)
      if (!entry) break
      pending.delete(key)
      sequence++
      append(entry.content)
    }
  }

  // 保存实时日志并在发现缺口时补读
  function receive(event: InstanceLogEvent) {
    if (!event || event.instanceId !== instanceId.value
      || typeof event.generation !== 'string'
      || !event.generation
      || typeof event.sequence !== 'string'
      || !/^[1-9]\d*$/.test(event.sequence)
      || typeof event.content !== 'string'
      || (event.stream !== 'stdout' && event.stream !== 'stderr')
    ) return
    const number = BigInt(event.sequence)
    if (event.generation === generation && number <= sequence) return
    pending.set(`${event.generation}:${event.sequence}`, event)
    if (pending.size > maxPendingEvents) pending.delete(pending.keys().next().value!)
    if (syncing) return
    if (event.generation === generation) drain()
    if (!generation || event.generation !== generation || number > sequence) scheduleSync()
  }

  // 读取快照并按序合并实时日志
  async function sync() {
    const id = instanceId.value
    if (!id) return
    if (syncing) { resync = true; return }
    const currentVersion = version
    const cursor = generation ? { generation, after: sequence.toString() } : undefined
    syncing = true
    if (!generation) loading.value = true
    try {
      const snapshot = (await getInstanceLogs(id, cursor)).data.data
      if (version !== currentVersion) return
      if (!snapshot || typeof snapshot.generation !== 'string'
        || !snapshot.generation
        || !Array.isArray(snapshot.entries)
        || typeof snapshot.reset !== 'boolean'
        || typeof snapshot.truncated !== 'boolean'
        || snapshot.entries.some((entry) => !entry
          || entry.instanceId !== id
          || entry.generation !== snapshot.generation
          || typeof entry.sequence !== 'string'
          || !/^[1-9]\d*$/.test(entry.sequence)
          || typeof entry.content !== 'string'
          || (entry.stream !== 'stdout' && entry.stream !== 'stderr'))) {
        error.value = '日志同步失败: 日志数据格式错误'
        resync = false
        return
      }

      const reset = !!generation && (snapshot.reset || generation !== snapshot.generation)
      if (!generation || reset) {
        if (reset) { clearText(); notice.value = '日志缓存已重置, 当前显示最近日志' }
        generation = snapshot.generation
        sequence = snapshot.entries.length ? BigInt(snapshot.entries[0]!.sequence) - 1n : 0n
      }

      if (snapshot.truncated) notice.value = '部分旧日志已清理, 无法完整恢复'
      for (const entry of snapshot.entries) {
        const number = BigInt(entry.sequence)
        if (number <= sequence) continue
        if (number > sequence + 1n) {
          if (!snapshot.truncated) {
            error.value = '日志同步失败: 日志序号不连续'
            resync = false
            return
          }
          sequence = number - 1n
        }
        sequence = number
        append(entry.content)
      }
      for (const [key, entry] of pending) {
        if (entry.generation !== generation || BigInt(entry.sequence) <= sequence) pending.delete(key)
      }
      drain()
      error.value = ''
      if (pending.size) resync = true
    } catch (cause: unknown) {
      if (version !== currentVersion) return
      error.value = cause instanceof Error ? `日志同步失败: ${cause.message}` : '日志同步失败'
      resync = false
    } finally {
      if (version === currentVersion) {
        syncing = false
        loading.value = false
        if (resync) { resync = false; scheduleSync() }
      }
    }
  }

  // 切换实例时取消旧订阅并读取新的日志
  watch(instanceId, (id) => {
    version++
    unsubscribe?.()
    if (syncTimer !== undefined) clearTimeout(syncTimer)
    if (interval !== undefined) clearInterval(interval)
    clearText()
    pending.clear()
    generation = ''
    sequence = 0n
    syncing = false
    resync = false
    syncTimer = undefined
    error.value = ''
    notice.value = ''
    loading.value = false
    if (!id) return
    unsubscribe = socket.subscribe(`/topic/instances/${id}/logs`, (frame) => {
      try {
        const envelope: WebSocketEnvelope<InstanceLogEvent> = JSON.parse(frame.body)
        if (envelope.module === 'instance' && envelope.type === 'log' && envelope.event === 'appended') receive(envelope.data)
      } catch {}
    })
    void sync()
    interval = setInterval(() => { void sync() }, syncInterval)
  }, { immediate: true })

  // 连接恢复后补读断线期间的日志
  watch(socket.status, (status) => { if (status === 'connected') scheduleSync() })

  onUnmounted(() => {
    version++
    unsubscribe?.()
    if (syncTimer !== undefined) clearTimeout(syncTimer)
    if (interval !== undefined) clearInterval(interval)
    clearText()
    pending.clear()
  })

  return { logs, loading, error, notice, sync }
}
