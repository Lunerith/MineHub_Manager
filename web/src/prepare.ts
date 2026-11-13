// 引入依赖
import App from './App.vue'
import { createApp } from 'vue'
import { setupRouter } from './router'

// 准备并挂载应用
export async function startMineHub() {
  const app = createApp(App)
  await setupRouter(app)
  app.mount('#app')
}
