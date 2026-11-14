// 引入依赖
import { Boxes, Palette } from 'lucide'
import type { RouteRecordRaw } from 'vue-router'

// 定义开发工具类子路由
export function DevRoutes(): RouteRecordRaw[] {
  return [
    {
      path: 'design',
      name: 'design',
      component: () => import('@/views/Design/index.vue'),
      meta: {
        title: '设计预览',
        icon: Palette,
        group: '开发',
        description: '设计令牌与色板的实时预览'
      }
    },
    {
      path: 'components',
      name: 'components',
      component: () => import('@/views/Components/index.vue'),
      meta: {
        title: '组件展示',
        icon: Boxes,
        group: '开发',
        description: 'MineHub UI 组件的全量示例与状态'
      }
    }
  ]
}
