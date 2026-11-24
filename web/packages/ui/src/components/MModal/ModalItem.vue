<script setup lang="ts">
// 引入依赖
import type { ModalEntry } from './types'
import { useFloatingPosition } from '../../composables'
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'

// 定义组件属性和事件
const emit = defineEmits<{ left: [] }>()
const props = defineProps<{ entry: ModalEntry }>()

// 定义定位引用和动效状态
const anchored = ref(false)
const surface = ref<HTMLElement | null>(null)
const backdrop = ref<HTMLElement | null>(null)
const positioning = computed(() => props.entry.visible && anchored.value)
const { reference, floating, floatingStyles, isPositioned, update } = useFloatingPosition({ open: positioning, placement: 'top', strategy: 'fixed' })

let revision = 0
let animation: Animation | undefined
let maskAnimation: Animation | undefined

// 判断触发元素是否可用于定位或动效
function getTrigger() {
  const trigger = props.entry.trigger
  if (!trigger?.isConnected || !trigger.getClientRects().length || getComputedStyle(trigger).visibility !== 'visible') return null
  const rect = trigger.getBoundingClientRect()
  if (rect.bottom <= 0 || rect.right <= 0 || rect.top >= window.innerHeight || rect.left >= window.innerWidth) return null
  return trigger
}

// 在显示前确认定位方式和触发元素
watch(() => props.entry.visible, (visible) => {
  if (!visible) return
  const trigger = getTrigger()
  reference.value = trigger
  anchored.value = Boolean(props.entry.positionAbove && trigger)
}, { immediate: true })

// 根据触发元素和目标表面的位置计算位移
function getOffset(element: HTMLElement) {
  const trigger = getTrigger()
  if (!trigger) return { x: 0, y: 12, scale: 0.98 }
  const source = trigger.getBoundingClientRect()
  const target = (element.parentElement ?? element).getBoundingClientRect()
  return { x: source.left + source.width / 2 - target.left - target.width / 2, y: source.top + source.height / 2 - target.top - target.height / 2, scale: 0.96 }
}

// 根据主题动效变量获取时长和缓动
function getTiming(element: HTMLElement, entering: boolean) {
  const style = getComputedStyle(element)
  const token = style.getPropertyValue(entering ? '--mh-components-modal-motion-duration-default' : '--mh-components-modal-motion-duration-exit').trim()
  const duration = window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 0 : (parseFloat(token) || (entering ? 300 : 180)) * (token.endsWith('ms') ? 1 : 1000)
  const easing = style.getPropertyValue(entering ? '--mh-components-modal-motion-easing-enter' : '--mh-components-modal-motion-easing-exit').trim() || 'ease'
  return { duration, easing, fill: 'both' as const }
}

// 将当前动画状态固定到元素以支持入场中途关闭
function stopAnimation(current: Animation | undefined) {
  if (!current) return
  if (current.playState !== 'idle') current.commitStyles()
  current.cancel()
}

// 等待首次浮层定位, 防止定位前闪动
async function waitForPosition() {
  if (!anchored.value) return
  await nextTick()
  update()
  if (isPositioned.value) return
  await new Promise<void>((resolve) => {
    const stop = watch(isPositioned, (ready) => { if (ready) { stop(); resolve() } }, { flush: 'post' })
    requestAnimationFrame(() => { stop(); resolve() })
  })
}

// 根据来源位置播放入场动效
async function enter(_: Element, done: () => void) {
  const current = ++revision
  await waitForPosition()
  if (current !== revision || !surface.value) return
  const element = surface.value
  const offset = getOffset(element)
  const timing = getTiming(element, true)
  element.style.visibility = 'visible'
  animation = element.animate([
    { opacity: 0, transform: `translate(${offset.x}px, ${offset.y}px) scale(${offset.scale})` },
    { opacity: 1, transform: 'translate(0, 0) scale(1)' }
  ], timing)
  if (backdrop.value) maskAnimation = backdrop.value.animate([{ opacity: 0 }, { opacity: 1 }], timing)
  animation.finished.then(() => { if (current === revision) { animation?.cancel(); maskAnimation?.cancel(); animation = undefined; maskAnimation = undefined; done() } }).catch(() => {})
}

// 从当前显示位置播放离场并在完成后卸载
function leave(root: Element, done: () => void) {
  const current = ++revision
  const element = root.querySelector<HTMLElement>('.m-modal__content')
  const mask = root.querySelector<HTMLElement>('.m-modal__mask')
  if (!element) { done(); return }
  stopAnimation(animation)
  stopAnimation(maskAnimation)
  const offset = getOffset(element)
  const timing = getTiming(element, false)
  element.style.visibility = 'visible'
  animation = element.animate([
    { opacity: getComputedStyle(element).opacity, transform: getComputedStyle(element).transform },
    { opacity: 0, transform: `translate(${offset.x}px, ${offset.y}px) scale(${offset.scale})` }
  ], timing)
  if (mask) maskAnimation = mask.animate([{ opacity: getComputedStyle(mask).opacity }, { opacity: 0 }], timing)
  animation.finished.then(() => { if (current === revision) { animation = undefined; maskAnimation = undefined; done() } }).catch(() => {})
}

// 取消未完成的定位和动效
onBeforeUnmount(() => { revision++; animation?.cancel(); maskAnimation?.cancel() })
</script>

<template>
  <Transition appear :css="false" @enter="enter" @leave="leave" @after-leave="emit('left')">
    <div v-if="entry.visible" class="m-modal" :class="{ 'm-modal--unmasked': !entry.mask }">
      <div v-if="entry.mask" ref="backdrop" class="m-modal__mask" />
      <div
        class="m-modal__position"
        :class="{ 'is-anchored': anchored }"
        :style="anchored ? floatingStyles : undefined"
        :ref="(element) => { floating = element as HTMLElement | null }">
        <div ref="surface" class="m-modal__content">
          <component :is="entry.content" />
        </div>
      </div>
    </div>
  </Transition>
</template>

<style scoped lang="scss">
.m-modal {
  inset: 0;
  display: flex;
  position: fixed;
  align-items: center;
  box-sizing: border-box;
  justify-content: center;
  z-index: var(--mh-components-modal-z-index-modal);
  padding: var(--mh-components-modal-spacing-comfortable);

  &__position {
    min-width: 0;
    max-width: 100%;
    max-height: 100%;
    position: relative;
    pointer-events: auto;
  }

  &__mask {
    inset: 0;
    position: absolute;
    background: var(--mh-components-modal-mask);
  }

  &__content {
    overflow: auto;
    max-width: 100%;
    visibility: hidden;
    max-height: inherit;
  }

  &__position.is-anchored {
    max-width: calc(100vw - 2 * var(--mh-components-modal-spacing-comfortable));
    max-height: calc(100dvh - 2 * var(--mh-components-modal-spacing-comfortable));
  }

  &--unmasked { pointer-events: none; }
}
</style>
