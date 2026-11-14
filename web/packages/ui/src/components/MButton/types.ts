// 引入依赖
import type { IconNode } from 'lucide'
import type { UiSize } from '../../types'

// 定义按钮类型
export type MButtonType = 'primary' | 'success' | 'warning' | 'error' | 'info' | 'text'

// 定义按钮属性
export interface MButtonProps {
  size?: UiSize
  icon?: IconNode
  circle?: boolean
  loading?: boolean
  disabled?: boolean
  type?: MButtonType
}
