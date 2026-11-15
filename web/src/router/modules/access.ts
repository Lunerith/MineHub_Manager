// 引入依赖
import { Server } from 'lucide'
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
    }
  ]
}
