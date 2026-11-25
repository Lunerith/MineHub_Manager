<script setup lang="ts">
// 引入依赖
import { MButton } from '@minehub/ui'
import type { InstanceAction } from '../types.ts'

// 定义组件属性
defineProps<{ actions: readonly InstanceAction[] }>()
const emit = defineEmits<{ select: [key: string, event: MouseEvent] }>()
</script>

<template>
  <MButton v-for="action in actions" :key="action.key" :type="action.type" :icon="action.icon" :disabled="action.disabled" @click="emit('select', action.key, $event)">
    {{ action.label }}
  </MButton>
</template>
