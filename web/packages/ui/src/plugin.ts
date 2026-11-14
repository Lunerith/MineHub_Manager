// 引入依赖
import type { App, Plugin } from 'vue'
import { MBreadcrumb, MButton, MConfigProvider, MContent, MDropdown, MFooter, MHeader, MLayout, MSidebar, MSidebarNav, MTooltip } from './components'

// 定义全局组件
const components = [ MBreadcrumb, MButton, MConfigProvider, MContent, MDropdown, MFooter, MHeader, MLayout, MSidebar, MSidebarNav, MTooltip ]

// 注册 MineHub UI 组件
function install(app: App) {
  components.forEach((component) => {
    app.component(component.name ?? 'MineHubComponent', component)
  })
}

// 导出 UI 插件
export const MineHubUi: Plugin = { install }
