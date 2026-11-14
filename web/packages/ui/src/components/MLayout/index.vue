<script setup lang="ts">
// 定义组件名称
defineOptions({
  name: 'MLayout'
})
</script>

<template>
  <div class="m-layout">
    <slot />
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/modules/token' as token;

.m-layout {
  display: grid;
  grid-template-areas: 'header header' 'sidebar content' 'footer footer';
  grid-template-columns: minmax(0, max-content) minmax(0, 1fr);
  grid-template-rows: auto minmax(0, 1fr) auto;
  height: 100%;
  min-width: 0;
  min-height: 100vh;
  overflow: hidden;
}

.m-layout > .m-layout {
  grid-area: content;
}

@media (max-width: calc(token.$mh-semantic-breakpoint-tablet - 1px)) {
  .m-layout {
    grid-template-areas: 'header' 'content' 'sidebar' 'footer';
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
