<script setup lang="ts">
// 引入依赖
import { MButton } from '@minehub/ui'
import type { InstanceAction } from '../types.ts'

// 定义组件属性
defineProps<{ actions: readonly InstanceAction[] }>()
</script>

<template>
  <MButton v-for="action in actions" :key="action.key" :type="action.type" :icon="action.icon">
    {{ action.label }}
  </MButton>
</template>
