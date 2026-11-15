// 引入依赖
import type { UiSize } from '../../types'

// 定义输入框属性
export interface MInputProps {
  size?: UiSize
  width?: number | string
  status?: 'error'
  modelValue?: string
  disabled?: boolean
  readonly?: boolean
  placeholder?: string
  type?: 'text' | 'password'
}

// 定义输入框事件
export interface MInputEmits {
  change: [value: string]
  blur: [event: FocusEvent]
  focus: [event: FocusEvent]
  'update:modelValue': [value: string]
}
