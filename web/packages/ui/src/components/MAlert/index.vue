<script setup lang="ts">
// 引入依赖
import MIcon from '../MIcon/index.vue'
import type { MAlertProps } from './types'
import { CircleAlert, CircleCheck, CircleX, Info, X } from 'lucide'

// 定义组件属性, 事件和插槽
defineOptions({ name: 'MAlert' })
withDefaults(defineProps<MAlertProps>(), { type: 'info', title: '', showIcon: true, closable: false })
const emit = defineEmits<{ close: [] }>()
defineSlots<{ default?: () => unknown; action?: () => unknown }>()

// 定义语义图标
const icons = { info: Info, success: CircleCheck, warning: CircleAlert, error: CircleX }
</script>

<template>
  <div class="m-alert" :class="`m-alert--${type}`">
    <span v-if="showIcon" class="m-alert__icon"><MIcon :icon="icons[type]" :size="18" /></span>
    <div class="m-alert__main">
      <div class="m-alert__content">
        <div v-if="title" class="m-alert__title">{{ title }}</div>
        <div v-if="$slots.default" class="m-alert__description"><slot /></div>
      </div>
      <div v-if="$slots.action" class="m-alert__action"><slot name="action" /></div>
    </div>
    <button v-if="closable" type="button" class="m-alert__close" @click="emit('close')"><MIcon :icon="X" :size="16" /></button>
  </div>
</template>

<style scoped lang="scss">
.m-alert {
  display: flex;
  box-sizing: border-box;
  align-items: flex-start;
  gap: var(--mh-components-alert-gap);
  padding: var(--mh-components-alert-padding-vertical) var(--mh-components-alert-padding-horizontal);
  border: 1px solid var(--mh-components-alert-border);
  border-radius: var(--mh-components-alert-radius);
  background: var(--mh-components-alert-background);
  color: var(--mh-components-alert-text);
  font-size: var(--mh-components-alert-font-size);
  line-height: var(--mh-components-alert-line-height);

  &__icon { display: flex; flex: none; color: var(--mh-components-alert-icon); margin-top: 1px; }
  &__main { display: flex; flex: 1; flex-wrap: wrap; align-items: center; gap: var(--mh-components-alert-gap); min-width: 0; }
  &__content { flex: 1 1 200px; min-width: 0; overflow-wrap: anywhere; }
  &__title { font-weight: var(--mh-components-alert-title-weight); }
  &__title + &__description { margin-top: var(--mh-components-alert-description-gap); }
  &__action { flex: none; }
  &__close {
    display: flex;
    flex: none;
    cursor: pointer;
    border: 0;
    padding: var(--mh-components-alert-close-padding);
    margin: calc(-1 * var(--mh-components-alert-close-padding));
    color: var(--mh-components-alert-close-color);
    border-radius: var(--mh-components-alert-radius);
    background: transparent;
  }

  &__close:hover { background: var(--mh-components-alert-close-hover); }

  @each $type in info, success, warning, error {
    &--#{$type} {
      --mh-components-alert-background: var(--mh-components-alert-#{$type}-background);
      --mh-components-alert-border: var(--mh-components-alert-#{$type}-border);
      --mh-components-alert-icon: var(--mh-components-alert-#{$type}-icon);
    }
  }
}
</style>
