<script setup lang="ts">
// 引入依赖
import { computed, inject } from 'vue'
import { formItemKey } from '../MForm/context'
import type { MSwitchEmits, MSwitchProps } from './types'

// 定义组件名称和属性
defineOptions({ name: 'MSwitch' })
const props = withDefaults(defineProps<MSwitchProps>(), {
  size: 'medium',
  disabled: false,
  modelValue: false
})

// 定义组件事件和表单状态
const emit = defineEmits<MSwitchEmits>()
const formItem = inject(formItemKey, null)
const isDisabled = computed(() => props.disabled || (formItem?.disabled.value ?? false))

// 切换受控值并通知表单项校验
function toggle() {
  if (isDisabled.value) return
  const value = !props.modelValue
  formItem?.invalidate()
  emit('update:modelValue', value)
  emit('change', value)
  formItem?.notify('change')
}
</script>

<template>
  <button
    type="button"
    class="m-switch"
    :disabled="isDisabled"
    :class="[`m-switch--${props.size}`, { 'is-checked': props.modelValue }]"
    @click="toggle"
    @blur="formItem?.notify('blur')">
    <span class="m-switch__thumb motion-slider--active" />
  </button>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

.m-switch {
  border: 0;
  padding: 0;
  flex: none;
  cursor: pointer;
  position: relative;
  display: inline-flex;
  align-items: center;
  box-sizing: border-box;
  border-radius: var(--mh-components-switch-radius);
  background: var(--mh-components-switch-track-off);
  @include motion.transition(
    $property: background-color,
    $duration: var(--mh-components-switch-motion-duration),
    $easing: var(--mh-components-switch-motion-easing)
  );

  &__thumb {
    position: absolute;
    left: var(--mh-components-switch-padding);
    background: var(--mh-components-switch-thumb);
    border-radius: var(--mh-components-switch-radius);
    box-shadow: var(--mh-components-switch-thumb-shadow);
    --motion-slider-easing: var(--mh-components-switch-motion-easing);
    --motion-slider-duration: var(--mh-components-switch-motion-duration);
  }

  &.is-checked { background: var(--mh-components-switch-track-on); }
  &:hover:not(:disabled) { background: var(--mh-components-switch-track-off-hover); }
  &:disabled { cursor: not-allowed; opacity: var(--mh-components-switch-disabled-opacity); }
  &.is-checked:hover:not(:disabled) { background: var(--mh-components-switch-track-on-hover); }

  @each $size in small, medium {
    &--#{$size} {
      width: var(--mh-components-switch-size-#{$size}-width);
      height: var(--mh-components-switch-size-#{$size}-height);

      .m-switch__thumb {
        width: var(--mh-components-switch-size-#{$size}-thumb);
        height: var(--mh-components-switch-size-#{$size}-thumb);
      }

      &.is-checked .m-switch__thumb {
        transform: translateX(calc(var(--mh-components-switch-size-#{$size}-width) - var(--mh-components-switch-size-#{$size}-thumb) - 2 * var(--mh-components-switch-padding)));
      }
    }
  }
}
</style>
