<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import type { IconNode } from 'lucide'
import { useAppStore } from '@/stores'
import { AccessRoutes } from '@/router'
import { MHeader, MLayout } from '@minehub/ui'
import HomeHeader from './components/Header.vue'
import { useRoute, useRouter } from 'vue-router'
import { useThemeTransition } from '@/composables'
import HomeSidebar from './components/Sidebar.vue'
import HomeContent from './components/Content.vue'
import type { MBreadcrumbItem, MDropdownItem } from '@minehub/ui'
import { Bell, LogOut, Moon, Settings, Sun, UserRound } from 'lucide'

// 定义侧边栏状态和路由
const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const { theme } = storeToRefs(appStore)
const { toggleTheme } = useThemeTransition({ theme })

// 将首页子路由转换为导航菜单
const menuRoutes = AccessRoutes().flatMap((item) => {
  const { title, icon, group } = item.meta ?? {}
  if (!item.name || typeof title !== 'string' || typeof group !== 'string' || !Array.isArray(icon)) return []
  return [{ name: item.name, item: { label: title, icon: icon as IconNode, group, to: router.resolve({ name: item.name }).path } }]
})

const menuItems = menuRoutes.map(({ item }) => item)
const activeTo = computed(() => menuRoutes.find(({ name }) => route.matched.some((record) => record.name === name))?.item.to)

// 根据匹配的路由生成面包屑
const breadcrumbItems = computed<MBreadcrumbItem[]>(() => route.matched.flatMap((record) => {
  const { title, icon } = record.meta
  if (typeof title !== 'string') return []
  return [{ key: record.path, label: title, icon: Array.isArray(icon) ? icon as IconNode : undefined }]
}))

// 定义用户菜单展示数据
const userName = '用户'
const userMenuItems: MDropdownItem[] = [
  { key: 'profile', label: '个人资料（未开放）', icon: UserRound, disabled: true },
  { key: 'logout', label: '退出登录（未开放）', icon: LogOut, danger: true, disabled: true }
]
const headerActions = computed(() => [
  { key: 'notifications', icon: Bell, title: '通知（未开放）', disabled: true },
  { key: 'theme', icon: appStore.theme === 'light' ? Moon : Sun, title: appStore.theme === 'light' ? '深色主题' : '浅色主题' },
  { key: 'settings', icon: Settings, title: '设置（未开放）', disabled: true }
])

// 处理头部操作
function handleHeaderAction(key: string, event: MouseEvent) {
  if (key === 'theme') void toggleTheme(event)
}
</script>

<template>
  <MLayout>
    <HomeSidebar
      :items="menuItems"
      :active-to="activeTo"
      :collapsed="appStore.isSidebarCollapsed"
      brand-icon="/favicon.ico"
      brand-title="MineHub"
    />
    <MLayout>
      <MHeader>
        <HomeHeader
          :user-name="userName"
          :breadcrumb-items="breadcrumbItems"
          :menu-items="userMenuItems"
          :actions="headerActions"
          :sidebar-collapsed="appStore.isSidebarCollapsed"
          @toggle-sidebar="appStore.toggleSidebar()"
          @action="handleHeaderAction"
        />
      </MHeader>
      <HomeContent />
    </MLayout>
  </MLayout>
</template>

