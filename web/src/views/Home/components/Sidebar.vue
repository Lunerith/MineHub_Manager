<script setup lang="ts">
// 引入依赖
import type { MSidebarNavItem } from '@minehub/ui'
import { MSidebar, MSidebarNav } from '@minehub/ui'

// 定义组件属性
withDefaults(defineProps<{
  activeTo?: string
  brandIcon: string
  collapsed: boolean
  brandTitle: string
  items: MSidebarNavItem[]
}>(), {
  activeTo: undefined
})
</script>

<template>
  <MSidebar :collapsed="collapsed" :collapsed-width="64">
    <div class="home-sidebar">
      <div class="home-sidebar__brand" :class="{ 'is-collapsed': collapsed }">
        <img class="home-sidebar__brand-icon" :src="brandIcon" alt="" draggable="false" />
        <span class="home-sidebar__brand-title">{{ brandTitle }}</span>
      </div>
      <MSidebarNav :items="items" :active-to="activeTo" :collapsed="collapsed" />
    </div>
  </MSidebar>
</template>

<style scoped lang="scss">
@use '@minehub/ui/motion/mixins' as motion;

.home-sidebar {
  width: 100%;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--mh-semantic-spacing-default);
  padding-top: var(--mh-semantic-spacing-default);

  &__brand {
    min-width: 0;
    display: flex;
    overflow: hidden;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
    padding: 0 var(--mh-semantic-spacing-comfortable);
  }

  &__brand-icon {
    width: 32px;
    height: 32px;
    flex: 0 0 32px;
    user-select: none;
    pointer-events: none;
    border-radius: var(--mh-semantic-radius-default);
  }

  &__brand-title {
    min-width: 0;
    font-size: var(--mh-semantic-font-size-title);
    overflow: hidden;
    user-select: none;
    white-space: nowrap;
    @include motion.transition(
      $property: (width, opacity),
      $duration: var(--mh-components-sidebar-nav-motion-collapse-duration),
      $easing: var(--mh-components-sidebar-nav-motion-easing)
    );
  }
}


.home-sidebar__brand.is-collapsed .home-sidebar__brand-title {
  width: 0;
  opacity: 0;
}
</style>
