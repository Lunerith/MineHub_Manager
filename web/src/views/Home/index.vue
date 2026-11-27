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
import HomeSidebar from './components/Sidebar.vue'
import HomeContent from './components/Content.vue'
import type { MBreadcrumbItem } from '@minehub/ui'
import { userMenuItems } from './constants/homeUserMenu'
import { getHeaderActions } from './constants/homeHeaderActions'
import { webSocketStatusItems } from './constants/webSocketStatus'
import { useAdminWebSocket, useThemeTransition } from '@/composables'

// 定义变量
const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const { theme } = storeToRefs(appStore)
const { toggleTheme } = useThemeTransition({ theme })
const { status: webSocketStatus } = useAdminWebSocket()

// 将首页子路由转换为导航菜单
const menuItems = AccessRoutes().flatMap((item) => {
  const { title, icon, group } = item.meta ?? {}
  if (!item.name
    || typeof title !== 'string'
    || typeof group !== 'string'
    || !Array.isArray(icon)
  ) return []
  return [{
    name: item.name,
    label: title,
    icon: icon as IconNode,
    group,
    to: router.resolve({ name: item.name }).path
  }]
})

// 活动标签页跳转
const activeTo = computed(() => {
  return menuItems.find(({ name }) =>
    route.matched.some((record) => record.name === name)
  )?.to
})

// 根据匹配的路由生成面包屑
const breadcrumbItems = computed<MBreadcrumbItem[]>(() => route.matched.flatMap((record) => {
  const { title, icon } = record.meta
  if (typeof title !== 'string') return []
  return [{ key: record.path, label: title, icon: Array.isArray(icon) ? icon as IconNode : undefined }]
}))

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
      brand-title="MineHub"
      brand-icon="/favicon.ico"
      :collapsed="appStore.isSidebarCollapsed"
    />
    <MLayout>
      <MHeader>
        <HomeHeader
          user-name="用户"
          :menu-items="userMenuItems"
          @action="handleHeaderAction"
          :breadcrumb-items="breadcrumbItems"
          @toggle-sidebar="appStore.toggleSidebar()"
          :actions="getHeaderActions(appStore.theme)"
          :sidebar-collapsed="appStore.isSidebarCollapsed"
          :web-socket-status="webSocketStatusItems[webSocketStatus]"
        />
      </MHeader>
      <HomeContent />
    </MLayout>
  </MLayout>
</template>

