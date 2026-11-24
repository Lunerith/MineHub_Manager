// 引入依赖
import type { MFormRule, MFormTrigger } from './types'
import type { ComputedRef, InjectionKey, Ref } from 'vue'

// 定义注册到表单的字段接口
export interface FormField {
  path: () => string | undefined
  validate: (trigger?: MFormTrigger) => Promise<string>
  clear: () => void
}

// 定义表单共享配置和字段注册接口
export interface FormContext {
  disabled: ComputedRef<boolean>
  labelPlacement: ComputedRef<'top' | 'left'>
  labelWidth: ComputedRef<string | undefined>
  model: () => object
  rules: (path: string) => MFormRule[]
  register: (field: FormField) => () => void
}

// 定义表单项向控件提供的校验状态和通知接口
export interface FormItemContext {
  disabled: ComputedRef<boolean>
  error: Ref<string>
  invalidate: () => void
  notify: (trigger: MFormTrigger) => void
}

// 定义表单上下文注入标识
export const formKey: InjectionKey<FormContext> = Symbol('MForm')
export const formItemKey: InjectionKey<FormItemContext> = Symbol('MFormItem')
