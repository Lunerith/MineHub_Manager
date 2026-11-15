<script setup lang="ts">
// 引入依赖
import { Server } from 'lucide'
import { MButton, MCard } from '@minehub/ui'

// 定义示例操作
defineProps<{ onCancel: () => void; onSuccess: () => void }>()
</script>

<template>
  <MCard title="创建实例" :icon="Server" class="modal-example">
    <p>内容、标题和操作区域由弹窗组件自行组织。</p>
    <template #footer>
      <MButton type="text" @click="onCancel">取消</MButton>
      <MButton @click="onSuccess">创建</MButton>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.modal-example { width: min(480px, calc(100vw - 48px)); }
p { margin: 0; }
</style>
