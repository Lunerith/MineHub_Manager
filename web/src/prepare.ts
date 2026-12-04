// 引入依赖
import App from './App.vue'
import { createApp } from 'vue'
import { setupStore } from './stores'
import { setupRouter } from './router'
import { MineHubUi } from '@minehub/ui'
import { useAdminWebSocket } from './composables'

// 准备并挂载应用
export async function startMineHub() {
  const app = createApp(App)
  await import('./assets/styles/index.scss')
  await setupStore(app)
  const routerReady = setupRouter(app)
  app.use(MineHubUi)
  app.mount('#app')
  await routerReady
  setupWebSocket()
}

// 初始化 WebSocket 连接
function setupWebSocket() {
  const { connect } = useAdminWebSocket()
  void connect()
    .catch((error) => {
      console.error('WebSocket 连接失败', error)
    })
}
