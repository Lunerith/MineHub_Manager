<script setup lang="ts">
// 定义组件名称
defineOptions({ name: 'MLayout' })
</script>

<template>
  <div class="m-layout">
    <slot />
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/modules/token' as token;

.m-layout {
  height: 100%;
  min-width: 0;
  display: grid;
  overflow: hidden;
  min-height: 100vh;
  grid-template-rows: auto minmax(0, 1fr) auto;
  grid-template-columns: minmax(0, max-content) minmax(0, 1fr);
  grid-template-areas: 'header header' 'sidebar content' 'footer footer';

  & > .m-layout { grid-area: content; min-height: 0; }
}

@media (max-width: #{token.$mh-semantic-breakpoint-tablet - 1px}) {
  .m-layout {
    grid-template-columns: minmax(0, 1fr);
    grid-template-areas: 'header' 'content' 'sidebar' 'footer';
  }
}
</style>
