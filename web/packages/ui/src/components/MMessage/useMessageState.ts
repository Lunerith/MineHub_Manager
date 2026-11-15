// 引入依赖
import { nextTick, onBeforeUnmount, onMounted, ref, shallowReactive } from 'vue'
import type { MessageEntry, MessageInput, MessageOptions, MessageService, MessageType } from './types'

// 管理独立消息队列, 离场生命周期和剩余计时
export function useMessageState() {
  let nextId = 0
  let active = false
  let disposed = false

  const expanded = ref(false)
  const queue: MessageEntry[] = []
  const leaving = new Set<number>()
  const closing = new Set<number>()
  const visible = shallowReactive<MessageEntry[]>([])

  // 启动可见消息的剩余计时
  function start(entry: MessageEntry) {
    if (!active || expanded.value || closing.has(entry.id) || entry.duration === 0 || entry.timer !== undefined) return
    entry.startedAt = performance.now()
    entry.timer = setTimeout(() => close(entry.id), entry.remaining)
  }

  // 按空余位置补充消息, 将最新消息放在最前方
  function fill() {
    if (disposed) return
    while (visible.length < 3 && queue.length) {
      const entry = queue.shift()
      if (!entry) break
      visible.unshift(entry)
      start(entry)
    }
  }

  // 幂等关闭消息, 等待首次渲染完成后再触发离场
  function close(id: number) {
    if (disposed || closing.has(id) || leaving.has(id)) return
    const queuedIndex = queue.findIndex((entry) => entry.id === id)
    if (queuedIndex !== -1) { queue.splice(queuedIndex, 1); return }
    const entry = visible.find((item) => item.id === id)
    if (!entry) return
    if (entry.timer !== undefined) { clearTimeout(entry.timer); entry.timer = undefined }
    closing.add(id)
    void nextTick(() => {
      closing.delete(id)
      if (disposed) return
      const index = visible.findIndex((item) => item.id === id)
      if (index === -1) return
      leaving.add(id)
      visible.splice(index, 1)
      fill()
      if (!visible.length) expanded.value = false
    })
  }

  // 按消息 ID 释放离场位置并补充队列
  function finishLeave(id: number) {
    if (!leaving.delete(id)) return
    fill()
  }

  // 发送消息并返回可重复调用的关闭句柄
  function open(options: MessageOptions) {
    const duration = Number.isFinite(options.duration) ? Math.max(0, options.duration ?? 3000) : 3000
    const entry: MessageEntry = { id: ++nextId, content: options.content, type: options.type ?? 'info', duration, closable: options.closable ?? false, remaining: duration, startedAt: 0 }
    if (!disposed) { queue.push(entry); fill() }
    return { close: () => close(entry.id) }
  }

  // 按语义类型发送快捷消息
  function shortcut(type: MessageType, input: MessageInput) {
    return open({ ...(typeof input === 'string' ? { content: input } : input), type })
  }

  // 定义消息组件服务类型
  const service: MessageService = {
    open,
    success: (input) => shortcut('success', input),
    info: (input) => shortcut('info', input),
    warning: (input) => shortcut('warning', input),
    error: (input) => shortcut('error', input)
  }

  // 展开时暂停所有消息, 收起后继续各自的剩余时间
  function setExpanded(value: boolean) {
    if (disposed || expanded.value === value || (value && !visible.length)) return
    expanded.value = value
    for (const entry of visible) {
      if (value && entry.timer !== undefined) {
        clearTimeout(entry.timer)
        entry.timer = undefined
        entry.remaining = Math.max(0, entry.remaining - (performance.now() - entry.startedAt))
      } else if (!value) start(entry)
    }
  }

  // 挂载后激活消息计时并启动当前可见消息
  onMounted(() => { active = true; visible.forEach(start) })

  // 卸载前停止计时并清空可见, 排队和离场状态
  onBeforeUnmount(() => {
    disposed = true
    visible.forEach((entry) => { if (entry.timer !== undefined) clearTimeout(entry.timer) })
    visible.splice(0)
    queue.length = 0
    leaving.clear()
    closing.clear()
  })

  // 返回消息队列状态和控制方法
  return { visible, expanded, service, close, finishLeave, setExpanded }
}
