<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import type { MButtonProps } from './types'

// 定义组件属性
defineOptions({
  name: 'MButton',
  inheritAttrs: false
})

const props = withDefaults(defineProps<MButtonProps>(), {
  variant: 'primary',
  nativeType: 'button',
  disabled: false,
  loading: false
})

// 定义按钮状态
const isDisabled = computed(() => props.disabled || props.loading)
</script>

<template>
  <button
    v-bind="$attrs"
    class="m-button"
    :class="`m-button--${variant}`"
    :type="nativeType"
    :disabled="isDisabled"
    :aria-busy="loading || undefined"
  >
    <span v-if="loading" class="m-button__loader" aria-hidden="true" />
    <span class="m-button__content" :class="{ 'm-button__content--loading': loading }">
      <slot />
    </span>
  </button>
</template>

<style scoped lang="scss">
.m-button {
  --m-button-background: #2563eb;
  --m-button-background-hover: #1d4ed8;
  --m-button-border: transparent;
  --m-button-color: #fff;

  display: inline-flex;
  position: relative;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-height: 36px;
  padding: 0 16px;
  border: 1px solid var(--m-button-border);
  border-radius: 6px;
  background: var(--m-button-background);
  color: var(--m-button-color);
  cursor: pointer;
  font: inherit;
  transition: background-color 160ms ease, border-color 160ms ease, color 160ms ease;

  &:hover:not(:disabled) {
    background: var(--m-button-background-hover);
  }

  &:disabled {
    cursor: not-allowed;
    opacity: 0.56;
  }

  &--secondary {
    --m-button-background: #fff;
    --m-button-background-hover: #f5f5f5;
    --m-button-border: #d4d4d4;
    --m-button-color: #262626;
  }

  &--ghost {
    --m-button-background: transparent;
    --m-button-background-hover: #f5f5f5;
    --m-button-color: #262626;
  }

  &__content--loading {
    visibility: hidden;
  }

  &__loader {
    position: absolute;
    width: 14px;
    height: 14px;
    border: 2px solid currentColor;
    border-right-color: transparent;
    border-radius: 50%;
    animation: m-button-spin 700ms linear infinite;
  }
}

@keyframes m-button-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (prefers-reduced-motion: reduce) {
  .m-button {
    transition-duration: 0ms;

    &__loader {
      animation-duration: 0ms;
    }
  }
}
</style>
