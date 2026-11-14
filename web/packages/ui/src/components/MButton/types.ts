// 引入依赖
import type { IconNode } from 'lucide'
import type { UiSize } from '../../types'

// 定义按钮类型
export type MButtonType = 'primary' | 'success' | 'warning' | 'error' | 'info' | 'text'

// 定义按钮属性
export interface MButtonProps {
  type?: MButtonType
  size?: UiSize
  circle?: boolean
  icon?: IconNode
  disabled?: boolean
  loading?: boolean
}
