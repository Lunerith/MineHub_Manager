// 引入依赖
import App from './App.vue'
import { createApp } from 'vue'
import { setupStore } from './stores'
import { setupRouter } from './router'
import { MineHubUi } from '@minehub/ui'

// 准备并挂载应用
export async function startMineHub() {
  const app = createApp(App)
  await import('./assets/styles/index.scss')
  await setupRouter(app)
  await setupStore(app)
  app.use(MineHubUi)
  app.mount('#app')
}
