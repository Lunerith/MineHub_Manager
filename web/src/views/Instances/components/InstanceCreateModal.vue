<script setup lang="ts">
// 引入依赖
import { Server } from 'lucide'
import { MButton, MCard } from '@minehub/ui'

// 定义关闭操作
defineProps<{ onClose: () => void }>()
</script>

<template>
  <MCard title="创建实例" :icon="Server" class="instance-create-modal">
    <p>创建实例内容待完善</p>
    <template #footer><MButton type="text" @click="onClose">关闭</MButton></template>
  </MCard>
</template>

<style scoped lang="scss">
.instance-create-modal { width: min(480px, calc(100vw - 48px)); }
p { margin: 0; }
</style>
