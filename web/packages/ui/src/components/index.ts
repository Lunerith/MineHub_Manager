// 导出组件
import type { Component } from 'vue'

export * from './MCard'
export * from './MEmpty'
export * from './MIcon'
export * from './MButton'
export * from './MLayout'
export * from './MTooltip'
export * from './MMessage'
export * from './MDropdown'
export * from './MSidebarNav'
export * from './MSegmented'
export * from './MBreadcrumb'
export * from './MConfigProvider'

// 筛选组件目录中可全局注册的 Vue 组件
export function setupComponents(exports: Record<string, unknown>) {
  return Object.values(exports).filter((value): value is Component & { name?: string } => {
    return typeof value === 'object' && value !== null && 'name' in value
  })
}
