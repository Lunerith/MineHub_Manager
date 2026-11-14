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
  --m-button-background: var(--mh-button-primary-bg);
  --m-button-background-hover: var(--mh-button-primary-hover);
  --m-button-background-active: var(--mh-button-primary-active);
  --m-button-border: transparent;
  --m-button-color: var(--mh-button-primary-text);

  display: inline-flex;
  position: relative;
  align-items: center;
  justify-content: center;
  gap: var(--mh-button-gap);
  min-height: 36px;
  padding: 0 var(--mh-button-padding-x);
  border: 1px solid var(--m-button-border);
  border-radius: var(--mh-button-radius);
  background: var(--m-button-background);
  color: var(--m-button-color);
  cursor: pointer;
  font: inherit;
  transition: background-color var(--mh-button-duration) var(--mh-button-easing), border-color var(--mh-button-duration) var(--mh-button-easing), color var(--mh-button-duration) var(--mh-button-easing);

  &:hover:not(:disabled) {
    background: var(--m-button-background-hover);
  }

  &:active:not(:disabled) {
    background: var(--m-button-background-active);
  }

  &:disabled {
    cursor: not-allowed;
    opacity: var(--mh-button-disabled-opacity);
  }

  &--secondary {
    --m-button-background: var(--mh-button-secondary-bg);
    --m-button-background-hover: var(--mh-button-secondary-hover);
    --m-button-background-active: var(--mh-button-secondary-active);
    --m-button-border: var(--mh-button-secondary-border);
    --m-button-color: var(--mh-button-secondary-text);
  }

  &--ghost {
    --m-button-background: var(--mh-button-ghost-bg);
    --m-button-background-hover: var(--mh-button-ghost-hover);
    --m-button-background-active: var(--mh-button-ghost-active);
    --m-button-color: var(--mh-button-secondary-text);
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
    animation: mh-spin 700ms linear infinite;
  }
}

</style>
