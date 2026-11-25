<script setup lang="ts">
// 引入依赖
import type { MIconProps } from './types'
import { MorphIcon } from 'morphicons/vue'

// 定义组件名称
defineOptions({
  name: 'MIcon',
  inheritAttrs: false
})

// 定义组件属性
const props = withDefaults(defineProps<MIconProps>(), {
  size: 16,
  color: 'currentColor'
})
</script>

<template>
  <MorphIcon
    v-bind="$attrs"
    :icon="props.icon"
    :size="props.size"
    :color="props.color"
    reduced-motion="user"
  />
</template>
