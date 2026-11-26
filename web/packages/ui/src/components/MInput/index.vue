<script setup lang="ts">
// 引入依赖
import { Eye, EyeOff } from 'lucide'
import MIcon from '../MIcon/index.vue'
import { formItemKey } from '../MForm/context'
import type { MInputProps, MInputEmits } from './types'
import { computed, inject, ref, useAttrs, watch } from 'vue'
import { resolveLayoutSize } from '../../utils'

// 定义组件选项和插槽
defineOptions({ name: 'MInput', inheritAttrs: false })
defineSlots<{ prefix?: () => unknown; suffix?: () => unknown }>()

// 定义组件属性
const props = withDefaults(defineProps<MInputProps>(), {
  type: 'text',
  modelValue: '',
  size: 'medium',
  placeholder: '',
  disabled: false,
  readonly: false
})

// 定义组件事件
const emit = defineEmits<MInputEmits>()


// 分离容器样式与原生输入属性
const attrs = useAttrs()
const passwordVisible = ref(false)
const input = ref<HTMLInputElement>()
const formItem = inject(formItemKey, null)
const isError = computed(() => props.status === 'error' || !!formItem?.error.value)
const isDisabled = computed(() => props.disabled || (formItem?.disabled.value ?? false))
const width = computed(() => props.width === undefined ? undefined : resolveLayoutSize(props.width))
const value = computed({
  get: () => props.modelValue,
  set: (nextValue: string) => {
    formItem?.invalidate()
    emit('update:modelValue', nextValue)
  }
})

// 输入类型改变时恢复密码隐藏状态
watch(() => props.type, () => { passwordVisible.value = false })

// 获取传递给原生输入框的属性
function getInputAttrs() { return Object.fromEntries(Object.entries(attrs).filter(([key]) => key !== 'class' && key !== 'style')) }

// 暴露原生输入操作
defineExpose({
  blur: () => input.value?.blur(),
  focus: () => input.value?.focus(),
  select: () => input.value?.select()
})
</script>

<template>
  <div
    class="m-input"
    @click.self="input?.focus()"
    :style="[{ width }, attrs.style]"
    :class="[`m-input--${size}`, { 'is-disabled': isDisabled, 'is-error': isError }, attrs.class]">
    <span v-if="$slots.prefix" class="m-input__affix">
      <slot name="prefix" />
    </span>
    <input
      ref="input"
      v-model="value"
      :readonly="readonly"
      :disabled="isDisabled"
      v-bind="getInputAttrs()"
      class="m-input__control"
      :placeholder="placeholder"
      :type="type === 'password' && passwordVisible ? 'text' : type"
      @focus="emit('focus', $event)" @blur="emit('blur', $event); formItem?.notify('blur')"
      @change="emit('change', ($event.target as HTMLInputElement).value); formItem?.notify('change')">
    <span v-if="$slots.suffix" class="m-input__affix"><slot name="suffix" /></span>
    <button
      type="button"
      :disabled="isDisabled"
      class="m-input__action"
      v-if="type === 'password'"
      :title="passwordVisible ? '隐藏密码' : '显示密码'"
      @mousedown.prevent @click="passwordVisible = !passwordVisible">
      <MIcon :icon="passwordVisible ? EyeOff : Eye" />
    </button>
  </div>
</template>

<style scoped lang="scss">
.m-input {
  width: 100%;
  min-width: 0;
  cursor: text;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  gap: var(--mh-components-input-gap);
  color: var(--mh-components-input-text-default);
  border-radius: var(--mh-components-input-radius);
  background: var(--mh-components-input-background-default);
  border: 1px solid var(--mh-components-input-border-default);
  transition:
    border-color var(--mh-components-input-motion-duration-default) var(--mh-components-input-motion-easing-standard),
    background-color var(--mh-components-input-motion-duration-default) var(--mh-components-input-motion-easing-standard);

  &__affix {
    flex: none;
    user-select: none;
    align-items: center;
    display: inline-flex;
    color: var(--mh-components-input-icon-default);
  }

  &__control {
    width: 0;
    border: 0;
    padding: 0;
    outline: 0;
    min-width: 0;
    font: inherit;
    color: inherit;
    flex: 1 1 auto;
    line-height: inherit;
    background: transparent;

    &:disabled { cursor: not-allowed; }
    &::-ms-reveal, &::-ms-clear { display: none; }
    &::placeholder { color: var(--mh-components-input-text-placeholder); }
    &[type='password']:not(:placeholder-shown) { font-size: 1.15em; letter-spacing: var(--mh-components-input-spacing-tight); }
  }

  &__action {
    flex: none;
    cursor: pointer;
    align-items: center;
    display: inline-flex;
    justify-content: center;
    box-sizing: content-box;
    background: transparent;
    width: var(--mh-components-input-spacing-wide);
    height: var(--mh-components-input-spacing-wide);
    padding: var(--mh-components-input-spacing-tight);
    color: var(--mh-components-input-icon-default);
    margin: calc(-1 * var(--mh-components-input-spacing-tight));
    border: 0; border-radius: var(--mh-components-input-radius);

    transition:
      color var(--mh-components-input-motion-duration-default) var(--mh-components-input-motion-easing-standard),
      background-color var(--mh-components-input-motion-duration-default) var(--mh-components-input-motion-easing-standard); }

  &.is-error { border-color: var(--mh-components-input-border-error); }
  &.is-disabled &__affix { color: var(--mh-components-input-icon-disabled); }
  &__action:active:not(:disabled) { background: var(--mh-components-input-action-active); }
  &__action:disabled { color: var(--mh-components-input-icon-disabled); cursor: not-allowed; }
  &:hover:not(.is-disabled):not(.is-error) { border-color: var(--mh-components-input-border-hover); }
  &__action:hover:not(:disabled) { background: var(--mh-components-input-action-hover); color: var(--mh-components-input-icon-hover); }
  &.is-disabled { background: var(--mh-components-input-background-disabled); color: var(--mh-components-input-text-disabled); cursor: not-allowed; }

  @each $size in small, medium {
    &--#{$size} {
      height: var(--mh-components-input-size-#{$size}-height);
      font-size: var(--mh-components-input-size-#{$size}-font-size);
      padding: 0 var(--mh-components-input-size-#{$size}-padding-horizontal);
    }
  }
}
</style>
