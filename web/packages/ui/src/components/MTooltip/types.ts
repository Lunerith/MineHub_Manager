// 引入依赖
import type { FloatingPlacement } from '../../composables'

// 定义提示组件属性和事件
export interface MTooltipProps {
  content?: string
  open?: boolean
  disabled?: boolean
  placement?: FloatingPlacement
  showDelay?: number
  hideDelay?: number
}

export interface MTooltipEmits {
  'update:open': [open: boolean]
}
