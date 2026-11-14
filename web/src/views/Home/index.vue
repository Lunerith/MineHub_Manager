<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { IconNode } from 'lucide'
import { MButton, MContent, MFooter, MHeader, MLayout, MSidebar, MSidebarNav } from '@minehub/ui'
import { AccessRoutes } from '@/router'
import { useAppStore } from '@/stores/modules'

// 定义侧边栏状态和路由
const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

// 将首页子路由转换为导航菜单
const menuRoutes = AccessRoutes().flatMap((item) => {
  const { title, icon, group } = item.meta ?? {}
  if (!item.name || typeof title !== 'string' || typeof group !== 'string' || !Array.isArray(icon)) return []
  return [{ name: item.name, item: { label: title, icon: icon as IconNode, group, to: router.resolve({ name: item.name }).path } }]
})
const menuItems = menuRoutes.map(({ item }) => item)
const activeTo = computed(() => menuRoutes.find(({ name }) => route.matched.some((record) => record.name === name))?.item.to)

</script>

<template>
  <MLayout>
    <MSidebar :collapsed="appStore.isSidebarCollapsed" :collapsed-width="64">
      <div class="home-sidebar">
        <MButton type="text" size="small" @click="appStore.toggleSidebar()">{{ appStore.isSidebarCollapsed ? '展开' : '收起' }}</MButton>
        <MSidebarNav :items="menuItems" :active-to="activeTo" :collapsed="appStore.isSidebarCollapsed" />
      </div>
    </MSidebar>
    <MLayout>
      <MHeader>2</MHeader>
      <MContent>
        <RouterView />
      </MContent>
      <MFooter>4</MFooter>
    </MLayout>
  </MLayout>
</template>

<style scoped lang="scss">
.home-sidebar {
  display: flex;
  flex-direction: column;
  width: 100%;
  min-width: 0;
  padding-top: var(--mh-semantic-spacing-default);
}

.home-sidebar > .m-button { margin-left: var(--mh-semantic-spacing-default); }
</style>
