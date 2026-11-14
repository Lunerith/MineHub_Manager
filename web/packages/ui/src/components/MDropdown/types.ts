// 引入依赖
import type { IconNode } from 'lucide'
import type { FloatingPlacement } from '../../composables'

// 定义下拉菜单项
export interface MDropdownItem {
  key: string
  label: string
  icon?: IconNode
  danger?: boolean
  disabled?: boolean
}

// 定义下拉菜单组件属性
export interface MDropdownProps {
  open?: boolean
  disabled?: boolean
  items: MDropdownItem[]
  placement?: FloatingPlacement
}

// 定义下拉菜单组件事件
export interface MDropdownEmits {
  select: [item: MDropdownItem]
  'update:open': [open: boolean]
}
