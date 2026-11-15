<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import type { MProgressProps } from './types'

// 定义组件名称, 属性和插槽
defineOptions({ name: 'MProgress' })
const props = withDefaults(defineProps<MProgressProps>(), {
  value: 0,
  max: 100,
  type: 'primary',
  size: 'medium',
  showText: true
})
defineSlots<{ title?: () => unknown; text?: (props: { value: number; max: number; percent: number | null }) => unknown }>()

// 计算可显示的百分比并保留原始输入供插槽使用
const percent = computed(() => {
  if (!Number.isFinite(props.max) || props.max <= 0) return null
  const value = Number.isFinite(props.value) ? props.value : 0
  return Math.min(100, Math.max(0, value / props.max * 100))
})
</script>

<template>
  <div class="m-progress" :class="[`m-progress--${type}`, `m-progress--${size}`]">
    <div v-if="$slots.title || showText" class="m-progress__header">
      <span v-if="$slots.title" class="m-progress__title"><slot name="title" /></span>
      <span v-if="showText" class="m-progress__text">
        <slot name="text" :value="value" :max="max" :percent="percent">{{ percent === null ? '—' : `${Math.round(percent)}%` }}</slot>
      </span>
    </div>
    <div class="m-progress__track">
      <div class="m-progress__fill" :style="{ width: `${percent ?? 0}%` }" />
    </div>
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

.m-progress {
  width: 100%;
  min-width: 0;
  color: var(--mh-components-progress-text);
  font-size: var(--mh-components-progress-font-size);
  line-height: var(--mh-components-progress-line-height);

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: var(--mh-components-progress-gap);
    margin-bottom: var(--mh-components-progress-gap);
  }

  &__title { min-width: 0; }
  &__text { margin-left: auto; flex: none; }
  &__track {
    overflow: hidden;
    border-radius: var(--mh-components-progress-radius);
    background: var(--mh-components-progress-track);
  }
  &__fill {
    height: 100%;
    border-radius: inherit;
    background: var(--mh-components-progress-primary);
    @include motion.transition($property: width, $duration: var(--mh-components-progress-motion-duration), $easing: var(--mh-components-progress-motion-easing));
  }

  @each $type in success, warning, error {
    &--#{$type} .m-progress__fill { background: var(--mh-components-progress-#{$type}); }
  }
  @each $size in small, medium {
    &--#{$size} .m-progress__track { height: var(--mh-components-progress-size-#{$size}); }
  }
}
</style>
