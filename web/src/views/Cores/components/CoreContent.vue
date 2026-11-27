<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import { Boxes } from 'lucide'
import type { Core } from '@/types'
import { formatTime } from '@/utils'
import { MButton, MEmpty, MTable } from '@minehub/ui'
import { getCoreTypeLabel } from '@/views/Cores/constants/coreTypes'
import { coreContextMenu } from '@/views/Cores/constants/coreContextMenu'
import { coreColumns, type CoreTableRow } from '@/views/Cores/constants/coreColumns'

// 定义组件属性
const props = defineProps<{
  cores: Core[]
  isLoading: boolean
  errorMessage: string
}>()

// 定义组件事件
const emit = defineEmits<{
  retry: [],
  menuSelect: [key: string, id: string]
}>()

// 转换核心列表展示字段
const tableCores = computed<CoreTableRow[]>(() => props.cores.map((core) => Object.assign({}, core, {
  coreType: getCoreTypeLabel(core.coreType),
  updateTime: formatTime(core.updateTime)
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
    :context-menu="coreContextMenu"
    @context-menu-select="(item, row) => emit('menuSelect', item.key, row.id)"
  >
    <template #empty>
      <MEmpty
        size="small"
        :icon="Boxes"
        title="暂无核心"
        description="上传服务端核心后即可在这里管理"
      />
    </template>
  </MTable>
</template>
