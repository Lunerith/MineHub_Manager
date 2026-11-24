<script setup lang="ts">
// 引入依赖
import { Eye, EyeOff } from 'lucide'
import MIcon from '../MIcon/index.vue'
import { computed, inject, ref, useAttrs, watch } from 'vue'
import { formItemKey } from '../MForm/context'
import type { MInputProps, MInputEmits } from './types'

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
const formItem = inject(formItemKey, null)
const isDisabled = computed(() => props.disabled || (formItem?.disabled.value ?? false))
const isError = computed(() => props.status === 'error' || !!formItem?.error.value)
const passwordVisible = ref(false)
const input = ref<HTMLInputElement>()
const width = computed(() => typeof props.width === 'number' ? `${props.width}px` : props.width)
const value = computed({ get: () => props.modelValue, set: (nextValue: string) => { formItem?.invalidate(); emit('update:modelValue', nextValue) } })

// 输入类型改变时恢复密码隐藏状态
watch(() => props.type, () => { passwordVisible.value = false })

// 获取传递给原生输入框的属性
function getInputAttrs() { return Object.fromEntries(Object.entries(attrs).filter(([key]) => key !== 'class' && key !== 'style')) }

// 暴露原生输入操作
defineExpose({ focus: () => input.value?.focus(), blur: () => input.value?.blur(), select: () => input.value?.select() })
</script>

<template>
  <div
    class="m-input"
    @click.self="input?.focus()"
    :style="[{ width }, attrs.style]"
    :class="[`m-input--${size}`, { 'is-disabled': isDisabled, 'is-error': isError }, attrs.class]">
    <span v-if="$slots.prefix" class="m-input__affix"><slot name="prefix" /></span>
    <input
      ref="input"
      v-model="value"
      :disabled="isDisabled"
      :readonly="readonly"
      v-bind="getInputAttrs()"
      class="m-input__control"
      :placeholder="placeholder"
      @focus="emit('focus', $event)" @blur="emit('blur', $event); formItem?.notify('blur')"
      :type="type === 'password' && passwordVisible ? 'text' : type"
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
    border-color var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
    background-color var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);

  &:hover:not(.is-disabled):not(.is-error) { border-color: var(--mh-components-input-border-hover); }
  &.is-error { border-color: var(--mh-components-input-border-error); }
  &.is-disabled { background: var(--mh-components-input-background-disabled); color: var(--mh-components-input-text-disabled); cursor: not-allowed; }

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
    &[type='password']:not(:placeholder-shown) { font-size: 1.15em; letter-spacing: var(--mh-semantic-spacing-tight); }
  }

  &.is-disabled &__affix { color: var(--mh-components-input-icon-disabled); }
  &__affix { display: inline-flex; flex: none; align-items: center; color: var(--mh-components-input-icon-default); user-select: none; }


  &__action {
    flex: none;
    cursor: pointer;
    align-items: center;
    display: inline-flex;
    justify-content: center;
    box-sizing: content-box;
    background: transparent;
    width: var(--mh-semantic-spacing-wide);
    height: var(--mh-semantic-spacing-wide);
    padding: var(--mh-semantic-spacing-tight);
    color: var(--mh-components-input-icon-default);
    margin: calc(-1 * var(--mh-semantic-spacing-tight));
    border: 0; border-radius: var(--mh-components-input-radius);

    transition:
      color var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
      background-color var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard); }

  &__action:active:not(:disabled) { background: var(--mh-components-input-action-active); }
  &__action:disabled { color: var(--mh-components-input-icon-disabled); cursor: not-allowed; }
  &__action:hover:not(:disabled) { background: var(--mh-components-input-action-hover); color: var(--mh-components-input-icon-hover); }

  @each $size in small, medium, large {
    &--#{$size} {
      height: var(--mh-components-input-size-#{$size}-height);
      padding: 0 var(--mh-components-input-size-#{$size}-padding-horizontal);
      font-size: var(--mh-components-input-size-#{$size}-font-size);
    }
  }
}
</style>
