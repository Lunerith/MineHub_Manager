<script setup lang="ts">
// 引入依赖
import type { JavaEnvironment } from '@/types'
import { MButton, MEmpty, MTable } from '@minehub/ui'
import { javaEnvironmentColumns } from '@/views/JavaEnvironments/constants/javaEnvironmentColumns'

// 定义组件属性和事件
const props = defineProps<{
  javaEnvironments: JavaEnvironment[]
  isLoading: boolean
  errorMessage: string
}>()
const emit = defineEmits<{ retry: [] }>()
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
    :data="props.javaEnvironments"
    :columns="javaEnvironmentColumns"
    :loading="props.isLoading"
  />
</template>
