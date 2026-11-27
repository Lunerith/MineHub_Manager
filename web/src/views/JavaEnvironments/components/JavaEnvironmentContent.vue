<script setup lang="ts">
// 引入依赖
import type { JavaEnvironment } from '@/types'
import { MButton, MEmpty, MTable } from '@minehub/ui'
import { javaEnvironmentColumns } from '@/views/JavaEnvironments/constants/javaEnvironmentColumns'
import { javaEnvironmentContextMenu } from '@/views/JavaEnvironments/constants/javaEnvironmentContextMenu'

// 定义组件事件
const props = defineProps<{
  javaEnvironments: JavaEnvironment[]
  isLoading: boolean
  errorMessage: string
}>()

// 定义组件事件
const emit = defineEmits<{
  retry: [],
  menuSelect: [key: string, id: string]
}>()
</script>

<template>
  <MEmpty v-if="props.errorMessage" title="获取 Java 环境失败" :description="props.errorMessage">
    <template #actions>
      <MButton @click="emit('retry')">重试</MButton>
    </template>
  </MEmpty>

  <MTable
    v-else
    row-key="id"
    :loading="props.isLoading"
    :data="props.javaEnvironments"
    :columns="javaEnvironmentColumns"
    :context-menu="javaEnvironmentContextMenu"
    @context-menu-select="(item, row) => emit('menuSelect', item.key, row.id)"
  />
</template>
