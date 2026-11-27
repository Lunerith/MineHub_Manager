// 引入依赖
import type { IconNode } from 'lucide'
import type { MButtonType } from '@minehub/ui'

// 定义 Java 环境页面操作项
export interface JavaEnvironmentAction {
  key: string
  label: string
  icon: IconNode
  type?: MButtonType
  disabled?: boolean
}
