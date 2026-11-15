// 引入依赖
import { computed, ref, toValue, watch } from 'vue'
import type { CSSProperties, MaybeRefOrGetter, Ref } from 'vue'
import { autoUpdate, flip, offset, shift, size, useFloating } from '@floating-ui/vue'

// 定义浮层方向和定位策略
export type FloatingStrategy = 'absolute' | 'fixed'
export type FloatingPlacement = 'top' | 'bottom' | 'left' | 'right'

// 定义浮层定位配置
export interface FloatingPositionOptions {
  open: Readonly<Ref<boolean>>
  offset?: MaybeRefOrGetter<number>
  matchReferenceWidth?: boolean
  padding?: MaybeRefOrGetter<number>
  strategy?: MaybeRefOrGetter<FloatingStrategy>
  placement?: MaybeRefOrGetter<FloatingPlacement>
}

// 定义浮层定位结果
export interface FloatingPositionResult {
  update: () => void
  floating: Ref<HTMLElement | null>
  reference: Ref<HTMLElement | null>
  isPositioned: Readonly<Ref<boolean>>
  placement: Readonly<Ref<FloatingPlacement>>
  floatingStyles: Readonly<Ref<CSSProperties>>
}

// 计算浮层位置并在显示时自动跟随参考元素
export function useFloatingPosition(options: FloatingPositionOptions): FloatingPositionResult {
  const floating = ref<HTMLElement | null>(null)
  const reference = ref<HTMLElement | null>(null)
  const strategy = computed(() => toValue(options.strategy ?? 'absolute'))
  const preferredPlacement = computed(() => toValue(options.placement ?? 'bottom'))
  const placement = computed(() => position.placement.value.split('-')[0] as FloatingPlacement)
  const middleware = computed(() => {
    const gap = toValue(options.offset ?? 8)
    const padding = toValue(options.padding ?? 8)
    const steps = [offset(gap), flip({ padding }), shift({ padding })]
    if (options.matchReferenceWidth) steps.push(size({ padding, apply({ rects, availableHeight, elements }) {
      Object.assign(elements.floating.style, { width: `${rects.reference.width}px`, maxHeight: `${Math.max(0, Math.min(availableHeight, 240))}px` })
    } }))
    return steps
  })
  const position = useFloating(reference, floating, { open: options.open, placement: preferredPlacement, strategy, middleware })

  // 浮层可见且元素就绪时监听布局变化, 关闭或替换元素时清理
  watch([options.open, reference, floating], ([open, referenceElement, floatingElement], _, onCleanup) => {
    if (!open || !referenceElement || !floatingElement) return
    onCleanup(autoUpdate(referenceElement, floatingElement, position.update))
  }, { immediate: true, flush: 'post' })

  // 导出
  return { reference, floating, floatingStyles: position.floatingStyles, placement, isPositioned: position.isPositioned, update: position.update }
}
