<script setup lang="ts">
// 引入依赖
import type { LoadingBarStatus } from './types'

// 定义组件名称和属性
defineOptions({ name: 'MLoadingBar' })
defineProps<{ status: LoadingBarStatus, progress: number }>()
</script>

<template>
  <Transition name="m-loading-bar">
    <div v-if="status !== 'idle'" class="m-loading-bar" :class="`m-loading-bar--${status}`">
      <div class="m-loading-bar__fill" :style="{ width: `${progress}%` }" />
    </div>
  </Transition>
</template>

<style scoped lang="scss">
.m-loading-bar {
  position: fixed;
  inset: 0 0 auto;
  z-index: var(--mh-semantic-z-index-message);
  height: 3px;
  pointer-events: none;

  &__fill {
    height: 100%;
    background: var(--mh-semantic-color-brand-default);
    transition: width 300ms ease-out, background-color 150ms ease-out;
  }

  &--error .m-loading-bar__fill { background: var(--mh-semantic-color-feedback-error-icon); }
}

.m-loading-bar-leave-active { transition: opacity var(--mh-semantic-motion-duration-exit) ease-out; }
.m-loading-bar-leave-to { opacity: 0; }

@media (prefers-reduced-motion: reduce) {
  .m-loading-bar__fill, .m-loading-bar-leave-active { transition: none; }
}
</style>
