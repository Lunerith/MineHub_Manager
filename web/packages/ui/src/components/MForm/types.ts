// 定义校验触发时机
export type MFormTrigger = 'change' | 'blur'

// 定义字段规则集合
export type MFormRules = Record<string, MFormRule | MFormRule[]>

// 定义单条校验规则
export interface MFormRule {
  min?: number
  max?: number
  message?: string
  required?: boolean
  trigger?: MFormTrigger | MFormTrigger[]
  validator?: (value: unknown, model: object) => boolean | string | void | Promise<boolean | string | void>
}

// 定义校验结果
export interface MFormResult {
  valid: boolean
  errors: Record<string, string>
}

// 定义表单实例方法
export interface MFormInstance {
  validate: () => Promise<MFormResult>
  clearValidate: (path?: string) => void
  validateField: (path: string) => Promise<MFormResult>
}

// 定义表单组件属性
export interface MFormProps {
  model: object
  rules?: MFormRules
  disabled?: boolean
  labelWidth?: number | string
  labelPlacement?: 'top' | 'left'
}

// 定义表单项组件属性
export interface MFormItemProps {
  path?: string
  label?: string
  required?: boolean
}
