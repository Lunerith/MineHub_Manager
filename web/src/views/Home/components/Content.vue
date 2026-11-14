<script setup lang="ts">
// 引入依赖
import { MContent } from '@minehub/ui'
</script>

<template>
  <MContent class="home-content">
    <RouterView v-slot="{ Component }">
      <Transition name="motion-route" mode="out-in">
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
</style>
