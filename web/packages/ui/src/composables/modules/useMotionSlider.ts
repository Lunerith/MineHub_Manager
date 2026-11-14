// 引入依赖
import type { CSSProperties, Ref } from 'vue'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'


// 定义滑块定位所需的元素
export interface MotionSliderOptions {
  observe?: Readonly<Ref<readonly Element[]>>
  target: Readonly<Ref<HTMLElement | null | undefined>>
  container: Readonly<Ref<HTMLElement | null | undefined>>
}

// 定义滑块位置和同步接口
export interface MotionSliderResult {
  sliderReady: Ref<boolean>
  sliderStyle: Ref<CSSProperties>
  updateSlider: (animate?: boolean) => void
}

// 跟踪目标元素的位置和尺寸, 并区分目标切换与布局变化
export function useMotionSlider(options: MotionSliderOptions): MotionSliderResult {
  const sliderReady = ref(false)
  const sliderStyle = ref<CSSProperties>({ opacity: 0 })
  let resizeObserver: ResizeObserver | undefined
  let observedSizes = new Map<Element, { width: number, height: number }>()

  // 同步滑块位置, 布局变化时直接跟随目标
  function updateSlider(animate = false) {
    const container = options.container.value
    const target = options.target.value
    if (!container || !target || !container.contains(target)) {
      sliderReady.value = false
      sliderStyle.value = { opacity: 0 }
      return
    }

    const containerRect = container.getBoundingClientRect()
    const targetRect = target.getBoundingClientRect()
    sliderReady.value = animate && sliderStyle.value.opacity === 1
    sliderStyle.value = {
      opacity: 1,
      width: `${targetRect.width}px`,
      height: `${targetRect.height}px`,
      transform: `translate(${targetRect.left - containerRect.left - container.clientLeft + container.scrollLeft}px, ${targetRect.top - containerRect.top - container.clientTop + container.scrollTop}px)`
    }
  }

  // 重新绑定尺寸观察, 忽略元素刚加入观察时的初始通知
  function observeElements() {
    resizeObserver?.disconnect()
    observedSizes = new Map()
    const elements = [options.container.value, options.target.value, ...(options.observe?.value ?? [])]
    for (const element of elements) {
      if (!element || observedSizes.has(element)) continue
      const rect = element.getBoundingClientRect()
      observedSizes.set(element, { width: rect.width, height: rect.height })
      resizeObserver?.observe(element)
    }
  }

  // 仅在已观察元素的尺寸实际变化时同步布局
  function handleResize(entries: ResizeObserverEntry[]) {
    let changed = false
    for (const { target } of entries) {
      const rect = target.getBoundingClientRect()
      const previous = observedSizes.get(target)
      if (previous && (previous.width !== rect.width || previous.height !== rect.height)) changed = true
      observedSizes.set(target, { width: rect.width, height: rect.height })
    }
    if (changed) updateSlider()
  }

  // 挂载后初始化观察与滑块位置
  onMounted(() => {
    resizeObserver = new ResizeObserver(handleResize)
    observeElements()
    updateSlider()
  })

  // 目标切换时启用过渡, 容器变化时直接定位
  watch([options.container, options.target], ([container, target], [previousContainer, previousTarget]) => {
    observeElements()
    updateSlider(container === previousContainer && target !== previousTarget)
  }, { flush: 'post' })

  // 额外观察的布局元素变化时重新绑定并同步
  if (options.observe) {
    watch(options.observe, () => {
      observeElements()
      updateSlider()
    }, { flush: 'post' })
  }

  // 卸载前停止尺寸观察
  onBeforeUnmount(() => { resizeObserver?.disconnect() })

  // 导出
  return { sliderStyle, sliderReady, updateSlider }
}
