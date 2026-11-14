// 引入依赖
import type { IconNode } from 'lucide'

// 定义空状态组件属性
export interface MEmptyProps {
  title?: string
  description?: string
  icon?: IconNode
  size?: 'small' | 'medium'
}
