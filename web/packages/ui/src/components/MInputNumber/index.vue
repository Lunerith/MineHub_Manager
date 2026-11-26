<script setup lang="ts">
// 引入依赖
import MIcon from '../MIcon/index.vue'
import { formItemKey } from '../MForm/context'
import { ChevronDown, ChevronUp } from 'lucide'
import type { MInputNumberEmits, MInputNumberProps } from './types'
import { computed, inject, nextTick, ref, useAttrs, watch } from 'vue'
import { resolveLayoutSize } from '../../utils'

// 定义组件名称
defineOptions({
  name: 'MInputNumber',
  inheritAttrs: false
})

// 定义组件属性
const props = withDefaults(defineProps<MInputNumberProps>(), {
  step: 1,
  width: '100%',
  size: 'medium',
  placeholder: '',
  disabled: false,
  readonly: false,
  modelValue: null
})

// 定义组件事件
const emit = defineEmits<MInputNumberEmits>()

// 定义组件插槽
defineSlots<{ prefix?: () => unknown; suffix?: () => unknown }>()

// 定义输入状态和表单上下文
const attrs = useAttrs()
const input = ref<HTMLInputElement>()
const formItem = inject(formItemKey, null)
const modelValue = computed(() => props.modelValue !== null && Number.isFinite(props.modelValue) ? props.modelValue : null)
const editStart = ref<number | null>(modelValue.value)
const lastEmitted = ref<number | null>(modelValue.value)
const text = ref(modelValue.value === null ? '' : String(modelValue.value))
const isError = computed(() => props.status === 'error' || !!formItem?.error.value)
const isDisabled = computed(() => props.disabled || (formItem?.disabled.value ?? false))
const width = computed(() => resolveLayoutSize(props.width))

// 定义校验配置
const validConfig = computed(() => (props.min === undefined || Number.isFinite(props.min))
  && (props.max === undefined || Number.isFinite(props.max))
  && (props.min === undefined || props.max === undefined || props.min <= props.max)
  && Number.isFinite(props.step) && props.step > 0
  && (props.precision === undefined || (Number.isInteger(props.precision)
  && props.precision >= 0 && props.precision <= 15))
)
const isUnavailable = computed(() => isDisabled.value || !validConfig.value)
const blocked = computed(() => isUnavailable.value || props.readonly)

// 识别完整的有限数字
function parse(value: string): number | null {
  const trimmed = value.trim()
  if (!/^-?(?:\d+(?:\.\d*)?|\.\d+)$/.test(trimmed)) return null
  const result = Number(trimmed)
  return Number.isFinite(result) ? result : null
}

// 按配置处理精度和边界
function normalize(value: number): number {
  const rounded = props.precision === undefined ? value : Number(value.toFixed(props.precision))
  return Math.min(props.max ?? Infinity, Math.max(props.min ?? -Infinity, rounded))
}

// 同步数字并使旧表单校验失效
function update(value: number | null) {
  if (Object.is(value, lastEmitted.value)) return
  formItem?.invalidate()
  lastEmitted.value = value
  emit('update:modelValue', value)
  void nextTick(() => {
    if (!Object.is(lastEmitted.value, value) || Object.is(modelValue.value, value)) return
    lastEmitted.value = modelValue.value
    text.value = modelValue.value === null ? '' : String(modelValue.value)
  })
}

// 保留编辑文本并在值有效且处于范围内时同步模型
function handleInput(event: Event) {
  text.value = (event.target as HTMLInputElement).value
  if (!validConfig.value) return
  if (!text.value.trim()) { update(null); return }
  const value = parse(text.value)
  if (value !== null && (props.min === undefined || value >= props.min) && (props.max === undefined || value <= props.max)) update(value)
}

// 聚焦时记录修改前的值
function handleFocus(event: FocusEvent) {
  editStart.value = modelValue.value
  emit('focus', event)
}

// 失焦时整理数值并触发表单校验
function handleBlur(event: FocusEvent) {
  if (validConfig.value) {
    const inputText = text.value.trim()
    const value = inputText ? parse(text.value) : null
    let next = modelValue.value
    if (!inputText) next = null
    else if (value !== null) next = normalize(value)
    text.value = next == null ? '' : String(next)
    update(next)
    if (!Object.is(next, editStart.value)) {
      emit('change', next)
      formItem?.notify('change')
    }
  } else text.value = modelValue.value === null ? '' : String(modelValue.value)
  emit('blur', event)
  formItem?.notify('blur')
}

// 计算小数步进所需的精度
function decimalPlaces(value: number) {
  const [coefficient = '', exponentText] = String(value).toLowerCase().split('e')
  const fraction = coefficient.split('.')[1]?.length ?? 0
  return Math.max(0, fraction - Number(exponentText ?? 0))
}

// 计算步进后的数值并避免浮点运算误差
function stepped(direction: 1 | -1) {
  const base = parse(text.value) ?? modelValue.value ?? 0
  const digits = Math.min(15, Math.max(decimalPlaces(base), decimalPlaces(props.step)))
  const next = Number((base + direction * props.step).toFixed(digits))
  return Number.isFinite(next) ? normalize(next) : normalize(base)
}

// 根据当前值和边界禁用无效步进
function stepDisabled(direction: 1 | -1) {
  if (blocked.value) return true
  const current = parse(text.value) ?? modelValue.value
  if (current !== null && ((direction === 1 && props.max !== undefined && current >= props.max) || (direction === -1 && props.min !== undefined && current <= props.min))) return true
  return current !== null && Object.is(stepped(direction), current)
}

// 执行步进并立即通知调用方和表单项
function changeStep(direction: 1 | -1) {
  if (stepDisabled(direction)) return
  const next = stepped(direction)
  text.value = String(next)
  update(next)
  editStart.value = next
  emit('change', next)
  formItem?.notify('change')
}

// 外部值变化时同步显示, 保留当前输入过程中的临时格式
watch(modelValue, (value) => {
  if (Object.is(value, lastEmitted.value)) return
  lastEmitted.value = value
  editStart.value = value
  text.value = value == null ? '' : String(value)
})

// 将原生属性透传给输入框并保留容器样式
function getInputAttrs() { return Object.fromEntries(Object.entries(attrs).filter(([key]) => key !== 'class' && key !== 'style')) }

// 暴露原生输入操作
defineExpose({ focus: () => input.value?.focus(), blur: () => input.value?.blur(), select: () => input.value?.select() })
</script>

<template>
  <div
    class="m-input-number"
    :style="[{ width }, attrs.style]"
    :class="[`m-input-number--${size}`, { 'is-disabled': isUnavailable, 'is-error': isError }, attrs.class]">
    <span v-if="$slots.prefix" class="m-input-number__affix"><slot name="prefix" /></span>
    <input
      ref="input"
      type="text"
      :value="text"
      inputmode="decimal"
      @blur="handleBlur"
      @input="handleInput"
      @focus="handleFocus"
      :readonly="readonly"
      :disabled="isUnavailable"
      v-bind="getInputAttrs()"
      :placeholder="placeholder"
      class="m-input-number__control">
    <span v-if="$slots.suffix" class="m-input-number__affix"><slot name="suffix" /></span>
    <div class="m-input-number__actions">
      <button type="button" class="m-input-number__action" :disabled="stepDisabled(1)" @mousedown.prevent @click="changeStep(1)">
        <MIcon :icon="ChevronUp" :size="14" />
      </button>
      <button type="button" class="m-input-number__action" :disabled="stepDisabled(-1)" @mousedown.prevent @click="changeStep(-1)">
        <MIcon :icon="ChevronDown" :size="14" />
      </button>
    </div>
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

.m-input-number {
  min-width: 0;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  gap: var(--mh-components-input-number-gap);
  color: var(--mh-components-input-number-text-default);
  border-radius: var(--mh-components-input-number-radius);
  background: var(--mh-components-input-number-background-default);
  border: 1px solid var(--mh-components-input-number-border-default);
  @include motion.transition(
    $property: border-color,
    $duration: var(--mh-components-input-number-motion-duration),
    $easing: var(--mh-components-input-number-motion-easing)
  );

  &__control {
    width: 0;
    border: 0;
    padding: 0;
    outline: 0;
    min-width: 0;
    font: inherit;
    color: inherit;
    flex: 1 1 auto;
    background: transparent;

    &::placeholder { color: var(--mh-components-input-number-text-placeholder); }
  }

  &__action {
    border: 0;
    padding: 0;
    display: flex;
    cursor: pointer;
    align-items: center;
    justify-content: center;
    background: transparent;
    color: var(--mh-components-input-number-icon-default);
    border-radius: var(--mh-components-input-number-radius);

    &:hover:not(:disabled) { color: var(--mh-components-input-number-icon-hover); }
    &:disabled { cursor: not-allowed; color: var(--mh-components-input-number-icon-disabled); }
  }

  &__actions { display: flex; flex: none; flex-direction: column; }
  &.is-error { border-color: var(--mh-components-input-number-border-error); }
  &__affix { display: inline-flex; flex: none; color: var(--mh-components-input-number-icon-default); }
  &:hover:not(.is-disabled):not(.is-error) { border-color: var(--mh-components-input-number-border-hover); }
  &.is-disabled { color: var(--mh-components-input-number-text-disabled); background: var(--mh-components-input-number-background-disabled); }

  @each $size in small, medium {
    &--#{$size} {
      height: var(--mh-components-input-number-size-#{$size}-height);
      font-size: var(--mh-components-input-number-size-#{$size}-font-size);
      padding: 0 var(--mh-components-input-number-size-#{$size}-padding-horizontal);
    }
  }
}
</style>
