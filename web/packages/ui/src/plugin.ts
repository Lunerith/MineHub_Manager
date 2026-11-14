// 引入依赖
import type { App, Plugin } from 'vue'
import * as components from './components'
import { setupComponents } from './components'

// 注册 MineHub UI 组件
function install(app: App) {
  setupComponents(components).forEach((component) => {
    app.component(component.name ?? 'MineHubComponent', component)
  })
}

// 导出 UI 插件
export const MineHubUi: Plugin = { install }
