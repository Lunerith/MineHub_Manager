// 引入依赖
import type { App, Plugin } from 'vue'
import { MButton } from './components'

// 定义全局组件
const components = [MButton]

// 注册 MineHub UI 组件
function install(app: App) {
  components.forEach((component) => {
    app.component(component.name ?? 'MineHubComponent', component)
  })
}

// 导出 UI 插件
export const MineHubUi: Plugin = { install }
