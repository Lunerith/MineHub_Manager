<script setup lang="ts">
// 引入依赖
import { formKey } from './context'
import { computed, provide } from 'vue'
import type { FormField } from './context'
import type { MFormProps, MFormResult } from './types'

// 定义表单属性和注册字段
defineOptions({ name: 'MForm' })
const props = withDefaults(defineProps<MFormProps>(), { labelPlacement: 'top', disabled: false })
const fields = new Set<FormField>()
provide(formKey, {
  disabled: computed(() => props.disabled),
  labelPlacement: computed(() => props.labelPlacement),
  labelWidth: computed(() => typeof props.labelWidth === 'number' ? `${props.labelWidth}px` : props.labelWidth),
  model: () => props.model,
  rules: (path) => { const rules = props.rules?.[path]; return rules ? (Array.isArray(rules) ? rules : [rules]) : [] },
  register: (field) => { fields.add(field); return () => { fields.delete(field) } }
})

// 校验全部或指定字段
async function validateFields(path?: string): Promise<MFormResult> {
  const selected = [...fields].filter((field) => field.path() && (path === undefined || field.path() === path))
  const results = await Promise.all(selected.map(async (field) => ({ path: field.path()!, error: await field.validate() })))
  const errors: Record<string, string> = {}
  for (const result of results) if (result.error) errors[result.path] = result.error
  return { valid: Object.keys(errors).length === 0, errors }
}

// 清除全部或指定字段的校验提示
function clearValidate(path?: string) {
  for (const field of fields) if (path === undefined || field.path() === path) field.clear()
}

defineExpose({ validate: () => validateFields(), validateField: (path: string) => validateFields(path), clearValidate })
</script>

<template>
  <form class="m-form" @submit.prevent><slot /></form>
</template>
