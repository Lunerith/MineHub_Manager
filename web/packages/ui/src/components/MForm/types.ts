// 引入依赖
import type { FormPath } from '../../utils/modules/formPath'

// 定义表单字段路径, 数组形式用于键名含点的场景
export type MFormPath = FormPath

// 定义校验触发时机
export type MFormTrigger = 'change' | 'blur'

// 普通嵌套路径使用点号, 键名包含点号时将路径片段 JSON 编码为规则键, 例如 JSON.stringify(["user.name"])
export type MFormRules = Record<string, MFormRule | MFormRule[]>

// 定义单条校验规则
export interface MFormRule {
  min?: number
  max?: number
  message?: string
  required?: boolean
  deps?: MFormPath[]
  trigger?: MFormTrigger | MFormTrigger[]
  validator?: (value: unknown, model: object) => boolean | string | void | Promise<boolean | string | void>
}

// 定义校验结果, errors 的键为路径的字符串形式
export interface MFormResult {
  valid: boolean
  errors: Record<string, string>
}

// 定义表单实例方法
export interface MFormInstance {
  validate: () => Promise<MFormResult>
  clearValidate: (path?: MFormPath) => void
  validateField: (path: MFormPath) => Promise<MFormResult>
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
  label?: string
  path?: MFormPath
  required?: boolean
}
