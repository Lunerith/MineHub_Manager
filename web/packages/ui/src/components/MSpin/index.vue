<script setup lang="ts">
// 引入依赖
import { ref, watch } from 'vue'
import { LoaderCircle } from 'lucide'
import MIcon from '../MIcon/index.vue'
import type { MSpinProps } from './types'

// 定义组件名称和属性
defineOptions({ name: 'MSpin' })
const props = withDefaults(defineProps<MSpinProps>(), {
  spinning: true,
  size: 'medium',
  tip: '',
  delay: 0,
  fill: false
})

// 控制延迟显示并在状态变化时清理定时器
const visible = ref(false)
watch(() => [props.spinning, props.delay] as const, ([spinning, delay], _, onCleanup) => {
  if (!spinning) {
    visible.value = false
    return
  }
  if (visible.value || !Number.isFinite(delay) || delay <= 0) {
    visible.value = true
    return
  }
  const timer = setTimeout(() => { visible.value = true }, delay)
  onCleanup(() => clearTimeout(timer))
}, { immediate: true })
</script>

<template>
  <div class="m-spin" :class="{ 'm-spin--nested': $slots.default, 'm-spin--fill': props.fill && $slots.default }">
    <slot />
    <div v-if="visible" class="m-spin__loading" :class="{ 'm-spin__loading--mask': $slots.default }">
      <div class="m-spin__indicator">
        <slot name="indicator">
          <span class="m-spin__icon motion-spin">
            <MIcon :icon="LoaderCircle" :size="props.size === 'small' ? 16 : props.size === 'large' ? 32 : 24" />
          </span>
        </slot>
        <span v-if="props.tip" class="m-spin__tip">{{ props.tip }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.m-spin {
  &__icon { display: flex; }
  &--nested { position: relative; }
  &--fill > :slotted(*) { flex: 1 0 auto; }
  &--fill { display: flex; min-height: 100%; flex-direction: column; }

  &__loading {
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__loading--mask {
    position: absolute;
    inset: 0;
    z-index: 1;
    background: color-mix(in srgb, var(--mh-components-spin-color-surface-default) 80%, transparent);
  }

  &__indicator {
    display: flex;
    align-items: center;
    flex-direction: column;
    justify-content: center;
    gap: var(--mh-components-spin-spacing-default);
    color: var(--mh-components-spin-color-text-secondary);
  }

  &__tip {
    font-size: var(--mh-components-spin-font-size-caption);
    line-height: var(--mh-components-spin-line-height-body);
  }
}
</style>
