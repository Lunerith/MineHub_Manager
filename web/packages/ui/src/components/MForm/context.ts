// 引入依赖
import type { ComputedRef, InjectionKey, Ref } from 'vue'
import type { MFormPath, MFormRule, MFormTrigger } from './types'

// 定义注册到表单的字段接口
export interface FormField {
  active: () => boolean
  clear: () => void
  path: () => MFormPath | undefined
  validate: (trigger?: MFormTrigger) => Promise<string>
}

// 定义表单共享配置和字段注册接口
export interface FormContext {
  model: () => object
  disabled: ComputedRef<boolean>
  rules: (path: MFormPath) => MFormRule[]
  register: (field: FormField) => () => void
  labelPlacement: ComputedRef<'top' | 'left'>
  labelWidth: ComputedRef<string | undefined>
}

// 定义表单项向控件提供的校验状态和通知接口
export interface FormItemContext {
  error: Ref<string>
  invalidate: () => void
  disabled: ComputedRef<boolean>
  notify: (trigger: MFormTrigger) => void
}

// 定义表单上下文注入标识
export const formKey: InjectionKey<FormContext> = Symbol('MForm')
export const formItemKey: InjectionKey<FormItemContext> = Symbol('MFormItem')
