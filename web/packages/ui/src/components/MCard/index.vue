<script setup lang="ts">
// 引入依赖
import MIcon from '../MIcon/index.vue'
import type { MCardProps } from './types'

// 定义组件名称
defineOptions({ name: 'MCard' })

// 定义组件属性
defineProps<MCardProps>()
</script>

<template>
  <section class="m-card" :class="{ 'is-transparent': transparent }">
    <header v-if="title || icon || $slots.actions" class="m-card__header">
      <div v-if="title || icon" class="m-card__heading">
        <MIcon v-if="icon" :icon="icon" class="m-card__icon" />
        <h2 v-if="title" class="m-card__title">{{ title }}</h2>
      </div>
      <div v-if="$slots.actions" class="m-card__actions"><slot name="actions" /></div>
    </header>
    <div class="m-card__body"><slot /></div>
    <footer v-if="$slots.footer" class="m-card__footer"><slot name="footer" /></footer>
  </section>
</template>

<style scoped lang="scss">
.m-card {
  box-sizing: border-box;
  border-radius: var(--mh-components-card-radius-default);
  background-color: var(--mh-components-card-color-surface-default);
  border: 1px solid var(--mh-components-card-color-border-default);

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: var(--mh-components-card-spacing-default);
    padding: var(--mh-components-card-spacing-comfortable) var(--mh-components-card-spacing-wide);
  }

  &__heading {
    min-width: 0;
    display: flex;
    align-items: center;
    gap: var(--mh-components-card-spacing-default);
  }

  &__icon {
    flex: none;
    font-size: var(--mh-components-card-font-size-large);
    color: var(--mh-components-card-color-icon-secondary);
  }

  &__title {
    margin: 0;
    color: var(--mh-components-card-color-text-primary);
    font-size: var(--mh-components-card-font-size-large);
    font-weight: var(--mh-components-card-font-weight-medium);
    line-height: var(--mh-components-card-line-height-heading);
  }

  &__actions {
    flex: none;
    display: flex;
    align-items: center;
    gap: var(--mh-components-card-spacing-compact);
  }

  &__footer {
    display: flex;
    align-items: center;
    gap: var(--mh-components-card-spacing-default);
    padding: var(--mh-components-card-spacing-default) var(--mh-components-card-spacing-wide);
  }

  &.is-transparent { background-color: transparent; border: 0; }
  &__body { padding: var(--mh-components-card-spacing-comfortable) var(--mh-components-card-spacing-wide); }
}
</style>
