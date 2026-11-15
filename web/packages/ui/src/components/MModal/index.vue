<script setup lang="ts">
// 引入依赖
import ModalItem from './ModalItem.vue'
import type { ModalEntry } from './types'

// 定义模态框宿主属性和事件
defineProps<{ entries: ModalEntry[] }>()
const emit = defineEmits<{ left: [id: number] }>()
</script>

<template>
  <ModalItem
    :entry="entry"
    :key="entry.id"
    v-for="entry in entries"
    @left="emit('left', entry.id)"
  />
</template>
