<script setup lang="ts">
// 引入依赖
import { onBeforeUnmount } from 'vue'
import MIcon from '../MIcon/index.vue'
import type { MessageEntry } from './types'
import { useMessageLayout } from './useMessageLayout'
import { CircleAlert, CircleCheck, CircleX, Info, X } from 'lucide'

// 定义消息属性和生命周期事件
const props = defineProps<{
  expanded: boolean
  items: MessageEntry[]
}>()

// 定义组件事件
const emit = defineEmits<{
  left: [id: number]
  close: [id: number]
  expanded: [value: boolean]
}>()

// 定义开关计时器
let collapseTimer: ReturnType<typeof setTimeout> | undefined

// 定义变量
const transitions = new Map<Element, () => void>()
const { hostStyle, itemStyle, elementRef, beforeLeave, scrollable } = useMessageLayout(props)
const icons = { success: CircleCheck, info: Info, warning: CircleAlert, error: CircleX }

// 悬浮进入时立即展开并取消延迟收起
function expand(event: PointerEvent) {
  if (event.pointerType === 'touch') return
  clearTimeout(collapseTimer)
  emit('expanded', true)
}

// 延迟收起以避免快速跨越区域边缘时抖动
function collapse() {
  clearTimeout(collapseTimer)
  collapseTimer = setTimeout(() => emit('expanded', false), 100)
}

// 取消嵌套表面的过渡监听和兜底计时
function cancelTransition(element: Element) {
  transitions.get(element)?.()
  transitions.delete(element)
}

// 等待内层表面完成出入场, 保持外层布局测量不受缩放影响
function waitForTransition(element: Element, done: () => void) {
  cancelTransition(element)
  const surface = element.querySelector<HTMLElement>('.m-message__surface')
  if (!surface) { done(); return }
  const style = getComputedStyle(surface)
  const durations = style.transitionDuration.split(',').map((value) => parseFloat(value) * (value.trim().endsWith('ms') ? 1 : 1000))
  const delays = style.transitionDelay.split(',').map((value) => parseFloat(value) * (value.trim().endsWith('ms') ? 1 : 1000))
  const duration = Math.max(0, ...durations.map((value, index) => value + (delays[index % delays.length] ?? 0)))
  if (duration < 1) { done(); return }
  const finish = () => { cancelTransition(element); done() }
  const onEnd = (event: TransitionEvent) => { if (event.target === surface && event.propertyName === 'opacity') finish() }
  const timer = setTimeout(finish, duration + 32)
  surface.addEventListener('transitionend', onEnd)
  transitions.set(element, () => { clearTimeout(timer); surface.removeEventListener('transitionend', onEnd) })
}

// 释放指定消息的离场位置
function afterLeave(element: Element) { emit('left', Number((element as HTMLElement).dataset.messageId)) }

// 清理计时器
onBeforeUnmount(() => { clearTimeout(collapseTimer); transitions.forEach((cleanup) => cleanup()); transitions.clear() })
</script>

<template>
  <div class="m-message-host" :class="{ 'is-expanded': expanded, 'is-scrollable': scrollable, 'is-empty': !items.length }" :style="hostStyle" @pointerenter="expand" @pointerleave="collapse">
    <TransitionGroup
      name="motion-message"
      @after-leave="afterLeave"
      @enter="waitForTransition"
      @leave="waitForTransition"
      @before-leave="beforeLeave"
      @enter-cancelled="cancelTransition"
      @leave-cancelled="cancelTransition">
      <div
        :key="item.id"
        :style="itemStyle(index)"
        :data-message-id="item.id"
        v-for="(item, index) in items"
        class="m-message motion-message-item"
        :class="{ 'is-stacked': !expanded && index > 0 }">
        <div class="m-message__surface">
          <div :ref="elementRef(item.id)" class="m-message__body" :class="`m-message--${item.type}`">
            <span class="m-message__icon"><MIcon :icon="icons[item.type]" :size="18" /></span>
            <span class="m-message__content">{{ item.content }}</span>
            <button v-if="item.closable" type="button" class="m-message__close" @click="emit('close', item.id)">
              <MIcon :icon="X" />
            </button>
          </div>
        </div>
      </div>
    </TransitionGroup>
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

.m-message {
  top: 16px;
  left: 50%;
  position: absolute;
  box-sizing: border-box;
  color: var(--mh-components-message-color-text-primary);
  font-size: var(--mh-components-message-font-size-body);

  &__surface {
    width: 100%;
    height: 100%;
    overflow: hidden;
    position: relative;
    box-shadow: var(--mh-components-message-shadow-floating);
    border-radius: var(--mh-components-message-radius-default);
    background: var(--mh-components-message-color-surface-default);

    &::after {
      inset: 0;
      content: '';
      position: absolute;
      pointer-events: none;
      border-radius: inherit;
      border: 1px solid var(--mh-components-message-color-border-default);
    }
  }

  &-host {
    left: 50%;
    position: fixed;
    transform: translateX(-50%);
    max-width: calc(100vw - 32px);
    top: var(--mh-components-message-spacing-wide);
    z-index: var(--mh-components-message-z-index-message);
    max-height: calc(100dvh - 48px);
    scrollbar-width: thin;
  }

  &__body {
    display: flex;
    width: max-content;
    align-items: center;
    box-sizing: border-box;
    max-width: min(480px, calc(100vw - 32px));
    gap: var(--mh-components-message-spacing-default);
    padding: var(--mh-components-message-spacing-relaxed) var(--mh-components-message-spacing-comfortable);
    @include motion.transition(
      $property: opacity,
      $duration: var(--mh-components-message-motion-duration-fast),
      $easing: var(--mh-components-message-motion-easing-standard)
    );
  }

  &__icon {
    flex: none;
    display: flex;
    color: var(--mh-components-message-color-feedback-info-icon);
  }

  &__close {
    border: 0;
    flex: none;
    display: flex;
    cursor: pointer;
    background: transparent;
    padding: var(--mh-components-message-spacing-tight);
    color: var(--mh-components-message-color-icon-secondary);
    border-radius: var(--mh-components-message-radius-default);
  }
}

.m-message.is-stacked { pointer-events: none; }
.m-message-host.is-empty { pointer-events: none; }
.m-message.is-stacked .m-message__body { opacity: 0; }
.m-message-host.is-expanded { overflow: hidden; }
.m-message-host.is-scrollable { overflow-y: auto; }
.m-message__content { min-width: 0; overflow-wrap: anywhere; }
.m-message.is-stacked .m-message__surface { box-shadow: none; }
.m-message--error .m-message__icon { color: var(--mh-components-message-color-feedback-error-icon); }
.m-message__close:hover { background: var(--mh-components-message-color-action-text-background-hover); }
.m-message--success .m-message__icon { color: var(--mh-components-message-color-feedback-success-icon); }
.m-message--warning .m-message__icon { color: var(--mh-components-message-color-feedback-warning-icon); }
</style>
