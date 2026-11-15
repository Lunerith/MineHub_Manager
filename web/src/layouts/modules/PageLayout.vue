<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import { MIcon } from '@minehub/ui'
import { useRoute } from 'vue-router'
import type { IconNode } from 'lucide'

// 从路由元信息读取页头数据
const route = useRoute()
const title = computed(() => (typeof route.meta.title === 'string' ? route.meta.title : ''))
const description = computed(() => (typeof route.meta.description === 'string' ? route.meta.description : ''))
const icon = computed<IconNode | undefined>(() => (Array.isArray(route.meta.icon) ? (route.meta.icon as IconNode) : undefined))
</script>

<template>
  <div class="page-layout">
    <header class="page-layout__header">
      <div class="page-layout__heading">
        <div class="page-layout__title-row">
          <MIcon v-if="icon" :icon="icon" color="var(--mh-semantic-color-brand-foreground)" class="page-layout__icon" />
          <h1 class="page-layout__title">{{ title }}</h1>
        </div>
        <p v-if="description" class="page-layout__description">{{ description }}</p>
      </div>
      <div v-if="$slots.actions" class="page-layout__actions"><slot name="actions" /></div>
    </header>
    <div v-if="$slots.toolbar" class="page-layout__toolbar"><slot name="toolbar" /></div>
    <main class="page-layout__content"><slot /></main>
  </div>
</template>

<style scoped lang="scss">
.page-layout {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;

  &__header {
    flex: none;
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: var(--mh-semantic-spacing-default);
    padding: var(--mh-semantic-spacing-default) 0 var(--mh-semantic-spacing-relaxed);
  }

  &__title-row {
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
  }

  &__icon {
    flex: none;
    font-size: var(--mh-semantic-font-size-heading);
  }

  &__title {
    margin: 0;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-title);
    font-weight: var(--mh-semantic-font-weight-semibold);
    line-height: var(--mh-semantic-line-height-heading);
  }

  &__description {
    color: var(--mh-semantic-color-text-secondary);
    margin: var(--mh-semantic-spacing-compact) 0 0;
    font-size: var(--mh-semantic-font-size-caption);
  }

  &__actions {
    flex: none;
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
    padding-inline: var(--mh-semantic-spacing-default);
  }

  &__toolbar {
    flex: none;
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
    padding: var(--mh-semantic-spacing-default) 0;
    border-top: 1px solid var(--mh-semantic-color-border-default);
    border-bottom: 1px solid var(--mh-semantic-color-border-default);
  }

  &__content {
    flex: 1;
    min-width: 0;
    min-height: 0;
    overflow-y: auto;
    overscroll-behavior: contain;
    padding-top: var(--mh-semantic-spacing-relaxed);
  }

  &__heading { min-width: 0; }
}
</style>
