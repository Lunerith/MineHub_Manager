// 引入依赖
import { Server } from 'lucide'
import type { RouteRecordRaw } from 'vue-router'

// 定义首页子路由
export function AccessRoutes(): RouteRecordRaw[] {
  return [
    {
      path: 'instances',
      name: 'instances',
      component: () => import('@/views/Instances/index.vue'),
      meta: {
        title: '实例管理',
        icon: Server,
        group: '服务器',
        description: '管理你的 Minecraft 服务器实例'
      }
    }
  ]
}
