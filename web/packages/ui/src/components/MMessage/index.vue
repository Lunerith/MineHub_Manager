<script setup lang="ts">
// 引入依赖
import { onBeforeUnmount } from 'vue'
import MIcon from '../MIcon/index.vue'
import type { MessageEntry } from './types'
import { useMessageLayout } from './useMessageLayout'
import { CircleAlert, CircleCheck, CircleX, Info, X } from 'lucide'

// 定义消息属性和生命周期事件
const props = defineProps<{ items: MessageEntry[]; expanded: boolean }>()
const emit = defineEmits<{ close: [id: number]; expanded: [value: boolean]; left: [id: number] }>()
const icons = { success: CircleCheck, info: Info, warning: CircleAlert, error: CircleX }
const { hostStyle, itemStyle, elementRef } = useMessageLayout(props)
let collapseTimer: ReturnType<typeof setTimeout> | undefined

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

// 离场前冻结当前插值尺寸和位置, 避免前景切换影响旧节点
function beforeLeave(element: Element) {
  const node = element as HTMLElement
  const style = getComputedStyle(node)
  node.style.width = style.width
  node.style.height = style.height
  node.style.transform = style.transform
  node.style.zIndex = '4'
}

// 释放指定消息的离场位置
function afterLeave(element: Element) {
  emit('left', Number((element as HTMLElement).dataset.messageId))
}

onBeforeUnmount(() => clearTimeout(collapseTimer))
</script>

<template>
  <div class="m-message-host" :class="{ 'is-expanded': expanded, 'is-empty': !items.length }" :style="hostStyle" @pointerenter="expand" @pointerleave="collapse">
    <TransitionGroup name="motion-message" @before-leave="beforeLeave" @after-leave="afterLeave">
      <div v-for="(item, index) in items" :key="item.id" :data-message-id="item.id" class="m-message motion-message-item" :class="{ 'is-stacked': !expanded && index > 0 }" :style="itemStyle(index)">
        <div :ref="elementRef(item.id)" class="m-message__body" :class="`m-message--${item.type}`">
          <span class="m-message__icon"><MIcon :icon="icons[item.type]" :size="18" /></span>
          <span class="m-message__content">{{ item.content }}</span>
          <button v-if="item.closable" type="button" class="m-message__close" @click="emit('close', item.id)"><MIcon :icon="X" /></button>
        </div>
      </div>
    </TransitionGroup>
  </div>
</template>

<style scoped lang="scss">
.m-message {
  top: 16px;
  left: 50%;
  overflow: hidden;
  position: absolute;
  box-sizing: border-box;
  color: var(--mh-semantic-color-text-primary);
  font-size: var(--mh-semantic-font-size-body);
  box-shadow: var(--mh-semantic-shadow-floating);
  border-radius: var(--mh-semantic-radius-default);
  background: var(--mh-semantic-color-surface-default);

  &::after {
    inset: 0;
    content: '';
    position: absolute;
    pointer-events: none;
    border-radius: inherit;
    border: 1px solid var(--mh-semantic-color-border-default);
  }

  &-host {
    left: 50%;
    position: fixed;
    transform: translateX(-50%);
    max-width: calc(100vw - 32px);
    top: var(--mh-semantic-spacing-wide);
    z-index: var(--mh-semantic-z-index-message);
  }

  &__body {
    display: flex;
    width: max-content;
    align-items: center;
    box-sizing: border-box;
    gap: var(--mh-semantic-spacing-default);
    max-width: min(480px, calc(100vw - 32px));
    padding: var(--mh-semantic-spacing-relaxed) var(--mh-semantic-spacing-comfortable);
  }

  &__icon {
    flex: none;
    display: flex;
    color: var(--mh-semantic-color-feedback-info-icon);
  }

  &__close {
    border: 0;
    flex: none;
    display: flex;
    cursor: pointer;
    background: transparent;
    padding: var(--mh-semantic-spacing-tight);
    color: var(--mh-semantic-color-icon-secondary);
    border-radius: var(--mh-semantic-radius-default);
  }
}

.m-message-host.is-empty { pointer-events: none; }
.m-message__content { min-width: 0; overflow-wrap: anywhere; }
.m-message.is-stacked .m-message__body { visibility: hidden; }
.m-message.is-stacked { box-shadow: none; pointer-events: none; }
.m-message--error .m-message__icon { color: var(--mh-semantic-color-feedback-error-icon); }
.m-message__close:hover { background: var(--mh-semantic-color-action-text-background-hover); }
.m-message--success .m-message__icon { color: var(--mh-semantic-color-feedback-success-icon); }
.m-message--warning .m-message__icon { color: var(--mh-semantic-color-feedback-warning-icon); }
</style>
