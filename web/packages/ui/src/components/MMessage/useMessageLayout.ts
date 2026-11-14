// 引入依赖
import type { MessageEntry } from './types'
import type { ComponentPublicInstance, CSSProperties } from 'vue'
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'


// 根据独立的自然尺寸计算堆叠和展开布局
export function useMessageLayout(props: { items: MessageEntry[]; expanded: boolean }) {
  const elements = new Map<number, HTMLElement>()
  const callbacks = new Map<number, (element: Element | ComponentPublicInstance | null) => void>()
  const sizes = ref<Record<number, { width: number; height: number }>>({})
  let observer: ResizeObserver | undefined
  let frame = 0

  // 读取不受外层动效尺寸约束的消息内容
  function measure() {
    const next: typeof sizes.value = {}
    elements.forEach((element, id) => { next[id] = { width: element.offsetWidth, height: element.offsetHeight } })
    if (JSON.stringify(next) !== JSON.stringify(sizes.value)) sizes.value = next
  }

  // 保持模板引用稳定并观察内容换行和窗口变化
  function elementRef(id: number) {
    let callback = callbacks.get(id)
    if (!callback) {
      callback = (element) => {
        const previous = elements.get(id)
        if (previous === element) return
        if (previous) observer?.unobserve(previous)
        if (element instanceof HTMLElement) { elements.set(id, element); observer?.observe(element) }
        else { elements.delete(id); callbacks.delete(id) }
      }
      callbacks.set(id, callback)
    }
    return callback
  }

  // 汇总自然尺寸, 展开位置和稳定的悬浮区域
  const layout = computed(() => {
    let offset = 0
    const entries = props.items.map((item, index) => {
      const size = sizes.value[item.id] ?? { width: 0, height: 0 }
      const entry = { ...size, id: item.id, index, offset }
      offset += size.height + 8
      return entry
    })
    return { entries, front: entries[0], height: Math.max(0, offset - 8) }
  })

  // 根据展开状态计算消息容器的宽度和高度
  const hostStyle = computed<CSSProperties>(() => ({
    width: `${props.expanded ? Math.max(0, ...layout.value.entries.map((entry) => entry.width)) : layout.value.front?.width ?? 0}px`,
    height: `${(props.expanded ? layout.value.height : layout.value.front?.height ?? 0) + (props.items.length ? 16 : 0)}px`
  }))

  // 将消息自然尺寸与可中断的动画尺寸分离
  function itemStyle(index: number): CSSProperties {
    const entry = layout.value.entries[index]
    const front = layout.value.front
    const stacked = !props.expanded && index > 0
    return {
      width: `${(stacked ? front?.width : entry?.width) ?? 0}px`,
      height: `${(stacked ? front?.height : entry?.height) ?? 0}px`,
      '--message-y': `${props.expanded ? entry?.offset ?? 0 : index * -8}px`,
      '--message-scale': props.expanded ? 1 : 1 - index * 0.04,
      zIndex: 3 - index
    }
  }

  // 消息列表变化后等待 DOM 更新并重新测量
  watch(() => props.items.map((item) => item.id).join(','), () => { void nextTick(measure) }, { flush: 'post' })

  // 挂载后监听消息尺寸变化并合并每帧测量
  onMounted(() => {
    observer = new ResizeObserver(() => { cancelAnimationFrame(frame); frame = requestAnimationFrame(measure) })
    elements.forEach((element) => observer?.observe(element))
    measure()
  })

  // 卸载前停止尺寸监听并取消待执行的测量
  onBeforeUnmount(() => { observer?.disconnect(); cancelAnimationFrame(frame) })

  // 返回容器样式, 消息样式和元素引用
  return { hostStyle, itemStyle, elementRef }
}
