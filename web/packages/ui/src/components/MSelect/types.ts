// 引入依赖
import type { UiSize } from '../../types'

// 定义选择器选项和值
export type MSelectValue = string | number
export interface MSelectOption {
  label: string
  disabled?: boolean
  value: MSelectValue
}

// 定义选择器属性
export interface MSelectProps {
  size?: UiSize
  open?: boolean
  status?: 'error'
  disabled?: boolean
  placeholder?: string
  width?: number | string
  modelValue?: MSelectValue | null
  options: readonly MSelectOption[]
}

// 定义选择器事件
export interface MSelectEmits {
  change: [value: MSelectValue]
  'update:open': [open: boolean]
  'update:modelValue': [value: MSelectValue]
}
