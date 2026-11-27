<script setup lang="ts">
// 引入依赖
import type { IconNode } from 'lucide'
import { StatusIndicator } from '@/components'
import { PanelLeftClose, PanelLeftOpen } from 'lucide'
import type { StatusIndicatorStatus } from '@/components'
import type { MBreadcrumbItem, MDropdownItem } from '@minehub/ui'
import { MBreadcrumb, MButton, MDropdown, MTooltip } from '@minehub/ui'

// 定义头部操作项
interface HomeHeaderAction {
  key: string
  icon: IconNode
  title: string
  disabled?: boolean
}

// 定义组件属性
defineProps<{
  breadcrumbItems: MBreadcrumbItem[],
  userName: string,
  menuItems: MDropdownItem[],
  sidebarCollapsed: boolean,
  actions: HomeHeaderAction[],
  webSocketStatus: {
    label: string,
    indicator: StatusIndicatorStatus
  }
}>()

// 定义组件事件
const emit = defineEmits<{
  select: [item: MDropdownItem],
  toggleSidebar: [],
  action: [key: string, event: MouseEvent]
}>()
</script>

<template>
  <div class="home-header">
    <div class="home-header__left">
      <MTooltip :content="sidebarCollapsed ? '展开侧边栏' : '收起侧边栏'" placement="bottom">
        <MButton
          circle
          type="text"
          @click="emit('toggleSidebar')"
          :icon="sidebarCollapsed ? PanelLeftOpen : PanelLeftClose"
        />
      </MTooltip>
      <MBreadcrumb :items="breadcrumbItems" />
    </div>
    <div class="home-header__right">
      <StatusIndicator class="home-header__status" :status="webSocketStatus.indicator" motion="breath">{{ webSocketStatus.label }}</StatusIndicator>
      <MTooltip
        v-for="action in actions"
        :key="action.key"
        :content="action.title"
        placement="bottom">
        <MButton
          circle
          type="text"
          :icon="action.icon"
          :disabled="action.disabled"
          @click="emit('action', action.key, $event)"
        />
      </MTooltip>
      <MDropdown :items="menuItems" @select="emit('select', $event)">
        {{ userName }}
      </MDropdown>
    </div>
  </div>
</template>

<style scoped lang="scss">
.home-header {
  width: 100%;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--mh-semantic-spacing-default);
}

.home-header__left, .home-header__right {
  min-width: 0;
  display: flex;
  align-items: center;
}

.home-header__left {
  flex: 1;
  gap: var(--mh-semantic-spacing-default);
}

.home-header__right {
  flex-shrink: 0;
  gap: var(--mh-semantic-spacing-compact);
}

.home-header__status {
  margin-right: var(--mh-semantic-spacing-default);
}
</style>
