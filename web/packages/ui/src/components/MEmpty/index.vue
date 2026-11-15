<script setup lang="ts">
// 引入依赖
import { Inbox } from 'lucide'
import MIcon from '../MIcon/index.vue'
import type { MEmptyProps } from './types'

// 定义组件名称
defineOptions({ name: 'MEmpty' })

// 定义组件属性
const props = withDefaults(defineProps<MEmptyProps>(), {
  size: 'medium',
  description: '',
  title: '暂无数据',
  icon: () => Inbox
})
</script>

<template>
  <div class="m-empty" :class="`m-empty--${props.size}`">
    <div class="m-empty__icon">
      <slot name="icon"><MIcon :icon="props.icon" :size="props.size === 'small' ? 28 : 40" /></slot>
    </div>
    <div v-if="$slots.title || props.title" class="m-empty__title"><slot name="title">{{ props.title }}</slot></div>
    <div v-if="$slots.description || props.description" class="m-empty__description"><slot name="description">{{ props.description }}</slot></div>
    <div v-if="$slots.actions" class="m-empty__actions"><slot name="actions" /></div>
  </div>
</template>

<style scoped lang="scss">
.m-empty {
  display: flex;
  min-height: 100%;
  text-align: center;
  align-items: center;
  box-sizing: border-box;
  flex-direction: column;
  overflow-wrap: anywhere;
  justify-content: center;
  padding: var(--mh-semantic-spacing-tall) var(--mh-semantic-spacing-comfortable);

  &__icon {
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--mh-semantic-color-icon-secondary);
    margin-bottom: var(--mh-semantic-spacing-comfortable);
  }

  &__title {
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    font-weight: var(--mh-semantic-font-weight-medium);
    line-height: var(--mh-semantic-line-height-heading);
  }

  &__description {
    margin-top: var(--mh-semantic-spacing-compact);
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
    line-height: var(--mh-semantic-line-height-body);
  }

  &__actions {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    gap: var(--mh-semantic-spacing-default);
    margin-top: var(--mh-semantic-spacing-comfortable);
  }

  &--small {
    padding: var(--mh-semantic-spacing-comfortable) var(--mh-semantic-spacing-default);

    .m-empty__icon { margin-bottom: var(--mh-semantic-spacing-default); }
    .m-empty__actions { margin-top: var(--mh-semantic-spacing-default); }
  }
}
</style>
