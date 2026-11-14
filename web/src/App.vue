<script setup lang="ts">
// 引入依赖
import { MConfigProvider } from '@minehub/ui'
import { useAppStore } from '@/stores'

// 获取应用状态
const appStore = useAppStore()
</script>

<template>
  <MConfigProvider :theme="appStore.theme">
    <RouterView />
  </MConfigProvider>
</template>
