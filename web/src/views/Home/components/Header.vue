<script setup lang="ts">
// 引入依赖
import { PanelLeftClose, PanelLeftOpen } from 'lucide'
import { MBreadcrumb, MButton, MDropdown, MTooltip } from '@minehub/ui'
import type { MBreadcrumbItem, MDropdownItem } from '@minehub/ui'
import type { IconNode } from 'lucide'

// 定义头部操作项
interface HomeHeaderAction {
  key: string
  icon: IconNode
  title: string
  disabled?: boolean
}

// 定义组件属性和事件
defineProps<{ breadcrumbItems: MBreadcrumbItem[], userName: string, menuItems: MDropdownItem[], sidebarCollapsed: boolean, actions: HomeHeaderAction[] }>()
const emit = defineEmits<{ select: [item: MDropdownItem], toggleSidebar: [], action: [key: string, event: MouseEvent] }>()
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

.home-header__left,
.home-header__right {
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
</style>
