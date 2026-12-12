<script setup lang="ts">
// 引入依赖
import { Server } from 'lucide'
import { MEmpty } from '@minehub/ui'
import type { InstanceLayoutMode } from '@/types'
import { INSTANCE_LAYOUT_MODE } from '@/constants'

// 定义布局模式
defineProps<{ mode: InstanceLayoutMode }>()
</script>

<template>
  <div class="instance-layout" :class="{ 'instance-layout--grid': mode === INSTANCE_LAYOUT_MODE.GRID, 'is-empty': !$slots.default }">
    <slot>
      <MEmpty
        :icon="Server"
        title="暂无服务器实例"
        class="instance-layout__empty"
        description="创建或导入实例后，可以在这里管理服务器"
      />
    </slot>
  </div>
</template>

<style scoped lang="scss">
.instance-layout {
  min-width: 0;

  &--grid {
    display: grid;
    gap: var(--mh-semantic-spacing-comfortable);
    grid-template-columns: repeat(auto-fill, minmax(min(100%, 280px), 1fr));

    &:not(.is-empty) { align-content: start; }
  }

  &.is-empty { height: 100%; }
  &__empty { grid-column: 1 / -1; }
}
</style>
