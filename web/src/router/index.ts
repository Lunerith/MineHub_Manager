// 引入依赖
import type { App } from 'vue'
import { setupGuard } from './guard'
import { BaseRoutes } from './modules/base'
import { AccessRoutes } from './modules/access'
import { createRouter, createWebHistory } from 'vue-router'

// 导出路由配置
export { AccessRoutes, BaseRoutes }

// 创建并注册应用路由
export function setupRouter(app: App) {
  const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: BaseRoutes()
  })
  setupGuard(router)
  app.use(router)
  return router.isReady()
}
