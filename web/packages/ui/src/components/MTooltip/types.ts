// 引入依赖
import type { FloatingPlacement } from '../../composables'

// 定义提示组件属性和事件
export interface MTooltipProps {
  open?: boolean
  content?: string
  disabled?: boolean
  showDelay?: number
  hideDelay?: number
  placement?: FloatingPlacement
}

// 定义提示浮层的状态变更事件
export interface MTooltipEmits {
  'update:open': [open: boolean]
}
