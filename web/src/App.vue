<script setup lang="ts">
// 引入依赖
import { useAppStore } from '@/stores'
import { MConfigProvider } from '@minehub/ui'

// 获取应用状态
const appStore = useAppStore()
</script>

<template>
  <MConfigProvider class="app-background" :theme="appStore.theme">
    <RouterView />
  </MConfigProvider>
</template>

<style scoped lang="scss">
.app-background {
  background-image:
    linear-gradient(color-mix(in srgb, var(--mh-semantic-color-brand-default) 5%, transparent) 1px, transparent 1px),
    linear-gradient(90deg, color-mix(in srgb, var(--mh-semantic-color-brand-default) 5%, transparent) 1px, transparent 1px);
  background-size: 40px 40px;
}
</style>
