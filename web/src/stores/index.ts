// 引入依赖
import { createPinia } from 'pinia'
import type { App } from 'vue'

// 导出状态模块
export * from './modules'

// 创建并注册应用状态
export async function setupStore(app: App) {
  const store = createPinia()
  app.use(store)
  return store
}
