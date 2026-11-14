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

// 定义提示浮层的状态变更事件
export interface MTooltipEmits {
  // 通知调用方提示浮层的显示状态变化
  'update:open': [open: boolean]
}
