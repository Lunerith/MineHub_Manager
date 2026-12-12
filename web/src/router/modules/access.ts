// 引入依赖
import { Boxes, Coffee, Server } from 'lucide'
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
    },
    {
      path: 'cores',
      name: 'coreManagement',
      component: () => import('@/views/Cores/index.vue'),
      meta: {
        title: '核心管理',
        icon: Boxes,
        group: '资源管理',
        description: '管理 Minecraft 服务端核心文件'
      }
    },
    {
      path: 'java-environments',
      name: 'javaManagement',
      component: () => import('@/views/Java/index.vue'),
      meta: {
        title: 'Java 版本管理',
        icon: Coffee,
        group: '资源管理',
        description: '管理可用于启动服务端的 Java 环境'
      }
    }
  ]
}
