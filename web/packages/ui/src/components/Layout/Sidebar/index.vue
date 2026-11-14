<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import type { MSidebarProps } from './types'
import { getLayoutSizeStyle } from '../../../utils'

// 定义组件名称
defineOptions({
  name: 'MSidebar'
})

// 定义组件属性
const props = withDefaults(defineProps<MSidebarProps>(), { width: 240 })

// 计算侧边栏宽度样式
const sidebarStyle = computed(() => getLayoutSizeStyle('width', props.collapsed ? props.collapsedWidth ?? props.width : props.width))
</script>

<template>
  <aside class="m-layout-sidebar" :style="sidebarStyle">
    <slot />
  </aside>
</template>

<style scoped lang="scss">
@use '../../../styles/modules/token' as token;
@use '../../../styles/modules/motion' as motion;

.m-layout-sidebar {
  height: 100%;
  min-width: 0;
  display: flex;
  overflow: auto;
  grid-area: sidebar;
  @include motion.transition(
    $property: width,
    $easing: var(--mh-components-sidebar-nav-motion-easing),
    $duration: var(--mh-components-sidebar-nav-motion-collapse-duration)

  );
}

@media (max-width: calc(token.$mh-semantic-breakpoint-tablet - 1px)) {
  .m-layout-sidebar {
    width: 100% !important;
  }
}
</style>
