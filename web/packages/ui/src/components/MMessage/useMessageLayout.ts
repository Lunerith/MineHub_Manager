// 引入依赖
import type { MessageEntry } from './types'
import type { ComponentPublicInstance, CSSProperties } from 'vue'
import { prefersReducedMotion } from '../../utils/modules/motion'
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

// 根据独立的自然尺寸计算堆叠和展开布局
export function useMessageLayout(props: { items: MessageEntry[]; expanded: boolean }) {
  let frame = 0
  let revision = 0
  let disposed = false
  let observer: ResizeObserver | undefined

  const viewportHeight = ref(0)
  const animations = new Map<number, Animation>()
  const elements = new Map<number, HTMLElement>()
  const sizes = ref<Record<number, { width: number; height: number }>>({})
  const callbacks = new Map<number, (element: Element | ComponentPublicInstance | null) => void>()

  // 读取不受外层动效尺寸约束的消息内容
  function measure() {
    const next: typeof sizes.value = {}
    elements.forEach((element, id) => { next[id] = { width: element.offsetWidth, height: element.offsetHeight } })
    if (JSON.stringify(next) !== JSON.stringify(sizes.value)) sizes.value = next
  }

  // 批量读取当前插值位置, 供连续更新从屏幕上的实际位置接续
  function snapshot() {
    const rectangles = new Map<number, DOMRect>()
    elements.forEach((element, id) => {
      const node = element.closest<HTMLElement>('.m-message')
      if (sizes.value[id] && node) rectangles.set(id, node.getBoundingClientRect())
    })
    return rectangles
  }

  // 取消旧动画后批量读取目标位置, 只使用变换补偿布局差异
  function animateLayout(rectangles: Map<number, DOMRect>) {
    const nodes = props.items.flatMap((item) => {
      const node = elements.get(item.id)?.closest<HTMLElement>('.m-message')
      return node ? [{ id: item.id, node }] : []
    })
    nodes.forEach(({ id }) => { animations.get(id)?.cancel(); animations.delete(id) })
    if (prefersReducedMotion()) return
    const targets = nodes.map(({ id, node }) => ({ id, node, rectangle: node.getBoundingClientRect() }))
    const timing = targets[0] ? getComputedStyle(targets[0].node) : undefined
    const durationToken = timing?.getPropertyValue('--mh-components-message-motion-duration-default').trim() ?? '300ms'
    const duration = parseFloat(durationToken) * (durationToken.endsWith('ms') ? 1 : 1000)
    const easing = timing?.getPropertyValue('--mh-components-message-motion-easing-standard').trim() || 'ease-out'
    for (const { id, node, rectangle } of targets) {
      const previous = rectangles.get(id)
      if (!previous || !rectangle.width || !rectangle.height) continue
      const x = previous.left + previous.width / 2 - rectangle.left - rectangle.width / 2
      const y = previous.top - rectangle.top
      const width = previous.width / rectangle.width
      const height = previous.height / rectangle.height
      if (Math.abs(x) < 0.5 && Math.abs(y) < 0.5 && Math.abs(width - 1) < 0.005 && Math.abs(height - 1) < 0.005) continue
      const offset = parseFloat(node.style.getPropertyValue('--message-y')) || 0
      const scale = Number(node.style.getPropertyValue('--message-scale')) || 1
      const animation = node.animate([
        { transform: `translateX(calc(-50% + ${x}px)) translateY(${offset + y}px) scale(${scale * width}, ${scale * height})` },
        { transform: `translateX(-50%) translateY(${offset}px) scale(${scale})` }
      ], { duration, easing })
      animations.set(id, animation)
      animation.onfinish = () => { if (animations.get(id) === animation) animations.delete(id) }
    }
  }

  // 同一次列表更新合并自然尺寸测量和位置补偿, 避免先补位再修正尺寸
  async function updateLayout(rectangles = snapshot()) {
    const currentRevision = ++revision
    await nextTick()
    if (disposed || currentRevision !== revision) return
    measure()
    await nextTick()
    if (!disposed && currentRevision === revision) animateLayout(rectangles)
  }

  // 离场前冻结当前动画位置和层级, 保持后层消息从原堆叠位置撤离
  function beforeLeave(element: Element) {
    const node = element as HTMLElement
    const style = getComputedStyle(node)
    const surface = node.querySelector<HTMLElement>('.m-message__surface')
    const surfaceStyle = surface ? getComputedStyle(surface) : style
    const transform = style.transform
    const width = style.width
    const height = style.height
    const zIndex = style.zIndex
    const opacity = surfaceStyle.opacity
    const translate = surfaceStyle.translate
    const scale = surfaceStyle.scale
    const id = Number(node.dataset.messageId)
    animations.get(id)?.cancel()
    animations.delete(id)
    node.style.width = width
    node.style.height = height
    node.style.transform = transform
    node.style.zIndex = zIndex
    node.style.setProperty('--message-leave-opacity', opacity)
    node.style.setProperty('--message-leave-translate', translate)
    node.style.setProperty('--message-leave-scale', scale)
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
    width: `${Math.max(0, ...layout.value.entries.map((entry) => entry.width)) + (props.items.length ? 32 : 0)}px`,
    height: `${(props.expanded ? layout.value.height : layout.value.front?.height ?? 0) + (props.items.length ? 32 : 0)}px`
  }))

  // 仅在展开内容超出视口时允许滚动
  const scrollable = computed(() => props.expanded && layout.value.height + 32 > viewportHeight.value - 48)

  // 同步视口高度以判断消息列表是否需要滚动
  function updateViewportHeight() { viewportHeight.value = window.innerHeight }

  // 将消息自然尺寸与可中断的动画尺寸分离
  function itemStyle(index: number): CSSProperties {
    const entry = layout.value.entries[index]
    const front = layout.value.front
    const stacked = !props.expanded && index > 0
    const size = stacked ? front : entry
    return {
      width: size?.width ? `${size.width}px` : 'max-content',
      height: size?.height ? `${size.height}px` : 'auto',
      '--message-y': `${props.expanded ? entry?.offset ?? 0 : index * -8}px`,
      '--message-scale': props.expanded ? 1 : 1 - index * 0.04,
      zIndex: 3 - index
    }
  }

  // 列表与展开状态变化前保留屏幕位置, 更新后合并执行布局动画
  watch([() => props.items.map((item) => item.id).join(','), () => props.expanded], () => { void updateLayout() }, { flush: 'pre' })

  // 挂载后监听消息尺寸变化并合并每帧测量
  onMounted(() => {
    updateViewportHeight()
    window.addEventListener('resize', updateViewportHeight)
    observer = new ResizeObserver(() => {
      cancelAnimationFrame(frame)
      frame = requestAnimationFrame(() => {
        const rectangles = snapshot()
        const previous = sizes.value
        measure()
        if (previous !== sizes.value) void updateLayout(rectangles)
      })
    })
    elements.forEach((element) => observer?.observe(element))
    measure()
  })

  // 卸载前停止尺寸监听并取消待执行的测量
  onBeforeUnmount(() => {
    disposed = true
    window.removeEventListener('resize', updateViewportHeight)
    observer?.disconnect()
    cancelAnimationFrame(frame)
    animations.forEach((animation) => animation.cancel())
    animations.clear()
  })

  // 返回容器样式, 消息样式和元素引用
  return { hostStyle, itemStyle, elementRef, beforeLeave, scrollable }
}
