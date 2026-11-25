<script setup lang="ts">
// 引入依赖
import type { FormField } from './context'
import { formItemKey, formKey } from './context'
import type { MFormItemProps, MFormRule, MFormTrigger } from './types'
import { computed, inject, nextTick, onBeforeUnmount, provide, ref, watch } from 'vue'
import { getPathSegments, getValueByPath } from '../../utils/modules/formPath'

// 定义表单选项
defineOptions({ name: 'MFormItem' })

// 组件属性
const props = withDefaults(defineProps<MFormItemProps>(), {
  label: '',
  required: undefined
})

// 定义变量
const error = ref('')
const form = inject(formKey, null)
const rules = computed(() => props.path === undefined ? [] : form?.rules(props.path) ?? [])
const showRequired = computed(() => props.required || rules.value.some((rule) => rule.required))
const labelStyle = computed(() => form?.labelPlacement.value === 'left' && form.labelWidth.value ? { width: form.labelWidth.value } : undefined)

// 合并必填属性产生的规则
const effectiveRules = computed<MFormRule[]>(() => {
  if (!props.required || rules.value.some((rule) => rule.required)) return rules.value
  return [{ required: true }, ...rules.value]
})

// 标记数据版本和运行序号, 区分数据变化与并发调用
let runId = 0
let dataVersion = 0
let disposed = false
let pending: { key: string, promise: Promise<string> } | null = null

// 使在途校验结果失效并清除已显示的提示
function invalidate() {
  dataVersion++
  error.value = ''
}

// 按路径读取当前值
function readValue() {
  return props.path === undefined ? undefined : getValueByPath(form?.model() ?? {}, props.path)
}

// 按触发类型筛选规则并执行校验
async function computeMessage(trigger?: MFormTrigger): Promise<string> {
  if (props.path === undefined) return ''
  const applicable = effectiveRules.value.filter((rule) => !trigger || !rule.trigger || (Array.isArray(rule.trigger) ? rule.trigger : [rule.trigger]).includes(trigger))
  if (trigger && !applicable.length) return error.value
  const model = form?.model() ?? {}
  const value = getValueByPath(model, props.path)
  const length = typeof value === 'string' ? value.length : Array.isArray(value) ? value.length : undefined
  for (const rule of applicable) {
    const empty = value == null || (typeof value === 'string' && value.trim() === '') || (Array.isArray(value) && !value.length)
    let message = ''
    if (rule.required && empty) message = rule.message ?? '此项为必填项'
    else if (!empty && length !== undefined && ((rule.min !== undefined && length < rule.min) || (rule.max !== undefined && length > rule.max))) message = rule.message ?? '输入长度不符合要求'
    else if (!empty && typeof value === 'number' && Number.isFinite(value) && ((rule.min !== undefined && value < rule.min) || (rule.max !== undefined && value > rule.max))) message = rule.message ?? '数值超出允许范围'
    else if (rule.validator) {
      try {
        // 规则按顺序执行, 首个失败即停止
        // eslint-disable-next-line no-await-in-loop
        const result = await rule.validator(value, model)
        if (result === false || typeof result === 'string') message = typeof result === 'string' ? result : rule.message ?? '输入不符合要求'
      } catch (reason) { message = reason instanceof Error ? reason.message : rule.message ?? '校验失败' }
    }
    if (message) return message
  }
  return ''
}

// 用最新数据执行校验, 数据变化时重跑
async function run(trigger: MFormTrigger | undefined, id: number): Promise<string> {
  for (;;) {
    const version = dataVersion
    // 运行期间数据变化时需要用最新数据重新校验
    // eslint-disable-next-line no-await-in-loop
    const message = await computeMessage(trigger)
    if (disposed) return ''
    if (version !== dataVersion) continue
    if (id === runId) error.value = message
    return message
  }
}

// 合并同数据版本同触发的并发校验
function validate(trigger?: MFormTrigger): Promise<string> {
  if (disposed) return Promise.resolve('')
  const key = `${dataVersion}:${trigger ?? 'all'}`
  if (pending?.key === key) return pending.promise
  const id = ++runId
  const promise = run(trigger, id).finally(() => { if (pending?.promise === promise) pending = null })
  pending = { key, promise }
  return promise
}

// 清除提示并使未完成的校验结果失效
function clear() {
  invalidate()
}

// 等待表单数据更新后触发字段校验
function notify(trigger: MFormTrigger) {
  if (disposed) return
  void nextTick(() => { if (!disposed) void validate(trigger) })
}

// 注册表单项并在卸载时清理校验状态
const field: FormField = { active: () => !disposed, path: () => props.path, validate, clear }
const unregister = form?.register(field)

// 字段值, 路径或规则变化时使结果失效
watch(readValue, invalidate, { flush: 'sync' })
watch(() => props.path === undefined ? '' : getPathSegments(props.path).join('\u0000'), invalidate, { flush: 'sync' })
watch(rules, invalidate, { deep: true, flush: 'sync' })

// 依赖字段变化时使结果失效, 已有错误则立即重跑
const depValues = computed(() => effectiveRules.value.flatMap((rule) => rule.deps?.map((dep) => getValueByPath(form?.model() ?? {}, dep)) ?? []))
watch(depValues, () => {
  const hadError = error.value !== ''
  invalidate()
  if (hadError) void validate('change')
}, { deep: true, flush: 'sync' })

// 卸载时丢弃在途结果并注销字段
onBeforeUnmount(() => {
  disposed = true
  dataVersion++
  error.value = ''
  pending = null
  unregister?.()
})

// 向控件提供表单项状态和校验通知
provide(formItemKey, {
  error,
  notify,
  invalidate,
  disabled: computed(() => form?.disabled.value ?? false)
})
</script>

<template>
  <div class="m-form-item" :class="`m-form-item--${form?.labelPlacement.value ?? 'top'}`">
    <div v-if="$slots.label || label" class="m-form-item__label" :style="labelStyle">
      <span v-if="showRequired" class="m-form-item__required">*</span>
      <slot name="label">{{ label }}</slot>
    </div>
    <div class="m-form-item__body">
      <slot />
      <div class="m-form-item__feedback" :title="error || undefined">
        <Transition enter-active-class="motion-fade-in" leave-active-class="motion-fade-out">
          <span v-if="error || $slots.feedback" class="m-form-item__message">
            <slot name="feedback">{{ error }}</slot>
          </span>
        </Transition>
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
    color: var(--mh-components-form-color-text-primary);
    font-size: var(--mh-components-form-font-size-body);
    line-height: var(--mh-components-form-line-height-body);
    padding-bottom: var(--mh-components-form-spacing-compact);
  }

  &--left &__label {
    padding: var(--mh-components-form-spacing-default) var(--mh-components-form-spacing-default) 0 0;
  }

  &__required {
    margin-right: var(--mh-components-form-spacing-tight);
    color: var(--mh-components-form-color-feedback-error-text);
  }

  &__body {
    flex: 1;
    min-width: 0;
  }

  &__feedback {
    height: 24px;
    overflow: hidden;
    position: relative;
    font-size: var(--mh-components-form-font-size-caption);
    line-height: var(--mh-components-form-line-height-body);
    color: var(--mh-components-form-color-feedback-error-text);
  }

  &__message {
    inset: 0;
    overflow: hidden;
    position: absolute;
    white-space: nowrap;
    text-overflow: ellipsis;
  }
}

</style>
