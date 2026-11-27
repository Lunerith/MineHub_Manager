<script setup lang="ts">
// 引入依赖
import { ChevronLeft, Server } from 'lucide'
import { MButton, MIcon } from '@minehub/ui'
import { StatusIndicator } from '@/components'
import type { InstanceAction } from '../../../index.ts'
import type { StatusIndicatorStatus } from '@/components'

// 定义实例信息
defineProps<{
  title: string,
  connectionLabel: string,
  onAction: (key: string) => void,
  actions: readonly InstanceAction[],
  connectionStatus: StatusIndicatorStatus
}>()

// 定义组件事件
const emit = defineEmits<{ back: [] }>()
</script>

<template>
  <header class="console-header">
    <div class="console-header__left">
      <MButton type="text" :icon="ChevronLeft" @click="emit('back')">
        返回
      </MButton>
      <div class="console-header__identity">
        <MIcon :icon="Server" />
        <h1 class="console-header__title">
          {{ title }}
        </h1>
      </div>
      <StatusIndicator class="console-header__status" :status="connectionStatus">
        {{ connectionLabel }}
      </StatusIndicator>
    </div>
    <div class="console-header__right">
      <MButton v-for="action in actions" :key="action.key" :type="action.type" :icon="action.icon" @click="onAction(action.key)">
        {{ action.label }}
      </MButton>
    </div>
  </header>
</template>

<style scoped lang="scss">
.console-header {
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--mh-semantic-spacing-default);
  padding: var(--mh-semantic-spacing-default) 0;

  &__left, &__right {
    min-width: 0;
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
  }

  &__identity {
    min-width: 0;
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
    color: var(--mh-semantic-color-brand-foreground);
  }

  &__title {
    margin: 0;
    min-width: 0;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    line-height: var(--mh-semantic-line-height-heading);
    font-weight: var(--mh-semantic-font-weight-semibold);
  }

  &__status { margin-left: var(--mh-semantic-spacing-default); }
}
</style>
