<script setup lang="ts">
// 引入依赖
import { formKey } from './context'
import { computed, provide } from 'vue'
import type { FormField } from './context'
import type { MFormProps, MFormResult } from './types'

// 定义表单选项
defineOptions({ name: 'MForm' })

// 定义表单属性
const props = withDefaults(defineProps<MFormProps>(), {
  labelPlacement: 'top',
  disabled: false
})

// 定义变量
const fields = new Set<FormField>()

// 向表单项提供共享配置和字段注册能力
provide(formKey, {
  model: () => props.model,
  disabled: computed(() => props.disabled),
  labelPlacement: computed(() => props.labelPlacement),
  register: (field) => { fields.add(field); return () => { fields.delete(field) } },
  labelWidth: computed(() => typeof props.labelWidth === 'number' ? `${props.labelWidth}px` : props.labelWidth),
  rules: (path) => { const rules = props.rules?.[path]; return rules ? (Array.isArray(rules) ? rules : [rules]) : [] }
})

// 校验全部或指定字段
async function validateFields(path?: string): Promise<MFormResult> {
  const errors: Record<string, string> = {}
  const selected = [...fields].filter((field) => field.path() && (path === undefined || field.path() === path))
  const results = await Promise.all(selected.map(async (field) => ({ path: field.path()!, error: await field.validate() })))
  for (const result of results) if (result.error) errors[result.path] = result.error
  return { valid: Object.keys(errors).length === 0, errors }
}

// 清除全部或指定字段的校验提示
function clearValidate(path?: string) {
  for (const field of fields) if (path === undefined || field.path() === path) field.clear()
}

// 暴露表单校验和清除提示的方法
defineExpose({
  clearValidate,
  validate: () => validateFields(),
  validateField: (path: string) => validateFields(path)
})
</script>

<template>
  <form class="m-form" @submit.prevent><slot /></form>
</template>
