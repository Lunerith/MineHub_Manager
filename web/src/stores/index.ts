// 引入依赖
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import type { App } from 'vue'

// 状态模块入口
export * from './modules/useAppStore'

// 创建并注册应用状态
export async function setupStore(app: App) {
  const store = createPinia()
  store.use(piniaPluginPersistedstate)
  app.use(store)
  return store
}
