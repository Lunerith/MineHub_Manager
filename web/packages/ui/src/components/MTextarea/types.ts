// 引入依赖
import type { UiSize } from '../../types'

// 定义文本域大小和缩放方式
export type MTextareaResize = 'none' | 'vertical'

// 定义文本域属性
export interface MTextareaProps {
  modelValue?: string
  size?: UiSize
  status?: 'error'
  disabled?: boolean
  readonly?: boolean
  placeholder?: string
  rows?: number
  width?: number | string
  maxLength?: number
  showCount?: boolean
  resize?: MTextareaResize
}

// 定义文本域事件
export interface MTextareaEmits {
  change: [value: string]
  blur: [event: FocusEvent]
  focus: [event: FocusEvent]
  'update:modelValue': [value: string]
}
