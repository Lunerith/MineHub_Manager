// 引入依赖
import type { UiSize } from '../../types'

// 定义开关组件属性
export interface MSwitchProps {
  size?: UiSize
  disabled?: boolean
  modelValue?: boolean
}

// 定义开关组件事件
export interface MSwitchEmits {
  change: [value: boolean]
  'update:modelValue': [value: boolean]
}
