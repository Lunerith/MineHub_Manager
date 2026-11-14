// 引入依赖
import type { App, Plugin } from 'vue'
import { MButton, MConfigProvider, MContent, MFooter, MHeader, MLayout, MSidebar, MSidebarNav } from './components'

// 定义全局组件
const components = [ MButton, MConfigProvider, MContent, MFooter, MHeader, MLayout, MSidebar, MSidebarNav ]

// 注册 MineHub UI 组件
function install(app: App) {
  components.forEach((component) => {
    app.component(component.name ?? 'MineHubComponent', component)
  })
}

// 导出 UI 插件
export const MineHubUi: Plugin = { install }
