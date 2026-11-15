// 引入依赖
import type { IconNode } from 'lucide'
import type { UiSize } from '../../types'

// 定义分段选项的值和显示内容
export type MSegmentedValue = string | number

export interface MSegmentedOption {
  value: MSegmentedValue
  label: string
  icon?: IconNode
  disabled?: boolean
}

// 定义分段控制器属性
export interface MSegmentedProps {
  modelValue?: MSegmentedValue
  options: readonly (MSegmentedValue | MSegmentedOption)[]
  size?: UiSize
  disabled?: boolean
  block?: boolean
}

// 定义分段控制器事件
export interface MSegmentedEmits {
  'update:modelValue': [value: MSegmentedValue]
  change: [value: MSegmentedValue]
}
