<script setup lang="ts">
// 引入依赖
import { MContent } from '@minehub/ui'
</script>

<template>
  <MContent class="home-content">
    <RouterView v-slot="{ Component }">
      <Transition name="route-fade" mode="out-in">
        <component :is="Component" />
      </Transition>
    </RouterView>
  </MContent>
</template>

<style scoped lang="scss">
.home-content {
  box-sizing: border-box;
  padding: var(--mh-semantic-spacing-default);
}

.route-fade-enter-active, .route-fade-leave-active {
  transition:
    opacity var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
    transform var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);
}

.route-fade-enter-from, .route-fade-leave-to {
  opacity: 0;
  transform: translateY(4px);
}
</style>
