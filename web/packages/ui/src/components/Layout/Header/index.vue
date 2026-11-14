<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import type { MHeaderProps } from './types'
import { getLayoutSizeStyle } from '../../../utils'


// 定义组件名称
defineOptions({
  name: 'MHeader'
})

// 定义组件属性
const props = defineProps<MHeaderProps>()

// 计算头部高度样式
const headerStyle = computed(() => getLayoutSizeStyle('height', props.height, 'var(--mh-components-layout-header-height)'))
</script>

<template>
  <header class="m-layout-header" :style="headerStyle">
    <slot />
  </header>
</template>

<style scoped lang="scss">
.m-layout-header {
  width: 100%;
  min-width: 0;
  display: flex;
  grid-area: header;
  align-items: center;
  box-sizing: border-box;
  padding-inline: var(--mh-components-layout-horizontal-padding);
}
</style>
