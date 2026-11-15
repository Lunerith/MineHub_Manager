<script setup lang="ts">
// 引入依赖
import { MCard } from '@minehub/ui'

// 定义卡片属性
defineProps<{ title: string }>()
</script>

<template>
  <MCard :title="title" class="instance-card">
    <div class="instance-card__placeholder">实例信息占位</div>
  </MCard>
</template>

<style scoped lang="scss">
.instance-card {
  position: relative;
  isolation: isolate;
  transition:
    transform var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
    box-shadow var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
    border-color var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);

  &::before {
    inset: 0;
    opacity: 0;
    z-index: -1;
    content: '';
    position: absolute;
    pointer-events: none;
    border-radius: inherit;
    background: radial-gradient(ellipse at 15% 0%, var(--mh-semantic-color-brand-subtle), transparent 70%);
    transition: opacity var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);
  }

  @media (hover: hover) {
    &:hover {
      transform: translateY(-2px);
      border-color: var(--mh-semantic-color-action-secondary-border-hover);
      box-shadow: var(--mh-semantic-shadow-default);
    }

    &:hover::before { opacity: 0.7; }
  }
}

.instance-card__placeholder {
  font-size: var(--mh-semantic-font-size-body);
  color: var(--mh-semantic-color-text-secondary);
}
</style>
