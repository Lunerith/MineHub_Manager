// 引入依赖
import type { App, Plugin } from 'vue'
import { MConfigProvider, MContent, MFooter, MHeader, MLayout, MSidebar } from './components'

// 定义全局组件
const components = [MConfigProvider, MContent, MFooter, MHeader, MLayout, MSidebar]

// 注册 MineHub UI 组件
function install(app: App) {
  components.forEach((component) => {
    app.component(component.name ?? 'MineHubComponent', component)
  })
}

// 导出 UI 插件
export const MineHubUi: Plugin = { install }
