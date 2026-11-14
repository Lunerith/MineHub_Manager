<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import type { MFooterProps } from './types'
import { getLayoutSizeStyle } from '../../../utils'

// 定义组件名称
defineOptions({
  name: 'MFooter'
})

// 定义组件属性
const props = withDefaults(defineProps<MFooterProps>(), { height: 36 })

// 计算底部高度样式
const footerStyle = computed(() => getLayoutSizeStyle('height', props.height))
</script>

<template>
  <footer class="m-layout-footer" :style="footerStyle">
    <slot />
  </footer>
</template>

<style scoped lang="scss">
.m-layout-footer {
  width: 100%;
  min-width: 0;
  display: flex;
  grid-area: footer;
  align-items: center;
  box-sizing: border-box;
  padding-inline: var(--mh-components-layout-horizontal-padding);
  border-top: 1px solid var(--mh-components-layout-footer-border-color);
  background-color: var(--mh-components-layout-footer-background);
}
</style>
