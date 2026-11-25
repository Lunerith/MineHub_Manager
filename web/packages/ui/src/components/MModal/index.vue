<script setup lang="ts">
// 引入依赖
import ModalItem from './ModalItem.vue'
import type { ModalEntry } from './types'
import type { UiTheme } from '../MConfigProvider/types'

// 定义模态框宿主属性和事件
defineProps<{ entries: ModalEntry[], theme: UiTheme }>()
const emit = defineEmits<{ left: [id: number] }>()
</script>

<template>
  <ModalItem
    :entry="entry"
    :theme="theme"
    :key="entry.id"
    v-for="entry in entries"
    @left="emit('left', entry.id)"
  />
</template>
