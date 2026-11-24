// 引入依赖
import type { IconNode } from 'lucide'
import type { UiSize } from '../../types'

// 定义分段选项的值和显示内容
export type MSegmentedValue = string | number

// 定义分段控制器选项
export interface MSegmentedOption {
  label: string
  icon?: IconNode
  disabled?: boolean
  value: MSegmentedValue
}

// 定义分段控制器属性
export interface MSegmentedProps {
  size?: UiSize
  block?: boolean
  disabled?: boolean
  modelValue?: MSegmentedValue
  options: readonly (MSegmentedValue | MSegmentedOption)[]
}

// 定义分段控制器事件
export interface MSegmentedEmits {
  change: [value: MSegmentedValue]
  'update:modelValue': [value: MSegmentedValue]
}
