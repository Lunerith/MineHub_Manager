<script setup lang="ts">
// 引入依赖
import { InstanceLayout } from '@/layouts'
import InstanceCard from './InstanceCard.vue'
import { MButton, MEmpty, MSpin } from '@minehub/ui'
import type { InstanceControlKey } from '../index.ts'
import type { InstanceListItem, InstanceLayoutMode } from '@/types'

// 定义组件属性
const props = defineProps<{
  instances: InstanceListItem[]
  filteredInstances: InstanceListItem[]
  isLoading: boolean
  errorMessage: string
  layout: InstanceLayoutMode
  controlsReady: boolean
  pendingControls: ReadonlySet<string>
  runtimeNotices: Record<string, string>
}>()

// 定义组件事件
const emit = defineEmits<{
  refresh: []
  openPage: [instanceId: string, name: 'instanceConsole' | 'instanceFiles']
  control: [instance: InstanceListItem, key: InstanceControlKey]
  menuSelect: [instance: InstanceListItem, key: string]
}>()
</script>

<template>
  <MSpin :spinning="props.isLoading" :delay="200" tip="正在加载实例" fill>
    <MEmpty v-if="props.errorMessage" title="获取实例列表失败" :description="props.errorMessage">
      <template #actions><MButton @click="emit('refresh')">重试</MButton></template>
    </MEmpty>
    <div v-else-if="props.isLoading && !props.instances.length" />
    <InstanceLayout v-else-if="!props.instances.length" :mode="props.layout" />
    <MEmpty v-else-if="!props.filteredInstances.length" title="没有匹配的实例" description="请调整搜索或筛选条件" />
    <InstanceLayout v-else-if="props.layout === 'grid'" :mode="props.layout">
      <div v-for="(instance, index) in props.filteredInstances" :key="instance.id" class="motion-stagger-enter" :style="{ '--motion-stagger-index': index }">
        <InstanceCard
          :instance="instance"
          :runtime-notice="props.runtimeNotices[instance.id] ?? ''"
          :control-disabled="!props.controlsReady || props.pendingControls.has(instance.id)"
          :on-control="(key) => emit('control', instance, key)"
          @menu-select="emit('menuSelect', instance, $event)"
          @open-files="emit('openPage', instance.id, 'instanceFiles')"
          @open-console="emit('openPage', instance.id, 'instanceConsole')"
        />
      </div>
    </InstanceLayout>
    <MEmpty v-else title="星图尚未开放" description="请切换到卡片布局查看实例" />
  </MSpin>
</template>
