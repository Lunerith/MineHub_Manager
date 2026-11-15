<script setup lang="ts">
// 引入依赖
import type { StatusIndicatorProps } from './types'

// 定义组件名称
defineOptions({ name: 'StatusIndicator' })

// 定义组件属性
withDefaults(defineProps<StatusIndicatorProps>(), {
  status: 'gray',
  motion: 'none'
})
</script>

<template>
  <span class="m-status-indicator" :class="[`m-status-indicator--${status}`, `m-status-indicator--${motion}`]">
    <span class="m-status-indicator__dot" />
    <span v-if="$slots.default" class="m-status-indicator__label"><slot /></span>
  </span>
</template>

<style scoped lang="scss">
@use '@minehub/ui/motion/mixins' as motion;

@include motion.keyframes(status-indicator-breath) {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.55; transform: scale(0.85); }
}

@include motion.keyframes(status-indicator-pulse) {
  0% { opacity: 0.5; transform: scale(1); }
  100% { opacity: 0; transform: scale(2.2); }
}

.m-status-indicator {
  user-select: none;
  align-items: center;
  display: inline-flex;
  gap: var(--mh-semantic-spacing-default);
  color: var(--mh-semantic-color-text-primary);
  font-size: var(--mh-semantic-font-size-caption);
  line-height: var(--mh-semantic-line-height-body);

  &__dot {
    flex: none;
    border-radius: 50%;
    position: relative;
    background: currentColor;
    width: var(--mh-semantic-spacing-default);
    height: var(--mh-semantic-spacing-default);
    color: var(--mh-semantic-color-icon-secondary);
  }

  &--success, &--warning, &--error {
    &.m-status-indicator--breath .m-status-indicator__dot {
      @include motion.animation(
        $duration: 2000ms,
        $easing: ease-in-out,
        $iteration-count: infinite,
        $name: status-indicator-breath
      );
    }

    &.m-status-indicator--pulse .m-status-indicator__dot::after {
      inset: 0;
      content: '';
      position: absolute;
      pointer-events: none;
      border-radius: inherit;
      background: currentColor;
      @include motion.animation(
        $duration: 1600ms,
        $iteration-count: infinite,
        $name: status-indicator-pulse,
        $easing: var(--mh-semantic-motion-easing-enter),
      );
    }
  }

  &__label { min-width: 0; }
  &--error &__dot { color: var(--mh-semantic-color-feedback-error-icon); }
  &--success &__dot { color: var(--mh-semantic-color-feedback-success-icon); }
  &--warning &__dot { color: var(--mh-semantic-color-feedback-warning-icon); }
}
</style>
