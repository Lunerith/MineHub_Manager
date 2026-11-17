<script setup lang="ts">
// 引入依赖
import { useAppStore } from '@/stores'
import { MConfigProvider } from '@minehub/ui'

// 获取应用状态
const appStore = useAppStore()
</script>

<template>
  <MConfigProvider :theme="appStore.theme">
    <RouterView />
  </MConfigProvider>
</template>
