// 引入依赖
import { House } from 'lucide'
import { DevRoutes } from './dev'
import { AccessRoutes } from './access'
import type { RouteRecordRaw } from 'vue-router'


// 定义基础页面路由
export function BaseRoutes(): RouteRecordRaw[] {
  return [
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/Home/index.vue'),
      redirect: { name: 'instanceList' },
      meta: { title: '首页', icon: House },
      children: [...AccessRoutes(), ...DevRoutes()]
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/Login/index.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/setup',
      name: 'setup',
      component: () => import('@/views/Setup/index.vue'),
      meta: { title: '初始化' }
    },
    {
      path: '/404',
      name: 'notFound',
      component: () => import('@/views/NotFound/index.vue'),
      meta: { title: '页面不存在' }
    },
    { path: '/:pathMatch(.*)*', redirect: '/404' }
  ]
}
