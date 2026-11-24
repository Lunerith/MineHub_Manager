// 引入依赖
import type { ModalEntry, ModalOptions, ModalService } from './types'
import { defineComponent, nextTick, onBeforeUnmount, onUnmounted, shallowReactive } from 'vue'

// 管理模态框实例和关闭生命周期
export function useModalState() {
  let nextId = 0
  let disposed = false

  const entries = shallowReactive<ModalEntry[]>([])
  const closing = new Set<number>()

  // 动效结束后移除实例并通知调用方
  function finishClose(id: number) {
    const index = entries.findIndex((entry) => entry.id === id)
    if (index < 0) return
    const [entry] = entries.splice(index, 1)
    closing.delete(id)
    entry?.onClose?.()
  }

  // 创建内容组件并返回对应的关闭句柄
  function open(options: ModalOptions) {
    const id = ++nextId
    const close = () => {
      if (disposed || closing.has(id) || !entries.some((entry) => entry.id === id)) return
      closing.add(id)
      void nextTick(() => {
        const index = entries.findIndex((entry) => entry.id === id)
        const entry = entries[index]
        if (entry) entries[index] = { ...entry, visible: false }
      })
    }
    const success = () => {
      if (disposed || closing.has(id) || !entries.some((entry) => entry.id === id)) return
      close()
      options.onSuccess?.()
    }
    const content = defineComponent({ name: 'MModalContent', setup: () => () => options.content({ close, success }) })
    if (!disposed) entries.push({ id, visible: true, content, trigger: options.trigger, mask: options.mask ?? true, positionAbove: options.positionAbove ?? false, onClose: options.onClose })
    return { close }
  }

  // 提供器卸载时停止接收操作并在内容卸载后通知调用方
  onBeforeUnmount(() => { disposed = true })
  onUnmounted(() => {
    const remaining = entries.splice(0)
    closing.clear()
    remaining.forEach((entry) => entry.onClose?.())
  })

  const service: ModalService = { open }
  return { entries, service, finishClose }
}
