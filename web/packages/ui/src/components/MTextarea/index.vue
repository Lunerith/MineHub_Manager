<script setup lang="ts">
// 引入依赖
import { computed, ref, useAttrs } from 'vue'
import { resolveLayoutSize } from '../../utils'
import type { MTextareaEmits, MTextareaProps } from './types'
import { useFormItemControl } from '../../composables/modules/useFormItemControl'

// 定义组件名称
defineOptions({ name: 'MTextarea', inheritAttrs: false })

// 定义组件属性和事件
const props = withDefaults(defineProps<MTextareaProps>(), {
  modelValue: '',
  size: 'medium',
  disabled: false,
  readonly: false,
  placeholder: '',
  rows: 3,
  showCount: false,
  resize: 'none'
})
const emit = defineEmits<MTextareaEmits>()

// 定义变量
const attrs = useAttrs()
const textarea = ref<HTMLTextAreaElement>()
const { isError, isDisabled, invalidate, notify } = useFormItemControl({
  disabled: () => props.disabled,
  status: () => props.status
})
const width = computed(() => props.width === undefined ? undefined : resolveLayoutSize(props.width))
const value = computed({
  get: () => props.modelValue,
  set: (nextValue: string) => {
    invalidate()
    emit('update:modelValue', nextValue)
  }
})
const characterCount = computed(() => props.modelValue.length)

// 获取传递给原生文本域的属性
function getTextareaAttrs() { return Object.fromEntries(Object.entries(attrs).filter(([key]) => key !== 'class' && key !== 'style')) }

// 暴露原生文本域操作
defineExpose({
  blur: () => textarea.value?.blur(),
  focus: () => textarea.value?.focus(),
  select: () => textarea.value?.select()
})
</script>

<template>
  <div
    class="m-textarea"
    @click.self="textarea?.focus()"
    :style="[{ width }, attrs.style]"
    :class="[`m-textarea--${size}`, {
      'is-error': isError,
      'is-disabled': isDisabled,
      'm-textarea--resize-vertical': resize === 'vertical'
      }, attrs.class]">
    <textarea
      :rows="rows"
      ref="textarea"
      v-model="value"
      :readonly="readonly"
      :maxlength="maxLength"
      :disabled="isDisabled"
      :placeholder="placeholder"
      v-bind="getTextareaAttrs()"
      class="m-textarea__control"
      @focus="emit('focus', $event)"
      @blur="emit('blur', $event); notify('blur')"
      @change="emit('change', ($event.target as HTMLTextAreaElement).value); notify('change')" />
    <span v-if="showCount" class="m-textarea__counter">
      {{ characterCount }}<template v-if="maxLength !== undefined"> / {{ maxLength }}</template>
    </span>
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

.m-textarea {
  width: 100%;
  min-width: 0;
  cursor: text;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  color: var(--mh-components-input-text-default);
  border-radius: var(--mh-components-input-radius);
  background: var(--mh-components-input-background-default);
  border: 1px solid var(--mh-components-input-border-default);
  @include motion.transition(
    $property: (border-color, background-color),
    $duration: var(--mh-components-input-motion-duration-default),
    $easing: var(--mh-components-input-motion-easing-standard)
  );

  &__control {
    border: 0;
    outline: 0;
    width: 100%;
    min-width: 0;
    resize: none;
    font: inherit;
    display: block;
    color: inherit;
    box-sizing: border-box;
    background: transparent;
    line-height: var(--mh-semantic-line-height-body);
    padding: var(--mh-semantic-spacing-default) var(--mh-components-input-size-medium-padding-horizontal);

    &:read-only { cursor: default; }
    &:disabled { cursor: not-allowed; }
    &::placeholder { color: var(--mh-components-input-text-placeholder); }
  }

  &__counter {
    flex: none;
    align-self: flex-end;
    font-variant-numeric: tabular-nums;
    line-height: var(--mh-semantic-line-height-body);
    color: var(--mh-components-input-text-placeholder);
    font-size: var(--mh-components-input-size-small-font-size);
    padding: 0 var(--mh-components-input-size-medium-padding-horizontal) var(--mh-semantic-spacing-compact);
  }

  &.is-disabled {
    cursor: not-allowed;
    color: var(--mh-components-input-text-disabled);
    background: var(--mh-components-input-background-disabled);
  }

  &--resize-vertical &__control { resize: vertical; }
  &.is-error { border-color: var(--mh-components-input-border-error); }
  &:hover:not(.is-disabled):not(.is-error) { border-color: var(--mh-components-input-border-hover); }

  @each $size in small, medium {
    &--#{$size} &__control {
      font-size: var(--mh-components-input-size-#{$size}-font-size);
      padding-inline: var(--mh-components-input-size-#{$size}-padding-horizontal);
    }

    &--#{$size} &__counter { padding-inline: var(--mh-components-input-size-#{$size}-padding-horizontal); }
  }
}
</style>
