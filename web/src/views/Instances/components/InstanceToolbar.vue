<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import { LayoutGrid, Orbit, Search } from 'lucide'
import type { InstanceLayoutMode } from '../types'
import { MIcon, MInput, MSelect, MSegmented } from '@minehub/ui'
import type { MSelectOption, MSelectValue, MSegmentedOption, MSegmentedValue } from '@minehub/ui'

// 定义变量
const keyword = defineModel<string>('keyword', { required: true })
const coreType = defineModel<MSelectValue>('coreType', { required: true })
const instanceType = defineModel<MSelectValue>('instanceType', { required: true })
const layout = defineModel<InstanceLayoutMode>('layout', { required: true })

// 定义布局设置
const selectedLayout = computed<MSegmentedValue>({
  get: () => layout.value,
  set: (value) => { if (value === 'grid' || value === 'plain') layout.value = value}
})

// 定义布局选项
const layoutOptions: MSegmentedOption[] = [
  { value: 'grid', label: '卡片', icon: LayoutGrid },
  { value: 'plain', label: '星图（未开放）', icon: Orbit, disabled: true }
]

// 定义实例类型选项
const instanceTypeOptions: MSelectOption[] = [
  { value: 'all', label: '全部实例类型' },
  { value: 0, label: '单例服' },
  { value: 1, label: '群组服' }
]

// 定义核心类型选项
const coreTypeOptions: MSelectOption[] = [
  { value: 'all', label: '全部核心类型' },
  { value: 0, label: 'Paper' },
  { value: 1, label: 'Purpur' }
]

</script>

<template>
  <div class="instances-toolbar">
    <div class="instances-toolbar__filters">
      <MInput v-model="keyword" placeholder="搜索实例名称" :width="200">
        <template #suffix><MIcon :icon="Search" /></template>
      </MInput>
      <MSelect :options="[]" placeholder="状态未接入" :width="140" disabled />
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
