<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import type { Core } from '@/types'
import { MButton, MEmpty, MTable } from '@minehub/ui'
import { coreColumns, type CoreTableRow } from '@/views/Cores/constants/coreColumns'
import { getCoreTypeLabel } from '@/views/Cores/constants/coreTypes'

// 定义组件属性和事件
const props = defineProps<{
  cores: Core[]
  isLoading: boolean
  errorMessage: string
}>()
const emit = defineEmits<{ retry: [] }>()

// 转换核心类型编码为展示名称
const tableCores = computed<CoreTableRow[]>(() => props.cores.map((core) => ({
  ...core,
  coreType: getCoreTypeLabel(core.coreType)
})))
</script>

<template>
  <MEmpty v-if="props.errorMessage" title="获取核心列表失败" :description="props.errorMessage">
    <template #actions>
      <MButton @click="emit('retry')">重试</MButton>
    </template>
  </MEmpty>

  <MTable
    v-else
    row-key="id"
    :data="tableCores"
    :columns="coreColumns"
    :loading="props.isLoading"
  />
</template>
