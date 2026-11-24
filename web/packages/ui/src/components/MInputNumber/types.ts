// 引入依赖
import type { UiSize } from '../../types'

// 定义数字输入框属性
export interface MInputNumberProps {
  min?: number
  max?: number
  step?: number
  size?: UiSize
  status?: 'error'
  precision?: number
  disabled?: boolean
  readonly?: boolean
  placeholder?: string
  width?: number | string
  modelValue?: number | null
}

// 定义数字输入框事件
export interface MInputNumberEmits {
  blur: [event: FocusEvent]
  focus: [event: FocusEvent]
  change: [value: number | null]
  'update:modelValue': [value: number | null]
}
