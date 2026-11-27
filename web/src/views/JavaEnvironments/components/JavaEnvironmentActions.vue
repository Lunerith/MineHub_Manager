<script setup lang="ts">
// 引入依赖
import { MButton } from '@minehub/ui'
import type { JavaEnvironmentAction } from '../index.ts'

// 定义组件属性
defineProps<{ actions: readonly JavaEnvironmentAction[] }>()

// 定义组件事件
const emit = defineEmits<{ select: [key: string, event: MouseEvent] }>()
</script>

<template>
  <MButton
    :key="action.key"
    :type="action.type"
    :icon="action.icon"
    v-for="action in actions"
    :disabled="action.disabled"
    @click="emit('select', action.key, $event)">
    {{ action.label }}
  </MButton>
</template>
