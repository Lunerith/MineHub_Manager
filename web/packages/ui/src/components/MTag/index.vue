<script setup lang="ts">
// 引入依赖
import type { MTagProps } from './types'

// 定义组件名称, 属性和插槽
defineOptions({ name: 'MTag' })
withDefaults(defineProps<MTagProps>(), { type: 'default' })
defineSlots<{ default?: () => unknown; prefix?: () => unknown }>()
</script>

<template>
  <span class="m-tag" :class="`m-tag--${type}`">
    <span v-if="$slots.prefix" class="m-tag__prefix"><slot name="prefix" /></span>
    <span class="m-tag__label"><slot /></span>
  </span>
</template>

<style scoped lang="scss">
.m-tag {
  min-width: 0;
  max-width: 100%;
  align-items: center;
  display: inline-flex;
  box-sizing: border-box;
  gap: var(--mh-components-tag-gap);
  color: var(--mh-components-tag-text);
  font-size: var(--mh-components-tag-font-size);
  border-radius: var(--mh-components-tag-radius);
  line-height: var(--mh-components-tag-line-height);
  background: var(--mh-components-tag-default-background);
  border: 1px solid var(--mh-components-tag-default-border);
  padding: var(--mh-components-tag-padding-vertical) var(--mh-components-tag-padding-horizontal);

  @each $type in primary, success, warning, error, info {
    &--#{$type} {
      border-color: var(--mh-components-tag-#{$type}-border);
      background: var(--mh-components-tag-#{$type}-background);
    }
  }

  &__prefix { display: inline-flex; flex: none; align-items: center; }
  &__label {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}
</style>
