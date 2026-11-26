// 引入依赖
import { Boxes, Coffee, Server } from 'lucide'
import type { RouteRecordRaw } from 'vue-router'

// 定义首页子路由
export function AccessRoutes(): RouteRecordRaw[] {
  return [
    {
      path: 'instances',
      name: 'instances',
      meta: {
        title: '实例管理',
        icon: Server,
        group: '服务器',
        description: '管理你的 Minecraft 服务器实例'
      },
      children: [
        {
          path: '',
          name: 'instanceList',
          component: () => import('@/views/Instances/index.vue')
        },
        {
          path: ':instanceId',
          children: [
            {
              path: '',
              redirect: (to) => ({
                name: 'instanceConsole',
                params: { instanceId: to.params.instanceId }
              })
            },
            {
              path: 'console',
              name: 'instanceConsole',
              component: () => import('@/views/Instances/pages/Console/index.vue'),
              meta: { title: '控制台', description: '' }
            },
            {
              path: 'files',
              name: 'instanceFiles',
              component: () => import('@/views/Instances/pages/FilesManager/index.vue'),
              meta: { title: '文件管理', description: '' }
            }
          ]
        }
      ]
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
      name: 'javaEnvironmentManagement',
      component: () => import('@/views/JavaEnvironments/index.vue'),
      meta: {
        title: 'Java 版本管理',
        icon: Coffee,
        group: '资源管理',
        description: '管理可用于启动服务端的 Java 环境'
      }
    }
  ]
}
