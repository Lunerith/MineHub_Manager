// 引入依赖
import type { IconNode } from 'lucide'
import type { MButtonType } from '@minehub/ui'

// 定义核心页面操作项
export interface CoreAction {
  key: string
  label: string
  icon: IconNode
  type?: MButtonType
  disabled?: boolean
}
