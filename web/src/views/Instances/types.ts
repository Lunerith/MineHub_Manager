// 引入依赖
import type { IconNode } from 'lucide'
import type { MButtonType } from '@minehub/ui'

// 定义实例展示布局
export type InstanceLayoutMode = 'grid' | 'plain'
export type InstanceControlKey = 'start' | 'stop' | 'restart'

// 定义页面操作项
export interface InstanceAction {
  key: string
  label: string
  icon: IconNode
  type?: MButtonType
  disabled?: boolean
}
