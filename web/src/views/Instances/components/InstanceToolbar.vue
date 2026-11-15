<script setup lang="ts">
// 引入依赖
import { computed, ref } from 'vue'
import { LayoutGrid, Orbit, Search } from 'lucide'
import { MIcon, MInput, MSelect, MSegmented } from '@minehub/ui'
import type { MSelectOption, MSelectValue, MSegmentedOption, MSegmentedValue } from '@minehub/ui'
import type { InstanceLayoutMode } from '../types'

// 定义布局状态和选项
const layout = defineModel<InstanceLayoutMode>('layout', { required: true })
const selectedLayout = computed<MSegmentedValue>({ get: () => layout.value, set: (value) => { if (value === 'grid' || value === 'plain') layout.value = value } })
const layoutOptions: MSegmentedOption[] = [{ value: 'grid', label: '卡片', icon: LayoutGrid }, { value: 'plain', label: '星图', icon: Orbit }]

// 定义筛选条件和选项
const keyword = ref('')
const status = ref<MSelectValue | null>(null)
const instanceType = ref<MSelectValue | null>(null)
const coreType = ref<MSelectValue | null>(null)
const statusOptions: MSelectOption[] = [
  { value: 'running', label: '运行中' },
  { value: 'stopped', label: '已停止' },
  { value: 'starting', label: '启动中' },
  { value: 'stopping', label: '停止中' }
]
const instanceTypeOptions: MSelectOption[] = []
const coreTypeOptions: MSelectOption[] = []
</script>

<template>
  <div class="instances-toolbar">
    <div class="instances-toolbar__filters">
      <MInput v-model="keyword" placeholder="搜索实例名称" :width="200">
        <template #suffix><MIcon :icon="Search" /></template>
      </MInput>
      <MSelect v-model="status" :options="statusOptions" placeholder="实例状态" :width="140" />
      <MSelect v-model="instanceType" :options="instanceTypeOptions" placeholder="实例类型" :width="140" />
      <MSelect v-model="coreType" :options="coreTypeOptions" placeholder="核心类型" :width="140" />
    </div>
    <MSegmented v-model="selectedLayout" :options="layoutOptions" />
  </div>
</template>

<style scoped lang="scss">
.instances-toolbar {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--mh-semantic-spacing-default);

  &__filters {
    min-width: 0;
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
  }
}
</style>
