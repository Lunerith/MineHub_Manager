<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bell, LogOut, Moon, Settings, Sun, UserRound } from 'lucide'
import type { IconNode } from 'lucide'
import { MFooter, MHeader, MLayout } from '@minehub/ui'
import type { MDropdownItem } from '@minehub/ui'
import { AccessRoutes } from '@/router'
import { useAppStore } from '@/stores'
import { useThemeTransition } from '@/composables'
import { storeToRefs } from 'pinia'
import HomeHeader from './components/Header.vue'
import HomeSidebar from './components/Sidebar.vue'
import HomeContent from './components/Content.vue'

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

// 定义用户菜单展示数据
const userName = '用户'
const userMenuItems: MDropdownItem[] = [
  { key: 'profile', label: '个人资料', icon: UserRound },
  { key: 'logout', label: '退出登录', icon: LogOut, danger: true }
]
const headerActions = computed(() => [
  { key: 'notifications', icon: Bell, title: '通知' },
  { key: 'theme', icon: appStore.theme === 'light' ? Moon : Sun, title: appStore.theme === 'light' ? '深色主题' : '浅色主题' },
  { key: 'settings', icon: Settings, title: '设置' }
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
          :menu-items="userMenuItems"
          :actions="headerActions"
          :sidebar-collapsed="appStore.isSidebarCollapsed"
          @toggle-sidebar="appStore.toggleSidebar()"
          @action="handleHeaderAction"
        />
      </MHeader>
      <HomeContent />
      <MFooter>4</MFooter>
    </MLayout>
  </MLayout>
</template>

