<script setup lang="ts">
// 引入依赖
import { LoaderCircle } from 'lucide'
import MIcon from '../MIcon/index.vue'
import type { MButtonProps } from './types'
import { computed, nextTick, onBeforeUnmount, ref } from 'vue'

// 定义组件名称
defineOptions({
  name: 'MButton'
})

// 定义组件属性
const props = withDefaults(defineProps<MButtonProps>(), {
  type: 'primary',
  size: 'medium',
  circle: false,
  disabled: false,
  loading: false
})

// 计算按钮禁用状态
const isDisabled = computed(() => props.disabled || props.loading)

// 定义波纹动效状态
let ripplePlayId = 0
let rippleTimer: number | undefined

const isRippleActive = ref(false)
const rippleElement = ref<HTMLElement | null>(null)


// 清理波纹动效定时器
onBeforeUnmount(() => {
  ripplePlayId++
  if (rippleTimer !== undefined) window.clearTimeout(rippleTimer)
})

// 计算按钮图标
const buttonIcon = computed(() => props.loading ? LoaderCircle : props.icon)

// 计算按钮样式类名
const buttonClass = computed(() => [
  `m-button--${props.type}`,
  `m-button--${props.size}`,
  {
    'm-button--circle': props.circle,
    'm-button--disabled': props.disabled,
    'm-button--loading': props.loading
  }
])

// 触发并重启动效波纹
const handleClick = () => {
  if (isDisabled.value || props.type === 'text') return
  if (rippleTimer !== undefined) window.clearTimeout(rippleTimer)
  isRippleActive.value = false
  const currentPlayId = ++ripplePlayId
  void nextTick(() => {
    if (currentPlayId !== ripplePlayId || !rippleElement.value || isDisabled.value || props.type === 'text') return
    void rippleElement.value?.offsetHeight
    isRippleActive.value = true
    rippleTimer = window.setTimeout(() => {
      isRippleActive.value = false
      rippleTimer = undefined
    }, 1000)
  })
}
</script>

<template>
  <button class="m-button" type="button" :class="buttonClass" :disabled="isDisabled" @click="handleClick">
    <span v-if="buttonIcon" class="m-button__icon" :class="{ 'motion-spin': props.loading }"><MIcon :icon="buttonIcon" /></span>
    <span v-if="!props.circle && $slots.default" class="m-button__label"><slot /></span>
    <span v-if="props.type !== 'text'" ref="rippleElement" class="m-button__ripple motion-ripple" :class="{ 'motion-ripple--active': isRippleActive }" aria-hidden="true"/>
  </button>
</template>

<style scoped lang="scss">
$button-types: primary, success, warning, error, info, text;

.m-button {
  padding: 0;
  min-width: 0;
  font: inherit;
  color: inherit;
  max-width: 100%;
  cursor: pointer;
  appearance: none;
  position: relative;
  width: fit-content;
  align-items: center;
  justify-self: start;
  display: inline-flex;
  align-self: flex-start;
  box-sizing: border-box;
  justify-content: center;
  border: 1px solid transparent;
  background-color: transparent;
  interpolate-size: allow-keywords;
  gap: var(--mh-semantic-spacing-compact);
  border-radius: var(--mh-semantic-radius-default);
  line-height: var(--mh-semantic-line-height-body);
  box-shadow: var(--mh-components-button-shadow-default);
  transition:
    color var(--mh-semantic-motion-duration-fast) var(--mh-semantic-motion-easing-standard),
    width var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
    box-shadow var(--mh-semantic-motion-duration-fast) var(--mh-semantic-motion-easing-standard),
    border-color var(--mh-semantic-motion-duration-fast) var(--mh-semantic-motion-easing-standard),
    background-color var(--mh-semantic-motion-duration-fast) var(--mh-semantic-motion-easing-standard);

  &--circle {
    padding: 0;
    width: 32px;
    height: 32px;
    flex: 0 0 32px;
    border-radius: var(--mh-semantic-radius-pill);
  }

  &__ripple { inset: -1px; }
  &--circle &__ripple { border-radius: 50%; }
  &__icon { flex-shrink: 0; }
  &--text { box-shadow: none; }
  &__label { white-space: nowrap; }
  &__icon, &__label { align-items: center; display: inline-flex; }

  @each $type in $button-types {
    &--#{$type} {
      color: var(--mh-components-button-#{$type}-text-default);
      border-color: var(--mh-components-button-#{$type}-border-default);
      --motion-ripple-color: var(--mh-components-button-#{$type}-ripple-color);
      background-color: var(--mh-components-button-#{$type}-background-default);

      &:hover:not(:disabled) {
        border-color: var(--mh-components-button-#{$type}-border-hover);
        background-color: var(--mh-components-button-#{$type}-background-hover);
      }

      &:active:not(:disabled) {
        border-color: var(--mh-components-button-#{$type}-border-active);
        background-color: var(--mh-components-button-#{$type}-background-active);
      }

      &:disabled {
        cursor: not-allowed;
        color: var(--mh-components-button-#{$type}-text-disabled);
        border-color: var(--mh-components-button-#{$type}-border-disabled);
        background-color: var(--mh-components-button-#{$type}-background-disabled);
      }
    }
  }

  @each $size in small, medium, large {
    &--#{$size} {
      font-size: var(--mh-components-button-size-#{$size}-font-size);
      &:not(.m-button--circle) { padding: var(--mh-components-button-size-#{$size}-padding-vertical) var(--mh-components-button-size-#{$size}-padding-horizontal); }

    }
  }
}
</style>
