// 引入依赖
import type { Component } from 'vue'

// 导出组件
export * from './MCard'
export * from './MAlert'
export * from './MEmpty'
export * from './MIcon'
export * from './MButton'
export * from './MInput'
export * from './MTextarea'
export * from './MInputNumber'
export * from './MSelect'
export * from './MProgress'
export * from './MLoadingBar'
export * from './MUpload'
export * from './MSpin'
export * from './MSwitch'
export * from './MForm'
export * from './MTag'
export * from './MLayout'
export * from './MTooltip'
export * from './MMessage'
export * from './MModal'
export * from './MConfirm'
export * from './MDrawer'
export * from './MDropdown'
export * from './MTable'
export * from './MSegmented'
export * from './MSidebarNav'
export * from './MBreadcrumb'
export * from './MConfigProvider'

// 筛选组件目录中可全局注册的 Vue 组件
export function setupComponents(exports: Record<string, unknown>) {
  return Object.values(exports).filter((value): value is Component & { name?: string } => {
    return typeof value === 'object' && value !== null && 'name' in value
  })
}
