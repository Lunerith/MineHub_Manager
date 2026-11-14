// 引入依赖
import type { IconNode } from 'lucide'

// 定义面包屑展示项
export interface MBreadcrumbItem {
  key: string
  label: string
  icon?: IconNode
}

// 定义面包屑组件属性
export interface MBreadcrumbProps {
  items: MBreadcrumbItem[]
}
