// 引入依赖
import { Palette, Server } from 'lucide'
import type { RouteRecordRaw } from 'vue-router'

// 定义首页子路由
export function AccessRoutes(): RouteRecordRaw[] {
  return [
    {
      path: 'instances',
      name: 'instances',
      component: () => import('@/views/Instances/index.vue'),
      meta: { title: '实例管理', icon: Server, group: '服务器' }
    },
    {
      path: 'design',
      name: 'design',
      component: () => import('@/views/Design/index.vue'),
      meta: { title: '设计预览', icon: Palette, group: '开发' }
    }
  ]
}
