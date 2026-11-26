// 引入依赖
import { watch } from 'vue'
import type { Ref } from 'vue'

// 在浮层打开时监听外部指针操作并在关闭或卸载时清理
export function useOutsidePointerDismiss(
  open: Readonly<Ref<boolean>>,
  reference: Readonly<Ref<HTMLElement | null>>,
  floating: Readonly<Ref<HTMLElement | null>>,
  dismiss: () => void
) {
  watch([open, reference, floating], ([isOpen, triggerElement, floatingElement], _, onCleanup) => {
    if (!isOpen || !triggerElement || !floatingElement) return
    const ownerDocument = triggerElement.ownerDocument
    const handlePointerDown = (event: PointerEvent) => {
      const path = event.composedPath()
      if (!path.includes(triggerElement) && !path.includes(floatingElement)) dismiss()
    }
    ownerDocument.addEventListener('pointerdown', handlePointerDown, true)
    onCleanup(() => { ownerDocument.removeEventListener('pointerdown', handlePointerDown, true) })
  }, { immediate: true, flush: 'post' })
}
