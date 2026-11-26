<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import { Search } from 'lucide'
import type { InstanceLayoutMode } from '@/types'
import { MIcon, MInput, MSelect, MSegmented } from '@minehub/ui'
import type { MSelectOption, MSelectValue, MSegmentedOption, MSegmentedValue } from '@minehub/ui'

// 定义工具栏选项
const props = defineProps<{
  statusOptions: readonly MSelectOption[]
  instanceTypeOptions: readonly MSelectOption[]
  coreTypeOptions: readonly MSelectOption[]
  layoutOptions: readonly MSegmentedOption[]
}>()

// 定义变量
const keyword = defineModel<string>('keyword', { required: true })
const coreType = defineModel<MSelectValue>('coreType', { required: true })
const instanceType = defineModel<MSelectValue>('instanceType', { required: true })
const status = defineModel<MSelectValue>('status', { required: true })
const layout = defineModel<InstanceLayoutMode>('layout', { required: true })

// 定义布局设置
const selectedLayout = computed<MSegmentedValue>({
  get: () => layout.value,
  set: (value) => { if (value === 'grid' || value === 'plain') layout.value = value}
})

</script>

<template>
  <div class="instances-toolbar">
    <div class="instances-toolbar__filters">
      <MInput v-model="keyword" placeholder="搜索实例名称" :width="200">
        <template #suffix><MIcon :icon="Search" /></template>
      </MInput>
      <MSelect v-model="status" :options="props.statusOptions" placeholder="实例状态" :width="140" />
      <MSelect v-model="instanceType" :options="props.instanceTypeOptions" placeholder="实例类型" :width="140" />
      <MSelect v-model="coreType" :options="props.coreTypeOptions" placeholder="核心类型" :width="140" />
    </div>
    <MSegmented v-model="selectedLayout" :options="props.layoutOptions" />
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
