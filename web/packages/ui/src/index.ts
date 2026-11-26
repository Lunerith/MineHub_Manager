// 加载 UI 全局样式
import './styles/index.scss'

// 导出组件 & 函数 & 类型
export * from './types'
export * from './components'
export * from './composables'
export { prefersReducedMotion } from './utils/modules/motion'

// 导出插件
export { MineHubUi } from './plugin'

