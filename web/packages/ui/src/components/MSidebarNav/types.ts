// 引入依赖
import type { IconNode } from 'lucide'

// 定义侧边导航菜单项
export interface MSidebarNavItem {
  to: string
  label: string
  group: string
  icon: IconNode
}

// 定义侧边导航组件属性
export interface MSidebarNavProps {
  activeTo?: string
  collapsed?: boolean
  items: MSidebarNavItem[]
}
