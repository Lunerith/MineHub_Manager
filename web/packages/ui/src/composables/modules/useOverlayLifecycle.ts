// 引入依赖
import type { Component, VNodeChild } from 'vue'
import { computed, defineComponent, nextTick, onBeforeUnmount, onUnmounted, ref, shallowReactive } from 'vue'

// 定义浮层内容操作和共享实例状态
export interface OverlayRenderContext {
  close: () => void
  success: () => void
}

export interface OverlayOptions {
  content: (context: OverlayRenderContext) => VNodeChild
  onClose?: () => void
  onSuccess?: () => void
}

export interface OverlayEntry {
  id: number
  visible: boolean
  onClose?: () => void
}

// 管理命令式浮层的创建, 关闭和卸载生命周期
export function useOverlayLifecycle<Options extends OverlayOptions, Entry extends OverlayEntry>(
  name: string,
  createEntry: (id: number, content: Component, options: Options) => Entry,
  releaseEntry: (entry: Entry) => void
) {
  let nextId = 0
  let disposed = false
  const entries = shallowReactive<Entry[]>([])
  const closing = new Set<number>()

  // 动效结束后移除实例并释放组件持有的资源
  function finishClose(id: number) {
    const index = entries.findIndex((entry) => entry.id === id)
    if (index < 0) return
    const [entry] = entries.splice(index, 1)
    closing.delete(id)
    if (!entry) return
    releaseEntry(entry)
    entry.onClose?.()
  }

  // 创建浮层内容并返回对应的关闭句柄
  function open(options: Options) {
    const id = ++nextId
    const isActive = () => !disposed && !closing.has(id) && entries.some((entry) => entry.id === id)
    const close = () => {
      if (!isActive()) return
      closing.add(id)
      void nextTick(() => {
        const index = entries.findIndex((entry) => entry.id === id)
        const entry = entries[index]
        if (entry) entries[index] = { ...entry, visible: false }
      })
    }
    const success = () => {
      if (!isActive()) return
      close()
      options.onSuccess?.()
    }
    const content = defineComponent({ name, setup: () => () => options.content({ close, success }) })
    if (!disposed) entries.push(createEntry(id, content, options))
    return { close }
  }

  // 提供器卸载时停止接收操作并释放剩余实例
  onBeforeUnmount(() => { disposed = true })
  onUnmounted(() => {
    const remaining = entries.splice(0)
    closing.clear()
    remaining.forEach((entry) => {
      releaseEntry(entry)
      entry.onClose?.()
    })
  })

  return { entries, open, finishClose }
}

// 管理组件浮层的受控或非受控打开状态
export function useOverlayOpen(getOpen: () => boolean | undefined, notify: (open: boolean) => void) {
  const internalOpen = ref(false)
  const isOpen = computed(() => getOpen() ?? internalOpen.value)

  // 更新打开状态并通知调用方
  function setOpen(open: boolean) {
    if (open === isOpen.value) return
    if (getOpen() === undefined) internalOpen.value = open
    notify(open)
  }

  return { isOpen, setOpen }
}
