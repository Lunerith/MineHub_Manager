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
  await setupRouter(app)
  await setupStore(app)
  app.use(MineHubUi)
  app.mount('#app')
  setupWebSocket()
}

// 初始化 WebSocket 连接和测试消息
function setupWebSocket() {
  const { connect, send, subscribe } = useAdminWebSocket()
  subscribe('/topic/pong', (message) => {
    console.log('收到服务端消息:', message.body)
  })
  void connect()
    .then(() => send('/app/ping', 'hello'))
    .catch((error) => {
      console.error('WebSocket 连接失败', error)
    })
}
