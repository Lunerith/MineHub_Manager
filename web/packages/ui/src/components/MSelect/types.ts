// 引入依赖
import type { UiSize } from '../../types'

// 定义选择器选项和值
export type MSelectValue = string | number
export interface MSelectOption {
  value: MSelectValue
  label: string
  disabled?: boolean
}

// 定义选择器属性
export interface MSelectProps {
  modelValue?: MSelectValue | null
  options: readonly MSelectOption[]
  placeholder?: string
  size?: UiSize
  width?: number | string
  disabled?: boolean
  status?: 'error'
  open?: boolean
}

// 定义选择器事件
export interface MSelectEmits {
  'update:modelValue': [value: MSelectValue]
  change: [value: MSelectValue]
  'update:open': [open: boolean]
}
