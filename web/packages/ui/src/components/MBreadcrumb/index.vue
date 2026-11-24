<script setup lang="ts">
// 引入依赖
import { MIcon } from '../MIcon'
import { ChevronRight } from 'lucide'
import type { MBreadcrumbProps } from './types'

// 定义组件名称
defineOptions({ name: 'MBreadcrumb' })

// 定义组件属性
const props = defineProps<MBreadcrumbProps>()
</script>

<template>
  <TransitionGroup name="breadcrumb" tag="div" class="m-breadcrumb">
    <div v-for="(item, index) in props.items" :key="item.key" class="m-breadcrumb__entry" :class="{ 'is-current': index === props.items.length - 1 }">
      <span v-if="index > 0" class="m-breadcrumb__separator"><MIcon :icon="ChevronRight" /></span>
      <span class="m-breadcrumb__item">
        <span v-if="item.icon" class="m-breadcrumb__icon"><MIcon :icon="item.icon" /></span>
        <Transition name="breadcrumb-label" mode="out-in">
          <span :key="item.label" class="m-breadcrumb__label">{{ item.label }}</span>
        </Transition>
      </span>
    </div>
  </TransitionGroup>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

.m-breadcrumb {
  min-width: 0;
  display: flex;
  overflow: hidden;
  position: relative;
  align-items: center;
  font-size: var(--mh-components-breadcrumb-font-size-body);

  &__entry {
    min-width: 0;
    display: flex;
    align-items: center;
    color: var(--mh-components-breadcrumb-color-text-secondary);

    &.is-current { color: var(--mh-components-breadcrumb-color-text-primary); }
  }

  &__item {
    min-width: 0;
    display: flex;
    align-items: center;
    gap: var(--mh-components-breadcrumb-spacing-snug);
    border-radius: var(--mh-components-breadcrumb-radius-default);
    padding: var(--mh-components-breadcrumb-spacing-compact) var(--mh-components-breadcrumb-spacing-default);
    @include motion.transition($property: background-color, $duration: var(--mh-components-breadcrumb-motion-duration-fast));

    &:hover { background: var(--mh-components-breadcrumb-color-action-text-background-hover); }
  }

  &__separator, &__icon { display: flex; flex-shrink: 0; }
  &__separator { color: var(--mh-components-breadcrumb-color-icon-disabled); }
  &__label { overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
}

.breadcrumb-move,
.breadcrumb-enter-active,
.breadcrumb-leave-active,
.breadcrumb-label-enter-active,
.breadcrumb-label-leave-active {
  @include motion.transition($property: (opacity, transform));
}

.breadcrumb-leave-to,
.breadcrumb-enter-from,
.breadcrumb-label-enter-from,
.breadcrumb-label-leave-to {
  opacity: 0;
  transform: translateY(4px);
}

.breadcrumb-leave-active { position: absolute; }
</style>
