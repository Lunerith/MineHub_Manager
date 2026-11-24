<script setup lang="ts">
// 引入依赖
import type { FormField } from './context'
import { formItemKey, formKey } from './context'
import type { MFormItemProps, MFormTrigger } from './types'
import { computed, inject, nextTick, onBeforeUnmount, provide, ref, watch } from 'vue'

// 定义表单选项
defineOptions({ name: 'MFormItem' })

// 组件属性
const props = withDefaults(defineProps<MFormItemProps>(), {
  label: '',
  required: undefined
})

// 校验版本号
let validationVersion = 0

// 定义变量
const error = ref('')
const form = inject(formKey, null)
const rules = computed(() => props.path ? form?.rules(props.path) ?? [] : [])
const required = computed(() => props.required ?? rules.value.some((rule) => rule.required))
const labelStyle = computed(() => form?.labelPlacement.value === 'left' && form.labelWidth.value ? { width: form.labelWidth.value } : undefined)
watch(() => props.path ? (form?.model() as Record<string, unknown> | undefined)?.[props.path] : undefined, () => { validationVersion++ }, { flush: 'sync' })

// 校验当前字段并忽略过期的异步结果
async function validate(trigger?: MFormTrigger): Promise<string> {
  const applicable = rules.value.filter((rule) => !trigger || !rule.trigger || (Array.isArray(rule.trigger) ? rule.trigger : [rule.trigger]).includes(trigger))
  if (trigger && !applicable.length) return error.value
  const version = ++validationVersion
  const model = form?.model() ?? {}
  const value = props.path ? (model as Record<string, unknown>)[props.path] : undefined
  const length = typeof value === 'string' ? value.length : Array.isArray(value) ? value.length : undefined
  let message = ''
  for (const rule of applicable) {
    const empty = value == null || (typeof value === 'string' && value.trim() === '') || (Array.isArray(value) && !value.length)
    if (rule.required && empty) message = rule.message ?? '此项为必填项'
    else if (!empty && length !== undefined && ((rule.min !== undefined && length < rule.min) || (rule.max !== undefined && length > rule.max))) message = rule.message ?? '输入长度不符合要求'
    else if (rule.validator) {
      try {
        const result = await rule.validator(value, model)
        if (result === false || typeof result === 'string') message = typeof result === 'string' ? result : rule.message ?? '输入不符合要求'
      } catch (reason) { message = reason instanceof Error ? reason.message : rule.message ?? '校验失败' }
    }
    if (message) break
  }
  if (version !== validationVersion) return '字段已更改，请重新校验'
  error.value = message
  return message
}

// 清除提示并使未完成的校验结果失效
function clear() { validationVersion++; error.value = '' }

// 等待表单数据更新后触发字段校验
function notify(trigger: MFormTrigger) { void nextTick(() => { void validate(trigger) }) }
const field: FormField = { path: () => props.path, validate, clear }
const unregister = form?.register(field)
onBeforeUnmount(() => { clear(); unregister?.() })
provide(formItemKey, { disabled: computed(() => form?.disabled.value ?? false), error, invalidate: () => { validationVersion++ }, notify })
</script>

<template>
  <div class="m-form-item" :class="`m-form-item--${form?.labelPlacement.value ?? 'top'}`">
    <div v-if="$slots.label || label" class="m-form-item__label" :style="labelStyle">
      <span v-if="required" class="m-form-item__required">*</span><slot name="label">{{ label }}</slot>
    </div>
    <div class="m-form-item__body">
      <slot />
      <div class="m-form-item__feedback" :title="error || undefined">
        <Transition name="m-form-feedback"><span v-if="error || $slots.feedback" class="m-form-item__message"><slot name="feedback">{{ error }}</slot></span></Transition>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.m-form-item {
  min-width: 0;
  display: flex;
  flex-direction: column;

  &--left {
    flex-direction: row;
  }

  &__label {
    flex: none;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    line-height: var(--mh-semantic-line-height-body);
    padding-bottom: var(--mh-semantic-spacing-compact);
  }

  &--left &__label {
    padding: var(--mh-semantic-spacing-default) var(--mh-semantic-spacing-default) 0 0;
  }

  &__required {
    margin-right: var(--mh-semantic-spacing-tight);
    color: var(--mh-semantic-color-feedback-error-text);
  }

  &__body {
    flex: 1;
    min-width: 0;
  }

  &__feedback {
    height: 24px;
    overflow: hidden;
    position: relative;
    font-size: var(--mh-semantic-font-size-caption);
    line-height: var(--mh-semantic-line-height-body);
    color: var(--mh-semantic-color-feedback-error-text);
  }

  &__message {
    inset: 0;
    overflow: hidden;
    position: absolute;
    white-space: nowrap;
    text-overflow: ellipsis;
  }
}

.m-form-feedback-enter-active, .m-form-feedback-leave-active {
  transition:
    opacity var(--mh-semantic-motion-duration-fast) var(--mh-semantic-motion-easing-standard),
    transform var(--mh-semantic-motion-duration-fast) var(--mh-semantic-motion-easing-standard);
}

.m-form-feedback-enter-from, .m-form-feedback-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
</style>
