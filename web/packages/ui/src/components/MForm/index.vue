<script setup lang="ts">
// 引入依赖
import { formKey } from './context'
import { computed, provide } from 'vue'
import type { FormField } from './context'
import type { MFormPath, MFormProps, MFormResult, MFormRule } from './types'
import { getPathKey, getPathSegments, isSamePath } from '../../utils/modules/formPath'

// 定义表单选项
defineOptions({ name: 'MForm' })

// 定义表单属性
const props = withDefaults(defineProps<MFormProps>(), {
  labelPlacement: 'top',
  disabled: false
})

// 定义变量
const fields = new Set<FormField>()

// 按路径片段整理规则
const ruleEntries = computed(() => Object.entries(props.rules ?? {}).map(([key, value]) => ({
  segments: key.split('.'),
  rules: Array.isArray(value) ? value : [value]
})))

// 按字段路径查找规则
function getRules(path: MFormPath): MFormRule[] {
  const segments = getPathSegments(path)
  const entry = ruleEntries.value.find((item) => item.segments.length === segments.length && item.segments.every((segment, index) => segment === String(segments[index])))
  return entry?.rules ?? []
}

// 向表单项提供共享配置和字段注册能力
provide(formKey, {
  model: () => props.model,
  disabled: computed(() => props.disabled),
  labelPlacement: computed(() => props.labelPlacement),
  register: (field) => {
    const path = field.path()
    if (path !== undefined) {
      const duplicated = [...fields].some((item) => {
        const itemPath = item.path()
        return itemPath !== undefined && isSamePath(itemPath, path)
      })
      if (duplicated) console.warn(`[MForm] 字段路径重复注册: ${getPathKey(path)}`)
    }
    fields.add(field)
    return () => { fields.delete(field) }
  },
  labelWidth: computed(() => typeof props.labelWidth === 'number' ? `${props.labelWidth}px` : props.labelWidth),
  rules: getRules
})

// 校验全部或指定字段
async function validateFields(path?: MFormPath): Promise<MFormResult> {
  const errors: Record<string, string> = {}
  const selected = [...fields].filter((field) => {
    if (!field.active()) return false
    const fieldPath = field.path()
    return fieldPath !== undefined && (path === undefined || isSamePath(fieldPath, path))
  })

  if (path !== undefined && !selected.length) console.warn(`[MForm] 未找到字段: ${getPathKey(path)}`)
  const results = await Promise.all(selected.map(async (field) => ({ field, error: await field.validate() })))
  for (const { field, error } of results) {
    const fieldPath = field.path()
    if (!error || !field.active() || fieldPath === undefined) continue
    errors[getPathKey(fieldPath)] = error
  }

  return { valid: Object.keys(errors).length === 0, errors }
}

// 清除全部或指定字段的校验提示
function clearValidate(path?: MFormPath) {
  for (const field of fields) {
    const fieldPath = field.path()
    if (path === undefined || (fieldPath !== undefined && isSamePath(fieldPath, path))) field.clear()
  }
}

// 暴露表单校验和清除提示的方法
defineExpose({
  clearValidate,
  validate: () => validateFields(),
  validateField: (path: MFormPath) => validateFields(path)
})
</script>

<template>
  <form class="m-form" @submit.prevent><slot /></form>
</template>
